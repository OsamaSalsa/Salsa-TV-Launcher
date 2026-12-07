package ps.salsa.tvlauncher.ui.home

import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.DocumentsContract
import androidx.core.net.toUri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.SalsaTvApp
import ps.salsa.tvlauncher.data.local.LauncherPreferences
import ps.salsa.tvlauncher.data.weather.WeatherPreferencesStore
import ps.salsa.tvlauncher.data.weather.WeatherRepository
import ps.salsa.tvlauncher.ui.common.TvFocusableCard
import ps.salsa.tvlauncher.ui.common.TvTextField
import ps.salsa.tvlauncher.ui.settings.TvActionButton
import ps.salsa.tvlauncher.ui.settings.onlineWallpaperCategories
import ps.salsa.tvlauncher.ui.theme.CairoFontFamily
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvTextPrimary
import ps.salsa.tvlauncher.ui.theme.TvTextSecondary
import ps.salsa.tvlauncher.ui.weather.WeatherConditionIcon
import ps.salsa.tvlauncher.util.GreetingHelper
import ps.salsa.tvlauncher.util.LocaleHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URLDecoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp", "bmp", "heic", "avif")

fun loadSlideshowFolderImages(context: Context, folderUriOrPath: String): List<String> {
    val clean = folderUriOrPath.trim()
    if (clean.isBlank()) return emptyList()

    // Case 1: SAF Document Tree URI (content://...)
    if (clean.startsWith("content://")) {
        return try {
            val treeUri = clean.toUri()
            val docId = DocumentsContract.getTreeDocumentId(treeUri)
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId)
            val result = mutableListOf<String>()
            val projection = arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_MIME_TYPE,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME
            )
            context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val mimeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                while (cursor.moveToNext()) {
                    val childId = if (idIdx >= 0) cursor.getString(idIdx) else continue
                    val mime = if (mimeIdx >= 0) cursor.getString(mimeIdx) ?: "" else ""
                    val name = if (nameIdx >= 0) cursor.getString(nameIdx)?.lowercase() ?: "" else ""
                    val ext = name.substringAfterLast('.', "")
                    if (mime.startsWith("image/") || ext in IMAGE_EXTENSIONS) {
                        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, childId)
                        result.add(docUri.toString())
                    }
                }
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    // Case 2: Local filesystem directory path (/storage/... or file://...)
    return try {
        val path = if (clean.startsWith("file://")) clean.toUri().path ?: clean else clean
        val dir = File(path)
        if (!dir.exists() || !dir.isDirectory) return emptyList()
        dir.listFiles()
            ?.filter { file ->
                file.isFile && file.extension.lowercase() in IMAGE_EXTENSIONS
            }
            ?.sortedBy { it.name.lowercase() }
            ?.map { Uri.fromFile(it).toString() }
            ?: emptyList()
    } catch (_: Exception) {
        emptyList()
    }
}

fun formatSlideshowFolderDisplay(folderUriOrPath: String): String {
    val clean = folderUriOrPath.trim()
    if (clean.isBlank()) return ""
    return try {
        if (clean.startsWith("content://")) {
            val decoded = URLDecoder.decode(clean, "UTF-8")
            decoded.substringAfterLast("tree/").substringAfterLast(":").ifBlank { decoded.takeLast(32) }
        } else {
            File(clean.removePrefix("file://")).name.ifBlank { clean }
        }
    } catch (_: Exception) {
        clean.takeLast(28)
    }
}

data class CandidateImageFolder(
    val name: String,
    val path: String,
    val imageCount: Int
)

fun scanCommonDeviceImageFolders(): List<CandidateImageFolder> {
    val roots = mutableListOf<File>()
    try {
        val extRoot = Environment.getExternalStorageDirectory()
        if (extRoot != null && extRoot.exists()) {
            roots.add(File(extRoot, "Pictures"))
            roots.add(File(extRoot, "DCIM"))
            roots.add(File(extRoot, "DCIM/Camera"))
            roots.add(File(extRoot, "Download"))
            roots.add(File(extRoot, "Movies"))
            roots.add(File(extRoot, "Wallpapers"))
        }
        val storageDir = File("/storage")
        storageDir.listFiles()?.forEach { vol ->
            if (vol.isDirectory && vol.name != "self" && vol.name != "emulated") {
                roots.add(vol)
                roots.add(File(vol, "Pictures"))
                roots.add(File(vol, "DCIM"))
                roots.add(File(vol, "Photos"))
            }
        }
    } catch (_: Exception) {}

    return roots.distinctBy { it.absolutePath }.mapNotNull { dir ->
        try {
            if (dir.exists() && dir.isDirectory) {
                val count = dir.listFiles()?.count { f ->
                    f.isFile && f.extension.lowercase() in IMAGE_EXTENSIONS
                } ?: 0
                CandidateImageFolder(
                    name = dir.name.ifBlank { dir.absolutePath },
                    path = dir.absolutePath,
                    imageCount = count
                )
            } else null
        } catch (_: Exception) {
            null
        }
    }
}

