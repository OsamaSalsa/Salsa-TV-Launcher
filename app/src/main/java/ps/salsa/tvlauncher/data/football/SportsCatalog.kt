package ps.salsa.tvlauncher.data.football

import ps.salsa.tvlauncher.util.LocaleHelper

/**
 * All sports supported inside the Sports Hub, powered by the 365Scores API.
 * [FOOTBALL] is always the default main/home page of the Sports section.
 */
enum class SportType(
    val id: String,
    val defaultSportId: Int,
    val urlSlugs: Set<String>,
    val accentColor: Long,
    val accentLightColor: Long,
    val bgGradientColors: List<Long>,
    val hasDrawOutcome: Boolean,
    val isIndividualSport: Boolean = false
) {
    FOOTBALL(
        id = "football",
        defaultSportId = 1,
        urlSlugs = setOf("football", "soccer"),
        accentColor = 0xFF22C55EL,
        accentLightColor = 0xFF4ADE80L,
        bgGradientColors = listOf(0xFF0A141DL, 0xFF0F2622L, 0xFF143E27L, 0xFF184D2CL, 0xFF0D2E1AL),
        hasDrawOutcome = true
    ),
    BASKETBALL(
        id = "basketball",
        defaultSportId = 2,
        urlSlugs = setOf("basketball"),
        accentColor = 0xFFF97316L,
        accentLightColor = 0xFFFB923CL,
        bgGradientColors = listOf(0xFF140E0CL, 0xFF231510L, 0xFF331C12L, 0xFF28160FL, 0xFF160D0AL),
        hasDrawOutcome = false
    ),
    TENNIS(
        id = "tennis",
        defaultSportId = 3,
        urlSlugs = setOf("tennis"),
        accentColor = 0xFF84CC16L,
        accentLightColor = 0xFFBEF264L,
        bgGradientColors = listOf(0xFF0A1420L, 0xFF112233L, 0xFF19323BL, 0xFF162B2EL, 0xFF0B1620L),
        hasDrawOutcome = false,
        isIndividualSport = true
    ),
    HANDBALL(
        id = "handball",
        defaultSportId = 7,
        urlSlugs = setOf("handball"),
        accentColor = 0xFF06B6D4L,
        accentLightColor = 0xFF38BDF8L,
        bgGradientColors = listOf(0xFF091522L, 0xFF0E2236L, 0xFF13334BL, 0xFF102A3FL, 0xFF081420L),
        hasDrawOutcome = true
    ),
    VOLLEYBALL(
        id = "volleyball",
        defaultSportId = 8,
        urlSlugs = setOf("volleyball"),
        accentColor = 0xFF6366F1L,
        accentLightColor = 0xFFA5B4FCL,
        bgGradientColors = listOf(0xFF0E1024L, 0xFF171A38L, 0xFF21264FL, 0xFF1A1F40L, 0xFF0D0F22L),
        hasDrawOutcome = false
    ),
    AMERICAN_FOOTBALL(
        id = "american_football",
        defaultSportId = 5,
        urlSlugs = setOf("american-football", "americanfootball", "nfl"),
        accentColor = 0xFFEF4444L,
        accentLightColor = 0xFFFCA5A5L,
        bgGradientColors = listOf(0xFF120F1DL, 0xFF1E172DL, 0xFF2C1B33L, 0xFF201528L, 0xFF100D1AL),
        hasDrawOutcome = false
    ),
    ICE_HOCKEY(
        id = "ice_hockey",
        defaultSportId = 4,
        urlSlugs = setOf("hockey", "ice-hockey", "icehockey"),
        accentColor = 0xFF0EA5E9L,
        accentLightColor = 0xFF7DD3FCL,
        bgGradientColors = listOf(0xFF071420L, 0xFF0C2236L, 0xFF12324DL, 0xFF0E2940L, 0xFF07131EL),
        hasDrawOutcome = false
    ),
    BASEBALL(
        id = "baseball",
        defaultSportId = 6,
        urlSlugs = setOf("baseball"),
        accentColor = 0xFFF43F5EL,
        accentLightColor = 0xFFFDA4AFL,
        bgGradientColors = listOf(0xFF0C181AL, 0xFF142728L, 0xFF1C3635L, 0xFF162C2BL, 0xFF0B1618L),
        hasDrawOutcome = false
    ),
    RUGBY(
        id = "rugby",
        defaultSportId = 9,
        urlSlugs = setOf("rugby", "rugby-union", "rugby-league"),
        accentColor = 0xFF10B981L,
        accentLightColor = 0xFF6EE7B7L,
        bgGradientColors = listOf(0xFF0B1815L, 0xFF122922L, 0xFF19392EL, 0xFF132E25L, 0xFF0A1613L),
        hasDrawOutcome = true
    );

    fun getLocalizedName(langCode: String): String {
        val eff = LocaleHelper.getEffectiveLanguage(langCode)
        return when (eff) {
            "ar", "fa", "ur" -> when (this) {
                FOOTBALL -> "كرة القدم"
                BASKETBALL -> "كرة السلة"
                TENNIS -> "التنس"
                HANDBALL -> "كرة اليد"
                VOLLEYBALL -> "الكرة الطائرة"
                AMERICAN_FOOTBALL -> "الأمريكية"
                ICE_HOCKEY -> "الهوكي"
                BASEBALL -> "البيسبول"
                RUGBY -> "الرجبي"
            }
            "fr" -> when (this) {
                FOOTBALL -> "Football"
                BASKETBALL -> "Basket"
                TENNIS -> "Tennis"
                HANDBALL -> "Handball"
                VOLLEYBALL -> "Volley"
                AMERICAN_FOOTBALL -> "Foot US"
                ICE_HOCKEY -> "Hockey"
                BASEBALL -> "Baseball"
                RUGBY -> "Rugby"
            }
            "es" -> when (this) {
                FOOTBALL -> "Fútbol"
                BASKETBALL -> "Baloncesto"
                TENNIS -> "Tenis"
                HANDBALL -> "Balonmano"
                VOLLEYBALL -> "Voleibol"
                AMERICAN_FOOTBALL -> "Fútbol Am."
                ICE_HOCKEY -> "Hockey"
                BASEBALL -> "Béisbol"
                RUGBY -> "Rugby"
            }
            "de" -> when (this) {
                FOOTBALL -> "Fußball"
                BASKETBALL -> "Basketball"
                TENNIS -> "Tennis"
                HANDBALL -> "Handball"
                VOLLEYBALL -> "Volleyball"
                AMERICAN_FOOTBALL -> "Football"
                ICE_HOCKEY -> "Eishockey"
                BASEBALL -> "Baseball"
                RUGBY -> "Rugby"
            }
            "tr" -> when (this) {
                FOOTBALL -> "Futbol"
                BASKETBALL -> "Basketbol"
                TENNIS -> "Tenis"
                HANDBALL -> "Hentbol"
                VOLLEYBALL -> "Voleybol"
                AMERICAN_FOOTBALL -> "Amerikan F."
                ICE_HOCKEY -> "Buz Hokeyi"
                BASEBALL -> "Beyzbol"
                RUGBY -> "Ragbi"
            }
            "it" -> when (this) {
                FOOTBALL -> "Calcio"
                BASKETBALL -> "Basket"
                TENNIS -> "Tennis"
                HANDBALL -> "Pallamano"
                VOLLEYBALL -> "Pallavolo"
                AMERICAN_FOOTBALL -> "Football Am."
                ICE_HOCKEY -> "Hockey"
                BASEBALL -> "Baseball"
                RUGBY -> "Rugby"
            }
            "ru" -> when (this) {
                FOOTBALL -> "Футбол"
                BASKETBALL -> "Баскетбол"
                TENNIS -> "Теннис"
                HANDBALL -> "Гандбол"
                VOLLEYBALL -> "Волейбол"
                AMERICAN_FOOTBALL -> "Амер. футбол"
                ICE_HOCKEY -> "Хоккей"
                BASEBALL -> "Бейсбол"
                RUGBY -> "Регби"
            }
            else -> when (this) {
                FOOTBALL -> "Football"
                BASKETBALL -> "Basketball"
                TENNIS -> "Tennis"
                HANDBALL -> "Handball"
                VOLLEYBALL -> "Volleyball"
                AMERICAN_FOOTBALL -> "NFL"
                ICE_HOCKEY -> "Hockey"
                BASEBALL -> "Baseball"
                RUGBY -> "Rugby"
            }
        }
    }

    fun getCuratedCompetitions(): List<SportCompetitionItem> {
        return when (this) {
            BASKETBALL -> listOf(
                SportCompetitionItem(0, "All Live", "الكل", hasStandings = false),
                SportCompetitionItem(103, "NBA", "NBA", hasStandings = true),
                SportCompetitionItem(105, "EuroLeague", "اليوروليغ", hasStandings = true)
            )
            TENNIS -> listOf(
                SportCompetitionItem(0, "All Tours", "جميع البطولات", hasStandings = false)
            )
            AMERICAN_FOOTBALL -> listOf(
                SportCompetitionItem(0, "All Live", "الكل", hasStandings = false),
                SportCompetitionItem(352, "NFL", "NFL", hasStandings = true)
            )
            ICE_HOCKEY -> listOf(
                SportCompetitionItem(0, "All Live", "الكل", hasStandings = false),
                SportCompetitionItem(366, "NHL", "NHL", hasStandings = true)
            )
            BASEBALL -> listOf(
                SportCompetitionItem(0, "All Live", "الكل", hasStandings = false),
                SportCompetitionItem(438, "MLB", "MLB", hasStandings = true)
            )
            else -> listOf(
                SportCompetitionItem(0, "All Live", "الكل", hasStandings = false)
            )
        }
    }
}

