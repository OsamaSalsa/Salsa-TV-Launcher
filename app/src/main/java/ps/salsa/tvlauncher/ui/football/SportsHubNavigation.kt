package ps.salsa.tvlauncher.ui.football

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ps.salsa.tvlauncher.data.football.FootballLeagueCatalogItem
import ps.salsa.tvlauncher.data.football.FootballLocalizedStrings
import ps.salsa.tvlauncher.data.football.SportCompetitionItem
import ps.salsa.tvlauncher.data.football.SportType
import ps.salsa.tvlauncher.ui.theme.CairoFontFamily
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun SportArenaBackground(sport: SportType) {
    if (sport == SportType.FOOTBALL) {
        FootballStadiumBackground()
        return
    }

    val shouldAnimate = ps.salsa.tvlauncher.ui.common.rememberShouldAnimateAmbient()
    val sway = if (shouldAnimate) {
        val infiniteTransition = rememberInfiniteTransition(label = "sport_arena_bg")
        infiniteTransition.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(10500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "arena_beam_sway"
        )
    } else {
        remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    }
    val pulse = if (shouldAnimate) {
        val infiniteTransition = rememberInfiniteTransition(label = "sport_arena_glow")
        infiniteTransition.animateFloat(
            initialValue = 0.90f,
            targetValue = 1.12f,
            animationSpec = infiniteRepeatable(
                animation = tween(5400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "arena_glow_pulse"
        )
    } else {
        remember { androidx.compose.runtime.mutableFloatStateOf(1.0f) }
    }

    val bgColors = remember(sport) { sport.bgGradientColors.map { Color(it).copy(alpha = 0.36f) } }
    val accent = remember(sport) { Color(sport.accentColor) }
    val accentLight = remember(sport) { Color(sport.accentLightColor) }
    val sportAuroraColors = remember(sport) {
        val rawBg = sport.bgGradientColors.map { Color(it) }
        val c0 = rawBg.getOrElse(0) { Color(0xFF0A141D) }
        val c1 = rawBg.getOrElse(1) { c0 }
        val c2 = rawBg.getOrElse(2) { c1 }
        val acc = Color(sport.accentColor)
        val accLight = Color(sport.accentLightColor)
        ps.salsa.tvlauncher.ui.common.AuroraColors(
            glow = accLight,
            teal = acc,
            mid = c2,
            accent = acc,
            deep = c0,
            base = c1,
            magenta = androidx.compose.ui.graphics.lerp(acc, accLight, 0.5f),
            amber = accLight
        )
    }
    val beamPath = remember { Path() }

    Box(modifier = Modifier.fillMaxSize()) {
        ps.salsa.tvlauncher.ui.common.AuroraBackground(
            colors = sportAuroraColors,
            animateMotion = shouldAnimate,
            modifier = Modifier.fillMaxSize()
        )

        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val leftLamp = Offset(w * 0.10f, h * 0.14f)
                    val rightLamp = Offset(w * 0.90f, h * 0.14f)
                    val courtLine = Color.White.copy(alpha = 0.055f)

                    onDrawBehind {
                        val s = sway.value
                        val p = pulse.value

                        drawRect(
                            brush = Brush.linearGradient(
                                colors = bgColors,
                                start = Offset(w * (0.20f + s * 0.16f), 0f),
                                end = Offset(w * (0.80f - s * 0.16f), h)
                            )
                        )

                        beamPath.reset()
                        beamPath.moveTo(leftLamp.x, leftLamp.y)
                        beamPath.lineTo(w * (0.26f + s * 0.10f), h)
                        beamPath.lineTo(w * (0.54f + s * 0.10f), h)
                        beamPath.close()
                        drawPath(
                            path = beamPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    accentLight.copy(alpha = 0.085f * p),
                                    accent.copy(alpha = 0.028f),
                                    Color.Transparent
                                ),
                                startY = leftLamp.y,
                                endY = h
                            )
                        )

                        beamPath.reset()
                        beamPath.moveTo(rightLamp.x, rightLamp.y)
                        beamPath.lineTo(w * (0.46f - s * 0.10f), h)
                        beamPath.lineTo(w * (0.74f - s * 0.10f), h)
                        beamPath.close()
                        drawPath(
                            path = beamPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    accentLight.copy(alpha = 0.080f * p),
                                    accent.copy(alpha = 0.025f),
                                    Color.Transparent
                                ),
                                startY = rightLamp.y,
                                endY = h
                            )
                        )

                        val haloR = w * 0.34f * p
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    accentLight.copy(alpha = 0.22f * p),
                                    accent.copy(alpha = 0.09f * p),
                                    Color.Transparent
                                ),
                                center = leftLamp,
                                radius = haloR
                            ),
                            radius = haloR,
                            center = leftLamp
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    accentLight.copy(alpha = 0.20f * p),
                                    accent.copy(alpha = 0.08f * p),
                                    Color.Transparent
                                ),
                                center = rightLamp,
                                radius = haloR
                            ),
                            radius = haloR,
                            center = rightLamp
                        )

                        // Subtle geometric court/rink lines in lower area
                        drawLine(
                            color = courtLine,
                            start = Offset(0f, h * 0.74f),
                            end = Offset(w, h * 0.74f),
                            strokeWidth = 1.4f
                        )
                        drawCircle(
                            color = courtLine,
                            radius = h * 0.24f,
                            center = Offset(w * 0.50f, h * 0.74f),
                            style = Stroke(width = 1.3f)
                        )
                    }
                }
        )
    }
}