@Composable
fun SlideshowScreensaver(
    is24hFormat: Boolean,
    focusRequester: FocusRequester,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember(context) {
        (context.applicationContext as? SalsaTvApp)?.preferences ?: LauncherPreferences(context)
    }

    val lang by prefs.languageFlow.collectAsStateWithLifecycle(initialValue = "system")
    val isWeatherEnabled by prefs.isWeatherEnabledFlow.collectAsStateWithLifecycle(initialValue = true)
    val weatherPrefsStore = remember(context) { WeatherPreferencesStore(context) }
    val isFahrenheit by weatherPrefsStore.isFahrenheitFlow.collectAsStateWithLifecycle(initialValue = false)
    val weatherData by WeatherRepository.weatherState.collectAsStateWithLifecycle()

    LaunchedEffect(lang, isWeatherEnabled) {
        if (isWeatherEnabled) {
            WeatherRepository.ensureInitialized(context, lang)
        }
    }
    val formattedWeatherTemp = remember(weatherData.currentTempC, isFahrenheit, lang) {
        WeatherRepository.formatTempWithUnit(weatherData.currentTempC, isFahrenheit, lang)
    }

    val greetingMode by prefs.greetingModeFlow.collectAsStateWithLifecycle(initialValue = "poetic")
    val customGreetingText by prefs.customGreetingTextFlow.collectAsStateWithLifecycle(initialValue = "")
    val dateFormatStyle by prefs.dateFormatStyleFlow.collectAsStateWithLifecycle(initialValue = "full")

    val slideshowSource by prefs.slideshowSourceFlow.collectAsStateWithLifecycle(initialValue = "online_all")
    val slideshowFolderUri by prefs.slideshowFolderUriFlow.collectAsStateWithLifecycle(initialValue = "")
    val slideshowCustomPhotos by prefs.slideshowCustomPhotosFlow.collectAsStateWithLifecycle(initialValue = emptySet())
    val slideshowIntervalSec by prefs.slideshowIntervalSecFlow.collectAsStateWithLifecycle(initialValue = 10)
    val slideshowMotion by prefs.slideshowMotionFlow.collectAsStateWithLifecycle(initialValue = "ken_burns")
    val slideshowTransition by prefs.slideshowTransitionFlow.collectAsStateWithLifecycle(initialValue = "crossfade")
    val slideshowEffect by prefs.slideshowEffectFlow.collectAsStateWithLifecycle(initialValue = "snow")
    val slideshowClockMode by prefs.slideshowClockModeFlow.collectAsStateWithLifecycle(initialValue = "corner_full")
    val slideshowMusicMode by prefs.slideshowMusicModeFlow.collectAsStateWithLifecycle(initialValue = "off")
    val slideshowCustomMusicUri by prefs.slideshowCustomMusicUriFlow.collectAsStateWithLifecycle(initialValue = "")
    val slideshowMusicVolume by prefs.slideshowMusicVolumeFlow.collectAsStateWithLifecycle(initialValue = 50)
    val slideshowShuffle by prefs.slideshowShuffleFlow.collectAsStateWithLifecycle(initialValue = true)
    val slideshowDimLevel by prefs.slideshowDimLevelFlow.collectAsStateWithLifecycle(initialValue = 20)

    var photoList by remember { mutableStateOf<List<String>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }

    // Load images based on selected source
    LaunchedEffect(slideshowSource, slideshowFolderUri, slideshowCustomPhotos, slideshowShuffle) {
        val loaded = withContext(Dispatchers.IO) {
            val rawList = when (slideshowSource) {
                "folder" -> loadSlideshowFolderImages(context, slideshowFolderUri)
                "custom_photos" -> slideshowCustomPhotos.toList()
                "online_nature" -> onlineWallpaperCategories
                    .filter { it.id == "nature" || it.id == "ocean" || it.id == "animals" }
                    .flatMap { it.wallpapers }.map { it.fullUrl }
                "online_space" -> onlineWallpaperCategories
                    .filter { it.id == "space" || it.id == "oled" }
                    .flatMap { it.wallpapers }.map { it.fullUrl }
                "online_cities" -> onlineWallpaperCategories
                    .filter { it.id == "cities" || it.id == "travel" || it.id == "architecture" }
                    .flatMap { it.wallpapers }.map { it.fullUrl }
                else -> onlineWallpaperCategories.flatMap { it.wallpapers }.map { it.fullUrl }
            }
            val nonEmpty = rawList
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .distinct()
                .ifEmpty {
                    onlineWallpaperCategories
                        .flatMap { it.wallpapers }
                        .map { it.fullUrl.trim() }
                        .distinct()
                }
            if (slideshowShuffle) nonEmpty.shuffled() else nonEmpty
        }
        photoList = loaded
        currentIndex = 0
    }

    // Advance slide automatically
    LaunchedEffect(photoList, slideshowIntervalSec, currentIndex) {
        if (photoList.size > 1) {
            delay(slideshowIntervalSec.coerceAtLeast(3) * 1000L)
            currentIndex = (currentIndex + 1) % photoList.size
        }
    }

    // Background Music Player (shared lifecycle-safe ExoPlayer engine)
    val resolvedMusicUrl = remember(slideshowMusicMode, slideshowCustomMusicUri) {
        resolveAmbientMusicUrl(slideshowMusicMode, slideshowCustomMusicUri)
    }
    ScreensaverAmbientAudioEffect(
        musicMode = slideshowMusicMode,
        customMusicUri = slideshowCustomMusicUri,
        volumePercent = slideshowMusicVolume
    )

    // Clock & Date updater
    var timeStr by remember { mutableStateOf("") }
    var secondsStr by remember { mutableStateOf("") }
    var amPmStr by remember { mutableStateOf("") }
    var dateStr by remember { mutableStateOf("") }
    var greetingStr by remember { mutableStateOf("") }

    val effectiveLang = LocaleHelper.getEffectiveLanguage(lang)
    val isArabic = LocaleHelper.isArabicOrRtlLanguage(lang) ||
        LocaleHelper.containsArabicScript(dateStr) ||
        LocaleHelper.containsArabicScript(greetingStr)
    val dateFont = if (isArabic) CairoFontFamily else FontFamily.Default

    LaunchedEffect(is24hFormat, lang, greetingMode, customGreetingText, dateFormatStyle) {
        val pattern = if (is24hFormat) "HH:mm" else "hh:mm"
        val timeFmt = SimpleDateFormat(pattern, Locale.US)
        val secFmt = SimpleDateFormat("ss", Locale.US)
        val effectiveDateStyle = if (dateFormatStyle == "full") "full_year" else dateFormatStyle

        var lastHourKey = -1
        while (true) {
            val cal = Calendar.getInstance()
            timeStr = timeFmt.format(cal.time)
            secondsStr = secFmt.format(cal.time)
            val hourOfDay = cal.get(Calendar.HOUR_OF_DAY)
            val hourKey = cal.get(Calendar.DAY_OF_YEAR) * 24 + hourOfDay
            if (hourKey != lastHourKey) {
                lastHourKey = hourKey
                amPmStr = if (!is24hFormat) LocaleHelper.getAmPmString(hourOfDay, lang) else ""
                dateStr = LocaleHelper.formatDate(cal.time, effectiveDateStyle, lang)
                greetingStr = GreetingHelper.getGreeting(hourOfDay, effectiveLang, greetingMode, customGreetingText)
            }
            delay(1000L)
        }
    }

    // Continuous Ken Burns / Gentle Zoom motion animation (read inside graphicsLayer only)
    val shouldAnimateMotion = ps.salsa.tvlauncher.ui.common.rememberShouldAnimateAmbient(
        isActive = slideshowMotion != "static"
    )
    val motionProgressState = if (shouldAnimateMotion) {
        val motionTransition = rememberInfiniteTransition(label = "slideshow_motion")
        motionTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = (slideshowIntervalSec.coerceIn(5, 60) * 1000),
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ken_burns_progress"
        )
    } else {
        remember { mutableFloatStateOf(0.5f) }
    }

    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val directTextShadow = remember {
        Shadow(
            color = Color.Black.copy(alpha = 0.85f),
            blurRadius = 12f,
            offset = Offset(0f, 3f)
        )
    }

    val currentImageUrl = photoList.getOrNull(currentIndex) ?: ""

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(focusRequester)
            .focusable()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    when (event.key) {
                        Key.DirectionRight -> {
                            if (photoList.size > 1) {
                                currentIndex = (currentIndex + 1) % photoList.size
                            }
                            true
                        }
                        Key.DirectionLeft -> {
                            if (photoList.size > 1) {
                                currentIndex = (currentIndex - 1 + photoList.size) % photoList.size
                            }
                            true
                        }
                        else -> {
                            onDismiss()
                            true
                        }
                    }
                } else false
            }
    ) {
        // 1. Animated Photo Layer with Entry Transitions + Ken Burns Motion
        if (currentImageUrl.isNotBlank()) {
            AnimatedContent(
                targetState = currentIndex to currentImageUrl,
                transitionSpec = {
                    buildSlideTransition(slideshowTransition, targetState.first)
                },
                label = "slideshow_photo_transition",
                modifier = Modifier.fillMaxSize()
            ) { (slideIdx, imageUrl) ->
                val directionSign = if (slideIdx % 2 == 0) 1f else -1f

                val slideContext = LocalContext.current
                val slideRequest = remember(slideContext, imageUrl) {
                    val dm = slideContext.resources.displayMetrics
                    val maxW = dm.widthPixels.coerceIn(720, 1920)
                    val maxH = dm.heightPixels.coerceIn(480, 1080)
                    coil.request.ImageRequest.Builder(slideContext)
                        .data(imageUrl)
                        .size(maxW, maxH)
                        .precision(coil.size.Precision.INEXACT)
                        .allowRgb565(true)
                        .allowHardware(android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O)
                        .crossfade(false)
                        .build()
                }
                AsyncImage(
                    model = slideRequest,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val progress = motionProgressState.value
                            val scale = when (slideshowMotion) {
                                "ken_burns" -> 1.03f + (progress * 0.11f)
                                "gentle_zoom" -> 1.0f + (progress * 0.09f)
                                else -> 1.0f
                            }
                            scaleX = scale
                            scaleY = scale
                            translationX = if (slideshowMotion == "ken_burns") directionSign * (progress - 0.5f) * 38f else 0f
                            translationY = if (slideshowMotion == "ken_burns") -directionSign * (progress - 0.5f) * 22f else 0f
                        }
                )
            }
        }

        // 2. Subtle Dimming Layer
        if (slideshowDimLevel > 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = (slideshowDimLevel / 100f).coerceIn(0f, 0.75f)))
            )
        }

        // 3. Atmospheric Particle Effects Layer (Snow, Fireflies, Rain, Autumn, Sakura, Stars, Bokeh)
        if (slideshowEffect != "none") {
            AtmosphericParticleOverlay(
                effect = slideshowEffect,
                modifier = Modifier.fillMaxSize()
            )
        }

        // 4. Corner Shadow & Clock/Greeting Overlay (matching WallpaperInfoScreensaver)
        if (slideshowClockMode != "hidden") {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cornerX = if (isRtl) 0f else size.width
                val cornerY = size.height
                val startCorner = Offset(x = cornerX, y = cornerY)
                val diagReach = 440.dp.toPx()
                val end45Deg = Offset(
                    x = if (isRtl) cornerX + diagReach else cornerX - diagReach,
                    y = cornerY - diagReach
                )

                drawRect(
                    brush = Brush.linearGradient(
                        colorStops = arrayOf(
                            0.00f to Color.Black.copy(alpha = 0.90f),
                            0.28f to Color.Black.copy(alpha = 0.68f),
                            0.55f to Color.Black.copy(alpha = 0.34f),
                            0.82f to Color.Black.copy(alpha = 0.08f),
                            1.00f to Color.Transparent
                        ),
                        start = startCorner,
                        end = end45Deg
                    )
                )

                val radialRadius = maxOf(size.width * 0.54f, 500.dp.toPx())
                drawCircle(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.00f to Color.Black.copy(alpha = 0.94f),
                            0.28f to Color.Black.copy(alpha = 0.80f),
                            0.54f to Color.Black.copy(alpha = 0.48f),
                            0.78f to Color.Black.copy(alpha = 0.16f),
                            1.00f to Color.Transparent
                        ),
                        center = startCorner,
                        radius = radialRadius
                    ),
                    center = startCorner,
                    radius = radialRadius
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 44.dp, bottom = 38.dp)
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    if (slideshowClockMode == "corner_full" && greetingStr.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = TvAccentGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = greetingStr,
                                color = TvAccentGold,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = dateFont,
                                style = TextStyle(
                                    fontFamily = dateFont,
                                    shadow = directTextShadow
                                )
                            )
                        }
                    }

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = timeStr,
                                color = TvTextPrimary,
                                fontSize = if (slideshowClockMode == "minimal") 48.sp else 62.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Default,
                                letterSpacing = (-1).sp,
                                style = TextStyle(
                                    fontFeatureSettings = "tnum",
                                    shadow = Shadow(
                                        color = Color.Black.copy(alpha = 0.9f),
                                        blurRadius = 18f,
                                        offset = Offset(0f, 4f)
                                    )
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = secondsStr,
                                color = TvAccentGold,
                                fontSize = if (slideshowClockMode == "minimal") 17.sp else 21.sp,
                                fontWeight = FontWeight.Bold,
                                style = TextStyle(
                                    fontFeatureSettings = "tnum",
                                    shadow = directTextShadow
                                ),
                                modifier = Modifier.padding(bottom = if (slideshowClockMode == "minimal") 7.dp else 10.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        if (!is24hFormat && amPmStr.isNotBlank()) {
                            Text(
                                text = amPmStr,
                                color = TvAccentGold,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = dateFont,
                                style = TextStyle(
                                    fontFamily = dateFont,
                                    shadow = directTextShadow
                                )
                            )
                            if (dateStr.isNotBlank()) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "•",
                                    color = TvTextPrimary.copy(alpha = 0.85f),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = dateFont,
                                    style = TextStyle(
                                        fontFamily = dateFont,
                                        shadow = directTextShadow
                                    )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                        }
                        if (dateStr.isNotBlank()) {
                            Text(
                                text = dateStr,
                                color = TvTextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = dateFont,
                                style = TextStyle(
                                    fontFamily = dateFont,
                                    shadow = directTextShadow
                                )
                            )
                        }
                    }

                    if (isWeatherEnabled) {
                        val isMinimalClock = slideshowClockMode == "minimal"
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.testTag("screensaver_slideshow_weather_badge")
                        ) {
                            WeatherConditionIcon(
                                condition = weatherData.conditionType,
                                modifier = Modifier.size(if (isMinimalClock) 18.dp else 22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = formattedWeatherTemp,
                                    color = TvTextPrimary,
                                    fontSize = if (isMinimalClock) 15.sp else 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Default,
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        shadow = directTextShadow
                                    )
                                )
                            }
                            if (!isMinimalClock && weatherData.cityName.isNotBlank()) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "•",
                                    color = TvTextPrimary.copy(alpha = 0.8f),
                                    fontSize = 16.sp,
                                    style = TextStyle(shadow = directTextShadow)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = weatherData.cityName,
                                    color = TvTextPrimary.copy(alpha = 0.88f),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = dateFont,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = TextStyle(
                                        fontFamily = dateFont,
                                        shadow = directTextShadow
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Subtle Bottom-Start Info Badge (Slide counter + Music indicator + Exit hint)
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 36.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (photoList.size > 1 || resolvedMusicUrl.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.55f))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = null,
                        tint = TvAccentGold,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${currentIndex + 1} / ${photoList.size}",
                        color = TvTextPrimary.copy(alpha = 0.9f),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (resolvedMusicUrl.isNotBlank()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = TvAccentGold,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
            Text(
                text = stringResource(R.string.ambient_press_any_key),
                color = TvTextPrimary.copy(alpha = 0.78f),
                fontSize = 12.sp,
                style = TextStyle(shadow = directTextShadow)
            )
        }
    }
}

