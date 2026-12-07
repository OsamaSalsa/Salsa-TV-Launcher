package ps.salsa.tvlauncher.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

// Cinematic TV Dark Palette
val TvMidnightBackground = Color(0xFF090D1A)
val TvCardSurface = Color(0x331E293B)
val TvCardSurfaceFocused = Color(0x66334155)

/**
 * Curated per-profile accent color tokens carefully tuned for dark TV surfaces (#090D1A)
 * AND high legibility when dark text/icons (#090D1A / Black) are rendered on focused pills/buttons.
 */
data class ProfileAccentPalette(
    val idHex: Long,
    val primary: Color,
    val radiant: Color,
    val focusBorder: Color,
    val container: Color,
    val onContainer: Color
)

val DEFAULT_GOLD_ACCENT_HEX = 0xFFFBBF24L

val PROFILE_ACCENT_PALETTES: List<ProfileAccentPalette> = listOf(
    // 1. Royal Gold (Default)
    ProfileAccentPalette(
        idHex = 0xFFFBBF24L,
        primary = Color(0xFFFBBF24),
        radiant = Color(0xFFFFD700),
        focusBorder = Color(0xFFFFE082),
        container = Color(0xFF451A03),
        onContainer = Color(0xFFFEF3C7)
    ),
    // 2. Sky Sapphire (Luminous Blue)
    ProfileAccentPalette(
        idHex = 0xFF60A5FAL,
        primary = Color(0xFF60A5FA),
        radiant = Color(0xFF93C5FD),
        focusBorder = Color(0xFFBFDBFE),
        container = Color(0xFF0C2D57),
        onContainer = Color(0xFFDBEAFE)
    ),
    // 3. Mint Emerald (Luminous Green)
    ProfileAccentPalette(
        idHex = 0xFF34D399L,
        primary = Color(0xFF34D399),
        radiant = Color(0xFF6EE7B7),
        focusBorder = Color(0xFFA7F3D0),
        container = Color(0xFF064E3B),
        onContainer = Color(0xFFD1FAE5)
    ),
    // 4. Coral Rose (Luminous Pink-Red)
    ProfileAccentPalette(
        idHex = 0xFFFB7185L,
        primary = Color(0xFFFB7185),
        radiant = Color(0xFFFDA4AF),
        focusBorder = Color(0xFFFECDD3),
        container = Color(0xFF4C0519),
        onContainer = Color(0xFFFFE4E6)
    ),
    // 5. Soft Lavender (Luminous Purple)
    ProfileAccentPalette(
        idHex = 0xFFA78BFAL,
        primary = Color(0xFFA78BFA),
        radiant = Color(0xFFC4B5FD),
        focusBorder = Color(0xFFDDD6FE),
        container = Color(0xFF2E1065),
        onContainer = Color(0xFFEDE9FE)
    ),
    // 6. Warm Tangerine (Luminous Sunset Orange)
    ProfileAccentPalette(
        idHex = 0xFFFB923CL,
        primary = Color(0xFFFB923C),
        radiant = Color(0xFFFDBA74),
        focusBorder = Color(0xFFFED7AA),
        container = Color(0xFF431407),
        onContainer = Color(0xFFFFEDD5)
    ),
    // 7. Electric Cyan (Luminous Aqua)
    ProfileAccentPalette(
        idHex = 0xFF22D3EEL,
        primary = Color(0xFF22D3EE),
        radiant = Color(0xFF67E8F9),
        focusBorder = Color(0xFFA5F3FC),
        container = Color(0xFF083344),
        onContainer = Color(0xFFCFFAFE)
    ),
    // 8. Champagne Pearl (Luminous Moonlight Silver)
    ProfileAccentPalette(
        idHex = 0xFFE2E8F0L,
        primary = Color(0xFFE2E8F0),
        radiant = Color(0xFFF8FAFC),
        focusBorder = Color(0xFFFFFFFF),
        container = Color(0xFF1E293B),
        onContainer = Color(0xFFF1F5F9)
    )
)

fun resolveProfileAccentPalette(accentHex: Long): ProfileAccentPalette {
    val normalizedHex = when (accentHex) {
        0xFFD4AF37L, 0xFFFBBF24L -> 0xFFFBBF24L // Legacy Royal Gold -> Tuned Royal Gold
        0xFF3B82F6L, 0xFF60A5FAL -> 0xFF60A5FAL // Legacy Electric Blue -> Tuned Sky Sapphire
        0xFF10B981L, 0xFF34D399L -> 0xFF34D399L // Legacy Emerald -> Tuned Mint Emerald
        0xFFF43F5EL, 0xFFFB7185L -> 0xFFFB7185L // Legacy Crimson Rose -> Tuned Coral Rose
        0xFF8B5CF6L, 0xFFA78BFAL -> 0xFFA78BFAL // Legacy Amethyst -> Tuned Soft Lavender
        0xFFF97316L, 0xFFFB923CL -> 0xFFFB923CL // Legacy Sunset Amber -> Tuned Warm Tangerine
        else -> accentHex
    }
    PROFILE_ACCENT_PALETTES.firstOrNull { it.idHex == normalizedHex }?.let { return it }

    // Safe fallback for any custom hex: lift luminance if too dark so it stays crisp on TV dark surfaces
    val raw = Color(accentHex)
    val liftedPrimary = if (raw.luminance() < 0.34f) lerp(raw, Color.White, 0.35f) else raw
    return ProfileAccentPalette(
        idHex = accentHex,
        primary = liftedPrimary,
        radiant = lerp(liftedPrimary, Color.White, 0.28f),
        focusBorder = lerp(liftedPrimary, Color.White, 0.45f),
        container = lerp(liftedPrimary, TvMidnightBackground, 0.78f),
        onContainer = lerp(liftedPrimary, Color.White, 0.78f)
    )
}

private var activeProfileAccentPaletteState by mutableStateOf(PROFILE_ACCENT_PALETTES.first())

val activeProfileAccentPalette: ProfileAccentPalette
    get() = activeProfileAccentPaletteState

fun setActiveProfileAccentColor(accentHex: Long) {
    val resolved = resolveProfileAccentPalette(accentHex)
    if (activeProfileAccentPaletteState != resolved) {
        activeProfileAccentPaletteState = resolved
    }
}

// Dynamic Accent Tokens — reactively follow the active user profile's accent color everywhere in the app
val TvAccentGold: Color
    get() = activeProfileAccentPaletteState.primary

val TvAccentGoldRadiant: Color
    get() = activeProfileAccentPaletteState.radiant

val TvAccentBlue = Color(0xFF0284C7)
val TvDeepBlue = Color(0xFF0C4A6E)
val TvAccentEmerald = Color(0xFF34D399)

val TvFocusBorder: Color
    get() = activeProfileAccentPaletteState.focusBorder

val TvAccentRed = Color(0xFFF87171)

val TvTextPrimary = Color(0xFFF8FAFC)
val TvTextSecondary = Color(0xFF94A3B8)
val TvTextTertiary = Color(0xFF64748B)

val TvOverlayGradientTop = Color(0xCC090D1A)
val TvOverlayGradientBottom = Color(0xF2090D1A)
