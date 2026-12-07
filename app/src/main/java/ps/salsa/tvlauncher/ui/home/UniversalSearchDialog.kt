package ps.salsa.tvlauncher.ui.home

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.data.model.AppItem
import ps.salsa.tvlauncher.data.model.AppSection
import ps.salsa.tvlauncher.data.model.IptvChannel
import ps.salsa.tvlauncher.ui.common.BookmarkTileImage
import ps.salsa.tvlauncher.ui.common.TvFocusableCard
import ps.salsa.tvlauncher.ui.common.TvTextField
import ps.salsa.tvlauncher.ui.common.drawableToBitmapSafe
import ps.salsa.tvlauncher.ui.theme.TvAccentBlue
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvAccentRed
import ps.salsa.tvlauncher.ui.theme.TvMidnightBackground
import ps.salsa.tvlauncher.ui.theme.TvTextPrimary
import ps.salsa.tvlauncher.ui.theme.TvTextSecondary
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sin

private enum class SearchFilter {
    ALL, APPS, WEB, GAMES, CHANNELS
}

private enum class VoiceSystemAction {
    OPEN_SETTINGS, OPEN_IPTV
}

private data class ParsedVoiceQuery(
    val effectiveQuery: String,
    val isActionCommand: Boolean,
    val systemAction: VoiceSystemAction? = null
)

private fun parseSmartVoiceQuery(raw: String): ParsedVoiceQuery {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return ParsedVoiceQuery("", false, null)

    val normalized = trimmed.lowercase(Locale.getDefault())
    val prefixes = listOf(
        "افتح لي ", "شغل لي ", "شغلي ", "افتح ", "شغّل ", "شغل ", "ابغى ", "أبغى ", "قناة ", "قناه ",
        "open ", "launch ", "start ", "play ", "watch ", "go to ", "channel ",
        "öffne ", "starte ", "spiele ", "zeige ", "sender ",
        "abrir ", "abre ", "iniciar ", "reproduzir ", "canal ",
        "aç ", "başlat ", "oynat ", "kanal ",
        "buka ", "putar ", "jalankan ", "saluran ",
        "کھولیں ", "کھولو ", "چلائیں ", "چلاؤ ", "چینل ",
        "باز کن ", "پخش کن ", "اجرا کن ", "کانال ", "شبکه ",
        "otwórz ", "uruchom ", "włącz ", "kanał ",
        "openen ", "speel ", "bekijk ", "kanaal ",
        "mở ", "phát ", "chạy ", "kênh ",
        "เปิด", "เล่น", "ช่อง",
        "άνοιξε ", "παίξε ", "κανάλι ",
        "打开", "播放", "启动", "观看", "频道",
        "開いて", "再生", "起動", "チャンネル",
        "열어 ", "실행 ", "재생 ", "틀어 ", "채널 ",
        "खोलो ", "चलाओ ", "देखो ", "चैनल "
    )

    var cleaned = trimmed
    var isAction = false
    for (prefix in prefixes) {
        if (normalized.startsWith(prefix)) {
            cleaned = trimmed.substring(prefix.length).trim()
            isAction = true
            break
        }
    }

    val sysAction = when {
        ps.salsa.tvlauncher.util.SmartSearchMatcher.isSettingsCommandQuery(cleaned) ->
            VoiceSystemAction.OPEN_SETTINGS
        ps.salsa.tvlauncher.util.SmartSearchMatcher.isIptvCommandQuery(cleaned) ->
            VoiceSystemAction.OPEN_IPTV
        else -> null
    }

    return ParsedVoiceQuery(
        effectiveQuery = cleaned.ifBlank { trimmed },
        isActionCommand = isAction || sysAction != null,
        systemAction = sysAction
    )
}

