package ps.salsa.tvlauncher.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ps.salsa.tvlauncher.util.LocaleHelper
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.data.local.LauncherPreferences
import ps.salsa.tvlauncher.data.model.IptvChannel
import ps.salsa.tvlauncher.data.model.WebBookmark
import ps.salsa.tvlauncher.ui.common.BookmarkTileImage
import ps.salsa.tvlauncher.ui.common.TvFocusableCard
import ps.salsa.tvlauncher.ui.common.TvTextField
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvAccentRed
import ps.salsa.tvlauncher.ui.theme.TvTextPrimary
import ps.salsa.tvlauncher.ui.theme.TvTextSecondary

/**
 * Embedded inside the Kids Theme Settings card in ProfileEditorContent.
 * Lets parents directly add/manage IPTV Channels, Web Sites, and Web Games for this Kids profile.
 */
@Composable
internal fun KidsThemeContentSection(
    themeAccent: Color,
    selectedChannelsCount: Int,
    selectedWebCount: Int,
    selectedGamesCount: Int,
    summaryLabels: List<String>,
    onOpenChannelsPicker: () -> Unit,
    onOpenWebManager: () -> Unit,
    onOpenGamesManager: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(
            color = themeAccent.copy(alpha = 0.22f),
            thickness = 1.dp,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        Text(
            text = stringResource(R.string.profile_kids_theme_content_title),
            color = themeAccent,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KidsContentActionTile(
                label = stringResource(R.string.profile_kids_add_channels),
                count = selectedChannelsCount,
                icon = Icons.Default.LiveTv,
                accentColor = themeAccent,
                onClick = onOpenChannelsPicker,
                modifier = Modifier
                    .weight(1f)
                    .testTag("kids_add_channels_btn")
            )
            KidsContentActionTile(
                label = stringResource(R.string.profile_kids_add_web),
                count = selectedWebCount,
                icon = Icons.Default.Language,
                accentColor = themeAccent,
                onClick = onOpenWebManager,
                modifier = Modifier
                    .weight(1f)
                    .testTag("kids_add_web_btn")
            )
            KidsContentActionTile(
                label = stringResource(R.string.profile_kids_add_games),
                count = selectedGamesCount,
                icon = Icons.Default.SportsEsports,
                accentColor = themeAccent,
                onClick = onOpenGamesManager,
                modifier = Modifier
                    .weight(1f)
                    .testTag("kids_add_games_btn")
            )
        }

        if (summaryLabels.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            val displayed = remember(summaryLabels) { summaryLabels.take(8) }
            val overflow = (summaryLabels.size - displayed.size).coerceAtLeast(0)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(displayed, key = { it }) { label ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(themeAccent.copy(alpha = 0.16f))
                            .border(1.dp, themeAccent.copy(alpha = 0.32f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = label,
                            color = TvTextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (overflow > 0) {
                    item(key = "overflow_badge") {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.10f))
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "+$overflow",
                                color = TvTextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KidsContentActionTile(
    label: String,
    count: Int,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TvFocusableCard(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        scaleUpRatio = 1.04f,
        useDefaultBorder = false,
        elevation = 0.dp,
        modifier = modifier.height(52.dp)
    ) { isFocused ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    when {
                        isFocused -> TvAccentGold
                        count > 0 -> accentColor.copy(alpha = 0.22f)
                        else -> Color(0xFF141E33)
                    },
                    RoundedCornerShape(14.dp)
                )
                .border(
                    width = if (isFocused || count > 0) 1.5.dp else 1.dp,
                    color = when {
                        isFocused -> Color.White
                        count > 0 -> accentColor
                        else -> Color.White.copy(alpha = 0.14f)
                    },
                    shape = RoundedCornerShape(14.dp)
                )
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (isFocused) Color(0xFF090D1A) else accentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    color = if (isFocused) Color(0xFF090D1A) else TvTextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (isFocused) Color(0xFF090D1A).copy(alpha = 0.18f)
                        else accentColor.copy(alpha = 0.28f)
                    )
                    .padding(horizontal = 7.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = count.toString(),
                    color = if (isFocused) Color(0xFF090D1A) else Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

/**
 * Full-screen TV-friendly dialog to pick IPTV channels (or add a custom stream channel)
 * for a Kids profile directly from its Theme settings.
 */
@Composable
internal fun KidsChannelsPickerDialog(
    themeAccent: Color,
    allChannels: List<IptvChannel>,
    selectedKeys: List<String>,
    keyForChannel: (IptvChannel) -> String,
    onToggleChannel: (IptvChannel) -> Unit,
    onAddCustomChannel: (name: String, streamUrl: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf<String?>(null) }
    var customName by remember { mutableStateOf("") }
    var customUrl by remember { mutableStateOf("") }

    val selectedKeySet = remember(selectedKeys) { selectedKeys.toSet() }

    val sortedGroups = remember(allChannels) {
        val kidsKeywords = listOf("kid", "cartoon", "child", "anime", "disney", "nick", "mbc3", "spacetoon", "اطفال", "أطفال", "كرتون", "طفل")
        allChannels
            .map { it.groupTitle.ifBlank { "General" } }
            .distinct()
            .sortedWith(
                compareByDescending<String> { grp ->
                    val lower = grp.lowercase()
                    kidsKeywords.any { lower.contains(it) }
                }.thenBy { it.lowercase() }
            )
    }

    val filteredChannels = remember(allChannels, searchQuery, selectedGroup) {
        val groupFiltered = if (selectedGroup == null) {
            allChannels
        } else {
            allChannels.filter { it.groupTitle.ifBlank { "General" } == selectedGroup }
        }
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            groupFiltered
        } else {
            groupFiltered
                .mapNotNull { ch ->
                    val score = ps.salsa.tvlauncher.util.SmartSearchMatcher.scoreChannelMatch(ch, q)
                    if (score > 0) ch to score else null
                }
                .sortedByDescending { it.second }
                .map { it.first }
        }
    }

    val dialogConfig = LocalConfiguration.current
    val dialogLayoutDir = LocalLayoutDirection.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(
            LocalContext provides context,
            LocalConfiguration provides dialogConfig,
            LocalLayoutDirection provides dialogLayoutDir
        ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0A1020), Color(0xFF050812))
                    )
                )
                .padding(horizontal = 36.dp, vertical = 22.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(themeAccent.copy(alpha = 0.22f))
                                .border(1.5.dp, themeAccent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LiveTv,
                                contentDescription = null,
                                tint = themeAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.profile_kids_channels_picker_title),
                                color = TvTextPrimary,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "${selectedKeys.size} / ${allChannels.size}",
                                color = themeAccent,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    TvFocusableCard(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(50),
                        scaleUpRatio = 1.05f,
                        useDefaultBorder = false,
                        elevation = 0.dp,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("kids_channels_done_btn")
                    ) { isFocused ->
                        Row(
                            modifier = Modifier
                                .fillMaxHeight()
                                .background(
                                    if (isFocused) Color.White else themeAccent,
                                    RoundedCornerShape(50)
                                )
                                .padding(horizontal = 22.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color(0xFF090D1A),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.profile_kids_done_btn),
                                color = Color(0xFF090D1A),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Quick "+ Add Custom Channel" inline bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(1.dp, themeAccent.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TvTextField(
                        value = customName,
                        onValueChange = { customName = it },
                        placeholder = stringResource(R.string.profile_kids_channel_name_hint),
                        modifier = Modifier.weight(0.36f)
                    )
                    TvTextField(
                        value = customUrl,
                        onValueChange = { customUrl = it },
                        placeholder = stringResource(R.string.profile_kids_channel_url_hint),
                        modifier = Modifier.weight(0.46f)
                    )
                    TvFocusableCard(
                        onClick = {
                            val n = customName.trim()
                            val rawU = customUrl.trim()
                            if (n.isNotEmpty() && rawU.isNotEmpty()) {
                                val normalized = if (rawU.contains("://")) rawU else "https://$rawU"
                                onAddCustomChannel(n, normalized)
                                customName = ""
                                customUrl = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        scaleUpRatio = 1.04f,
                        useDefaultBorder = false,
                        elevation = 0.dp,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("kids_add_custom_channel_submit_btn")
                    ) { isFocused ->
                        Row(
                            modifier = Modifier
                                .fillMaxHeight()
                                .background(
                                    if (isFocused) TvAccentGold else themeAccent.copy(alpha = 0.28f),
                                    RoundedCornerShape(12.dp)
                                )
                                .border(
                                    width = if (isFocused) 2.dp else 1.dp,
                                    color = if (isFocused) Color.White else themeAccent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = if (isFocused) Color(0xFF090D1A) else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.profile_kids_add_channels),
                                color = if (isFocused) Color(0xFF090D1A) else Color.White,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search + Category Filter Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = TvTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    TvTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = stringResource(R.string.profile_kids_channels_search_hint),
                        modifier = Modifier.weight(1f)
                    )
                }

                if (sortedGroups.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        item(key = "grp_all") {
                            val isSelected = selectedGroup == null
                            TvFocusableCard(
                                onClick = { selectedGroup = null },
                                shape = RoundedCornerShape(50),
                                scaleUpRatio = 1.05f,
                                useDefaultBorder = false,
                                elevation = 0.dp,
                                modifier = Modifier.height(48.dp)
                            ) { isFocused ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .background(
                                            when {
                                                isFocused -> TvAccentGold
                                                isSelected -> themeAccent
                                                else -> Color(0xFF141E33)
                                            },
                                            RoundedCornerShape(50)
                                        )
                                        .padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${stringResource(R.string.universal_search_all)} (${allChannels.size})",
                                        color = if (isFocused || isSelected) Color(0xFF090D1A) else TvTextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        items(sortedGroups, key = { it }) { grp ->
                            val isSelected = selectedGroup == grp
                            TvFocusableCard(
                                onClick = { selectedGroup = grp },
                                shape = RoundedCornerShape(50),
                                scaleUpRatio = 1.05f,
                                useDefaultBorder = false,
                                elevation = 0.dp,
                                modifier = Modifier.height(48.dp)
                            ) { isFocused ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .background(
                                            when {
                                                isFocused -> TvAccentGold
                                                isSelected -> themeAccent
                                                else -> Color(0xFF141E33)
                                            },
                                            RoundedCornerShape(50)
                                        )
                                        .padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = grp,
                                        color = if (isFocused || isSelected) Color(0xFF090D1A) else TvTextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Channels List or Empty State
                if (filteredChannels.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.04f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LiveTv,
                                contentDescription = null,
                                tint = themeAccent.copy(alpha = 0.65f),
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = stringResource(R.string.profile_kids_channels_empty),
                                color = TvTextSecondary,
                                fontSize = 14.sp
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 12.dp)
                    ) {
                        items(filteredChannels, key = { "${it.id}_${it.streamUrl}" }) { channel ->
                            val key = keyForChannel(channel)
                            val isSelected = key in selectedKeySet
                            TvFocusableCard(
                                onClick = { onToggleChannel(channel) },
                                shape = RoundedCornerShape(14.dp),
                                scaleUpRatio = 1.02f,
                                useDefaultBorder = false,
                                elevation = 0.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(58.dp)
                                    .testTag("kids_channel_item_${channel.id}")
                            ) { isFocused ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            when {
                                                isFocused -> TvAccentGold
                                                isSelected -> themeAccent.copy(alpha = 0.22f)
                                                else -> Color(0xFF141E33)
                                            },
                                            RoundedCornerShape(14.dp)
                                        )
                                        .border(
                                            width = if (isFocused || isSelected) 1.5.dp else 1.dp,
                                            color = when {
                                                isFocused -> Color.White
                                                isSelected -> themeAccent
                                                else -> Color.White.copy(alpha = 0.10f)
                                            },
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color.Black.copy(alpha = 0.35f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (channel.logoUrl.isNotBlank()) {
                                            AsyncImage(
                                                model = remember(channel.logoUrl) {
                                                    ImageRequest.Builder(context)
                                                        .data(channel.logoUrl)
                                                        .size(100)
                                                        .precision(coil.size.Precision.INEXACT)
                                                        .crossfade(false)
                                                        .build()
                                                },
                                                contentDescription = channel.name,
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(4.dp)
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.LiveTv,
                                                contentDescription = null,
                                                tint = if (isFocused) Color(0xFF090D1A) else themeAccent,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = channel.name,
                                            color = if (isFocused) Color(0xFF090D1A) else TvTextPrimary,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = channel.groupTitle.ifBlank { "General" },
                                            color = if (isFocused) Color(0xFF090D1A).copy(alpha = 0.72f) else TvTextSecondary,
                                            fontSize = 11.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isSelected -> themeAccent
                                                    isFocused -> Color(0xFF090D1A).copy(alpha = 0.16f)
                                                    else -> Color.White.copy(alpha = 0.08f)
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = Color(0xFF090D1A),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        }
    }
}

/**
 * Full-screen TV-friendly dialog to toggle preset Web Sites / Web Games
 * and add/delete custom Web Sites / Web Games directly inside a Kids Profile's Theme settings.
 */
@Composable
internal fun KidsWebManagerDialog(
    isGamesMode: Boolean,
    themeAccent: Color,
    enabledPresetIds: Set<String>,
    customItems: List<WebBookmark>,
    onTogglePreset: (presetId: String) -> Unit,
    onAddCustom: (WebBookmark) -> Unit,
    onRemoveCustom: (bookmarkId: String) -> Unit,
    onDismiss: () -> Unit
) {
    var titleInput by remember { mutableStateOf("") }
    var urlInput by remember { mutableStateOf("") }

    val presets = remember(isGamesMode) {
        LauncherPreferences.PRESET_WEB_BOOKMARKS.filter { it.defaultIsGame == isGamesMode }
    }
    val activeCount = remember(presets, enabledPresetIds, customItems) {
        presets.count { it.id in enabledPresetIds } + customItems.size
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
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0A1020), Color(0xFF050812))
                    )
                )
                .padding(horizontal = 36.dp, vertical = 22.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(themeAccent.copy(alpha = 0.22f))
                                .border(1.5.dp, themeAccent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isGamesMode) Icons.Default.SportsEsports else Icons.Default.Language,
                                contentDescription = null,
                                tint = themeAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(
                                    if (isGamesMode) R.string.profile_kids_games_manager_title
                                    else R.string.profile_kids_web_manager_title
                                ),
                                color = TvTextPrimary,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = activeCount.toString(),
                                color = themeAccent,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    TvFocusableCard(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(50),
                        scaleUpRatio = 1.05f,
                        useDefaultBorder = false,
                        elevation = 0.dp,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("kids_web_manager_done_btn")
                    ) { isFocused ->
                        Row(
                            modifier = Modifier
                                .fillMaxHeight()
                                .background(
                                    if (isFocused) Color.White else themeAccent,
                                    RoundedCornerShape(50)
                                )
                                .padding(horizontal = 22.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color(0xFF090D1A),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.profile_kids_done_btn),
                                color = Color(0xFF090D1A),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Inline Add Custom Website / Web Game form
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(1.dp, themeAccent.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TvTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        placeholder = stringResource(
                            if (isGamesMode) R.string.profile_kids_game_name_hint
                            else R.string.settings_web_bookmark_name_hint
                        ),
                        modifier = Modifier.weight(0.35f)
                    )
                    TvTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        placeholder = stringResource(
                            if (isGamesMode) R.string.profile_kids_game_url_hint
                            else R.string.settings_web_bookmark_url_hint
                        ),
                        modifier = Modifier.weight(0.47f)
                    )
                    TvFocusableCard(
                        onClick = {
                            val rawUrl = urlInput.trim()
                            if (rawUrl.isNotEmpty()) {
                                val normalizedUrl = if (rawUrl.contains("://")) rawUrl else "https://$rawUrl"
                                val cleanTitle = titleInput.trim().ifBlank {
                                    normalizedUrl.removePrefix("https://").removePrefix("http://")
                                        .removePrefix("www.").substringBefore("/")
                                }
                                onAddCustom(
                                    WebBookmark(
                                        id = "custom_kids_${System.currentTimeMillis()}",
                                        title = cleanTitle,
                                        url = normalizedUrl,
                                        iconUrl = "",
                                        isEnabled = true,
                                        isPreset = false,
                                        defaultIsGame = isGamesMode
                                    )
                                )
                                titleInput = ""
                                urlInput = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        scaleUpRatio = 1.04f,
                        useDefaultBorder = false,
                        elevation = 0.dp,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("kids_web_add_custom_btn")
                    ) { isFocused ->
                        Row(
                            modifier = Modifier
                                .fillMaxHeight()
                                .background(
                                    if (isFocused) TvAccentGold else themeAccent.copy(alpha = 0.28f),
                                    RoundedCornerShape(12.dp)
                                )
                                .border(
                                    width = if (isFocused) 2.dp else 1.dp,
                                    color = if (isFocused) Color.White else themeAccent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = if (isFocused) Color(0xFF090D1A) else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(
                                    if (isGamesMode) R.string.profile_kids_add_games
                                    else R.string.profile_kids_add_web
                                ),
                                color = if (isFocused) Color(0xFF090D1A) else Color.White,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    // Preset Bookmarks
                    items(presets, key = { it.id }) { preset ->
                        val isActive = preset.id in enabledPresetIds
                        val currentLocaleLang = dialogConfig.locales.let { list ->
                            if (list.isEmpty) java.util.Locale.getDefault().language else list[0].language
                        }
                        val displayPresetTitle = ps.salsa.tvlauncher.util.AppDisplayLocalization
                            .resolveLocalizedBookmarkTitle(preset.id, preset.title, currentLocaleLang)
                        TvFocusableCard(
                            onClick = { onTogglePreset(preset.id) },
                            shape = RoundedCornerShape(16.dp),
                            scaleUpRatio = 1.02f,
                            useDefaultBorder = false,
                            elevation = 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .testTag("kids_web_preset_${preset.id}")
                        ) { isFocused ->
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        when {
                                            isFocused -> TvAccentGold
                                            isActive -> themeAccent.copy(alpha = 0.22f)
                                            else -> Color(0xFF141E33)
                                        },
                                        RoundedCornerShape(16.dp)
                                    )
                                    .border(
                                        width = if (isFocused || isActive) 1.5.dp else 1.dp,
                                        color = when {
                                            isFocused -> Color.White
                                            isActive -> themeAccent
                                            else -> Color.White.copy(alpha = 0.10f)
                                        },
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 68.dp, height = 42.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.Black.copy(alpha = 0.35f))
                                ) {
                                    if (preset.id == ps.salsa.tvlauncher.util.AppDisplayLocalization.BOOKMARK_ID_YOUTUBE) {
                                        ps.salsa.tvlauncher.ui.common.LocalizedYouTubeTileBanner(
                                            label = displayPresetTitle,
                                            compact = true,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        BookmarkTileImage(
                                            iconUrl = preset.iconUrl,
                                            contentDescription = displayPresetTitle,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = displayPresetTitle,
                                        color = if (isFocused) Color(0xFF090D1A) else TvTextPrimary,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = LocaleHelper.bidiIsolate(preset.url),
                                        color = if (isFocused) Color(0xFF090D1A).copy(alpha = 0.72f) else TvTextSecondary,
                                        fontSize = 11.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isActive -> themeAccent
                                                isFocused -> Color(0xFF090D1A).copy(alpha = 0.16f)
                                                else -> Color.White.copy(alpha = 0.08f)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isActive) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color(0xFF090D1A),
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Custom User-Added Bookmarks
                    items(customItems, key = { it.id }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(themeAccent.copy(alpha = 0.16f))
                                .border(1.dp, themeAccent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 68.dp, height = 42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.Black.copy(alpha = 0.35f)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (item.iconUrl.isNotBlank()) {
                                    BookmarkTileImage(
                                        iconUrl = item.iconUrl,
                                        contentDescription = item.title,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (isGamesMode) Icons.Default.SportsEsports else Icons.Default.Language,
                                        contentDescription = item.title,
                                        tint = themeAccent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    color = TvTextPrimary,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = LocaleHelper.bidiIsolate(item.url),
                                    color = TvTextSecondary,
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            TvFocusableCard(
                                onClick = { onRemoveCustom(item.id) },
                                shape = CircleShape,
                                scaleUpRatio = 1.1f,
                                useDefaultBorder = false,
                                elevation = 0.dp,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("kids_web_remove_${item.id}")
                            ) { isFocused ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            if (isFocused) TvAccentRed else TvAccentRed.copy(alpha = 0.18f),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = stringResource(R.string.profile_delete_btn),
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        }
    }
}