@Composable
internal fun SportsHubHeaderBar(
    activeSport: SportType,
    strings: FootballLocalizedStrings,
    isArabicFont: Boolean,
    appLanguage: String,
    displayedFootballLeagues: List<FootballLeagueCatalogItem>,
    activeFootballLeagueId: String,
    otherSportCompetitions: List<SportCompetitionItem>,
    activeOtherCompId: Int,
    currentTimeStr: String,
    firstTabFocusRequester: FocusRequester,
    onSelectFootballLeague: (String) -> Unit,
    onSelectOtherCompetition: (Int) -> Unit,
    onOpenCustomize: () -> Unit,
    onRefresh: () -> Unit,
    onBack: () -> Unit
) {
    val accent = Color(activeSport.accentColor)
    val accentLight = Color(activeSport.accentLightColor)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: Back button + Sports Title + Active Sport Emblem
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            var backFocused by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .testTag("sports_back_button")
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        if (backFocused) accent.copy(alpha = 0.30f)
                        else Color.White.copy(alpha = 0.08f)
                    )
                    .border(
                        width = if (backFocused) 1.5.dp else 1.dp,
                        color = if (backFocused) accentLight else Color.White.copy(alpha = 0.16f),
                        shape = CircleShape
                    )
                    .onFocusChanged { backFocused = it.isFocused || it.hasFocus }
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = strings.backToHomeHint,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }

            Text(
                text = strings.footballCenterTitle,
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = if (isArabicFont) CairoFontFamily else null,
                style = NoPadTextStyle,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )

            SportIconBadge(sport = activeSport, modifier = Modifier.size(21.dp))
        }

        // Center: Active Sport's League/Competition Sub-Tabs + Actions
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1E293B).copy(alpha = 0.72f))
                    .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                    .padding(3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                if (activeSport == SportType.FOOTBALL) {
                    displayedFootballLeagues.forEachIndexed { index, league ->
                        val isSelected = league.id == activeFootballLeagueId
                        var isFocused by remember { mutableStateOf(false) }
                        val bgColor by animateColorAsState(
                            targetValue = when {
                                isFocused -> accent.copy(alpha = 0.35f)
                                isSelected -> Color.White.copy(alpha = 0.22f)
                                else -> Color.Transparent
                            },
                            label = "league_tab_bg"
                        )

                        Box(
                            modifier = Modifier
                                .testTag("league_tab_${league.id}")
                                .then(
                                    if (index == 0) Modifier.focusRequester(firstTabFocusRequester)
                                    else Modifier
                                )
                                .clip(RoundedCornerShape(7.dp))
                                .background(bgColor)
                                .then(
                                    if (isFocused) Modifier.border(1.5.dp, accentLight, RoundedCornerShape(7.dp))
                                    else Modifier
                                )
                                .onFocusChanged { state ->
                                    val focused = state.isFocused || state.hasFocus
                                    isFocused = focused
                                    if (focused && activeFootballLeagueId != league.id) {
                                        onSelectFootballLeague(league.id)
                                    }
                                }
                                .clickable { onSelectFootballLeague(league.id) }
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = league.getLocalizedTitle(appLanguage),
                                color = if (isSelected || isFocused) Color.White else Color.White.copy(alpha = 0.72f),
                                fontSize = 10.5.sp,
                                fontWeight = if (isSelected || isFocused) FontWeight.Bold else FontWeight.SemiBold,
                                fontFamily = if (isArabicFont) CairoFontFamily else null,
                                style = NoPadTextStyle,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else {
                    otherSportCompetitions.take(5).forEach { comp ->
                        val isSelected = comp.id == activeOtherCompId
                        var isFocused by remember { mutableStateOf(false) }
                        val bgColor by animateColorAsState(
                            targetValue = when {
                                isFocused -> accent.copy(alpha = 0.35f)
                                isSelected -> Color.White.copy(alpha = 0.22f)
                                else -> Color.Transparent
                            },
                            label = "sport_comp_tab_bg"
                        )

                        Box(
                            modifier = Modifier
                                .testTag("sport_comp_tab_${comp.id}")
                                .clip(RoundedCornerShape(7.dp))
                                .background(bgColor)
                                .then(
                                    if (isFocused) Modifier.border(1.5.dp, accentLight, RoundedCornerShape(7.dp))
                                    else Modifier
                                )
                                .onFocusChanged { state ->
                                    val focused = state.isFocused || state.hasFocus
                                    isFocused = focused
                                    if (focused && activeOtherCompId != comp.id) {
                                        onSelectOtherCompetition(comp.id)
                                    }
                                }
                                .clickable { onSelectOtherCompetition(comp.id) }
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = comp.getDisplayName(appLanguage),
                                color = if (isSelected || isFocused) Color.White else Color.White.copy(alpha = 0.72f),
                                fontSize = 10.5.sp,
                                fontWeight = if (isSelected || isFocused) FontWeight.Bold else FontWeight.SemiBold,
                                fontFamily = if (isArabicFont) CairoFontFamily else null,
                                style = NoPadTextStyle,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (activeSport == SportType.FOOTBALL) {
                var customizeFocused by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .testTag("football_customize_btn")
                        .height(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (customizeFocused) accent.copy(alpha = 0.30f)
                            else Color(0xFF1E293B).copy(alpha = 0.72f)
                        )
                        .border(
                            width = if (customizeFocused) 1.5.dp else 1.dp,
                            color = if (customizeFocused) accentLight else Color.White.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .onFocusChanged { customizeFocused = it.isFocused || it.hasFocus }
                        .clickable { onOpenCustomize() }
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = strings.customizeLeaguesBtn,
                            tint = if (customizeFocused) accentLight else Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = strings.customizeLeaguesBtn,
                            color = Color.White,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = if (isArabicFont) CairoFontFamily else null,
                            style = NoPadTextStyle,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            var refreshFocused by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .testTag("sports_refresh_button")
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (refreshFocused) accent.copy(alpha = 0.30f)
                        else Color(0xFF1E293B).copy(alpha = 0.72f)
                    )
                    .border(
                        width = if (refreshFocused) 1.5.dp else 1.dp,
                        color = if (refreshFocused) accentLight else Color.White.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .onFocusChanged { refreshFocused = it.isFocused || it.hasFocus }
                    .clickable { onRefresh() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = strings.refreshAction,
                    tint = if (refreshFocused) accentLight else Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        // Right: Live + Clock
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Text(
                    text = "Live",
                    color = accentLight,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    style = NoPadTextStyle,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Text(
                text = currentTimeStr,
                color = Color.White,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                style = NoPadTextStyle,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
internal fun SportPagesSwitcherBar(
    activeSport: SportType,
    appLanguage: String,
    isArabicFont: Boolean,
    onSelectSport: (SportType) -> Unit
) {
    val listState = rememberLazyListState()
    val sports = remember { SportType.entries }

    LaunchedEffect(activeSport) {
        val idx = sports.indexOf(activeSport)
        if (idx >= 0) {
            try {
                listState.animateScrollToItem((idx - 1).coerceAtLeast(0))
            } catch (_: Exception) {}
        }
    }

    LazyRow(
        state = listState,
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp)
            .testTag("sports_switcher_bar"),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        itemsIndexed(sports, key = { _, s -> s.id }) { _, sport ->
            val isSelected = sport == activeSport
            var isFocused by remember { mutableStateOf(false) }
            val sportAccent = Color(sport.accentColor)
            val sportAccentLight = Color(sport.accentLightColor)

            val pillBg by animateColorAsState(
                targetValue = when {
                    isFocused -> sportAccent.copy(alpha = 0.36f)
                    isSelected -> sportAccent.copy(alpha = 0.24f)
                    else -> Color(0xFF0F172A).copy(alpha = 0.56f)
                },
                label = "sport_pill_bg_${sport.id}"
            )
            val borderColor by animateColorAsState(
                targetValue = when {
                    isFocused -> sportAccentLight
                    isSelected -> sportAccent.copy(alpha = 0.85f)
                    else -> Color.White.copy(alpha = 0.13f)
                },
                label = "sport_pill_border_${sport.id}"
            )

            Row(
                modifier = Modifier
                    .testTag("sport_page_tab_${sport.id}")
                    .height(30.dp)
                    .clip(RoundedCornerShape(50))
                    .background(pillBg)
                    .border(
                        width = if (isFocused || isSelected) 1.35.dp else 0.9.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(50)
                    )
                    .onFocusChanged { state ->
                        isFocused = state.isFocused || state.hasFocus
                    }
                    .clickable { onSelectSport(sport) }
                    .padding(horizontal = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SportIconBadge(
                    sport = sport,
                    modifier = Modifier.size(14.dp)
                )

                Text(
                    text = sport.getLocalizedName(appLanguage),
                    color = if (isSelected || isFocused) Color.White else Color.White.copy(alpha = 0.76f),
                    fontSize = 11.sp,
                    fontWeight = if (isSelected || isFocused) FontWeight.Bold else FontWeight.Medium,
                    fontFamily = if (isArabicFont) CairoFontFamily else null,
                    style = NoPadTextStyle,
                    maxLines = 1,
                    softWrap = false
                )

                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(sportAccentLight)
                    )
                }
            }
        }
    }
}

/**
 * Custom crisp Canvas-drawn vector emblem for each sport type so every sport tab
 * and page header looks sharp at 4K TV resolution with zero external icon failures.
 */
@Composable
internal fun SportIconBadge(
    sport: SportType,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val r = size.minDimension / 2f
        val cx = size.width / 2f
        val cy = size.height / 2f
        val center = Offset(cx, cy)
        val strokeW = (r * 0.16f).coerceAtLeast(1.1f)

        when (sport) {
            SportType.FOOTBALL -> {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFF8FAFC), Color(0xFFCBD5E1)),
                        center = Offset(cx - r * 0.25f, cy - r * 0.25f),
                        radius = r * 1.3f
                    ),
                    radius = r,
                    center = center
                )
                val pent = Path()
                for (i in 0 until 5) {
                    val a = Math.toRadians((i * 72 - 90).toDouble())
                    val px = cx + (r * 0.36f * cos(a)).toFloat()
                    val py = cy + (r * 0.36f * sin(a)).toFloat()
                    if (i == 0) pent.moveTo(px, py) else pent.lineTo(px, py)
                }
                pent.close()
                drawPath(pent, Color(0xFF0F172A))
                for (i in 0 until 5) {
                    val a = Math.toRadians((i * 72 - 90).toDouble())
                    drawLine(
                        color = Color(0xFF0F172A),
                        start = Offset(cx + (r * 0.34f * cos(a)).toFloat(), cy + (r * 0.34f * sin(a)).toFloat()),
                        end = Offset(cx + (r * 0.85f * cos(a)).toFloat(), cy + (r * 0.85f * sin(a)).toFloat()),
                        strokeWidth = strokeW * 0.8f
                    )
                }
            }
            SportType.BASKETBALL -> {
                drawCircle(Color(0xFFF97316), radius = r, center = center)
                drawLine(Color(0xFF431407), Offset(cx - r, cy), Offset(cx + r, cy), strokeWidth = strokeW * 0.85f)
                drawLine(Color(0xFF431407), Offset(cx, cy - r), Offset(cx, cy + r), strokeWidth = strokeW * 0.85f)
                drawArc(
                    color = Color(0xFF431407),
                    startAngle = -60f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(cx - r * 1.15f, cy - r * 0.85f),
                    size = Size(r * 1.1f, r * 1.7f),
                    style = Stroke(width = strokeW * 0.8f)
                )
                drawArc(
                    color = Color(0xFF431407),
                    startAngle = 120f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(cx + r * 0.05f, cy - r * 0.85f),
                    size = Size(r * 1.1f, r * 1.7f),
                    style = Stroke(width = strokeW * 0.8f)
                )
            }
            SportType.TENNIS -> {
                drawCircle(Color(0xFFA3E635), radius = r, center = center)
                drawArc(
                    color = Color.White,
                    startAngle = -55f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(cx - r * 1.18f, cy - r * 0.78f),
                    size = Size(r * 1.12f, r * 1.56f),
                    style = Stroke(width = strokeW * 0.95f)
                )
                drawArc(
                    color = Color.White,
                    startAngle = 125f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(cx + r * 0.06f, cy - r * 0.78f),
                    size = Size(r * 1.12f, r * 1.56f),
                    style = Stroke(width = strokeW * 0.95f)
                )
            }
            SportType.HANDBALL -> {
                drawCircle(Color(0xFF06B6D4), radius = r, center = center)
                drawCircle(Color.White.copy(alpha = 0.85f), radius = r * 0.42f, center = center, style = Stroke(width = strokeW))
                drawLine(Color.White.copy(alpha = 0.85f), Offset(cx - r * 0.7f, cy - r * 0.4f), Offset(cx + r * 0.7f, cy + r * 0.4f), strokeWidth = strokeW * 0.8f)
                drawLine(Color.White.copy(alpha = 0.85f), Offset(cx - r * 0.7f, cy + r * 0.4f), Offset(cx + r * 0.7f, cy - r * 0.4f), strokeWidth = strokeW * 0.8f)
            }
            SportType.VOLLEYBALL -> {
                drawCircle(Color(0xFFFACC15), radius = r, center = center)
                drawArc(
                    color = Color(0xFF312E81),
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(cx - r * 0.8f, cy - r * 0.8f),
                    size = Size(r * 1.6f, r * 1.6f),
                    style = Stroke(width = strokeW)
                )
                drawLine(Color(0xFF312E81), Offset(cx - r * 0.85f, cy + r * 0.1f), Offset(cx + r * 0.85f, cy - r * 0.1f), strokeWidth = strokeW * 0.9f)
                drawLine(Color(0xFF312E81), Offset(cx, cy - r * 0.9f), Offset(cx, cy + r * 0.9f), strokeWidth = strokeW * 0.9f)
            }
            SportType.AMERICAN_FOOTBALL -> {
                drawOval(
                    color = Color(0xFFB45309),
                    topLeft = Offset(cx - r, cy - r * 0.65f),
                    size = Size(r * 2f, r * 1.3f)
                )
                drawLine(Color.White, Offset(cx - r * 0.48f, cy), Offset(cx + r * 0.48f, cy), strokeWidth = strokeW, cap = StrokeCap.Round)
                for (idx in -1..1) {
                    val lx = cx + idx * r * 0.24f
                    drawLine(Color.White, Offset(lx, cy - r * 0.22f), Offset(lx, cy + r * 0.22f), strokeWidth = strokeW * 0.85f, cap = StrokeCap.Round)
                }
            }
            SportType.ICE_HOCKEY -> {
                drawCircle(Color(0xFF0EA5E9).copy(alpha = 0.28f), radius = r, center = center)
                drawLine(Color(0xFFBAE6FD), Offset(cx - r * 0.72f, cy - r * 0.65f), Offset(cx + r * 0.62f, cy + r * 0.68f), strokeWidth = strokeW * 1.2f, cap = StrokeCap.Round)
                drawLine(Color(0xFFBAE6FD), Offset(cx + r * 0.72f, cy - r * 0.65f), Offset(cx - r * 0.62f, cy + r * 0.68f), strokeWidth = strokeW * 1.2f, cap = StrokeCap.Round)
                drawOval(Color(0xFF0F172A), topLeft = Offset(cx - r * 0.40f, cy + r * 0.28f), size = Size(r * 0.80f, r * 0.36f))
            }
            SportType.BASEBALL -> {
                drawCircle(Color(0xFFF8FAFC), radius = r, center = center)
                drawArc(
                    color = Color(0xFFE11D48),
                    startAngle = -55f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(cx - r * 1.15f, cy - r * 0.75f),
                    size = Size(r * 1.05f, r * 1.5f),
                    style = Stroke(width = strokeW * 0.9f)
                )
                drawArc(
                    color = Color(0xFFE11D48),
                    startAngle = 125f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(cx + r * 0.10f, cy - r * 0.75f),
                    size = Size(r * 1.05f, r * 1.5f),
                    style = Stroke(width = strokeW * 0.9f)
                )
            }
            SportType.RUGBY -> {
                drawOval(
                    color = Color(0xFF10B981),
                    topLeft = Offset(cx - r, cy - r * 0.68f),
                    size = Size(r * 2f, r * 1.36f)
                )
                drawLine(Color.White, Offset(cx - r * 0.75f, cy - r * 0.25f), Offset(cx - r * 0.75f, cy + r * 0.25f), strokeWidth = strokeW)
                drawLine(Color.White, Offset(cx + r * 0.75f, cy - r * 0.25f), Offset(cx + r * 0.75f, cy + r * 0.25f), strokeWidth = strokeW)
            }
        }
    }
}