data class SportCompetitionItem(
    val id: Int,
    val nameEn: String,
    val nameAr: String,
    val localizedName: String = "",
    val hasStandings: Boolean = true
) {
    fun getDisplayName(langCode: String): String {
        if (localizedName.isNotBlank()) return localizedName
        val eff = LocaleHelper.getEffectiveLanguage(langCode)
        return if (eff in setOf("ar", "fa", "ur")) nameAr else nameEn
    }
}

data class SportPeriodScore(
    val label: String,
    val homeValue: String,
    val awayValue: String
)

data class SportMatchItem(
    val id: String,
    val competitionId: Int,
    val competitionName: String,
    val homeCode: String,
    val homeName: String,
    val homePrimaryColor: Long,
    val homeSecondaryColor: Long,
    val homeLogoUrl: String,
    val awayCode: String,
    val awayName: String,
    val awayPrimaryColor: Long,
    val awaySecondaryColor: Long,
    val awayLogoUrl: String,
    val homeScoreDisplay: String?,
    val awayScoreDisplay: String?,
    val statusType: MatchStatusType,
    val statusBadgeText: String,
    val progressRatio: Float,
    val periodScores: List<SportPeriodScore> = emptyList(),
    val probabilities: MatchProbabilities? = null
)

data class SportStandingRow(
    val rank: Int,
    val teamCode: String,
    val teamName: String,
    val primaryColor: Long,
    val secondaryColor: Long,
    val logoUrl: String,
    val played: Int,
    val wins: Int,
    val losses: Int,
    val statHighlight: String,
    val form5: List<Char> = emptyList(),
    val isTopZone: Boolean = rank <= 4
)