private fun buildSlideTransition(
    mode: String,
    slideIndex: Int
): ContentTransform {
    val effectiveMode = if (mode == "random") {
        val modes = listOf("crossfade", "slide", "zoom_fade", "blur_reveal", "flip_3d")
        modes[slideIndex % modes.size]
    } else mode

    return when (effectiveMode) {
        "slide" -> {
            (slideInHorizontally(
                animationSpec = tween(950, easing = FastOutSlowInEasing),
                initialOffsetX = { fullWidth -> fullWidth / 3 }
            ) + fadeIn(tween(950))) togetherWith
                (slideOutHorizontally(
                    animationSpec = tween(950, easing = FastOutSlowInEasing),
                    targetOffsetX = { fullWidth -> -fullWidth / 3 }
                ) + fadeOut(tween(950)))
        }
        "zoom_fade" -> {
            (scaleIn(
                animationSpec = tween(1050, easing = FastOutSlowInEasing),
                initialScale = 0.86f
            ) + fadeIn(tween(1050))) togetherWith
                (scaleOut(
                    animationSpec = tween(1050, easing = FastOutSlowInEasing),
                    targetScale = 1.14f
                ) + fadeOut(tween(1050)))
        }
        "blur_reveal" -> {
            (scaleIn(
                animationSpec = tween(1150, easing = FastOutSlowInEasing),
                initialScale = 1.20f
            ) + fadeIn(tween(1150))) togetherWith
                (scaleOut(
                    animationSpec = tween(950, easing = FastOutSlowInEasing),
                    targetScale = 0.94f
                ) + fadeOut(tween(950)))
        }
        "flip_3d" -> {
            (scaleIn(
                animationSpec = tween(950, easing = FastOutSlowInEasing),
                initialScale = 0.78f
            ) + slideInHorizontally(
                animationSpec = tween(950, easing = FastOutSlowInEasing),
                initialOffsetX = { it / 5 }
            ) + fadeIn(tween(950))) togetherWith
                (scaleOut(
                    animationSpec = tween(950, easing = FastOutSlowInEasing),
                    targetScale = 0.78f
                ) + fadeOut(tween(850)))
        }
        else -> {
            fadeIn(tween(1200, easing = LinearEasing)) togetherWith
                fadeOut(tween(1200, easing = LinearEasing))
        }
    }
}

