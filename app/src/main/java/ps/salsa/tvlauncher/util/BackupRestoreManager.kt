package ps.salsa.tvlauncher.util

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.annotation.RequiresApi
import ps.salsa.tvlauncher.data.IptvRepository
import ps.salsa.tvlauncher.data.local.LauncherPreferences
import ps.salsa.tvlauncher.data.weather.WeatherPreferencesStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File

object BackupRestoreManager {

    const val BACKUP_FILE_NAME = "salsa_tv_backup.json"
    private const val CURRENT_SCHEMA_VERSION = 2
    private const val MAX_BACKUP_BYTES = 5 * 1024 * 1024 // 5 MB safety cap

    data class DiscoveredBackupFile(
        val id: String,
        val displayName: String,
        val locationLabel: String,
        val appVersion: String,
        val timestampMs: Long,
        val profileCount: Int,
        val playlistCount: Int,
        val channelCount: Int,
        val filePath: String? = null,
        val contentUri: Uri? = null
    )

    private fun getCandidateFiles(context: Context, fileName: String = BACKUP_FILE_NAME): List<File> {
        val candidates = mutableListOf<File>()
        try {
            val publicDownloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (publicDownloads != null) {
                candidates.add(File(publicDownloads, fileName))
            }
        } catch (e: Exception) {
            Log.d("BackupRestoreManager", "Public Downloads unavailable: ${e.message}")
        }
        try {
            val appDownloads = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            if (appDownloads != null) {
                candidates.add(File(appDownloads, fileName))
            }
        } catch (e: Exception) {
            Log.d("BackupRestoreManager", "App external Downloads unavailable: ${e.message}")
        }
        candidates.add(File(context.filesDir, fileName))
        return candidates.distinctBy { it.absolutePath }
    }

    private fun isBackupFileName(name: String?): Boolean {
        val clean = name?.trim()?.lowercase() ?: return false
        return clean.startsWith("salsa_tv_backup") && clean.endsWith(".json")
    }

    private fun sanitizeJsonContent(raw: String): String {
        return raw.trimStart('\uFEFF').trim()
    }

    private fun jsonMapToObject(source: Map<String, Any>): JSONObject {
        val jsonObj = JSONObject()
        for ((key, value) in source) {
            when (value) {
                is Collection<*> -> {
                    val arr = JSONArray()
                    value.forEach { item -> if (item != null) arr.put(item.toString()) }
                    jsonObj.put(key, arr)
                }
                else -> jsonObj.put(key, value)
            }
        }
        return jsonObj
    }