data class SportLeaderItem(
    val rank: Int,
    val playerName: String,
    val teamCode: String,
    val statValueDisplay: String,
    val ratio: Float
)

data class SportPageData(
    val sport: SportType,
    val activeCompetitionId: Int = 0,
    val competitions: List<SportCompetitionItem> = sport.getCuratedCompetitions(),
    val featuredMatch: SportMatchItem? = null,
    val matches: List<SportMatchItem> = emptyList(),
    val standings: List<SportStandingRow> = emptyList(),
    val standingsHeaderCol: String = "PTS",
    val standingsCompetitionName: String = "",
    val leaders: List<SportLeaderItem> = emptyList(),
    val leadersCategoryTitle: String = "",
    val headlines: List<FootballHeadlineItem> = emptyList(),
    val isLoading: Boolean = false,
    val hasLoadedOnce: Boolean = false,
    val errorMessage: String? = null,
    val lastUpdatedTime: String = "",
    val fetchedLanguage: String = "",
    val fetchedAtMillis: Long = 0L
)

data class SportUiStrings(
    val matchesTitle: String,
    val standingsTitle: String,
    val rankingsTitle: String,
    val topLeadersTitle: String,
    val periodBreakdownTitle: String,
    val colPlayed: String,
    val colWins: String,
    val colLosses: String,
    val colPoints: String,
    val loadingSportData: String,
    val noMatchesRightNow: String,
    val noStandingsRightNow: String,
    val noLeadersRightNow: String,
    val noHeadlinesRightNow: String,
    val loadErrorTitle: String,
    val retryAction: String,
    val mainPageBadge: String
)

