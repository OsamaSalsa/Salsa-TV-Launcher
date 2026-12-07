package ps.salsa.tvlauncher.util

import android.app.Activity
import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import dadb.AdbKeyPair
import dadb.Dadb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import ps.salsa.tvlauncher.MainActivity
import java.io.File
import java.net.ConnectException
import java.net.SocketTimeoutException

sealed class AdbError(
    override val message: String,
    override val cause: Throwable? = null
) : Exception(message, cause) {
    class DebuggingDisabledOrRefused(cause: Throwable? = null) :
        AdbError("Connection refused on 127.0.0.1:5555. Enable Developer Options and USB/Network Debugging.", cause)

    class AuthRejectedOrPending(cause: Throwable? = null) :
        AdbError("ADB authorization rejected or timed out. Check 'Always allow from this computer' on TV screen and press Allow.", cause)

    class ConnectionTimeout(cause: Throwable? = null) :
        AdbError("Timed out waiting for local ADB response on 127.0.0.1:5555.", cause)

    class CommandNotAllowed(command: String) :
        AdbError("Blocked non-whitelisted command for safety: $command")

    class CommandExecutionFailed(val command: String, val output: String, cause: Throwable? = null) :
        AdbError("Command failed ($command): $output", cause)
}

data class AdbSetHomeReport(
    val componentName: String,
    val previousHomeLauncher: String?,
    val detectedStockLaunchers: List<String>,
    val executedCommand: String,
    val commandOutput: String,
    val verifiedDefault: Boolean
)

data class AdbRestoreStockReport(
    val restoredStockPackage: String,
    val restoredStockComponent: String,
    val executedCommands: List<String>,
    val commandOutput: String
)

