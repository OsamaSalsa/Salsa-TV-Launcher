package ps.salsa.tvlauncher.util

import android.Manifest
import android.app.Activity
import android.content.ContentUris
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.provider.Settings
import android.util.Size
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

enum class DeviceMediaType {
    IMAGE,
    VIDEO,
    AUDIO
}

data class DeviceMediaItem(
    val uriString: String,
    val displayName: String,
    val folderPath: String,
    val sizeBytes: Long,
    val durationMs: Long,
    val dateModifiedSec: Long,
    val mediaType: DeviceMediaType
)

/**
 * Runtime storage & media permission helper for file downloads, custom wallpapers,
 * folder scanning, and media pickers across Android TV / Android OS versions.
 */
object FilePermissionHelper {

    private val IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp", "bmp", "gif", "heic", "heif")
    private val VIDEO_EXTENSIONS = setOf("mp4", "mkv", "webm", "mov", "avi", "m4v", "3gp", "ts")
    private val AUDIO_EXTENSIONS = setOf("mp3", "m4a", "aac", "ogg", "wav", "flac", "opus", "wma")

    fun requiredStoragePermissions(sdkInt: Int = Build.VERSION.SDK_INT): Array<String> {
        return when {
            sdkInt >= Build.VERSION_CODES.TIRAMISU -> arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.READ_MEDIA_AUDIO
            )
            sdkInt >= Build.VERSION_CODES.R -> arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE
            )
            else -> arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
        }
    }

    fun requiredMediaPermissions(
        mediaType: DeviceMediaType,
        sdkInt: Int = Build.VERSION.SDK_INT
    ): Array<String> {
        return when {
            sdkInt >= Build.VERSION_CODES.TIRAMISU -> when (mediaType) {
                DeviceMediaType.IMAGE -> arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
                DeviceMediaType.VIDEO -> arrayOf(Manifest.permission.READ_MEDIA_VIDEO)
                DeviceMediaType.AUDIO -> arrayOf(Manifest.permission.READ_MEDIA_AUDIO)
            }
            sdkInt >= Build.VERSION_CODES.R -> arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE
            )
            else -> arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
        }
    }

    fun hasStoragePermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                if (Environment.isExternalStorageManager()) return true
            } catch (_: Throwable) {}
        }
        return requiredStoragePermissions().all { permission ->
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun hasMediaPermission(context: Context, mediaType: DeviceMediaType): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                if (Environment.isExternalStorageManager()) return true
            } catch (_: Throwable) {}
        }
        return requiredMediaPermissions(mediaType).all { permission ->
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun hasLegacyWritePermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun shouldFallbackToAppSettings(context: Context): Boolean {
        val activity = context.findActivityOrNull() ?: return true
        return requiredStoragePermissions().none { permission ->
            ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
        }
    }

    fun shouldFallbackMediaPermissionToSettings(
        context: Context,
        mediaType: DeviceMediaType
    ): Boolean {
        val activity = context.findActivityOrNull() ?: return true
        return requiredMediaPermissions(mediaType).none { permission ->
            ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
        }
    }

    fun requestStoragePermission(context: Context) {
        openAppDetailsSettings(context)
    }

    fun openAppDetailsSettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    fun queryDisplayName(context: Context, uri: Uri): String {
        try {
            if (uri.scheme == "file") {
                return File(uri.path ?: "").nameWithoutExtension
            }
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val raw = cursor.getString(idx)?.substringBeforeLast(".")?.trim().orEmpty()
                        if (raw.isNotEmpty()) return raw
                    }
                }
            }
        } catch (_: Exception) {}
        return uri.lastPathSegment?.substringBeforeLast(".")?.trim().orEmpty()
    }

    suspend fun copyPickedImageToAppStorage(
        context: Context,
        uri: Uri,
        destFileName: String
    ): String = withContext(Dispatchers.IO) {
        try {
            val destFile = File(context.filesDir, destFileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            if (destFile.exists() && destFile.length() > 0L) {
                "file://${destFile.absolutePath}?t=${System.currentTimeMillis()}"
            } else {
                uri.toString()
            }
        } catch (_: Exception) {
            uri.toString()
        }
    }

    suspend fun copyPickedVideoToAppStorage(
        context: Context,
        uri: Uri,
        destFileName: String
    ): String = withContext(Dispatchers.IO) {
        try {
            if (uri.scheme == "file") {
                val srcFile = File(uri.path ?: "")
                if (srcFile.exists() && srcFile.canRead()) {
                    return@withContext uri.toString()
                }
            }
            val destFile = File(context.filesDir, destFileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            if (destFile.exists() && destFile.length() > 0L) {
                "file://${destFile.absolutePath}?t=${System.currentTimeMillis()}"
            } else {
                uri.toString()
            }
        } catch (_: Exception) {
            uri.toString()
        }
    }

    suspend fun loadVideoThumbnailBitmap(
        context: Context,
        uriString: String
    ): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val uri = Uri.parse(uriString)
            val rawBmp: Bitmap? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && uri.scheme == "content") {
                context.contentResolver.loadThumbnail(uri, Size(256, 144), null)
            } else {
                val retriever = MediaMetadataRetriever()
                try {
                    if (uri.scheme == "file") {
                        retriever.setDataSource(uri.path)
                    } else {
                        retriever.setDataSource(context, uri)
                    }
                    retriever.getFrameAtTime(1_000_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                        ?: retriever.frameAtTime
                } finally {
                    runCatching { retriever.release() }
                }
            }
            if (rawBmp == null) return@withContext null

            val maxW = 256
            val maxH = 144
            val scaled = if (rawBmp.width > maxW || rawBmp.height > maxH) {
                val ratio = minOf(maxW.toFloat() / rawBmp.width, maxH.toFloat() / rawBmp.height)
                val w = (rawBmp.width * ratio).toInt().coerceAtLeast(1)
                val h = (rawBmp.height * ratio).toInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(rawBmp, w, h, true).also {
                    if (it !== rawBmp && !rawBmp.isRecycled) rawBmp.recycle()
                }
            } else {
                rawBmp
            }

            if (scaled.config != Bitmap.Config.RGB_565) {
                val compact = scaled.copy(Bitmap.Config.RGB_565, false)
                if (compact != null) {
                    if (!scaled.isRecycled) scaled.recycle()
                    return@withContext compact
                }
            }
            scaled
        } catch (_: Exception) {
            null
        }
    }

    suspend fun scanDeviceMediaFiles(
        context: Context,
        mediaType: DeviceMediaType
    ): List<DeviceMediaItem> = withContext(Dispatchers.IO) {
        val results = mutableListOf<DeviceMediaItem>()
        val seenKeys = HashSet<String>()
        val seenPaths = HashSet<String>()

        fun addItemIfUnique(item: DeviceMediaItem, rawPath: String? = null) {
            val normalizedPath = rawPath?.lowercase(Locale.US)?.trim()
            if (!normalizedPath.isNullOrEmpty() && !seenPaths.add(normalizedPath)) return
            val dedupeKey = "${item.displayName.lowercase(Locale.US)}|${item.sizeBytes}"
            if (item.sizeBytes > 0L && !seenKeys.add(dedupeKey)) return
            results.add(item)
        }

        // 1. Query Android MediaStore for fast indexed images / videos / audio across internal & SD/USB
        try {
            val collection = when (mediaType) {
                DeviceMediaType.IMAGE -> MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                DeviceMediaType.VIDEO -> MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                DeviceMediaType.AUDIO -> MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
            }
            val projection = buildList {
                add(MediaStore.MediaColumns._ID)
                add(MediaStore.MediaColumns.DISPLAY_NAME)
                add(MediaStore.MediaColumns.SIZE)
                add(MediaStore.MediaColumns.DATE_MODIFIED)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    add(MediaStore.MediaColumns.RELATIVE_PATH)
                }
                @Suppress("DEPRECATION")
                add(MediaStore.MediaColumns.DATA)
                if (mediaType == DeviceMediaType.VIDEO || mediaType == DeviceMediaType.AUDIO) {
                    add(MediaStore.MediaColumns.DURATION)
                }
            }.toTypedArray()

            context.contentResolver.query(
                collection,
                projection,
                null,
                null,
                "${MediaStore.MediaColumns.DATE_MODIFIED} DESC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndex(MediaStore.MediaColumns._ID)
                val nameCol = cursor.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME)
                val sizeCol = cursor.getColumnIndex(MediaStore.MediaColumns.SIZE)
                val dateCol = cursor.getColumnIndex(MediaStore.MediaColumns.DATE_MODIFIED)
                val relPathCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.MediaColumns.RELATIVE_PATH)
                } else -1
                @Suppress("DEPRECATION")
                val dataCol = cursor.getColumnIndex(MediaStore.MediaColumns.DATA)
                val durCol = cursor.getColumnIndex(MediaStore.MediaColumns.DURATION)

                var count = 0
                while (cursor.moveToNext() && count < 500) {
                    val id = if (idCol >= 0) cursor.getLong(idCol) else continue
                    val name = (if (nameCol >= 0) cursor.getString(nameCol) else null)?.trim().orEmpty()
                    if (name.isEmpty()) continue
                    val size = if (sizeCol >= 0) cursor.getLong(sizeCol) else 0L
                    val modified = if (dateCol >= 0) cursor.getLong(dateCol) else 0L
                    val relPath = if (relPathCol >= 0) cursor.getString(relPathCol)?.trimEnd('/') else null
                    val rawPath = if (dataCol >= 0) cursor.getString(dataCol) else null
                    val duration = if (durCol >= 0) cursor.getLong(durCol) else 0L
                    val folderLabel = relPath?.takeIf { it.isNotBlank() }
                        ?: rawPath?.let { File(it).parentFile?.name }
                        ?: "Media"

                    val contentUri = ContentUris.withAppendedId(collection, id).toString()
                    addItemIfUnique(
                        DeviceMediaItem(
                            uriString = contentUri,
                            displayName = name,
                            folderPath = folderLabel,
                            sizeBytes = size,
                            durationMs = duration,
                            dateModifiedSec = modified,
                            mediaType = mediaType
                        ),
                        rawPath = rawPath
                    )
                    count++
                }
            }
        } catch (_: Exception) {}

        // 2. Also scan local storage folders, app Downloads, and mounted USB volumes for unindexed files
        val extensions = when (mediaType) {
            DeviceMediaType.IMAGE -> IMAGE_EXTENSIONS
            DeviceMediaType.VIDEO -> VIDEO_EXTENSIONS
            DeviceMediaType.AUDIO -> AUDIO_EXTENSIONS
        }
        val scanRoots = linkedSetOf<File>()
        try {
            val extRoot = Environment.getExternalStorageDirectory()
            if (extRoot != null && extRoot.exists()) {
                when (mediaType) {
                    DeviceMediaType.IMAGE -> {
                        scanRoots.add(File(extRoot, "Pictures"))
                        scanRoots.add(File(extRoot, "DCIM"))
                        scanRoots.add(File(extRoot, "Download"))
                        scanRoots.add(File(extRoot, "Wallpapers"))
                    }
                    DeviceMediaType.VIDEO -> {
                        scanRoots.add(File(extRoot, "Movies"))
                        scanRoots.add(File(extRoot, "DCIM"))
                        scanRoots.add(File(extRoot, "Download"))
                        scanRoots.add(File(extRoot, "Videos"))
                    }
                    DeviceMediaType.AUDIO -> {
                        scanRoots.add(File(extRoot, "Music"))
                        scanRoots.add(File(extRoot, "Download"))
                        scanRoots.add(File(extRoot, "Ringtones"))
                        scanRoots.add(File(extRoot, "Notifications"))
                        scanRoots.add(File(extRoot, "Podcasts"))
                        scanRoots.add(File(extRoot, "Audiobooks"))
                        scanRoots.add(File(extRoot, "Recordings"))
                    }
                }
                scanRoots.add(extRoot)
            }
            context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)?.let { scanRoots.add(it) }
            File("/storage").listFiles()?.forEach { vol ->
                if (vol.isDirectory && vol.name != "self" && vol.name != "emulated") {
                    scanRoots.add(vol)
                }
            }
        } catch (_: Exception) {}

        fun walkDir(dir: File, depth: Int) {
            if (depth > 3 || results.size >= 700) return
            val children = try {
                dir.listFiles()
            } catch (_: Exception) {
                null
            } ?: return

            for (child in children) {
                if (results.size >= 700) break
                val name = child.name
                if (name.startsWith(".")) continue
                if (child.isDirectory) {
                    if (name == "Android" && depth <= 1) continue
                    walkDir(child, depth + 1)
                } else if (child.isFile) {
                    val ext = child.extension.lowercase(Locale.US)
                    if (ext in extensions && child.length() > 0L) {
                        addItemIfUnique(
                            DeviceMediaItem(
                                uriString = Uri.fromFile(child).toString(),
                                displayName = child.name,
                                folderPath = child.parentFile?.name ?: dir.name,
                                sizeBytes = child.length(),
                                durationMs = 0L,
                                dateModifiedSec = child.lastModified() / 1000L,
                                mediaType = mediaType
                            ),
                            rawPath = child.absolutePath
                        )
                    }
                }
            }
        }

        for (root in scanRoots) {
            if (root.exists() && root.isDirectory) {
                walkDir(root, 0)
            }
        }

        results.sortedByDescending { it.dateModifiedSec }
    }

    private tailrec fun Context.findActivityOrNull(): Activity? {
        return when (this) {
            is Activity -> this
            is ContextWrapper -> baseContext.findActivityOrNull()
            else -> null
        }
    }
}

