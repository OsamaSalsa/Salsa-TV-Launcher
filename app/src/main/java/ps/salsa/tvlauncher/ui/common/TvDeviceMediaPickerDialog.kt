package ps.salsa.tvlauncher.ui.common

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.text.format.Formatter
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.ui.theme.TvAccentBlue
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvMidnightBackground
import ps.salsa.tvlauncher.ui.theme.TvTextPrimary
import ps.salsa.tvlauncher.ui.theme.TvTextSecondary
import ps.salsa.tvlauncher.util.DeviceMediaItem
import ps.salsa.tvlauncher.util.DeviceMediaType
import ps.salsa.tvlauncher.util.FilePermissionHelper
import kotlinx.coroutines.delay
import java.util.Locale

internal data class ActiveMediaPickerRequest(
    val mediaType: DeviceMediaType,
    val allowMultiple: Boolean,
    val onSinglePicked: (Uri) -> Unit = {},
    val onMultiplePicked: (List<Uri>) -> Unit = {},
    val onSystemPickerFallback: (() -> Unit)? = null
)

@Stable
class DeviceMediaPickerController internal constructor(
    private val context: Context,
    private val startRequest: (ActiveMediaPickerRequest) -> Unit
) {
    fun pickImage(
        onSystemPickerFallback: (() -> Unit)? = null,
        onPicked: (Uri) -> Unit
    ) {
        startRequest(
            ActiveMediaPickerRequest(
                mediaType = DeviceMediaType.IMAGE,
                allowMultiple = false,
                onSinglePicked = onPicked,
                onSystemPickerFallback = onSystemPickerFallback
            )
        )
    }

    fun pickMultipleImages(
        onSystemPickerFallback: (() -> Unit)? = null,
        onPicked: (List<Uri>) -> Unit
    ) {
        startRequest(
            ActiveMediaPickerRequest(
                mediaType = DeviceMediaType.IMAGE,
                allowMultiple = true,
                onMultiplePicked = onPicked,
                onSystemPickerFallback = onSystemPickerFallback
            )
        )
    }

    fun pickVideo(
        onSystemPickerFallback: (() -> Unit)? = null,
        onPicked: (Uri) -> Unit
    ) {
        startRequest(
            ActiveMediaPickerRequest(
                mediaType = DeviceMediaType.VIDEO,
                allowMultiple = false,
                onSinglePicked = onPicked,
                onSystemPickerFallback = onSystemPickerFallback
            )
        )
    }

    fun pickAudio(
        onSystemPickerFallback: (() -> Unit)? = null,
        onPicked: (Uri) -> Unit
    ) {
        startRequest(
            ActiveMediaPickerRequest(
                mediaType = DeviceMediaType.AUDIO,
                allowMultiple = false,
                onSinglePicked = onPicked,
                onSystemPickerFallback = onSystemPickerFallback
            )
        )
    }
}

/**
 * Coordinates runtime storage/media permission check -> OS permission prompt ->
 * full device media scan & search dialog for Images, Videos, and Audio files.
 */