private data class AtmosphericParticle(
    val xSeed: Float,
    val ySeed: Float,
    val size: Float,
    val speed: Float,
    val swayAmp: Float,
    val swayFreq: Float,
    val alpha: Float,
    val colorIndex: Int
)

@Composable
fun AtmosphericParticleOverlay(
    effect: String,
    modifier: Modifier = Modifier,
    particleCountOverride: Int? = null
) {
    val defaultCount = when (effect) {
        "rain" -> 95
        "snow" -> 80
        "stars" -> 85
        "fireflies" -> 50
        "sakura" -> 50
        "autumn" -> 42
        "bokeh" -> 28
        else -> 0
    }
    val particleCount = if (defaultCount == 0) 0 else (particleCountOverride ?: defaultCount).coerceAtLeast(0)
    if (particleCount == 0) return

    val particles = remember(effect, particleCount) {
        val rng = Random(effect.hashCode())
        List(particleCount) {
            AtmosphericParticle(
                xSeed = rng.nextFloat(),
                ySeed = rng.nextFloat(),
                size = rng.nextFloat(),
                speed = 0.45f + rng.nextFloat() * 0.95f,
                swayAmp = 0.01f + rng.nextFloat() * 0.045f,
                swayFreq = 1.0f + rng.nextFloat() * 3.0f,
                alpha = 0.35f + rng.nextFloat() * 0.60f,
                colorIndex = rng.nextInt(5)
            )
        }
    }

    val phaseState = ps.salsa.tvlauncher.ui.common.rememberContinuousAnimationPhase(
        periodMillis = 180_000L,
        isActive = true,
        frameDelayMillis = 20L
    )
    val tickState = remember(phaseState) {
        androidx.compose.runtime.derivedStateOf { phaseState.value * 100f }
    }

    val autumnColors = remember {
        listOf(
            Color(0xFFE67E22),
            Color(0xFFD35400),
            Color(0xFFF1C40F),
            Color(0xFFC0392B),
            Color(0xFFE59866)
        )
    }

    val sakuraColors = remember {
        listOf(
            Color(0xFFFFB7C5),
            Color(0xFFFFC0CB),
            Color(0xFFFFD1DC),
            Color(0xFFF8BBD0),
            Color(0xFFFFE4E8)
        )
    }

    val bokehColors = remember {
        listOf(
            Color(0xFFFFD54F),
            Color(0xFF4DD0E1),
            Color(0xFFBA68C8),
            Color(0xFFFF8A65),
            Color(0xFF81C784)
        )
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val tick = tickState.value

        particles.forEachIndexed { idx, p ->
            when (effect) {
                "snow" -> {
                    val yProgress = (p.ySeed + tick * p.speed * 0.14f) % 1f
                    val sway = sin((tick * p.swayFreq + idx) * 0.5f) * p.swayAmp
                    val xProgress = ((p.xSeed + sway) % 1f + 1f) % 1f
                    val cx = xProgress * w
                    val cy = yProgress * h
                    val radius = (2.2f + p.size * 5.8f).dp.toPx()

                    // Soft outer glow for larger foreground snowflakes
                    if (p.size > 0.55f) {
                        drawCircle(
                            color = Color.White.copy(alpha = p.alpha * 0.24f),
                            radius = radius * 2.1f,
                            center = Offset(cx, cy)
                        )
                    }
                    drawCircle(
                        color = Color.White.copy(alpha = p.alpha * 0.9f),
                        radius = radius,
                        center = Offset(cx, cy)
                    )
                }

                "rain" -> {
                    val yProgress = (p.ySeed + tick * p.speed * 0.65f) % 1f
                    val xProgress = ((p.xSeed + yProgress * 0.12f) % 1f + 1f) % 1f
                    val startX = xProgress * w
                    val startY = yProgress * h
                    val streakLen = (16f + p.size * 24f).dp.toPx()
                    drawLine(
                        color = Color(0xFFB3E5FC).copy(alpha = p.alpha * 0.48f),
                        start = Offset(startX, startY),
                        end = Offset(startX + streakLen * 0.18f, startY + streakLen),
                        strokeWidth = (1.1f + p.size * 1.1f).dp.toPx()
                    )
                }

                "fireflies" -> {
                    val yProgress = ((p.ySeed - tick * p.speed * 0.06f) % 1f + 1f) % 1f
                    val sway = sin((tick * p.swayFreq + idx) * 0.4f) * (p.swayAmp * 1.8f)
                    val xProgress = ((p.xSeed + sway) % 1f + 1f) % 1f
                    val pulse = (0.35f + 0.65f * ((sin(tick * 2.4f + idx) + 1f) * 0.5f))
                    val cx = xProgress * w
                    val cy = yProgress * h
                    val radius = (3f + p.size * 5f).dp.toPx()
                    val glowColor = if (p.colorIndex % 2 == 0) Color(0xFFFFD54F) else Color(0xFFFFF176)

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                glowColor.copy(alpha = p.alpha * pulse * 0.85f),
                                glowColor.copy(alpha = p.alpha * pulse * 0.25f),
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = radius * 3.4f
                        ),
                        radius = radius * 3.4f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = p.alpha * pulse),
                        radius = radius * 0.55f,
                        center = Offset(cx, cy)
                    )
                }

                "autumn", "sakura" -> {
                    val yProgress = (p.ySeed + tick * p.speed * 0.12f) % 1f
                    val sway = sin((tick * p.swayFreq + idx) * 0.5f) * (p.swayAmp * 1.6f)
                    val xProgress = ((p.xSeed + sway) % 1f + 1f) % 1f
                    val cx = xProgress * w
                    val cy = yProgress * h
                    val leafW = (6f + p.size * 9f).dp.toPx()
                    val leafH = leafW * 0.58f
                    val angle = (tick * 45f * p.speed + idx * 37f) % 360f
                    val color = if (effect == "autumn") {
                        autumnColors[p.colorIndex % autumnColors.size]
                    } else {
                        sakuraColors[p.colorIndex % sakuraColors.size]
                    }

                    rotate(degrees = angle, pivot = Offset(cx, cy)) {
                        drawOval(
                            color = color.copy(alpha = p.alpha * 0.88f),
                            topLeft = Offset(cx - leafW / 2f, cy - leafH / 2f),
                            size = Size(leafW, leafH)
                        )
                    }
                }

                "stars" -> {
                    val twinkle = 0.25f + 0.75f * ((cos(tick * 2.2f * p.speed + idx) + 1f) * 0.5f)
                    val cx = p.xSeed * w
                    val cy = p.ySeed * h * 0.85f
                    val radius = (1.2f + p.size * 2.6f).dp.toPx()
                    drawCircle(
                        color = Color.White.copy(alpha = p.alpha * twinkle),
                        radius = radius,
                        center = Offset(cx, cy)
                    )
                }

                "bokeh" -> {
                    val yProgress = ((p.ySeed - tick * p.speed * 0.035f) % 1f + 1f) % 1f
                    val sway = sin((tick * 0.6f + idx) * 0.35f) * p.swayAmp
                    val xProgress = ((p.xSeed + sway) % 1f + 1f) % 1f
                    val cx = xProgress * w
                    val cy = yProgress * h
                    val radius = (22f + p.size * 58f).dp.toPx()
                    val color = bokehColors[p.colorIndex % bokehColors.size]

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                color.copy(alpha = p.alpha * 0.10f),
                                color.copy(alpha = p.alpha * 0.24f),
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = radius
                        ),
                        radius = radius,
                        center = Offset(cx, cy)
                    )
                }
            }
        }
    }
}

