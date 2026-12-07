package ps.salsa.tvlauncher.ui.weather

import android.app.ActivityManager
import android.app.Application
import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ps.salsa.tvlauncher.data.local.LauncherPreferences
import ps.salsa.tvlauncher.data.weather.HourlyTempPoint
import ps.salsa.tvlauncher.data.weather.WeatherAlert
import ps.salsa.tvlauncher.data.weather.WeatherCityCandidate
import ps.salsa.tvlauncher.data.weather.WeatherData
import ps.salsa.tvlauncher.data.weather.WeatherLocalizedStrings
import ps.salsa.tvlauncher.data.weather.WeatherPreferencesStore
import ps.salsa.tvlauncher.data.weather.WeatherRepository
import ps.salsa.tvlauncher.data.weather.WeatherUserSettings
import ps.salsa.tvlauncher.util.LocaleHelper

@Immutable
data class WeatherUiState(
    val weather: WeatherData,
    val effectiveLang: String = "en",
    val isFahrenheit: Boolean = false,
    val isGpsEnabled: Boolean = true,
    val selectedDayIndex: Int = 0,
    val showCitySettings: Boolean = false,
    val isLowEndDevice: Boolean = false,
    val activeChartPoints: List<HourlyTempPoint> = weather.hourlyPoints,
    val activeChartHighIndex: Int = weather.high24hIndex,
    val activeChartLowIndex: Int = weather.low24hIndex,
    val summaryText: String = "",
    val activeAlert: WeatherAlert? = null
) {
    val isInitialSkeleton: Boolean
        get() = weather.isLoading && !weather.hasLoadedData

    val isShowingSelectedFutureDay: Boolean
        get() = selectedDayIndex > 0 && selectedDayIndex < weather.dailyForecasts.size

    fun activeChartTitle(
        strings: WeatherLocalizedStrings,
        langOverride: String = effectiveLang
    ): String {
        if (!isShowingSelectedFutureDay) return strings.hourlyTitle
        val day = weather.dailyForecasts.getOrNull(selectedDayIndex) ?: return strings.hourlyTitle
        val dayText = if (langOverride == "en" && day.dayLabel.isNotBlank()) {
            day.dayLabel
        } else {
            WeatherRepository.formatDayAndDate(day.dateMillis, langOverride)
        }
        return "$dayText • ${strings.hourlyTitle}"
    }
}

class WeatherViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val appContext: Context = application.applicationContext
    private val preferencesStore = WeatherPreferencesStore(appContext)
    private val isLowEndDevice: Boolean = detectLowEndDevice(appContext)
    private val initialEffectiveLang: String = try {
        LocaleHelper.getEffectiveLanguage(LauncherPreferences(appContext).getCachedLanguage())
    } catch (_: Exception) {
        "en"
    }

    private val _effectiveLang = MutableStateFlow(initialEffectiveLang)
    private val _selectedDayIndex = MutableStateFlow(0)
    private val _showCitySettings = MutableStateFlow(false)

    private data class UiControlState(
        val effectiveLang: String,
        val selectedDayIndex: Int,
        val showCitySettings: Boolean
    )

    private val controlFlow = combine(
        _effectiveLang,
        _selectedDayIndex,
        _showCitySettings
    ) { lang, dayIdx, showDialog ->
        UiControlState(lang, dayIdx, showDialog)
    }

    val uiState: StateFlow<WeatherUiState> = combine(
        WeatherRepository.weatherState,
        preferencesStore.settingsFlow,
        controlFlow
    ) { weather, settings, control ->
        buildUiState(
            weather = weather,
            settings = settings,
            effectiveLang = control.effectiveLang,
            selectedDayIndex = control.selectedDayIndex,
            showCitySettings = control.showCitySettings,
            isLowEndDevice = isLowEndDevice
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = buildUiState(
            weather = WeatherRepository.weatherState.value,
            settings = WeatherUserSettings(
                isFahrenheit = false,
                isGpsEnabled = WeatherRepository.isGpsPreferenceEnabled(appContext)
            ),
            effectiveLang = initialEffectiveLang,
            selectedDayIndex = 0,
            showCitySettings = false,
            isLowEndDevice = isLowEndDevice
        )
    )

    init {
        startAutoRefreshLoop()
    }

    private fun startAutoRefreshLoop() {
        viewModelScope.launch {
            while (true) {
                delay(AUTO_REFRESH_INTERVAL_MS)
                val lang = _effectiveLang.value
                val isManual = WeatherRepository.isManualCityEnabled(appContext)
                WeatherRepository.refreshWeatherAsync(
                    context = appContext,
                    appLanguage = lang,
                    forceLocation = !isManual
                )
            }
        }
    }

    fun setLanguage(effectiveLang: String) {
        if (_effectiveLang.value != effectiveLang) {
            _effectiveLang.value = effectiveLang
        }
    }

    fun ensureInitialized(effectiveLang: String) {
        setLanguage(effectiveLang)
        WeatherRepository.ensureInitialized(appContext, effectiveLang)
    }

    fun setFahrenheit(fahrenheit: Boolean) {
        viewModelScope.launch {
            preferencesStore.setFahrenheit(fahrenheit)
        }
    }

    fun toggleTemperatureUnit() {
        val next = !uiState.value.isFahrenheit
        setFahrenheit(next)
    }

    fun setGpsEnabled(enabled: Boolean) {
        WeatherRepository.setGpsPreferenceEnabled(
            context = appContext,
            enabled = enabled,
            appLanguage = _effectiveLang.value
        )
    }

    fun selectDay(index: Int) {
        val maxIdx = (uiState.value.weather.dailyForecasts.size - 1).coerceAtLeast(0)
        val clamped = index.coerceIn(0, maxIdx)
        if (_selectedDayIndex.value != clamped) {
            _selectedDayIndex.value = clamped
        }
    }

    fun selectManualCity(city: WeatherCityCandidate) {
        _selectedDayIndex.value = 0
        WeatherRepository.setManualCity(
            context = appContext,
            city = city,
            appLanguage = _effectiveLang.value
        )
    }

    fun enableAutoLocation() {
        _selectedDayIndex.value = 0
        WeatherRepository.enableAutoLocation(
            context = appContext,
            appLanguage = _effectiveLang.value
        )
    }

    fun manualRefresh() {
        val isManual = WeatherRepository.isManualCityEnabled(appContext)
        WeatherRepository.refreshWeatherAsync(
            context = appContext,
            appLanguage = _effectiveLang.value,
            forceLocation = !isManual
        )
    }

    fun openCitySettings() {
        _showCitySettings.value = true
    }

    fun closeCitySettings() {
        _showCitySettings.value = false
    }

    companion object {
        const val AUTO_REFRESH_INTERVAL_MS = 15L * 60L * 1000L

        internal fun detectLowEndDevice(context: Context): Boolean {
            return try {
                val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
                if (am != null) {
                    if (am.isLowRamDevice) return true
                    val memInfo = ActivityManager.MemoryInfo()
                    am.getMemoryInfo(memInfo)
                    // Treat genuinely constrained TV boxes with <= 1.5 GB total RAM as low-end
                    if (memInfo.totalMem in 1L..1_610_612_736L) return true
                }
                Runtime.getRuntime().availableProcessors() <= 2
            } catch (_: Exception) {
                false
            }
        }

        internal fun buildUiState(
            weather: WeatherData,
            settings: WeatherUserSettings,
            effectiveLang: String,
            selectedDayIndex: Int,
            showCitySettings: Boolean,
            isLowEndDevice: Boolean
        ): WeatherUiState {
            val safeDayIdx = if (weather.dailyForecasts.isEmpty()) {
                0
            } else {
                selectedDayIndex.coerceIn(0, weather.dailyForecasts.lastIndex)
            }
            val selectedDayPoints = if (safeDayIdx == 0) {
                weather.hourlyPoints
            } else {
                weather.dailyForecasts.getOrNull(safeDayIdx)?.hourlyPoints
                    ?.takeIf { it.size >= 2 }
                    ?: weather.hourlyPoints
            }
            var highIdx = 0
            var lowIdx = 0
            for (i in selectedDayPoints.indices) {
                if (selectedDayPoints[i].tempC > selectedDayPoints[highIdx].tempC) highIdx = i
                if (selectedDayPoints[i].tempC < selectedDayPoints[lowIdx].tempC) lowIdx = i
            }
            val summary = WeatherRepository.getWeatherSummary(
                weather = weather,
                isFahrenheit = settings.isFahrenheit,
                languageCode = effectiveLang
            )
            val alert = WeatherRepository.getWeatherAlert(
                weather = weather,
                languageCode = effectiveLang
            )
            return WeatherUiState(
                weather = weather,
                effectiveLang = effectiveLang,
                isFahrenheit = settings.isFahrenheit,
                isGpsEnabled = settings.isGpsEnabled,
                selectedDayIndex = safeDayIdx,
                showCitySettings = showCitySettings,
                isLowEndDevice = isLowEndDevice,
                activeChartPoints = selectedDayPoints,
                activeChartHighIndex = highIdx,
                activeChartLowIndex = lowIdx,
                summaryText = summary,
                activeAlert = alert
            )
        }
    }
}

class WeatherViewModelFactory(
    private val application: Application
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WeatherViewModel::class.java)) {
            return WeatherViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
