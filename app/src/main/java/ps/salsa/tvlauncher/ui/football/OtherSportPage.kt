package ps.salsa.tvlauncher.ui.football

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import ps.salsa.tvlauncher.data.football.FootballHeadlineItem
import ps.salsa.tvlauncher.data.football.FootballLocalizedStrings
import ps.salsa.tvlauncher.data.football.FootballRepository
import ps.salsa.tvlauncher.data.football.MatchStatusType
import ps.salsa.tvlauncher.data.football.SportLeaderItem
import ps.salsa.tvlauncher.data.football.SportMatchItem
import ps.salsa.tvlauncher.data.football.SportPageData
import ps.salsa.tvlauncher.data.football.SportStandingRow
import ps.salsa.tvlauncher.data.football.SportsStringsProvider
import ps.salsa.tvlauncher.ui.theme.CairoFontFamily

/**
 * Dedicated multi-sport TV dashboard page for Basketball, Tennis, Handball, Volleyball,
 * American Football, Ice Hockey, Baseball, and Rugby, powered live by 365Scores.
 */
@Composable
internal fun OtherSportPage(
    pageData: SportPageData,
    selectedMatchOverrideId: String?,
    footballStrings: FootballLocalizedStrings,
    appLanguage: String,
    isArabicFont: Boolean,
    onSelectMatch: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sport = pageData.sport
    val accent = Color(sport.accentColor)
    val accentLight = Color(sport.accentLightColor)
    val sportStrings = remember(appLanguage) { SportsStringsProvider.get(appLanguage) }

    // Initial full-page loading state before first payload arrives
    if (pageData.isLoading && !pageData.hasLoadedOnce) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .testTag("sport_page_loading_${sport.id}"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF0F172A).copy(alpha = 0.72f))
                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 28.dp, vertical = 20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SportIconBadge(sport = sport, modifier = Modifier.size(26.dp))
                    CircularProgressIndicator(
                        color = accentLight,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    text = sportStrings.loadingSportData,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = if (isArabicFont) CairoFontFamily else null,
                    style = NoPadTextStyle
                )
            }
        }
        return
    }

    // Network error state when nothing could be retrieved at all
    val hasAnyContent = pageData.matches.isNotEmpty() ||
        pageData.standings.isNotEmpty() ||
        pageData.headlines.isNotEmpty()
    if (pageData.errorMessage != null && !hasAnyContent) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .testTag("sport_page_error_${sport.id}"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF0F172A).copy(alpha = 0.80f))
                    .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.50f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 28.dp, vertical = 20.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ErrorOutline,
                    contentDescription = pageData.errorMessage,
                    tint = Color(0xFFFCA5A5),
                    modifier = Modifier.size(30.dp)
                )
                Text(
                    text = pageData.errorMessage,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = if (isArabicFont) CairoFontFamily else null,
                    style = NoPadTextStyle
                )
                var retryFocused by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier
                        .testTag("sport_retry_button_${sport.id}")
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (retryFocused) accent else accent.copy(alpha = 0.28f))
                        .border(1.2.dp, accentLight, RoundedCornerShape(10.dp))
                        .onFocusChanged { retryFocused = it.isFocused || it.hasFocus }
                        .clickable { onRetry() }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = sportStrings.retryAction,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = sportStrings.retryAction,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = if (isArabicFont) CairoFontFamily else null,
                        style = NoPadTextStyle
                    )
                }
            }
        }
        return
    }

    val activeMatch = remember(pageData.matches, pageData.featuredMatch, selectedMatchOverrideId) {
        pageData.matches.find { it.id == selectedMatchOverrideId } ?: pageData.featuredMatch
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("sport_page_content_${sport.id}")
    ) {
        // Middle 3-Column Section (Left: Featured Match + Leaders | Center: Matches | Right: Standings)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.73f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left Column: Featured Match + Top Leaders
            Column(
                modifier = Modifier
                    .weight(0.32f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SportFeaturedMatchCard(
                    match = activeMatch,
                    sport = sport,
                    footballStrings = footballStrings,
                    sportStrings = sportStrings,
                    isArabicFont = isArabicFont,
                    onClick = onRetry,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.64f)
                )

                SportLeadersCard(
                    leaders = pageData.leaders,
                    categoryTitle = pageData.leadersCategoryTitle.ifBlank { sportStrings.topLeadersTitle },
                    emptyText = sportStrings.noLeadersRightNow,
                    accent = accent,
                    accentLight = accentLight,
                    isArabicFont = isArabicFont,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.36f)
                )
            }

            // Center Column: Matches & Scores
            SportMatchesCard(
                matches = pageData.matches,
                selectedMatchId = activeMatch?.id,
                title = sportStrings.matchesTitle,
                emptyText = sportStrings.noMatchesRightNow,
                liveBadge = footballStrings.liveBadge,
                ftBadge = footballStrings.ftBadge,
                accent = accent,
                accentLight = accentLight,
                isArabicFont = isArabicFont,
                onSelectMatch = onSelectMatch,
                modifier = Modifier
                    .weight(0.33f)
                    .fillMaxHeight()
            )

            // Right Column: Standings / Rankings
            SportStandingsCard(
                standings = pageData.standings,
                title = if (sport.isIndividualSport) sportStrings.rankingsTitle else sportStrings.standingsTitle,
                competitionBadge = pageData.standingsCompetitionName,
                highlightColHeader = pageData.standingsHeaderCol,
                sportStrings = sportStrings,
                accent = accent,
                accentLight = accentLight,
                isArabicFont = isArabicFont,
                modifier = Modifier
                    .weight(0.35f)
                    .fillMaxHeight()
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Bottom Row: Latest Sport Headlines
        SportHeadlinesCard(
            headlines = pageData.headlines,
            title = footballStrings.latestHeadlinesTitle,
            emptyText = sportStrings.noHeadlinesRightNow,
            appLanguage = appLanguage,
            isArabicFont = isArabicFont,
            accent = accent,
            accentLight = accentLight,
            onClickHeadline = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.27f)
        )
    }
}