    private fun jsonObjectToMap(obj: JSONObject): LinkedHashMap<String, Any?> {
        val map = linkedMapOf<String, Any?>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val raw = obj.get(key)
            if (raw is JSONArray) {
                val list = mutableListOf<String>()
                for (i in 0 until raw.length()) {
                    list.add(raw.optString(i))
                }
                map[key] = list.toSet()
            } else {
                map[key] = raw
            }
        }
        return map
    }

    fun createBackupJson(
        prefsMap: Map<String, Any>,
        playlists: List<ps.salsa.tvlauncher.data.model.IptvPlaylist>
    ): String = buildBackupJson(
        prefsMap = prefsMap,
        weatherPrefsMap = emptyMap(),
        playlists = playlists,
        channels = emptyList()
    )

    private fun buildBackupJson(
        prefsMap: Map<String, Any>,
        weatherPrefsMap: Map<String, Any>,
        playlists: List<ps.salsa.tvlauncher.data.model.IptvPlaylist>,
        channels: List<IptvRepository.BackupIptvChannel>
    ): String {
        val root = JSONObject()
        root.put("app", "Salsa TV Launcher")
        root.put("schemaVersion", CURRENT_SCHEMA_VERSION)
        root.put("appVersion", ps.salsa.tvlauncher.BuildConfig.VERSION_NAME)
        root.put("timestamp", System.currentTimeMillis())

        root.put("preferences", jsonMapToObject(prefsMap))
        root.put("weatherPreferences", jsonMapToObject(weatherPrefsMap))

        val playlistsArr = JSONArray()
        for (pl in playlists) {
            val plObj = JSONObject().apply {
                put("name", pl.name)
                put("url", pl.url)
                put("epgUrl", pl.epgUrl)
                put("isActive", pl.isActive)
            }
            playlistsArr.put(plObj)
        }
        root.put("iptvPlaylists", playlistsArr)

        val channelsArr = JSONArray()
        for (ch in channels) {
            val chObj = JSONObject().apply {
                put("name", ch.name)
                put("logoUrl", ch.logoUrl)
                put("groupTitle", ch.groupTitle)
                put("streamUrl", ch.streamUrl)
                put("isFavorite", ch.isFavorite)
                put("orderIndex", ch.orderIndex)
                put("tvgId", ch.tvgId)
                put("playlistUrl", ch.playlistUrl)
            }
            channelsArr.put(chObj)
        }
        root.put("iptvChannels", channelsArr)

        return root.toString(2)
    }

    suspend fun createBackupJson(
        preferences: LauncherPreferences,
        iptvRepository: IptvRepository,
        context: Context? = null,
        backupPassword: String? = null
    ): String = withContext(Dispatchers.IO) {
        val prefsMap = preferences.exportPreferencesSnapshot(backupPassword = backupPassword)
        val playlists = iptvRepository.playlistsFlow.first()
        val channels = iptvRepository.exportBackupChannels()
        val weatherMap = if (context != null) {
            WeatherPreferencesStore(context).exportWeatherPreferencesSnapshot()
        } else {
            emptyMap()
        }
        buildBackupJson(
            prefsMap = prefsMap,
            weatherPrefsMap = weatherMap,
            playlists = playlists,
            channels = channels
        )
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun writeBackupToMediaStoreDownloads(context: Context, jsonBytes: ByteArray): String? {
        return try {
            val resolver = context.contentResolver
            val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
            val existingEntry = queryMediaStoreDownloadEntries(context).firstOrNull()
            val targetUri = existingEntry?.first ?: resolver.insert(
                collection,
                ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, BACKUP_FILE_NAME)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/json")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
            ) ?: return null

            resolver.openOutputStream(targetUri, "wt")?.use { out ->
                out.write(jsonBytes)
                out.flush()
            } ?: return null

            if (existingEntry == null) {
                try {
                    resolver.update(
                        targetUri,
                        ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) },
                        null,
                        null
                    )
                } catch (e: Exception) {
                    Log.d("BackupRestoreManager", "Failed clearing IS_PENDING flag: ${e.message}")
                }
            }

            val actualDisplayName = try {
                resolver.query(
                    targetUri,
                    arrayOf(MediaStore.MediaColumns.DISPLAY_NAME),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        cursor.getString(0)?.takeIf { it.isNotBlank() }
                    } else null
                }
            } catch (e: Exception) {
                Log.d("BackupRestoreManager", "Display name query failed: ${e.message}")
                null
            } ?: existingEntry?.second ?: BACKUP_FILE_NAME

            "${Environment.DIRECTORY_DOWNLOADS}/$actualDisplayName"
        } catch (e: Exception) {
            Log.w("BackupRestoreManager", "writeBackupToMediaStoreDownloads failed", e)
            null
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun queryMediaStoreDownloadEntries(context: Context): List<Pair<Uri, String>> {
        val entries = mutableListOf<Pair<Uri, String>>()
        try {
            val resolver = context.contentResolver
            val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
            val projection = arrayOf(
                MediaStore.MediaColumns._ID,
                MediaStore.MediaColumns.DISPLAY_NAME,
                MediaStore.MediaColumns.DATE_MODIFIED
            )
            val selection = "${MediaStore.MediaColumns.DISPLAY_NAME} = ? OR ${MediaStore.MediaColumns.DISPLAY_NAME} LIKE ?"
            val selectionArgs = arrayOf(BACKUP_FILE_NAME, "salsa_tv_backup%.json")
            resolver.query(
                collection,
                projection,
                selection,
                selectionArgs,
                "${MediaStore.MediaColumns.DATE_MODIFIED} DESC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val displayName = cursor.getString(nameCol).orEmpty().ifBlank { BACKUP_FILE_NAME }
                    if (isBackupFileName(displayName)) {
                        entries.add(Uri.withAppendedPath(collection, id.toString()) to displayName)
                    }
                }
            }
        } catch (e: Exception) {
            Log.d("BackupRestoreManager", "queryMediaStoreDownloadEntries failed: ${e.message}")
        }
        return entries.sortedWith(
            compareByDescending<Pair<Uri, String>> { it.second == BACKUP_FILE_NAME }
        )
    }

    private fun readTextSafelyFromUri(context: Context, uri: Uri): String? {
        val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
            val buffer = ByteArrayOutputStream()
            val chunk = ByteArray(8192)
            var total = 0
            while (true) {
                val n = input.read(chunk)
                if (n <= 0) break
                total += n
                if (total > MAX_BACKUP_BYTES) {
                    throw IllegalStateException("Backup file exceeds maximum supported size")
                }
                buffer.write(chunk, 0, n)
            }
            buffer.toByteArray()
        } ?: return null
        if (bytes.size < 3) return null
        return sanitizeJsonContent(bytes.toString(Charsets.UTF_8))
    }

    private fun parseBackupMetadata(
        id: String,
        displayName: String,
        locationLabel: String,
        rawContent: String,
        filePath: String? = null,
        contentUri: Uri? = null,
        fallbackTimestampMs: Long = 0L
    ): DiscoveredBackupFile? {
        val clean = sanitizeJsonContent(rawContent)
        if (clean.length < 3 || !clean.startsWith("{")) return null
        return try {
            val root = JSONObject(clean)
            val isSalsaBackup = root.optString("app") == "Salsa TV Launcher" ||
                root.has("preferences") ||
                root.has("iptvPlaylists") ||
                root.has("iptvChannels")
            if (!isSalsaBackup) return null

            val prefsObj = root.optJSONObject("preferences")
            val rawProfiles = prefsObj?.optString(LauncherPreferences.KEY_USER_PROFILES.name).orEmpty()
            val profileCount = if (rawProfiles.isBlank()) {
                1
            } else {
                rawProfiles.lines().count { it.isNotBlank() }.coerceAtLeast(1)
            }
            val playlistCount = root.optJSONArray("iptvPlaylists")?.length() ?: 0
            val channelCount = root.optJSONArray("iptvChannels")?.length() ?: 0
            val appVersion = root.optString("appVersion").ifBlank { "1.0" }
            val ts = root.optLong("timestamp", 0L).let { if (it > 0L) it else fallbackTimestampMs }

            DiscoveredBackupFile(
                id = id,
                displayName = displayName,
                locationLabel = locationLabel,
                appVersion = appVersion,
                timestampMs = ts,
                profileCount = profileCount,
                playlistCount = playlistCount,
                channelCount = channelCount,
                filePath = filePath,
                contentUri = contentUri
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun discoverAvailableBackups(context: Context): List<DiscoveredBackupFile> = withContext(Dispatchers.IO) {
        val found = mutableListOf<DiscoveredBackupFile>()

        fun tryAddFile(file: File, locationLabel: String) {
            if (!file.exists() || !file.isFile || !file.canRead()) return
            if (file.length() !in 3L..MAX_BACKUP_BYTES.toLong()) return
            val content = try {
                file.readText(Charsets.UTF_8)
            } catch (_: Exception) {
                return
            }
            val meta = parseBackupMetadata(
                id = "file:${file.absolutePath}",
                displayName = file.name,
                locationLabel = locationLabel,
                rawContent = content,
                filePath = file.absolutePath,
                fallbackTimestampMs = file.lastModified()
            )
            if (meta != null) {
                found.add(meta)
            }
        }

        // 1. Public Downloads directory (exact & suffixed e.g. salsa_tv_backup (1).json)
        try {
            val publicDownloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (publicDownloads != null && publicDownloads.exists() && publicDownloads.isDirectory) {
                publicDownloads.listFiles()
                    ?.filter { isBackupFileName(it.name) }
                    ?.sortedByDescending { it.lastModified() }
                    ?.forEach { tryAddFile(it, "Download/${it.name}") }
                tryAddFile(File(publicDownloads, BACKUP_FILE_NAME), "Download/$BACKUP_FILE_NAME")
            }
        } catch (e: Exception) {
            Log.d("BackupRestoreManager", "Public downloads discovery failed: ${e.message}")
        }

        // 2. MediaStore Downloads (Android 10+ app-owned entries including salsa_tv_backup (1).json)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            for ((uri, name) in queryMediaStoreDownloadEntries(context)) {
                val content = try {
                    readTextSafelyFromUri(context, uri)
                } catch (e: Exception) {
                    Log.d("BackupRestoreManager", "Failed reading backup URI $uri: ${e.message}")
                    null
                } ?: continue
                val meta = parseBackupMetadata(
                    id = "uri:$uri",
                    displayName = name,
                    locationLabel = "Download/$name",
                    rawContent = content,
                    contentUri = uri
                )
                if (meta != null) {
                    found.add(meta)
                }
            }
        }

        // 3. App external Downloads folder
        try {
            context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)?.let { appDownloads ->
                appDownloads.listFiles()
                    ?.filter { isBackupFileName(it.name) }
                    ?.forEach { tryAddFile(it, "App Downloads/${it.name}") }
                tryAddFile(File(appDownloads, BACKUP_FILE_NAME), "App Downloads/$BACKUP_FILE_NAME")
            }
        } catch (e: Exception) {
            Log.d("BackupRestoreManager", "App Downloads scan failed: ${e.message}")
        }

        // 4. App internal safety backup copy
        try {
            tryAddFile(File(context.filesDir, BACKUP_FILE_NAME), "Internal Backup/$BACKUP_FILE_NAME")
        } catch (e: Exception) {
            Log.d("BackupRestoreManager", "Internal backup read failed: ${e.message}")
        }

        val seenSignatures = LinkedHashSet<String>()
        found.sortedWith(
            compareByDescending<DiscoveredBackupFile> { it.timestampMs }
                .thenByDescending { it.playlistCount }
                .thenByDescending { it.profileCount }
        ).filter { item ->
            val signature = if (item.timestampMs > 0L) {
                "${item.timestampMs}|${item.appVersion}|${item.profileCount}|${item.playlistCount}|${item.channelCount}"
            } else {
                item.id
            }
            seenSignatures.add(signature)
        }
    }

    suspend fun exportBackupToFile(
        context: Context,
        preferences: LauncherPreferences,
        iptvRepository: IptvRepository,
        targetUri: Uri? = null,
        backupPassword: String? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val json = createBackupJson(preferences, iptvRepository, context, backupPassword = backupPassword)
            val jsonBytes = json.toByteArray(Charsets.UTF_8)

            // Always keep an internal safety copy so updates in-place retain the latest backup
            try {
                File(context.filesDir, BACKUP_FILE_NAME).writeBytes(jsonBytes)
            } catch (e: Exception) {
                Log.w("BackupRestoreManager", "Failed writing internal safety backup", e)
            }

            if (targetUri != null) {
                context.contentResolver.openOutputStream(targetUri, "wt")?.use { out ->
                    out.write(jsonBytes)
                    out.flush()
                } ?: return@withContext Result.failure(Exception("Cannot open output stream"))
                return@withContext Result.success(targetUri.lastPathSegment ?: BACKUP_FILE_NAME)
            }

            val directPublicDownloads = try {
                val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                File(dir, BACKUP_FILE_NAME)
            } catch (e: Exception) {
                Log.d("BackupRestoreManager", "Public Downloads path resolution failed: ${e.message}")
                null
            }
            if (directPublicDownloads != null) {
                try {
                    val canDirectWrite = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        Environment.isExternalStorageManager()
                    } else {
                        Build.VERSION.SDK_INT < Build.VERSION_CODES.Q
                    }
                    if (canDirectWrite) {
                        directPublicDownloads.parentFile?.mkdirs()
                        directPublicDownloads.writeBytes(jsonBytes)
                        return@withContext Result.success(directPublicDownloads.absolutePath)
                    }
                } catch (e: Exception) {
                    Log.d("BackupRestoreManager", "Direct public Downloads export failed: ${e.message}")
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val mediaStorePath = writeBackupToMediaStoreDownloads(context, jsonBytes)
                if (mediaStorePath != null) {
                    return@withContext Result.success(mediaStorePath)
                }
            }

            for (file in getCandidateFiles(context)) {
                try {
                    file.parentFile?.mkdirs()
                    file.writeBytes(jsonBytes)
                    return@withContext Result.success(file.absolutePath)
                } catch (_: Exception) {
                    // Try next writable location
                }
            }
            Result.failure(Exception("Could not write backup file"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun restoreFromBackupJson(
        jsonString: String,
        preferences: LauncherPreferences,
        iptvRepository: IptvRepository,
        context: Context? = null,
        backupPassword: String? = null,
        skipEncryptedPins: Boolean = false
    ): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val cleanJson = sanitizeJsonContent(jsonString)
            if (cleanJson.isEmpty()) {
                return@withContext Result.failure(Exception("Backup file is empty"))
            }
            val root = JSONObject(cleanJson)
            val isValidBackup = root.optString("app") == "Salsa TV Launcher" ||
                root.has("preferences") ||
                root.has("iptvPlaylists") ||
                root.has("iptvChannels") ||
                root.has("weatherPreferences")
            if (!isValidBackup) {
                return@withContext Result.failure(Exception("Selected file is not a valid Salsa TV backup"))
            }

            val prefsObj = root.optJSONObject("preferences")
            var restoredKeys = 0
            if (prefsObj != null) {
                val map = jsonObjectToMap(prefsObj)
                restoredKeys += map.size
                preferences.importPreferencesSnapshot(
                    entries = map,
                    backupPassword = backupPassword,
                    skipEncryptedPins = skipEncryptedPins
                )
            }

            if (context != null) {
                val weatherObj = root.optJSONObject("weatherPreferences")
                if (weatherObj != null) {
                    val weatherMap = jsonObjectToMap(weatherObj)
                    restoredKeys += weatherMap.size
                    val validProfileIds = if (prefsObj?.has(LauncherPreferences.KEY_USER_PROFILES.name) == true) {
                        preferences.getProfileIdsSnapshot()
                    } else {
                        null
                    }
                    WeatherPreferencesStore(context).importWeatherPreferencesSnapshot(
                        entries = weatherMap,
                        validProfileIds = validProfileIds
                    )
                }
            }

            val playlistsToRestore = mutableListOf<IptvRepository.BackupIptvPlaylist>()
            val playlistsArr = root.optJSONArray("iptvPlaylists")
            if (playlistsArr != null) {
                for (i in 0 until playlistsArr.length()) {
                    val obj = playlistsArr.optJSONObject(i) ?: continue
                    val url = obj.optString("url").trim()
                    if (url.isNotBlank()) {
                        playlistsToRestore.add(
                            IptvRepository.BackupIptvPlaylist(
                                name = obj.optString("name"),
                                url = url,
                                epgUrl = obj.optString("epgUrl"),
                                isActive = obj.optBoolean("isActive", false)
                            )
                        )
                    }
                }
            }

            val channelsToRestore = mutableListOf<IptvRepository.BackupIptvChannel>()
            val channelsArr = root.optJSONArray("iptvChannels")
            if (channelsArr != null) {
                for (i in 0 until channelsArr.length()) {
                    val obj = channelsArr.optJSONObject(i) ?: continue
                    val name = obj.optString("name")
                    val streamUrl = obj.optString("streamUrl").trim()
                    if (name.isNotBlank() || streamUrl.isNotBlank()) {
                        channelsToRestore.add(
                            IptvRepository.BackupIptvChannel(
                                name = name,
                                logoUrl = obj.optString("logoUrl"),
                                groupTitle = obj.optString("groupTitle", "Uncategorized"),
                                streamUrl = streamUrl,
                                isFavorite = obj.optBoolean("isFavorite", false),
                                orderIndex = obj.optInt("orderIndex", i),
                                tvgId = obj.optString("tvgId"),
                                playlistUrl = obj.optString("playlistUrl")
                            )
                        )
                    }
                }
            }

            if (playlistsToRestore.isNotEmpty() || channelsToRestore.isNotEmpty()) {
                iptvRepository.restoreBackupData(
                    playlists = playlistsToRestore,
                    channels = channelsToRestore
                )
                restoredKeys += playlistsToRestore.size + channelsToRestore.size
            }

            Result.success(restoredKeys)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun importBackupFromDiscovered(
        context: Context,
        discovered: DiscoveredBackupFile,
        preferences: LauncherPreferences,
        iptvRepository: IptvRepository,
        backupPassword: String? = null,
        skipEncryptedPins: Boolean = false
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val content = when {
                discovered.contentUri != null -> readTextSafelyFromUri(context, discovered.contentUri)
                !discovered.filePath.isNullOrBlank() -> {
                    val f = File(discovered.filePath)
                    if (f.exists() && f.canRead() && f.length() in 3L..MAX_BACKUP_BYTES.toLong()) {
                        sanitizeJsonContent(f.readText(Charsets.UTF_8))
                    } else null
                }
                else -> null
            } ?: return@withContext Result.failure(Exception("Cannot read backup file: ${discovered.displayName}"))

            restoreFromBackupJson(
                jsonString = content,
                preferences = preferences,
                iptvRepository = iptvRepository,
                context = context,
                backupPassword = backupPassword,
                skipEncryptedPins = skipEncryptedPins
            ).map { discovered.locationLabel }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun importBackupFromFile(
        context: Context,
        preferences: LauncherPreferences,
        iptvRepository: IptvRepository,
        sourceUri: Uri? = null,
        backupPassword: String? = null,
        skipEncryptedPins: Boolean = false
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (sourceUri != null) {
                val content = readTextSafelyFromUri(context, sourceUri)
                    ?: return@withContext Result.failure(Exception("Cannot read selected backup file"))
                return@withContext restoreFromBackupJson(
                    jsonString = content,
                    preferences = preferences,
                    iptvRepository = iptvRepository,
                    context = context,
                    backupPassword = backupPassword,
                    skipEncryptedPins = skipEncryptedPins
                ).map { sourceUri.lastPathSegment ?: BACKUP_FILE_NAME }
            }

            val discovered = discoverAvailableBackups(context).firstOrNull()
            if (discovered != null) {
                val result = importBackupFromDiscovered(
                    context = context,
                    discovered = discovered,
                    preferences = preferences,
                    iptvRepository = iptvRepository,
                    backupPassword = backupPassword,
                    skipEncryptedPins = skipEncryptedPins
                )
                if (result.isSuccess) return@withContext result
                val err = result.exceptionOrNull()
                if (err is ps.salsa.tvlauncher.data.local.BackupPasswordRequiredException ||
                    err is ps.salsa.tvlauncher.data.local.BackupWrongPasswordException
                ) {
                    return@withContext result
                }
            }

            val directPublicFile = getCandidateFiles(context, BACKUP_FILE_NAME).firstOrNull()
            if (directPublicFile != null && directPublicFile.exists() && directPublicFile.canRead() &&
                directPublicFile.length() in 3L..MAX_BACKUP_BYTES.toLong()
            ) {
                val content = directPublicFile.readText(Charsets.UTF_8)
                return@withContext restoreFromBackupJson(
                    jsonString = content,
                    preferences = preferences,
                    iptvRepository = iptvRepository,
                    context = context,
                    backupPassword = backupPassword,
                    skipEncryptedPins = skipEncryptedPins
                ).map { directPublicFile.absolutePath }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                for ((mediaUri, displayName) in queryMediaStoreDownloadEntries(context)) {
                    val mediaContent = try {
                        readTextSafelyFromUri(context, mediaUri)
                    } catch (e: IllegalStateException) {
                        return@withContext Result.failure(e)
                    } catch (_: Exception) {
                        null
                    }
                    if (!mediaContent.isNullOrBlank()) {
                        return@withContext restoreFromBackupJson(
                            jsonString = mediaContent,
                            preferences = preferences,
                            iptvRepository = iptvRepository,
                            context = context,
                            backupPassword = backupPassword,
                            skipEncryptedPins = skipEncryptedPins
                        ).map { "${Environment.DIRECTORY_DOWNLOADS}/$displayName" }
                    }
                }
            }

            val existingFile = getCandidateFiles(context, BACKUP_FILE_NAME)
                .firstOrNull { it.exists() && it.canRead() && it.length() in 3L..MAX_BACKUP_BYTES.toLong() }
                ?: return@withContext Result.failure(Exception("No accessible backup file found in Downloads. Choose the .json file manually."))

            val content = existingFile.readText(Charsets.UTF_8)
            restoreFromBackupJson(
                jsonString = content,
                preferences = preferences,
                iptvRepository = iptvRepository,
                context = context,
                backupPassword = backupPassword,
                skipEncryptedPins = skipEncryptedPins
            ).map { existingFile.absolutePath }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

