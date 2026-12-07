package ps.salsa.tvlauncher

import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ps.salsa.tvlauncher.data.local.BackupPasswordRequiredException
import ps.salsa.tvlauncher.data.local.BackupWrongPasswordException
import ps.salsa.tvlauncher.data.local.LauncherPreferences
import ps.salsa.tvlauncher.data.local.PinSecurity
import ps.salsa.tvlauncher.ui.common.buildAllowedOriginRules
import ps.salsa.tvlauncher.ui.common.buildDocumentStartOriginRules
import ps.salsa.tvlauncher.ui.common.buildSafeDownloaderUrl
import ps.salsa.tvlauncher.ui.common.extractHttpsOrigin
import ps.salsa.tvlauncher.ui.games.SalsaStoreRepository

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SecurityHardeningTest {

    // OWASP MASVS-STORAGE: Verify external JSON backups never leak parental PINs and cannot overwrite PINs on import
    @Test
    fun backupExport_scrubsAllParentalLockPins_andImportBlocksPinOverwrite() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val prefs = LauncherPreferences(context)

        prefs.setAppLockPin("4927")
        val childProfile = prefs.createProfile(
            name = "AuditChild",
            avatarId = "kids",
            accentColorHex = 0xFF38BDF8,
            pin = "8642",
            isKidsProfile = true,
            copyCurrentSettings = false,
            switchToNewProfile = false
        )
        val exported = prefs.exportPreferencesSnapshot()

        assertFalse(exported.keys.any { it.contains("app_lock_pin") })

        val profilesRaw = exported[LauncherPreferences.KEY_USER_PROFILES.name] as? String
        assertNotNull(profilesRaw)
        assertFalse("Plaintext PIN leaked in user_profiles export", profilesRaw!!.contains("4927"))
        assertFalse("Child profile plaintext PIN leaked in user_profiles export", profilesRaw.contains("8642"))
        assertFalse(exported.values.any { it.toString().contains("4927") || it.toString().contains("8642") })

        prefs.importPreferencesSnapshot(mapOf("app_lock_pin" to "0000"))
        val currentPin = prefs.appLockPinFlow.first()
        assertTrue(PinSecurity.isHashedPin(currentPin))
        assertTrue(PinSecurity.verifyPin("4927", currentPin))
        assertFalse(PinSecurity.verifyPin("0000", currentPin))

        prefs.deleteProfile(childProfile.id)
    }

    // OWASP MASVS-NETWORK & MASVS-PLATFORM: Verify origin allowlist strictly allows HTTPS origins and never wildcards
    @Test
    fun webMessageOriginRules_enforceStrictHttpsOriginsWithoutWildcards() {
        assertEquals("https://m.youtube.com", extractHttpsOrigin("https://m.youtube.com/watch?v=abc123"))
        assertNull(extractHttpsOrigin("http://aftv.news/28907"))
        assertNull(extractHttpsOrigin("javascript:alert(1)"))
        assertNull(extractHttpsOrigin("https://user:pass@evil.example.com/path"))

        val rules = buildAllowedOriginRules(
            primaryUrl = "https://www.google.com/search?q=tv",
            extraOrigins = setOf("*", "http://insecure.example.com", "https://aftv.news")
        )
        assertTrue(rules.contains("https://www.google.com"))
        assertTrue(rules.contains("https://aftv.news"))
        assertFalse(rules.any { it == "*" || it == "https://*" || it.startsWith("http://") })

        // Verify passive document-start stability rules can scope to explicit http:// browser origins without wildcards
        val docRules = buildDocumentStartOriginRules("http://192.168.1.50:8080/portal")
        assertTrue(docRules.contains("http://192.168.1.50:8080"))
        assertFalse(docRules.any { it == "*" || it == "http://*" || it == "https://*" })
        assertTrue(buildAllowedOriginRules("http://192.168.1.50:8080/portal").isEmpty())
    }

    // OWASP MASVS-CODE: Verify Downloader URL builder allows explicit HTTP/IPv4 for browsers, defaults domains to HTTPS, and blocks dangerous schemes
    @Test
    fun safeDownloaderUrlBuilder_preservesExplicitHttpAndRejectsUnsafeInputs() {
        assertEquals("https://aftv.news/", buildSafeDownloaderUrl(""))
        assertEquals("https://aftv.news/28907", buildSafeDownloaderUrl("28907"))
        assertEquals("http://aftv.news/28907", buildSafeDownloaderUrl("http://aftv.news/28907"))
        assertEquals("https://example.com/app.apk", buildSafeDownloaderUrl("example.com/app.apk"))
        assertEquals("http://example.com/app.apk", buildSafeDownloaderUrl("http://example.com/app.apk"))
        assertEquals("http://192.168.1.50:8080/app.apk", buildSafeDownloaderUrl("http://192.168.1.50:8080/app.apk"))
        assertEquals("http://192.168.1.50/files", buildSafeDownloaderUrl("192.168.1.50/files"))

        // Reject dangerous schemes, path traversal, userinfo spoofing, and control characters
        assertNull(buildSafeDownloaderUrl("javascript:alert(1)"))
        assertNull(buildSafeDownloaderUrl("file:///etc/passwd"))
        assertNull(buildSafeDownloaderUrl("content://media/external/file/1"))
        assertNull(buildSafeDownloaderUrl("data:text/html,<script>alert(1)</script>"))
        assertNull(buildSafeDownloaderUrl("https://trusted.com@evil.com/app.apk"))
        assertNull(buildSafeDownloaderUrl("https://aftv.news/../../etc/passwd"))
        assertNull(buildSafeDownloaderUrl("https://aftv.news/123\r\nInjected: header"))
    }

    // OWASP MASVS-NETWORK: Verify AES challenge redirect cannot leak session cookie to a third-party host
    @Test
    fun salsaStoreAesChallenge_rejectsThirdPartyRedirectHost() {
        val maliciousHtml = """
            <script>
            slowAES.decrypt();
            var a=toNumbers("00112233445566778899aabbccddeeff"),b=toNumbers("00112233445566778899aabbccddeeff"),c=toNumbers("00112233445566778899aabbccddeeff");
            location.href="https://evil.example.com/steal?x=1";
            </script>
        """.trimIndent()

        val result = SalsaStoreRepository.solveAesChallengeCookie(maliciousHtml)
        assertNotNull(result)
        val (_, targetUrl) = result!!
        assertTrue(
            "Redirect host must remain locked to https://auratv.freedev.app",
            targetUrl.startsWith("https://auratv.freedev.app/")
        )
    }

    // OWASP MASVS-NETWORK: Verify v4.0 OTA version comparison & HTTPS enforcement on update URLs
    @Test
    fun appUpdateManager_detectsV40AsNewerThanV35AndForcesHttpsUrls() {
        assertTrue(ps.salsa.tvlauncher.data.update.AppUpdateManager.isRemoteNewer(20, "4.0", 19, "3.5"))
        assertFalse(ps.salsa.tvlauncher.data.update.AppUpdateManager.isRemoteNewer(20, "4.0", 20, "4.0"))
        assertEquals(
            "https://raw.githubusercontent.com/OsamaSalsa/Salsa-TV-Launcher/main/salsa-tv-launcher.apk",
            ps.salsa.tvlauncher.data.update.AppUpdateManager.normalizeDownloadUrl(
                "http://github.com/OsamaSalsa/Salsa-TV-Launcher/blob/main/salsa-tv-launcher.apk"
            )
        )
    }

    @Test
    fun webViewStabilityShim_disablesWebGlAndStrictCodecsInConservativeMode() {
        val shim = ps.salsa.tvlauncher.ui.common.buildWebViewStabilityShimScript(
            disableWebGl = true,
            codecFilterMode = ps.salsa.tvlauncher.ui.common.WebViewCodecFilterMode.STRICT_H264_720P
        )
        assertTrue(shim.contains("navigator, 'gpu'"))
        assertTrue(shim.contains("window.MediaSource.isTypeSupported"))
        assertTrue(shim.contains("__salsaCodecFilterLevel"))
        assertTrue(shim.contains("webgl2"))
    }

    @Test
    fun appUpdateManager_failsClosedWhenSignaturesUnavailable_andDeletesFileOnSha256Mismatch() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val tempApk = java.io.File(context.cacheDir, "test_ota_update.apk")
        try {
            // Write valid ZIP magic bytes ('P','K',0x03,0x04) + payload >= 1024 bytes
            val payload = ByteArray(2048)
            payload[0] = 0x50
            payload[1] = 0x4B
            payload[2] = 0x03
            payload[3] = 0x04
            tempApk.writeBytes(payload)

            // Fail closed: empty/missing signature set must return Result.failure, never Result.success(false)
            val sigResult = ps.salsa.tvlauncher.data.update.AppUpdateManager.verifyApkPackageAndSignature(context, tempApk)
            assertTrue("Missing signatures must fail closed", sigResult.isFailure)

            // Valid SHA-256 passes and keeps file (including GitHub API sha256: prefix / uppercase)
            val actualSha = ps.salsa.tvlauncher.data.update.AppUpdateManager.computeFileSha256(tempApk)
            assertNotNull(actualSha)
            assertTrue(ps.salsa.tvlauncher.data.update.AppUpdateManager.verifyApkSha256OrDelete(tempApk, actualSha).isSuccess)
            assertTrue(
                ps.salsa.tvlauncher.data.update.AppUpdateManager.verifyApkSha256OrDelete(
                    tempApk,
                    "sha256:${actualSha!!.uppercase(java.util.Locale.US)}"
                ).isSuccess
            )
            assertTrue(tempApk.exists())

            // Re-hashing before install detects tampering/mismatch and deletes the APK file
            val wrongSha = "0".repeat(64)
            val installRes = ps.salsa.tvlauncher.data.update.AppUpdateManager.installApkWithResult(
                context = context,
                apkFile = tempApk,
                expectedSha256 = wrongSha
            )
            assertTrue(installRes.isFailure)
            val err = installRes.exceptionOrNull() as? ps.salsa.tvlauncher.data.update.UpdateVerificationException
            assertEquals(
                ps.salsa.tvlauncher.data.update.UpdateSecurityFailureReason.SHA256_MISMATCH,
                err?.reason
            )
            assertFalse("Mismatched APK file must be deleted before install", tempApk.exists())
        } finally {
            tempApk.delete()
        }
    }

    @Test
    fun appUpdateManager_preservesReleaseAssetAndLegacyRawUrls() {
        val latestReleaseUrl = "https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk"
        val releaseUrl = "https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/download/v5.08/salsa-tv-launcher.apk"
        val legacyRawUrl = "https://github.com/OsamaSalsa/Salsa-TV-Launcher/raw/refs/heads/main/salsa-tv-launcher.apk"
        assertEquals(latestReleaseUrl, ps.salsa.tvlauncher.data.update.AppUpdateManager.DEFAULT_LATEST_RELEASE_APK_URL)
        assertEquals(latestReleaseUrl, ps.salsa.tvlauncher.data.update.AppUpdateManager.normalizeDownloadUrl(latestReleaseUrl))
        assertEquals(releaseUrl, ps.salsa.tvlauncher.data.update.AppUpdateManager.normalizeDownloadUrl(releaseUrl))
        assertEquals(legacyRawUrl, ps.salsa.tvlauncher.data.update.AppUpdateManager.normalizeDownloadUrl(legacyRawUrl))
    }

    @Test
    fun pinSecurity_hashesWithPerInstallSalt_andVerifiesInConstantTime() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val hashed = PinSecurity.hashPin(context, "7391")
        assertTrue(PinSecurity.isHashedPin(hashed))
        assertFalse(hashed.contains("7391"))
        assertTrue(PinSecurity.verifyPin("7391", hashed))
        assertFalse(PinSecurity.verifyPin("7390", hashed))
        assertFalse(PinSecurity.verifyPin("", hashed))

        // Verify different installs get distinct random salts
        val salt1 = PinSecurity.getOrCreateInstallSalt(context)
        context.getSharedPreferences("salsa_pin_security_prefs", android.content.Context.MODE_PRIVATE)
            .edit().clear().commit()
        val salt2 = PinSecurity.getOrCreateInstallSalt(context)
        assertFalse("Fresh install must generate a new random salt", salt1.contentEquals(salt2))
    }

    @Test
    fun pinSecurity_enforcesPersistentEscalatingLockout_andResetsOnSuccess() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        PinSecurity.resetLockout(context)

        var now = 1_000_000L
        // Attempts 1..4 do not lock out
        for (i in 1..4) {
            val status = PinSecurity.recordFailedAttempt(context, now)
            assertEquals(i, status.failedAttempts)
            assertFalse("Attempt $i should not trigger lockout yet", status.isLockedOut)
        }

        // Attempt 5 triggers 30s lockout
        val lock30s = PinSecurity.recordFailedAttempt(context, now)
        assertEquals(5, lock30s.failedAttempts)
        assertTrue(lock30s.isLockedOut)
        assertEquals(30_000L, lock30s.remainingMs)
        assertEquals("00:30", PinSecurity.formatLockoutCountdown(lock30s.remainingMs))

        // Re-reading status (e.g. reopening dialog) retains lockout
        val persisted = PinSecurity.getLockoutStatus(context, now + 5_000L)
        assertTrue(persisted.isLockedOut)
        assertEquals(25_000L, persisted.remainingMs)

        // After 30s expires, next wrong attempt escalates to 1 min (60s)
        now += 31_000L
        val lock1m = PinSecurity.recordFailedAttempt(context, now)
        assertEquals(60_000L, lock1m.remainingMs)

        // Next failure after 1m expires escalates to 5 min (300s)
        now += 61_000L
        val lock5m = PinSecurity.recordFailedAttempt(context, now)
        assertEquals(5 * 60_000L, lock5m.remainingMs)

        // Next failure after 5m expires escalates to 15 min (900s) and caps at 15 min
        now += 5 * 60_000L + 1_000L
        val lock15m = PinSecurity.recordFailedAttempt(context, now)
        assertEquals(15 * 60_000L, lock15m.remainingMs)

        now += 15 * 60_000L + 1_000L
        val lockCap = PinSecurity.recordFailedAttempt(context, now)
        assertEquals(15 * 60_000L, lockCap.remainingMs)

        // Successful unlock resets attempts and lockout
        PinSecurity.resetLockout(context)
        val afterReset = PinSecurity.getLockoutStatus(context, now)
        assertEquals(0, afterReset.failedAttempts)
        assertFalse(afterReset.isLockedOut)
    }

    @Test
    fun launcherPreferences_migratesPlaintextPinsToPbkdf2Hashes() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val prefs = LauncherPreferences(context)

        // Inject legacy plaintext PINs directly into DataStore
        prefs.seedLegacyPlaintextPinsForTest("1234")

        prefs.migratePlaintextPinsIfNeeded()

        val migratedPin = prefs.appLockPinFlow.first()
        assertTrue(PinSecurity.isHashedPin(migratedPin))
        assertTrue(PinSecurity.verifyPin("1234", migratedPin))
        assertFalse(PinSecurity.verifyPin("9999", migratedPin))

        val migratedProfilePin = prefs.profilesFlow.first()
            .first { it.id == LauncherPreferences.DEFAULT_PROFILE_ID }.pin
        assertTrue(PinSecurity.isHashedPin(migratedProfilePin))
        assertTrue(PinSecurity.verifyPin("1234", migratedProfilePin))
    }

    @Test
    fun backupPinVault_requiresUserPasswordForV3_supportsSkipAndLegacyV2ReadOnly() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val prefs = LauncherPreferences(context)
        prefs.setProfilePin(LauncherPreferences.DEFAULT_PROFILE_ID, "5678", requireEntryLock = true)

        // 1. Exporting without password omits sealed PIN vault completely
        val noPassExport = prefs.exportPreferencesSnapshot(backupPassword = null)
        assertFalse(noPassExport.containsKey(LauncherPreferences.KEY_BACKUP_SEALED_PINS))

        // 2. Exporting with password produces v3: PBKDF2-encrypted vault
        val passExport = prefs.exportPreferencesSnapshot(backupPassword = "CorrectHorsePassword")
        val sealedV3 = passExport[LauncherPreferences.KEY_BACKUP_SEALED_PINS] as? String
        assertNotNull(sealedV3)
        assertTrue(sealedV3!!.startsWith("v3:"))

        // Clear local PIN before restore tests
        prefs.setProfilePin(LauncherPreferences.DEFAULT_PROFILE_ID, "", requireEntryLock = false)

        // 3. Restoring v3 without password throws BackupPasswordRequiredException
        var missingPassThrown = false
        try {
            prefs.importPreferencesSnapshot(passExport, backupPassword = null)
        } catch (_: BackupPasswordRequiredException) {
            missingPassThrown = true
        }
        assertTrue(missingPassThrown)

        // 4. Restoring v3 with wrong password throws BackupWrongPasswordException
        var wrongPassThrown = false
        try {
            prefs.importPreferencesSnapshot(passExport, backupPassword = "WrongPassword")
        } catch (_: BackupWrongPasswordException) {
            wrongPassThrown = true
        }
        assertTrue(wrongPassThrown)

        // 5. Restoring with skipEncryptedPins = true succeeds without restoring PINs
        prefs.importPreferencesSnapshot(passExport, backupPassword = null, skipEncryptedPins = true)
        assertEquals("", prefs.appLockPinFlow.first())

        // 6. Restoring with correct password restores PIN cleanly as PBKDF2 hash
        prefs.importPreferencesSnapshot(passExport, backupPassword = "CorrectHorsePassword")
        val restoredV3Pin = prefs.appLockPinFlow.first()
        assertTrue(PinSecurity.isHashedPin(restoredV3Pin))
        assertTrue(PinSecurity.verifyPin("5678", restoredV3Pin))

        // 7. Read-only backward compatibility for legacy v2 backup payload
        prefs.setProfilePin(LauncherPreferences.DEFAULT_PROFILE_ID, "", requireEntryLock = false)
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest("ps.salsa.tvlauncher::backup_pin_vault::v2".toByteArray(Charsets.UTF_8))
        val legacyKey = javax.crypto.spec.SecretKeySpec(digest, "AES")
        val iv = ByteArray(12).also { java.security.SecureRandom().nextBytes(it) }
        val cipher = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(javax.crypto.Cipher.ENCRYPT_MODE, legacyKey, javax.crypto.spec.GCMParameterSpec(128, iv))
        val legacyJson = """{"pins":{"default":{"pin":"4321","switchLock":true}}}""".toByteArray(Charsets.UTF_8)
        val legacyCt = cipher.doFinal(legacyJson)
        val legacyPayload = "v2:" +
            android.util.Base64.encodeToString(iv, android.util.Base64.NO_WRAP) + ":" +
            android.util.Base64.encodeToString(legacyCt, android.util.Base64.NO_WRAP)

        val legacyImport = noPassExport.toMutableMap().apply {
            put(LauncherPreferences.KEY_BACKUP_SEALED_PINS, legacyPayload)
        }
        prefs.importPreferencesSnapshot(legacyImport)
        val restoredV2Pin = prefs.appLockPinFlow.first()
        assertTrue(PinSecurity.isHashedPin(restoredV2Pin))
        assertTrue(PinSecurity.verifyPin("4321", restoredV2Pin))
    }
}
