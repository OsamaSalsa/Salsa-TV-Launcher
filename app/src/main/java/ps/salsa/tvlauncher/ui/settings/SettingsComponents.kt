package ps.salsa.tvlauncher.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.ui.common.TvFocusableCard
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvAccentGoldRadiant
import ps.salsa.tvlauncher.ui.theme.TvTextPrimary
import ps.salsa.tvlauncher.ui.theme.TvTextSecondary

@Composable
fun SettingsGlassCard(
    modifier: Modifier = Modifier,
    highlightColor: Color = Color.White,
    highlightActive: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xFF0E1628).copy(alpha = 0.72f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            content = content
        )
    }
}

@Composable
fun SettingsCardHeader(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    iconTint: Color = TvAccentGold
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = TvTextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = TvTextSecondary,
                    fontSize = 12.5.sp
                )
            }
        }
    }
}

@Composable
fun SettingActionTile(
    icon: ImageVector,
    title: String,
    desc: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = TvAccentGold
) {
    TvFocusableCard(
        onClick = onClick,
        scaleUpRatio = 1.03f,
        elevation = 8.dp,
        shape = RoundedCornerShape(16.dp),
        useDefaultBorder = false,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
    ) { isFocused ->
        val bgColor by animateColorAsState(
            targetValue = if (isFocused) TvAccentGold else Color(0xFF121C30).copy(alpha = 0.88f),
            animationSpec = tween(140),
            label = "action_tile_bg"
        )

        Surface(
            color = bgColor,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
                width = 1.dp,
                color = if (isFocused) TvAccentGoldRadiant else Color.White.copy(alpha = 0.08f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 68.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isFocused) Color.Black.copy(alpha = 0.16f)
                            else accentColor.copy(alpha = 0.18f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isFocused) Color.Black else accentColor,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(13.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = if (isFocused) Color.Black else TvTextPrimary,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = desc,
                        color = if (isFocused) Color.Black.copy(alpha = 0.74f) else TvTextSecondary,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = if (isFocused) Color.Black else TvTextSecondary.copy(alpha = 0.65f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun SettingToggleTile(
    title: String,
    desc: String,
    isChecked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.CheckCircle,
    accentColor: Color = Color(0xFF10B981)
) {
    val activeLabel = stringResource(R.string.settings_seconds_enabled)
    val inactiveLabel = stringResource(R.string.settings_seconds_disabled)
    val currentStatus = if (isChecked) activeLabel else inactiveLabel

    TvFocusableCard(
        onClick = onToggle,
        scaleUpRatio = 1.02f,
        elevation = 8.dp,
        shape = RoundedCornerShape(16.dp),
        useDefaultBorder = false,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 70.dp)
    ) { isFocused ->
        val containerColor by animateColorAsState(
            targetValue = when {
                isFocused -> TvAccentGold
                isChecked -> Color(0xFF121D33).copy(alpha = 0.92f)
                else -> Color(0xFF0E1627).copy(alpha = 0.88f)
            },
            animationSpec = tween(140),
            label = "toggle_bg"
        )
        val iconBadgeBg = when {
            isFocused -> Color.Black.copy(alpha = 0.16f)
            isChecked -> accentColor.copy(alpha = 0.18f)
            else -> Color.White.copy(alpha = 0.06f)
        }
        val iconTint = when {
            isFocused -> Color.Black
            isChecked -> accentColor
            else -> TvTextSecondary
        }

        Surface(
            color = containerColor,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
                width = 1.dp,
                color = when {
                    isFocused -> TvAccentGoldRadiant
                    isChecked -> accentColor.copy(alpha = 0.35f)
                    else -> Color.White.copy(alpha = 0.08f)
                }
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 70.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(iconBadgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = if (isFocused) Color.Black else TvTextPrimary,
                        fontSize = 14.5.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = desc,
                        color = if (isFocused) Color.Black.copy(alpha = 0.76f) else TvTextSecondary,
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = currentStatus,
                        color = when {
                            isFocused -> Color.Black
                            isChecked -> accentColor
                            else -> TvTextSecondary
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Switch(
                        checked = isChecked,
                        onCheckedChange = null,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = if (isFocused) TvAccentGold else Color.White,
                            checkedTrackColor = if (isFocused) Color.Black else accentColor,
                            uncheckedThumbColor = if (isFocused) Color.Black else Color.White.copy(alpha = 0.75f),
                            uncheckedTrackColor = if (isFocused) Color.Black.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.14f),
                            uncheckedBorderColor = if (isFocused) Color.Black.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.25f)
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun DefaultLauncherManagementCard(
    isDefault: Boolean,
    onEnable: () -> Unit,
    onOpenAdbWizard: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    SettingsGlassCard(
        modifier = modifier,
        highlightColor = if (isDefault) Color(0xFF34D399) else TvAccentGold,
        highlightActive = isDefault
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isDefault) TvAccentGold.copy(alpha = 0.16f)
                            else Color(0xFF334155).copy(alpha = 0.5f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = null,
                        tint = if (isDefault) TvAccentGold else TvTextSecondary,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = stringResource(R.string.settings_default_launcher_card_title),
                        color = TvTextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.settings_default_launcher_status_desc),
                        color = TvTextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        if (isDefault) Color(0xFF065F46).copy(alpha = 0.78f)
                        else Color(0xFF475569).copy(alpha = 0.55f)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isDefault) Color(0xFF34D399) else Color(0xFF94A3B8))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isDefault) stringResource(R.string.settings_default_launcher_active)
                        else stringResource(R.string.settings_default_launcher_not_active),
                        color = if (isDefault) Color(0xFFD1FAE5) else TvTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (onOpenAdbWizard != null) {
            TvActionButton(
                text = stringResource(R.string.adb_home_wizard_open_btn),
                onClick = onOpenAdbWizard,
                icon = Icons.Default.Home,
                baseColor = TvAccentGold,
                focusedColor = TvAccentGold,
                fillWidth = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        TvActionButton(
            text = stringResource(R.string.settings_set_default_launcher),
            onClick = onEnable,
            icon = Icons.Default.CheckCircle,
            baseColor = if (isDefault) Color(0xFF0F766E).copy(alpha = 0.75f) else Color(0xFF1E293B),
            focusedColor = TvAccentGold,
            fillWidth = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.settings_set_default_launcher_desc),
            color = TvTextSecondary,
            fontSize = 12.sp,
            lineHeight = 16.sp
        )
    }
}

@Composable
fun FilePermissionManagementCard(
    hasPermission: Boolean,
    onGrant: () -> Unit,
    modifier: Modifier = Modifier
) {
    SettingsGlassCard(
        modifier = modifier,
        highlightColor = if (hasPermission) Color(0xFF10B981) else TvAccentGold,
        highlightActive = true
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (hasPermission) Color(0xFF10B981).copy(alpha = 0.16f)
                            else TvAccentGold.copy(alpha = 0.15f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Folder,
                        contentDescription = null,
                        tint = if (hasPermission) Color(0xFF10B981) else TvAccentGold,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = stringResource(R.string.settings_file_access_title),
                        color = TvTextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.settings_file_access_desc),
                        color = TvTextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        if (hasPermission) Color(0xFF065F46).copy(alpha = 0.78f)
                        else TvAccentGold.copy(alpha = 0.20f)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (hasPermission) stringResource(R.string.settings_file_access_granted)
                    else stringResource(R.string.settings_file_access_not_granted),
                    color = if (hasPermission) Color(0xFFD1FAE5) else TvAccentGold,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        TvActionButton(
            text = stringResource(
                if (hasPermission) R.string.settings_file_access_manage_btn
                else R.string.settings_file_access_btn
            ),
            onClick = onGrant,
            icon = Icons.Default.Folder,
            baseColor = if (hasPermission) Color(0xFF10B981).copy(alpha = 0.25f) else TvAccentGold,
            focusedColor = if (hasPermission) Color(0xFF10B981) else TvAccentGold,
            fillWidth = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_file_permission_btn")
        )
    }
}

@Composable
fun <T> TvSelectField(
    label: String,
    options: List<Pair<T, String>>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    accentColor: Color = TvAccentGold
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedIndex = options.indexOfFirst { it.first == selectedOption }.coerceAtLeast(0)
    val currentLabel = options.getOrNull(selectedIndex)?.second ?: ""

    TvFocusableCard(
        onClick = {
            if (options.isNotEmpty()) {
                expanded = true
            }
        },
        scaleUpRatio = 1.02f,
        elevation = 8.dp,
        shape = RoundedCornerShape(14.dp),
        useDefaultBorder = false,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
    ) { isFocused ->
        val containerColor by animateColorAsState(
            targetValue = if (isFocused) TvAccentGold else Color(0xFF131E34).copy(alpha = 0.90f),
            animationSpec = tween(140),
            label = "select_field_bg"
        )

        Surface(
            color = containerColor,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(
                width = 1.dp,
                color = if (isFocused) TvAccentGoldRadiant else Color.White.copy(alpha = 0.10f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (icon != null) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(
                                    if (isFocused) Color.Black.copy(alpha = 0.16f)
                                    else accentColor.copy(alpha = 0.18f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isFocused) Color.Black else accentColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = label,
                        color = if (isFocused) Color.Black else TvTextPrimary,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isFocused) Color.Black.copy(alpha = 0.16f)
                            else accentColor.copy(alpha = 0.16f)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = currentLabel,
                        color = if (isFocused) Color.Black else accentColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 260.dp)
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        tint = if (isFocused) Color.Black else accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }

    if (expanded) {
        val listState = rememberLazyListState()
        val selectedFocusRequester = remember { FocusRequester() }

        LaunchedEffect(expanded) {
            try {
                listState.scrollToItem(selectedIndex)
            } catch (_: Exception) {}
            delay(50L)
            try {
                selectedFocusRequester.requestFocus()
            } catch (_: Exception) {}
        }

        val dialogContext = LocalContext.current
        val dialogConfig = LocalConfiguration.current
        val dialogLayoutDirection = LocalLayoutDirection.current

        Dialog(
            onDismissRequest = { expanded = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            CompositionLocalProvider(
                LocalContext provides dialogContext,
                LocalConfiguration provides dialogConfig,
                LocalLayoutDirection provides dialogLayoutDirection
            ) {
                BackHandler { expanded = false }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.72f))
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = Color(0xFF0E1628),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.5.dp, TvAccentGold.copy(alpha = 0.42f)),
                    tonalElevation = 12.dp,
                    modifier = Modifier
                        .widthIn(min = 320.dp, max = 560.dp)
                        .fillMaxWidth()
                        .heightIn(max = 520.dp)
                        .testTag("tv_select_dialog")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(accentColor.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon ?: Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = accentColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = label,
                                    color = TvTextPrimary,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            val closeDesc = stringResource(R.string.action_cancel)
                            TvFocusableCard(
                                onClick = { expanded = false },
                                scaleUpRatio = 1.06f,
                                shape = CircleShape,
                                useDefaultBorder = false,
                                modifier = Modifier.size(48.dp)
                            ) { closeFocused ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(
                                            if (closeFocused) TvAccentGold
                                            else Color(0xFF1A253C)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = closeDesc,
                                        tint = if (closeFocused) Color.Black else TvTextPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.10f))
                        Spacer(modifier = Modifier.height(12.dp))

                        LazyColumn(
                            state = listState,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            itemsIndexed(
                                items = options,
                                key = { idx, (value, _) -> "${idx}_$value" },
                                contentType = { _, _ -> "select_option" }
                            ) { index, (value, displayText) ->
                                val isSelected = value == selectedOption
                                val itemFocusRequester = remember { FocusRequester() }
                                TvFocusableCard(
                                    onClick = {
                                        onOptionSelected(value)
                                        expanded = false
                                    },
                                    focusRequester = if (index == selectedIndex) selectedFocusRequester else itemFocusRequester,
                                    scaleUpRatio = 1.02f,
                                    shape = RoundedCornerShape(14.dp),
                                    useDefaultBorder = false,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 54.dp)
                                        .testTag("tv_select_option_$index")
                                ) { optFocused ->
                                    Surface(
                                        color = when {
                                            optFocused -> TvAccentGold
                                            isSelected -> accentColor.copy(alpha = 0.18f)
                                            else -> Color(0xFF141E33)
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(
                                            width = if (optFocused || isSelected) 1.5.dp else 1.dp,
                                            color = when {
                                                optFocused -> TvAccentGoldRadiant
                                                isSelected -> accentColor
                                                else -> Color.White.copy(alpha = 0.08f)
                                            }
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 54.dp)
                                                .padding(horizontal = 16.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = displayText,
                                                color = if (optFocused) Color.Black else TvTextPrimary,
                                                fontSize = 14.5.sp,
                                                fontWeight = if (isSelected || optFocused) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )

                                            if (isSelected) {
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .size(26.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (optFocused) Color.Black.copy(alpha = 0.16f)
                                                            else accentColor
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = null,
                                                        tint = if (optFocused) Color.Black else Color.Black,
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
    }
}

@Composable
fun TvActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    baseColor: Color = Color(0xFF18243D),
    focusedColor: Color = TvAccentGold,
    fillWidth: Boolean = false,
    focusRequester: FocusRequester? = null
) {
    TvFocusableCard(
        onClick = onClick,
        focusRequester = focusRequester ?: remember { FocusRequester() },
        scaleUpRatio = 1.04f,
        shape = RoundedCornerShape(12.dp),
        useDefaultBorder = false,
        modifier = modifier.height(46.dp)
    ) { isFocused ->
        val bgColor by animateColorAsState(
            targetValue = if (isFocused) focusedColor else baseColor,
            animationSpec = tween(140),
            label = "action_btn_bg"
        )
        val isBrightBg = bgColor.luminance() > 0.45f
        val contentColor = if (isBrightBg) Color.Black else Color.White

        Row(
            modifier = (if (fillWidth) Modifier.fillMaxSize() else Modifier.fillMaxHeight().wrapContentWidth())
                .clip(RoundedCornerShape(12.dp))
                .background(bgColor)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(7.dp))
            }
            Text(
                text = text,
                color = contentColor,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