@Composable
private fun SportFeaturedMatchCard(
    match: SportMatchItem?,
    sport: ps.salsa.tvlauncher.data.football.SportType,
    footballStrings: FootballLocalizedStrings,
    sportStrings: ps.salsa.tvlauncher.data.football.SportUiStrings,
    isArabicFont: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(sport.accentColor)
    val accentLight = Color(sport.accentLightColor)
    var isFocused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF131F2E).copy(alpha = 0.90f),
                        Color(0xFF0C1520).copy(alpha = 0.92f)
                    )
                )
            )
            .border(
                width = if (isFocused) 2.dp else 1.4.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(accentLight, accent.copy(alpha = if (isFocused) 0.90f else 0.50f))
                ),
                shape = shape
            )
            .onFocusChanged { isFocused = it.isFocused || it.hasFocus }
            .clickable { onClick() }
            .padding(horizontal = 13.dp, vertical = 10.dp)
    ) {
        if (match == null) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SportIconBadge(sport = sport, modifier = Modifier.size(30.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = sportStrings.noMatchesRightNow,
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 11.5.sp,
                    fontFamily = if (isArabicFont) CairoFontFamily else null,
                    textAlign = TextAlign.Center,
                    style = NoPadTextStyle
                )
            }
            return@Box
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Row: Competition + Live/Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = match.competitionName,
                    color = accentLight,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = if (isArabicFont) CairoFontFamily else null,
                    style = NoPadTextStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(6.dp))

                val isLive = match.statusType == MatchStatusType.LIVE
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (isLive) Color(0xFF7F1D1D).copy(alpha = 0.85f)
                            else Color.White.copy(alpha = 0.14f)
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val shouldAnimateLive = ps.salsa.tvlauncher.ui.common.rememberShouldAnimateAmbient()
                    val pulse = if (isLive && shouldAnimateLive) {
                        rememberInfiniteTransition(label = "other_live_dot").animateFloat(
                            initialValue = 0.35f,
                            targetValue = 1.0f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1000, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "other_live_alpha"
                        )
                    } else null
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .graphicsLayer { if (pulse != null) alpha = pulse.value }
                            .clip(CircleShape)
                            .background(if (isLive) Color(0xFFEF4444) else Color(0xFF94A3B8))
                    )
                    Text(
                        text = if (isLive) match.statusBadgeText else when (match.statusType) {
                            MatchStatusType.FINISHED -> footballStrings.ftBadge
                            else -> match.statusBadgeText
                        },
                        color = if (isLive) Color(0xFFFCA5A5) else Color.White.copy(alpha = 0.88f),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = if (isArabicFont) CairoFontFamily else null,
                        style = NoPadTextStyle,
                        maxLines = 1
                    )
                }
            }

            // Center Matchup Row: Home vs Away + Score
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ClubCrestBadge(
                        code = match.homeCode,
                        primaryColor = Color(match.homePrimaryColor),
                        secondaryColor = Color(match.homeSecondaryColor),
                        crestStyle = "shield",
                        logoUrl = match.homeLogoUrl,
                        badgeSize = 38.dp
                    )
                    Text(
                        text = match.homeName,
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = if (isArabicFont) CairoFontFamily else null,
                        style = NoPadTextStyle,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 6.dp)
                ) {
                    val scoreText = if (match.homeScoreDisplay != null && match.awayScoreDisplay != null) {
                        "${match.homeScoreDisplay} - ${match.awayScoreDisplay}"
                    } else {
                        "VS"
                    }
                    Text(
                        text = scoreText,
                        color = Color.White,
                        fontSize = if (match.homeScoreDisplay != null) 24.sp else 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        style = NoPadTextStyle,
                        maxLines = 1
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ClubCrestBadge(
                        code = match.awayCode,
                        primaryColor = Color(match.awayPrimaryColor),
                        secondaryColor = Color(match.awaySecondaryColor),
                        crestStyle = "circle",
                        logoUrl = match.awayLogoUrl,
                        badgeSize = 38.dp
                    )
                    Text(
                        text = match.awayName,
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = if (isArabicFont) CairoFontFamily else null,
                        style = NoPadTextStyle,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Bottom Detail: Period/Quarter/Set Breakdown OR Win Probabilities
            if (match.periodScores.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    match.periodScores.take(5).forEach { period ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Text(
                                text = period.label,
                                color = accentLight.copy(alpha = 0.85f),
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                style = NoPadTextStyle,
                                maxLines = 1
                            )
                            Text(
                                text = "${period.homeValue}-${period.awayValue}",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                style = NoPadTextStyle,
                                maxLines = 1
                            )
                        }
                    }
                }
            } else if (match.probabilities != null) {
                val p = match.probabilities
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${match.homeCode} ${p.homeWinPct}%",
                            color = accentLight,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            style = NoPadTextStyle
                        )
                        if (p.drawPct > 0) {
                            Text(
                                text = "${footballStrings.drawLabel} ${p.drawPct}%",
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 9.5.sp,
                                fontFamily = if (isArabicFont) CairoFontFamily else null,
                                style = NoPadTextStyle
                            )
                        }
                        Text(
                            text = "${p.awayWinPct}% ${match.awayCode}",
                            color = Color(0xFF93C5FD),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            style = NoPadTextStyle
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.12f))
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(p.homeWinPct.coerceAtLeast(1).toFloat())
                                .fillMaxHeight()
                                .background(accent)
                        )
                        if (p.drawPct > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(p.drawPct.coerceAtLeast(1).toFloat())
                                    .fillMaxHeight()
                                    .background(Color(0xFF94A3B8))
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(p.awayWinPct.coerceAtLeast(1).toFloat())
                                .fillMaxHeight()
                                .background(Color(0xFF3B82F6))
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(2.dp))
            }
        }
    }
}

