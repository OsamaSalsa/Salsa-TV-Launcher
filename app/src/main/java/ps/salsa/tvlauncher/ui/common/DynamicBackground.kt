package ps.salsa.tvlauncher.ui.common

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.graphics.createBitmap
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.TextureView
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import coil.compose.AsyncImage
import coil.request.ImageRequest
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.data.local.LauncherPreferences
import ps.salsa.tvlauncher.ui.iptv.buildResilientIptvExoPlayer
import ps.salsa.tvlauncher.ui.theme.TvMidnightBackground
import kotlinx.coroutines.delay
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class AuroraColors(
    val glow: Color = Color(0xFF38BDF8),   // Vibrant Cyan/Sky Blue
    val mid: Color = Color(0xFF2563EB),    // Rich Royal Blue
    val accent: Color = Color(0xFF9333EA), // Vivid Purple/Violet
    val deep: Color = Color(0xFF1E1B4B),   // Deep Indigo/Navy
    val base: Color = Color(0xFF020617),   // Rich Obsidian Black
    val teal: Color = Color(0xFF0D9488),   // Luminous Teal
    val magenta: Color = Color(0xFFDB2777),// Cinematic Magenta Glow
    val amber: Color = Color(0xFFD97706)   // Subtle Warm Amber Highlight
)

fun Modifier.safeBlur(radius: Dp, edgeTreatment: BlurredEdgeTreatment = BlurredEdgeTreatment.Rectangle): Modifier {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && hasHardwareRenderNode) {
            this.blur(radius, edgeTreatment)
        } else {
            this
        }
    } catch (_: Throwable) {
        this
    }
}

/**
 * Resamples sparse gradient keyframes into pre-allocated C1-continuous cosine-eased tables
 * so Skia hardware shaders never produce Mach bands without allocating per animation frame.
 */
private fun fillCosineGradientStops(
    stops: FloatArray,
    colorsInput: Array<Color>,
    keyframeCount: Int,
    outColors: IntArray,
    outPositions: FloatArray
) {
    val steps = outColors.size
    val lastIdx = steps - 1
    for (i in 0 until steps) {
        val t = i.toFloat() / lastIdx.toFloat()
        outPositions[i] = t
        var segIdx = 0
        while (segIdx < keyframeCount - 2 && t > stops[segIdx + 1]) {
            segIdx++
        }
        val p0 = stops[segIdx]
        val p1 = stops[segIdx + 1]
        val span = (p1 - p0).coerceAtLeast(0.0001f)
        val localT = ((t - p0) / span).coerceIn(0f, 1f)
        val easedT = 0.5f * (1f - cos(PI.toFloat() * localT))
        outColors[i] = lerp(colorsInput[segIdx], colorsInput[segIdx + 1], easedT).toArgb()
    }
}

