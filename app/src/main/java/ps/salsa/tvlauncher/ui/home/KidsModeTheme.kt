package ps.salsa.tvlauncher.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.ui.common.AuroraBackground
import ps.salsa.tvlauncher.ui.common.AuroraColors
import ps.salsa.tvlauncher.ui.theme.resolveKidsFontFamily

const val KIDS_WALLPAPER_DYNAMIC = "dynamic"
const val LAUNCHER_IMAGE_USER_AGENT = "SalsaTVLauncher/3.2 (https://github.com/OsamaSalsa/Salsa-TV-Launcher)"

fun buildThemedImageRequest(
    context: android.content.Context,
    url: String,
    crossfadeMs: Int = 300,
    maxWidth: Int = 1920,
    maxHeight: Int = 1080
): ImageRequest {
    val dm = context.resources.displayMetrics
    val targetW = dm.widthPixels.coerceIn(320, maxWidth)
    val targetH = dm.heightPixels.coerceIn(200, maxHeight)
    return ImageRequest.Builder(context)
        .data(url)
        .addHeader("User-Agent", LAUNCHER_IMAGE_USER_AGENT)
        .size(targetW, targetH)
        .precision(coil.size.Precision.INEXACT)
        .allowRgb565(true)
        .allowHardware(android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O)
        .diskCachePolicy(CachePolicy.ENABLED)
        .memoryCachePolicy(CachePolicy.ENABLED)
        .apply {
            if (crossfadeMs > 0) crossfade(crossfadeMs)
        }
        .build()
}

enum class KidsThemeId(
    val id: String,
    val titleResId: Int,
    val badgeResId: Int,
    val githubWallpaperUrl: String,
    val previewColorHex: Long
) {
    UNICORN(
        id = "unicorn",
        titleResId = R.string.kids_theme_unicorn_title,
        badgeResId = R.string.kids_theme_girls_badge,
        githubWallpaperUrl = "https://raw.githubusercontent.com/OsamaSalsa/Salsa-TV-Launcher/main/kids_themes/theme_1_unicorn.jpg",
        previewColorHex = 0xFFFF66C4
    ),
    GARDEN(
        id = "garden",
        titleResId = R.string.kids_theme_garden_title,
        badgeResId = R.string.kids_theme_girls_badge,
        githubWallpaperUrl = "https://raw.githubusercontent.com/OsamaSalsa/Salsa-TV-Launcher/main/kids_themes/theme_2_garden.jpg",
        previewColorHex = 0xFFFFB74D
    ),
    SPACE(
        id = "space",
        titleResId = R.string.kids_theme_space_title,
        badgeResId = R.string.kids_theme_boys_badge,
        githubWallpaperUrl = "https://raw.githubusercontent.com/OsamaSalsa/Salsa-TV-Launcher/main/kids_themes/theme_3_space.jpg",
        previewColorHex = 0xFF00D4FF
    ),
    DINO(
        id = "dino",
        titleResId = R.string.kids_theme_dino_title,
        badgeResId = R.string.kids_theme_boys_badge,
        githubWallpaperUrl = "https://raw.githubusercontent.com/OsamaSalsa/Salsa-TV-Launcher/main/kids_themes/theme_4_dino.jpg",
        previewColorHex = 0xFF58B947
    );

    companion object {
        fun fromId(rawId: String?): KidsThemeId {
            val clean = rawId?.trim()?.lowercase().orEmpty()
            return entries.firstOrNull { it.id == clean } ?: UNICORN
        }
    }
}

data class KidsThemeVisualSpec(
    val themeId: KidsThemeId,
    val fallbackGradient: List<Color>,
    val dynamicAuroraColors: AuroraColors,
    val topScrimColor: Color,
    val clockColor: Color,
    val headerOutlineColor: Color,
    val cardTextColor: Color,
    val cardTextOutlineColor: Color,
    val avatarRingColor: Color,
    val avatarFillColor: Color,
    val avatarIconTint: Color,
    val avatarBadgeBgColor: Color,
    val focusHaloColor: Color,
    val focusBorderColor: Color,
    val channelTileBgPalette: List<Color>,
    val channelTileBorderPalette: List<Color>,
    val appTileBgPalette: List<Color>,
    val appTileBorderPalette: List<Color>,
    val cardCornerDp: Dp,
    val cardBorderWidthDp: Dp,
    val useInnerWhiteFrame: Boolean = false,
    val useShelfContainers: Boolean = false,
    val shelfBgColor: Color = Color.Transparent,
    val shelfTabBgColor: Color = Color.Transparent,
    val useCircularTopChannelBadge: Boolean = false,
    val useBottomPillChannelBadge: Boolean = false,
    val hasComicBottomShadow: Boolean = false,
    val useUppercaseHeaders: Boolean = false,
    val glossyHighlightAlpha: Float = 0.28f
)