@Composable
fun rememberDeviceMediaPickerController(): DeviceMediaPickerController {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var pendingPermissionRequest by remember { mutableStateOf<ActiveMediaPickerRequest?>(null) }
    var activeScannerRequest by remember { mutableStateOf<ActiveMediaPickerRequest?>(null) }
    var showSettingsFallbackDialog by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        val req = pendingPermissionRequest ?: return@rememberLauncherForActivityResult
        if (FilePermissionHelper.hasMediaPermission(context, req.mediaType)) {
            pendingPermissionRequest = null
            showSettingsFallbackDialog = false
            activeScannerRequest = req
        } else {
            showSettingsFallbackDialog = true
        }
    }

    DisposableEffect(lifecycleOwner, pendingPermissionRequest) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val req = pendingPermissionRequest
                if (req != null && FilePermissionHelper.hasMediaPermission(context, req.mediaType)) {
                    pendingPermissionRequest = null
                    showSettingsFallbackDialog = false
                    activeScannerRequest = req
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val controller = remember(context) {
        DeviceMediaPickerController(context) { request ->
            if (FilePermissionHelper.hasMediaPermission(context, request.mediaType)) {
                pendingPermissionRequest = null
                showSettingsFallbackDialog = false
                activeScannerRequest = request
            } else {
                pendingPermissionRequest = request
                showSettingsFallbackDialog = false
                try {
                    permissionLauncher.launch(
                        FilePermissionHelper.requiredMediaPermissions(request.mediaType)
                    )
                } catch (_: Exception) {
                    showSettingsFallbackDialog = true
                }
            }
        }
    }

    if (showSettingsFallbackDialog && pendingPermissionRequest != null) {
        val req = pendingPermissionRequest!!
        StoragePermissionPromptDialog(
            onGrantClick = {
                if (FilePermissionHelper.shouldFallbackMediaPermissionToSettings(context, req.mediaType)) {
                    FilePermissionHelper.openAppDetailsSettings(context)
                } else {
                    showSettingsFallbackDialog = false
                    try {
                        permissionLauncher.launch(
                            FilePermissionHelper.requiredMediaPermissions(req.mediaType)
                        )
                    } catch (_: Exception) {
                        FilePermissionHelper.openAppDetailsSettings(context)
                    }
                }
            },
            onDismiss = {
                showSettingsFallbackDialog = false
                pendingPermissionRequest = null
            }
        )
    }

    activeScannerRequest?.let { req ->
        TvDeviceMediaPickerDialog(
            mediaType = req.mediaType,
            allowMultiple = req.allowMultiple,
            onSingleSelected = { uriString ->
                activeScannerRequest = null
                req.onSinglePicked(Uri.parse(uriString))
            },
            onMultipleSelected = { uriStrings ->
                activeScannerRequest = null
                if (uriStrings.isNotEmpty()) {
                    req.onMultiplePicked(uriStrings.map { Uri.parse(it) })
                }
            },
            onLaunchSystemPicker = req.onSystemPickerFallback?.let { fallback ->
                {
                    activeScannerRequest = null
                    fallback()
                }
            },
            onDismiss = { activeScannerRequest = null }
        )
    }

    return controller
}

