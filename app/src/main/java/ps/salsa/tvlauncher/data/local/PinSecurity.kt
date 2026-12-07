package ps.salsa.tvlauncher.data.local

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class PinLockoutStatus(
    val failedAttempts: Int,
    val lockoutLevel: Int,
    val lockoutUntilMs: Long,
    val remainingMs: Long
) {
    val isLockedOut: Boolean get() = remainingMs > 0L
}

object PinSecurity {
    private const val PREFS_NAME = "salsa_pin_security_prefs"
    private const val KEY_INSTALL_SALT_B64 = "install_salt_b64"
    private const val KEY_FAILED_ATTEMPTS = "pin_failed_attempts"
    private const val KEY_LOCKOUT_LEVEL = "pin_lockout_level"
    private const val KEY_LOCKOUT_UNTIL_MS = "pin_lockout_until_ms"

    private const val HASH_PREFIX = "pbkdf2v1$"
    private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val PBKDF2_ITERATIONS = 65536
    private const val PBKDF2_KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16

    const val MAX_WRONG_ATTEMPTS_BEFORE_LOCKOUT = 5
    private val LOCKOUT_DURATIONS_MS = longArrayOf(
        30_000L,        // Level 1: 30 seconds
        60_000L,        // Level 2: 1 minute
        5 * 60_000L,    // Level 3: 5 minutes
        15 * 60_000L    // Level 4: 15 minutes (cap)
    )
    private const val MAX_LOCKOUT_MS = 15 * 60_000L

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    @Synchronized
    fun getOrCreateInstallSalt(context: Context): ByteArray {
        val sp = prefs(context)
        val existing = sp.getString(KEY_INSTALL_SALT_B64, null)?.trim().orEmpty()
        if (existing.isNotEmpty()) {
            try {
                val decoded = Base64.decode(existing, Base64.NO_WRAP)
                if (decoded.size == SALT_BYTES) return decoded
            } catch (_: IllegalArgumentException) {}
        }
        val salt = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }
        sp.edit()
            .putString(KEY_INSTALL_SALT_B64, Base64.encodeToString(salt, Base64.NO_WRAP))
            .apply()
        return salt
    }

    fun isValidPlainPin(pin: String?): Boolean {
        val clean = pin?.trim().orEmpty()
        return clean.length == 4 && clean.all(Char::isDigit)
    }

    fun isHashedPin(value: String?): Boolean {
        val clean = value?.trim().orEmpty()
        if (!clean.startsWith(HASH_PREFIX)) return false
        val rest = clean.removePrefix(HASH_PREFIX)
        val sep = rest.indexOf('$')
        if (sep <= 0 || sep >= rest.length - 1) return false
        val saltPart = rest.substring(0, sep)
        val hashPart = rest.substring(sep + 1)
        if (hashPart.contains('$') || hashPart.contains('|') || saltPart.contains('|')) return false
        return try {
            val salt = Base64.decode(saltPart, Base64.NO_WRAP)
            val hash = Base64.decode(hashPart, Base64.NO_WRAP)
            salt.isNotEmpty() && hash.size == PBKDF2_KEY_LENGTH_BITS / 8
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    fun sanitizePinOrHash(raw: String?): String {
        val clean = raw?.trim().orEmpty()
        return when {
            isHashedPin(clean) -> clean
            isValidPlainPin(clean) -> clean
            else -> ""
        }
    }

    fun normalizeForStorage(context: Context, rawPinOrHash: String?): String {
        val clean = rawPinOrHash?.trim().orEmpty()
        return when {
            clean.isEmpty() -> ""
            isHashedPin(clean) -> clean
            isValidPlainPin(clean) -> hashPin(context, clean)
            else -> ""
        }
    }

    fun hashPin(context: Context, plainPin: String): String {
        val clean = plainPin.trim()
        require(isValidPlainPin(clean)) { "PIN must be 4 digits" }
        val salt = getOrCreateInstallSalt(context)
        val derived = derivePbkdf2(clean.toCharArray(), salt)
        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        val hashB64 = Base64.encodeToString(derived, Base64.NO_WRAP)
        return "$HASH_PREFIX$saltB64$$hashB64"
    }

    fun verifyPin(candidate: String, storedCredential: String): Boolean {
        val cleanCandidate = candidate.trim()
        val cleanStored = storedCredential.trim()
        if (cleanCandidate.isEmpty() || cleanStored.isEmpty()) return false

        if (cleanStored.startsWith(HASH_PREFIX)) {
            if (!isHashedPin(cleanStored)) return false
            val rest = cleanStored.removePrefix(HASH_PREFIX)
            val sep = rest.indexOf('$')
            if (sep <= 0) return false
            return try {
                val salt = Base64.decode(rest.substring(0, sep), Base64.NO_WRAP)
                val expectedHash = Base64.decode(rest.substring(sep + 1), Base64.NO_WRAP)
                val candidateHash = derivePbkdf2(cleanCandidate.toCharArray(), salt)
                MessageDigest.isEqual(candidateHash, expectedHash)
            } catch (_: Exception) {
                false
            }
        }

        // Fallback constant-time comparison for unmigrated legacy plaintext 4-digit PINs
        if (!isValidPlainPin(cleanStored)) return false
        return MessageDigest.isEqual(
            cleanCandidate.toByteArray(Charsets.UTF_8),
            cleanStored.toByteArray(Charsets.UTF_8)
        )
    }

    private fun derivePbkdf2(chars: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(chars, salt, PBKDF2_ITERATIONS, PBKDF2_KEY_LENGTH_BITS)
        return try {
            SecretKeyFactory.getInstance(PBKDF2_ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    @Synchronized
    fun getLockoutStatus(context: Context, nowMs: Long = System.currentTimeMillis()): PinLockoutStatus {
        val sp = prefs(context)
        val attempts = sp.getInt(KEY_FAILED_ATTEMPTS, 0).coerceAtLeast(0)
        val level = sp.getInt(KEY_LOCKOUT_LEVEL, 0).coerceIn(0, LOCKOUT_DURATIONS_MS.size)
        var untilMs = sp.getLong(KEY_LOCKOUT_UNTIL_MS, 0L)
        if (untilMs > nowMs + MAX_LOCKOUT_MS) {
            untilMs = nowMs + MAX_LOCKOUT_MS
            sp.edit().putLong(KEY_LOCKOUT_UNTIL_MS, untilMs).apply()
        }
        val remaining = (untilMs - nowMs).coerceAtLeast(0L)
        return PinLockoutStatus(
            failedAttempts = attempts,
            lockoutLevel = level,
            lockoutUntilMs = untilMs,
            remainingMs = remaining
        )
    }

    @Synchronized
    fun recordFailedAttempt(context: Context, nowMs: Long = System.currentTimeMillis()): PinLockoutStatus {
        val sp = prefs(context)
        val current = getLockoutStatus(context, nowMs)
        if (current.isLockedOut) {
            return current
        }
        val nextAttempts = current.failedAttempts + 1
        var nextLevel = current.lockoutLevel
        var nextUntilMs = 0L

        if (current.lockoutLevel == 0) {
            if (nextAttempts >= MAX_WRONG_ATTEMPTS_BEFORE_LOCKOUT) {
                nextLevel = 1
                nextUntilMs = nowMs + LOCKOUT_DURATIONS_MS[0]
            }
        } else {
            val idx = current.lockoutLevel.coerceIn(0, LOCKOUT_DURATIONS_MS.lastIndex)
            nextLevel = (current.lockoutLevel + 1).coerceAtMost(LOCKOUT_DURATIONS_MS.size)
            nextUntilMs = nowMs + LOCKOUT_DURATIONS_MS[idx]
        }

        sp.edit()
            .putInt(KEY_FAILED_ATTEMPTS, nextAttempts)
            .putInt(KEY_LOCKOUT_LEVEL, nextLevel)
            .putLong(KEY_LOCKOUT_UNTIL_MS, nextUntilMs)
            .apply()

        val remaining = (nextUntilMs - nowMs).coerceAtLeast(0L)
        return PinLockoutStatus(
            failedAttempts = nextAttempts,
            lockoutLevel = nextLevel,
            lockoutUntilMs = nextUntilMs,
            remainingMs = remaining
        )
    }

    @Synchronized
    fun resetLockout(context: Context) {
        prefs(context).edit()
            .remove(KEY_FAILED_ATTEMPTS)
            .remove(KEY_LOCKOUT_LEVEL)
            .remove(KEY_LOCKOUT_UNTIL_MS)
            .apply()
    }

    fun formatLockoutCountdown(remainingMs: Long): String {
        val totalSeconds = ((remainingMs + 999L) / 1000L).coerceAtLeast(0L)
        val mins = totalSeconds / 60L
        val secs = totalSeconds % 60L
        return String.format(Locale.US, "%02d:%02d", mins, secs)
    }
}