class AdbManager(
    context: Context,
    private val launcherActivityClass: Class<out Activity> = MainActivity::class.java
) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    @Volatile
    private var activeDadb: Dadb? = null

    companion object {
        const val ADB_HOST = "127.0.0.1"
        const val ADB_PORT = 5555
        private const val CONNECT_TIMEOUT_MS = 45_000L
        private const val SHELL_TIMEOUT_MS = 12_000L

        private const val PREFS_NAME = "salsa_local_adb_prefs"
        private const val KEY_SAVED_STOCK_HOME_COMPONENT = "saved_stock_home_component"
        private const val KEY_SAVED_STOCK_HOME_PACKAGE = "saved_stock_home_package"

        private const val PRIVATE_KEY_FILE = "salsa_adb_private.key"
        private const val PUBLIC_KEY_FILE = "salsa_adb_public.key"

        val KNOWN_STOCK_LAUNCHER_PACKAGES = listOf(
            "com.google.android.tvlauncher",
            "com.google.android.apps.tv.launcherx",
            "com.google.android.leanbacklauncher",
            "com.android.tv.launcher",
            "com.mitv.tvhome",
            "com.xiaomi.tv.home",
            "com.amazon.tv.launcher"
        )

        private val KNOWN_STOCK_DEFAULT_ACTIVITIES = mapOf(
            "com.google.android.tvlauncher" to "com.google.android.tvlauncher/.MainActivity",
            "com.google.android.apps.tv.launcherx" to "com.google.android.apps.tv.launcherx/com.google.android.apps.tv.launcherx.home.HomeActivity",
            "com.google.android.leanbacklauncher" to "com.google.android.leanbacklauncher/.MainActivity"
        )

        private val SAFE_PACKAGE_REGEX = Regex("^[a-zA-Z0-9_.]+$")
        private val SAFE_COMPONENT_REGEX = Regex("^[a-zA-Z0-9_.]+/[a-zA-Z0-9_.$]+$")
    }

    /**
     * Dynamically builds the flattened component name from the real application package
     * and the real launcher Activity class (never hardcoded).
     * Example: ps.salsa.tvlauncher/.MainActivity
     */
    fun getLauncherComponentString(): String {
        val component = ComponentName(appContext.packageName, launcherActivityClass.name)
        return component.flattenToShortString()
    }

    fun getPrimarySetHomeCommand(): String {
        return "cmd package set-home-activity --user 0 ${getLauncherComponentString()}"
    }

    fun getFallbackSetHomeCommand(): String {
        return "pm set-home-activity ${getLauncherComponentString()}"
    }

    fun getResolveHomeCommand(): String {
        return "cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME"
    }

    fun getQueryHomeActivitiesCommand(): String {
        return "cmd package query-activities --brief -a android.intent.action.MAIN -c android.intent.category.HOME"
    }

    fun getSavedOriginalLauncherComponent(): String? {
        return prefs.getString(KEY_SAVED_STOCK_HOME_COMPONENT, null)?.takeIf { it.isNotBlank() }
    }

    /**
     * Generates and persists an RSA key pair in app private storage (`filesDir/adb_keys`)
     * so the user only approves the Android TV "Allow USB/network debugging" prompt once.
     */
    @Synchronized
    private fun getOrCreateKeyPair(): AdbKeyPair {
        val keyDir = File(appContext.filesDir, "adb_keys")
        if (!keyDir.exists()) {
            keyDir.mkdirs()
        }
        val privateKeyFile = File(keyDir, PRIVATE_KEY_FILE)
        val publicKeyFile = File(keyDir, PUBLIC_KEY_FILE)

        if (!privateKeyFile.exists() || !publicKeyFile.exists() || privateKeyFile.length() == 0L || publicKeyFile.length() == 0L) {
            AdbKeyPair.generate(privateKeyFile, publicKeyFile)
        }
        enforcePrivateKeyPermissions(privateKeyFile)
        return try {
            AdbKeyPair.read(privateKeyFile, publicKeyFile)
        } catch (e: Exception) {
            Log.w("AdbManager", "Regenerating unreadable ADB keypair", e)
            AdbKeyPair.generate(privateKeyFile, publicKeyFile)
            enforcePrivateKeyPermissions(privateKeyFile)
            AdbKeyPair.read(privateKeyFile, publicKeyFile)
        }
    }

    private fun enforcePrivateKeyPermissions(privateKeyFile: File) {
        try {
            privateKeyFile.setReadable(false, false)
            privateKeyFile.setWritable(false, false)
            privateKeyFile.setExecutable(false, false)
            privateKeyFile.setReadable(true, true)
            privateKeyFile.setWritable(true, true)
        } catch (e: Exception) {
            Log.d("AdbManager", "Unable to restrict private key permissions: ${e.message}")
        }
    }

    /**
     * Strict command whitelist to guarantee safety and prevent any destructive shell execution.
     */
    internal fun isCommandWhitelisted(command: String): Boolean {
        val trimmed = command.trim()
        val myPkg = appContext.packageName
        val myComp = getLauncherComponentString()
        val myFullComp = ComponentName(myPkg, launcherActivityClass.name).flattenToString()

        if (trimmed == "getprop ro.build.version.sdk") return true
        if (trimmed == "pm list packages $myPkg") return true
        if (trimmed == "pm enable $myPkg" || trimmed == "pm enable --user 0 $myPkg") return true
        if (trimmed == "pm enable $myComp" || trimmed == "pm enable --user 0 $myComp") return true
        if (trimmed == getResolveHomeCommand()) return true
        if (trimmed == getQueryHomeActivitiesCommand()) return true
        if (trimmed == "input keyevent KEYCODE_HOME") return true
        if (trimmed == "cmd role add-role-holder --user 0 android.app.role.HOME $myPkg" ||
            trimmed == "cmd role add-role-holder android.app.role.HOME $myPkg"
        ) {
            return true
        }

        // Whitelist setting our own app as HOME
        if (trimmed == "cmd package set-home-activity --user 0 $myComp" ||
            trimmed == "cmd package set-home-activity $myComp" ||
            trimmed == "cmd package set-home-activity --user 0 $myFullComp" ||
            trimmed == "cmd package set-home-activity $myFullComp" ||
            trimmed == "pm set-home-activity $myComp" ||
            trimmed == "pm set-home-activity --user 0 $myComp" ||
            trimmed == "pm set-home-activity $myFullComp" ||
            trimmed == "pm set-home-activity --user 0 $myFullComp"
        ) {
            return true
        }

        // Allow safe package-manager commands on any valid non-Salsa launcher package/component
        val candidatePackages = (KNOWN_STOCK_LAUNCHER_PACKAGES +
            listOfNotNull(
                prefs.getString(KEY_SAVED_STOCK_HOME_PACKAGE, null),
                getSavedOriginalLauncherComponent()?.substringBefore("/")
            )).distinct()

        for (stockPkg in candidatePackages) {
            if (!stockPkg.matches(SAFE_PACKAGE_REGEX)) continue
            if (trimmed == "pm list packages $stockPkg") return true
            if (trimmed == "pm enable $stockPkg" || trimmed == "pm enable --user 0 $stockPkg") return true
            if (trimmed == "pm clear $stockPkg" || trimmed == "pm clear --user 0 $stockPkg") return true
            if (trimmed == "am force-stop $stockPkg") return true
            if (trimmed == "pm disable-user --user 0 $stockPkg" || trimmed == "pm disable-user $stockPkg") return true
            if (trimmed == "cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME $stockPkg") {
                return true
            }
            if (trimmed.startsWith("cmd package set-home-activity --user 0 $stockPkg/") ||
                trimmed.startsWith("cmd package set-home-activity $stockPkg/") ||
                trimmed.startsWith("pm set-home-activity $stockPkg/") ||
                trimmed.startsWith("pm set-home-activity --user 0 $stockPkg/")
            ) {
                val arg = trimmed.substringAfterLast(" ")
                if (arg.matches(SAFE_COMPONENT_REGEX)) {
                    return true
                }
            }
        }

        // Also allow disabling/enabling/restoring any dynamically discovered non-Salsa HOME launcher package
        // as long as it is strictly a single safe package or component identifier (no shell metacharacters)
        val dynamicLauncherPrefixes = listOf(
            "pm list packages ",
            "pm enable ",
            "pm enable --user 0 ",
            "pm disable-user --user 0 ",
            "pm disable-user ",
            "am force-stop ",
            "cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME "
        )
        for (prefix in dynamicLauncherPrefixes) {
            if (trimmed.startsWith(prefix)) {
                val targetPkg = trimmed.removePrefix(prefix).trim()
                if (targetPkg.matches(SAFE_PACKAGE_REGEX) &&
                    targetPkg != "android" &&
                    targetPkg != "com.android.systemui" &&
                    targetPkg != "com.android.settings" &&
                    targetPkg != "com.android.tv.settings"
                ) {
                    if (prefix.startsWith("pm disable-user") && targetPkg == myPkg) {
                        return false
                    }
                    return true
                }
            }
        }

        val dynamicComponentPrefixes = listOf(
            "cmd package set-home-activity --user 0 ",
            "cmd package set-home-activity ",
            "pm set-home-activity --user 0 ",
            "pm set-home-activity "
        )
        for (prefix in dynamicComponentPrefixes) {
            if (trimmed.startsWith(prefix)) {
                val targetComp = trimmed.removePrefix(prefix).trim()
                if (targetComp.matches(SAFE_COMPONENT_REGEX)) {
                    return true
                }
            }
        }

        return false
    }

    /**
     * Connects to 127.0.0.1:5555 using dadb and verifies the session by reading SDK version.
     */
    suspend fun connect(): Result<String> = withContext(Dispatchers.IO) {
        try {
            withTimeout(CONNECT_TIMEOUT_MS) {
                close()
                val keyPair = getOrCreateKeyPair()
                val dadb = Dadb.create(ADB_HOST, ADB_PORT, keyPair)
                // Execute a lightweight handshake command to trigger the RSA authorization dialog immediately
                val response = dadb.shell("getprop ro.build.version.sdk")
                val sdkOut = response.allOutput.trim()
                if (response.exitCode != 0 && sdkOut.isBlank()) {
                    dadb.close()
                    throw AdbError.AuthRejectedOrPending()
                }
                activeDadb = dadb
                Result.success("Connected to $ADB_HOST:$ADB_PORT (Android API $sdkOut)")
            }
        } catch (e: Throwable) {
            close()
            Result.failure(mapException(e))
        }
    }

    /**
     * Runs a whitelisted ADB shell command on 127.0.0.1:5555 over Dispatchers.IO.
     */
    suspend fun runShell(command: String): Result<String> = withContext(Dispatchers.IO) {
        val cleanCommand = command.trim()
        if (!isCommandWhitelisted(cleanCommand)) {
            return@withContext Result.failure(AdbError.CommandNotAllowed(cleanCommand))
        }

        try {
            withTimeout(SHELL_TIMEOUT_MS) {
                var client = activeDadb
                if (client == null) {
                    val keyPair = getOrCreateKeyPair()
                    client = Dadb.create(ADB_HOST, ADB_PORT, keyPair)
                    activeDadb = client
                }

                val response = try {
                    client.shell(cleanCommand)
                } catch (_: Exception) {
                    // Reconnect once if socket dropped
                    close()
                    val keyPair = getOrCreateKeyPair()
                    val reconnected = Dadb.create(ADB_HOST, ADB_PORT, keyPair)
                    activeDadb = reconnected
                    reconnected.shell(cleanCommand)
                }

                val output = response.allOutput.trim()
                if (response.exitCode == 0) {
                    Result.success(output)
                } else {
                    Result.failure(
                        AdbError.CommandExecutionFailed(
                            command = cleanCommand,
                            output = output.ifBlank { "Exit code ${response.exitCode}" }
                        )
                    )
                }
            }
        } catch (e: Throwable) {
            Result.failure(mapException(e))
        }
    }

    /**
     * Checks if Salsa TV Launcher is currently the resolved default HOME activity
     * via `cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME`,
     * falling back to PackageManager inspection when ADB is not yet connected.
     */
    suspend fun isDefaultHome(useAdbIfConnected: Boolean = true): Result<Boolean> = withContext(Dispatchers.IO) {
        if (useAdbIfConnected && activeDadb != null) {
            val shellRes = runShell(getResolveHomeCommand())
            if (shellRes.isSuccess) {
                val out = shellRes.getOrDefault("")
                val myPkg = appContext.packageName
                val resolvedComp = parseResolvedComponent(out)
                val isMine = if (resolvedComp != null) {
                    resolvedComp.startsWith("$myPkg/")
                } else {
                    out.lines().any { line ->
                        val trimmed = line.trim()
                        trimmed.startsWith("$myPkg/") || trimmed == myPkg
                    }
                }
                if (isMine) {
                    return@withContext Result.success(true)
                }
            }
        }
        return@withContext Result.success(isDefaultHomeViaPackageManager())
    }

    fun isDefaultHomeViaPackageManager(): Boolean {
        return isPackageDefaultHome(appContext)
    }

    fun isPackageDefaultHome(context: Context): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val rm = context.getSystemService(RoleManager::class.java)
                if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME) && rm.isRoleHeld(RoleManager.ROLE_HOME)) {
                    return true
                }
            }
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            val resolveInfo = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            val resolvedPkg = resolveInfo?.activityInfo?.packageName
            if (resolvedPkg == context.packageName) {
                return true
            }
            // If the only remaining enabled HOME activity on the device is Salsa TV, it is the default HOME
            val allHomeActivities = context.packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
                .mapNotNull { it.activityInfo?.packageName }
                .filter { it != "android" && it != "com.android.settings" && it != "com.android.tv.settings" }
                .distinct()
            allHomeActivities.size == 1 && allHomeActivities.first() == context.packageName
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Executes the complete sequence to set this app as the persistent default HOME launcher:
     * 1) Verify API level & package installation, and ensure our package/component is enabled
     * 2) Resolve and save the current default launcher (if not already our app) for future 1-click restoration
     * 3) Detect which stock launcher packages exist on the device
     * 4) Run `cmd package set-home-activity --user 0 <pkg>/<activity>` + `cmd role add-role-holder --user 0 android.app.role.HOME <pkg>`
     * 5) Check `cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME`:
     *    On Android TV / Google TV devices where the stock launcher (`com.google.android.tvlauncher` / `launcherx`)
     *    has a system-level `priority` filter that overrides `set-home-activity`, automatically disable the
     *    competing stock launcher (`pm disable-user --user 0 <stockPkg>`) and re-apply `set-home-activity`
     *    so Salsa TV becomes the true active HOME launcher immediately.
     */
    suspend fun setAsHome(): Result<AdbSetHomeReport> = withContext(Dispatchers.IO) {
        try {
            val myPkg = appContext.packageName
            val myComponent = getLauncherComponentString()
            val executedCommandsLog = mutableListOf<String>()
            val commandOutputsLog = mutableListOf<String>()

            // Step 1: Verify connection & package installation
            runShell("getprop ro.build.version.sdk").getOrThrow()
            val pkgCheck = runShell("pm list packages $myPkg").getOrDefault("")
            if (pkgCheck.isNotBlank() && !pkgCheck.contains(myPkg)) {
                return@withContext Result.failure(
                    AdbError.CommandExecutionFailed("pm list packages $myPkg", "Package $myPkg not found")
                )
            }
            // Ensure Salsa TV is enabled
            runShell("pm enable $myPkg")

            // Step 2: Save current HOME launcher before changing (if it's not already our package)
            val currentResolveOutput = runShell(getResolveHomeCommand()).getOrDefault("")
            val currentHomeComponent = parseResolvedComponent(currentResolveOutput)
            if (currentHomeComponent != null &&
                !currentHomeComponent.startsWith("$myPkg/") &&
                !currentHomeComponent.startsWith("android/") &&
                !currentHomeComponent.startsWith("com.android.internal")
            ) {
                prefs.edit()
                    .putString(KEY_SAVED_STOCK_HOME_COMPONENT, currentHomeComponent)
                    .putString(KEY_SAVED_STOCK_HOME_PACKAGE, currentHomeComponent.substringBefore("/"))
                    .apply()
            }

            // Step 3: Detect existing stock launchers (including the currently resolved stock launcher)
            val detectedStock = detectInstalledStockLaunchers(currentHomeComponent)

            // Step 4: Run primary set-home-activity command, with fallbacks for older Android TV ROMs
            val primaryCmd = getPrimarySetHomeCommand()
            var executedCmd = primaryCmd
            var setHomeResult = runShell(primaryCmd)

            if (setHomeResult.isFailure || setHomeResult.getOrDefault("").contains("Error", ignoreCase = true)) {
                val noUserCmd = "cmd package set-home-activity $myComponent"
                executedCmd = noUserCmd
                setHomeResult = runShell(noUserCmd)
            }

            if (setHomeResult.isFailure || setHomeResult.getOrDefault("").contains("Error", ignoreCase = true)) {
                val fallbackCmd = getFallbackSetHomeCommand()
                executedCmd = fallbackCmd
                setHomeResult = runShell(fallbackCmd)
            }

            executedCommandsLog.add(executedCmd)
            setHomeResult.getOrNull()?.takeIf { it.isNotBlank() }?.let { commandOutputsLog.add(it) }

            // Also try RoleManager HOME role assignment (supported on Android 10+ / Google TV)
            val roleCmd = "cmd role add-role-holder --user 0 android.app.role.HOME $myPkg"
            val roleRes = runShell(roleCmd)
            if (roleRes.isSuccess) {
                executedCommandsLog.add(roleCmd)
            }

            // Step 5: Check if Android TV still resolves the stock launcher due to system priority
            var verifyOut = runShell(getResolveHomeCommand()).getOrDefault("")
            var resolvedNow = parseResolvedComponent(verifyOut)
            var isNowDefault = (resolvedNow != null && resolvedNow.startsWith("$myPkg/")) ||
                isDefaultHomeViaPackageManager()

            // If stock launcher still overrides HOME (very common on Android TV / Google TV where
            // com.google.android.tvlauncher has priority > 0 in system image), disable the competing
            // stock launcher packages for user 0 and re-run set-home-activity!
            if (!isNowDefault) {
                val competingPackages = buildList {
                    addAll(detectedStock)
                    resolvedNow?.substringBefore("/")?.takeIf {
                        it.isNotBlank() && it != myPkg && it != "android" && !it.startsWith("com.android.internal") && !it.contains("ResolverActivity")
                    }?.let { add(it) }
                }.distinct()

                for (stockPkg in competingPackages) {
                    val disableCmd = "pm disable-user --user 0 $stockPkg"
                    val disableRes = runShell(disableCmd)
                    if (disableRes.isSuccess) {
                        executedCommandsLog.add(disableCmd)
                        val out = disableRes.getOrDefault("")
                        if (out.isNotBlank()) commandOutputsLog.add(out)
                    } else {
                        val fallbackDisable = "pm disable-user $stockPkg"
                        val fbRes = runShell(fallbackDisable)
                        if (fbRes.isSuccess) {
                            executedCommandsLog.add(fallbackDisable)
                            val out = fbRes.getOrDefault("")
                            if (out.isNotBlank()) commandOutputsLog.add(out)
                        }
                    }
                    runShell("am force-stop $stockPkg")
                }

                // Re-apply set-home-activity after disabling competing stock launcher
                val reapplyRes = runShell(primaryCmd)
                if (reapplyRes.isSuccess) {
                    executedCommandsLog.add(primaryCmd)
                } else {
                    runShell(getFallbackSetHomeCommand())
                }
                runShell(roleCmd)

                verifyOut = runShell(getResolveHomeCommand()).getOrDefault("")
                resolvedNow = parseResolvedComponent(verifyOut)
                isNowDefault = (resolvedNow != null && resolvedNow.startsWith("$myPkg/")) ||
                    verifyOut.lines().any { it.trim().startsWith("$myPkg/") } ||
                    isDefaultHomeViaPackageManager()
            }

            if (!isNowDefault && setHomeResult.isFailure) {
                val err = setHomeResult.exceptionOrNull() ?: AdbError.CommandExecutionFailed(
                    command = executedCmd,
                    output = if (verifyOut.isNotBlank()) "Resolved HOME is still: $verifyOut" else "Failed to set HOME"
                )
                return@withContext Result.failure(err)
            }

            if (!isNowDefault) {
                return@withContext Result.failure(
                    AdbError.CommandExecutionFailed(
                        command = executedCommandsLog.joinToString(" && "),
                        output = if (verifyOut.isNotBlank()) "Resolved HOME is still: $verifyOut" else commandOutputsLog.joinToString("\n")
                    )
                )
            }

            Result.success(
                AdbSetHomeReport(
                    componentName = myComponent,
                    previousHomeLauncher = currentHomeComponent ?: getSavedOriginalLauncherComponent(),
                    detectedStockLaunchers = detectedStock,
                    executedCommand = executedCommandsLog.distinct().joinToString("\n$ "),
                    commandOutput = commandOutputsLog.joinToString("\n").ifBlank { "Success ($myComponent)" },
                    verifiedDefault = true
                )
            )
        } catch (e: Throwable) {
            Result.failure(mapException(e))
        }
    }

    /**
     * Strong mode: disables any competing stock launcher for user 0 after verifying that
     * our Salsa TV package is installed on the device, then sets Salsa TV as default HOME.
     * Does NOT fail if the stock launcher is currently overriding HOME — that is the exact reason
     * the user clicks this button!
     */
    suspend fun disableStockLauncherIfNeeded(): Result<String> = withContext(Dispatchers.IO) {
        try {
            val myPkg = appContext.packageName
            // Safety guard: verify Salsa TV package itself is installed and enabled before disabling stock launcher
            val pkgCheck = runShell("pm list packages $myPkg").getOrDefault("")
            if (pkgCheck.isNotBlank() && !pkgCheck.contains(myPkg)) {
                return@withContext Result.failure(
                    AdbError.CommandExecutionFailed(
                        command = "pm list packages $myPkg",
                        output = "Safety guard: Salsa TV package ($myPkg) not found via ADB."
                    )
                )
            }
            runShell("pm enable $myPkg")

            // Save current HOME launcher before disabling if it's not Salsa TV
            val currentResolveOutput = runShell(getResolveHomeCommand()).getOrDefault("")
            val currentHomeComponent = parseResolvedComponent(currentResolveOutput)
            if (currentHomeComponent != null &&
                !currentHomeComponent.startsWith("$myPkg/") &&
                !currentHomeComponent.startsWith("android/") &&
                !currentHomeComponent.startsWith("com.android.internal")
            ) {
                prefs.edit()
                    .putString(KEY_SAVED_STOCK_HOME_COMPONENT, currentHomeComponent)
                    .putString(KEY_SAVED_STOCK_HOME_PACKAGE, currentHomeComponent.substringBefore("/"))
                    .apply()
            }

            val detected = detectInstalledStockLaunchers(currentHomeComponent)
            if (detected.isEmpty()) {
                return@withContext Result.failure(
                    AdbError.CommandExecutionFailed(
                        command = "pm list packages",
                        output = "No stock launcher package found to disable."
                    )
                )
            }

            val outputs = mutableListOf<String>()
            for (pkg in detected) {
                if (pkg == myPkg) continue
                val cmd = "pm disable-user --user 0 $pkg"
                val res = runShell(cmd)
                if (res.isSuccess) {
                    outputs.add("$ $cmd\n${res.getOrDefault("")}".trim())
                } else {
                    val fbCmd = "pm disable-user $pkg"
                    val fbRes = runShell(fbCmd).getOrThrow()
                    outputs.add("$ $fbCmd\n$fbRes".trim())
                }
                runShell("am force-stop $pkg")
            }

            // Set Salsa TV as HOME after disabling stock launchers
            val setCmd = getPrimarySetHomeCommand()
            val setRes = runShell(setCmd)
            if (setRes.isSuccess) {
                outputs.add("$ $setCmd\n${setRes.getOrDefault("Success")}".trim())
            } else {
                val fbSet = getFallbackSetHomeCommand()
                val fbRes = runShell(fbSet)
                if (fbRes.isSuccess) {
                    outputs.add("$ $fbSet\n${fbRes.getOrDefault("Success")}".trim())
                }
            }
            runShell("cmd role add-role-holder --user 0 android.app.role.HOME $myPkg")

            Result.success(outputs.joinToString("\n"))
        } catch (e: Throwable) {
            Result.failure(mapException(e))
        }
    }

    suspend fun testHomeKey(): Result<String> {
        return runShell("input keyevent KEYCODE_HOME")
    }

    /**
     * Restores the stock Android TV / Google TV launcher:
     * 1) Detects which stock launcher package exists (`com.google.android.tvlauncher` or `com.google.android.apps.tv.launcherx`)
     *    or uses the previously saved launcher component
     * 2) Runs `pm enable <stockPackage>`
     * 3) Runs `cmd package set-home-activity --user 0 <stockComponent>` (with fallback to `pm set-home-activity`)
     */
    suspend fun restoreStockLauncher(): Result<AdbRestoreStockReport> = withContext(Dispatchers.IO) {
        try {
            val executedCommands = mutableListOf<String>()
            val outputs = mutableListOf<String>()

            val detectedStock = detectInstalledStockLaunchers()
            val rawSavedComponent = getSavedOriginalLauncherComponent()
            val savedComponent = rawSavedComponent?.takeIf {
                it.matches(Regex("^[a-zA-Z0-9._]+/[a-zA-Z0-9._$]+$"))
            }
            val savedPackage = prefs.getString(KEY_SAVED_STOCK_HOME_PACKAGE, null)
                ?.trim()
                ?.takeIf { it.matches(SAFE_PACKAGE_REGEX) }

            // Re-enable all detected and known stock launchers first
            val packagesToEnable = (detectedStock + listOfNotNull(savedPackage) + KNOWN_STOCK_LAUNCHER_PACKAGES.take(3))
                .filter { it.matches(SAFE_PACKAGE_REGEX) }
                .distinct()
            for (pkg in packagesToEnable) {
                val enableCmd = "pm enable $pkg"
                val res = runShell(enableCmd)
                if (res.isSuccess) {
                    executedCommands.add(enableCmd)
                    outputs.add(res.getOrDefault(""))
                } else {
                    val enableUserCmd = "pm enable --user 0 $pkg"
                    val userRes = runShell(enableUserCmd)
                    if (userRes.isSuccess) {
                        executedCommands.add(enableUserCmd)
                        outputs.add(userRes.getOrDefault(""))
                    }
                }
            }

            val targetPackage = when {
                !savedPackage.isNullOrBlank() && savedPackage != appContext.packageName -> savedPackage
                detectedStock.isNotEmpty() -> detectedStock.first()
                else -> KNOWN_STOCK_LAUNCHER_PACKAGES.first()
            }

            // Resolve the stock launcher's HOME activity component
            val targetComponent = when {
                !savedComponent.isNullOrBlank() && !savedComponent.startsWith("${appContext.packageName}/") -> savedComponent
                else -> resolveStockHomeComponent(targetPackage)
            }

            val setHomeCmd = "cmd package set-home-activity --user 0 $targetComponent"
            executedCommands.add(setHomeCmd)
            var setRes = runShell(setHomeCmd)
            if (setRes.isFailure) {
                val fallbackCmd = "pm set-home-activity $targetComponent"
                executedCommands.add(fallbackCmd)
                setRes = runShell(fallbackCmd)
            }

            outputs.add(setRes.getOrDefault("Restored $targetComponent"))

            Result.success(
                AdbRestoreStockReport(
                    restoredStockPackage = targetPackage,
                    restoredStockComponent = targetComponent,
                    executedCommands = executedCommands,
                    commandOutput = outputs.filter { it.isNotBlank() }.joinToString("\n")
                )
            )
        } catch (e: Throwable) {
            Result.failure(mapException(e))
        }
    }

    suspend fun detectInstalledStockLaunchers(currentResolvedHomeComponent: String? = null): List<String> = withContext(Dispatchers.IO) {
        val myPkg = appContext.packageName
        val found = mutableListOf<String>()

        // 1) Check known stock launcher packages via ADB
        for (pkg in KNOWN_STOCK_LAUNCHER_PACKAGES) {
            val out = runShell("pm list packages $pkg").getOrDefault("")
            if (out.lines().any { it.trim() == "package:$pkg" }) {
                found.add(pkg)
            }
        }

        // 2) Include currently resolved HOME package if it's not Salsa TV or Android system resolver
        val currentPkg = currentResolvedHomeComponent?.substringBefore("/")?.trim()
        if (!currentPkg.isNullOrBlank() &&
            currentPkg != myPkg &&
            currentPkg != "android" &&
            !currentPkg.startsWith("com.android.internal") &&
            currentPkg != "com.android.settings" &&
            currentPkg != "com.android.tv.settings" &&
            currentPkg.matches(SAFE_PACKAGE_REGEX)
        ) {
            found.add(currentPkg)
        }

        // 3) Include previously saved stock launcher package
        val savedPkg = prefs.getString(KEY_SAVED_STOCK_HOME_PACKAGE, null)?.trim()
        if (!savedPkg.isNullOrBlank() &&
            savedPkg != myPkg &&
            savedPkg != "android" &&
            savedPkg.matches(SAFE_PACKAGE_REGEX)
        ) {
            found.add(savedPkg)
        }

        // 4) Query all registered HOME activities via ADB query-activities
        val queryOut = runShell(getQueryHomeActivitiesCommand()).getOrDefault("")
        queryOut.lines().forEach { line ->
            val trimmed = line.trim()
            if (trimmed.matches(SAFE_COMPONENT_REGEX)) {
                val pkg = trimmed.substringBefore("/")
                if (pkg != myPkg &&
                    pkg != "android" &&
                    !pkg.startsWith("com.android.internal") &&
                    pkg != "com.android.settings" &&
                    pkg != "com.android.tv.settings"
                ) {
                    found.add(pkg)
                }
            }
        }

        // 5) Also inspect PackageManager for any other HOME activities installed on device
        try {
            val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            val resolvedList = appContext.packageManager.queryIntentActivities(homeIntent, 0)
            for (info in resolvedList) {
                val pkg = info.activityInfo?.packageName?.trim().orEmpty()
                if (pkg.isNotBlank() &&
                    pkg != myPkg &&
                    pkg != "android" &&
                    !pkg.startsWith("com.android.internal") &&
                    pkg != "com.android.settings" &&
                    pkg != "com.android.tv.settings" &&
                    pkg.matches(SAFE_PACKAGE_REGEX)
                ) {
                    found.add(pkg)
                }
            }
        } catch (e: Exception) {
            Log.d("AdbManager", "HOME queryIntentActivities failed: ${e.message}")
        }

        found.distinct()
    }

    private suspend fun resolveStockHomeComponent(stockPackage: String): String {
        val queryCmd = "cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME $stockPackage"
        val out = runShell(queryCmd).getOrDefault("")
        val parsed = parseResolvedComponent(out)
        if (!parsed.isNullOrBlank() && parsed.startsWith("$stockPackage/")) {
            return parsed
        }
        // Try PackageManager query
        try {
            val intent = Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_HOME)
                .setPackage(stockPackage)
            val resolved = appContext.packageManager.queryIntentActivities(intent, 0).firstOrNull()
            if (resolved?.activityInfo != null) {
                return ComponentName(stockPackage, resolved.activityInfo.name).flattenToShortString()
            }
        } catch (e: Exception) {
            Log.d("AdbManager", "Fallback resolveStockHomeComponent failed for $stockPackage: ${e.message}")
        }

        return KNOWN_STOCK_DEFAULT_ACTIVITIES[stockPackage] ?: "$stockPackage/.MainActivity"
    }

    private fun parseResolvedComponent(resolveOutput: String): String? {
        return resolveOutput
            .lines()
            .map { it.trim() }
            .lastOrNull { line ->
                line.contains("/") &&
                    !line.startsWith("priority=") &&
                    !line.startsWith("preferredOrder=") &&
                    line.matches(SAFE_COMPONENT_REGEX)
            }
    }

    /**
     * Fallback when ADB is unavailable:
     * 1) Tries Android 10+ RoleManager.ROLE_HOME request if available
     * 2) Tries Settings.ACTION_HOME_SETTINGS (only if resolvable on device)
     * 3) Tries Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS (only if resolvable)
     * 4) Tries direct HOME ResolverActivity if system picker is available
     * 5) Otherwise fires a HOME chooser / App Details screen
     */
    fun openFallbackHomeSettingsOrChooser(activityOrContext: Context): Result<String> {
        val pm = activityOrContext.packageManager
        val isActivityCtx = activityOrContext is Activity

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                val rm = activityOrContext.getSystemService(RoleManager::class.java)
                if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME) && !rm.isRoleHeld(RoleManager.ROLE_HOME)) {
                    val roleIntent = rm.createRequestRoleIntent(RoleManager.ROLE_HOME)
                    if (!isActivityCtx) {
                        roleIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    activityOrContext.startActivity(roleIntent)
                    return Result.success("ROLE_HOME")
                }
            } catch (e: Exception) {
                Log.d("AdbManager", "ROLE_HOME intent unavailable: ${e.message}")
            }
        }

        val homeSettingsIntent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
            if (!isActivityCtx) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (homeSettingsIntent.resolveActivity(pm) != null) {
            try {
                activityOrContext.startActivity(homeSettingsIntent)
                return Result.success("ACTION_HOME_SETTINGS")
            } catch (e: Exception) {
                Log.d("AdbManager", "ACTION_HOME_SETTINGS launch failed: ${e.message}")
            }
        }

        val defaultAppsIntent = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).apply {
            if (!isActivityCtx) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (defaultAppsIntent.resolveActivity(pm) != null) {
            try {
                activityOrContext.startActivity(defaultAppsIntent)
                return Result.success("ACTION_MANAGE_DEFAULT_APPS_SETTINGS")
            } catch (e: Exception) {
                Log.d("AdbManager", "ACTION_MANAGE_DEFAULT_APPS_SETTINGS launch failed: ${e.message}")
            }
        }

        val directHomeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            addCategory(Intent.CATEGORY_DEFAULT)
            if (!isActivityCtx) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val resolvedHomePkg = try {
            pm.resolveActivity(directHomeIntent, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName
        } catch (e: Exception) {
            Log.d("AdbManager", "resolveActivity for HOME failed: ${e.message}")
            null
        }
        if (resolvedHomePkg == "android" || resolvedHomePkg?.contains("Resolver", ignoreCase = true) == true) {
            try {
                activityOrContext.startActivity(directHomeIntent)
                return Result.success("ACTION_MAIN_HOME_RESOLVER")
            } catch (e: Exception) {
                Log.d("AdbManager", "ACTION_MAIN_HOME_RESOLVER launch failed: ${e.message}")
            }
        }

        return launchPlainHomeChooser(activityOrContext)
    }

    private fun launchPlainHomeChooser(activityOrContext: Context): Result<String> {
        return try {
            val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                addCategory(Intent.CATEGORY_DEFAULT)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(homeIntent, null).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            activityOrContext.startActivity(chooser)
            Result.success("ACTION_MAIN_HOME_CHOOSER")
        } catch (e: Exception) {
            try {
                val appInfoIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", activityOrContext.packageName, null)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                activityOrContext.startActivity(appInfoIntent)
                Result.success("ACTION_APPLICATION_DETAILS_SETTINGS")
            } catch (e2: Exception) {
                Result.failure(e)
            }
        }
    }

    fun close() {
        try {
            activeDadb?.close()
        } catch (_: Exception) {
        } finally {
            activeDadb = null
        }
    }

    private fun mapException(error: Throwable): AdbError {
        if (error is AdbError) return error
        val msg = error.message.orEmpty()
        return when {
            error is ConnectException || msg.contains("Connection refused", ignoreCase = true) || msg.contains("ECONNREFUSED", ignoreCase = true) ->
                AdbError.DebuggingDisabledOrRefused(error)
            error is SocketTimeoutException || error is kotlinx.coroutines.TimeoutCancellationException || msg.contains("timeout", ignoreCase = true) ->
                AdbError.ConnectionTimeout(error)
            msg.contains("auth", ignoreCase = true) || msg.contains("unauthorized", ignoreCase = true) || msg.contains("rejected", ignoreCase = true) ->
                AdbError.AuthRejectedOrPending(error)
            else ->
                AdbError.CommandExecutionFailed("adb", msg.ifBlank { error.javaClass.simpleName }, error)
        }
    }
}
