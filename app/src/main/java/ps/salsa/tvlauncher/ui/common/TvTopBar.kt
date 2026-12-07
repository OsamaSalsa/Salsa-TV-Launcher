package ps.salsa.tvlauncher.ui.common

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsEthernet
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type

import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.ui.theme.CairoFontFamily
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvMidnightBackground
import ps.salsa.tvlauncher.ui.theme.TvTextPrimary
import ps.salsa.tvlauncher.ui.theme.TvTextSecondary
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class NetworkType {
    WIFI, WIFI_NO_INTERNET, ETHERNET, CELLULAR, DISCONNECTED
}

internal fun resolveActiveNetworkType(cm: ConnectivityManager?): NetworkType {
    if (cm == null) return NetworkType.DISCONNECTED
    val active = cm.activeNetwork
    val caps = cm.getNetworkCapabilities(active) ?: return NetworkType.DISCONNECTED

    val hasInternetCap = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    val isValidated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    val isNotSuspended = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_SUSPENDED)
    } else {
        true
    }

    return when {
        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkType.ETHERNET
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> {
            if (hasInternetCap && isValidated) NetworkType.WIFI else NetworkType.WIFI_NO_INTERNET
        }
        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> {
            if (hasInternetCap && (isValidated || isNotSuspended)) {
                NetworkType.CELLULAR
            } else {
                NetworkType.DISCONNECTED
            }
        }
        hasInternetCap && (isValidated || (caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) && isNotSuspended)) -> {
            NetworkType.WIFI
        }
        else -> NetworkType.DISCONNECTED
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TvTopBar(
    is24hFormat: Boolean,
    showSeconds: Boolean = false,
    clockSize: String = "large",
    dateFormatStyle: String = "full",
    greetingMode: String = "poetic",
    customGreetingText: String = "",
    onOpenSettings: () -> Unit,
    onOpenIptv: () -> Unit,
    onOpenProfiles: (() -> Unit)? = null,
    isIptvHidden: Boolean = false,
    isSettingsHidden: Boolean = false,
    isSettingsLocked: Boolean = false,
    isLiveUiLocked: Boolean = false,
    onOpenSearch: (() -> Unit)? = null,
    onOpenControlCenter: (() -> Unit)? = null,
    onOpenLiveUiSettings: (() -> Unit)? = null,
    onOpenWeather: (() -> Unit)? = null,
    onOpenEconomic: (() -> Unit)? = null,
    onOpenFootball: (() -> Unit)? = null,
    onOpenNews: (() -> Unit)? = null,
    isScrolled: Boolean = false,
    hideTechInfoBar: Boolean = false,
    isEditingMode: Boolean = false,
    onToggleEditMode: (() -> Unit)? = null,
    onNonAppFocused: (() -> Unit)? = null,
    onRequestFocusDown: (() -> Unit)? = null,
    focusRequester: FocusRequester? = null,
    canFocusButtons: Boolean = true,
    glassOpacity: Int = 75,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var currentAmPmString by remember { mutableStateOf("") }
    var currentDateString by remember { mutableStateOf("") }
    var currentGreeting by remember { mutableStateOf("") }
    var networkType by remember { mutableStateOf(NetworkType.DISCONNECTED) }
    var networkName by remember { mutableStateOf("") }
    
    val prefs = remember(context) {
        (context.applicationContext as? ps.salsa.tvlauncher.SalsaTvApp)?.preferences
            ?: ps.salsa.tvlauncher.data.local.LauncherPreferences(context)
    }
    val initialLang = remember { prefs.getCachedLanguage() }
    val lang by prefs.languageFlow.collectAsStateWithLifecycle(initialValue = initialLang)
    val headerControlMode by prefs.headerControlModeFlow.collectAsStateWithLifecycle(initialValue = "both")
    val isWeatherEnabled by prefs.isWeatherEnabledFlow.collectAsStateWithLifecycle(initialValue = true)
    val showTechInfoBar by prefs.showTechInfoBarFlow.collectAsStateWithLifecycle(initialValue = false)
    val techInfoSections by prefs.techInfoSectionsFlow.collectAsStateWithLifecycle(
        initialValue = ps.salsa.tvlauncher.data.local.LauncherPreferences.DEFAULT_TECH_INFO_SECTIONS
    )
    val activeProfile by prefs.activeProfileFlow.collectAsStateWithLifecycle(
        initialValue = ps.salsa.tvlauncher.data.model.UserProfile(
            id = ps.salsa.tvlauncher.data.local.LauncherPreferences.DEFAULT_PROFILE_ID,
            name = "Main"
        )
    )
    val weatherData by ps.salsa.tvlauncher.data.weather.WeatherRepository.weatherState.collectAsStateWithLifecycle()
    val weatherPrefsStore = remember(context) {
        ps.salsa.tvlauncher.data.weather.WeatherPreferencesStore(context)
    }
    val isFahrenheit by weatherPrefsStore.isFahrenheitFlow.collectAsStateWithLifecycle(initialValue = false)
    val formattedWeatherTemp = remember(weatherData.currentTempC, isFahrenheit, lang) {
        ps.salsa.tvlauncher.data.weather.WeatherRepository.formatTempWithUnit(
            tempC = weatherData.currentTempC,
            isFahrenheit = isFahrenheit,
            languageCode = lang
        )
    }

    LaunchedEffect(lang, isWeatherEnabled) {
        if (isWeatherEnabled) {
            ps.salsa.tvlauncher.data.weather.WeatherRepository.ensureInitialized(context, lang)
        }
    }

    // Live network callback
    DisposableEffect(context) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        
        fun updateNetworkStatus() {
            networkType = resolveActiveNetworkType(cm)

            // Try to get connection type name
            networkName = when (networkType) {
                NetworkType.WIFI, NetworkType.WIFI_NO_INTERNET -> "Wi-Fi"
                NetworkType.ETHERNET -> "Ethernet"
                NetworkType.CELLULAR -> "4G / 5G"
                NetworkType.DISCONNECTED -> "Offline"
            }
        }

        updateNetworkStatus()

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(n: android.net.Network) { postOnMain { updateNetworkStatus() } }
            override fun onLost(n: android.net.Network) { postOnMain { updateNetworkStatus() } }
            override fun onCapabilitiesChanged(n: android.net.Network, nc: NetworkCapabilities) { postOnMain { updateNetworkStatus() } }
        }

        try {
            cm?.registerDefaultNetworkCallback(callback)
        } catch (_: Exception) {
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                .addTransportType(NetworkCapabilities.TRANSPORT_ETHERNET)
                .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
                .build()
            try { cm?.registerNetworkCallback(request, callback) } catch (_: Exception) {}
        }
        onDispose { try { cm?.unregisterNetworkCallback(callback) } catch (_: Exception) {} }
    }
    
    // Update AM/PM, date and greeting at hour/day boundaries instead of every second
    LaunchedEffect(is24hFormat, dateFormatStyle, greetingMode, customGreetingText, lang) {
        val effectiveLang = ps.salsa.tvlauncher.util.LocaleHelper.getEffectiveLanguage(lang)
        var lastHourKey = -1

        while (true) {
            val now = java.util.Calendar.getInstance()
            val hourOfDay = now.get(java.util.Calendar.HOUR_OF_DAY)
            val hourKey = now.get(java.util.Calendar.DAY_OF_YEAR) * 24 + hourOfDay
            if (hourKey != lastHourKey) {
                lastHourKey = hourKey
                currentAmPmString = if (!is24hFormat) {
                    ps.salsa.tvlauncher.util.LocaleHelper.getAmPmString(hourOfDay, lang)
                } else {
                    ""
                }
                currentDateString = ps.salsa.tvlauncher.util.LocaleHelper.formatDate(now.time, dateFormatStyle, lang)
                currentGreeting = ps.salsa.tvlauncher.util.GreetingHelper.getGreeting(hourOfDay, effectiveLang, greetingMode, customGreetingText)
            }
            val nowMs = now.timeInMillis
            val msUntilNextMinute = (60_020L - (nowMs % 60_000L)).coerceIn(1_000L, 60_050L)
            delay(msUntilNextMinute)
        }
    }

    val topBarBgAlpha by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isScrolled) 0.95f else 0.0f,
        animationSpec = androidx.compose.animation.core.tween(250),
        label = "top_bar_bg_alpha"
    )

    val baseTimeSize = when (clockSize) {
        "compact" -> 36f
        "medium" -> 48f
        else -> 60f
    }

    val timeFontSize by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isScrolled) 22f else baseTimeSize,
        animationSpec = androidx.compose.animation.core.tween(250),
        label = "time_font_size"
    )

    val dateFontSize by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isScrolled) 13f else 18f,
        animationSpec = androidx.compose.animation.core.tween(250),
        label = "date_font_size"
    )

    val baselinePadding by androidx.compose.animation.core.animateDpAsState(
        targetValue = if (isScrolled) 2.dp else 8.dp,
        animationSpec = androidx.compose.animation.core.tween(250),
        label = "baseline_padding"
    )

    val topTextShadow = remember {
        Shadow(
            color = Color.Black.copy(alpha = 0.70f),
            blurRadius = 8f,
            offset = Offset(0f, 2f)
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF090D1A).copy(alpha = if (isScrolled) 0.98f else 0.70f),
                        Color(0xFF090D1A).copy(alpha = if (isScrolled) topBarBgAlpha * 0.90f else 0.35f),
                        Color.Transparent
                    )
                )
            )
    ) {
        val barWidth = maxWidth
        val horizPad = when {
            barWidth < 860.dp -> 22.dp
            barWidth < 940.dp -> 34.dp
            else -> 44.dp
        }
        val actionButtonSize = when {
            barWidth < 840.dp -> 29.dp
            barWidth < 920.dp -> 30.dp
            else -> 32.dp
        }
        val actionIconSize = when {
            barWidth < 840.dp -> 13.5.dp
            barWidth < 920.dp -> 14.dp
            else -> 14.5.dp
        }
        val actionSpacing = when {
            barWidth < 840.dp -> 4.dp
            barWidth < 920.dp -> 5.dp
            else -> 5.5.dp
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizPad)
                .padding(top = if (isScrolled) 12.dp else 20.dp, bottom = if (isScrolled) 14.dp else 24.dp)
        ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Greeting at top in normal state; Time, Temperature (between Time & Date), Date, and Greeting beside Date when scrolled.
            // Weighted with weight(1f) so the right-side action buttons are ALWAYS measured first at full width and NEVER clip or disappear.
            val isArabicLang = ps.salsa.tvlauncher.util.LocaleHelper.isArabicOrRtlLanguage(lang)
            val isArabicGreeting = isArabicLang || ps.salsa.tvlauncher.util.LocaleHelper.containsArabicScript(currentGreeting)
            val isArabicDate = isArabicLang || ps.salsa.tvlauncher.util.LocaleHelper.containsArabicScript(currentDateString)
            val isArabicAmPm = isArabicLang || ps.salsa.tvlauncher.util.LocaleHelper.containsArabicScript(currentAmPmString)

            val greetingFont = if (isArabicGreeting) CairoFontFamily else FontFamily.Default
            val dateFont = if (isArabicDate) CairoFontFamily else FontFamily.Default
            val amPmFont = if (isArabicAmPm) CairoFontFamily else FontFamily.Default

            val hasDate = dateFormatStyle != "hidden" && currentDateString.isNotBlank()
            val hasGreeting = greetingMode != "hidden" && currentGreeting.isNotBlank()
            val hasAmPm = !is24hFormat && currentAmPmString.isNotBlank()
            val hasWeather = isWeatherEnabled

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
                    .focusProperties { canFocus = false }
            ) {
                val leftAvailWidth = maxWidth
                val widthScale = when {
                    isScrolled -> 1f
                    leftAvailWidth < 340.dp -> 0.72f
                    leftAvailWidth < 400.dp -> 0.80f
                    leftAvailWidth < 450.dp -> 0.88f
                    else -> 1f
                }
                val effectiveTimeSp = (timeFontSize * widthScale).coerceAtLeast(if (isScrolled) 18f else 28f)
                val effectiveDateSp = (dateFontSize * (0.82f + 0.18f * widthScale)).coerceAtLeast(if (isScrolled) 11.5f else 13.5f)
                val effectiveWeatherIconDp = if (isScrolled) 15.dp else (20f * (0.80f + 0.20f * widthScale)).dp
                val effectiveBaselinePad = if (isScrolled) baselinePadding else (baselinePadding.value * widthScale).dp

                Column(modifier = Modifier.fillMaxWidth()) {
                    // Normal state: Greeting is at its original position above the Time and Date
                    if (!isScrolled && hasGreeting) {
                        Text(
                            text = currentGreeting,
                            color = TvAccentGold,
                            fontSize = if (leftAvailWidth < 380.dp) 12.5.sp else 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = greetingFont,
                            letterSpacing = if (isArabicGreeting) 0.sp else 1.0.sp,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
                                fontFamily = greetingFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (leftAvailWidth < 380.dp) 12.5.sp else 14.sp,
                                letterSpacing = if (isArabicGreeting) 0.sp else 1.0.sp,
                                shadow = topTextShadow
                            )
                        )
                    }

                    if (!isScrolled) {
                        // Default non-minimized state (matches Kids Mode layout):
                        // Time (+ AM/PM) alongside a vertical Column with Temperature stacked above Date.
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                LiveClockText(
                                    is24hFormat = is24hFormat,
                                    showSeconds = showSeconds,
                                    fontSizeSp = effectiveTimeSp,
                                    shadow = topTextShadow
                                )
                                if (hasAmPm) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = currentAmPmString,
                                        color = TvAccentGold,
                                        fontSize = effectiveDateSp.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = amPmFont,
                                        letterSpacing = 0.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = amPmFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = effectiveDateSp.sp,
                                            letterSpacing = 0.sp,
                                            shadow = topTextShadow
                                        ),
                                        modifier = Modifier.padding(bottom = effectiveBaselinePad)
                                    )
                                }
                            }

                            if (hasWeather || hasDate) {
                                Spacer(modifier = Modifier.width(if (leftAvailWidth < 400.dp) 10.dp else 14.dp))

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                    modifier = Modifier.weight(1f, fill = false)
                                ) {
                                    if (hasWeather) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            modifier = Modifier.focusProperties { canFocus = false }
                                        ) {
                                            ps.salsa.tvlauncher.ui.weather.WeatherConditionIcon(
                                                condition = weatherData.conditionType,
                                                modifier = Modifier.size(effectiveWeatherIconDp)
                                            )
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                                Text(
                                                    text = formattedWeatherTemp,
                                                    color = TvTextPrimary,
                                                    fontSize = effectiveDateSp.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = FontFamily.Default,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    style = TextStyle(
                                                        fontFamily = FontFamily.Default,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = effectiveDateSp.sp,
                                                        shadow = topTextShadow
                                                    )
                                                )
                                            }
                                        }
                                    }

                                    if (hasDate) {
                                        Text(
                                            text = currentDateString,
                                            color = TvTextPrimary.copy(alpha = 0.85f),
                                            fontSize = effectiveDateSp.sp,
                                            fontWeight = if (isArabicDate) FontWeight.Bold else FontWeight.Medium,
                                            fontFamily = dateFont,
                                            letterSpacing = 0.sp,
                                            maxLines = 1,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                            style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = dateFont,
                                                fontWeight = if (isArabicDate) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = effectiveDateSp.sp,
                                                letterSpacing = 0.sp,
                                                shadow = topTextShadow
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Scrolled / compact state: stays single-line exactly as before
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 0.dp)
                        ) {
                            // Time: Isolated live clock composable so clock ticks only recompose the clock Text
                            LiveClockText(
                                is24hFormat = is24hFormat,
                                showSeconds = showSeconds,
                                fontSizeSp = effectiveTimeSp,
                                shadow = topTextShadow
                            )

                            if (hasDate || hasAmPm || hasWeather) {
                                Spacer(modifier = Modifier.width(8.dp))

                                // AM/PM, Temperature (between Clock and Date), and Date aligned on the same baseline
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .weight(1f, fill = false)
                                        .padding(bottom = effectiveBaselinePad)
                                ) {
                                    if (hasAmPm) {
                                        Text(
                                            text = currentAmPmString,
                                            color = TvAccentGold,
                                            fontSize = effectiveDateSp.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = amPmFont,
                                            letterSpacing = 0.sp,
                                            maxLines = 1,
                                            softWrap = false,
                                            style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = amPmFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = effectiveDateSp.sp,
                                                letterSpacing = 0.sp,
                                                shadow = topTextShadow
                                            )
                                        )
                                    }

                                    if (hasAmPm && hasWeather) {
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "•",
                                            color = TvTextSecondary.copy(alpha = 0.6f),
                                            fontSize = effectiveDateSp.sp,
                                            fontWeight = FontWeight.Normal,
                                            fontFamily = dateFont,
                                            style = TextStyle(
                                                fontFamily = dateFont,
                                                shadow = topTextShadow
                                            )
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                    }

                                    if (hasWeather) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier.focusProperties { canFocus = false }
                                        ) {
                                            ps.salsa.tvlauncher.ui.weather.WeatherConditionIcon(
                                                condition = weatherData.conditionType,
                                                modifier = Modifier.size(effectiveWeatherIconDp)
                                            )
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                                Text(
                                                    text = formattedWeatherTemp,
                                                    color = TvTextPrimary,
                                                    fontSize = effectiveDateSp.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = FontFamily.Default,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    style = TextStyle(
                                                        fontFamily = FontFamily.Default,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = effectiveDateSp.sp,
                                                        shadow = topTextShadow
                                                    )
                                                )
                                            }
                                        }
                                    }

                                    if ((hasWeather || hasAmPm) && hasDate) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "•",
                                            color = TvTextSecondary.copy(alpha = 0.6f),
                                            fontSize = effectiveDateSp.sp,
                                            fontWeight = FontWeight.Normal,
                                            fontFamily = dateFont,
                                            style = TextStyle(
                                                fontFamily = dateFont,
                                                shadow = topTextShadow
                                            )
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }

                                    if (hasDate) {
                                        // Date: Cairo Font in Arabic, ellipsizes gracefully if space is ever tight instead of pushing the right menu
                                        Text(
                                            text = currentDateString,
                                            color = TvTextPrimary.copy(alpha = 0.85f),
                                            fontSize = effectiveDateSp.sp,
                                            fontWeight = if (isArabicDate) FontWeight.Bold else FontWeight.Medium,
                                            fontFamily = dateFont,
                                            letterSpacing = 0.sp,
                                            maxLines = 1,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                            style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = dateFont,
                                                fontWeight = if (isArabicDate) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = effectiveDateSp.sp,
                                                letterSpacing = 0.sp,
                                                shadow = topTextShadow
                                            ),
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                    }
                                }
                            }

                            // Scrolled state: Greeting appears beside/after the date in the same line
                            if (hasGreeting) {
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = currentGreeting,
                                    color = TvAccentGold,
                                    fontSize = effectiveDateSp.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = greetingFont,
                                    letterSpacing = 0.sp,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = greetingFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = effectiveDateSp.sp,
                                        letterSpacing = 0.sp,
                                        shadow = topTextShadow
                                    ),
                                    modifier = Modifier
                                        .weight(0.6f, fill = false)
                                        .padding(bottom = effectiveBaselinePad)
                                )
                            }
                        }
                    }
                }
            }

            // Right: Action Buttons — hidden when clock is shrunk during scrolling
            val effectiveCanFocusButtons = canFocusButtons && !isScrolled
            val topMenuAlpha by animateFloatAsState(
                targetValue = if (isScrolled) 0f else 1f,
                animationSpec = androidx.compose.animation.core.tween(if (isScrolled) 140 else 180),
                label = "top_menu_scroll_alpha"
            )
            val weatherLabel = remember(lang) { ps.salsa.tvlauncher.data.weather.WeatherRepository.getLocalizedStrings(lang).currentWeather }
            val economicLabel = remember(lang) { ps.salsa.tvlauncher.data.economic.EconomicRepository.getLocalizedStrings(lang).dashboardTitle }
            val footballLabel = remember(lang) { ps.salsa.tvlauncher.data.football.FootballRepository.getLocalizedStrings(lang).footballCenterTitle }
            val newsLabel = remember(lang) { ps.salsa.tvlauncher.data.news.NewsRepository.getLocalizedStrings(lang).newsCenterTitle }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (isScrolled) 8.dp else actionSpacing)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(actionSpacing),
                    modifier = Modifier
                        .then(if (isScrolled) Modifier.size(0.dp) else Modifier)
                        .graphicsLayer { alpha = topMenuAlpha }
                        .focusProperties { canFocus = effectiveCanFocusButtons }
                ) {
                if (onOpenSearch != null) {
                    TvActionButton(
                        icon = Icons.Default.Search,
                        text = "",
                        contentDescription = stringResource(R.string.control_center_search),
                        onClick = onOpenSearch,
                        onFocused = onNonAppFocused,
                        onRequestFocusDown = onRequestFocusDown,
                        canFocus = effectiveCanFocusButtons,
                        glassOpacity = glassOpacity,
                        showText = false,
                        buttonSize = actionButtonSize,
                        iconSize = actionIconSize
                    )
                }

                if (onOpenWeather != null) {
                    TvActionButton(
                        icon = Icons.Default.WbSunny,
                        text = "",
                        contentDescription = weatherLabel,
                        onClick = onOpenWeather,
                        onFocused = onNonAppFocused,
                        onRequestFocusDown = onRequestFocusDown,
                        canFocus = effectiveCanFocusButtons,
                        glassOpacity = glassOpacity,
                        showText = false,
                        buttonSize = actionButtonSize,
                        iconSize = actionIconSize
                    )
                }

                if (onOpenEconomic != null) {
                    TvActionButton(
                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                        text = "",
                        contentDescription = economicLabel,
                        onClick = onOpenEconomic,
                        onFocused = onNonAppFocused,
                        onRequestFocusDown = onRequestFocusDown,
                        canFocus = effectiveCanFocusButtons,
                        glassOpacity = glassOpacity,
                        showText = false,
                        buttonSize = actionButtonSize,
                        iconSize = actionIconSize
                    )
                }

                if (onOpenFootball != null) {
                    TvActionButton(
                        icon = Icons.Default.SportsSoccer,
                        text = "",
                        contentDescription = footballLabel,
                        onClick = onOpenFootball,
                        onFocused = onNonAppFocused,
                        onRequestFocusDown = onRequestFocusDown,
                        canFocus = effectiveCanFocusButtons,
                        glassOpacity = glassOpacity,
                        showText = false,
                        buttonSize = actionButtonSize,
                        iconSize = actionIconSize
                    )
                }

                if (onOpenNews != null) {
                    TvActionButton(
                        icon = Icons.Default.Newspaper,
                        text = "",
                        contentDescription = newsLabel,
                        onClick = onOpenNews,
                        onFocused = onNonAppFocused,
                        onRequestFocusDown = onRequestFocusDown,
                        canFocus = effectiveCanFocusButtons,
                        glassOpacity = glassOpacity,
                        showText = false,
                        buttonSize = actionButtonSize,
                        iconSize = actionIconSize
                    )
                }

                val netInfo = when (networkType) {
                    NetworkType.WIFI -> Icons.Default.Wifi to stringResource(R.string.network_connected_wifi)
                    NetworkType.WIFI_NO_INTERNET -> Icons.Default.WifiOff to stringResource(R.string.network_disconnected)
                    NetworkType.ETHERNET -> Icons.Default.SettingsEthernet to stringResource(R.string.network_connected_ethernet)
                    NetworkType.CELLULAR -> Icons.Default.SignalCellularAlt to stringResource(R.string.network_connected_cellular)
                    NetworkType.DISCONNECTED -> Icons.Default.WifiOff to stringResource(R.string.network_disconnected)
                }

                TvActionButton(
                    icon = netInfo.first,
                    text = "",
                    contentDescription = netInfo.second,
                    onClick = {
                        val action = if (networkType == NetworkType.CELLULAR) {
                            android.provider.Settings.ACTION_WIRELESS_SETTINGS
                        } else {
                            android.provider.Settings.ACTION_WIFI_SETTINGS
                        }
                        try {
                            context.startActivity(android.content.Intent(action).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
                        } catch (_: Exception) {
                            try {
                                context.startActivity(android.content.Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
                            } catch (_: Exception) {}
                        }
                    },
                    onFocused = onNonAppFocused,
                    onRequestFocusDown = onRequestFocusDown,
                    canFocus = effectiveCanFocusButtons,
                    glassOpacity = glassOpacity,
                    showText = false,
                    buttonSize = actionButtonSize,
                    iconSize = actionIconSize
                )

                if (!isIptvHidden) {
                    TvActionButton(
                        icon = Icons.Default.LiveTv,
                        text = "",
                        contentDescription = stringResource(R.string.iptv_title),
                        onClick = onOpenIptv,
                        onLongClick = if (isSettingsHidden) null else onOpenSettings, // Long click on TV shows settings/menu
                        onFocused = onNonAppFocused,
                        onRequestFocusDown = onRequestFocusDown,
                        canFocus = effectiveCanFocusButtons,
                        glassOpacity = glassOpacity,
                        showText = false,
                        buttonSize = actionButtonSize,
                        iconSize = actionIconSize
                    )
                }

                // Edit button removed from top bar per user request

                // Live UI Settings Button in Top Bar
                if (onOpenLiveUiSettings != null) {
                    TvActionButton(
                        icon = Icons.Default.AutoAwesome,
                        text = "",
                        contentDescription = stringResource(R.string.live_ui_settings_title),
                        onClick = onOpenLiveUiSettings,
                        onFocused = onNonAppFocused,
                        onRequestFocusDown = onRequestFocusDown,
                        canFocus = effectiveCanFocusButtons,
                        glassOpacity = glassOpacity,
                        showText = false,
                        showLockBadge = isLiveUiLocked,
                        buttonSize = actionButtonSize,
                        iconSize = actionIconSize
                    )
                }

                if (!isSettingsHidden) {
                    when (headerControlMode) {
                        "direct_settings" -> {
                            // Skip Control Center -> Direct Settings Button on Home Screen
                            TvActionButton(
                                icon = Icons.Default.Settings,
                                text = "",
                                contentDescription = stringResource(R.string.settings_title),
                                onClick = onOpenSettings,
                                onLongClick = onOpenControlCenter ?: onOpenSettings,
                                onFocused = onNonAppFocused,
                                onRequestFocusDown = onRequestFocusDown,
                                focusRequester = focusRequester,
                                canFocus = effectiveCanFocusButtons,
                                glassOpacity = glassOpacity,
                                showText = false,
                                showLockBadge = isSettingsLocked,
                                buttonSize = actionButtonSize,
                                iconSize = actionIconSize
                            )
                        }
                        "both" -> {
                            // Show Both Together: Control Center + Direct Settings Icons
                            if (onOpenControlCenter != null) {
                                TvActionButton(
                                    icon = Icons.Default.Tune,
                                    text = "",
                                    contentDescription = stringResource(R.string.control_center_title),
                                    onClick = onOpenControlCenter,
                                    onLongClick = onOpenSettings,
                                    onFocused = onNonAppFocused,
                                    onRequestFocusDown = onRequestFocusDown,
                                    canFocus = effectiveCanFocusButtons,
                                    glassOpacity = glassOpacity,
                                    showText = false,
                                    showLockBadge = isSettingsLocked,
                                    buttonSize = actionButtonSize,
                                    iconSize = actionIconSize
                                )
                            }
                            TvActionButton(
                                icon = Icons.Default.Settings,
                                text = "",
                                contentDescription = stringResource(R.string.settings_title),
                                onClick = onOpenSettings,
                                onLongClick = onOpenControlCenter ?: onOpenSettings,
                                onFocused = onNonAppFocused,
                                onRequestFocusDown = onRequestFocusDown,
                                focusRequester = focusRequester,
                                canFocus = effectiveCanFocusButtons,
                                glassOpacity = glassOpacity,
                                showText = false,
                                showLockBadge = isSettingsLocked,
                                buttonSize = actionButtonSize,
                                iconSize = actionIconSize
                            )
                        }
                        else -> {
                            // Default: Control Center Button (long-press opens full Settings)
                            TvActionButton(
                                icon = if (onOpenControlCenter != null) Icons.Default.Tune else Icons.Default.Settings,
                                text = "",
                                contentDescription = stringResource(if (onOpenControlCenter != null) R.string.control_center_title else R.string.settings_title),
                                onClick = onOpenControlCenter ?: onOpenSettings,
                                onLongClick = onOpenSettings,
                                onFocused = onNonAppFocused,
                                onRequestFocusDown = onRequestFocusDown,
                                focusRequester = focusRequester,
                                canFocus = effectiveCanFocusButtons,
                                glassOpacity = glassOpacity,
                                showText = false,
                                showLockBadge = isSettingsLocked,
                                buttonSize = actionButtonSize,
                                iconSize = actionIconSize
                            )
                        }
                    }
                }
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = isScrolled && showTechInfoBar,
                    enter = androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(180)),
                    exit = androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(120)),
                    modifier = Modifier.focusProperties { canFocus = false }
                ) {
                    CompactTechInfoTopBarSummary(
                        visibleSections = techInfoSections,
                        maxItems = if (barWidth < 900.dp) 3 else 4,
                        glassOpacity = glassOpacity
                    )
                }

                if (onOpenProfiles != null) {
                    val profileDisplayName = ps.salsa.tvlauncher.ui.home.getProfileDisplayName(activeProfile)
                    val profileIcon = ps.salsa.tvlauncher.ui.home.getProfileAvatarIcon(activeProfile.avatarId)
                    TvProfileTopBarButton(
                        icon = profileIcon,
                        name = profileDisplayName,
                        accentColor = ps.salsa.tvlauncher.ui.theme.resolveProfileAccentPalette(activeProfile.accentColorHex).primary,
                        onClick = onOpenProfiles,
                        onFocused = onNonAppFocused,
                        onRequestFocusDown = onRequestFocusDown,
                        focusRequester = if (isSettingsHidden) focusRequester else null,
                        canFocus = canFocusButtons,
                        buttonSize = actionButtonSize,
                        iconSize = actionIconSize
                    )
                }
            }
        }

        // Optional Real-Time Frosted Glass Device Info Row directly below the Top Menu.
        // Non-focusable; disappears completely (never shrinks) as soon as apps are scrolled/raised upward.
        androidx.compose.animation.AnimatedVisibility(
            visible = showTechInfoBar && !isScrolled && !hideTechInfoBar && techInfoSections.isNotEmpty(),
            enter = androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(180)) +
                androidx.compose.animation.expandVertically(androidx.compose.animation.core.tween(200)),
            exit = androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(140)) +
                androidx.compose.animation.shrinkVertically(androidx.compose.animation.core.tween(150)),
            modifier = Modifier
                .fillMaxWidth()
                .focusProperties { canFocus = false }
        ) {
            SystemTechInfoStrip(
                visibleSections = techInfoSections,
                glassOpacity = glassOpacity,
                accentColor = ps.salsa.tvlauncher.ui.theme.resolveProfileAccentPalette(activeProfile.accentColorHex).primary,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
        }
    }
}