@Composable
fun StoragePermissionPromptDialog(
    onGrantClick: () -> Unit,
    onDismiss: () -> Unit,
    title: String = stringResource(R.string.file_permission_dialog_title),
    description: String = stringResource(R.string.file_permission_dialog_desc)
) {
    val context = LocalContext.current
    val layoutDirection = LocalLayoutDirection.current
    val grantFocusRequester = remember { FocusRequester() }

    BackHandler {
        onDismiss()
    }

    LaunchedEffect(Unit) {
        delay(60L)
        runCatching { grantFocusRequester.requestFocus() }
    }

    Dialog(onDismissRequest = onDismiss) {
        CompositionLocalProvider(
            LocalContext provides context,
            LocalConfiguration provides context.resources.configuration,
            LocalLayoutDirection provides layoutDirection
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = TvMidnightBackground.copy(alpha = 0.98f),
                shadowElevation = 24.dp,
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = title,
                        tint = TvAccentGold,
                        modifier = Modifier.size(46.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = title,
                        color = TvTextPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = description,
                        color = TvTextSecondary,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    TvFocusableCard(
                        onClick = onGrantClick,
                        focusRequester = grantFocusRequester,
                        scaleUpRatio = 1.04f,
                        useDefaultBorder = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("dialog_grant_storage_permission_btn")
                    ) { isFocused ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isFocused) TvAccentGold else TvAccentGold.copy(alpha = 0.20f)
                                )
                                .border(
                                    width = if (isFocused) 2.dp else 1.dp,
                                    color = if (isFocused) TvAccentGold else TvAccentGold.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.action_grant_permission),
                                color = if (isFocused) Color.Black else TvTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    TvFocusableCard(
                        onClick = onDismiss,
                        scaleUpRatio = 1.03f,
                        elevation = 0.dp,
                        cardBackgroundColor = Color.Transparent,
                        useDefaultBorder = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("dialog_dismiss_storage_permission_btn")
                    ) { isFocused ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isFocused) Color.White.copy(alpha = 0.18f)
                                    else Color.White.copy(alpha = 0.08f)
                                )
                                .border(
                                    width = if (isFocused) 2.dp else 1.dp,
                                    color = if (isFocused) TvAccentGold else Color.White.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.action_later),
                                color = if (isFocused) TvAccentGold else TvTextSecondary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TvDeviceMediaPickerDialog(
    mediaType: DeviceMediaType,
    allowMultiple: Boolean = false,
    onSingleSelected: (String) -> Unit,
    onMultipleSelected: (List<String>) -> Unit = {},
    onLaunchSystemPicker: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val layoutDirection = LocalLayoutDirection.current

    var isScanning by remember { mutableStateOf(true) }
    var rescanNonce by remember { mutableIntStateOf(0) }
    var allItems by remember { mutableStateOf<List<DeviceMediaItem>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    val selectedUris = remember { mutableStateListOf<String>() }

    val closeBtnFocusRequester = remember { FocusRequester() }
    val searchFocusRequester = remember { FocusRequester() }
    val firstItemFocusRequester = remember { FocusRequester() }
    val emptySystemBtnFocusRequester = remember { FocusRequester() }
    val confirmMultiFocusRequester = remember { FocusRequester() }

    LaunchedEffect(mediaType, rescanNonce) {
        isScanning = true
        allItems = FilePermissionHelper.scanDeviceMediaFiles(context, mediaType)
        isScanning = false
    }

    val filteredItems = remember(allItems, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            allItems
        } else {
            allItems.filter { item ->
                item.displayName.contains(q, ignoreCase = true) ||
                    item.folderPath.contains(q, ignoreCase = true)
            }
        }
    }

    LaunchedEffect(isScanning, rescanNonce) {
        if (isScanning) {
            delay(50L)
            runCatching { closeBtnFocusRequester.requestFocus() }
        } else {
            delay(70L)
            val focused = if (filteredItems.isNotEmpty()) {
                runCatching { firstItemFocusRequester.requestFocus() }.isSuccess
            } else if (onLaunchSystemPicker != null) {
                runCatching { emptySystemBtnFocusRequester.requestFocus() }.isSuccess
            } else {
                runCatching { closeBtnFocusRequester.requestFocus() }.isSuccess
            }
            if (!focused && filteredItems.isNotEmpty()) {
                delay(110L)
                runCatching { firstItemFocusRequester.requestFocus() }
            }
        }
    }

    val headerIcon = when (mediaType) {
        DeviceMediaType.IMAGE -> if (allowMultiple) Icons.Default.PhotoLibrary else Icons.Default.Image
        DeviceMediaType.VIDEO -> Icons.Default.Movie
        DeviceMediaType.AUDIO -> Icons.Default.MusicNote
    }

    val headerTitle = when (mediaType) {
        DeviceMediaType.IMAGE -> if (allowMultiple) {
            stringResource(R.string.media_picker_title_images_multi)
        } else {
            stringResource(R.string.media_picker_title_images)
        }
        DeviceMediaType.VIDEO -> stringResource(R.string.media_picker_title_videos)
        DeviceMediaType.AUDIO -> stringResource(R.string.media_picker_title_audio)
    }

    BackHandler {
        onDismiss()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(
            LocalContext provides context,
            LocalConfiguration provides context.resources.configuration,
            LocalLayoutDirection provides layoutDirection
        ) {
            // Use pointerInput instead of clickable so the backdrop and inner container
            // never register invisible focusable nodes that trap Android TV remote D-Pad focus.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.80f))
                    .pointerInput(Unit) {
                        detectTapGestures { onDismiss() }
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 860.dp)
                        .fillMaxWidth(0.92f)
                        .fillMaxHeight(0.88f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF0E1629))
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
                        .pointerInput(Unit) {
                            detectTapGestures { /* consume background taps inside dialog card */ }
                        }
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusGroup(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(TvAccentGold.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = headerIcon,
                                    contentDescription = headerTitle,
                                    tint = TvAccentGold,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = headerTitle,
                                    color = TvTextPrimary,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isScanning) {
                                        stringResource(R.string.media_picker_searching)
                                    } else {
                                        stringResource(R.string.media_picker_found_count, filteredItems.size)
                                    },
                                    color = TvAccentGold.copy(alpha = 0.88f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (onLaunchSystemPicker != null) {
                                MediaDialogHeaderButton(
                                    icon = Icons.Default.FolderOpen,
                                    label = stringResource(R.string.media_picker_system_picker),
                                    onClick = onLaunchSystemPicker,
                                    modifier = Modifier.testTag("media_picker_system_fallback_btn")
                                )
                            }
                            MediaDialogHeaderButton(
                                icon = Icons.Default.Refresh,
                                label = stringResource(R.string.media_picker_rescan),
                                onClick = { rescanNonce++ },
                                modifier = Modifier.testTag("media_picker_rescan_btn")
                            )
                            MediaDialogHeaderButton(
                                icon = Icons.Default.Close,
                                label = stringResource(R.string.action_close),
                                iconOnly = true,
                                focusRequester = closeBtnFocusRequester,
                                onClick = onDismiss,
                                modifier = Modifier.testTag("media_picker_close_btn")
                            )
                        }
                    }

                    // Search field (D-Pad safe; keyboard opens only on OK/tap)
                    TvTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = stringResource(R.string.media_picker_search_hint),
                        leadingIcon = Icons.Default.Search,
                        imeAction = ImeAction.Search,
                        focusRequester = searchFocusRequester,
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusProperties {
                                up = closeBtnFocusRequester
                                if (filteredItems.isNotEmpty()) {
                                    down = firstItemFocusRequester
                                } else if (onLaunchSystemPicker != null) {
                                    down = emptySystemBtnFocusRequester
                                }
                            }
                            .testTag("media_picker_search_input")
                    )

                    // Main Content
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .focusGroup()
                    ) {
                        when {
                            isScanning -> {
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = TvAccentGold,
                                        strokeWidth = 3.dp,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.media_picker_searching),
                                        color = TvTextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            filteredItems.isEmpty() -> {
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = headerIcon,
                                        contentDescription = null,
                                        tint = TvTextSecondary.copy(alpha = 0.5f),
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.media_picker_empty),
                                        color = TvTextSecondary,
                                        fontSize = 14.sp,
                                        textAlign = TextAlign.Center
                                    )
                                    if (onLaunchSystemPicker != null) {
                                        MediaDialogHeaderButton(
                                            icon = Icons.Default.FolderOpen,
                                            label = stringResource(R.string.media_picker_system_picker),
                                            focusRequester = emptySystemBtnFocusRequester,
                                            onClick = onLaunchSystemPicker,
                                            modifier = Modifier.testTag("media_picker_empty_system_btn")
                                        )
                                    }
                                }
                            }

                            mediaType == DeviceMediaType.IMAGE -> {
                                LazyVerticalGrid(
                                    columns = GridCells.Adaptive(minSize = 165.dp),
                                    contentPadding = PaddingValues(6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .testTag("media_picker_images_grid")
                                ) {
                                    itemsIndexed(filteredItems, key = { _, item -> item.uriString }) { index, item ->
                                        val isSelected = item.uriString in selectedUris
                                        val itemFocusRequester = if (index == 0) {
                                            firstItemFocusRequester
                                        } else {
                                            remember(item.uriString) { FocusRequester() }
                                        }
                                        DeviceImageGridCard(
                                            item = item,
                                            isSelected = isSelected,
                                            showSelectionBadge = allowMultiple,
                                            focusRequester = itemFocusRequester,
                                            onClick = {
                                                if (allowMultiple) {
                                                    if (isSelected) selectedUris.remove(item.uriString)
                                                    else selectedUris.add(item.uriString)
                                                } else {
                                                    onSingleSelected(item.uriString)
                                                }
                                            }
                                        )
                                    }
                                }
                            }

                            mediaType == DeviceMediaType.VIDEO -> {
                                LazyVerticalGrid(
                                    columns = GridCells.Adaptive(minSize = 230.dp),
                                    contentPadding = PaddingValues(6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .testTag("media_picker_videos_grid")
                                ) {
                                    itemsIndexed(filteredItems, key = { _, item -> item.uriString }) { index, item ->
                                        val itemFocusRequester = if (index == 0) {
                                            firstItemFocusRequester
                                        } else {
                                            remember(item.uriString) { FocusRequester() }
                                        }
                                        DeviceVideoGridCard(
                                            item = item,
                                            focusRequester = itemFocusRequester,
                                            onClick = { onSingleSelected(item.uriString) }
                                        )
                                    }
                                }
                            }

                            else -> {
                                LazyColumn(
                                    contentPadding = PaddingValues(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .testTag("media_picker_audio_list")
                                ) {
                                    itemsIndexed(filteredItems, key = { _, item -> item.uriString }) { index, item ->
                                        val itemFocusRequester = if (index == 0) {
                                            firstItemFocusRequester
                                        } else {
                                            remember(item.uriString) { FocusRequester() }
                                        }
                                        DeviceAudioRowCard(
                                            item = item,
                                            focusRequester = itemFocusRequester,
                                            onClick = { onSingleSelected(item.uriString) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Multi-select confirmation bar (when allowMultiple = true)
                    if (allowMultiple) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TvFocusableCard(
                                onClick = {
                                    if (selectedUris.isNotEmpty()) {
                                        onMultipleSelected(selectedUris.toList())
                                    }
                                },
                                focusRequester = confirmMultiFocusRequester,
                                canFocus = selectedUris.isNotEmpty(),
                                shape = RoundedCornerShape(12.dp),
                                scaleUpRatio = 1.04f,
                                useDefaultBorder = false,
                                modifier = Modifier
                                    .height(48.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("media_picker_confirm_multi_btn")
                            ) { isFocused ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            when {
                                                selectedUris.isEmpty() -> Color.White.copy(alpha = 0.06f)
                                                isFocused -> TvAccentGold
                                                else -> TvAccentGold.copy(alpha = 0.85f)
                                            }
                                        )
                                        .border(
                                            width = if (isFocused) 2.dp else 0.dp,
                                            color = if (isFocused) Color.White else Color.Transparent,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .padding(horizontal = 22.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = if (selectedUris.isEmpty()) TvTextSecondary else Color.Black,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.media_picker_confirm_selected, selectedUris.size),
                                        color = if (selectedUris.isEmpty()) TvTextSecondary else Color.Black,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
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

@Composable
private fun MediaDialogHeaderButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester = remember { FocusRequester() },
    iconOnly: Boolean = false
) {
    TvFocusableCard(
        onClick = onClick,
        focusRequester = focusRequester,
        shape = RoundedCornerShape(12.dp),
        scaleUpRatio = 1.05f,
        useDefaultBorder = false,
        modifier = modifier
            .height(48.dp)
            .minimumInteractiveComponentSize()
    ) { isFocused ->
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (isFocused) TvAccentGold else Color(0xFF17223B)
                )
                .border(
                    width = if (isFocused) 2.dp else 1.dp,
                    color = if (isFocused) TvAccentGold else Color.White.copy(alpha = 0.10f),
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = if (iconOnly) 12.dp else 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isFocused) Color.Black else TvTextPrimary,
                modifier = Modifier.size(18.dp)
            )
            if (!iconOnly) {
                Text(
                    text = label,
                    color = if (isFocused) Color.Black else TvTextPrimary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun DeviceImageGridCard(
    item: DeviceMediaItem,
    isSelected: Boolean,
    showSelectionBadge: Boolean,
    focusRequester: FocusRequester = remember { FocusRequester() },
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val sizeText = remember(item.sizeBytes) {
        if (item.sizeBytes > 0L) Formatter.formatShortFileSize(context, item.sizeBytes) else ""
    }

    TvFocusableCard(
        onClick = onClick,
        focusRequester = focusRequester,
        shape = RoundedCornerShape(14.dp),
        scaleUpRatio = 1.04f,
        useDefaultBorder = false,
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
    ) { isFocused ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(
                    when {
                        isFocused -> TvAccentGold.copy(alpha = 0.28f)
                        isSelected -> TvAccentGold.copy(alpha = 0.14f)
                        else -> Color(0xFF131D33)
                    }
                )
                .border(
                    width = when {
                        isFocused -> 3.dp
                        isSelected -> 1.5.dp
                        else -> 1.dp
                    },
                    color = when {
                        isFocused -> TvAccentGold
                        isSelected -> TvAccentGold.copy(alpha = 0.8f)
                        else -> Color.White.copy(alpha = 0.08f)
                    },
                    shape = RoundedCornerShape(14.dp)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .background(Color.Black.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center
            ) {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(Uri.parse(item.uriString))
                        .size(360, 240)
                        .precision(coil.size.Precision.INEXACT)
                        .allowRgb565(true)
                        .crossfade(false)
                        .build(),
                    contentDescription = item.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    error = {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = item.displayName,
                            tint = TvTextSecondary,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                )

                if (showSelectionBadge && isSelected) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = TvAccentGold,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(22.dp)
                            .background(Color.Black.copy(alpha = 0.55f), CircleShape)
                    )
                }
            }

            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                Text(
                    text = item.displayName,
                    color = if (isFocused) TvAccentGold else TvTextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = listOf(item.folderPath, sizeText).filter { it.isNotBlank() }.joinToString(" • "),
                    color = TvTextSecondary,
                    fontSize = 10.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DeviceVideoGridCard(
    item: DeviceMediaItem,
    focusRequester: FocusRequester = remember { FocusRequester() },
    onClick: () -> Unit
) {
    val context = LocalContext.current
    var thumbBitmap by remember(item.uriString) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(item.uriString) {
        thumbBitmap = FilePermissionHelper.loadVideoThumbnailBitmap(context, item.uriString)
    }

    val durationText = remember(item.durationMs) { formatMediaDuration(item.durationMs) }
    val sizeText = remember(item.sizeBytes) {
        if (item.sizeBytes > 0L) Formatter.formatShortFileSize(context, item.sizeBytes) else ""
    }

    TvFocusableCard(
        onClick = onClick,
        focusRequester = focusRequester,
        shape = RoundedCornerShape(14.dp),
        scaleUpRatio = 1.04f,
        useDefaultBorder = false,
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
    ) { isFocused ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(if (isFocused) TvAccentGold.copy(alpha = 0.24f) else Color(0xFF131D33))
                .border(
                    width = if (isFocused) 3.dp else 1.dp,
                    color = if (isFocused) TvAccentGold else Color.White.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(14.dp)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color(0xFF080D18)),
                contentAlignment = Alignment.Center
            ) {
                val bmp = thumbBitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = item.displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Movie,
                        contentDescription = item.displayName,
                        tint = TvAccentBlue,
                        modifier = Modifier.size(34.dp)
                    )
                }

                if (durationText.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.Black.copy(alpha = 0.72f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = durationText,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(
                    text = item.displayName,
                    color = if (isFocused) TvAccentGold else TvTextPrimary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = listOf(item.folderPath, sizeText).filter { it.isNotBlank() }.joinToString(" • "),
                    color = TvTextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DeviceAudioRowCard(
    item: DeviceMediaItem,
    focusRequester: FocusRequester = remember { FocusRequester() },
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val durationText = remember(item.durationMs) { formatMediaDuration(item.durationMs) }
    val sizeText = remember(item.sizeBytes) {
        if (item.sizeBytes > 0L) Formatter.formatShortFileSize(context, item.sizeBytes) else ""
    }

    TvFocusableCard(
        onClick = onClick,
        focusRequester = focusRequester,
        shape = RoundedCornerShape(14.dp),
        scaleUpRatio = 1.02f,
        useDefaultBorder = false,
        modifier = Modifier
            .fillMaxWidth()
            .height(62.dp)
            .minimumInteractiveComponentSize()
    ) { isFocused ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(14.dp))
                .background(if (isFocused) TvAccentGold.copy(alpha = 0.24f) else Color(0xFF131D33))
                .border(
                    width = if (isFocused) 2.5.dp else 1.dp,
                    color = if (isFocused) TvAccentGold else Color.White.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(14.dp)
                )
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(TvAccentGold.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = item.displayName,
                    tint = TvAccentGold,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.displayName,
                    color = TvTextPrimary,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = listOf(item.folderPath, durationText, sizeText)
                        .filter { it.isNotBlank() }
                        .joinToString(" • "),
                    color = TvTextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun formatMediaDuration(durationMs: Long): String {
    if (durationMs <= 0L) return ""
    val totalSec = durationMs / 1000L
    val hours = totalSec / 3600L
    val minutes = (totalSec % 3600L) / 60L
    val seconds = totalSec % 60L
    return if (hours > 0L) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}