fun resolveKidsThemeSpec(themeId: String?): KidsThemeVisualSpec {
    return when (KidsThemeId.fromId(themeId)) {
        KidsThemeId.UNICORN -> KidsThemeVisualSpec(
            themeId = KidsThemeId.UNICORN,
            fallbackGradient = listOf(
                Color(0xFFF6C2EA),
                Color(0xFFD5CCFF),
                Color(0xFFB3E6FF),
                Color(0xFFBDF5E3)
            ),
            dynamicAuroraColors = AuroraColors(
                glow = Color(0xFFFF6EC7),
                teal = Color(0xFF67E8F9),
                mid = Color(0xFF6D28D9),
                accent = Color(0xFFA78BFA),
                deep = Color(0xFF3E1C59),
                base = Color(0xFF26103D),
                magenta = Color(0xFFF472B6),
                amber = Color(0xFFFDE68A)
            ),
            topScrimColor = Color(0x28432356),
            clockColor = Color.White,
            headerOutlineColor = Color(0xFF432356),
            cardTextColor = Color.White,
            cardTextOutlineColor = Color(0xFF3E2252),
            avatarRingColor = Color.White,
            avatarFillColor = Color(0xFFFFD8EC),
            avatarIconTint = Color(0xFFD63B9A),
            avatarBadgeBgColor = Color(0xFFFF5CC8),
            focusHaloColor = Color(0xFFFF5CC8),
            focusBorderColor = Color.White,
            channelTileBgPalette = listOf(
                Color(0xBFFCE3EE),
                Color(0xBFDBEEFE),
                Color(0xBFFFF8DB),
                Color(0xBFE1F7F0),
                Color(0xBFEEE3FE)
            ),
            channelTileBorderPalette = listOf(
                Color(0xFFF68BB8),
                Color(0xFF69B5F8),
                Color(0xFFFFE26A),
                Color(0xFF83DFC3),
                Color(0xFFB98CF8)
            ),
            appTileBgPalette = listOf(
                Color(0xFFF96172),
                Color(0xFFFA9B3B),
                Color(0xFFFFDD58),
                Color(0xFF53C978),
                Color(0xFF4CA5F5)
            ),
            appTileBorderPalette = listOf(
                Color.White,
                Color.White,
                Color.White,
                Color.White,
                Color.White
            ),
            cardCornerDp = 22.dp,
            cardBorderWidthDp = 3.5.dp,
            useInnerWhiteFrame = true,
            glossyHighlightAlpha = 0.34f
        )

        KidsThemeId.GARDEN -> KidsThemeVisualSpec(
            themeId = KidsThemeId.GARDEN,
            fallbackGradient = listOf(
                Color(0xFFECA09B),
                Color(0xFFF2AA95),
                Color(0xFFC492D4),
                Color(0xFF836AB3)
            ),
            dynamicAuroraColors = AuroraColors(
                glow = Color(0xFFFB7185),
                teal = Color(0xFF34D399),
                mid = Color(0xFF9D174D),
                accent = Color(0xFFF472B6),
                deep = Color(0xFF4F1D3A),
                base = Color(0xFF2E1025),
                magenta = Color(0xFFE879F9),
                amber = Color(0xFFFBBF24)
            ),
            topScrimColor = Color(0x2E3F1D2C),
            clockColor = Color.White,
            headerOutlineColor = Color(0xFF4F2636),
            cardTextColor = Color.White,
            cardTextOutlineColor = Color(0xFF4A2535),
            avatarRingColor = Color(0xFFFFD469),
            avatarFillColor = Color(0xFFFFE7D9),
            avatarIconTint = Color(0xFFC85B8E),
            avatarBadgeBgColor = Color(0xFFFFB74D),
            focusHaloColor = Color(0xFFFFD469),
            focusBorderColor = Color(0xFFFFF3C4),
            channelTileBgPalette = listOf(
                Color(0xBFFBE3DF),
                Color(0xBFEDE4FD),
                Color(0xBFDBEFF8),
                Color(0xBFF8E2F2),
                Color(0xBFFAF1DB)
            ),
            channelTileBorderPalette = listOf(
                Color(0xFFEE7F6E),
                Color(0xFFA983F5),
                Color(0xFF5EB3DB),
                Color(0xFFDE7AC4),
                Color(0xFFE7BF59)
            ),
            appTileBgPalette = listOf(
                Color(0xFFEFD2FA),
                Color(0xFFFFDFC4),
                Color(0xFFD6F6E9),
                Color(0xFFDFDFFF),
                Color(0xFFFFD2E5)
            ),
            appTileBorderPalette = listOf(
                Color(0xFFB48CF2),
                Color(0xFFF29D6B),
                Color(0xFF66BA9D),
                Color(0xFF809DF0),
                Color(0xFFE878A8)
            ),
            cardCornerDp = 20.dp,
            cardBorderWidthDp = 3.5.dp,
            useBottomPillChannelBadge = true,
            glossyHighlightAlpha = 0.25f
        )

        KidsThemeId.SPACE -> KidsThemeVisualSpec(
            themeId = KidsThemeId.SPACE,
            fallbackGradient = listOf(
                Color(0xFF0A1238),
                Color(0xFF141E5A),
                Color(0xFF1B1958),
                Color(0xFF070C29)
            ),
            dynamicAuroraColors = AuroraColors(
                glow = Color(0xFF00D4FF),
                teal = Color(0xFF06B6D4),
                mid = Color(0xFF1E3A8A),
                accent = Color(0xFF3B82F6),
                deep = Color(0xFF0A1438),
                base = Color(0xFF050A1F),
                magenta = Color(0xFF7C3AED),
                amber = Color(0xFFFACC15)
            ),
            topScrimColor = Color(0x4005091E),
            clockColor = Color.White,
            headerOutlineColor = Color(0xFF060B24),
            cardTextColor = Color.White,
            cardTextOutlineColor = Color(0xFF070C26),
            avatarRingColor = Color(0xFF00E0FF),
            avatarFillColor = Color(0xFF102A5C),
            avatarIconTint = Color(0xFF6CEBFF),
            avatarBadgeBgColor = Color(0xFF00D4FF),
            focusHaloColor = Color(0xFF00E0FF),
            focusBorderColor = Color(0xFF8EF4FF),
            channelTileBgPalette = listOf(
                Color(0xBFFFDDD5),
                Color(0xBFCCF7FF),
                Color(0xBFD3F3DF),
                Color(0xBFFEF5D0),
                Color(0xBFFEE7D5)
            ),
            channelTileBorderPalette = listOf(
                Color(0xFFFF5733),
                Color(0xFF00D4FF),
                Color(0xFF22C55E),
                Color(0xFFFACC15),
                Color(0xFFFB923C)
            ),
            appTileBgPalette = listOf(
                Color(0xFF14BBE4),
                Color(0xFFF97316),
                Color(0xFF2563EB),
                Color(0xFF22C55E),
                Color(0xFFF7C91E)
            ),
            appTileBorderPalette = listOf(
                Color(0xFF8DF2FF),
                Color(0xFFFFC18E),
                Color(0xFF93C5FD),
                Color(0xFF86EFAC),
                Color(0xFFFEF08A)
            ),
            cardCornerDp = 20.dp,
            cardBorderWidthDp = 3.dp,
            useCircularTopChannelBadge = true,
            useUppercaseHeaders = true,
            glossyHighlightAlpha = 0.28f
        )

        KidsThemeId.DINO -> KidsThemeVisualSpec(
            themeId = KidsThemeId.DINO,
            fallbackGradient = listOf(
                Color(0xFF7BD3D4),
                Color(0xFF9EDB8F),
                Color(0xFF5FA84E),
                Color(0xFF2B6F3E)
            ),
            dynamicAuroraColors = AuroraColors(
                glow = Color(0xFF22C55E),
                teal = Color(0xFF14B8A6),
                mid = Color(0xFF166534),
                accent = Color(0xFF84CC16),
                deep = Color(0xFF103F2A),
                base = Color(0xFF072216),
                magenta = Color(0xFF0EA5E9),
                amber = Color(0xFFF59E0B)
            ),
            topScrimColor = Color(0x30113322),
            clockColor = Color.White,
            headerOutlineColor = Color(0xFF101914),
            cardTextColor = Color.White,
            cardTextOutlineColor = Color(0xFF101914),
            avatarRingColor = Color.White,
            avatarFillColor = Color(0xFF87D856),
            avatarIconTint = Color(0xFF15381A),
            avatarBadgeBgColor = Color(0xFFFFE042),
            focusHaloColor = Color(0xFFFFE042),
            focusBorderColor = Color(0xFFFFF08A),
            channelTileBgPalette = listOf(
                Color(0xBFDAECD6),
                Color(0xBFFEE9D2),
                Color(0xBFD3E8F8),
                Color(0xBFFAD8D7),
                Color(0xBFE4F4CD)
            ),
            channelTileBorderPalette = listOf(
                Color(0xFF56A645),
                Color(0xFFFF9A2E),
                Color(0xFF3596E0),
                Color(0xFFE84C46),
                Color(0xFF84CC16)
            ),
            appTileBgPalette = listOf(
                Color(0xFFFF9A2E),
                Color(0xFF3596E0),
                Color(0xFFE84C46),
                Color(0xFF56A645),
                Color(0xFFFF9A2E)
            ),
            appTileBorderPalette = listOf(
                Color(0xFF121C16),
                Color(0xFF121C16),
                Color(0xFF121C16),
                Color(0xFF121C16),
                Color(0xFF121C16)
            ),
            cardCornerDp = 20.dp,
            cardBorderWidthDp = 2.5.dp,
            useShelfContainers = true,
            shelfBgColor = Color(0xD90E4D3C),
            shelfTabBgColor = Color(0xE80E4D3C),
            hasComicBottomShadow = true,
            glossyHighlightAlpha = 0.22f
        )
    }
}