@Composable
private fun LiveClockText(
    is24hFormat: Boolean,
    showSeconds: Boolean,
    fontSizeSp: Float,
    shadow: Shadow
) {
    var timeString by remember { mutableStateOf("") }

    LaunchedEffect(is24hFormat, showSeconds) {
        val pattern = when {
            is24hFormat && showSeconds -> "HH:mm:ss"
            is24hFormat -> "HH:mm"
            showSeconds -> "hh:mm:ss"
            else -> "hh:mm"
        }
        val formatter = SimpleDateFormat(pattern, Locale.US)
        while (true) {
            val nowMs = System.currentTimeMillis()
            timeString = formatter.format(Date(nowMs))
            val delayMs = if (showSeconds) {
                (1005L - (nowMs % 1000L)).coerceIn(100L, 1005L)
            } else {
                (60_020L - (nowMs % 60_000L)).coerceIn(500L, 60_050L)
            }
            delay(delayMs)
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(
            text = timeString,
            color = TvTextPrimary,
            fontSize = fontSizeSp.sp,
            fontWeight = FontWeight.Normal,
            fontFamily = FontFamily.Default,
            letterSpacing = (-1.0).sp,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontFeatureSettings = "tnum",
                shadow = shadow
            )
        )
    }
}

@Composable
fun TvActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    onFocused: (() -> Unit)? = null,
    onRequestFocusDown: (() -> Unit)? = null,
    focusRequester: FocusRequester? = null,
    canFocus: Boolean = true,
    glassOpacity: Int = 75,
    showText: Boolean = true,
    showLockBadge: Boolean = false,
    contentDescription: String? = null,
    buttonSize: androidx.compose.ui.unit.Dp = 32.dp,
    iconSize: androidx.compose.ui.unit.Dp = 14.5.dp
) {
    val isIconOnly = !showText || text.isBlank()
    TvFocusableCard(
        onClick = onClick,
        onLongClick = onLongClick,
        onFocused = onFocused,
        focusRequester = focusRequester ?: remember { FocusRequester() },
        canFocus = canFocus,
        shape = RoundedCornerShape(50),
        scaleUpRatio = 1.06f,
        useDefaultBorder = false,
        elevation = 0.dp,
        modifier = (if (isIconOnly) Modifier.size(buttonSize) else Modifier.height(buttonSize))
            .onKeyEvent { keyEvent ->
                val native = keyEvent.nativeKeyEvent
                if (native.action == android.view.KeyEvent.ACTION_DOWN) {
                    if (keyEvent.key == androidx.compose.ui.input.key.Key.DirectionDown ||
                        native.keyCode == android.view.KeyEvent.KEYCODE_DPAD_DOWN
                    ) {
                        if (onRequestFocusDown != null) {
                            onRequestFocusDown()
                            true
                        } else false
                    } else false
                } else false
            }
    ) { isFocused ->
        val pillBg = if (isFocused) {
            TvAccentGold
        } else {
            Color(0xFF0E1628).copy(alpha = 0.58f)
        }
        val contentColor = if (isFocused) {
            Color(0xFF090D1A)
        } else {
            Color.White
        }

        if (isIconOnly) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(pillBg, RoundedCornerShape(50)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = contentColor,
                    modifier = Modifier.size(iconSize)
                )
                if (showLockBadge) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(2.dp)
                            .size(12.dp)
                            .background(if (isFocused) Color(0xFF090D1A) else TvAccentGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (isFocused) Color.White else Color(0xFF090D1A),
                            modifier = Modifier.size(7.5.dp)
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .background(pillBg, RoundedCornerShape(50))
                    .padding(horizontal = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = contentColor,
                    modifier = Modifier.size(iconSize)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = text,
                    color = contentColor,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun TvProfileTopBarButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    name: String,
    accentColor: Color,
    onClick: () -> Unit,
    onFocused: (() -> Unit)? = null,
    onRequestFocusDown: (() -> Unit)? = null,
    focusRequester: FocusRequester? = null,
    canFocus: Boolean = true,
    buttonSize: androidx.compose.ui.unit.Dp = 32.dp,
    iconSize: androidx.compose.ui.unit.Dp = 14.5.dp
) {
    TvFocusableCard(
        onClick = onClick,
        onFocused = onFocused,
        focusRequester = focusRequester ?: remember { FocusRequester() },
        canFocus = canFocus,
        shape = RoundedCornerShape(50),
        scaleUpRatio = 1.06f,
        useDefaultBorder = false,
        elevation = 0.dp,
        modifier = Modifier
            .size(buttonSize)
            .onKeyEvent { keyEvent ->
                val native = keyEvent.nativeKeyEvent
                if (native.action == android.view.KeyEvent.ACTION_DOWN) {
                    if (keyEvent.key == Key.DirectionDown ||
                        native.keyCode == android.view.KeyEvent.KEYCODE_DPAD_DOWN
                    ) {
                        if (onRequestFocusDown != null) {
                            onRequestFocusDown()
                            true
                        } else false
                    } else false
                } else false
            }
    ) { isFocused ->
        val pillBg = if (isFocused) {
            TvAccentGold
        } else {
            Color(0xFF0E1628).copy(alpha = 0.58f)
        }
        val iconTint = if (isFocused) {
            Color(0xFF090D1A)
        } else {
            accentColor
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(pillBg, RoundedCornerShape(50)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = name,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