private object AuroraDitherCache {
    val paint: Paint by lazy {
        val size = 64
        val bmp = createBitmap(size, size)
        val rand = java.util.Random(1337L)
        val pixels = IntArray(size * size)
        for (i in pixels.indices) {
            val bright = rand.nextBoolean()
            val lum = if (bright) 255 else 0
            val alpha = 1 + rand.nextInt(2)
            pixels[i] = android.graphics.Color.argb(alpha, lum, lum, lum)
        }
        bmp.setPixels(pixels, 0, size, 0, 0, size, size)
        Paint(Paint.DITHER_FLAG).apply {
            isDither = true
            isFilterBitmap = false
            shader = BitmapShader(bmp, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
        }
    }
}

private class AuroraOffscreenBuffer {
    val width = 256
    val height = 144
    val bitmap: Bitmap = createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas: android.graphics.Canvas = android.graphics.Canvas(bitmap)
    val drawPaint: Paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG).apply {
        isDither = true
        isFilterBitmap = true
    }
    val blitPaint: Paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG).apply {
        isDither = true
        isFilterBitmap = true
    }
    val dstRect = android.graphics.RectF()
    var lastColorHash: Int = 0
    var hasRendered: Boolean = false
    var isRecycled: Boolean = false

    // Reusable scratch buffers so 280ms color transitions allocate zero heap memory per frame
    private val keyPositions = FloatArray(5)
    private val keyColors = Array(5) { Color.Transparent }
    private val cols12 = IntArray(12)
    private val pos12 = FloatArray(12)
    private val cols10 = IntArray(10)
    private val pos10 = FloatArray(10)

    private val topVignetteStops = floatArrayOf(0.00f, 0.45f, 1.00f)
    private val topVignetteColors = arrayOf(
        Color.Black.copy(alpha = 0.68f),
        Color.Black.copy(alpha = 0.24f),
        Color.Black.copy(alpha = 0f)
    )
    private val brVignetteStops = floatArrayOf(0.00f, 0.52f, 1.00f)
    private val brVignetteColors = arrayOf(
        Color.Black.copy(alpha = 0.86f),
        Color.Black.copy(alpha = 0.36f),
        Color.Black.copy(alpha = 0f)
    )
    private val topVignetteShader: LinearGradient by lazy {
        val c = IntArray(10)
        val p = FloatArray(10)
        fillCosineGradientStops(topVignetteStops, topVignetteColors, 3, c, p)
        LinearGradient(0f, 0f, 0f, height * 0.30f, c, p, Shader.TileMode.CLAMP)
    }
    private val brVignetteShader: RadialGradient by lazy {
        val c = IntArray(10)
        val p = FloatArray(10)
        fillCosineGradientStops(brVignetteStops, brVignetteColors, 3, c, p)
        RadialGradient(width * 1.05f, height * 1.05f, width * 0.68f, c, p, Shader.TileMode.CLAMP)
    }

    private var lastMotionBucket: Int = Int.MIN_VALUE

    fun renderIfNeeded(
        glow: Color,
        teal: Color,
        mid: Color,
        accent: Color,
        deep: Color,
        base: Color,
        magenta: Color,
        amber: Color,
        motionTimeSec: Float = 0f,
        animateMotion: Boolean = false
    ) {
        if (isRecycled || bitmap.isRecycled) return
        var hash = glow.toArgb()
        hash = 31 * hash + teal.toArgb()
        hash = 31 * hash + mid.toArgb()
        hash = 31 * hash + accent.toArgb()
        hash = 31 * hash + deep.toArgb()
        hash = 31 * hash + base.toArgb()
        hash = 31 * hash + magenta.toArgb()
        hash = 31 * hash + amber.toArgb()
        val motionBucket = if (animateMotion) (motionTimeSec * 24f).toInt() else 0
        if (hasRendered && hash == lastColorHash && motionBucket == lastMotionBucket) return
        lastColorHash = hash
        lastMotionBucket = motionBucket
        hasRendered = true

        val w = width.toFloat()
        val h = height.toFloat()
        val nc = canvas

        // Smooth, organic Lissajous slow-motion offsets when animated aurora mode is active
        val t = if (animateMotion) motionTimeSec else 0f
        val bgShiftX = if (animateMotion) w * 0.16f * sin(t * 0.17f) else 0f
        val bgShiftY = if (animateMotion) h * 0.14f * cos(t * 0.13f) else 0f

        nc.drawColor(base.toArgb())

        // 1) Seamless multi-stop diagonal backdrop gradient
        keyPositions[0] = 0.00f; keyPositions[1] = 0.38f; keyPositions[2] = 0.72f; keyPositions[3] = 1.00f
        keyColors[0] = deep.copy(alpha = 0.62f)
        keyColors[1] = accent.copy(alpha = 0.28f)
        keyColors[2] = base.copy(alpha = 0.78f)
        keyColors[3] = base
        fillCosineGradientStops(keyPositions, keyColors, 4, cols12, pos12)
        drawPaint.shader = LinearGradient(
            bgShiftX, bgShiftY,
            w - bgShiftX, h - bgShiftY,
            cols12, pos12, Shader.TileMode.CLAMP
        )
        nc.drawRect(0f, 0f, w, h, drawPaint)

        // 2) Middle-left rich cobalt/sapphire bloom
        keyPositions[0] = 0.00f; keyPositions[1] = 0.45f; keyPositions[2] = 1.00f
        keyColors[0] = mid.copy(alpha = 0.78f)
        keyColors[1] = deep.copy(alpha = 0.36f)
        keyColors[2] = deep.copy(alpha = 0f)
        fillCosineGradientStops(keyPositions, keyColors, 3, cols10, pos10)
        val midCx = w * (0.22f + if (animateMotion) 0.26f * sin(t * 0.21f) else 0f)
        val midCy = h * (0.42f + if (animateMotion) 0.24f * cos(t * 0.17f + 0.5f) else 0f)
        val midR = w * (0.95f + if (animateMotion) 0.08f * sin(t * 0.19f) else 0f)
        drawPaint.shader = RadialGradient(midCx, midCy, midR, cols10, pos10, Shader.TileMode.CLAMP)
        nc.drawCircle(midCx, midCy, midR, drawPaint)

        // 3) Upper-right luminous Teal & Cyan atmospheric beam
        keyPositions[0] = 0.00f; keyPositions[1] = 0.48f; keyPositions[2] = 1.00f
        keyColors[0] = teal.copy(alpha = 0.72f)
        keyColors[1] = glow.copy(alpha = 0.30f)
        keyColors[2] = teal.copy(alpha = 0f)
        fillCosineGradientStops(keyPositions, keyColors, 3, cols10, pos10)
        val tealCx = w * (0.75f + if (animateMotion) -0.32f * sin(t * 0.16f + 1.1f) else 0f)
        val tealCy = h * (0.16f + if (animateMotion) 0.26f * sin(t * 0.23f + 0.4f) else 0f)
        val tealR = w * (0.80f + if (animateMotion) 0.07f * cos(t * 0.22f) else 0f)
        drawPaint.shader = RadialGradient(tealCx, tealCy, tealR, cols10, pos10, Shader.TileMode.CLAMP)
        nc.save()
        nc.scale(
            1.10f + if (animateMotion) 0.10f * sin(t * 0.15f) else 0f,
            0.54f + if (animateMotion) 0.08f * cos(t * 0.18f) else 0f,
            tealCx,
            tealCy
        )
        nc.drawCircle(tealCx, tealCy, tealR, drawPaint)
        nc.restore()

        // 4) Top-center luminous Cyan hotspot band
        keyPositions[0] = 0.00f; keyPositions[1] = 0.24f; keyPositions[2] = 0.55f; keyPositions[3] = 0.80f; keyPositions[4] = 1.00f
        keyColors[0] = Color.White.copy(alpha = 0.32f)
        keyColors[1] = glow.copy(alpha = 0.64f)
        keyColors[2] = mid.copy(alpha = 0.34f)
        keyColors[3] = accent.copy(alpha = 0.12f)
        keyColors[4] = deep.copy(alpha = 0f)
        fillCosineGradientStops(keyPositions, keyColors, 5, cols12, pos12)
        val cyanCx = w * (0.35f + if (animateMotion) 0.34f * cos(t * 0.14f + 2.0f) else 0f)
        val cyanCy = h * (0.12f + if (animateMotion) 0.24f * sin(t * 0.19f + 0.8f) else 0f)
        val cyanR = w * (0.85f + if (animateMotion) 0.09f * sin(t * 0.16f + 1.2f) else 0f)
        drawPaint.shader = RadialGradient(cyanCx, cyanCy, cyanR, cols12, pos12, Shader.TileMode.CLAMP)
        nc.save()
        nc.scale(
            1.05f + if (animateMotion) 0.10f * cos(t * 0.13f) else 0f,
            0.48f + if (animateMotion) 0.08f * sin(t * 0.21f) else 0f,
            cyanCx,
            cyanCy
        )
        nc.drawCircle(cyanCx, cyanCy, cyanR, drawPaint)
        nc.restore()

        // 5) Right-side Magenta & Purple glow streak
        keyPositions[0] = 0.00f; keyPositions[1] = 0.50f; keyPositions[2] = 1.00f
        keyColors[0] = magenta.copy(alpha = 0.66f)
        keyColors[1] = accent.copy(alpha = 0.28f)
        keyColors[2] = magenta.copy(alpha = 0f)
        fillCosineGradientStops(keyPositions, keyColors, 3, cols10, pos10)
        val magCx = w * (0.82f + if (animateMotion) -0.34f * cos(t * 0.18f + 0.7f) else 0f)
        val magCy = h * (0.36f + if (animateMotion) 0.30f * sin(t * 0.24f + 1.5f) else 0f)
        val magR = w * (0.72f + if (animateMotion) 0.08f * cos(t * 0.20f) else 0f)
        drawPaint.shader = RadialGradient(magCx, magCy, magR, cols10, pos10, Shader.TileMode.CLAMP)
        nc.save()
        nc.scale(
            1.20f + if (animateMotion) 0.10f * sin(t * 0.17f + 0.9f) else 0f,
            0.48f + if (animateMotion) 0.09f * cos(t * 0.14f) else 0f,
            magCx,
            magCy
        )
        nc.drawCircle(magCx, magCy, magR, drawPaint)
        nc.restore()

        // 6) Bottom-left warm Amber/Gold subtle highlight
        keyPositions[0] = 0.00f; keyPositions[1] = 0.55f; keyPositions[2] = 1.00f
        keyColors[0] = amber.copy(alpha = 0.34f)
        keyColors[1] = accent.copy(alpha = 0.10f)
        keyColors[2] = accent.copy(alpha = 0f)
        fillCosineGradientStops(keyPositions, keyColors, 3, cols10, pos10)
        val ambCx = w * (0.15f + if (animateMotion) 0.42f * sin(t * 0.13f + 2.6f) else 0f)
        val ambCy = h * (0.88f + if (animateMotion) -0.26f * cos(t * 0.20f + 0.3f) else 0f)
        val ambR = w * (0.62f + if (animateMotion) 0.08f * sin(t * 0.15f) else 0f)
        drawPaint.shader = RadialGradient(ambCx, ambCy, ambR, cols10, pos10, Shader.TileMode.CLAMP)
        nc.save()
        nc.scale(1.05f, 0.54f, ambCx, ambCy)
        nc.drawCircle(ambCx, ambCy, ambR, drawPaint)
        nc.restore()

        // 7) Smooth top cinematic vignette (cached shader)
        drawPaint.shader = topVignetteShader
        nc.drawRect(0f, 0f, w, h * 0.30f, drawPaint)

        // 8) Bottom-right corner rich vignette (cached shader)
        drawPaint.shader = brVignetteShader
        nc.drawCircle(w * 1.05f, h * 1.05f, w * 0.68f, drawPaint)
    }

    fun release() {
        isRecycled = true
        if (!bitmap.isRecycled) {
            bitmap.recycle()
        }
    }
}

