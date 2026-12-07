package ps.salsa.tvlauncher

import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import ps.salsa.tvlauncher.data.AppRepository
import ps.salsa.tvlauncher.data.IptvRepository
import ps.salsa.tvlauncher.data.local.AppDatabase
import ps.salsa.tvlauncher.data.local.LauncherPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SalsaTvApp : Application(), ImageLoaderFactory {

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    lateinit var database: AppDatabase
        private set

    lateinit var preferences: LauncherPreferences
        private set

    lateinit var appRepository: AppRepository
        private set

    lateinit var iptvRepository: IptvRepository
        private set

    override fun onCreate() {
        super.onCreate()

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            val processName = getProcessName()
            if (packageName != processName) {
                android.webkit.WebView.setDataDirectorySuffix(processName)
            }
        }

        database = AppDatabase.getDatabase(this)
        preferences = LauncherPreferences(this)
        appRepository = AppRepository(this, preferences)
        iptvRepository = IptvRepository(database.iptvDao(), preferences)

        // Migrate legacy plaintext PINs and initialize WebView cache dirs on startup
        applicationScope.launch(Dispatchers.IO) {
            try {
                preferences.migratePlaintextPinsIfNeeded()
            } catch (e: Exception) {
                Log.w("SalsaTvApp", "Startup PIN migration check failed", e)
            }
            ps.salsa.tvlauncher.ui.common.ensureWebViewCacheDirs(this@SalsaTvApp)
            kotlinx.coroutines.delay(1500L)
            iptvRepository.initializeDefaultsIfNeeded()
        }
    }

    fun isLowRamTvDevice(): Boolean {
        return try {
            if (ps.salsa.tvlauncher.ui.common.isEmulatorDevice) return true
            val am = getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return false
            if (am.isLowRamDevice || am.memoryClass <= 256) return true
            val memInfo = ActivityManager.MemoryInfo()
            am.getMemoryInfo(memInfo)
            memInfo.totalMem <= 3_200L * 1024L * 1024L
        } catch (e: Exception) {
            Log.d("SalsaTvApp", "Low RAM check failed", e)
            false
        }
    }

    override fun newImageLoader(): ImageLoader {
        val lowRam = isLowRamTvDevice()
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(if (lowRam) 0.08 else 0.11)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("salsa_image_cache"))
                    .maxSizeBytes(56L * 1024L * 1024L) // 56 MB bounded disk cache
                    .build()
            }
            // Hardware bitmaps avoid duplicating decoded pixel buffers in Java heap on Android 8+
            .allowHardware(android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O)
            .allowRgb565(true)
            .bitmapConfig(if (lowRam) Bitmap.Config.RGB_565 else Bitmap.Config.ARGB_8888)
            .crossfade(!lowRam)
            .respectCacheHeaders(false)
            .build()
    }

    fun trimNonEssentialMemoryForWebView() {
        try {
            coil.Coil.imageLoader(this).memoryCache?.clear()
        } catch (e: Exception) {
            Log.d("SalsaTvApp", "Failed clearing Coil memory cache", e)
        }
        try {
            appRepository.trimMemory()
            ps.salsa.tvlauncher.data.news.NewsRepository.trimMemory()
            ps.salsa.tvlauncher.data.EpgManager.trimExpiredPrograms()
        } catch (e: Exception) {
            Log.d("SalsaTvApp", "Failed trimming repository memory caches", e)
        }
    }

    @Suppress("DEPRECATION")
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= TRIM_MEMORY_UI_HIDDEN || level >= TRIM_MEMORY_RUNNING_LOW) {
            trimNonEssentialMemoryForWebView()
        } else if (level >= TRIM_MEMORY_RUNNING_MODERATE) {
            try {
                coil.Coil.imageLoader(this).memoryCache?.clear()
            } catch (e: Exception) {
                Log.d("SalsaTvApp", "Failed trimming Coil memory on moderate pressure", e)
            }
        }
    }
}
