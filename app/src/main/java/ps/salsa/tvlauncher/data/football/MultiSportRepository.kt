package ps.salsa.tvlauncher.data.football

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject
import ps.salsa.tvlauncher.util.LocaleHelper
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Multi-sport live repository backed by the exact same 365Scores public Web API
 * used by [FootballRepository]. Dynamically resolves authoritative sport IDs via
 * `/web/sports/` and fetches real live matches, period/set breakdowns, standings,
 * player leaders, and localized headlines per sport page.
 */
object MultiSportRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val fetchMutex = Mutex()
    private val sportIdMutex = Mutex()

    @Volatile
    private var resolvedSportIds: Map<SportType, Int> = emptyMap()

    private val _sportsState = MutableStateFlow<Map<SportType, SportPageData>>(
        SportType.entries
            .filter { it != SportType.FOOTBALL }
            .associateWith { sport -> SportPageData(sport = sport) }
    )
    val sportsState: StateFlow<Map<SportType, SportPageData>> = _sportsState.asStateFlow()

    fun ensureSportLoaded(
        sport: SportType,
        competitionId: Int,
        appLanguage: String,
        forceRefresh: Boolean = false
    ) {
        if (sport == SportType.FOOTBALL) return
        val effLang = LocaleHelper.getEffectiveLanguage(appLanguage)
        val existing = _sportsState.value[sport]
        val now = System.currentTimeMillis()
        val isFresh = existing != null &&
            existing.hasLoadedOnce &&
            existing.activeCompetitionId == competitionId &&
            existing.fetchedLanguage == effLang &&
            existing.errorMessage == null &&
            (now - existing.fetchedAtMillis) < 2 * 60 * 1000L

        if (!forceRefresh && isFresh) return

        scope.launch {
            refreshSportData(
                sport = sport,
                competitionId = competitionId,
                appLanguage = effLang,
                force = forceRefresh || !isFresh
            )
        }
    }

    suspend fun refreshSportData(
        sport: SportType,
        competitionId: Int = 0,
        appLanguage: String = "en",
        force: Boolean = false
    ) {
        if (sport == SportType.FOOTBALL) return
        val effLang = LocaleHelper.getEffectiveLanguage(appLanguage)
        val langId = FootballRepository.get365ScoresLangId(effLang)
        val tzEncoded = try {
            URLEncoder.encode(TimeZone.getDefault().id, "UTF-8")
        } catch (_: Exception) {
            "UTC"
        }

        fetchMutex.withLock {
            val prev = _sportsState.value[sport] ?: SportPageData(sport = sport)
            val now = System.currentTimeMillis()
            val alreadyFresh = prev.hasLoadedOnce &&
                prev.activeCompetitionId == competitionId &&
                prev.fetchedLanguage == effLang &&
                prev.errorMessage == null &&
                (now - prev.fetchedAtMillis) < 60 * 1000L
            if (!force && alreadyFresh) return

            updateSportEntry(
                sport,
                prev.copy(
                    activeCompetitionId = competitionId,
                    isLoading = true,
                    errorMessage = null
                )
            )

            try {
                val sportId = resolve365SportId(sport)
                val fetched = fetch365SportPage(
                    sport = sport,
                    sportId = sportId,
                    competitionId = competitionId,
                    langId = langId,
                    effLang = effLang,
                    tzEncoded = tzEncoded,
                    previousCompetitions = prev.competitions
                )
                updateSportEntry(sport, fetched)
            } catch (_: Exception) {
                val timeStr = SimpleDateFormat("HH:mm", Locale.US).format(Date())
                updateSportEntry(
                    sport,
                    prev.copy(
                        activeCompetitionId = competitionId,
                        isLoading = false,
                        hasLoadedOnce = true,
                        errorMessage = SportsStringsProvider.get(effLang).loadErrorTitle,
                        lastUpdatedTime = prev.lastUpdatedTime.ifBlank { timeStr }
                    )
                )
            }
        }
    }

    private fun updateSportEntry(sport: SportType, data: SportPageData) {
        val next = _sportsState.value.toMutableMap()
        next[sport] = data
        _sportsState.value = next
    }

    /**
     * Resolves the authoritative 365Scores integer sportId once via `/web/sports/?appTypeId=5&langId=1`
     * so every sport queries its exact live 365Scores sport catalog.
     */
    private suspend fun resolve365SportId(sport: SportType): Int {
        resolvedSportIds[sport]?.let { return it }
        return sportIdMutex.withLock {
            resolvedSportIds[sport]?.let { return it }
            val mapped = HashMap<SportType, Int>()
            try {
                val url = "${FootballRepository.SCORES365_BASE}/sports/?appTypeId=5&langId=1&userCountryId=-1"
                val json = FootballRepository.httpGet(url, timeoutMs = 4500)
                if (!json.isNullOrBlank()) {
                    val root = JSONObject(json)
                    val sportsArr = root.optJSONArray("sports")
                    if (sportsArr != null) {
                        for (i in 0 until sportsArr.length()) {
                            val obj = sportsArr.optJSONObject(i) ?: continue
                            val id = obj.optInt("id", -1)
                            if (id <= 0) continue
                            val slug = obj.optString("nameForURL", "").trim().lowercase(Locale.US)
                            val name = obj.optString("name", "").trim().lowercase(Locale.US)
                            val matched = SportType.entries.firstOrNull { candidate ->
                                slug in candidate.urlSlugs ||
                                    candidate.urlSlugs.any { s ->
                                        name == s.replace("-", " ") || name.contains(s.replace("-", " "))
                                    }
                            }
                            if (matched != null && !mapped.containsKey(matched)) {
                                mapped[matched] = id
                            }
                        }
                    }
                }
            } catch (_: Exception) {}

            SportType.entries.forEach { entry ->
                mapped.putIfAbsent(entry, entry.defaultSportId)
            }
            resolvedSportIds = mapped
            mapped[sport] ?: sport.defaultSportId
        }
    }

    private suspend fun fetch365SportPage(
        sport: SportType,
        sportId: Int,
        competitionId: Int,
        langId: Int,
        effLang: String,
        tzEncoded: String,
        previousCompetitions: List<SportCompetitionItem>
    ): SportPageData = coroutineScope {
        val baseSportParams = "appTypeId=5&langId=$langId&timezoneName=$tzEncoded&userCountryId=-1&sports=$sportId"
        val scopeParams = if (competitionId > 0) {
            "appTypeId=5&langId=$langId&timezoneName=$tzEncoded&userCountryId=-1&competitions=$competitionId"
        } else {
            baseSportParams
        }

        // 1. Fetch Games + Active Competitions concurrently with News
        val gamesBundleDeferred = async(Dispatchers.IO) {
            fetch365SportGamesAndComps(sport, sportId, competitionId, langId, tzEncoded, effLang)
        }
        val extraCompsDeferred = async(Dispatchers.IO) {
            fetch365SportCompetitions(sportId, langId)
        }
        val newsDeferred = async(Dispatchers.IO) {
            val scopedNews = FootballRepository.fetch365News(scopeParams, effLang)
            if (scopedNews.isNotEmpty() || competitionId <= 0) scopedNews
            else FootballRepository.fetch365News(baseSportParams, effLang)
        }

        val gamesBundle = gamesBundleDeferred.await()
        val catalogComps = extraCompsDeferred.await()
        val headlines = newsDeferred.await()

        // Merge curated flagship leagues + discovered active competitions (max 5 sub-tabs)
        val mergedComps = buildCompetitionTabs(
            sport = sport,
            discoveredFromGames = gamesBundle.competitions,
            discoveredFromCatalog = catalogComps,
            previousCompetitions = previousCompetitions
        )

        // Pick best competition ID for Standings & Leaders
        val standingsTargetComp = when {
            competitionId > 0 -> mergedComps.firstOrNull { it.id == competitionId }
            else -> mergedComps.firstOrNull { it.id > 0 && it.hasStandings }
                ?: mergedComps.firstOrNull { it.id > 0 }
        }
        val standingsCompId = standingsTargetComp?.id ?: 0

        // 2. Fetch Standings and Leaders concurrently for the active or top competition
        var standings = emptyList<SportStandingRow>()
        var standingsHeaderCol = SportsStringsProvider.get(effLang).colPoints
        var leaders = emptyList<SportLeaderItem>()
        var leadersTitle = ""

        if (standingsCompId > 0) {
            val compParams = "appTypeId=5&langId=$langId&timezoneName=$tzEncoded&userCountryId=-1&competitions=$standingsCompId"
            val standingsDef = async(Dispatchers.IO) { fetch365SportStandings(compParams, sport, effLang) }
            val leadersDef = async(Dispatchers.IO) { fetch365SportLeaders(compParams) }
            val stResult = standingsDef.await()
            val ldResult = leadersDef.await()
            standings = stResult.first
            standingsHeaderCol = stResult.second
            leaders = ldResult.first
            leadersTitle = ldResult.second
        }

        // Fallback standings probe across the next discovered competition if the first had no table
        if (standings.isEmpty() && competitionId == 0) {
            val altComp = mergedComps.firstOrNull { it.id > 0 && it.id != standingsCompId && it.hasStandings }
            if (altComp != null) {
                val altParams = "appTypeId=5&langId=$langId&timezoneName=$tzEncoded&userCountryId=-1&competitions=${altComp.id}"
                val altSt = fetch365SportStandings(altParams, sport, effLang)
                if (altSt.first.isNotEmpty()) {
                    standings = altSt.first
                    standingsHeaderCol = altSt.second
                }
            }
        }

        val matches = gamesBundle.matches
        val featured = matches.firstOrNull { it.statusType == MatchStatusType.LIVE }
            ?: matches.firstOrNull { it.statusType == MatchStatusType.FINISHED }
            ?: matches.firstOrNull()

        val gotAnyNetworkResponse = gamesBundle.networkSucceeded ||
            catalogComps.isNotEmpty() ||
            standings.isNotEmpty() ||
            headlines.isNotEmpty()

        val timeStr = SimpleDateFormat("HH:mm", Locale.US).format(Date())

        SportPageData(
            sport = sport,
            activeCompetitionId = competitionId,
            competitions = mergedComps,
            featuredMatch = featured,
            matches = matches,
            standings = standings,
            standingsHeaderCol = standingsHeaderCol,
            standingsCompetitionName = standingsTargetComp?.getDisplayName(effLang).orEmpty(),
            leaders = leaders,
            leadersCategoryTitle = leadersTitle,
            headlines = headlines,
            isLoading = false,
            hasLoadedOnce = true,
            errorMessage = if (gotAnyNetworkResponse) null else SportsStringsProvider.get(effLang).loadErrorTitle,
            lastUpdatedTime = timeStr,
            fetchedLanguage = effLang,
            fetchedAtMillis = System.currentTimeMillis()
        )
    }

    private fun buildCompetitionTabs(
        sport: SportType,
        discoveredFromGames: List<SportCompetitionItem>,
        discoveredFromCatalog: List<SportCompetitionItem>,
        previousCompetitions: List<SportCompetitionItem>
    ): List<SportCompetitionItem> {
        val byId = LinkedHashMap<Int, SportCompetitionItem>()
        // Always include "All" (id = 0) first so every sport shows live matches across all competitions
        val curated = sport.getCuratedCompetitions()
        curated.forEach { byId[it.id] = it }

        // Enrich curated competitions with localized names from 365Scores if returned
        val allDiscovered = discoveredFromGames + discoveredFromCatalog
        for (disc in allDiscovered) {
            if (disc.id <= 0) continue
            val existing = byId[disc.id]
            if (existing != null) {
                if (disc.localizedName.isNotBlank()) {
                    byId[disc.id] = existing.copy(
                        localizedName = disc.localizedName,
                        hasStandings = disc.hasStandings || existing.hasStandings
                    )
                }
            } else if (byId.size < 5) {
                byId[disc.id] = disc
            }
        }

        // Keep previous tabs if network returned nothing new
        if (byId.size <= 1 && previousCompetitions.size > 1) {
            previousCompetitions.forEach { prev ->
                if (!byId.containsKey(prev.id) && byId.size < 5) {
                    byId[prev.id] = prev
                }
            }
        }
        return byId.values.take(5).toList()
    }

    private data class GamesBundle(
        val matches: List<SportMatchItem>,
        val competitions: List<SportCompetitionItem>,
        val networkSucceeded: Boolean
    )

    private fun fetch365SportGamesAndComps(
        sport: SportType,
        sportId: Int,
        competitionId: Int,
        langId: Int,
        tzEncoded: String,
        effLang: String
    ): GamesBundle {
        val filterParam = if (competitionId > 0) "competitions=$competitionId" else "sports=$sportId"
        val baseParams = "appTypeId=5&langId=$langId&timezoneName=$tzEncoded&userCountryId=-1&$filterParam"

        val endpoints = listOf(
            "${FootballRepository.SCORES365_BASE}/games/allscores/?$baseParams&showOdds=true&includeTopBettingOpportunity=0",
            "${FootballRepository.SCORES365_BASE}/games/current/?$baseParams&showOdds=true&includeTopBettingOpportunity=0",
            "${FootballRepository.SCORES365_BASE}/games/results/?$baseParams",
            "${FootballRepository.SCORES365_BASE}/games/fixtures/?$baseParams&showOdds=true"
        )

        val collectedMatches = LinkedHashMap<String, SportMatchItem>()
        val collectedComps = LinkedHashMap<Int, SportCompetitionItem>()
        var anyHttpOk = false

        for (endpoint in endpoints) {
            if (collectedMatches.size >= 16) break
            val json = FootballRepository.httpGet(endpoint, timeoutMs = 4500) ?: continue
            anyHttpOk = true
            try {
                val root = JSONObject(json)
                val compNameMap = HashMap<Int, String>()
                val compsArr = root.optJSONArray("competitions")
                if (compsArr != null) {
                    for (i in 0 until compsArr.length()) {
                        val c = compsArr.optJSONObject(i) ?: continue
                        val cId = c.optInt("id", 0)
                        val cName = c.optString("shortName").ifBlank { c.optString("name", "") }.trim()
                        if (cId > 0 && cName.isNotBlank()) {
                            compNameMap[cId] = cName
                            if (!collectedComps.containsKey(cId)) {
                                collectedComps[cId] = SportCompetitionItem(
                                    id = cId,
                                    nameEn = cName,
                                    nameAr = cName,
                                    localizedName = cName,
                                    hasStandings = c.optBoolean("hasStandings", true)
                                )
                            }
                        }
                    }
                }

                val parsed = parse365SportGames(root, compNameMap, sport, effLang)
                for (item in parsed) {
                    if (!collectedMatches.containsKey(item.id)) {
                        collectedMatches[item.id] = item
                    }
                }
            } catch (_: Exception) {}
        }

        val sorted = collectedMatches.values.sortedWith(
            compareBy<SportMatchItem> {
                when (it.statusType) {
                    MatchStatusType.LIVE -> 0
                    MatchStatusType.FINISHED -> 1
                    MatchStatusType.UPCOMING -> 2
                }
            }
        ).take(16)

        return GamesBundle(
            matches = sorted,
            competitions = collectedComps.values.toList(),
            networkSucceeded = anyHttpOk
        )
    }

    private fun fetch365SportCompetitions(sportId: Int, langId: Int): List<SportCompetitionItem> {
        val url = "${FootballRepository.SCORES365_BASE}/competitions/?appTypeId=5&langId=$langId&userCountryId=-1&sports=$sportId"
        val json = FootballRepository.httpGet(url, timeoutMs = 4000) ?: return emptyList()
        val list = mutableListOf<Pair<Int, SportCompetitionItem>>()
        try {
            val root = JSONObject(json)
            val comps = root.optJSONArray("competitions") ?: return emptyList()
            for (i in 0 until comps.length()) {
                val c = comps.optJSONObject(i) ?: continue
                val id = c.optInt("id", 0)
                val name = c.optString("shortName").ifBlank { c.optString("name", "") }.trim()
                if (id <= 0 || name.isBlank()) continue
                val popularity = c.optInt("popularityRank", 0)
                list.add(
                    popularity to SportCompetitionItem(
                        id = id,
                        nameEn = name,
                        nameAr = name,
                        localizedName = name,
                        hasStandings = c.optBoolean("hasStandings", true)
                    )
                )
            }
        } catch (_: Exception) {}
        return list.sortedByDescending { it.first }.map { it.second }.take(6)
    }

    private fun parse365SportGames(
        root: JSONObject,
        compNameMap: Map<Int, String>,
        sport: SportType,
        effLang: String
    ): List<SportMatchItem> {
        val games = root.optJSONArray("games") ?: return emptyList()
        val isAr = effLang in setOf("ar", "fa", "ur")
        val list = mutableListOf<SportMatchItem>()

        for (i in 0 until games.length()) {
            val g = games.optJSONObject(i) ?: continue
            val gameId = g.optLong("id", 0L).takeIf { it > 0L }?.toString() ?: continue
            val home = g.optJSONObject("homeCompetitor") ?: continue
            val away = g.optJSONObject("awayCompetitor") ?: continue

            val compId = g.optInt("competitionId", 0)
            val compName = g.optString("competitionDisplayName").trim()
                .ifBlank { compNameMap[compId].orEmpty() }
                .ifBlank { sport.getLocalizedName(effLang) }

            val homeId = home.optInt("id", 0)
            val awayId = away.optInt("id", 0)
            val homeName = home.optString("shortName").ifBlank { home.optString("name", "HOME") }.trim()
            val awayName = away.optString("shortName").ifBlank { away.optString("name", "AWAY") }.trim()
            val homeCode = home.optString("symbolicName")
                .ifBlank { FootballRepository.deriveShortCode(homeName) }
                .uppercase(Locale.US)
                .take(3)
            val awayCode = away.optString("symbolicName")
                .ifBlank { FootballRepository.deriveShortCode(awayName) }
                .uppercase(Locale.US)
                .take(3)

            val homeImgVer = home.optInt("imageVersion", 5).coerceAtLeast(1)
            val awayImgVer = away.optInt("imageVersion", 5).coerceAtLeast(1)
            val homeLogo = if (homeId > 0) FootballRepository.build365CompetitorLogoUrl(homeId, homeImgVer) else ""
            val awayLogo = if (awayId > 0) FootballRepository.build365CompetitorLogoUrl(awayId, awayImgVer) else ""

            val homeColor = FootballRepository.parseHexColor(home.optString("color"), sport.accentColor)
            val awayColor = FootballRepository.parseHexColor(away.optString("color"), 0xFF334155L)
            val homeSecColor = FootballRepository.parseHexColor(home.optString("awayColor"), 0xFFFFFFFFL)
            val awaySecColor = FootballRepository.parseHexColor(away.optString("awayColor"), 0xFFFFFFFFL)

            val statusGroup = g.optInt("statusGroup", 2)
            val statusType = when (statusGroup) {
                3 -> MatchStatusType.LIVE
                4 -> MatchStatusType.FINISHED
                else -> MatchStatusType.UPCOMING
            }

            val rawHomeScore = home.optDouble("score", -1.0)
            val rawAwayScore = away.optDouble("score", -1.0)
            val homeScoreStr = if (statusType != MatchStatusType.UPCOMING && rawHomeScore >= 0.0) {
                formatScoreNumber(rawHomeScore)
            } else null
            val awayScoreStr = if (statusType != MatchStatusType.UPCOMING && rawAwayScore >= 0.0) {
                formatScoreNumber(rawAwayScore)
            } else null

            val gameTimeDisplay = g.optString("gameTimeDisplay", "").trim()
            val shortStatusText = g.optString("shortStatusText", "").trim()
            val statusText = g.optString("statusText", "").trim()
            val startTimeStr = g.optString("startTime", "")

            val badgeText = when (statusType) {
                MatchStatusType.LIVE -> {
                    listOf(shortStatusText, gameTimeDisplay)
                        .filter { it.isNotBlank() }
                        .distinct()
                        .joinToString(" ")
                        .ifBlank { statusText.ifBlank { if (isAr) "مباشر" else "LIVE" } }
                        .take(12)
                }
                MatchStatusType.FINISHED -> shortStatusText.ifBlank { if (isAr) "انتهت" else "FT" }.take(10)
                MatchStatusType.UPCOMING -> FootballRepository.extractLocalKickoffTime(startTimeStr).ifBlank {
                    shortStatusText.ifBlank { "—" }
                }
            }

            val periodScores = parse365StageScores(g.optJSONArray("stages"))
            val probs = parse365MultiSportProbabilities(g, sport.hasDrawOutcome)

            val progress = when (statusType) {
                MatchStatusType.LIVE -> 0.55f
                MatchStatusType.FINISHED -> 1.0f
                MatchStatusType.UPCOMING -> 0.0f
            }

            list.add(
                SportMatchItem(
                    id = gameId,
                    competitionId = compId,
                    competitionName = compName,
                    homeCode = homeCode,
                    homeName = homeName,
                    homePrimaryColor = homeColor,
                    homeSecondaryColor = homeSecColor,
                    homeLogoUrl = homeLogo,
                    awayCode = awayCode,
                    awayName = awayName,
                    awayPrimaryColor = awayColor,
                    awaySecondaryColor = awaySecColor,
                    awayLogoUrl = awayLogo,
                    homeScoreDisplay = homeScoreStr,
                    awayScoreDisplay = awayScoreStr,
                    statusType = statusType,
                    statusBadgeText = badgeText,
                    progressRatio = progress,
                    periodScores = periodScores,
                    probabilities = probs
                )
            )
        }
        return list
    }

    private fun parse365StageScores(stagesArr: JSONArray?): List<SportPeriodScore> {
        if (stagesArr == null || stagesArr.length() == 0) return emptyList()
        val result = mutableListOf<SportPeriodScore>()
        for (i in 0 until stagesArr.length()) {
            val st = stagesArr.optJSONObject(i) ?: continue
            val isMain = st.optBoolean("isMain", false)
            if (isMain) continue
            val h = st.optDouble("homeCompetitorScore", -1.0)
            val a = st.optDouble("awayCompetitorScore", -1.0)
            if (h < 0.0 || a < 0.0) continue
            val label = st.optString("shortName")
                .ifBlank { st.optString("name", "") }
                .trim()
                .ifBlank { "P${result.size + 1}" }
                .take(6)
            result.add(
                SportPeriodScore(
                    label = label,
                    homeValue = formatScoreNumber(h),
                    awayValue = formatScoreNumber(a)
                )
            )
            if (result.size >= 5) break
        }
        return result
    }

    private fun parse365MultiSportProbabilities(gameObj: JSONObject, hasDraw: Boolean): MatchProbabilities? {
        try {
            val mainOdds = gameObj.optJSONObject("mainOdds")
                ?: gameObj.optJSONArray("odds")?.optJSONObject(0)
            val options = mainOdds?.optJSONArray("options")
            if (options != null && options.length() >= 2) {
                var r1 = 0.0
                var rX = 0.0
                var r2 = 0.0
                for (idx in 0 until options.length()) {
                    val opt = options.optJSONObject(idx) ?: continue
                    val rate = opt.optJSONObject("rate")?.optDouble("decimal", 0.0)
                        ?: opt.optDouble("rate", 0.0)
                    if (rate <= 1.01) continue
                    val name = opt.optString("name", "").trim().uppercase(Locale.US)
                    val num = opt.optInt("num", idx + 1)
                    when {
                        name == "1" || num == 1 -> r1 = rate
                        name == "X" -> rX = rate
                        name == "2" || (num == 2 && options.length() == 2) || num == 3 -> r2 = rate
                    }
                }
                if (hasDraw && r1 > 1.0 && rX > 1.0 && r2 > 1.0) {
                    val sum = (1.0 / r1) + (1.0 / rX) + (1.0 / r2)
                    val h = (((1.0 / r1) / sum) * 100.0).toInt().coerceIn(2, 95)
                    val a = (((1.0 / r2) / sum) * 100.0).toInt().coerceIn(2, 95)
                    val d = (100 - h - a).coerceAtLeast(1)
                    return MatchProbabilities(h, d, a, isFromLiveOdds = true)
                } else if (r1 > 1.0 && r2 > 1.0) {
                    val sum = (1.0 / r1) + (1.0 / r2)
                    val h = (((1.0 / r1) / sum) * 100.0).toInt().coerceIn(3, 97)
                    val a = (100 - h).coerceIn(3, 97)
                    return MatchProbabilities(h, 0, a, isFromLiveOdds = true)
                }
            }
        } catch (_: Exception) {}
        return null
    }

    private fun fetch365SportStandings(
        commonParams: String,
        sport: SportType,
        effLang: String
    ): Pair<List<SportStandingRow>, String> {
        val url = "${FootballRepository.SCORES365_BASE}/standings/?$commonParams"
        val jsonStr = FootballRepository.httpGet(url, timeoutMs = 4500)
            ?: return emptyList<SportStandingRow>() to SportsStringsProvider.get(effLang).colPoints
        val rowsResult = mutableListOf<SportStandingRow>()
        var highlightHeader = SportsStringsProvider.get(effLang).colPoints

        try {
            val root = JSONObject(jsonStr)
            val standingsArr = root.optJSONArray("standings") ?: return rowsResult to highlightHeader
            if (standingsArr.length() == 0) return rowsResult to highlightHeader
            val firstTable = standingsArr.optJSONObject(0) ?: return rowsResult to highlightHeader
            val rows = firstTable.optJSONArray("rows") ?: return rowsResult to highlightHeader

            val usesPct = sport == SportType.BASKETBALL ||
                sport == SportType.BASEBALL ||
                sport == SportType.AMERICAN_FOOTBALL

            if (usesPct) {
                highlightHeader = if (effLang in setOf("ar", "fa", "ur")) "نسبة" else "PCT"
            }

            for (i in 0 until minOf(rows.length(), 20)) {
                val row = rows.optJSONObject(i) ?: continue
                val comp = row.optJSONObject("competitor") ?: continue
                val compId = comp.optInt("id", 0)
                val teamName = comp.optString("shortName").ifBlank { comp.optString("name", "") }.trim()
                if (teamName.isBlank()) continue

                val teamCode = comp.optString("symbolicName")
                    .ifBlank { FootballRepository.deriveShortCode(teamName) }
                    .uppercase(Locale.US)
                    .take(3)
                val imgVer = comp.optInt("imageVersion", 5).coerceAtLeast(1)
                val logoUrl = if (compId > 0) FootballRepository.build365CompetitorLogoUrl(compId, imgVer) else ""

                val rank = row.optInt("position", i + 1)
                val played = row.optInt("gamePlayed", row.optInt("gamesPlayed", 0))
                val wins = row.optInt("gamesWon", 0)
                val losses = row.optInt("gamesLost", (played - wins).coerceAtLeast(0))
                val pointsRaw = row.optDouble("points", -1.0)
                val pctRaw = row.optString("pct", "").trim()

                val statHighlight = when {
                    usesPct && pctRaw.isNotBlank() -> pctRaw.take(5)
                    usesPct && played > 0 -> String.format(Locale.US, ".%03d", ((wins * 1000.0) / played).toInt().coerceIn(0, 999))
                    pointsRaw >= 0.0 -> formatScoreNumber(pointsRaw)
                    else -> wins.toString()
                }

                val formList = mutableListOf<Char>()
                val formArr = row.optJSONArray("recentForm")
                if (formArr != null) {
                    for (fIdx in 0 until minOf(formArr.length(), 5)) {
                        val v = formArr.opt(fIdx)
                        val ch = when (v) {
                            is Number -> when (v.toInt()) {
                                1 -> 'W'
                                0 -> 'D'
                                else -> 'L'
                            }
                            is String -> when (v.uppercase(Locale.US)) {
                                "W", "1" -> 'W'
                                "D", "0", "T" -> 'D'
                                else -> 'L'
                            }
                            else -> 'L'
                        }
                        formList.add(ch)
                    }
                }

                val primaryColor = FootballRepository.parseHexColor(comp.optString("color"), sport.accentColor)
                val secondaryColor = FootballRepository.parseHexColor(comp.optString("awayColor"), 0xFFFFFFFFL)

                rowsResult.add(
                    SportStandingRow(
                        rank = rank,
                        teamCode = teamCode,
                        teamName = teamName,
                        primaryColor = primaryColor,
                        secondaryColor = secondaryColor,
                        logoUrl = logoUrl,
                        played = played,
                        wins = wins,
                        losses = losses,
                        statHighlight = statHighlight,
                        form5 = formList.take(5),
                        isTopZone = rank <= 4
                    )
                )
            }
        } catch (_: Exception) {}

        return rowsResult to highlightHeader
    }

    private fun fetch365SportLeaders(commonParams: String): Pair<List<SportLeaderItem>, String> {
        val url = "${FootballRepository.SCORES365_BASE}/stats/?$commonParams"
        val jsonStr = FootballRepository.httpGet(url, timeoutMs = 4500) ?: return emptyList<SportLeaderItem>() to ""
        val result = mutableListOf<SportLeaderItem>()
        var categoryTitle = ""

        try {
            val root = JSONObject(jsonStr)
            val compMap = HashMap<Int, String>()
            val comps = root.optJSONArray("competitors")
            if (comps != null) {
                for (i in 0 until comps.length()) {
                    val c = comps.optJSONObject(i) ?: continue
                    val id = c.optInt("id", 0)
                    val code = c.optString("symbolicName")
                        .ifBlank { FootballRepository.deriveShortCode(c.optString("shortName").ifBlank { c.optString("name", "") }) }
                        .uppercase(Locale.US)
                        .take(3)
                    if (id > 0 && code.isNotBlank()) compMap[id] = code
                }
            }

            val statsObj = root.optJSONObject("stats")
            val athletesStats = statsObj?.optJSONArray("athletesStats")
                ?: root.optJSONArray("athletesStats")
                ?: return emptyList<SportLeaderItem>() to ""
            if (athletesStats.length() == 0) return emptyList<SportLeaderItem>() to ""

            val primaryCat = athletesStats.optJSONObject(0) ?: return emptyList<SportLeaderItem>() to ""
            categoryTitle = primaryCat.optString("name", "").trim()
            val rows = primaryCat.optJSONArray("rows") ?: return emptyList<SportLeaderItem>() to categoryTitle

            val rawItems = mutableListOf<Triple<String, String, Pair<String, Double>>>()
            for (i in 0 until minOf(rows.length(), 4)) {
                val r = rows.optJSONObject(i) ?: continue
                val entity = r.optJSONObject("entity") ?: r.optJSONObject("athlete") ?: continue
                val name = entity.optString("shortName").ifBlank { entity.optString("name", "") }.trim()
                if (name.isBlank()) continue
                val compId = entity.optInt("competitorId", 0)
                val teamCode = compMap[compId] ?: "---"

                var displayVal = ""
                var numericVal = 0.0
                val statVals = r.optJSONArray("stats")
                if (statVals != null && statVals.length() > 0) {
                    for (sIdx in 0 until statVals.length()) {
                        val sv = statVals.optJSONObject(sIdx) ?: continue
                        val rawStr = sv.optString("value", "").trim()
                        val cleaned = rawStr.filter { it.isDigit() || it == '.' }
                        val parsed = cleaned.toDoubleOrNull()
                        if (parsed != null) {
                            displayVal = rawStr
                            numericVal = parsed
                            break
                        }
                    }
                }
                if (displayVal.isBlank()) {
                    val rawStr = r.optString("value", "").trim()
                    if (rawStr.isNotBlank()) {
                        displayVal = rawStr
                        numericVal = rawStr.filter { it.isDigit() || it == '.' }.toDoubleOrNull() ?: 1.0
                    }
                }
                if (displayVal.isNotBlank()) {
                    rawItems.add(Triple(name, teamCode, displayVal to numericVal))
                }
            }

            val maxNum = rawItems.maxOfOrNull { it.third.second }?.coerceAtLeast(0.01) ?: 1.0
            rawItems.forEachIndexed { idx, (name, code, pair) ->
                result.add(
                    SportLeaderItem(
                        rank = idx + 1,
                        playerName = name,
                        teamCode = code,
                        statValueDisplay = pair.first,
                        ratio = (pair.second / maxNum).toFloat().coerceIn(0.18f, 1.0f)
                    )
                )
            }
        } catch (_: Exception) {}

        return result to categoryTitle
    }

    private fun formatScoreNumber(value: Double): String {
        val asInt = value.toInt()
        return if (value == asInt.toDouble()) asInt.toString() else String.format(Locale.US, "%.1f", value)
    }
}