@Composable
fun AuroraBackground(
    target: AuroraColors = AuroraColors(),
    animateMotion: Boolean = false,
    isActive: Boolean = true,
    modifier: Modifier = Modifier,
    content: (@Composable () -> Unit)? = null
) {
    val spec = remember { tween<Color>(450) }
    val glowState = animateColorAsState(target.glow, spec, label = "glow")
    val tealState = animateColorAsState(target.teal, spec, label = "teal")
    val midState = animateColorAsState(target.mid, spec, label = "mid")
    val accentState = animateColorAsState(target.accent, spec, label = "accent")
    val deepState = animateColorAsState(target.deep, spec, label = "deep")
    val baseState = animateColorAsState(target.base, spec, label = "base")
    val magentaState = animateColorAsState(target.magenta, spec, label = "magenta")
    val amberState = animateColorAsState(target.amber, spec, label = "amber")

    val lifecycleOwner = LocalLifecycleOwner.current
    var isLifecycleActive by remember(lifecycleOwner) {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))
    }
    DisposableEffect(lifecycleOwner, animateMotion) {
        if (!animateMotion) {
            onDispose { }
        } else {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_START, Lifecycle.Event.ON_RESUME -> isLifecycleActive = true
                    Lifecycle.Event.ON_STOP -> isLifecycleActive = false
                    else -> {}
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }
    }

    var motionTimeSec by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(animateMotion, isLifecycleActive, isActive) {
        if (animateMotion && isLifecycleActive && isActive) {
            var lastNanos = System.nanoTime()
            while (true) {
                delay(42L) // ~24 fps smooth liquid slow drift with full gradient fidelity
                val now = System.nanoTime()
                val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.25f)
                lastNanos = now
                motionTimeSec += dt
            }
        }
    }

    val buffer = remember { AuroraOffscreenBuffer() }
    DisposableEffect(buffer) {
        onDispose { buffer.release() }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val w = size.width
            val h = size.height
            if (w <= 1f || h <= 1f || buffer.isRecycled || buffer.bitmap.isRecycled) return@Canvas

            buffer.renderIfNeeded(
                glow = glowState.value,
                teal = tealState.value,
                mid = midState.value,
                accent = accentState.value,
                deep = deepState.value,
                base = baseState.value,
                magenta = magentaState.value,
                amber = amberState.value,
                motionTimeSec = motionTimeSec,
                animateMotion = animateMotion
            )

            drawIntoCanvas { canvas ->
                val nc = canvas.nativeCanvas
                buffer.dstRect.set(0f, 0f, w, h)
                nc.drawBitmap(buffer.bitmap, null, buffer.dstRect, buffer.blitPaint)
                if (hasHardwareRenderNode) {
                    nc.drawRect(0f, 0f, w, h, AuroraDitherCache.paint)
                }
            }
        }

        content?.invoke()
    }
}

