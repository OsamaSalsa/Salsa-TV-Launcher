package ps.salsa.tvlauncher.ui.home

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ps.salsa.tvlauncher.util.FilePermissionHelper
import ps.salsa.tvlauncher.util.KidsDoubleTapToastPill
import ps.salsa.tvlauncher.util.KidsModeDoubleTapGuard
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.SalsaTvApp
import ps.salsa.tvlauncher.data.local.LauncherPreferences
import ps.salsa.tvlauncher.data.model.IptvChannel
import ps.salsa.tvlauncher.data.model.UserProfile
import ps.salsa.tvlauncher.data.model.WebBookmark
import ps.salsa.tvlauncher.ui.common.AuroraBackground
import ps.salsa.tvlauncher.ui.common.TvFocusableCard
import ps.salsa.tvlauncher.ui.common.TvTextField
import ps.salsa.tvlauncher.ui.common.rememberDeviceMediaPickerController
import ps.salsa.tvlauncher.ui.settings.TvSelectField
import ps.salsa.tvlauncher.ui.settings.kidsThemeSuggestedWallpapers
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvAccentRed
import ps.salsa.tvlauncher.ui.theme.TvTextPrimary
import ps.salsa.tvlauncher.ui.theme.TvTextSecondary
import ps.salsa.tvlauncher.ui.theme.resolveProfileAccentPalette
import java.io.File
import java.io.FileOutputStream

data class ProfileAvatarOption(
    val id: String,
    val icon: ImageVector
)

val PROFILE_AVATAR_OPTIONS = listOf(
    ProfileAvatarOption("person", Icons.Default.Person),
    ProfileAvatarOption("kids", Icons.Default.Face),
    ProfileAvatarOption("family", Icons.Default.Face),
    ProfileAvatarOption("home", Icons.Default.Home),
    ProfileAvatarOption("movie", Icons.Default.Movie),
    ProfileAvatarOption("gamepad", Icons.Default.SportsEsports),
    ProfileAvatarOption("tv", Icons.Default.SmartDisplay),
    ProfileAvatarOption("heart", Icons.Default.Favorite)
)

val PROFILE_COLOR_OPTIONS: List<Long> =
    ps.salsa.tvlauncher.ui.theme.PROFILE_ACCENT_PALETTES.map { it.idHex }

fun getProfileAvatarIcon(avatarId: String): ImageVector {
    return PROFILE_AVATAR_OPTIONS.firstOrNull { it.id == avatarId }?.icon
        ?: Icons.Default.Person
}

@Composable
fun getProfileDisplayName(profile: UserProfile): String {
    return if (profile.id == LauncherPreferences.DEFAULT_PROFILE_ID &&
        (profile.name.equals("Main", ignoreCase = true) || profile.name == "الرئيسي")
    ) {
        stringResource(R.string.profile_default_name)
    } else {
        profile.name
    }
}