object SportsStringsProvider {
    fun get(langCode: String): SportUiStrings {
        val eff = LocaleHelper.getEffectiveLanguage(langCode)
        return when (eff) {
            "ar", "fa", "ur" -> SportUiStrings(
                matchesTitle = "المباريات والنتائج",
                standingsTitle = "جدول الترتيب",
                rankingsTitle = "التصنيف العالمي",
                topLeadersTitle = "أبرز النجوم",
                periodBreakdownTitle = "نتائج الأشواط",
                colPlayed = "لعب",
                colWins = "فوز",
                colLosses = "خسارة",
                colPoints = "نقاط",
                loadingSportData = "جاري تحميل البيانات المباشرة من 365Scores...",
                noMatchesRightNow = "لا توجد مباريات مجدولة حالياً في هذه البطولة",
                noStandingsRightNow = "جدول الترتيب غير متاح حالياً لهذه البطولة",
                noLeadersRightNow = "الإحصائيات الفردية غير متاحة حالياً",
                noHeadlinesRightNow = "لا توجد أخبار حديثة متاحة حالياً",
                loadErrorTitle = "تعذر الاتصال بمصدر 365Scores",
                retryAction = "إعادة المحاولة",
                mainPageBadge = "الرئيسية"
            )
            "fr" -> SportUiStrings(
                matchesTitle = "Matchs & Résultats",
                standingsTitle = "Classement",
                rankingsTitle = "Classement Mondial",
                topLeadersTitle = "Meilleurs Joueurs",
                periodBreakdownTitle = "Détail des périodes",
                colPlayed = "J",
                colWins = "V",
                colLosses = "D",
                colPoints = "PTS",
                loadingSportData = "Chargement en direct depuis 365Scores...",
                noMatchesRightNow = "Aucun match prévu pour cette compétition",
                noStandingsRightNow = "Classement indisponible actuellement",
                noLeadersRightNow = "Statistiques indisponibles",
                noHeadlinesRightNow = "Aucune actualité récente",
                loadErrorTitle = "Impossible de joindre 365Scores",
                retryAction = "Réessayer",
                mainPageBadge = "Principal"
            )
            "es" -> SportUiStrings(
                matchesTitle = "Partidos y Resultados",
                standingsTitle = "Clasificación",
                rankingsTitle = "Ranking Mundial",
                topLeadersTitle = "Líderes",
                periodBreakdownTitle = "Marcador por periodos",
                colPlayed = "PJ",
                colWins = "G",
                colLosses = "P",
                colPoints = "PTS",
                loadingSportData = "Cargando datos en vivo de 365Scores...",
                noMatchesRightNow = "No hay partidos disponibles ahora mismo",
                noStandingsRightNow = "Clasificación no disponible ahora",
                noLeadersRightNow = "Estadísticas no disponibles ahora",
                noHeadlinesRightNow = "No hay noticias recientes",
                loadErrorTitle = "Error al conectar con 365Scores",
                retryAction = "Reintentar",
                mainPageBadge = "Principal"
            )
            "tr" -> SportUiStrings(
                matchesTitle = "Maçlar ve Sonuçlar",
                standingsTitle = "Puan Durumu",
                rankingsTitle = "Sıralama",
                topLeadersTitle = "Liderler",
                periodBreakdownTitle = "Periyot Skorları",
                colPlayed = "O",
                colWins = "G",
                colLosses = "M",
                colPoints = "P",
                loadingSportData = "365Scores canlı verileri yükleniyor...",
                noMatchesRightNow = "Şu anda mevcut maç bulunmuyor",
                noStandingsRightNow = "Puan durumu şu anda mevcut değil",
                noLeadersRightNow = "Oyuncu istatistikleri mevcut değil",
                noHeadlinesRightNow = "Güncel haber bulunmuyor",
                loadErrorTitle = "365Scores bağlantısı kurulamadı",
                retryAction = "Tekrar Dene",
                mainPageBadge = "Ana Sayfa"
            )
            else -> SportUiStrings(
                matchesTitle = "Matches & Scores",
                standingsTitle = "Standings",
                rankingsTitle = "Rankings",
                topLeadersTitle = "Top Leaders",
                periodBreakdownTitle = "Period Breakdown",
                colPlayed = "P",
                colWins = "W",
                colLosses = "L",
                colPoints = "PTS",
                loadingSportData = "Loading live data from 365Scores...",
                noMatchesRightNow = "No matches scheduled right now for this competition",
                noStandingsRightNow = "Standings are not available for this competition right now",
                noLeadersRightNow = "Player stats are not available right now",
                noHeadlinesRightNow = "No recent headlines available right now",
                loadErrorTitle = "Unable to load live data from 365Scores",
                retryAction = "Retry",
                mainPageBadge = "Home"
            )
        }
    }
}