@Composable
fun AuroraBackground(
    colors: AuroraColors,
    animateMotion: Boolean = false,
    isActive: Boolean = true,
    modifier: Modifier = Modifier
) {
    AuroraBackground(
        target = colors,
        animateMotion = animateMotion,
        isActive = isActive,
        modifier = modifier,
        content = null
    )
}

@Composable
fun DynamicBackground(
    targetColorInt: Int? = null,
    auroraColors: AuroraColors = AuroraColors(),
    isEnabled: Boolean = true,
    wallpaperMode: String = "animated_aurora",
    customWallpaperUrl: String = "",
    wallpaperVisibility: Int = 100,
    dynamicAuroraPaletteId: String? = null,
    isActive: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val clampedVisibility = wallpaperVisibility.coerceIn(10, 100)
    val dimAlphaState = animateFloatAsState(
        targetValue = (100 - clampedVisibility) / 100f,
        animationSpec = tween(240),
        label = "wallpaper_dim_alpha"
    )
    val prefsForPalette = remember(context) {
        (context.applicationContext as? ps.salsa.tvlauncher.SalsaTvApp)?.preferences
            ?: LauncherPreferences(context)
    }
    val savedPaletteId by prefsForPalette.dynamicAuroraPaletteFlow.collectAsState(initial = "aurora_classic")
    val effectivePaletteId = dynamicAuroraPaletteId ?: savedPaletteId

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TvMidnightBackground)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            val hasValidCustomMedia = (wallpaperMode == "custom" || wallpaperMode == "preset" || wallpaperMode == "video") &&
                customWallpaperUrl.isNotBlank() &&
                customWallpaperUrl != "aurora_gradient" &&
                !customWallpaperUrl.contains("1543946207")
            val isVideoWallpaper = hasValidCustomMedia && (
                wallpaperMode == "video" || isVideoWallpaperUrl(customWallpaperUrl)
                )
            if (isVideoWallpaper) {
                LocalVideoWallpaperPlayer(
                    videoUrl = customWallpaperUrl,
                    fallbackColors = auroraColors
                )
            } else if (hasValidCustomMedia) {
                val wallpaperRequest = remember(context, customWallpaperUrl) {
                    val dm = context.resources.displayMetrics
                    val maxW = dm.widthPixels.coerceIn(720, 1920)
                    val maxH = dm.heightPixels.coerceIn(480, 1080)
                    ImageRequest.Builder(context)
                        .data(customWallpaperUrl)
                        .addHeader("User-Agent", ps.salsa.tvlauncher.ui.home.LAUNCHER_IMAGE_USER_AGENT)
                        .size(maxW, maxH)
                        .precision(coil.size.Precision.INEXACT)
                        .allowRgb565(true)
                        .allowHardware(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                        .crossfade(200)
                        .build()
                }
                AsyncImage(
                    model = wallpaperRequest,
                    contentDescription = "Active Wallpaper",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else if (wallpaperMode == "animated_aurora") {
                val preset = remember(effectivePaletteId) {
                    resolveDynamicAuroraPalette(effectivePaletteId)
                }
                val activeColors = if (preset.isAppReactive) auroraColors else preset.colors
                AuroraBackground(
                    target = activeColors,
                    animateMotion = true,
                    isActive = isActive
                )
            } else if (isEnabled) {
                AuroraBackground(colors = auroraColors, isActive = isActive)
            }
        }

        // Unified eye-comfort dimming layer drawn in draw phase (zero recomposition of content)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val alpha = dimAlphaState.value
                    if (alpha > 0.001f) {
                        drawRect(Color.Black.copy(alpha = alpha))
                    }
                }
        )

        // App Content Layer (Outside mirrored box)
        content()
    }
}