@Composable
private fun SportLeadersCard(
    leaders: List<SportLeaderItem>,
    categoryTitle: String,
    emptyText: String,
    accent: Color,
    accentLight: Color,
    isArabicFont: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Color(0xFF101C28).copy(alpha = 0.84f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
            .padding(horizontal = 13.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = categoryTitle,
            color = Color.White,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = if (isArabicFont) CairoFontFamily else null,
            style = NoPadTextStyle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        if (leaders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emptyText,
                    color = Color.White.copy(alpha = 0.56f),
                    fontSize = 11.sp,
                    fontFamily = if (isArabicFont) CairoFontFamily else null,
                    textAlign = TextAlign.Center,
                    style = NoPadTextStyle
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                leaders.take(4).forEach { leader ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${leader.rank}.",
                            color = accentLight,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            style = NoPadTextStyle,
                            modifier = Modifier.width(16.dp)
                        )
                        Text(
                            text = leader.playerName,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = if (isArabicFont) CairoFontFamily else null,
                            style = NoPadTextStyle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = leader.teamCode,
                            color = Color.White.copy(alpha = 0.55f),
                            fontSize = 9.5.sp,
                            style = NoPadTextStyle,
                            maxLines = 1
                        )
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.12f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(leader.ratio.coerceIn(0.15f, 1f))
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(50))
                                    .background(accent)
                            )
                        }
                        Text(
                            text = leader.statValueDisplay,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            style = NoPadTextStyle,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            modifier = Modifier.width(30.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SportMatchesCard(
    matches: List<SportMatchItem>,
    selectedMatchId: String?,
    title: String,
    emptyText: String,
    liveBadge: String,
    ftBadge: String,
    accent: Color,
    accentLight: Color,
    isArabicFont: Boolean,
    onSelectMatch: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Color(0xFF101C28).copy(alpha = 0.84f))
            .border(1.dp, Color.White.copy(alpha = 0.15f), shape)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = if (isArabicFont) CairoFontFamily else null,
                style = NoPadTextStyle,
                maxLines = 1
            )
            Text(
                text = "${matches.size}",
                color = accentLight,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                style = NoPadTextStyle,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(accent.copy(alpha = 0.18f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (matches.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emptyText,
                    color = Color.White.copy(alpha = 0.60f),
                    fontSize = 11.5.sp,
                    fontFamily = if (isArabicFont) CairoFontFamily else null,
                    textAlign = TextAlign.Center,
                    style = NoPadTextStyle
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                itemsIndexed(matches, key = { idx, item -> "${item.id}_$idx" }) { index, item ->
                    val isSelected = item.id == selectedMatchId
                    val isLive = item.statusType == MatchStatusType.LIVE
                    var rowFocused by remember { mutableStateOf(false) }

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    when {
                                        rowFocused -> accent.copy(alpha = 0.28f)
                                        isSelected -> Color.White.copy(alpha = 0.12f)
                                        else -> Color.Transparent
                                    }
                                )
                                .then(
                                    if (rowFocused) Modifier.border(1.dp, accentLight, RoundedCornerShape(8.dp))
                                    else Modifier
                                )
                                .onFocusChanged { state ->
                                    val focused = state.isFocused || state.hasFocus
                                    rowFocused = focused
                                    if (focused) onSelectMatch(item.id)
                                }
                                .clickable { onSelectMatch(item.id) }
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = when (item.statusType) {
                                    MatchStatusType.LIVE -> item.statusBadgeText
                                    MatchStatusType.FINISHED -> ftBadge
                                    MatchStatusType.UPCOMING -> item.statusBadgeText
                                },
                                color = if (isLive) Color(0xFFEF4444) else Color.White.copy(alpha = 0.65f),
                                fontSize = 9.sp,
                                fontWeight = if (isLive) FontWeight.Bold else FontWeight.Medium,
                                fontFamily = if (isArabicFont) CairoFontFamily else null,
                                style = NoPadTextStyle,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.width(42.dp)
                            )

                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Text(
                                        text = item.homeName,
                                        color = Color.White,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = if (isArabicFont) CairoFontFamily else null,
                                        style = NoPadTextStyle,
                                        textAlign = TextAlign.End,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    ClubCrestBadge(
                                        code = item.homeCode,
                                        primaryColor = Color(item.homePrimaryColor),
                                        secondaryColor = Color(item.homeSecondaryColor),
                                        crestStyle = "shield",
                                        logoUrl = item.homeLogoUrl,
                                        badgeSize = 17.dp
                                    )
                                }

                                val scoreStr = if (item.homeScoreDisplay != null && item.awayScoreDisplay != null) {
                                    "${item.homeScoreDisplay}-${item.awayScoreDisplay}"
                                } else {
                                    "vs"
                                }
                                Text(
                                    text = scoreStr,
                                    color = if (item.homeScoreDisplay != null) Color.White else Color.White.copy(alpha = 0.62f),
                                    fontSize = if (item.homeScoreDisplay != null) 11.5.sp else 10.5.sp,
                                    fontWeight = if (item.homeScoreDisplay != null) FontWeight.ExtraBold else FontWeight.Medium,
                                    style = NoPadTextStyle,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    modifier = Modifier.width(44.dp)
                                )

                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Start
                                ) {
                                    ClubCrestBadge(
                                        code = item.awayCode,
                                        primaryColor = Color(item.awayPrimaryColor),
                                        secondaryColor = Color(item.awaySecondaryColor),
                                        crestStyle = "circle",
                                        logoUrl = item.awayLogoUrl,
                                        badgeSize = 17.dp
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = item.awayName,
                                        color = Color.White,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = if (isArabicFont) CairoFontFamily else null,
                                        style = NoPadTextStyle,
                                        textAlign = TextAlign.Start,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                }
                            }

                            if (isLive) {
                                Text(
                                    text = liveBadge,
                                    color = Color(0xFFEF4444),
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = if (isArabicFont) CairoFontFamily else null,
                                    style = NoPadTextStyle,
                                    maxLines = 1,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.width(34.dp)
                                )
                            } else {
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                        }

                        if (index < matches.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(0.7.dp)
                                    .background(Color.White.copy(alpha = 0.07f))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SportStandingsCard(
    standings: List<SportStandingRow>,
    title: String,
    competitionBadge: String,
    highlightColHeader: String,
    sportStrings: ps.salsa.tvlauncher.data.football.SportUiStrings,
    accent: Color,
    accentLight: Color,
    isArabicFont: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Color(0xFF101C28).copy(alpha = 0.84f))
            .border(1.dp, Color.White.copy(alpha = 0.15f), shape)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = if (isArabicFont) CairoFontFamily else null,
                style = NoPadTextStyle,
                maxLines = 1
            )
            if (competitionBadge.isNotBlank()) {
                Text(
                    text = competitionBadge,
                    color = accentLight,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = if (isArabicFont) CairoFontFamily else null,
                    style = NoPadTextStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(accent.copy(alpha = 0.18f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        if (standings.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = sportStrings.noStandingsRightNow,
                    color = Color.White.copy(alpha = 0.58f),
                    fontSize = 11.5.sp,
                    fontFamily = if (isArabicFont) CairoFontFamily else null,
                    textAlign = TextAlign.Center,
                    style = NoPadTextStyle
                )
            }
        } else {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = sportStrings.colPlayed,
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 9.sp,
                    style = NoPadTextStyle,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(24.dp)
                )
                Text(
                    text = sportStrings.colWins,
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 9.sp,
                    style = NoPadTextStyle,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(24.dp)
                )
                Text(
                    text = sportStrings.colLosses,
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 9.sp,
                    style = NoPadTextStyle,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(24.dp)
                )
                Text(
                    text = highlightColHeader,
                    color = accentLight.copy(alpha = 0.85f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    style = NoPadTextStyle,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(34.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                itemsIndexed(standings, key = { idx, row -> "${row.rank}_${row.teamCode}_$idx" }) { index, row ->
                    var rowFocused by remember { mutableStateOf(false) }
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(30.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (rowFocused) accent.copy(alpha = 0.24f) else Color.Transparent
                                )
                                .then(
                                    if (rowFocused) Modifier.border(1.dp, accentLight, RoundedCornerShape(6.dp))
                                    else Modifier
                                )
                                .onFocusChanged { rowFocused = it.isFocused }
                                .focusable()
                                .padding(horizontal = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(15.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (row.isTopZone) accentLight else Color.Transparent)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${row.rank}.",
                                color = Color.White.copy(alpha = 0.80f),
                                fontSize = 10.5.sp,
                                style = NoPadTextStyle,
                                modifier = Modifier.width(20.dp)
                            )
                            ClubCrestBadge(
                                code = row.teamCode,
                                primaryColor = Color(row.primaryColor),
                                secondaryColor = Color(row.secondaryColor),
                                crestStyle = "circle",
                                logoUrl = row.logoUrl,
                                badgeSize = 16.dp
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = row.teamName,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = if (isArabicFont) CairoFontFamily else null,
                                style = NoPadTextStyle,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = row.played.toString(),
                                color = Color.White.copy(alpha = 0.78f),
                                fontSize = 10.5.sp,
                                style = NoPadTextStyle,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(24.dp)
                            )
                            Text(
                                text = row.wins.toString(),
                                color = Color(0xFF4ADE80),
                                fontSize = 10.5.sp,
                                style = NoPadTextStyle,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(24.dp)
                            )
                            Text(
                                text = row.losses.toString(),
                                color = Color(0xFFFCA5A5),
                                fontSize = 10.5.sp,
                                style = NoPadTextStyle,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(24.dp)
                            )
                            Text(
                                text = row.statHighlight,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                style = NoPadTextStyle,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                modifier = Modifier.width(34.dp)
                            )
                        }
                        if (index < standings.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(0.6.dp)
                                    .background(Color.White.copy(alpha = 0.07f))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SportHeadlinesCard(
    headlines: List<FootballHeadlineItem>,
    title: String,
    emptyText: String,
    appLanguage: String,
    isArabicFont: Boolean,
    accent: Color,
    accentLight: Color,
    onClickHeadline: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Color(0xFF101C28).copy(alpha = 0.86f))
            .border(1.dp, Color.White.copy(alpha = 0.15f), shape)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = if (isArabicFont) CairoFontFamily else null,
            style = NoPadTextStyle,
            maxLines = 1
        )

        if (headlines.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emptyText,
                    color = Color.White.copy(alpha = 0.56f),
                    fontSize = 11.5.sp,
                    fontFamily = if (isArabicFont) CairoFontFamily else null,
                    style = NoPadTextStyle
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                headlines.take(4).forEach { item ->
                    var itemFocused by remember { mutableStateOf(false) }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (itemFocused) accent.copy(alpha = 0.22f) else Color.Transparent)
                            .then(
                                if (itemFocused) Modifier.border(1.dp, accentLight, RoundedCornerShape(10.dp))
                                else Modifier
                            )
                            .onFocusChanged { itemFocused = it.isFocused || it.hasFocus }
                            .clickable { onClickHeadline() }
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        val context = LocalContext.current
                        var useFallback by remember(item.id, item.imageUrl) { mutableStateOf(false) }
                        val fallbackUrl = FootballRepository.FALLBACK_HEADLINE_PHOTOS[
                            (item.id.hashCode() and 0x7FFFFFFF) % FootballRepository.FALLBACK_HEADLINE_PHOTOS.size
                        ]
                        val resolvedUrl = if (useFallback || item.imageUrl.isBlank()) fallbackUrl else item.imageUrl
                        val request = remember(resolvedUrl) {
                            ImageRequest.Builder(context)
                                .data(resolvedUrl)
                                .addHeader("User-Agent", "Mozilla/5.0 (Linux; Android 13; TV) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36")
                                .addHeader("Accept", "image/jpeg, image/png, */*;q=0.8")
                                .size(160)
                                .precision(coil.size.Precision.INEXACT)
                                .allowRgb565(true)
                                .crossfade(false)
                                .build()
                        }
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(Color(0xFF0F172A))
                        ) {
                            AsyncImage(
                                model = request,
                                contentDescription = item.getLocalizedTitle(appLanguage),
                                contentScale = ContentScale.Crop,
                                onError = { if (!useFallback) useFallback = true },
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = item.getLocalizedTitle(appLanguage),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = if (isArabicFont) CairoFontFamily else null,
                                style = NoPadTextStyle,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 13.5.sp
                            )
                            Text(
                                text = item.getLocalizedMeta(appLanguage),
                                color = Color.White.copy(alpha = 0.58f),
                                fontSize = 9.5.sp,
                                fontFamily = if (isArabicFont) CairoFontFamily else null,
                                style = NoPadTextStyle,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