@Composable
fun ProfileSwitcherDialog(
    onDismiss: () -> Unit,
    onProfileSwitched: ((UserProfile) -> Unit)? = null,
    preVerifiedProfileId: String? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val prefs = remember(context) {
        (context.applicationContext as? SalsaTvApp)?.preferences
            ?: LauncherPreferences(context)
    }

    val profiles by prefs.profilesFlow.collectAsStateWithLifecycle(
        initialValue = listOf(
            UserProfile(
                id = LauncherPreferences.DEFAULT_PROFILE_ID,
                name = "Main",
                avatarId = "person",
                accentColorHex = ps.salsa.tvlauncher.ui.theme.DEFAULT_GOLD_ACCENT_HEX
            )
        )
    )
    val activeProfile by prefs.activeProfileFlow.collectAsStateWithLifecycle(
        initialValue = profiles.first()
    )
    val masterAppLockPin by prefs.masterAppLockPinFlow.collectAsStateWithLifecycle(initialValue = "")

    var editingProfile by remember { mutableStateOf<UserProfile?>(null) }
    var isCreatingNew by remember { mutableStateOf(false) }
    var pendingPinTargetProfile by remember { mutableStateOf<UserProfile?>(null) }
    var pendingPinForEdit by remember { mutableStateOf(false) }
    var verifiedProfileIdsInSession by remember(preVerifiedProfileId) {
        mutableStateOf(
            if (!preVerifiedProfileId.isNullOrBlank()) setOf(preVerifiedProfileId) else emptySet()
        )
    }
    var lastKidsTapKeyAndTime by remember { mutableStateOf("" to 0L) }
    var kidsDoubleTapHintTick by remember { mutableIntStateOf(0) }
    var kidsDoubleTapHintVisible by remember { mutableStateOf(false) }

    LaunchedEffect(kidsDoubleTapHintTick) {
        if (kidsDoubleTapHintTick > 0) {
            kidsDoubleTapHintVisible = true
            delay(KidsModeDoubleTapGuard.HINT_DURATION_MS)
            kidsDoubleTapHintVisible = false
        }
    }

    fun runKidsProfileDoubleTapGuard(actionKey: String, onConfirmed: () -> Unit) {
        val requiresDoubleTap = activeProfile.isKidsProfile && activeProfile.id !in verifiedProfileIdsInSession
        if (!requiresDoubleTap) {
            onConfirmed()
            return
        }
        val eval = KidsModeDoubleTapGuard.evaluateTap(
            actionKey = actionKey,
            lastActionKey = lastKidsTapKeyAndTime.first,
            lastTapTimestampMs = lastKidsTapKeyAndTime.second,
            nowMs = System.currentTimeMillis()
        )
        lastKidsTapKeyAndTime = eval.lastActionKey to eval.lastTapTimestampMs
        if (eval.shouldProceed) {
            kidsDoubleTapHintVisible = false
            onConfirmed()
        } else {
            kidsDoubleTapHintTick++
        }
    }

    val firstFocusRequester = remember { FocusRequester() }

    LaunchedEffect(editingProfile, isCreatingNew, pendingPinTargetProfile) {
        if (editingProfile == null && !isCreatingNew && pendingPinTargetProfile == null) {
            delay(80)
            try {
                firstFocusRequester.requestFocus()
            } catch (_: Exception) {}
        }
    }

    val dialogContext = LocalContext.current
    val currentConfiguration = LocalConfiguration.current
    val currentLayoutDirection = LocalLayoutDirection.current
    val activeAccentColor = resolveProfileAccentPalette(activeProfile.accentColorHex).primary

    Dialog(
        onDismissRequest = {
            if (editingProfile != null || isCreatingNew) {
                editingProfile = null
                isCreatingNew = false
            } else {
                onDismiss()
            }
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        CompositionLocalProvider(
            LocalContext provides dialogContext,
            LocalConfiguration provides currentConfiguration,
            LocalLayoutDirection provides currentLayoutDirection
        ) {
            // Full-Screen Page Container across the entire TV display
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF070C1A),
                                Color(0xFF0B1328),
                                Color(0xFF050811)
                            )
                        )
                    )
            ) {
                // Subtle ambient glow tinted with active profile accent color
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    activeAccentColor.copy(alpha = 0.14f),
                                    Color.Transparent
                                ),
                                radius = 1200f
                            )
                        )
                )

                val existingToEdit = editingProfile
                if (isCreatingNew || existingToEdit != null) {
                    val isAdminEditingOtherProfile =
                        activeProfile.id == LauncherPreferences.DEFAULT_PROFILE_ID &&
                            existingToEdit != null &&
                            existingToEdit.id != LauncherPreferences.DEFAULT_PROFILE_ID
                    val isPinAlreadyVerified = existingToEdit != null &&
                        existingToEdit.id in verifiedProfileIdsInSession
                    ProfileEditorContent(
                        prefs = prefs,
                        existingProfile = existingToEdit,
                        masterPin = masterAppLockPin,
                        isAdminEditingOtherProfile = isAdminEditingOtherProfile,
                        isPinAlreadyVerified = isPinAlreadyVerified,
                        onCancel = {
                            editingProfile = null
                            isCreatingNew = false
                        },
                        onSaved = { savedProfile, switched ->
                            editingProfile = null
                            isCreatingNew = false
                            if (switched) {
                                onProfileSwitched?.invoke(savedProfile)
                                onDismiss()
                            }
                        },
                        onDeleted = {
                            editingProfile = null
                            isCreatingNew = false
                        }
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 44.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Full-Page Top Header Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.profiles_title),
                                    color = TvTextPrimary,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.profiles_subtitle),
                                    color = TvTextSecondary,
                                    fontSize = 14.5.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            TvFocusableCard(
                                onClick = onDismiss,
                                shape = CircleShape,
                                scaleUpRatio = 1.08f,
                                useDefaultBorder = false,
                                elevation = 0.dp,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("close_profiles_dialog_btn")
                            ) { isFocused ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            if (isFocused) TvAccentGold else Color.White.copy(alpha = 0.10f),
                                            CircleShape
                                        )
                                        .border(
                                            width = if (isFocused) 2.5.dp else 1.dp,
                                            color = if (isFocused) Color.White else Color.White.copy(alpha = 0.16f),
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = stringResource(R.string.action_cancel),
                                        tint = if (isFocused) Color(0xFF090D1A) else TvTextPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }

                        // Centered Full-Page Profile Carousel
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(24.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                items(profiles, key = { it.id }) { profile ->
                                    val isCurrent = profile.id == activeProfile.id
                                    val isMainAdmin = profile.id == LauncherPreferences.DEFAULT_PROFILE_ID
                                    val isActiveMainAdmin = activeProfile.id == LauncherPreferences.DEFAULT_PROFILE_ID
                                    val accentColor = resolveProfileAccentPalette(profile.accentColorHex).primary
                                    val displayName = getProfileDisplayName(profile)

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.width(196.dp)
                                    ) {
                                        TvFocusableCard(
                                            onClick = {
                                                val alreadyVerified = profile.id in verifiedProfileIdsInSession
                                                if (isCurrent) {
                                                    if (profile.pin.isNotEmpty() && !alreadyVerified) {
                                                        runKidsProfileDoubleTapGuard("edit_${profile.id}") {
                                                            pendingPinTargetProfile = profile
                                                            pendingPinForEdit = true
                                                        }
                                                    } else {
                                                        runKidsProfileDoubleTapGuard("edit_${profile.id}") {
                                                            editingProfile = profile
                                                        }
                                                    }
                                                } else {
                                                    runKidsProfileDoubleTapGuard("switch_${profile.id}") {
                                                        if (profile.pin.isNotEmpty() && profile.requirePinEntryOnSwitch && !alreadyVerified) {
                                                            pendingPinTargetProfile = profile
                                                            pendingPinForEdit = false
                                                        } else {
                                                            coroutineScope.launch {
                                                                prefs.switchProfile(profile.id)
                                                                onProfileSwitched?.invoke(profile)
                                                                onDismiss()
                                                            }
                                                        }
                                                    }
                                                }
                                            },
                                            focusRequester = if (isCurrent) firstFocusRequester else remember { FocusRequester() },
                                            shape = RoundedCornerShape(26.dp),
                                            scaleUpRatio = 1.07f,
                                            useDefaultBorder = false,
                                            elevation = 0.dp,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("profile_card_${profile.id}")
                                        ) { isFocused ->
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(
                                                        color = when {
                                                            isFocused -> accentColor.copy(alpha = 0.28f)
                                                            isCurrent -> accentColor.copy(alpha = 0.16f)
                                                            else -> Color.White.copy(alpha = 0.06f)
                                                        },
                                                        shape = RoundedCornerShape(26.dp)
                                                    )
                                                    .border(
                                                        width = when {
                                                            isFocused -> 3.dp
                                                            isCurrent -> 1.5.dp
                                                            else -> 1.dp
                                                        },
                                                        color = when {
                                                            isFocused -> accentColor
                                                            isCurrent -> accentColor.copy(alpha = 0.55f)
                                                            else -> Color.White.copy(alpha = 0.10f)
                                                        },
                                                        shape = RoundedCornerShape(26.dp)
                                                    )
                                                    .padding(horizontal = 16.dp, vertical = 24.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Box(
                                                    modifier = Modifier.size(88.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(82.dp)
                                                            .background(
                                                                color = if (isFocused) accentColor else accentColor.copy(alpha = 0.26f),
                                                                shape = CircleShape
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = getProfileAvatarIcon(profile.avatarId),
                                                            contentDescription = displayName,
                                                            tint = if (isFocused) Color(0xFF090D1A) else accentColor,
                                                            modifier = Modifier.size(40.dp)
                                                        )
                                                    }

                                                    if (profile.pin.isNotEmpty()) {
                                                        Box(
                                                            modifier = Modifier
                                                                .align(Alignment.BottomEnd)
                                                                .size(28.dp)
                                                                .background(Color(0xFF090D1A), CircleShape)
                                                                .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Lock,
                                                                contentDescription = null,
                                                                tint = if (profile.requirePinEntryOnSwitch) TvAccentGold else accentColor,
                                                                modifier = Modifier.size(15.dp)
                                                            )
                                                        }
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(14.dp))

                                                Text(
                                                    text = displayName,
                                                    color = TvTextPrimary,
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )

                                                Spacer(modifier = Modifier.height(8.dp))

                                                val badgeText = when {
                                                    isMainAdmin && isCurrent -> "${stringResource(R.string.profile_active_badge)} • ${stringResource(R.string.profile_admin_badge)}"
                                                    isMainAdmin -> stringResource(R.string.profile_admin_badge)
                                                    profile.isKidsProfile && isCurrent -> "${stringResource(R.string.profile_active_badge)} • ${stringResource(R.string.profile_type_kids)}"
                                                    profile.isKidsProfile -> stringResource(R.string.profile_type_kids)
                                                    isCurrent -> stringResource(R.string.profile_active_badge)
                                                    else -> stringResource(R.string.profile_type_standard)
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(50))
                                                        .background(
                                                            if (isCurrent || isMainAdmin || profile.isKidsProfile) accentColor.copy(alpha = 0.25f)
                                                            else Color.White.copy(alpha = 0.08f)
                                                        )
                                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = badgeText,
                                                        color = if (isCurrent || isMainAdmin || profile.isKidsProfile) accentColor else TvTextSecondary,
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))

                                        // Quick Edit Profile & Personalization Button
                                        TvFocusableCard(
                                            onClick = {
                                                val alreadyVerified = profile.id in verifiedProfileIdsInSession
                                                runKidsProfileDoubleTapGuard("edit_btn_${profile.id}") {
                                                    if (alreadyVerified || (isActiveMainAdmin && !isMainAdmin && masterAppLockPin.isEmpty())) {
                                                        editingProfile = profile
                                                    } else if (profile.pin.isNotEmpty()) {
                                                        pendingPinTargetProfile = profile
                                                        pendingPinForEdit = true
                                                    } else {
                                                        editingProfile = profile
                                                    }
                                                }
                                            },
                                            shape = RoundedCornerShape(50),
                                            scaleUpRatio = 1.05f,
                                            useDefaultBorder = false,
                                            elevation = 0.dp,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("edit_profile_btn_${profile.id}")
                                        ) { isFocused ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        if (isFocused) TvAccentGold else Color.White.copy(alpha = 0.08f),
                                                        RoundedCornerShape(50)
                                                    )
                                                    .border(
                                                        width = if (isFocused) 2.dp else 1.dp,
                                                        color = if (isFocused) Color.White else Color.White.copy(alpha = 0.12f),
                                                        shape = RoundedCornerShape(50)
                                                    )
                                                    .padding(horizontal = 14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Edit,
                                                    contentDescription = null,
                                                    tint = if (isFocused) Color(0xFF090D1A) else TvTextSecondary,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = stringResource(R.string.profile_edit_btn),
                                                    color = if (isFocused) Color(0xFF090D1A) else TvTextSecondary,
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }

                                // "+ Add User" Full-Size Card
                                item(key = "add_new_profile_card") {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.width(196.dp)
                                    ) {
                                        TvFocusableCard(
                                            onClick = {
                                                runKidsProfileDoubleTapGuard("add_profile") {
                                                    isCreatingNew = true
                                                }
                                            },
                                            shape = RoundedCornerShape(26.dp),
                                            scaleUpRatio = 1.07f,
                                            useDefaultBorder = false,
                                            elevation = 0.dp,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("add_new_profile_btn")
                                        ) { isFocused ->
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(
                                                        if (isFocused) TvAccentGold.copy(alpha = 0.22f)
                                                        else Color.White.copy(alpha = 0.06f),
                                                        RoundedCornerShape(26.dp)
                                                    )
                                                    .border(
                                                        width = if (isFocused) 3.dp else 1.dp,
                                                        color = if (isFocused) TvAccentGold else Color.White.copy(alpha = 0.12f),
                                                        shape = RoundedCornerShape(26.dp)
                                                    )
                                                    .padding(horizontal = 16.dp, vertical = 24.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(82.dp)
                                                        .background(
                                                            if (isFocused) TvAccentGold else Color.White.copy(alpha = 0.12f),
                                                            CircleShape
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Add,
                                                        contentDescription = stringResource(R.string.profile_add_new),
                                                        tint = if (isFocused) Color(0xFF090D1A) else TvAccentGold,
                                                        modifier = Modifier.size(38.dp)
                                                    )
                                                }

                                                Spacer(modifier = Modifier.height(14.dp))

                                                Text(
                                                    text = stringResource(R.string.profile_add_new),
                                                    color = if (isFocused) TvAccentGold else TvTextPrimary,
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )

                                                Spacer(modifier = Modifier.height(8.dp))

                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(50))
                                                        .background(Color.White.copy(alpha = 0.10f))
                                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = "+",
                                                        color = TvAccentGold,
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(60.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // PIN Verification Modal when switching into or editing a PIN-protected profile
                pendingPinTargetProfile?.let { targetProfile ->
                    val targetDisplayName = getProfileDisplayName(targetProfile)
                    AppLockPinDialog(
                        title = targetDisplayName,
                        subtitle = stringResource(R.string.profile_switch_pin_subtitle, targetDisplayName),
                        expectedPin = targetProfile.pin,
                        masterPin = masterAppLockPin,
                        onPinVerified = {
                            val target = targetProfile
                            val forEdit = pendingPinForEdit
                            verifiedProfileIdsInSession = verifiedProfileIdsInSession + target.id
                            pendingPinTargetProfile = null
                            pendingPinForEdit = false
                            if (forEdit) {
                                editingProfile = target
                            } else {
                                coroutineScope.launch {
                                    prefs.switchProfile(target.id)
                                    onProfileSwitched?.invoke(target)
                                    onDismiss()
                                }
                            }
                        },
                        onDismiss = {
                            pendingPinTargetProfile = null
                            pendingPinForEdit = false
                        }
                    )
                }

                KidsDoubleTapToastPill(
                    visible = kidsDoubleTapHintVisible && activeProfile.isKidsProfile,
                    message = stringResource(R.string.kids_mode_double_tap_hint),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 32.dp, vertical = 24.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileEditorContent(
    prefs: LauncherPreferences,
    existingProfile: UserProfile?,
    masterPin: String,
    isAdminEditingOtherProfile: Boolean,
    isPinAlreadyVerified: Boolean = false,
    onCancel: () -> Unit,
    onSaved: (UserProfile, Boolean) -> Unit,
    onDeleted: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val isNew = existingProfile == null
    val isMainProfile = existingProfile?.id == LauncherPreferences.DEFAULT_PROFILE_ID
    val profileKeyId = existingProfile?.id ?: "new_profile"
    val initialName = if (existingProfile != null) {
        getProfileDisplayName(existingProfile)
    } else {
        ""
    }

    var nameInput by remember(profileKeyId) { mutableStateOf(initialName) }
    var selectedAvatarId by remember(profileKeyId) {
        val existingId = existingProfile?.avatarId
        mutableStateOf(
            if (existingId != null && PROFILE_AVATAR_OPTIONS.any { it.id == existingId }) existingId else "person"
        )
    }
    var selectedColorHex by remember(profileKeyId) {
        val initialHex = existingProfile?.let {
            resolveProfileAccentPalette(it.accentColorHex).idHex
        } ?: PROFILE_COLOR_OPTIONS.getOrElse(1) { ps.salsa.tvlauncher.ui.theme.DEFAULT_GOLD_ACCENT_HEX }
        mutableLongStateOf(initialHex)
    }
    var isKidsProfile by remember(profileKeyId) {
        mutableStateOf(existingProfile?.isKidsProfile ?: false)
    }
    var selectedKidsThemeId by remember(profileKeyId) {
        mutableStateOf(KidsThemeId.fromId(existingProfile?.kidsThemeId).id)
    }
    // In Kids Mode, each theme has its own dedicated accent color; Standard/Main use the manual swatch.
    val effectiveAccentColorHex = if (!isMainProfile && isKidsProfile) {
        KidsThemeId.fromId(selectedKidsThemeId).previewColorHex
    } else {
        selectedColorHex
    }
    val selectedAccentColor = resolveProfileAccentPalette(effectiveAccentColorHex).primary
    var kidsSoundsEnabled by remember(profileKeyId) {
        mutableStateOf(existingProfile?.kidsSoundsEnabled ?: true)
    }
    var customKidsWallpaperUri by remember(profileKeyId) {
        mutableStateOf(existingProfile?.kidsWallpaperUri ?: "")
    }

    // Repositories for Kids Theme Content (Channels, Web Sites, Web Games)
    val salsaApp = remember(context) { context.applicationContext as? SalsaTvApp }
    val iptvRepository = salsaApp?.iptvRepository
    val appRepository = salsaApp?.appRepository
    var pendingCustomChannels by remember(profileKeyId) { mutableStateOf<List<IptvChannel>>(emptyList()) }
    val scopedSelectableChannels by remember(iptvRepository, existingProfile?.id) {
        when {
            iptvRepository == null -> flowOf(emptyList())
            existingProfile != null -> iptvRepository.selectableChannelsForProfileFlow(existingProfile.id)
            else -> iptvRepository.sharedSelectableChannelsFlow
        }
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    val allSelectableChannels = remember(scopedSelectableChannels, pendingCustomChannels, existingProfile) {
        if (existingProfile != null || pendingCustomChannels.isEmpty()) {
            scopedSelectableChannels
        } else {
            val seen = LinkedHashSet<String>()
            val merged = ArrayList<IptvChannel>(pendingCustomChannels.size + scopedSelectableChannels.size)
            for (ch in pendingCustomChannels + scopedSelectableChannels) {
                val key = iptvRepository?.channelKey(ch) ?: ch.streamUrl
                if (seen.add(key)) merged.add(ch)
            }
            merged
        }
    }

    val profileIdForScopedPrefs = existingProfile?.id ?: LauncherPreferences.DEFAULT_PROFILE_ID
    val savedKidsChannelKeys by remember(prefs, profileIdForScopedPrefs) {
        prefs.getProfileFavoriteChannelKeysForProfileFlow(profileIdForScopedPrefs)
    }.collectAsStateWithLifecycle(initialValue = null)
    val savedKidsWebConfig by remember(prefs, profileIdForScopedPrefs) {
        prefs.getProfileWebContentConfigFlow(profileIdForScopedPrefs)
    }.collectAsStateWithLifecycle(initialValue = LauncherPreferences.ProfileWebContentConfig())

    var kidsChannelsModified by remember(profileKeyId) { mutableStateOf(false) }
    var selectedKidsChannelKeys by remember(profileKeyId) { mutableStateOf<List<String>>(emptyList()) }
    LaunchedEffect(profileKeyId, savedKidsChannelKeys) {
        if (!isNew && !kidsChannelsModified && savedKidsChannelKeys != null) {
            selectedKidsChannelKeys = savedKidsChannelKeys ?: emptyList()
        }
    }

    var kidsWebModified by remember(profileKeyId) { mutableStateOf(false) }
    var kidsEnabledPresetIds by remember(profileKeyId) {
        mutableStateOf(
            LauncherPreferences.PRESET_WEB_BOOKMARKS
                .filter { it.defaultEnabled }
                .map { it.id }
                .toSet()
        )
    }
    var kidsCustomWebSites by remember(profileKeyId) { mutableStateOf<List<WebBookmark>>(emptyList()) }
    var kidsCustomWebGames by remember(profileKeyId) { mutableStateOf<List<WebBookmark>>(emptyList()) }
    LaunchedEffect(profileKeyId, savedKidsWebConfig) {
        if (!isNew && !kidsWebModified) {
            kidsEnabledPresetIds = savedKidsWebConfig.enabledPresetIds
            kidsCustomWebSites = savedKidsWebConfig.customWebSites
            kidsCustomWebGames = savedKidsWebConfig.customWebGames
        }
    }

    var showKidsChannelsPicker by remember { mutableStateOf(false) }
    var showKidsWebPicker by remember { mutableStateOf(false) }
    var showKidsGamesPicker by remember { mutableStateOf(false) }

    // Per-profile Language preference (editable directly inside Kids Mode Settings)
    val savedProfileLanguage by remember(prefs, profileIdForScopedPrefs) {
        prefs.getLanguageForProfileFlow(profileIdForScopedPrefs)
    }.collectAsStateWithLifecycle(initialValue = null)
    var kidsLanguageModified by remember(profileKeyId) { mutableStateOf(false) }
    var selectedKidsLanguage by remember(profileKeyId) {
        mutableStateOf(if (isNew) prefs.getCachedLanguage() else "system")
    }
    LaunchedEffect(profileKeyId, savedProfileLanguage) {
        if (!isNew && !kidsLanguageModified && savedProfileLanguage != null) {
            selectedKidsLanguage = savedProfileLanguage ?: "system"
        }
    }

    // Read-only Standard Profile Wallpaper preview (Standard profiles change wallpaper exclusively in Live Settings)
    val savedStdWpMode by prefs.getWallpaperModeForProfileFlow(profileIdForScopedPrefs)
        .collectAsStateWithLifecycle(initialValue = "animated_aurora")
    val savedStdWpUrl by prefs.getCustomWallpaperUrlForProfileFlow(profileIdForScopedPrefs)
        .collectAsStateWithLifecycle(initialValue = "")

    // Zero-permission Photo Picker for selecting a custom wallpaper inside Kids Theme Settings
    val tempFileId = remember(profileKeyId) {
        existingProfile?.id ?: "prof_${System.currentTimeMillis().toString(36)}"
    }
    val deviceMediaPicker = rememberDeviceMediaPickerController()
    val kidsPhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                customKidsWallpaperUri = FilePermissionHelper.copyPickedImageToAppStorage(
                    context = context,
                    uri = uri,
                    destFileName = "kids_wp_${tempFileId}.jpg"
                )
            }
        }
    }
    val kidsFallbackImagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                customKidsWallpaperUri = FilePermissionHelper.copyPickedImageToAppStorage(
                    context = context,
                    uri = uri,
                    destFileName = "kids_wp_${tempFileId}.jpg"
                )
            }
        }
    }

    var pinInput by remember(profileKeyId) {
        mutableStateOf(existingProfile?.pin ?: "")
    }
    var requirePinEntryOnSwitch by remember(profileKeyId) {
        mutableStateOf(existingProfile?.requirePinEntryOnSwitch ?: false)
    }
    var copyCurrentSettings by remember(profileKeyId) { mutableStateOf(true) }
    val fallbackUserName = stringResource(R.string.profile_fallback_user)

    val existingHidden by prefs.getHiddenSectionsForProfileFlow(profileIdForScopedPrefs)
        .collectAsStateWithLifecycle(initialValue = emptySet())
    val existingLocked by prefs.getLockedSectionsForProfileFlow(profileIdForScopedPrefs)
        .collectAsStateWithLifecycle(initialValue = emptySet())

    var hiddenSections by remember(profileKeyId, existingHidden) {
        mutableStateOf(if (isNew) emptySet() else existingHidden)
    }
    var lockedSections by remember(profileKeyId, existingLocked) {
        mutableStateOf(if (isNew) emptySet() else existingLocked)
    }

    // Dialog states for double-entry PIN setup / change / removal inside ProfileEditor
    var showPinSetupDialog by remember { mutableStateOf(false) }
    var isPinRemovalMode by remember { mutableStateOf(false) }
    var pendingSectionToLockAfterPinSetup by remember { mutableStateOf<String?>(null) }
    var pendingEnableEntryLockAfterPinSetup by remember { mutableStateOf(false) }
    var pendingSaveAfterPinSetup by remember { mutableStateOf(false) }

    val saveBtnFocusRequester = remember { FocusRequester() }

    fun performProfileSave(rawPin: String) {
        val finalName = nameInput.trim().ifBlank { fallbackUserName }
        val cleanPin = ps.salsa.tvlauncher.data.local.PinSecurity.sanitizePinOrHash(rawPin)
        val effectiveKids = !isMainProfile && isKidsProfile
        val effectiveAccent = if (effectiveKids) {
            KidsThemeId.fromId(selectedKidsThemeId).previewColorHex
        } else {
            selectedColorHex
        }
        val effectiveEntryLock = cleanPin.isNotEmpty() && requirePinEntryOnSwitch
        val effectiveLockedSections = if (cleanPin.isNotEmpty()) lockedSections else emptySet()
        // Auto-unhide IPTV / Web / Games sections if parent explicitly added items in Kids Theme Content
        val finalHiddenSections = buildSet {
            addAll(hiddenSections)
            if (effectiveKids) {
                if (kidsChannelsModified && selectedKidsChannelKeys.isNotEmpty()) remove("iptv")
                val hasWeb = LauncherPreferences.PRESET_WEB_BOOKMARKS.any { !it.defaultIsGame && it.id in kidsEnabledPresetIds } ||
                    kidsCustomWebSites.isNotEmpty()
                val hasGames = LauncherPreferences.PRESET_WEB_BOOKMARKS.any { it.defaultIsGame && it.id in kidsEnabledPresetIds } ||
                    kidsCustomWebGames.isNotEmpty()
                if (kidsWebModified && hasWeb) remove("web")
                if (kidsWebModified && hasGames) remove("games")
            }
        }
        coroutineScope.launch {
            if (existingProfile == null) {
                val created = prefs.createProfile(
                    name = finalName,
                    avatarId = selectedAvatarId,
                    accentColorHex = effectiveAccent,
                    pin = cleanPin,
                    isKidsProfile = effectiveKids,
                    kidsThemeId = selectedKidsThemeId,
                    kidsSoundsEnabled = kidsSoundsEnabled,
                    kidsWallpaperUri = if (effectiveKids) customKidsWallpaperUri else "",
                    requirePinEntryOnSwitch = effectiveEntryLock,
                    copyCurrentSettings = copyCurrentSettings,
                    hiddenSections = finalHiddenSections,
                    lockedSections = effectiveLockedSections,
                    switchToNewProfile = true
                )
                if (effectiveKids) {
                    if (kidsLanguageModified || selectedKidsLanguage.isNotBlank()) {
                        prefs.setLanguageForProfile(created.id, selectedKidsLanguage)
                    }
                    pendingCustomChannels.forEach { customCh ->
                        prefs.addCustomProfileChannelForProfile(
                            profileId = created.id,
                            name = customCh.name,
                            streamUrl = customCh.streamUrl,
                            groupTitle = customCh.groupTitle
                        )
                    }
                    prefs.setProfileFavoriteChannelKeysForProfile(created.id, selectedKidsChannelKeys)
                    if (kidsWebModified) {
                        prefs.saveProfileWebContentConfig(
                            profileId = created.id,
                            enabledPresetIds = kidsEnabledPresetIds,
                            customWebSites = kidsCustomWebSites,
                            customWebGames = kidsCustomWebGames
                        )
                        (kidsCustomWebSites + kidsCustomWebGames)
                            .filter { it.iconUrl.isBlank() }
                            .forEach { bm -> appRepository?.resolveBookmarkIconAsync(bm.id, bm.url) }
                    }
                }
                onSaved(created, true)
            } else {
                val updated = existingProfile.copy(
                    name = finalName,
                    avatarId = selectedAvatarId,
                    accentColorHex = effectiveAccent,
                    pin = cleanPin,
                    isKidsProfile = effectiveKids,
                    requirePinEntryOnSwitch = effectiveEntryLock,
                    kidsThemeId = selectedKidsThemeId,
                    kidsSoundsEnabled = kidsSoundsEnabled,
                    kidsWallpaperUri = if (effectiveKids) customKidsWallpaperUri else ""
                )
                prefs.updateProfile(
                    updated = updated,
                    hiddenSections = finalHiddenSections,
                    lockedSections = effectiveLockedSections
                )
                if (effectiveKids) {
                    if (kidsLanguageModified) {
                        prefs.setLanguageForProfile(updated.id, selectedKidsLanguage)
                    }
                    if (kidsChannelsModified) {
                        prefs.setProfileFavoriteChannelKeysForProfile(updated.id, selectedKidsChannelKeys)
                    }
                    if (kidsWebModified) {
                        prefs.saveProfileWebContentConfig(
                            profileId = updated.id,
                            enabledPresetIds = kidsEnabledPresetIds,
                            customWebSites = kidsCustomWebSites,
                            customWebGames = kidsCustomWebGames
                        )
                        (kidsCustomWebSites + kidsCustomWebGames)
                            .filter { it.iconUrl.isBlank() }
                            .forEach { bm -> appRepository?.resolveBookmarkIconAsync(bm.id, bm.url) }
                    }
                }
                onSaved(updated, false)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 44.dp, vertical = 24.dp)
    ) {
        // Full-Screen Editor Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TvFocusableCard(
                    onClick = onCancel,
                    shape = CircleShape,
                    scaleUpRatio = 1.08f,
                    useDefaultBorder = false,
                    elevation = 0.dp,
                    modifier = Modifier.size(48.dp)
                ) { isFocused ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                if (isFocused) TvAccentGold else Color.White.copy(alpha = 0.10f),
                                CircleShape
                            )
                            .border(
                                width = if (isFocused) 2.5.dp else 1.dp,
                                color = if (isFocused) Color.White else Color.White.copy(alpha = 0.14f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_cancel),
                            tint = if (isFocused) Color(0xFF090D1A) else TvTextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = stringResource(if (isNew) R.string.profile_create_title else R.string.profile_edit_title),
                    color = TvTextPrimary,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            // Action Buttons (Delete + Save)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (existingProfile != null && existingProfile.id != LauncherPreferences.DEFAULT_PROFILE_ID) {
                    TvFocusableCard(
                        onClick = {
                            coroutineScope.launch {
                                prefs.deleteProfile(existingProfile.id)
                                onDeleted()
                            }
                        },
                        shape = RoundedCornerShape(50),
                        scaleUpRatio = 1.04f,
                        useDefaultBorder = false,
                        elevation = 0.dp,
                        modifier = Modifier.height(48.dp)
                    ) { isFocused ->
                        Row(
                            modifier = Modifier
                                .fillMaxHeight()
                                .background(
                                    if (isFocused) TvAccentRed else TvAccentRed.copy(alpha = 0.22f),
                                    RoundedCornerShape(50)
                                )
                                .border(
                                    width = if (isFocused) 2.dp else 1.dp,
                                    color = if (isFocused) Color.White else TvAccentRed.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(50)
                                )
                                .padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.profile_delete_btn),
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                TvFocusableCard(
                    onClick = {
                        val cleanPin = ps.salsa.tvlauncher.data.local.PinSecurity.sanitizePinOrHash(pinInput)
                        if (!isMainProfile && isKidsProfile && cleanPin.isEmpty()) {
                            pendingSaveAfterPinSetup = true
                            pendingSectionToLockAfterPinSetup = null
                            pendingEnableEntryLockAfterPinSetup = false
                            isPinRemovalMode = false
                            showPinSetupDialog = true
                        } else {
                            performProfileSave(cleanPin)
                        }
                    },
                    focusRequester = saveBtnFocusRequester,
                    shape = RoundedCornerShape(50),
                    scaleUpRatio = 1.04f,
                    useDefaultBorder = false,
                    elevation = 0.dp,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("save_profile_btn")
                ) { isFocused ->
                    Row(
                        modifier = Modifier
                            .fillMaxHeight()
                            .background(
                                if (isFocused) Color.White else selectedAccentColor,
                                RoundedCornerShape(50)
                            )
                            .padding(horizontal = 22.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color(0xFF090D1A),
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.profile_save_btn),
                            color = Color(0xFF090D1A),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val showPreviewPane = maxWidth >= 760.dp

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                if (showPreviewPane) {
                    // Live Full-Page Left Preview Column (updates instantly as user picks color / avatar / theme / wallpaper)
                    val previewTheme = KidsThemeId.fromId(selectedKidsThemeId)
                    val previewSpec = remember(selectedKidsThemeId) {
                        resolveKidsThemeSpec(selectedKidsThemeId)
                    }
                    val isKidsDynamic = isKidsProfile && customKidsWallpaperUri == KIDS_WALLPAPER_DYNAMIC
                    val previewImageUrl = when {
                        isKidsDynamic -> ""
                        isKidsProfile -> customKidsWallpaperUri.ifBlank { previewTheme.githubWallpaperUrl }
                        !isNew && savedStdWpMode != "dynamic" && savedStdWpMode != "animated_aurora" && savedStdWpUrl.isNotBlank() -> savedStdWpUrl
                        else -> ""
                    }
                    val previewReq = remember(context, previewImageUrl) {
                        if (previewImageUrl.isNotBlank()) {
                            buildThemedImageRequest(context, previewImageUrl, crossfadeMs = 0, maxWidth = 640, maxHeight = 360)
                        } else null
                    }
                    Column(
                        modifier = Modifier
                            .width(280.dp)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .border(
                                width = 1.5.dp,
                                color = selectedAccentColor.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(24.dp)
                            )
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Live Wallpaper Thumbnail Banner
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            selectedAccentColor.copy(alpha = 0.35f),
                                            Color(0xFF0A1020)
                                        )
                                    )
                                )
                                .border(1.5.dp, selectedAccentColor.copy(alpha = 0.6f), RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isKidsDynamic) {
                                AuroraBackground(target = previewSpec.dynamicAuroraColors, animateMotion = true)
                            } else if (previewReq != null) {
                                AsyncImage(
                                    model = previewReq,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = selectedAccentColor.copy(alpha = 0.85f),
                                    modifier = Modifier.size(44.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(8.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.Black.copy(alpha = 0.72f))
                                    .padding(horizontal = 10.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = if (isKidsProfile) {
                                        when {
                                            isKidsDynamic -> stringResource(R.string.profile_wallpaper_dynamic_mode)
                                            customKidsWallpaperUri.startsWith("file://") -> stringResource(R.string.profile_wallpaper_custom_active)
                                            customKidsWallpaperUri.isNotBlank() -> stringResource(R.string.profile_kids_theme_suggested_title)
                                            else -> stringResource(previewTheme.titleResId)
                                        }
                                    } else if (previewReq != null) {
                                        stringResource(R.string.profile_wallpaper_section_title)
                                    } else {
                                        stringResource(R.string.profile_wallpaper_dynamic_mode)
                                    },
                                    color = Color.White,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        // Live Avatar Circle in Chosen Profile Accent Color
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                                .background(selectedAccentColor.copy(alpha = 0.25f))
                                .border(3.dp, selectedAccentColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = getProfileAvatarIcon(selectedAvatarId),
                                contentDescription = null,
                                tint = selectedAccentColor,
                                modifier = Modifier.size(46.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = nameInput.trim().ifBlank { fallbackUserName },
                            color = TvTextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(selectedAccentColor.copy(alpha = 0.24f))
                                .padding(horizontal = 14.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = when {
                                    isMainProfile -> stringResource(R.string.profile_admin_badge)
                                    isKidsProfile -> stringResource(R.string.profile_type_kids)
                                    else -> stringResource(R.string.profile_type_standard)
                                },
                                color = selectedAccentColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        // PIN & Sound quick status summary
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.Black.copy(alpha = 0.28f))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (pinInput.isNotEmpty()) Color(0xFF10B981) else Color(0xFFFBBF24),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (pinInput.isNotEmpty()) {
                                    stringResource(R.string.pin_status_active_masked)
                                } else {
                                    stringResource(R.string.pin_status_not_set)
                                },
                                color = TvTextSecondary,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Right Column: Scrollable Profile Settings Sections
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    // 1. Top-Most Selector: Standard vs Kids Mode (for non-Main profiles)
                    if (!isMainProfile) {
                        item(key = "profile_mode_selector") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color.White.copy(alpha = 0.05f))
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.profile_mode_selector_title),
                                    color = TvAccentGold,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    TvFocusableCard(
                                        onClick = { isKidsProfile = false },
                                        shape = RoundedCornerShape(14.dp),
                                        scaleUpRatio = 1.03f,
                                        useDefaultBorder = false,
                                        elevation = 0.dp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("profile_mode_standard_btn")
                                    ) { isFocused ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    when {
                                                        isFocused -> TvAccentGold
                                                        !isKidsProfile -> selectedAccentColor.copy(alpha = 0.25f)
                                                        else -> Color(0xFF141E33)
                                                    },
                                                    RoundedCornerShape(14.dp)
                                                )
                                                .border(
                                                    width = if (isFocused || !isKidsProfile) 1.5.dp else 1.dp,
                                                    color = when {
                                                        isFocused -> Color.White
                                                        !isKidsProfile -> selectedAccentColor
                                                        else -> Color.White.copy(alpha = 0.12f)
                                                    },
                                                    shape = RoundedCornerShape(14.dp)
                                                )
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Person,
                                                contentDescription = null,
                                                tint = if (isFocused) Color(0xFF090D1A) else if (!isKidsProfile) selectedAccentColor else TvTextSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = stringResource(R.string.profile_type_standard),
                                                color = if (isFocused) Color(0xFF090D1A) else TvTextPrimary,
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    TvFocusableCard(
                                        onClick = {
                                            isKidsProfile = true
                                            if (selectedAvatarId == "person") {
                                                selectedAvatarId = "kids"
                                            }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        scaleUpRatio = 1.03f,
                                        useDefaultBorder = false,
                                        elevation = 0.dp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("profile_mode_kids_btn")
                                    ) { isFocused ->
                                        val kidsThemePreviewColor = Color(KidsThemeId.fromId(selectedKidsThemeId).previewColorHex)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    when {
                                                        isFocused -> TvAccentGold
                                                        isKidsProfile -> kidsThemePreviewColor.copy(alpha = 0.28f)
                                                        else -> Color(0xFF141E33)
                                                    },
                                                    RoundedCornerShape(14.dp)
                                                )
                                                .border(
                                                    width = if (isFocused || isKidsProfile) 1.5.dp else 1.dp,
                                                    color = when {
                                                        isFocused -> Color.White
                                                        isKidsProfile -> kidsThemePreviewColor
                                                        else -> Color.White.copy(alpha = 0.12f)
                                                    },
                                                    shape = RoundedCornerShape(14.dp)
                                                )
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Face,
                                                contentDescription = null,
                                                tint = if (isFocused) Color(0xFF090D1A) else if (isKidsProfile) kidsThemePreviewColor else TvTextSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = stringResource(R.string.profile_type_kids),
                                                color = if (isFocused) Color(0xFF090D1A) else TvTextPrimary,
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. User Name + Quick Name Presets
                    item(key = "name_field") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White.copy(alpha = 0.05f))
                                .padding(16.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.profile_name_label),
                                color = TvAccentGold,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            TvTextField(
                                value = nameInput,
                                onValueChange = { nameInput = it },
                                placeholder = stringResource(R.string.profile_name_placeholder),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            val quickPresets = buildList {
                                if (!isMainProfile) {
                                    add(stringResource(R.string.profile_preset_kids) to "kids")
                                }
                                add(stringResource(R.string.profile_preset_family) to "family")
                                add(stringResource(R.string.profile_preset_guest) to "person")
                                add(stringResource(R.string.profile_preset_cinema) to "movie")
                                add(stringResource(R.string.profile_preset_games) to "gamepad")
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(quickPresets, key = { it.second }) { (presetName, presetAvatar) ->
                                    TvFocusableCard(
                                        onClick = {
                                            nameInput = presetName
                                            selectedAvatarId = presetAvatar
                                            if (!isMainProfile && presetAvatar == "kids") {
                                                isKidsProfile = true
                                            }
                                        },
                                        shape = RoundedCornerShape(50),
                                        scaleUpRatio = 1.05f,
                                        useDefaultBorder = false,
                                        elevation = 0.dp
                                    ) { isFocused ->
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    if (isFocused) TvAccentGold
                                                    else if (nameInput == presetName) selectedAccentColor.copy(alpha = 0.35f)
                                                    else Color.White.copy(alpha = 0.08f),
                                                    RoundedCornerShape(50)
                                                )
                                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                        ) {
                                            Text(
                                                text = presetName,
                                                color = if (isFocused) Color(0xFF090D1A) else TvTextPrimary,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. Avatar Icon & Profile Accent Colors (all changes reflect directly in Profile Settings & Launcher)
                    item(key = "avatar_and_color") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White.copy(alpha = 0.05f))
                                .padding(16.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.profile_avatar_label),
                                color = TvAccentGold,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(PROFILE_AVATAR_OPTIONS, key = { it.id }) { option ->
                                    val isSelected = selectedAvatarId == option.id
                                    TvFocusableCard(
                                        onClick = { selectedAvatarId = option.id },
                                        shape = CircleShape,
                                        scaleUpRatio = 1.12f,
                                        useDefaultBorder = false,
                                        elevation = 0.dp,
                                        modifier = Modifier.size(48.dp)
                                    ) { isFocused ->
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    when {
                                                        isFocused -> TvAccentGold
                                                        isSelected -> selectedAccentColor
                                                        else -> Color.White.copy(alpha = 0.08f)
                                                    },
                                                    CircleShape
                                                )
                                                .border(
                                                    width = if (isFocused) 2.5.dp else 0.dp,
                                                    color = if (isFocused) Color.White else Color.Transparent,
                                                    shape = CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = option.icon,
                                                contentDescription = option.id,
                                                tint = if (isFocused || isSelected) Color(0xFF090D1A) else Color.White,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Accent Color picker is shown only for Standard / Main profiles.
                            // In Kids Mode, each Kids Theme provides its own dedicated accent color automatically.
                            if (isMainProfile || !isKidsProfile) {
                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = stringResource(R.string.profile_color_label),
                                    color = TvAccentGold,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(PROFILE_COLOR_OPTIONS, key = { it }) { colorHex ->
                                        val isSelected = selectedColorHex == colorHex
                                        val swatchColor = resolveProfileAccentPalette(colorHex).primary
                                        TvFocusableCard(
                                            onClick = { selectedColorHex = colorHex },
                                            shape = CircleShape,
                                            scaleUpRatio = 1.15f,
                                            useDefaultBorder = false,
                                            elevation = 0.dp,
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("profile_color_swatch_$colorHex")
                                        ) { isFocused ->
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        if (isFocused || isSelected) swatchColor else swatchColor.copy(alpha = 0.72f),
                                                        CircleShape
                                                    )
                                                    .border(
                                                        width = when {
                                                            isFocused -> 3.dp
                                                            isSelected -> 2.dp
                                                            else -> 1.dp
                                                        },
                                                        color = when {
                                                            isFocused -> Color.White
                                                            isSelected -> Color.White.copy(alpha = 0.85f)
                                                            else -> Color.White.copy(alpha = 0.18f)
                                                        },
                                                        shape = CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isSelected) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = null,
                                                        tint = Color(0xFF090D1A),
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

                    // 4. Kids Themes + Inside-Theme Wallpaper, Content (Channels/Web/Games) & Sound Control
                    if (!isMainProfile && isKidsProfile) {
                        item(key = "kids_mode_and_themes") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color.White.copy(alpha = 0.05f))
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.profile_kids_pin_required_note),
                                    color = Color(0xFFFDE68A),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = stringResource(R.string.profile_kids_theme_title),
                                    color = TvAccentGold,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = stringResource(R.string.profile_kids_theme_desc),
                                        color = TvTextSecondary,
                                        fontSize = 12.sp
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))

                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        items(KidsThemeId.entries, key = { it.id }) { theme ->
                                            val isThemeSelected = selectedKidsThemeId == theme.id
                                            val themeAccent = Color(theme.previewColorHex)
                                            val thumbReq = remember(context, theme.githubWallpaperUrl) {
                                                buildThemedImageRequest(context, theme.githubWallpaperUrl, crossfadeMs = 0, maxWidth = 360, maxHeight = 200)
                                            }
                                            TvFocusableCard(
                                                onClick = {
                                                    selectedKidsThemeId = theme.id
                                                    if (customKidsWallpaperUri != KIDS_WALLPAPER_DYNAMIC &&
                                                        !customKidsWallpaperUri.startsWith("file://")
                                                    ) {
                                                        customKidsWallpaperUri = ""
                                                    }
                                                },
                                                shape = RoundedCornerShape(16.dp),
                                                scaleUpRatio = 1.06f,
                                                useDefaultBorder = false,
                                                elevation = 0.dp,
                                                modifier = Modifier
                                                    .width(166.dp)
                                                    .testTag("kids_theme_option_${theme.id}")
                                            ) { isFocused ->
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(16.dp))
                                                        .background(
                                                            when {
                                                                isFocused -> TvAccentGold
                                                                isThemeSelected -> themeAccent.copy(alpha = 0.28f)
                                                                else -> Color(0xFF141E33)
                                                            }
                                                        )
                                                        .border(
                                                            width = if (isFocused || isThemeSelected) 2.dp else 1.dp,
                                                            color = when {
                                                                isFocused -> Color.White
                                                                isThemeSelected -> themeAccent
                                                                else -> Color.White.copy(alpha = 0.12f)
                                                            },
                                                            shape = RoundedCornerShape(16.dp)
                                                        )
                                                        .padding(6.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(82.dp)
                                                            .clip(RoundedCornerShape(11.dp))
                                                            .background(themeAccent.copy(alpha = 0.35f))
                                                    ) {
                                                        AsyncImage(
                                                            model = thumbReq,
                                                            contentDescription = stringResource(theme.titleResId),
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.fillMaxSize()
                                                        )
                                                        Box(
                                                            modifier = Modifier
                                                                .align(Alignment.TopStart)
                                                                .padding(6.dp)
                                                                .clip(RoundedCornerShape(50))
                                                                .background(Color.Black.copy(alpha = 0.65f))
                                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                                        ) {
                                                            Text(
                                                                text = stringResource(theme.badgeResId),
                                                                color = Color.White,
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                        }
                                                        if (isThemeSelected) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .align(Alignment.BottomEnd)
                                                                    .padding(6.dp)
                                                                    .size(20.dp)
                                                                    .clip(CircleShape)
                                                                    .background(themeAccent),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Default.Check,
                                                                    contentDescription = null,
                                                                    tint = Color(0xFF090D1A),
                                                                    modifier = Modifier.size(13.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Text(
                                                        text = stringResource(theme.titleResId),
                                                        color = if (isFocused) Color(0xFF090D1A) else TvTextPrimary,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.padding(horizontal = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Inside-Theme Wallpaper Options: 1) Default Theme Artwork, 2) Dynamic Theme Glow, 3) Suggested Theme Photos + Custom Upload
                                    val activeThemeObj = KidsThemeId.fromId(selectedKidsThemeId)
                                    val activeThemeAccent = Color(activeThemeObj.previewColorHex)
                                    val activeThemeSuggested = remember(activeThemeObj) {
                                        kidsThemeSuggestedWallpapers(activeThemeObj)
                                    }

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color(0xFF0D1526).copy(alpha = 0.82f))
                                            .border(
                                                width = 1.dp,
                                                color = activeThemeAccent.copy(alpha = 0.35f),
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .padding(12.dp)
                                    ) {
                                        Text(
                                            text = "${stringResource(R.string.profile_kids_theme_wallpaper_title)} • ${stringResource(activeThemeObj.titleResId)}",
                                            color = activeThemeAccent,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))

                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Option 1: Default Uploaded Theme Art (kids_themes/ on GitHub)
                                            item(key = "kids_wp_default") {
                                                val isDefaultSelected = customKidsWallpaperUri.isBlank()
                                                TvFocusableCard(
                                                    onClick = { customKidsWallpaperUri = "" },
                                                    shape = RoundedCornerShape(50),
                                                    scaleUpRatio = 1.04f,
                                                    useDefaultBorder = false,
                                                    elevation = 0.dp,
                                                    modifier = Modifier
                                                        .height(48.dp)
                                                        .testTag("kids_wp_mode_default_btn")
                                                ) { isFocused ->
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxHeight()
                                                            .background(
                                                                when {
                                                                    isFocused -> TvAccentGold
                                                                    isDefaultSelected -> activeThemeAccent.copy(alpha = 0.28f)
                                                                    else -> Color(0xFF141E33)
                                                                },
                                                                RoundedCornerShape(50)
                                                            )
                                                            .border(
                                                                width = if (isFocused || isDefaultSelected) 1.5.dp else 1.dp,
                                                                color = when {
                                                                    isFocused -> Color.White
                                                                    isDefaultSelected -> activeThemeAccent
                                                                    else -> Color.White.copy(alpha = 0.14f)
                                                                },
                                                                shape = RoundedCornerShape(50)
                                                            )
                                                            .padding(horizontal = 14.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Wallpaper,
                                                            contentDescription = null,
                                                            tint = if (isFocused) Color(0xFF090D1A) else activeThemeAccent,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = stringResource(R.string.profile_wallpaper_theme_default),
                                                            color = if (isFocused) Color(0xFF090D1A) else TvTextPrimary,
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }

                                            // Option 2: Dynamic Theme Aurora Glow
                                            item(key = "kids_wp_dynamic") {
                                                val isDynamicSelected = customKidsWallpaperUri == KIDS_WALLPAPER_DYNAMIC
                                                TvFocusableCard(
                                                    onClick = { customKidsWallpaperUri = KIDS_WALLPAPER_DYNAMIC },
                                                    shape = RoundedCornerShape(50),
                                                    scaleUpRatio = 1.04f,
                                                    useDefaultBorder = false,
                                                    elevation = 0.dp,
                                                    modifier = Modifier
                                                        .height(48.dp)
                                                        .testTag("kids_wp_mode_dynamic_btn")
                                                ) { isFocused ->
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxHeight()
                                                            .background(
                                                                when {
                                                                    isFocused -> TvAccentGold
                                                                    isDynamicSelected -> activeThemeAccent.copy(alpha = 0.28f)
                                                                    else -> Color(0xFF141E33)
                                                                },
                                                                RoundedCornerShape(50)
                                                            )
                                                            .border(
                                                                width = if (isFocused || isDynamicSelected) 1.5.dp else 1.dp,
                                                                color = when {
                                                                    isFocused -> Color.White
                                                                    isDynamicSelected -> activeThemeAccent
                                                                    else -> Color.White.copy(alpha = 0.14f)
                                                                },
                                                                shape = RoundedCornerShape(50)
                                                            )
                                                            .padding(horizontal = 14.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.AutoAwesome,
                                                            contentDescription = null,
                                                            tint = if (isFocused) Color(0xFF090D1A) else activeThemeAccent,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = stringResource(R.string.profile_wallpaper_dynamic_mode),
                                                            color = if (isFocused) Color(0xFF090D1A) else TvTextPrimary,
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }

                                            // Option 3: Upload / Choose Custom Image from Device
                                            item(key = "kids_wp_pick_device") {
                                                val isDeviceCustom = customKidsWallpaperUri.startsWith("file://")
                                                TvFocusableCard(
                                                    onClick = {
                                                        deviceMediaPicker.pickImage(
                                                            onSystemPickerFallback = {
                                                                try {
                                                                    kidsPhotoPickerLauncher.launch(
                                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                                    )
                                                                } catch (_: Exception) {
                                                                    try {
                                                                        kidsFallbackImagePickerLauncher.launch("image/*")
                                                                    } catch (_: Exception) {}
                                                                }
                                                            }
                                                        ) { uri ->
                                                            coroutineScope.launch {
                                                                customKidsWallpaperUri = FilePermissionHelper.copyPickedImageToAppStorage(
                                                                    context = context,
                                                                    uri = uri,
                                                                    destFileName = "kids_wp_${tempFileId}.jpg"
                                                                )
                                                            }
                                                        }
                                                    },
                                                    shape = RoundedCornerShape(50),
                                                    scaleUpRatio = 1.04f,
                                                    useDefaultBorder = false,
                                                    elevation = 0.dp,
                                                    modifier = Modifier
                                                        .height(48.dp)
                                                        .testTag("kids_pick_custom_wallpaper_btn")
                                                ) { isFocused ->
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxHeight()
                                                            .background(
                                                                when {
                                                                    isFocused -> TvAccentGold
                                                                    isDeviceCustom -> activeThemeAccent.copy(alpha = 0.28f)
                                                                    else -> Color(0xFF141E33)
                                                                },
                                                                RoundedCornerShape(50)
                                                            )
                                                            .border(
                                                                width = if (isFocused || isDeviceCustom) 1.5.dp else 1.dp,
                                                                color = when {
                                                                    isFocused -> Color.White
                                                                    isDeviceCustom -> activeThemeAccent
                                                                    else -> Color.White.copy(alpha = 0.14f)
                                                                },
                                                                shape = RoundedCornerShape(50)
                                                            )
                                                            .padding(horizontal = 14.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.PhotoLibrary,
                                                            contentDescription = null,
                                                            tint = if (isFocused) Color(0xFF090D1A) else activeThemeAccent,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = stringResource(R.string.profile_wallpaper_pick_image),
                                                            color = if (isFocused) Color(0xFF090D1A) else TvTextPrimary,
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))

                                        Text(
                                            text = "${stringResource(R.string.profile_kids_theme_suggested_title)} (${stringResource(activeThemeObj.badgeResId)})",
                                            color = TvTextSecondary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Curated Theme-Matched Photos Row (Colors + Kids + Girls vs Boys)
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            items(activeThemeSuggested, key = { it.id }) { wp ->
                                                val isWpSelected = customKidsWallpaperUri == wp.fullUrl
                                                val wpReq = remember(context, wp.thumbnailUrl) {
                                                    buildThemedImageRequest(context, wp.thumbnailUrl, crossfadeMs = 0, maxWidth = 360, maxHeight = 200)
                                                }
                                                TvFocusableCard(
                                                    onClick = { customKidsWallpaperUri = wp.fullUrl },
                                                    shape = RoundedCornerShape(14.dp),
                                                    scaleUpRatio = 1.06f,
                                                    useDefaultBorder = false,
                                                    elevation = 0.dp,
                                                    modifier = Modifier
                                                        .size(width = 142.dp, height = 80.dp)
                                                        .testTag("kids_suggested_wp_${wp.id}")
                                                ) { isFocused ->
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .clip(RoundedCornerShape(14.dp))
                                                            .background(activeThemeAccent.copy(alpha = 0.2f))
                                                            .border(
                                                                width = if (isFocused || isWpSelected) 2.5.dp else 1.dp,
                                                                color = when {
                                                                    isFocused -> Color.White
                                                                    isWpSelected -> activeThemeAccent
                                                                    else -> Color.White.copy(alpha = 0.14f)
                                                                },
                                                                shape = RoundedCornerShape(14.dp)
                                                            )
                                                    ) {
                                                        AsyncImage(
                                                            model = wpReq,
                                                            contentDescription = wp.title,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.fillMaxSize()
                                                        )
                                                        if (isWpSelected) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .align(Alignment.BottomEnd)
                                                                    .padding(5.dp)
                                                                    .size(20.dp)
                                                                    .clip(CircleShape)
                                                                    .background(activeThemeAccent),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Default.Check,
                                                                    contentDescription = null,
                                                                    tint = Color(0xFF090D1A),
                                                                    modifier = Modifier.size(13.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        // Inside-Theme Content Management: Add Channels, Web Sites, and Web Games
                                        val selectedWebCount = remember(kidsEnabledPresetIds, kidsCustomWebSites) {
                                            LauncherPreferences.PRESET_WEB_BOOKMARKS.count {
                                                !it.defaultIsGame && it.id in kidsEnabledPresetIds
                                            } + kidsCustomWebSites.size
                                        }
                                        val selectedGamesCount = remember(kidsEnabledPresetIds, kidsCustomWebGames) {
                                            LauncherPreferences.PRESET_WEB_BOOKMARKS.count {
                                                it.defaultIsGame && it.id in kidsEnabledPresetIds
                                            } + kidsCustomWebGames.size
                                        }
                                        val contentSummaryLabels = remember(
                                            selectedKidsChannelKeys,
                                            allSelectableChannels,
                                            kidsEnabledPresetIds,
                                            kidsCustomWebSites,
                                            kidsCustomWebGames
                                        ) {
                                            buildList {
                                                val channelByKey = allSelectableChannels.associateBy { ch ->
                                                    iptvRepository?.channelKey(ch) ?: ch.streamUrl
                                                }
                                                selectedKidsChannelKeys.forEach { k ->
                                                    channelByKey[k]?.name?.let { add(it) }
                                                }
                                                LauncherPreferences.PRESET_WEB_BOOKMARKS
                                                    .filter { it.id in kidsEnabledPresetIds }
                                                    .forEach { add(it.title) }
                                                kidsCustomWebSites.forEach { add(it.title) }
                                                kidsCustomWebGames.forEach { add(it.title) }
                                            }
                                        }
                                        KidsThemeContentSection(
                                            themeAccent = activeThemeAccent,
                                            selectedChannelsCount = selectedKidsChannelKeys.size,
                                            selectedWebCount = selectedWebCount,
                                            selectedGamesCount = selectedGamesCount,
                                            summaryLabels = contentSummaryLabels,
                                            onOpenChannelsPicker = { showKidsChannelsPicker = true },
                                            onOpenWebManager = { showKidsWebPicker = true },
                                            onOpenGamesManager = { showKidsGamesPicker = true }
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // Kids Remote Navigation & Click Sound Toggle (Controlled inside Profile Settings)
                                    ProfileOptionToggleRow(
                                        title = stringResource(R.string.profile_kids_sound_title),
                                        subtitle = stringResource(R.string.profile_kids_sound_desc),
                                        icon = if (kidsSoundsEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                                        checked = kidsSoundsEnabled,
                                        onToggle = { kidsSoundsEnabled = !kidsSoundsEnabled },
                                        modifier = Modifier.testTag("kids_sounds_toggle")
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // Kids Mode Language Selector (Changes this Kids Profile's language directly)
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color(0xFF0D1526).copy(alpha = 0.82f))
                                            .border(
                                                width = 1.dp,
                                                color = activeThemeAccent.copy(alpha = 0.35f),
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .padding(12.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Language,
                                                contentDescription = null,
                                                tint = activeThemeAccent,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = stringResource(R.string.settings_language),
                                                color = activeThemeAccent,
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        TvSelectField(
                                            label = stringResource(R.string.settings_language),
                                            options = listOf(
                                                "system" to stringResource(R.string.settings_language_system),
                                                "ar" to "العربية",
                                                "ar_rtl" to "العربية (RTL)",
                                                "en" to "English",
                                                "de" to "Deutsch",
                                                "fr" to "Français",
                                                "it" to "Italiano",
                                                "es" to "Español",
                                                "pt" to "Português",
                                                "ru" to "Русский",
                                                "tr" to "Türkçe",
                                                "pl" to "Polski",
                                                "nl" to "Nederlands",
                                                "el" to "Ελληνικά",
                                                "id" to "Bahasa Indonesia",
                                                "vi" to "Tiếng Việt",
                                                "th" to "ไทย",
                                                "zh" to "中文",
                                                "ja" to "日本語",
                                                "ko" to "한국어",
                                                "hi" to "हिन्दी",
                                                "ur" to "اردو (RTL)",
                                                "fa" to "فارسی (RTL)"
                                            ),
                                            selectedOption = selectedKidsLanguage,
                                            onOptionSelected = { pickedLang ->
                                                selectedKidsLanguage = pickedLang
                                                kidsLanguageModified = true
                                            },
                                            modifier = Modifier.testTag("kids_language_selector")
                                        )
                                    }
                            }
                        }
                    }

                    // 5. Per-Profile Sections Visibility & PIN Lock (IPTV, Apps, Web, Games)
                    item(key = "sections_visibility_and_lock") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White.copy(alpha = 0.05f))
                                .padding(16.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.profile_sections_control_title),
                                color = TvAccentGold,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = stringResource(R.string.profile_sections_control_desc),
                                color = TvTextSecondary,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            val sections = listOf(
                                Triple("iptv", stringResource(R.string.profile_section_iptv), Icons.Default.LiveTv),
                                Triple("apps", stringResource(R.string.profile_section_apps), Icons.Default.Apps),
                                Triple("web", stringResource(R.string.profile_section_web), Icons.Default.Language),
                                Triple("games", stringResource(R.string.profile_section_games), Icons.Default.SportsEsports),
                                Triple("settings", stringResource(R.string.profile_section_settings), Icons.Default.Settings),
                                Triple("live_ui", stringResource(R.string.profile_section_live_ui), Icons.Default.AutoAwesome)
                            )

                            sections.forEach { (sectionId, sectionTitle, sectionIcon) ->
                                val isHidden = hiddenSections.contains(sectionId)
                                val isLocked = !isHidden && lockedSections.contains(sectionId)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 5.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF141E33))
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = sectionIcon,
                                            contentDescription = null,
                                            tint = selectedAccentColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = sectionTitle,
                                            color = TvTextPrimary,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        SectionStateChip(
                                            label = stringResource(R.string.profile_section_state_visible),
                                            icon = Icons.Default.Visibility,
                                            isSelected = !isHidden && !isLocked,
                                            activeColor = Color(0xFF10B981),
                                            onClick = {
                                                hiddenSections = hiddenSections - sectionId
                                                lockedSections = lockedSections - sectionId
                                            }
                                        )
                                        SectionStateChip(
                                            label = stringResource(R.string.profile_section_state_locked),
                                            icon = Icons.Default.Lock,
                                            isSelected = isLocked,
                                            activeColor = TvAccentGold,
                                            onClick = {
                                                if (pinInput.isEmpty()) {
                                                    pendingSectionToLockAfterPinSetup = sectionId
                                                    isPinRemovalMode = false
                                                    showPinSetupDialog = true
                                                } else {
                                                    hiddenSections = hiddenSections - sectionId
                                                    lockedSections = lockedSections + sectionId
                                                }
                                            }
                                        )
                                        SectionStateChip(
                                            label = stringResource(R.string.profile_section_state_hidden),
                                            icon = Icons.Default.VisibilityOff,
                                            isSelected = isHidden,
                                            activeColor = TvAccentRed,
                                            onClick = {
                                                hiddenSections = hiddenSections + sectionId
                                                lockedSections = lockedSections - sectionId
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 6. Masked Per-Profile PIN Management + Profile Entry Lock + Copy Settings
                    item(key = "pin_and_presets") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White.copy(alpha = 0.05f))
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.profile_pin_label),
                                        color = TvAccentGold,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = if (pinInput.isNotEmpty()) {
                                            stringResource(R.string.pin_status_active_masked)
                                        } else {
                                            stringResource(R.string.pin_status_not_set)
                                        },
                                        color = if (pinInput.isNotEmpty()) Color(0xFF10B981) else TvTextSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (isMainProfile) {
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = stringResource(R.string.profile_master_pin_note),
                                            color = TvTextSecondary,
                                            fontSize = 11.5.sp
                                        )
                                    } else if (isKidsProfile) {
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = stringResource(R.string.profile_kids_pin_required_note),
                                            color = Color(0xFFFDE68A),
                                            fontSize = 11.5.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TvFocusableCard(
                                        onClick = {
                                            isPinRemovalMode = false
                                            pendingSectionToLockAfterPinSetup = null
                                            pendingEnableEntryLockAfterPinSetup = false
                                            showPinSetupDialog = true
                                        },
                                        shape = RoundedCornerShape(50),
                                        scaleUpRatio = 1.05f,
                                        useDefaultBorder = false,
                                        elevation = 0.dp,
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("profile_set_or_change_pin_btn")
                                    ) { isFocused ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .background(
                                                    if (isFocused) TvAccentGold else selectedAccentColor.copy(alpha = 0.22f),
                                                    RoundedCornerShape(50)
                                                )
                                                .padding(horizontal = 16.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Lock,
                                                contentDescription = null,
                                                tint = if (isFocused) Color(0xFF090D1A) else TvTextPrimary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = stringResource(
                                                    if (pinInput.isEmpty()) R.string.pin_action_set else R.string.pin_action_change
                                                ),
                                                color = if (isFocused) Color(0xFF090D1A) else TvTextPrimary,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    if (pinInput.isNotEmpty() && !isKidsProfile) {
                                        TvFocusableCard(
                                            onClick = {
                                                if (isAdminEditingOtherProfile || isNew) {
                                                    pinInput = ""
                                                    requirePinEntryOnSwitch = false
                                                    lockedSections = emptySet()
                                                } else {
                                                    isPinRemovalMode = true
                                                    pendingSectionToLockAfterPinSetup = null
                                                    pendingEnableEntryLockAfterPinSetup = false
                                                    showPinSetupDialog = true
                                                }
                                            },
                                            shape = RoundedCornerShape(50),
                                            scaleUpRatio = 1.05f,
                                            useDefaultBorder = false,
                                            elevation = 0.dp,
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("profile_remove_pin_btn")
                                        ) { isFocused ->
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .background(
                                                        if (isFocused) TvAccentGold else TvAccentRed.copy(alpha = 0.16f),
                                                        RoundedCornerShape(50)
                                                    )
                                                    .padding(horizontal = 14.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.pin_action_remove),
                                                    color = if (isFocused) Color(0xFF090D1A) else TvAccentRed,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            ProfileOptionToggleRow(
                                title = stringResource(R.string.profile_lock_entry_title),
                                subtitle = stringResource(R.string.profile_lock_entry_desc),
                                checked = pinInput.isNotEmpty() && requirePinEntryOnSwitch,
                                onToggle = {
                                    if (!requirePinEntryOnSwitch) {
                                        if (pinInput.isEmpty()) {
                                            pendingEnableEntryLockAfterPinSetup = true
                                            isPinRemovalMode = false
                                            showPinSetupDialog = true
                                        } else {
                                            requirePinEntryOnSwitch = true
                                        }
                                    } else {
                                        requirePinEntryOnSwitch = false
                                    }
                                }
                            )

                            if (isNew) {
                                Spacer(modifier = Modifier.height(12.dp))
                                ProfileOptionToggleRow(
                                    title = stringResource(R.string.profile_copy_settings_title),
                                    subtitle = stringResource(R.string.profile_copy_settings_desc),
                                    checked = copyCurrentSettings,
                                    onToggle = { copyCurrentSettings = !copyCurrentSettings }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showKidsChannelsPicker) {
        val activeThemeAccent = Color(KidsThemeId.fromId(selectedKidsThemeId).previewColorHex)
        KidsChannelsPickerDialog(
            themeAccent = activeThemeAccent,
            allChannels = allSelectableChannels,
            selectedKeys = selectedKidsChannelKeys,
            keyForChannel = { ch -> iptvRepository?.channelKey(ch) ?: ch.streamUrl },
            onToggleChannel = { ch ->
                val key = iptvRepository?.channelKey(ch) ?: ch.streamUrl
                kidsChannelsModified = true
                selectedKidsChannelKeys = if (key in selectedKidsChannelKeys) {
                    selectedKidsChannelKeys - key
                } else {
                    selectedKidsChannelKeys + key
                }
            },
            onAddCustomChannel = { name, streamUrl ->
                coroutineScope.launch {
                    if (existingProfile != null) {
                        val inserted = iptvRepository?.addCustomProfileChannelForProfile(
                            profileId = existingProfile.id,
                            name = name,
                            streamUrl = streamUrl
                        )
                        if (inserted != null) {
                            val key = iptvRepository.channelKey(inserted)
                            kidsChannelsModified = true
                            if (key !in selectedKidsChannelKeys) {
                                selectedKidsChannelKeys = selectedKidsChannelKeys + key
                            }
                        }
                    } else {
                        val cleanName = name.trim()
                        val cleanUrl = streamUrl.trim()
                        if (cleanName.isNotBlank() && cleanUrl.isNotBlank()) {
                            val normalizedUrl = if (cleanUrl.contains("://")) cleanUrl else "https://$cleanUrl"
                            val tempIdx = pendingCustomChannels.size + 1
                            val pendingCh = IptvChannel(
                                id = -(tempIdx.toLong()),
                                name = cleanName,
                                logoUrl = "",
                                groupTitle = "Kids",
                                streamUrl = normalizedUrl,
                                isFavorite = true,
                                orderIndex = tempIdx,
                                playlistId = -1L,
                                tvgId = ""
                            )
                            val key = iptvRepository?.channelKey(pendingCh) ?: pendingCh.streamUrl
                            if (pendingCustomChannels.none { (iptvRepository?.channelKey(it) ?: it.streamUrl) == key }) {
                                pendingCustomChannels = pendingCustomChannels + pendingCh
                            }
                            kidsChannelsModified = true
                            if (key !in selectedKidsChannelKeys) {
                                selectedKidsChannelKeys = selectedKidsChannelKeys + key
                            }
                        }
                    }
                }
            },
            onDismiss = { showKidsChannelsPicker = false }
        )
    }

    if (showKidsWebPicker) {
        val activeThemeAccent = Color(KidsThemeId.fromId(selectedKidsThemeId).previewColorHex)
        KidsWebManagerDialog(
            isGamesMode = false,
            themeAccent = activeThemeAccent,
            enabledPresetIds = kidsEnabledPresetIds,
            customItems = kidsCustomWebSites,
            onTogglePreset = { presetId ->
                kidsWebModified = true
                kidsEnabledPresetIds = if (presetId in kidsEnabledPresetIds) {
                    kidsEnabledPresetIds - presetId
                } else {
                    kidsEnabledPresetIds + presetId
                }
            },
            onAddCustom = { bm ->
                kidsWebModified = true
                kidsCustomWebSites = kidsCustomWebSites + bm
            },
            onRemoveCustom = { id ->
                kidsWebModified = true
                kidsCustomWebSites = kidsCustomWebSites.filterNot { it.id == id }
            },
            onDismiss = { showKidsWebPicker = false }
        )
    }

    if (showKidsGamesPicker) {
        val activeThemeAccent = Color(KidsThemeId.fromId(selectedKidsThemeId).previewColorHex)
        KidsWebManagerDialog(
            isGamesMode = true,
            themeAccent = activeThemeAccent,
            enabledPresetIds = kidsEnabledPresetIds,
            customItems = kidsCustomWebGames,
            onTogglePreset = { presetId ->
                kidsWebModified = true
                kidsEnabledPresetIds = if (presetId in kidsEnabledPresetIds) {
                    kidsEnabledPresetIds - presetId
                } else {
                    kidsEnabledPresetIds + presetId
                }
            },
            onAddCustom = { bm ->
                kidsWebModified = true
                kidsCustomWebGames = kidsCustomWebGames + bm
            },
            onRemoveCustom = { id ->
                kidsWebModified = true
                kidsCustomWebGames = kidsCustomWebGames.filterNot { it.id == id }
            },
            onDismiss = { showKidsGamesPicker = false }
        )
    }

    if (showPinSetupDialog) {
        val currentPinToVerify = if (isAdminEditingOtherProfile || isPinAlreadyVerified || isNew) "" else pinInput
        AppLockPinSetupDialog(
            title = stringResource(
                when {
                    isPinRemovalMode -> R.string.pin_action_remove
                    pendingSaveAfterPinSetup -> R.string.profile_kids_pin_required_subtitle
                    pinInput.isEmpty() -> R.string.pin_action_set
                    else -> R.string.pin_action_change
                }
            ),
            currentPin = currentPinToVerify,
            masterPin = masterPin,
            isRemovalMode = isPinRemovalMode,
            onPinSaved = { updatedPin ->
                pinInput = updatedPin
                if (updatedPin.isEmpty()) {
                    requirePinEntryOnSwitch = false
                    lockedSections = emptySet()
                } else {
                    pendingSectionToLockAfterPinSetup?.let { secId ->
                        hiddenSections = hiddenSections - secId
                        lockedSections = lockedSections + secId
                    }
                    if (pendingEnableEntryLockAfterPinSetup) {
                        requirePinEntryOnSwitch = true
                    }
                }
                val shouldCompleteSave = pendingSaveAfterPinSetup && updatedPin.isNotEmpty()
                pendingSaveAfterPinSetup = false
                pendingSectionToLockAfterPinSetup = null
                pendingEnableEntryLockAfterPinSetup = false
                isPinRemovalMode = false
                showPinSetupDialog = false
                if (shouldCompleteSave) {
                    performProfileSave(updatedPin)
                }
            },
            onDismiss = {
                pendingSaveAfterPinSetup = false
                pendingSectionToLockAfterPinSetup = null
                pendingEnableEntryLockAfterPinSetup = false
                isPinRemovalMode = false
                showPinSetupDialog = false
            }
        )
    }
}

@Composable
private fun SectionStateChip(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    TvFocusableCard(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        scaleUpRatio = 1.05f,
        useDefaultBorder = false,
        elevation = 0.dp
    ) { isFocused ->
        val bg = when {
            isFocused -> TvAccentGold
            isSelected -> activeColor.copy(alpha = 0.25f)
            else -> Color.White.copy(alpha = 0.06f)
        }
        val contentColor = when {
            isFocused -> Color(0xFF090D1A)
            isSelected -> activeColor
            else -> TvTextSecondary
        }
        Row(
            modifier = Modifier
                .background(bg, RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                color = contentColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ProfileOptionToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    TvFocusableCard(
        onClick = onToggle,
        shape = RoundedCornerShape(14.dp),
        scaleUpRatio = 1.02f,
        useDefaultBorder = false,
        elevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) { isFocused ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (isFocused) TvAccentGold.copy(alpha = 0.22f) else Color(0xFF141E33),
                    RoundedCornerShape(14.dp)
                )
                .border(
                    width = if (isFocused) 1.5.dp else 1.dp,
                    color = if (isFocused) TvAccentGold else Color.White.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(14.dp)
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (checked) TvAccentGold else TvTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = TvTextPrimary,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        color = TvTextSecondary,
                        fontSize = 11.5.sp
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .background(
                        if (checked) TvAccentGold else Color.White.copy(alpha = 0.12f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (checked) {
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