private val VIDEO_WALLPAPER_EXTENSIONS = setOf("mp4", "mkv", "webm", "mov", "avi", "m4v", "ts", "3gp", "m3u8")

fun isVideoWallpaperUrl(url: String): Boolean {
    val clean = url.trim().substringBefore("?").lowercase()
    if (clean.isBlank()) return false
    if (clean.contains("custom_wallpaper_video")) return true
    val ext = clean.substringAfterLast('.', "")
    return ext in VIDEO_WALLPAPER_EXTENSIONS
}

@OptIn(UnstableApi::class)
@Composable
fun LocalVideoWallpaperPlayer(
    videoUrl: String,
    fallbackColors: AuroraColors = AuroraColors()
) {
    val context = LocalContext.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val cleanUrl = remember(videoUrl) { videoUrl.trim().substringBefore("?") }
    var preferSoftwareVideoDecoder by remember(cleanUrl) { mutableStateOf(false) }
    var hasRenderedFirstFrame by remember(cleanUrl) { mutableStateOf(false) }
    var playbackFailed by remember(cleanUrl) { mutableStateOf(false) }
    var stoppedByLifecycle by remember { mutableStateOf(false) }
    var playerViewRef by remember { mutableStateOf<LightweightVideoSurfaceView?>(null) }

    val exoPlayer: ExoPlayer = remember(preferSoftwareVideoDecoder) {
        buildResilientIptvExoPlayer(
            context = context,
            preferSoftwareVideoDecoder = preferSoftwareVideoDecoder,
            mainHandler = mainHandler,
            onUnsupportedAudioDetected = { player, _ ->
                player.trackSelectionParameters = player.trackSelectionParameters
                    .buildUpon()
                    .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, true)
                    .build()
            }
        ).apply {
            repeatMode = Player.REPEAT_MODE_ONE
            volume = 0f
            videoScalingMode = C.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING
            trackSelectionParameters = trackSelectionParameters
                .buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, true)
                .build()
        }
    }

    LaunchedEffect(exoPlayer, cleanUrl) {
        var waited = 0
        while (playerViewRef == null && waited < 500) {
            delay(20L)
            waited += 20
        }
        try {
            playerViewRef?.let { pv ->
                if (pv.player !== exoPlayer) {
                    pv.player = exoPlayer
                }
                (pv.videoSurfaceView as? TextureView)?.let { tv ->
                    exoPlayer.setVideoTextureView(tv)
                }
            }
        } catch (_: Exception) {}

        val mediaUri = when {
            cleanUrl.startsWith("/") -> Uri.fromFile(File(cleanUrl))
            cleanUrl.startsWith("file://") -> Uri.parse(cleanUrl)
            else -> Uri.parse(videoUrl.trim())
        }
        try {
            exoPlayer.stop()
            exoPlayer.setMediaItem(MediaItem.fromUri(mediaUri))
            exoPlayer.repeatMode = Player.REPEAT_MODE_ONE
            exoPlayer.volume = 0f
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        } catch (_: Exception) {
            playbackFailed = true
        }
    }

    // Watchdog: if hardware decoder renders zero frames after 2.4s, fall back to software decoder automatically
    LaunchedEffect(exoPlayer, cleanUrl, hasRenderedFirstFrame, preferSoftwareVideoDecoder, stoppedByLifecycle) {
        if (!hasRenderedFirstFrame && !preferSoftwareVideoDecoder && !playbackFailed) {
            delay(2400L)
            if (!stoppedByLifecycle && !hasRenderedFirstFrame && !preferSoftwareVideoDecoder) {
                preferSoftwareVideoDecoder = true
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    stoppedByLifecycle = true
                    try {
                        exoPlayer.playWhenReady = false
                        exoPlayer.pause()
                    } catch (_: Exception) {}
                }
                Lifecycle.Event.ON_START -> {
                    if (stoppedByLifecycle) {
                        stoppedByLifecycle = false
                        try {
                            playerViewRef?.let { pv ->
                                if (pv.player !== exoPlayer) pv.player = exoPlayer
                                (pv.videoSurfaceView as? TextureView)?.let { tv ->
                                    exoPlayer.setVideoTextureView(tv)
                                }
                            }
                            if (exoPlayer.playbackState == Player.STATE_IDLE) {
                                exoPlayer.prepare()
                            }
                            exoPlayer.playWhenReady = true
                        } catch (_: Exception) {}
                    }
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onRenderedFirstFrame() {
                hasRenderedFirstFrame = true
                playbackFailed = false
            }

            override fun onPlayerError(error: PlaybackException) {
                if (!preferSoftwareVideoDecoder) {
                    preferSoftwareVideoDecoder = true
                } else {
                    playbackFailed = true
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            playerViewRef?.player = null
            playerViewRef = null
            try { exoPlayer.stop() } catch (_: Exception) {}
            try { exoPlayer.clearVideoSurface() } catch (_: Exception) {}
            try { exoPlayer.release() } catch (_: Exception) {}
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (!hasRenderedFirstFrame || playbackFailed) {
            AuroraBackground(colors = fallbackColors)
        }
        if (!playbackFailed) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    LightweightVideoSurfaceView(ctx, useTextureView = true).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        isFocusable = false
                        isFocusableInTouchMode = false
                        resizeMode = LightweightVideoSurfaceView.RESIZE_MODE_ZOOM
                        player = exoPlayer
                        playerViewRef = this
                    }
                },
                update = { view ->
                    view.isFocusable = false
                    view.isFocusableInTouchMode = false
                    if (view.player !== exoPlayer) {
                        view.player = exoPlayer
                    }
                    view.resizeMode = LightweightVideoSurfaceView.RESIZE_MODE_ZOOM
                    playerViewRef = view
                },
                onRelease = { view ->
                    view.player = null
                    if (playerViewRef === view) playerViewRef = null
                }
            )
        }
    }
}

