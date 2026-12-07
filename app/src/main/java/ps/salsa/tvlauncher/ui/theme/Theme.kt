package ps.salsa.tvlauncher.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private fun buildTvDarkColorScheme(palette: ProfileAccentPalette): ColorScheme = darkColorScheme(
    primary = palette.primary,
    onPrimary = TvMidnightBackground,
    primaryContainer = palette.container,
    onPrimaryContainer = palette.onContainer,
    secondary = palette.primary,
    onSecondary = TvMidnightBackground,
    secondaryContainer = palette.container,
    onSecondaryContainer = palette.onContainer,
    background = TvMidnightBackground,
    onBackground = TvTextPrimary,
    surface = TvMidnightBackground,
    onSurface = TvTextPrimary,
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = TvTextSecondary,
    outline = palette.focusBorder,
    error = TvAccentRed
)

val SalsaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SalsaTvTheme(
    isArabic: Boolean = false,
    isKidsProfile: Boolean = false,
    useDynamicColor: Boolean = false,
    accentColorHex: Long? = null,
    content: @Composable () -> Unit
) {
    if (accentColorHex != null) {
        setActiveProfileAccentColor(accentColorHex)
    }
    val activePalette = activeProfileAccentPalette
    val context = LocalContext.current
    val colorScheme = if (useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        dynamicDarkColorScheme(context).copy(
            background = TvMidnightBackground,
            surface = TvMidnightBackground
        )
    } else {
        remember(activePalette) { buildTvDarkColorScheme(activePalette) }
    }

    val selectedTypography = when {
        isArabic && isKidsProfile -> ArabicKidsTypography
        isArabic -> ArabicCairoTypography
        else -> DefaultTypography
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = selectedTypography,
        shapes = SalsaShapes,
        content = content
    )
}