@Composable
fun UniversalSearchDialog(
    apps: List<AppItem>,
    channels: List<IptvChannel>,
    autoStartVoice: Boolean = false,
    voiceTriggerTick: Int = 0,
    onSelectApp: (AppItem) -> Unit,
    onSelectChannel: (IptvChannel) -> Unit,
    onOpenSettings: () -> Unit = {},
    isSettingsAllowed: Boolean = true,
    onOpenIptv: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var partialVoiceText by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(SearchFilter.ALL) }
    var isListening by remember { mutableStateOf(false) }
    var voiceStatusMessage by remember { mutableStateOf<String?>(null) }
    var voiceRmsLevel by remember { mutableFloatStateOf(0f) }

    val micButtonFocusRequester = remember { FocusRequester() }
    val speechRecognizerRef = remember { mutableStateOf<SpeechRecognizer?>(null) }

    val listeningPromptText = stringResource(R.string.voice_search_listening)
    val speakNowHintText = stringResource(R.string.voice_search_speak_now)
    val noSpeechErrorText = stringResource(R.string.voice_search_try_again)
    val micPermissionDeniedText = stringResource(R.string.voice_search_permission_needed)

    var wasVoiceResult by remember { mutableStateOf(false) }
    var autoLaunchCancelled by remember { mutableStateOf(false) }
    val currentConfig = LocalConfiguration.current
    var hasTriedFallbackActivity by remember { mutableStateOf(false) }
    var busyRetryCount by remember { mutableStateOf(0) }
    var sessionStartTimeMs by remember { mutableStateOf(0L) }

    fun resolveSpeechServiceComponent(): android.content.ComponentName? {
        return try {
            val pm = context.packageManager
            val services = pm.queryIntentServices(Intent("android.speech.RecognitionService"), 0)
            val preferredPackages = listOf(
                "com.google.android.katniss",
                "com.google.android.tts",
                "com.google.android.googlequicksearchbox",
                "com.google.android.as"
            )
            val chosen = services.firstOrNull { info ->
                preferredPackages.any { pref -> info.serviceInfo?.packageName?.equals(pref, ignoreCase = true) == true }
            } ?: services.firstOrNull()
            chosen?.serviceInfo?.let { si ->
                android.content.ComponentName(si.packageName, si.name)
            }
        } catch (_: Exception) {
            null
        }
    }

    fun resolveSpeechLocaleTag(): String {
        val configLocale = if (!currentConfig.locales.isEmpty) currentConfig.locales[0] else Locale.getDefault()
        val lang = configLocale.language.lowercase(Locale.ROOT)
        return when (lang) {
            "ar" -> "ar-SA"
            "en" -> "en-US"
            "de" -> "de-DE"
            "fr" -> "fr-FR"
            "es" -> "es-ES"
            "it" -> "it-IT"
            "pt" -> "pt-BR"
            "ru" -> "ru-RU"
            "tr" -> "tr-TR"
            "pl" -> "pl-PL"
            "nl" -> "nl-NL"
            "el" -> "el-GR"
            "in", "id" -> "id-ID"
            "vi" -> "vi-VN"
            "th" -> "th-TH"
            "zh" -> "zh-CN"
            "ja" -> "ja-JP"
            "ko" -> "ko-KR"
            "hi" -> "hi-IN"
            "ur" -> "ur-PK"
            "fa" -> "fa-IR"
            else -> configLocale.toLanguageTag().ifBlank { "ar-SA" }
        }
    }

    // System RecognizerIntent activity fallback for Android TV boxes without direct service binding
    val fallbackVoiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isListening = false
        voiceRmsLevel = 0f
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val best = matches?.firstOrNull()
            if (!best.isNullOrBlank()) {
                autoLaunchCancelled = false
                wasVoiceResult = true
                query = best
                partialVoiceText = ""
                voiceStatusMessage = null
            }
        }
    }

    fun destroyActiveRecognizer() {
        try {
            speechRecognizerRef.value?.let { rec ->
                try { rec.stopListening() } catch (_: Exception) {}
                try { rec.cancel() } catch (_: Exception) {}
                try { rec.destroy() } catch (_: Exception) {}
            }
        } catch (_: Exception) {}
        speechRecognizerRef.value = null
    }

    fun stopVoiceRecognition() {
        isListening = false
        voiceRmsLevel = 0f
        destroyActiveRecognizer()
    }

    fun launchSystemVoiceActivity(localeTag: String) {
        try {
            destroyActiveRecognizer()
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
                putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
                putExtra(RecognizerIntent.EXTRA_PROMPT, speakNowHintText)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            }
            fallbackVoiceLauncher.launch(intent)
        } catch (_: Exception) {
            isListening = false
            voiceRmsLevel = 0f
            voiceStatusMessage = noSpeechErrorText
        }
    }

    fun startVoiceRecognitionInternal(isRetry: Boolean = false) {
        if (!isRetry) {
            partialVoiceText = ""
            busyRetryCount = 0
            hasTriedFallbackActivity = false
        }
        voiceStatusMessage = listeningPromptText
        isListening = true
        voiceRmsLevel = 0.25f
        sessionStartTimeMs = System.currentTimeMillis()

        val localeTag = resolveSpeechLocaleTag()

        try {
            // Always destroy any previous recognizer instance first to avoid ERROR_RECOGNIZER_BUSY / stuck audio input on Android TV
            destroyActiveRecognizer()

            val serviceComponent = resolveSpeechServiceComponent()
            val canUseDirectRecognizer = SpeechRecognizer.isRecognitionAvailable(context) || serviceComponent != null

            if (canUseDirectRecognizer) {
                val recognizer = try {
                    if (serviceComponent != null) {
                        SpeechRecognizer.createSpeechRecognizer(context, serviceComponent)
                    } else {
                        SpeechRecognizer.createSpeechRecognizer(context)
                    }
                } catch (_: Exception) {
                    SpeechRecognizer.createSpeechRecognizer(context)
                }
                speechRecognizerRef.value = recognizer

                val recognizerIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
                    putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
                    putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
                    // Give Android TV Bluetooth/USB remote mics enough time to open the audio channel
                    putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 3500L)
                    putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2200L)
                    putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1800L)
                }

                recognizer.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        isListening = true
                        voiceStatusMessage = speakNowHintText
                    }

                    override fun onBeginningOfSpeech() {
                        isListening = true
                        voiceStatusMessage = listeningPromptText
                    }

                    override fun onRmsChanged(rmsdB: Float) {
                        // Normalize RMS dB (-2..12) to 0.08..1.0 for smooth wave animation
                        val normalized = ((rmsdB + 2f) / 12f).coerceIn(0.08f, 1f)
                        voiceRmsLevel = normalized
                    }

                    override fun onBufferReceived(buffer: ByteArray?) {}

                    override fun onEndOfSpeech() {
                        // Keep visual state responsive until onResults or onError arrives
                        voiceRmsLevel = 0.12f
                    }

                    override fun onError(error: Int) {
                        val elapsedMs = System.currentTimeMillis() - sessionStartTimeMs
                        val isInstantMicOrBusyGlitch =
                            error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY ||
                                error == SpeechRecognizer.ERROR_CLIENT ||
                                error == SpeechRecognizer.ERROR_AUDIO ||
                                ((error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT) && elapsedMs < 1100L)

                        // If the TV remote mic or recognition service was busy/initializing, automatically retry once after 250ms
                        if (isInstantMicOrBusyGlitch && partialVoiceText.isBlank() && busyRetryCount < 1) {
                            busyRetryCount++
                            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                startVoiceRecognitionInternal(isRetry = true)
                            }, 250L)
                            return
                        }

                        val isServiceBindingFailure = error == SpeechRecognizer.ERROR_CLIENT ||
                            error == SpeechRecognizer.ERROR_AUDIO ||
                            error == SpeechRecognizer.ERROR_SERVER ||
                            error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY ||
                            error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ||
                            error == 11 || // ERROR_SERVER_DISCONNECTED
                            error == 12 || // ERROR_LANGUAGE_NOT_SUPPORTED
                            error == 13    // ERROR_LANGUAGE_UNAVAILABLE
                        if (isServiceBindingFailure && partialVoiceText.isBlank() && !hasTriedFallbackActivity) {
                            hasTriedFallbackActivity = true
                            launchSystemVoiceActivity(localeTag)
                            return
                        }
                        isListening = false
                        voiceRmsLevel = 0f
                        if (partialVoiceText.isNotBlank()) {
                            autoLaunchCancelled = false
                            wasVoiceResult = true
                            query = partialVoiceText
                            partialVoiceText = ""
                            voiceStatusMessage = null
                        } else {
                            voiceStatusMessage = noSpeechErrorText
                        }
                    }

                    override fun onResults(results: Bundle?) {
                        isListening = false
                        voiceRmsLevel = 0f
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val spoken = matches?.firstOrNull { it.isNotBlank() }
                        if (!spoken.isNullOrBlank()) {
                            autoLaunchCancelled = false
                            wasVoiceResult = true
                            query = spoken
                            partialVoiceText = ""
                            voiceStatusMessage = null
                        } else if (partialVoiceText.isNotBlank()) {
                            autoLaunchCancelled = false
                            wasVoiceResult = true
                            query = partialVoiceText
                            partialVoiceText = ""
                            voiceStatusMessage = null
                        } else {
                            voiceStatusMessage = noSpeechErrorText
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val partial = partialResults
                            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull { it.isNotBlank() }
                        if (!partial.isNullOrBlank()) {
                            partialVoiceText = partial
                            query = partial
                        }
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })

                recognizer.startListening(recognizerIntent)
            } else {
                // Fallback to system speech recognition activity
                hasTriedFallbackActivity = true
                launchSystemVoiceActivity(localeTag)
            }
        } catch (_: Exception) {
            hasTriedFallbackActivity = true
            launchSystemVoiceActivity(localeTag)
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceRecognitionInternal()
        } else {
            isListening = false
            voiceStatusMessage = micPermissionDeniedText
        }
    }

    fun triggerVoiceSearch(forceStart: Boolean = false) {
        if (isListening && !forceStart) {
            stopVoiceRecognition()
            voiceStatusMessage = null
        } else {
            val hasPerm = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPerm) {
                startVoiceRecognitionInternal()
            } else {
                audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            destroyActiveRecognizer()
        }
    }

    // Automatically start listening if opened via Voice Search remote button or voiceTriggerTick increments
    LaunchedEffect(autoStartVoice, voiceTriggerTick) {
        if (autoStartVoice) {
            delay(100)
            try {
                micButtonFocusRequester.requestFocus()
            } catch (_: Exception) {}
            triggerVoiceSearch(forceStart = true)
        }
    }

    val parsedVoice = remember(query) { parseSmartVoiceQuery(query) }
    val effectiveQuery = parsedVoice.effectiveQuery

    val filteredApps = remember(apps, effectiveQuery, filter) {
        if (filter == SearchFilter.CHANNELS) emptyList()
        else {
            val categoryApps = apps.filter { app ->
                when (filter) {
                    SearchFilter.APPS -> app.section == AppSection.APPS
                    SearchFilter.WEB -> app.section == AppSection.WEB
                    SearchFilter.GAMES -> app.section == AppSection.GAMES
                    else -> true
                }
            }
            if (effectiveQuery.isBlank()) {
                categoryApps
            } else {
                categoryApps
                    .mapNotNull { app ->
                        val score = ps.salsa.tvlauncher.util.SmartSearchMatcher.scoreAppMatch(app, effectiveQuery)
                        if (score > 0) app to score else null
                    }
                    .sortedByDescending { it.second }
                    .map { it.first }
            }
        }
    }

    val filteredChannels = remember(channels, effectiveQuery, filter) {
        if (filter == SearchFilter.APPS || filter == SearchFilter.WEB || filter == SearchFilter.GAMES) emptyList()
        else if (effectiveQuery.isBlank()) {
            channels.take(60)
        } else {
            channels
                .mapNotNull { ch ->
                    val score = ps.salsa.tvlauncher.util.SmartSearchMatcher.scoreChannelMatch(ch, effectiveQuery)
                    if (score > 0) ch to score else null
                }
                .sortedByDescending { it.second }
                .take(60)
                .map { it.first }
        }
    }

    val totalMatches = filteredApps.size + filteredChannels.size
    val pendingVoiceTargetLabel: String? = remember(
        wasVoiceResult,
        autoLaunchCancelled,
        isListening,
        parsedVoice,
        filteredApps,
        filteredChannels
    ) {
        if (!wasVoiceResult || autoLaunchCancelled || isListening) return@remember null
        when {
            parsedVoice.systemAction == VoiceSystemAction.OPEN_SETTINGS && isSettingsAllowed -> "Settings"
            parsedVoice.systemAction == VoiceSystemAction.OPEN_IPTV -> "IPTV"
            parsedVoice.isActionCommand && filteredApps.size == 1 && filteredChannels.isEmpty() -> filteredApps[0].label
            parsedVoice.isActionCommand && filteredChannels.size == 1 && filteredApps.isEmpty() -> filteredChannels[0].name
            totalMatches == 1 && filteredApps.size == 1 -> filteredApps[0].label
            totalMatches == 1 && filteredChannels.size == 1 -> filteredChannels[0].name
            else -> null
        }
    }

    LaunchedEffect(pendingVoiceTargetLabel, wasVoiceResult, autoLaunchCancelled, isListening) {
        if (pendingVoiceTargetLabel != null) {
            delay(950L)
            if (wasVoiceResult && !autoLaunchCancelled && !isListening) {
                when {
                    parsedVoice.systemAction == VoiceSystemAction.OPEN_SETTINGS && isSettingsAllowed -> {
                        onDismiss()
                        onOpenSettings()
                    }
                    parsedVoice.systemAction == VoiceSystemAction.OPEN_IPTV -> {
                        onDismiss()
                        onOpenIptv()
                    }
                    filteredApps.size == 1 && filteredChannels.isEmpty() -> {
                        val target = filteredApps[0]
                        onDismiss()
                        onSelectApp(target)
                    }
                    filteredChannels.size == 1 && filteredApps.isEmpty() -> {
                        val target = filteredChannels[0]
                        onDismiss()
                        onSelectChannel(target)
                    }
                }
            }
        }
    }

    val quickKeys = remember {
        listOf(
            "A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M",
            "N", "O", "P", "Q", "R", "S", "T", "U", "V", "W", "X", "Y", "Z",
            "ا", "ب", "ت", "ج", "ح", "د", "ر", "س", "ش", "ص", "ع", "ف", "ق", "ك", "ل", "م", "ن", "ه", "و", "ي",
            "0", "1", "2", "3", "4", "5", "6", "7", "8", "9"
        )
    }

    val dialogContext = LocalContext.current
    val currentLayoutDirection = androidx.compose.ui.platform.LocalLayoutDirection.current
    val currentConfiguration = androidx.compose.ui.platform.LocalConfiguration.current

    Dialog(
        onDismissRequest = {
            stopVoiceRecognition()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(
            LocalContext provides dialogContext,
            androidx.compose.ui.platform.LocalConfiguration provides currentConfiguration,
            androidx.compose.ui.platform.LocalLayoutDirection provides currentLayoutDirection
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color(0xFF0B1222).copy(alpha = 0.95f),
                shadowElevation = 20.dp,
                modifier = Modifier
                    .width(880.dp)
                    .height(575.dp)
                    .padding(16.dp)
                    .onKeyEvent { keyEvent ->
                    val native = keyEvent.nativeKeyEvent
                    val isVoiceKey = native.keyCode == android.view.KeyEvent.KEYCODE_VOICE_ASSIST ||
                            native.keyCode == android.view.KeyEvent.KEYCODE_SEARCH ||
                            native.keyCode == android.view.KeyEvent.KEYCODE_ASSIST
                    if (isVoiceKey) {
                        if (keyEvent.type == KeyEventType.KeyDown && native.repeatCount == 0) {
                            triggerVoiceSearch()
                        }
                        true
                    } else false
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                // Header & Search Bar Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Voice Search Microphone Button with Pulsing Ring
                    VoiceMicTriggerButton(
                        isListening = isListening,
                        focusRequester = micButtonFocusRequester,
                        onClick = { triggerVoiceSearch() }
                    )

                    TvTextField(
                        value = query,
                        onValueChange = {
                            wasVoiceResult = false
                            autoLaunchCancelled = true
                            query = it
                            if (isListening) stopVoiceRecognition()
                        },
                        placeholder = if (isListening) {
                            stringResource(R.string.voice_search_speak_now)
                        } else {
                            stringResource(R.string.universal_search_hint)
                        },
                        leadingIcon = Icons.Default.Search,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                    )

                    // Backspace button
                    TvFocusableCard(
                        onClick = {
                            wasVoiceResult = false
                            if (query.isNotEmpty()) query = query.dropLast(1)
                        },
                        modifier = Modifier.size(48.dp)
                    ) { isFocused ->
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                            contentDescription = stringResource(R.string.action_delete),
                            tint = if (isFocused) TvAccentGold else TvTextPrimary,
                            modifier = Modifier.align(Alignment.Center).size(20.dp)
                        )
                    }

                    // Close button
                    TvFocusableCard(
                        onClick = {
                            stopVoiceRecognition()
                            onDismiss()
                        },
                        modifier = Modifier.size(48.dp)
                    ) { isFocused ->
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.action_cancel),
                            tint = if (isFocused) TvAccentGold else TvTextPrimary,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }

                // Animated Voice Listening Visualizer Stage
                AnimatedVisibility(
                    visible = isListening || voiceStatusMessage != null,
                    enter = fadeIn(tween(220)) + expandVertically(tween(250)),
                    exit = fadeOut(tween(180)) + shrinkVertically(tween(220))
                ) {
                    VoiceListeningStageBanner(
                        isListening = isListening,
                        rmsLevel = voiceRmsLevel,
                        statusText = voiceStatusMessage ?: stringResource(R.string.voice_search_listening),
                        liveTranscript = partialVoiceText.ifBlank { query },
                        onStopClick = {
                            stopVoiceRecognition()
                            voiceStatusMessage = null
                        },
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }

                // Smart Voice Command Auto-Launch Countdown Banner
                AnimatedVisibility(
                    visible = pendingVoiceTargetLabel != null,
                    enter = fadeIn(tween(180)) + expandVertically(tween(200)),
                    exit = fadeOut(tween(150)) + shrinkVertically(tween(160))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(TvAccentGold.copy(alpha = 0.16f))
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${stringResource(R.string.voice_command_opening)}: ${pendingVoiceTargetLabel.orEmpty()}",
                            color = TvAccentGold,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        TvFocusableCard(
                            onClick = { autoLaunchCancelled = true },
                            shape = RoundedCornerShape(10.dp),
                            cardBackgroundColor = Color.White.copy(alpha = 0.12f)
                        ) { isFocused ->
                            Text(
                                text = stringResource(R.string.action_cancel),
                                color = if (isFocused) TvAccentGold else TvTextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // D-Pad Quick Character Bar
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    item {
                        TvFocusableCard(
                            onClick = {
                                query = ""
                                partialVoiceText = ""
                            },
                            scaleUpRatio = 1.06f,
                            modifier = Modifier.height(34.dp)
                        ) { isFocused ->
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (isFocused) TvAccentGold else Color(0xFF1E293B),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.action_reset),
                                    color = if (isFocused) Color.Black else TvAccentGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    item {
                        TvFocusableCard(
                            onClick = { query += " " },
                            scaleUpRatio = 1.06f,
                            modifier = Modifier.height(34.dp)
                        ) { isFocused ->
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (isFocused) TvAccentGold else Color(0xFF1E293B),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "␣",
                                    color = if (isFocused) Color.Black else TvTextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    items(quickKeys, key = { it }) { ch ->
                        TvFocusableCard(
                            onClick = { query += ch },
                            scaleUpRatio = 1.08f,
                            modifier = Modifier.size(34.dp)
                        ) { isFocused ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        if (isFocused) TvAccentGold else Color(0xFF1E293B),
                                        RoundedCornerShape(8.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = ch,
                                    color = if (isFocused) Color.Black else TvTextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Filter Chips Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val filters = listOf(
                        SearchFilter.ALL to stringResource(R.string.universal_search_all),
                        SearchFilter.APPS to stringResource(R.string.title_apps),
                        SearchFilter.WEB to stringResource(R.string.title_web),
                        SearchFilter.GAMES to stringResource(R.string.title_games),
                        SearchFilter.CHANNELS to stringResource(R.string.iptv_title)
                    )
                    filters.forEach { (f, title) ->
                        val isSelected = (filter == f)
                        TvFocusableCard(
                            onClick = { filter = f },
                            scaleUpRatio = 1.04f,
                            useDefaultBorder = false,
                            modifier = Modifier.height(36.dp)
                        ) { isFocused ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        when {
                                            isFocused -> TvAccentGold
                                            isSelected -> TvAccentGold.copy(alpha = 0.22f)
                                            else -> Color(0xFF152036).copy(alpha = 0.72f)
                                        },
                                        RoundedCornerShape(18.dp)
                                    )
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = title,
                                    color = if (isFocused) Color.Black else if (isSelected) TvAccentGold else TvTextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Results Grid
                if (filteredApps.isEmpty() && filteredChannels.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.iptv_empty),
                            color = TvTextSecondary,
                            fontSize = 15.sp
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 190.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(filteredApps, key = { "app_${it.packageName}" }) { app ->
                            SearchResultAppTile(
                                app = app,
                                onClick = {
                                    stopVoiceRecognition()
                                    onDismiss()
                                    onSelectApp(app)
                                }
                            )
                        }
                        items(filteredChannels, key = { "ch_${it.id}" }) { ch ->
                            SearchResultChannelTile(
                                channel = ch,
                                onClick = {
                                    stopVoiceRecognition()
                                    onDismiss()
                                    onSelectChannel(ch)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
}

@Composable
private fun VoiceMicTriggerButton(
    isListening: Boolean,
    focusRequester: FocusRequester,
    onClick: () -> Unit
) {
    TvFocusableCard(
        onClick = onClick,
        focusRequester = focusRequester,
        scaleUpRatio = 1.08f,
        useDefaultBorder = false,
        modifier = Modifier.size(54.dp)
    ) { isFocused ->
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (isListening) {
                VoiceMicPulseCanvas()
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isListening -> TvAccentRed
                            isFocused -> TvAccentGold
                            else -> Color(0xFF162136)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = stringResource(R.string.voice_search_button),
                    tint = if (isListening) Color.White else if (isFocused) Color.Black else TvAccentGold,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun VoiceMicPulseCanvas() {
    val shouldAnimate = ps.salsa.tvlauncher.ui.common.rememberShouldAnimateAmbient()
    val pulseRadiusState = if (shouldAnimate) {
        val infiniteTransition = rememberInfiniteTransition(label = "mic_pulse")
        infiniteTransition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.38f,
            animationSpec = infiniteRepeatable(
                animation = tween(750, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse_radius"
        )
    } else {
        remember { androidx.compose.runtime.mutableFloatStateOf(1.12f) }
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        val r = (size.minDimension / 2f) * pulseRadiusState.value
        drawCircle(
            color = TvAccentRed.copy(alpha = 0.28f),
            radius = r
        )
        drawCircle(
            color = TvAccentGold.copy(alpha = 0.45f),
            radius = r * 0.85f,
            style = Stroke(width = 2.dp.toPx())
        )
    }
}

@Composable
private fun VoiceListeningStageBanner(
    isListening: Boolean,
    rmsLevel: Float,
    statusText: String,
    liveTranscript: String,
    onStopClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedRmsState = animateFloatAsState(
        targetValue = if (isListening) rmsLevel.coerceAtLeast(0.22f) else 0.05f,
        animationSpec = tween(120),
        label = "animated_rms"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(82.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF131D33).copy(alpha = 0.88f))
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: Pulsing Microphone Orb + Concentric Ripples
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier.size(58.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isListening) {
                    VoiceStageRippleCanvas(animatedRmsState = animatedRmsState)
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (isListening) TvAccentRed else Color(0xFF334155)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Default.Mic else Icons.Default.MicOff,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isListening) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(TvAccentRed)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = statusText,
                        color = TvAccentGold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = if (liveTranscript.isNotBlank()) {
                        "\"$liveTranscript\""
                    } else {
                        stringResource(R.string.voice_search_example_hint)
                    },
                    color = if (liveTranscript.isNotBlank()) TvTextPrimary else TvTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = if (liveTranscript.isNotBlank()) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Center-Right: Multi-bar Real-Time Equalizer Sound Waves (draw-phase only)
        if (isListening) {
            VoiceStageEqualizerCanvas(animatedRmsState = animatedRmsState)
        }

        // Stop / Toggle button
        TvFocusableCard(
            onClick = onStopClick,
            scaleUpRatio = 1.05f,
            modifier = Modifier.height(38.dp)
        ) { isFocused ->
            Box(
                modifier = Modifier
                    .background(
                        if (isFocused) TvAccentGold else Color.White.copy(alpha = 0.12f),
                        RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    color = if (isFocused) Color.Black else TvTextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun VoiceStageRippleCanvas(
    animatedRmsState: State<Float>
) {
    val shouldAnimate = ps.salsa.tvlauncher.ui.common.rememberShouldAnimateAmbient()
    val ringScaleState = if (shouldAnimate) {
        val infiniteTransition = rememberInfiniteTransition(label = "voice_stage_ripple")
        infiniteTransition.animateFloat(
            initialValue = 0.72f,
            targetValue = 1.48f,
            animationSpec = infiniteRepeatable(
                animation = tween(1050, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ring_scale"
        )
    } else {
        remember { androidx.compose.runtime.mutableFloatStateOf(1.0f) }
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        val ringScale = ringScaleState.value
        val rms = animatedRmsState.value
        val baseRadius = (size.minDimension / 2f) * 0.78f
        val progress = ((ringScale - 0.72f) / 0.76f).coerceIn(0f, 1f)
        val alpha1 = (1f - progress) * 0.55f
        drawCircle(
            color = TvAccentRed.copy(alpha = alpha1),
            radius = baseRadius * (ringScale + rms * 0.25f),
            style = Stroke(width = 2.dp.toPx())
        )
        val secondProgress = (progress + 0.5f) % 1f
        val secondScale = 0.72f + secondProgress * 0.76f
        val alpha2 = (1f - secondProgress) * 0.45f
        drawCircle(
            color = TvAccentGold.copy(alpha = alpha2),
            radius = baseRadius * (secondScale + rms * 0.2f),
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
}

@Composable
private fun VoiceStageEqualizerCanvas(
    animatedRmsState: State<Float>
) {
    val shouldAnimate = ps.salsa.tvlauncher.ui.common.rememberShouldAnimateAmbient()
    val wavePhaseState = if (shouldAnimate) {
        val infiniteTransition = rememberInfiniteTransition(label = "voice_stage_eq")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * Math.PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "wave_phase"
        )
    } else {
        remember { androidx.compose.runtime.mutableFloatStateOf(0.8f) }
    }
    Canvas(
        modifier = Modifier
            .width(140.dp)
            .height(44.dp)
            .padding(horizontal = 8.dp)
    ) {
        val wavePhase = wavePhaseState.value
        val rms = animatedRmsState.value
        val barCount = 11
        val gap = 5.dp.toPx()
        val barWidth = ((size.width - gap * (barCount - 1)) / barCount).coerceAtLeast(3f)
        val centerY = size.height / 2f
        val maxHalfHeight = size.height * 0.46f

        for (i in 0 until barCount) {
            val normCenter = 1f - kotlin.math.abs((i - (barCount - 1) / 2f) / ((barCount - 1) / 2f))
            val wave = (kotlin.math.sin(wavePhase + i * 0.65f) * 0.5f + 0.5f)
            val amplitude = (0.18f + (0.32f + rms * 0.68f) * wave * (0.45f + normCenter * 0.55f))
                .coerceIn(0.14f, 1f)
            val barH = maxHalfHeight * 2f * amplitude
            val x = i * (barWidth + gap)
            val barColor = if (i % 2 == 0) TvAccentGold else TvAccentRed
            drawRoundRect(
                color = barColor.copy(alpha = 0.72f + normCenter * 0.28f),
                topLeft = Offset(x, centerY - barH / 2f),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
private fun SearchResultAppTile(
    app: AppItem,
    onClick: () -> Unit
) {
    TvFocusableCard(
        onClick = onClick,
        scaleUpRatio = 1.04f,
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
    ) { isFocused ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isFocused) TvAccentGold.copy(alpha = 0.25f) else Color(0xFF1E293B).copy(alpha = 0.65f),
                    RoundedCornerShape(14.dp)
                )
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val preDecodedBmp = app.iconBitmap ?: app.bannerBitmap
            val fallbackIconBmp = if (preDecodedBmp == null) {
                remember(app.icon, app.banner) {
                    (app.icon ?: app.banner)?.let { drawableToBitmapSafe(it).asImageBitmap() }
                }
            } else {
                null
            }
            val displayBitmap = preDecodedBmp ?: fallbackIconBmp
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                when (app.packageName) {
                    "com.minidownloader.portal" -> ps.salsa.tvlauncher.ui.common.LocalizedDownloaderTileBanner(
                        label = app.label,
                        compact = true,
                        modifier = Modifier.fillMaxSize()
                    )
                    "com.bookmark.preset_youtube.portal" -> ps.salsa.tvlauncher.ui.common.LocalizedYouTubeTileBanner(
                        label = app.label,
                        compact = true,
                        modifier = Modifier.fillMaxSize()
                    )
                    "ps.salsa.store.portal" -> Image(painterResource(R.drawable.ic_salsa_store_banner), "Salsa Store", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    else -> {
                        if (displayBitmap != null) {
                            Image(
                                bitmap = displayBitmap,
                                contentDescription = app.label,
                                modifier = Modifier.size(34.dp),
                                contentScale = ContentScale.Fit
                            )
                        } else if (!app.bookmarkIconUrl.isNullOrBlank()) {
                            BookmarkTileImage(
                                iconUrl = app.bookmarkIconUrl,
                                contentDescription = app.label,
                                modifier = Modifier.fillMaxSize(),
                                iconVerticalPadding = 3.dp,
                                iconHorizontalPadding = 3.dp
                            )
                        } else {
                            Icon(
                                imageVector = when (app.section) {
                                    AppSection.GAMES -> Icons.Default.SportsEsports
                                    AppSection.WEB -> Icons.Default.Language
                                    AppSection.APPS -> Icons.Default.Apps
                                },
                                contentDescription = null,
                                tint = TvAccentGold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.label,
                    color = TvTextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when (app.section) {
                        AppSection.GAMES -> stringResource(R.string.title_games)
                        AppSection.WEB -> stringResource(R.string.title_web)
                        AppSection.APPS -> stringResource(R.string.title_apps)
                    },
                    color = TvAccentGold,
                    fontSize = 10.sp
                )
            }

            if (app.isLocked) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = TvAccentGold,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun SearchResultChannelTile(
    channel: IptvChannel,
    onClick: () -> Unit
) {
    TvFocusableCard(
        onClick = onClick,
        scaleUpRatio = 1.04f,
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
    ) { isFocused ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isFocused) TvAccentBlue.copy(alpha = 0.25f) else Color(0xFF1E293B).copy(alpha = 0.65f),
                    RoundedCornerShape(14.dp)
                )
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                if (channel.logoUrl.isNotBlank()) {
                    val context = androidx.compose.ui.platform.LocalContext.current
                    val logoReq = remember(context, channel.logoUrl) {
                        coil.request.ImageRequest.Builder(context)
                            .data(channel.logoUrl)
                            .size(120)
                            .precision(coil.size.Precision.INEXACT)
                            .crossfade(false)
                            .build()
                    }
                    AsyncImage(
                        model = logoReq,
                        contentDescription = channel.name,
                        modifier = Modifier.size(36.dp),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.LiveTv,
                        contentDescription = null,
                        tint = TvAccentBlue
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = channel.name,
                    color = TvTextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = channel.groupTitle.ifBlank { "Live TV" },
                    color = TvTextSecondary,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
