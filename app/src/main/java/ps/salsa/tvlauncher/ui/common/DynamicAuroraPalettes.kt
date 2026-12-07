package ps.salsa.tvlauncher.ui.common

import androidx.compose.ui.graphics.Color

data class DynamicAuroraPalettePreset(
    val id: String,
    val nameEn: String,
    val nameAr: String,
    val colors: AuroraColors,
    val isAppReactive: Boolean = false
) {
    fun localizedName(isArabic: Boolean): String = if (isArabic) nameAr else nameEn

    fun swatchColors(): List<Color> = listOf(
        colors.glow,
        colors.mid,
        colors.accent,
        colors.magenta
    )
}

val DYNAMIC_AURORA_PALETTES: List<DynamicAuroraPalettePreset> = listOf(
    DynamicAuroraPalettePreset(
        id = "aurora_classic",
        nameEn = "Classic Aurora",
        nameAr = "شفق أزرق كلاسيكي",
        colors = AuroraColors()
    ),
    DynamicAuroraPalettePreset(
        id = "app_reactive",
        nameEn = "Auto (Follow Apps)",
        nameAr = "تلقائي مع التطبيقات",
        colors = AuroraColors(
            glow = Color(0xFF38BDF8),
            mid = Color(0xFF6366F1),
            accent = Color(0xFFA855F7),
            deep = Color(0xFF1E1B4B),
            base = Color(0xFF020617),
            teal = Color(0xFF14B8A6),
            magenta = Color(0xFFEC4899),
            amber = Color(0xFFF59E0B)
        ),
        isAppReactive = true
    ),
    DynamicAuroraPalettePreset(
        id = "northern_emerald",
        nameEn = "Northern Emerald",
        nameAr = "الشفق الأخضر",
        colors = AuroraColors(
            glow = Color(0xFF34D399),
            mid = Color(0xFF059669),
            accent = Color(0xFF0284C7),
            deep = Color(0xFF064E3B),
            base = Color(0xFF020F0D),
            teal = Color(0xFF2DD4BF),
            magenta = Color(0xFF4F46E5),
            amber = Color(0xFF10B981)
        )
    ),
    DynamicAuroraPalettePreset(
        id = "royal_amethyst",
        nameEn = "Royal Amethyst",
        nameAr = "بنفسجي ملكي",
        colors = AuroraColors(
            glow = Color(0xFFC084FC),
            mid = Color(0xFF7C3AED),
            accent = Color(0xFFEC4899),
            deep = Color(0xFF2E1065),
            base = Color(0xFF090314),
            teal = Color(0xFF6366F1),
            magenta = Color(0xFFF43F5E),
            amber = Color(0xFFF59E0B)
        )
    ),
    DynamicAuroraPalettePreset(
        id = "sunset_amber",
        nameEn = "Warm Sunset",
        nameAr = "غروب دافئ",
        colors = AuroraColors(
            glow = Color(0xFFFBBF24),
            mid = Color(0xFFEA580C),
            accent = Color(0xFFE11D48),
            deep = Color(0xFF4C0519),
            base = Color(0xFF12050A),
            teal = Color(0xFFF97316),
            magenta = Color(0xFF9333EA),
            amber = Color(0xFFF59E0B)
        )
    ),
    DynamicAuroraPalettePreset(
        id = "deep_ocean",
        nameEn = "Deep Ocean",
        nameAr = "أعماق المحيط",
        colors = AuroraColors(
            glow = Color(0xFF22D3EE),
            mid = Color(0xFF0284C7),
            accent = Color(0xFF1D4ED8),
            deep = Color(0xFF0C4A6E),
            base = Color(0xFF020817),
            teal = Color(0xFF14B8A6),
            magenta = Color(0xFF4338CA),
            amber = Color(0xFF38BDF8)
        )
    ),
    DynamicAuroraPalettePreset(
        id = "crimson_nebula",
        nameEn = "Crimson Nebula",
        nameAr = "سديم قرمزي",
        colors = AuroraColors(
            glow = Color(0xFFFB7185),
            mid = Color(0xFFDC2626),
            accent = Color(0xFF7E22CE),
            deep = Color(0xFF450A0A),
            base = Color(0xFF0B0308),
            teal = Color(0xFFEC4899),
            magenta = Color(0xFF9333EA),
            amber = Color(0xFFF97316)
        )
    ),
    DynamicAuroraPalettePreset(
        id = "cyber_neon",
        nameEn = "Cyber Neon",
        nameAr = "نيون مستقبلي",
        colors = AuroraColors(
            glow = Color(0xFF06B6D4),
            mid = Color(0xFF6366F1),
            accent = Color(0xFFD946EF),
            deep = Color(0xFF170B3B),
            base = Color(0xFF050412),
            teal = Color(0xFF10B981),
            magenta = Color(0xFFF43F5E),
            amber = Color(0xFF38BDF8)
        )
    ),
    DynamicAuroraPalettePreset(
        id = "golden_night",
        nameEn = "Golden Midnight",
        nameAr = "ليلة ذهبية",
        colors = AuroraColors(
            glow = Color(0xFFFDE047),
            mid = Color(0xFFD97706),
            accent = Color(0xFF1E3A8A),
            deep = Color(0xFF1E293B),
            base = Color(0xFF06070F),
            teal = Color(0xFFF59E0B),
            magenta = Color(0xFFEA580C),
            amber = Color(0xFFFBBF24)
        )
    )
)

fun resolveDynamicAuroraPalette(paletteId: String): DynamicAuroraPalettePreset {
    return DYNAMIC_AURORA_PALETTES.firstOrNull { it.id == paletteId }
        ?: DYNAMIC_AURORA_PALETTES.first()
}