/**
 * TV Remote-friendly dialog allowing the user to select a detected device/USB image folder,
 * launch the system folder picker, or enter a custom folder path.
 */
@Composable
fun TvFolderPickerDialog(
    currentFolderUri: String,
    onFolderSelected: (String) -> Unit,
    onLaunchSystemPicker: () -> Unit,
    onDismiss: () -> Unit
) {
    var detectedFolders by remember { mutableStateOf<List<CandidateImageFolder>>(emptyList()) }
    var isScanningFolders by remember { mutableStateOf(true) }
    val systemPickerFocusRequester = remember { FocusRequester() }
    val firstFolderFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        isScanningFolders = true
        detectedFolders = withContext(Dispatchers.IO) { scanCommonDeviceImageFolders() }
        isScanningFolders = false
        delay(60L)
        if (detectedFolders.isNotEmpty()) {
            runCatching { firstFolderFocusRequester.requestFocus() }
        } else {
            runCatching { systemPickerFocusRequester.requestFocus() }
        }
    }
    var customPathInput by remember(currentFolderUri) {
        mutableStateOf(if (currentFolderUri.startsWith("content://")) "" else currentFolderUri)
    }

    BackHandler {
        onDismiss()
    }

    val dialogContext = LocalContext.current
    val dialogConfig = LocalConfiguration.current
    val dialogLayoutDir = LocalLayoutDirection.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(
            LocalContext provides dialogContext,
            LocalConfiguration provides dialogConfig,
            LocalLayoutDirection provides dialogLayoutDir
        ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.78f))
                .pointerInput(Unit) {
                    detectTapGestures { onDismiss() }
                },
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .width(640.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF0E1629))
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(22.dp))
                    .pointerInput(Unit) {
                        detectTapGestures { /* consume dialog panel taps without stealing D-Pad focus */ }
                    }
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = null,
                            tint = TvAccentGold,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.slideshow_select_folder_btn),
                            color = TvTextPrimary,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    TvActionButton(
                        text = stringResource(R.string.action_cancel),
                        icon = Icons.Default.Close,
                        onClick = onDismiss,
                        baseColor = Color(0xFF1D2942),
                        focusedColor = TvAccentGold
                    )
                }

                // System Folder Picker Button
                TvActionButton(
                    text = stringResource(R.string.slideshow_system_folder_picker),
                    icon = Icons.Default.Folder,
                    onClick = onLaunchSystemPicker,
                    baseColor = TvAccentGold.copy(alpha = 0.88f),
                    focusedColor = TvAccentGold,
                    focusRequester = systemPickerFocusRequester,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                )

                // Detected device/USB folders
                if (detectedFolders.isNotEmpty()) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp),
                        contentPadding = PaddingValues(4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(detectedFolders, key = { _, it -> it.path }) { index, folder ->
                            val isSelected = currentFolderUri == folder.path
                            val rowFocusRequester = if (index == 0) {
                                firstFolderFocusRequester
                            } else {
                                remember(folder.path) { FocusRequester() }
                            }
                            TvFocusableCard(
                                onClick = {
                                    onFolderSelected(folder.path)
                                    onDismiss()
                                },
                                focusRequester = rowFocusRequester,
                                scaleUpRatio = 1.02f,
                                shape = RoundedCornerShape(12.dp),
                                useDefaultBorder = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                            ) { isFocused ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            when {
                                                isFocused -> TvAccentGold.copy(alpha = 0.24f)
                                                isSelected -> TvAccentGold.copy(alpha = 0.16f)
                                                else -> Color(0xFF090F1D)
                                            }
                                        )
                                        .border(
                                            width = when {
                                                isFocused -> 2.5.dp
                                                isSelected -> 1.5.dp
                                                else -> 1.dp
                                            },
                                            color = when {
                                                isFocused -> TvAccentGold
                                                isSelected -> TvAccentGold.copy(alpha = 0.7f)
                                                else -> Color.White.copy(alpha = 0.08f)
                                            },
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Folder,
                                            contentDescription = null,
                                            tint = TvAccentGold,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = folder.name,
                                                color = if (isFocused) TvAccentGold else TvTextPrimary,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${LocaleHelper.bidiIsolate(folder.path)} • ${folder.imageCount} photos",
                                                color = TvTextSecondary,
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .background(TvAccentGold, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = Color.Black,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Custom folder path input (requires pressing OK before opening keyboard)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TvTextField(
                        value = customPathInput,
                        onValueChange = { customPathInput = it },
                        placeholder = "/storage/emulated/0/Pictures",
                        leadingIcon = Icons.Default.Folder,
                        modifier = Modifier.weight(1f)
                    )
                    TvActionButton(
                        text = stringResource(R.string.action_save),
                        icon = Icons.Default.Check,
                        onClick = {
                            if (customPathInput.isNotBlank()) {
                                onFolderSelected(customPathInput.trim())
                                onDismiss()
                            }
                        },
                        baseColor = TvAccentGold.copy(alpha = 0.88f),
                        focusedColor = TvAccentGold,
                        modifier = Modifier.height(50.dp)
                    )
                }
            }
        }
        }
    }
}