/**
 * Renders the user's primary background (Aurora gradient or active custom/preset wallpaper)
 * with the calm, dimmed ambient veil used in the Clock screensaver for eye comfort.
 */
@Composable
fun DimmedAmbientBackground(
    auroraColors: AuroraColors = AuroraColors(),
    wallpaperMode: String = "animated_aurora",
    customWallpaperUrl: String = "",
    wallpaperVisibility: Int = 100,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    DynamicBackground(
        auroraColors = auroraColors,
        isEnabled = true,
        wallpaperMode = wallpaperMode,
        customWallpaperUrl = customWallpaperUrl,
        wallpaperVisibility = wallpaperVisibility
    ) {
        Box(modifier = modifier.fillMaxSize()) {
            // Soft ambient glow orbs matching ClockDateScreensaver
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(auroraColors.glow.copy(alpha = 0.20f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(w * 0.28f, h * 0.32f),
                        radius = w * 0.36f
                    ),
                    center = androidx.compose.ui.geometry.Offset(w * 0.28f, h * 0.32f),
                    radius = w * 0.36f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(auroraColors.accent.copy(alpha = 0.18f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(w * 0.74f, h * 0.68f),
                        radius = w * 0.32f
                    ),
                    center = androidx.compose.ui.geometry.Offset(w * 0.74f, h * 0.68f),
                    radius = w * 0.32f
                )
            }

            // Calm dimmed screensaver-clock veil for eye-friendly flat UI contrast
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF030712).copy(alpha = 0.44f),
                                Color(0xFF020617).copy(alpha = 0.76f)
                            )
                        )
                    )
            )

            content()
        }
    }
}