@Composable
fun KidsThemeWallpaperBackdrop(
    spec: KidsThemeVisualSpec,
    customWallpaperUrl: String = "",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val trimmed = customWallpaperUrl.trim()
    val isDynamicMode = trimmed.equals(KIDS_WALLPAPER_DYNAMIC, ignoreCase = true)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(spec.fallbackGradient))
    ) {
        if (isDynamicMode) {
            AuroraBackground(target = spec.dynamicAuroraColors, animateMotion = true)
        } else {
            val effectiveWallpaperUrl = trimmed.ifBlank { spec.themeId.githubWallpaperUrl }
            val request = remember(context, effectiveWallpaperUrl) {
                buildThemedImageRequest(context, effectiveWallpaperUrl, crossfadeMs = 350)
            }
            AsyncImage(
                model = request,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to spec.topScrimColor,
                        0.28f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.14f)
                    )
                )
        )
    }
}

@Composable
fun KidsOutlinedText(
    text: String,
    fontSize: TextUnit,
    textColor: Color = Color.White,
    outlineColor: Color = Color(0xFF121926),
    outlineWidthPx: Float = 8f,
    fontWeight: FontWeight = FontWeight.ExtraBold,
    fontFamily: FontFamily? = null,
    maxLines: Int = 1,
    textAlign: TextAlign = TextAlign.Start,
    letterSpacing: TextUnit = 0.sp,
    modifier: Modifier = Modifier
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val configLocaleLang = androidx.compose.ui.platform.LocalConfiguration.current.locales.get(0)?.language ?: ""
    val isArabicInterface = isRtl || ps.salsa.tvlauncher.util.LocaleHelper.isArabicOrRtlLanguage(configLocaleLang)
    val resolvedFont = fontFamily ?: resolveKidsFontFamily(isArabicLocale = isArabicInterface, text = text)
    val baseStyle = TextStyle(
        fontFamily = resolvedFont,
        fontWeight = fontWeight,
        fontSize = fontSize,
        letterSpacing = if (resolvedFont == ps.salsa.tvlauncher.ui.theme.KidsArabicFontFamily) 0.sp else letterSpacing,
        textAlign = textAlign
    )
    Box(modifier = modifier) {
        Text(
            text = text,
            color = outlineColor,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            style = baseStyle.copy(
                drawStyle = Stroke(
                    width = outlineWidthPx,
                    join = StrokeJoin.Round
                ),
                shadow = Shadow(
                    color = outlineColor.copy(alpha = 0.45f),
                    offset = Offset(0f, 3f),
                    blurRadius = 6f
                )
            )
        )
        Text(
            text = text,
            color = textColor,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            style = baseStyle
        )
    }
}
