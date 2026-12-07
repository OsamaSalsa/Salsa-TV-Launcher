package ps.salsa.tvlauncher.data.weather

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.os.Looper
import androidx.core.content.ContextCompat
import ps.salsa.tvlauncher.util.LocaleHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.SimpleTimeZone
import java.util.TimeZone
import kotlin.coroutines.resume
import kotlin.math.abs
import kotlin.math.roundToInt

enum class WeatherLocationSource {
    GPS,
    IP,
    TIMEZONE,
    CACHE,
    MANUAL
}

data class WeatherCityCandidate(
    val name: String,
    val rawEnglishName: String,
    val adminArea: String = "",
    val country: String = "",
    val latitude: Double,
    val longitude: Double
)

sealed class WeatherCitySearchResult {
    data class Success(val cities: List<WeatherCityCandidate>) : WeatherCitySearchResult()
    data object NetworkError : WeatherCitySearchResult()
}

enum class WeatherConditionType {
    CLEAR_DAY,
    CLEAR_NIGHT,
    PARTLY_CLOUDY_DAY,
    PARTLY_CLOUDY_NIGHT,
    CLOUDY,
    FOG,
    DRIZZLE,
    RAIN,
    SNOW,
    THUNDERSTORM
}

enum class PressureTrend {
    RISING,
    FALLING,
    STEADY
}

data class WeatherAlert(
    val title: String,
    val message: String,
    val isSevere: Boolean = false
)

data class HourlyTempPoint(
    val timeLabel: String,
    val tempC: Int,
    val condition: WeatherConditionType,
    val precipProbability: Int = 0,
    val isNow: Boolean = false
)

data class DailyForecastItem(
    val dateMillis: Long,
    val dayLabel: String,
    val condition: WeatherConditionType,
    val maxTempC: Int,
    val minTempC: Int,
    val precipProbability: Int = 0,
    val sunriseTime: String = "06:15",
    val sunsetTime: String = "18:20",
    val hourlyPoints: List<HourlyTempPoint> = emptyList()
)

data class WeatherData(
    val cityName: String,
    val rawEnglishCity: String,
    val latitude: Double,
    val longitude: Double,
    val currentTempC: Int,
    val feelsLikeC: Int,
    val weatherCode: Int,
    val isDay: Boolean,
    val conditionType: WeatherConditionType,
    val humidityPercent: Int,
    val windSpeedKmh: Int,
    val windDirectionDeg: Int,
    val pressureHpa: Int,
    val uvIndex: Int,
    val hourlyPoints: List<HourlyTempPoint>,
    val high24hC: Int,
    val low24hC: Int,
    val high24hIndex: Int,
    val low24hIndex: Int,
    val dailyForecasts: List<DailyForecastItem>,
    val lastUpdatedTime: String,
    val fetchedAtMillis: Long,
    val languageCode: String,
    val isLoading: Boolean = false,
    val locationSource: WeatherLocationSource = WeatherLocationSource.CACHE,
    val todayHighC: Int = high24hC,
    val todayLowC: Int = low24hC,
    val rainChancePercent: Int = 0,
    val windGustsKmh: Int = windSpeedKmh,
    val pressureTrend: PressureTrend = PressureTrend.STEADY,
    val sunriseTime: String = "06:15",
    val sunsetTime: String = "18:20",
    val sunProgress: Float = 0.5f,
    val visibilityKm: Double = 10.0,
    val dewPointC: Int = 12,
    val aqiIndex: Int = 28,
    val isOffline: Boolean = false,
    val hasError: Boolean = false,
    val errorMessage: String? = null,
    val hasLoadedData: Boolean = false,
    val timezoneId: String = "",
    val utcOffsetSeconds: Int? = null
)

data class WeatherLocalizedStrings(
    val currentWeather: String,
    val feelsLikePrefix: String,
    val hourlyTitle: String,
    val humidity: String,
    val wind: String,
    val kmhUnit: String,
    val pressure: String,
    val hpaUnit: String,
    val uvIndex: String,
    val lastUpdatedPrefix: String,
    val liveBadge: String,
    val highPrefix: String,
    val lowPrefix: String,
    val liveSettingTitle: String,
    val showOption: String,
    val hideOption: String,
    val openWeatherPageOption: String,
    val refreshLocationOption: String,
    val citySettingsTitle: String = "City Settings",
    val citySettingsButton: String = "Set City",
    val autoLocationTitle: String = "Auto-Detect Location (GPS / Network)",
    val autoLocationSubtitle: String = "Automatically detect your current city",
    val manualCitySectionTitle: String = "Manual City Selection",
    val searchCityPlaceholder: String = "Search city name (e.g. Riyadh, Dubai, London)...",
    val searchActionLabel: String = "Search",
    val searchingLabel: String = "Searching cities...",
    val noCitiesFoundLabel: String = "No matching cities found",
    val searchErrorLabel: String = "Unable to search right now. Check your internet connection.",
    val popularCitiesTitle: String = "Quick Select Cities",
    val searchResultsTitle: String = "Search Results",
    val manualBadge: String = "Manual",
    val activeBadge: String = "Active",
    val closeLabel: String = "Close",
    val refreshWeatherLabel: String = "Refresh",
    val sunriseLabel: String = "Sunrise",
    val sunsetLabel: String = "Sunset",
    val visibilityLabel: String = "Visibility",
    val airQualityLabel: String = "Air Quality",
    val dewPointLabel: String = "Dew Point",
    val gustsPrefix: String = "Gusts",
    val rainChanceLabel: String = "Rain",
    val nowLabel: String = "Now",
    val todayLabel: String = "Today",
    val offlineBadge: String = "Offline Cache",
    val offlineNotice: String = "Showing last saved forecast (Offline)",
    val errorTitle: String = "Unable to refresh weather",
    val retryLabel: String = "Retry",
    val gpsToggleLabel: String = "Use GPS Auto-Location",
    val gpsOnLabel: String = "ON",
    val gpsOffLabel: String = "OFF",
    val fiveDayTitle: String = "5-Day Forecast",
    val detailsTitle: String = "Atmospheric Details",
    val mphUnit: String = "mph",
    val kmUnit: String = "km",
    val miUnit: String = "mi"
)

object WeatherRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val fetchMutex = Mutex()

    private val _weatherState = MutableStateFlow(createDefaultWeather("en"))
    val weatherState: StateFlow<WeatherData> = _weatherState.asStateFlow()

    @Volatile
    private var lastDetectedLat: Double? = null
    @Volatile
    private var lastDetectedLon: Double? = null
    @Volatile
    private var lastDetectedRawCity: String? = null
    @Volatile
    private var lastDetectedSource: WeatherLocationSource? = null
    @Volatile
    private var isInitialized = false
    @Volatile
    private var activeCacheProfileId: String? = null

    private const val PREFS_NAME = "salsa_weather_cache"
    private const val KEY_MANUAL_ENABLED = "manual_enabled"
    private const val KEY_MANUAL_CITY_NAME = "manual_city_name"
    private const val KEY_MANUAL_RAW_CITY = "manual_raw_city"
    private const val KEY_MANUAL_LAT = "manual_lat"
    private const val KEY_MANUAL_LON = "manual_lon"
    private const val KEY_GPS_ENABLED = "gps_enabled"

    private fun currentProfileId(context: Context): String =
        ps.salsa.tvlauncher.data.local.LauncherPreferences.getActiveProfileIdSync(context)

    private fun scopedKey(baseKey: String, profileId: String): String {
        val clean = profileId.ifBlank { ps.salsa.tvlauncher.data.local.LauncherPreferences.DEFAULT_PROFILE_ID }
        return if (clean == ps.salsa.tvlauncher.data.local.LauncherPreferences.DEFAULT_PROFILE_ID) {
            baseKey
        } else {
            "p_${clean}_$baseKey"
        }
    }

    fun clearProfileCache(context: Context, profileId: String) {
        if (profileId.isBlank() || profileId == ps.salsa.tvlauncher.data.local.LauncherPreferences.DEFAULT_PROFILE_ID) return
        try {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val prefix = "p_${profileId}_"
            val keysToRemove = prefs.all.keys.filter { it.startsWith(prefix) }
            if (keysToRemove.isNotEmpty()) {
                val editor = prefs.edit()
                for (k in keysToRemove) editor.remove(k)
                editor.apply()
            }
        } catch (_: Exception) {}
    }

    fun syncProfilesFromWeatherStore(
        context: Context,
        profileSettings: Map<String, WeatherUserSettings>,
        validProfileIds: Set<String>? = null
    ) {
        try {
            val appContext = context.applicationContext
            val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val editor = prefs.edit()
            if (validProfileIds != null) {
                for (existingKey in prefs.all.keys.toList()) {
                    if (existingKey.startsWith("p_")) {
                        val matchesValid = validProfileIds.any { id ->
                            id != ps.salsa.tvlauncher.data.local.LauncherPreferences.DEFAULT_PROFILE_ID &&
                                existingKey.startsWith("p_${id}_")
                        }
                        if (!matchesValid) {
                            editor.remove(existingKey)
                        }
                    }
                }
            }
            for ((profileId, settings) in profileSettings) {
                editor.putBoolean(scopedKey(KEY_GPS_ENABLED, profileId), settings.isGpsEnabled)
                val manual = settings.manualCity
                if (manual != null) {
                    editor.putBoolean(scopedKey(KEY_MANUAL_ENABLED, profileId), true)
                    editor.putString(scopedKey(KEY_MANUAL_CITY_NAME, profileId), manual.name)
                    editor.putString(scopedKey(KEY_MANUAL_RAW_CITY, profileId), manual.rawEnglishName)
                    editor.putFloat(scopedKey(KEY_MANUAL_LAT, profileId), manual.latitude.toFloat())
                    editor.putFloat(scopedKey(KEY_MANUAL_LON, profileId), manual.longitude.toFloat())
                } else {
                    editor.putBoolean(scopedKey(KEY_MANUAL_ENABLED, profileId), false)
                    editor.remove(scopedKey(KEY_MANUAL_CITY_NAME, profileId))
                    editor.remove(scopedKey(KEY_MANUAL_RAW_CITY, profileId))
                    editor.remove(scopedKey(KEY_MANUAL_LAT, profileId))
                    editor.remove(scopedKey(KEY_MANUAL_LON, profileId))
                }
            }
            editor.apply()
            isInitialized = false
        } catch (_: Exception) {}
    }

    fun isManualCityEnabled(
        context: Context,
        profileId: String = currentProfileId(context)
    ): Boolean {
        return try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.getBoolean(scopedKey(KEY_MANUAL_ENABLED, profileId), false) &&
                prefs.contains(scopedKey(KEY_MANUAL_LAT, profileId)) &&
                prefs.contains(scopedKey(KEY_MANUAL_LON, profileId))
        } catch (_: Exception) {
            false
        }
    }

    fun getSavedManualCity(
        context: Context,
        languageCode: String,
        profileId: String = currentProfileId(context)
    ): WeatherCityCandidate? {
        return try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            if (!prefs.getBoolean(scopedKey(KEY_MANUAL_ENABLED, profileId), false)) return null
            val latKey = scopedKey(KEY_MANUAL_LAT, profileId)
            val lonKey = scopedKey(KEY_MANUAL_LON, profileId)
            if (!prefs.contains(latKey) || !prefs.contains(lonKey)) return null
            val lat = prefs.getFloat(latKey, Float.NaN).toDouble()
            val lon = prefs.getFloat(lonKey, Float.NaN).toDouble()
            if (!isValidCoordinate(lat, lon)) return null
            val effectiveLang = LocaleHelper.getEffectiveLanguage(languageCode)
            val savedRaw = prefs.getString(scopedKey(KEY_MANUAL_RAW_CITY, profileId), "")?.trim().orEmpty()
            val savedName = prefs.getString(scopedKey(KEY_MANUAL_CITY_NAME, profileId), savedRaw)?.trim().orEmpty()
            val displayBase = savedName.ifBlank { savedRaw }.ifBlank {
                String.format(Locale.US, "%.2f, %.2f", lat, lon)
            }
            val localized = translateKnownCityOrNull(savedRaw, effectiveLang)
                ?: translateKnownCityOrNull(savedName, effectiveLang)
                ?: LocaleHelper.sanitizeForCairoFont(displayBase)
            WeatherCityCandidate(
                name = localized,
                rawEnglishName = savedRaw.ifBlank { displayBase },
                latitude = lat,
                longitude = lon
            )
        } catch (_: Exception) {
            null
        }
    }

    fun isGpsPreferenceEnabled(
        context: Context,
        profileId: String = currentProfileId(context)
    ): Boolean {
        return try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.getBoolean(scopedKey(KEY_GPS_ENABLED, profileId), true)
        } catch (_: Exception) {
            true
        }
    }

    fun setGpsPreferenceEnabled(context: Context, enabled: Boolean, appLanguage: String) {
        val appContext = context.applicationContext
        val profileId = currentProfileId(appContext)
        try {
            val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putBoolean(scopedKey(KEY_GPS_ENABLED, profileId), enabled).apply()
        } catch (_: Exception) {}
        scope.launch {
            try {
                WeatherPreferencesStore(appContext).setGpsEnabled(enabled)
            } catch (_: Exception) {}
        }
        if (!isManualCityEnabled(appContext, profileId)) {
            refreshWeatherAsync(appContext, appLanguage, forceLocation = true)
        }
    }

    fun setManualCity(
        context: Context,
        city: WeatherCityCandidate,
        appLanguage: String
    ) {
        val appContext = context.applicationContext
        val targetProfileId = currentProfileId(appContext)
        activeCacheProfileId = targetProfileId
        isInitialized = true
        val effectiveLang = LocaleHelper.getEffectiveLanguage(appLanguage)
        val cleanName = LocaleHelper.sanitizeForCairoFont(
            translateKnownCityOrNull(city.rawEnglishName, effectiveLang)
                ?: city.name.trim().ifBlank { city.rawEnglishName }
        )
        val cleanRaw = city.rawEnglishName.trim().ifBlank { cleanName }
        val normalizedCandidate = city.copy(name = cleanName, rawEnglishName = cleanRaw)
        try {
            val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit()
                .putBoolean(scopedKey(KEY_MANUAL_ENABLED, targetProfileId), true)
                .putString(scopedKey(KEY_MANUAL_CITY_NAME, targetProfileId), cleanName)
                .putString(scopedKey(KEY_MANUAL_RAW_CITY, targetProfileId), cleanRaw)
                .putFloat(scopedKey(KEY_MANUAL_LAT, targetProfileId), city.latitude.toFloat())
                .putFloat(scopedKey(KEY_MANUAL_LON, targetProfileId), city.longitude.toFloat())
                .apply()
        } catch (_: Exception) {}

        lastDetectedLat = city.latitude
        lastDetectedLon = city.longitude
        lastDetectedRawCity = cleanRaw
        lastDetectedSource = WeatherLocationSource.MANUAL

        val loadingState = _weatherState.value.copy(
            cityName = cleanName,
            rawEnglishCity = cleanRaw,
            latitude = city.latitude,
            longitude = city.longitude,
            locationSource = WeatherLocationSource.MANUAL,
            languageCode = effectiveLang,
            isLoading = true,
            hasError = false,
            errorMessage = null
        )
        _weatherState.value = loadingState
        saveCachedWeather(appContext, loadingState, targetProfileId)

        scope.launch {
            try {
                WeatherPreferencesStore(appContext).saveManualCity(normalizedCandidate)
            } catch (_: Exception) {}
            fetchMutex.withLock {
                try {
                    val fresh = fetchOpenMeteoWeather(
                        lat = city.latitude,
                        lon = city.longitude,
                        cityName = cleanName,
                        rawCity = cleanRaw,
                        effectiveLang = effectiveLang,
                        locationSource = WeatherLocationSource.MANUAL
                    )
                    if (fresh != null) {
                        saveCachedWeather(appContext, fresh, targetProfileId)
                        if (currentProfileId(appContext) == targetProfileId) {
                            _weatherState.value = fresh
                        }
                    } else if (currentProfileId(appContext) == targetProfileId) {
                        val cur = _weatherState.value
                        _weatherState.value = cur.copy(
                            isLoading = false,
                            isOffline = cur.hasLoadedData,
                            hasError = !cur.hasLoadedData,
                            errorMessage = getLocalizedStrings(effectiveLang).errorTitle
                        )
                    }
                } catch (_: Exception) {
                    if (currentProfileId(appContext) == targetProfileId) {
                        val cur = _weatherState.value
                        _weatherState.value = cur.copy(
                            isLoading = false,
                            isOffline = cur.hasLoadedData,
                            hasError = !cur.hasLoadedData,
                            errorMessage = getLocalizedStrings(effectiveLang).errorTitle
                        )
                    }
                }
            }
        }
    }

    fun enableAutoLocation(context: Context, appLanguage: String) {
        val appContext = context.applicationContext
        val targetProfileId = currentProfileId(appContext)
        activeCacheProfileId = targetProfileId
        try {
            val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit()
                .putBoolean(scopedKey(KEY_MANUAL_ENABLED, targetProfileId), false)
                .putBoolean(scopedKey(KEY_GPS_ENABLED, targetProfileId), true)
                .remove(scopedKey(KEY_MANUAL_CITY_NAME, targetProfileId))
                .remove(scopedKey(KEY_MANUAL_RAW_CITY, targetProfileId))
                .remove(scopedKey(KEY_MANUAL_LAT, targetProfileId))
                .remove(scopedKey(KEY_MANUAL_LON, targetProfileId))
                .apply()
        } catch (_: Exception) {}

        scope.launch {
            try {
                WeatherPreferencesStore(appContext).clearManualCity(enableGps = true)
            } catch (_: Exception) {}
        }

        lastDetectedLat = null
        lastDetectedLon = null
        lastDetectedRawCity = null
        lastDetectedSource = null

        refreshWeatherAsync(
            context = appContext,
            appLanguage = appLanguage,
            forceLocation = true
        )
    }

    suspend fun searchCities(
        query: String,
        languageCode: String
    ): WeatherCitySearchResult = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.length < 2) {
            return@withContext WeatherCitySearchResult.Success(emptyList())
        }
        val effectiveLang = LocaleHelper.getEffectiveLanguage(languageCode)
        try {
            val encoded = URLEncoder.encode(clean, "UTF-8")
            val url = "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=10&language=$effectiveLang&format=json"
            val jsonStr = httpGet(url, timeoutMs = 4500)
                ?: return@withContext WeatherCitySearchResult.NetworkError
            val root = JSONObject(jsonStr)
            val results = root.optJSONArray("results")
                ?: return@withContext WeatherCitySearchResult.Success(emptyList())
            val seen = LinkedHashSet<String>()
            val candidates = mutableListOf<WeatherCityCandidate>()
            for (i in 0 until results.length()) {
                val item = results.optJSONObject(i) ?: continue
                val lat = item.optDouble("latitude", Double.NaN)
                val lon = item.optDouble("longitude", Double.NaN)
                val name = item.optString("name", "").trim()
                if (!isValidCoordinate(lat, lon) || name.isBlank()) continue
                val admin1 = item.optString("admin1", "").trim()
                val country = item.optString("country", "").trim()
                val dedupKey = "${name.lowercase(Locale.ROOT)}|${(lat * 10).roundToInt()}|${(lon * 10).roundToInt()}"
                if (!seen.add(dedupKey)) continue
                val sanitizedName = LocaleHelper.sanitizeForCairoFont(
                    translateKnownCityOrNull(name, effectiveLang) ?: name
                )
                candidates.add(
                    WeatherCityCandidate(
                        name = sanitizedName,
                        rawEnglishName = name,
                        adminArea = LocaleHelper.sanitizeForCairoFont(admin1),
                        country = LocaleHelper.sanitizeForCairoFont(country),
                        latitude = lat,
                        longitude = lon
                    )
                )
            }
            WeatherCitySearchResult.Success(candidates)
        } catch (_: Exception) {
            WeatherCitySearchResult.NetworkError
        }
    }

    fun getPopularCities(languageCode: String): List<WeatherCityCandidate> {
        val effectiveLang = LocaleHelper.getEffectiveLanguage(languageCode)
        val isArabic = effectiveLang in setOf("ar", "fa", "ur")
        data class Seed(
            val arName: String,
            val enName: String,
            val arCountry: String,
            val enCountry: String,
            val lat: Double,
            val lon: Double
        )
        val seeds = listOf(
            Seed("القدس", "Jerusalem", "فلسطين", "Palestine", 31.7683, 35.2137),
            Seed("غزة", "Gaza", "فلسطين", "Palestine", 31.5017, 34.4668),
            Seed("رام الله", "Ramallah", "فلسطين", "Palestine", 31.9038, 35.2034),
            Seed("الرياض", "Riyadh", "السعودية", "Saudi Arabia", 24.7136, 46.6753),
            Seed("جدة", "Jeddah", "السعودية", "Saudi Arabia", 21.4858, 39.1925),
            Seed("مكة المكرمة", "Makkah", "السعودية", "Saudi Arabia", 21.3891, 39.8579),
            Seed("دبي", "Dubai", "الإمارات", "UAE", 25.2048, 55.2708),
            Seed("أبوظبي", "Abu Dhabi", "الإمارات", "UAE", 24.4539, 54.3773),
            Seed("الدوحة", "Doha", "قطر", "Qatar", 25.2854, 51.5310),
            Seed("الكويت", "Kuwait City", "الكويت", "Kuwait", 29.3759, 47.9774),
            Seed("عمّان", "Amman", "الأردن", "Jordan", 31.9454, 35.9284),
            Seed("القاهرة", "Cairo", "مصر", "Egypt", 30.0444, 31.2357),
            Seed("بيروت", "Beirut", "لبنان", "Lebanon", 33.8938, 35.5018),
            Seed("بغداد", "Baghdad", "العراق", "Iraq", 33.3152, 44.3661),
            Seed("إسطنبول", "Istanbul", "تركيا", "Turkey", 41.0082, 28.9784),
            Seed("لندن", "London", "المملكة المتحدة", "United Kingdom", 51.5072, -0.1276),
            Seed("باريس", "Paris", "فرنسا", "France", 48.8566, 2.3522),
            Seed("نيويورك", "New York", "الولايات المتحدة", "United States", 40.7128, -74.0060)
        )
        return seeds.map { s ->
            WeatherCityCandidate(
                name = if (isArabic) s.arName else s.enName,
                rawEnglishName = s.enName,
                country = if (isArabic) s.arCountry else s.enCountry,
                latitude = s.lat,
                longitude = s.lon
            )
        }
    }

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun onActiveProfileChanged(
        context: Context,
        appLanguage: String,
        triggerRefresh: Boolean = true
    ) {
        val appContext = context.applicationContext
        val profileId = currentProfileId(appContext)
        if (isInitialized && activeCacheProfileId == profileId) {
            return
        }
        val effectiveLang = LocaleHelper.getEffectiveLanguage(appLanguage)
        activeCacheProfileId = profileId
        isInitialized = true
        lastDetectedLat = null
        lastDetectedLon = null
        lastDetectedRawCity = null
        lastDetectedSource = null
        loadCachedWeather(appContext, effectiveLang, profileId)
        if (triggerRefresh) {
            val isManual = isManualCityEnabled(appContext, profileId)
            refreshWeatherAsync(appContext, effectiveLang, forceLocation = !isManual)
        }
    }

    fun ensureInitialized(context: Context, appLanguage: String) {
        val appContext = context.applicationContext
        val profileId = currentProfileId(appContext)
        val effectiveLang = LocaleHelper.getEffectiveLanguage(appLanguage)
        val isManual = isManualCityEnabled(appContext, profileId)
        val gpsAllowed = isGpsPreferenceEnabled(appContext, profileId)
        if (!isInitialized || activeCacheProfileId != profileId) {
            activeCacheProfileId = profileId
            isInitialized = true
            lastDetectedLat = null
            lastDetectedLon = null
            lastDetectedRawCity = null
            lastDetectedSource = null
            loadCachedWeather(appContext, effectiveLang, profileId)
            refreshWeatherAsync(appContext, effectiveLang, forceLocation = false)
        } else {
            val current = _weatherState.value
            val ageMs = System.currentTimeMillis() - current.fetchedAtMillis
            val canUpgradeToGps = !isManual &&
                gpsAllowed &&
                hasLocationPermission(appContext) &&
                current.locationSource != WeatherLocationSource.GPS
            val hasUntranslatedLatinCity = effectiveLang in setOf("ar", "fa", "ur") &&
                current.cityName.any { it in 'A'..'Z' || it in 'a'..'z' }
            if (current.languageCode != effectiveLang || hasUntranslatedLatinCity) {
                // Re-localize immediately and refresh city name in background
                _weatherState.value = relocalizeWeatherData(current, effectiveLang)
                refreshWeatherAsync(appContext, effectiveLang, forceLocation = canUpgradeToGps)
            } else if (canUpgradeToGps) {
                refreshWeatherAsync(appContext, effectiveLang, forceLocation = true)
            } else if (ageMs > 15 * 60 * 1000L) {
                refreshWeatherAsync(appContext, effectiveLang, forceLocation = false)
            }
        }
    }

    fun refreshWeatherAsync(
        context: Context,
        appLanguage: String,
        forceLocation: Boolean = false
    ) {
        val appContext = context.applicationContext
        val targetProfileId = currentProfileId(appContext)
        val effectiveLang = LocaleHelper.getEffectiveLanguage(appLanguage)
        scope.launch {
            fetchMutex.withLock {
                try {
                    if (currentProfileId(appContext) != targetProfileId) return@withLock
                    // Hydrate from DataStore full snapshot cache once if not loaded yet
                    if (!_weatherState.value.hasLoadedData) {
                        val dsJson = try {
                            WeatherPreferencesStore(appContext).readCachedWeatherJson(targetProfileId)
                        } catch (_: Exception) {
                            null
                        }
                        if (!dsJson.isNullOrBlank() && currentProfileId(appContext) == targetProfileId) {
                            deserializeWeatherJson(dsJson, effectiveLang)?.let { restored ->
                                _weatherState.value = restored.copy(isLoading = true)
                            }
                        }
                    }

                    if (currentProfileId(appContext) == targetProfileId) {
                        _weatherState.value = _weatherState.value.copy(
                            isLoading = true,
                            hasError = false,
                            errorMessage = null
                        )
                    }
                    val isManual = isManualCityEnabled(appContext, targetProfileId)
                    if (forceLocation && !isManual) {
                        lastDetectedLat = null
                        lastDetectedLon = null
                        lastDetectedRawCity = null
                        lastDetectedSource = null
                    }
                    val location = detectLocation(appContext, effectiveLang, forceLocation && !isManual)
                    val fresh = fetchOpenMeteoWeather(
                        lat = location.lat,
                        lon = location.lon,
                        cityName = location.localizedCity,
                        rawCity = location.rawCity,
                        effectiveLang = effectiveLang,
                        locationSource = location.source
                    )
                    if (fresh != null) {
                        saveCachedWeather(appContext, fresh, targetProfileId)
                        if (currentProfileId(appContext) == targetProfileId) {
                            _weatherState.value = fresh
                        }
                    } else if (currentProfileId(appContext) == targetProfileId) {
                        val cur = _weatherState.value
                        val relocalized = relocalizeWeatherData(cur, effectiveLang).copy(
                            cityName = location.localizedCity,
                            rawEnglishCity = location.rawCity,
                            locationSource = location.source,
                            isLoading = false,
                            isOffline = cur.hasLoadedData,
                            hasError = !cur.hasLoadedData,
                            errorMessage = getLocalizedStrings(effectiveLang).errorTitle
                        )
                        _weatherState.value = relocalized
                    }
                } catch (_: Exception) {
                    if (currentProfileId(appContext) == targetProfileId) {
                        val cur = _weatherState.value
                        _weatherState.value = cur.copy(
                            isLoading = false,
                            isOffline = cur.hasLoadedData,
                            hasError = !cur.hasLoadedData,
                            errorMessage = getLocalizedStrings(effectiveLang).errorTitle
                        )
                    }
                }
            }
        }
    }

    private data class DetectedLocation(
        val lat: Double,
        val lon: Double,
        val rawCity: String,
        val localizedCity: String,
        val source: WeatherLocationSource
    )

    private suspend fun detectLocation(
        context: Context,
        effectiveLang: String,
        forceFreshGps: Boolean
    ): DetectedLocation = withContext(Dispatchers.IO) {
        // Respect user's manual city selection whenever enabled
        val savedManual = getSavedManualCity(context, effectiveLang)
        if (savedManual != null) {
            val localized = translateKnownCityOrNull(savedManual.rawEnglishName, effectiveLang)
                ?: savedManual.name.ifBlank {
                    resolveLocalizedCityName(
                        savedManual.rawEnglishName,
                        savedManual.latitude,
                        savedManual.longitude,
                        effectiveLang
                    )
                }
            lastDetectedLat = savedManual.latitude
            lastDetectedLon = savedManual.longitude
            lastDetectedRawCity = savedManual.rawEnglishName
            lastDetectedSource = WeatherLocationSource.MANUAL
            return@withContext DetectedLocation(
                lat = savedManual.latitude,
                lon = savedManual.longitude,
                rawCity = savedManual.rawEnglishName,
                localizedCity = LocaleHelper.sanitizeForCairoFont(localized),
                source = WeatherLocationSource.MANUAL
            )
        }

        val hasPerm = isGpsPreferenceEnabled(context) && hasLocationPermission(context)
        val cachedLat = lastDetectedLat
        val cachedLon = lastDetectedLon
        val cachedRawCity = lastDetectedRawCity
        val cachedSource = lastDetectedSource
        if (
            !forceFreshGps &&
            cachedLat != null &&
            cachedLon != null &&
            !cachedRawCity.isNullOrBlank() &&
            cachedSource != null &&
            !(hasPerm && cachedSource != WeatherLocationSource.GPS)
        ) {
            val localized = if (cachedSource == WeatherLocationSource.GPS) {
                reverseGeocodeCity(context, cachedLat, cachedLon, effectiveLang)?.first
                    ?: resolveLocalizedCityName(cachedRawCity, cachedLat, cachedLon, effectiveLang)
            } else {
                resolveLocalizedCityName(cachedRawCity, cachedLat, cachedLon, effectiveLang)
            }
            return@withContext DetectedLocation(cachedLat, cachedLon, cachedRawCity, localized, cachedSource)
        }

        // 0. Primary: Device GPS / LocationManager (when location permission is granted)
        if (hasPerm) {
            val gpsLocation = getDeviceGpsLocation(context, forceFresh = forceFreshGps)
            if (gpsLocation != null) {
                val lat = gpsLocation.latitude
                val lon = gpsLocation.longitude
                val geocoded = reverseGeocodeCity(context, lat, lon, effectiveLang)
                val rawCity = geocoded?.second?.takeIf { it.isNotBlank() }
                    ?: geocoded?.first?.takeIf { it.isNotBlank() }
                    ?: String.format(Locale.US, "%.2f, %.2f", lat, lon)
                val localizedCity = geocoded?.first?.takeIf { it.isNotBlank() }
                    ?: resolveLocalizedCityName(rawCity, lat, lon, effectiveLang)
                lastDetectedLat = lat
                lastDetectedLon = lon
                lastDetectedRawCity = rawCity
                lastDetectedSource = WeatherLocationSource.GPS
                return@withContext DetectedLocation(
                    lat = lat,
                    lon = lon,
                    rawCity = rawCity,
                    localizedCity = LocaleHelper.sanitizeForCairoFont(localizedCity),
                    source = WeatherLocationSource.GPS
                )
            }
        }

        // 1. Fallback: ipwho.is
        try {
            val ipWhoLang = when (effectiveLang) {
                "ar", "en", "de", "es", "fr", "ja", "pt", "ru", "zh" -> effectiveLang
                else -> "en"
            }
            val jsonStr = httpGet("https://ipwho.is/?lang=$ipWhoLang", timeoutMs = 3800)
            if (!jsonStr.isNullOrBlank()) {
                val obj = JSONObject(jsonStr)
                if (obj.optBoolean("success", true)) {
                    val lat = obj.optDouble("latitude", Double.NaN)
                    val lon = obj.optDouble("longitude", Double.NaN)
                    val city = obj.optString("city", "").trim()
                    if (!lat.isNaN() && !lon.isNaN() && city.isNotBlank()) {
                        lastDetectedLat = lat
                        lastDetectedLon = lon
                        lastDetectedRawCity = city
                        lastDetectedSource = WeatherLocationSource.IP
                        val localized = resolveLocalizedCityName(city, lat, lon, effectiveLang)
                        return@withContext DetectedLocation(lat, lon, city, localized, WeatherLocationSource.IP)
                    }
                }
            }
        } catch (_: Exception) {}

        // 2. Fallback: get.geojs.io (HTTPS)
        try {
            val jsonStr = httpGet("https://get.geojs.io/v1/ip/geo.json", timeoutMs = 3500)
            if (!jsonStr.isNullOrBlank()) {
                val obj = JSONObject(jsonStr)
                val lat = obj.optString("latitude", "").toDoubleOrNull() ?: Double.NaN
                val lon = obj.optString("longitude", "").toDoubleOrNull() ?: Double.NaN
                val city = obj.optString("city", "").trim()
                if (!lat.isNaN() && !lon.isNaN() && city.isNotBlank()) {
                    lastDetectedLat = lat
                    lastDetectedLon = lon
                    lastDetectedRawCity = city
                    lastDetectedSource = WeatherLocationSource.IP
                    val localized = resolveLocalizedCityName(city, lat, lon, effectiveLang)
                    return@withContext DetectedLocation(lat, lon, city, localized, WeatherLocationSource.IP)
                }
            }
        } catch (_: Exception) {}

        // 3. Fallback: freeipapi.com
        try {
            val jsonStr = httpGet("https://freeipapi.com/api/json", timeoutMs = 3500)
            if (!jsonStr.isNullOrBlank()) {
                val obj = JSONObject(jsonStr)
                val lat = obj.optDouble("latitude", Double.NaN)
                val lon = obj.optDouble("longitude", Double.NaN)
                val city = obj.optString("cityName", "").trim()
                if (!lat.isNaN() && !lon.isNaN() && city.isNotBlank() && city != "-") {
                    lastDetectedLat = lat
                    lastDetectedLon = lon
                    lastDetectedRawCity = city
                    lastDetectedSource = WeatherLocationSource.IP
                    val localized = resolveLocalizedCityName(city, lat, lon, effectiveLang)
                    return@withContext DetectedLocation(lat, lon, city, localized, WeatherLocationSource.IP)
                }
            }
        } catch (_: Exception) {}

        // 4. Final fallback: device TimeZone
        val tzFallback = getFallbackLocationFromTimeZone()
        val localized = resolveLocalizedCityName(tzFallback.first, tzFallback.second, tzFallback.third, effectiveLang)
        DetectedLocation(
            lat = tzFallback.second,
            lon = tzFallback.third,
            rawCity = tzFallback.first,
            localizedCity = localized,
            source = WeatherLocationSource.TIMEZONE
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun getDeviceGpsLocation(
        context: Context,
        forceFresh: Boolean
    ): Location? {
        if (!hasLocationPermission(context)) return null
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null

        val candidateProviders = buildList {
            add(LocationManager.GPS_PROVIDER)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(LocationManager.FUSED_PROVIDER)
            }
            add(LocationManager.NETWORK_PROVIDER)
            add(LocationManager.PASSIVE_PROVIDER)
        }

        // Gather best last-known fix across providers
        var bestLastKnown: Location? = null
        for (provider in candidateProviders) {
            try {
                val loc = lm.getLastKnownLocation(provider)
                if (loc != null && isValidCoordinate(loc.latitude, loc.longitude)) {
                    val prev = bestLastKnown
                    if (prev == null ||
                        loc.time > prev.time + 2 * 60 * 1000L ||
                        (abs(loc.time - prev.time) <= 2 * 60 * 1000L && loc.accuracy < prev.accuracy)
                    ) {
                        bestLastKnown = loc
                    }
                }
            } catch (_: Exception) {}
        }

        val now = System.currentTimeMillis()
        val isLastKnownFresh = bestLastKnown != null && (now - bestLastKnown.time) < 10 * 60 * 1000L
        if (!forceFresh && isLastKnownFresh) {
            return bestLastKnown
        }

        // Request a fresh single fix from active providers (GPS first, then FUSED/NETWORK)
        val activeProviders = buildList {
            if (isProviderEnabledSafe(lm, LocationManager.GPS_PROVIDER)) add(LocationManager.GPS_PROVIDER)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && isProviderEnabledSafe(lm, LocationManager.FUSED_PROVIDER)) {
                add(LocationManager.FUSED_PROVIDER)
            }
            if (isProviderEnabledSafe(lm, LocationManager.NETWORK_PROVIDER)) add(LocationManager.NETWORK_PROVIDER)
        }

        for (provider in activeProviders) {
            val fresh = requestSingleFix(context, lm, provider, timeoutMs = if (provider == LocationManager.GPS_PROVIDER) 4500L else 3000L)
            if (fresh != null && isValidCoordinate(fresh.latitude, fresh.longitude)) {
                return fresh
            }
        }

        return bestLastKnown
    }

    private fun isProviderEnabledSafe(lm: LocationManager, provider: String): Boolean {
        return try {
            lm.allProviders.contains(provider) && lm.isProviderEnabled(provider)
        } catch (_: Exception) {
            false
        }
    }

    private fun isValidCoordinate(lat: Double, lon: Double): Boolean {
        return !lat.isNaN() && !lon.isNaN() &&
            lat in -90.0..90.0 && lon in -180.0..180.0 &&
            !(abs(lat) < 0.0001 && abs(lon) < 0.0001)
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleFix(
        context: Context,
        lm: LocationManager,
        provider: String,
        timeoutMs: Long
    ): Location? = withTimeoutOrNull(timeoutMs) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            suspendCancellableCoroutine { cont ->
                val cancelSignal = CancellationSignal()
                cont.invokeOnCancellation { cancelSignal.cancel() }
                try {
                    lm.getCurrentLocation(
                        provider,
                        cancelSignal,
                        context.mainExecutor
                    ) { location ->
                        if (cont.isActive) cont.resume(location)
                    }
                } catch (_: Exception) {
                    if (cont.isActive) cont.resume(null)
                }
            }
        } else {
            suspendCancellableCoroutine { cont ->
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        try {
                            lm.removeUpdates(this)
                        } catch (_: Exception) {}
                        if (cont.isActive) cont.resume(location)
                    }
                }
                cont.invokeOnCancellation {
                    try {
                        lm.removeUpdates(listener)
                    } catch (_: Exception) {}
                }
                try {
                    lm.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
                } catch (_: Exception) {
                    if (cont.isActive) cont.resume(null)
                }
            }
        }
    }

    /**
     * Reverse-geocodes GPS coordinates (lat, lon) into Pair(localizedCityName, englishRawCityName).
     * Tries Android Geocoder first, then BigDataCloud free reverse geocoding API, then OpenStreetMap Nominatim.
     */
    private suspend fun reverseGeocodeCity(
        context: Context,
        lat: Double,
        lon: Double,
        effectiveLang: String
    ): Pair<String, String>? {
        // 1. Android built-in Geocoder (fast, on-device / Play Services backed)
        if (Geocoder.isPresent()) {
            try {
                val locale = LocaleHelper.getLocale(effectiveLang)
                val addresses = fetchGeocoderAddresses(context, locale, lat, lon)
                val localized = extractCityFromAddresses(addresses)
                if (!localized.isNullOrBlank()) {
                    val englishName = if (effectiveLang == "en") {
                        localized
                    } else {
                        extractCityFromAddresses(fetchGeocoderAddresses(context, Locale.US, lat, lon)) ?: localized
                    }
                    return LocaleHelper.sanitizeForCairoFont(localized) to englishName
                }
            } catch (_: Exception) {}
        }

        // 2. BigDataCloud free reverse geocoding API (no key required, fast, multilingual incl. Arabic)
        try {
            val url = String.format(
                Locale.US,
                "https://api.bigdatacloud.net/data/reverse-geocode-client?latitude=%.5f&longitude=%.5f&localityLanguage=%s",
                lat,
                lon,
                effectiveLang
            )
            val jsonStr = httpGet(url, timeoutMs = 3500)
            if (!jsonStr.isNullOrBlank()) {
                val obj = JSONObject(jsonStr)
                val city = obj.optString("city", "").trim()
                    .ifBlank { obj.optString("locality", "").trim() }
                    .ifBlank { obj.optString("principalSubdivision", "").trim() }
                if (city.isNotBlank()) {
                    val localized = translateKnownCityOrNull(city, effectiveLang) ?: city
                    return LocaleHelper.sanitizeForCairoFont(localized) to city
                }
            }
        } catch (_: Exception) {}

        // 3. OpenStreetMap Nominatim reverse geocoding fallback
        try {
            val url = String.format(
                Locale.US,
                "https://nominatim.openstreetmap.org/reverse?format=json&lat=%.5f&lon=%.5f&accept-language=%s&zoom=10",
                lat,
                lon,
                effectiveLang
            )
            val jsonStr = httpGet(url, timeoutMs = 3500)
            if (!jsonStr.isNullOrBlank()) {
                val root = JSONObject(jsonStr)
                val addr = root.optJSONObject("address")
                val city = addr?.optString("city", "")?.trim().orEmpty()
                    .ifBlank { addr?.optString("town", "")?.trim().orEmpty() }
                    .ifBlank { addr?.optString("municipality", "")?.trim().orEmpty() }
                    .ifBlank { addr?.optString("village", "")?.trim().orEmpty() }
                    .ifBlank { addr?.optString("state", "")?.trim().orEmpty() }
                if (city.isNotBlank()) {
                    val localized = translateKnownCityOrNull(city, effectiveLang) ?: city
                    return LocaleHelper.sanitizeForCairoFont(localized) to city
                }
            }
        } catch (_: Exception) {}

        return null
    }

    private suspend fun fetchGeocoderAddresses(
        context: Context,
        locale: Locale,
        lat: Double,
        lon: Double
    ): List<Address> = withTimeoutOrNull(2500L) {
        val geocoder = Geocoder(context, locale)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { cont ->
                try {
                    geocoder.getFromLocation(lat, lon, 3) { results ->
                        if (cont.isActive) cont.resume(results)
                    }
                } catch (_: Exception) {
                    if (cont.isActive) cont.resume(emptyList())
                }
            }
        } else {
            withContext(Dispatchers.IO) {
                try {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(lat, lon, 3).orEmpty()
                } catch (_: Exception) {
                    emptyList()
                }
            }
        }
    }.orEmpty()

    private fun extractCityFromAddresses(addresses: List<Address>): String? {
        for (addr in addresses) {
            val candidate = addr.locality?.trim().orEmpty()
                .ifBlank { addr.subAdminArea?.trim().orEmpty() }
                .ifBlank { addr.adminArea?.trim().orEmpty() }
            if (candidate.isNotBlank()) return candidate
        }
        return null
    }

    private fun isNonLatinLanguage(effectiveLang: String): Boolean {
        return effectiveLang in setOf("ar", "fa", "ur", "ru", "el", "zh", "ja", "ko", "hi", "th")
    }

    private fun containsLatinLetters(text: String): Boolean {
        return text.any { it in 'A'..'Z' || it in 'a'..'z' }
    }

    private fun resolveLocalizedCityName(
        rawCity: String,
        lat: Double,
        lon: Double,
        effectiveLang: String
    ): String {
        val clean = rawCity.trim()
        if (clean.isBlank()) return translateKnownCity("Riyadh", effectiveLang)

        // Check built-in dictionary first for instant accurate translation
        val known = translateKnownCityOrNull(clean, effectiveLang)
        if (known != null) return known

        val nonLatinTarget = isNonLatinLanguage(effectiveLang)
        var openMeteoCandidate: String? = null

        // Query Open-Meteo multilingual geocoding API for the localized city name
        try {
            val encoded = URLEncoder.encode(clean, "UTF-8")
            val url = "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=5&language=$effectiveLang&format=json"
            val jsonStr = httpGet(url, timeoutMs = 3000)
            if (!jsonStr.isNullOrBlank()) {
                val obj = JSONObject(jsonStr)
                val results = obj.optJSONArray("results")
                if (results != null && results.length() > 0) {
                    var bestName = results.getJSONObject(0).optString("name", clean)
                    var bestDist = Double.MAX_VALUE
                    for (i in 0 until results.length()) {
                        val item = results.getJSONObject(i)
                        val rLat = item.optDouble("latitude", Double.NaN)
                        val rLon = item.optDouble("longitude", Double.NaN)
                        val rName = item.optString("name", "").trim()
                        if (!rLat.isNaN() && !rLon.isNaN() && rName.isNotBlank()) {
                            val dist = abs(rLat - lat) + abs(rLon - lon)
                            if (dist < bestDist) {
                                bestDist = dist
                                bestName = rName
                            }
                        }
                    }
                    if (bestName.isNotBlank()) {
                        val translated = translateKnownCityOrNull(bestName, effectiveLang) ?: bestName
                        if (!nonLatinTarget || !containsLatinLetters(translated)) {
                            return LocaleHelper.sanitizeForCairoFont(translated)
                        }
                        openMeteoCandidate = translated
                    }
                }
            }
        } catch (_: Exception) {}

        // If target language is non-Latin (e.g. Arabic) and the name is still Latin, reverse-geocode via BigDataCloud
        if (nonLatinTarget && isValidCoordinate(lat, lon)) {
            try {
                val bdcUrl = String.format(
                    Locale.US,
                    "https://api.bigdatacloud.net/data/reverse-geocode-client?latitude=%.5f&longitude=%.5f&localityLanguage=%s",
                    lat,
                    lon,
                    effectiveLang
                )
                val jsonStr = httpGet(bdcUrl, timeoutMs = 3200)
                if (!jsonStr.isNullOrBlank()) {
                    val obj = JSONObject(jsonStr)
                    val city = obj.optString("city", "").trim()
                        .ifBlank { obj.optString("locality", "").trim() }
                        .ifBlank { obj.optString("principalSubdivision", "").trim() }
                    if (city.isNotBlank()) {
                        val localized = translateKnownCityOrNull(city, effectiveLang) ?: city
                        if (!containsLatinLetters(localized)) {
                            return LocaleHelper.sanitizeForCairoFont(localized)
                        }
                    }
                }
            } catch (_: Exception) {}
        }

        val fallback = openMeteoCandidate ?: clean
        return LocaleHelper.sanitizeForCairoFont(translateKnownCityOrNull(fallback, effectiveLang) ?: fallback)
    }

    private fun fetchOpenMeteoAqi(lat: Double, lon: Double): Int {
        return try {
            val url = String.format(
                Locale.US,
                "https://air-quality-api.open-meteo.com/v1/air-quality?latitude=%.4f&longitude=%.4f&current=us_aqi,european_aqi",
                lat,
                lon
            )
            val jsonStr = httpGet(url, timeoutMs = 3500) ?: return 28
            val root = JSONObject(jsonStr)
            val current = root.optJSONObject("current") ?: return 28
            val usAqi = current.optInt("us_aqi", -1)
            val euAqi = current.optInt("european_aqi", -1)
            when {
                usAqi >= 0 -> usAqi.coerceIn(0, 500)
                euAqi >= 0 -> euAqi.coerceIn(0, 500)
                else -> 28
            }
        } catch (_: Exception) {
            28
        }
    }

    fun resolveCityTimeZone(timezoneId: String, utcOffsetSeconds: Int?): TimeZone {
        if (utcOffsetSeconds != null) {
            return SimpleTimeZone(utcOffsetSeconds * 1000, timezoneId.ifBlank { "CityTZ" })
        }
        val cleanId = timezoneId.trim()
        if (cleanId.isNotBlank()) {
            val tz = TimeZone.getTimeZone(cleanId)
            if (tz.id.equals(cleanId, ignoreCase = true) || cleanId.equals("GMT", ignoreCase = true) || cleanId.equals("UTC", ignoreCase = true)) {
                return tz
            }
        }
        return TimeZone.getDefault()
    }

    private fun computeSunProgress(
        sunriseHHmm: String,
        sunsetHHmm: String,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Float {
        fun parseMinutes(hhmm: String, fallback: Int): Int {
            val parts = hhmm.split(":")
            if (parts.size < 2) return fallback
            val h = parts[0].toIntOrNull() ?: return fallback
            val m = parts[1].toIntOrNull() ?: return fallback
            return (h * 60 + m).coerceIn(0, 1439)
        }
        val cal = Calendar.getInstance(timeZone)
        val nowMins = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val riseMins = parseMinutes(sunriseHHmm, 375)
        val setMins = parseMinutes(sunsetHHmm, 1100)
        if (setMins <= riseMins) return 0.5f
        return ((nowMins - riseMins).toFloat() / (setMins - riseMins).toFloat()).coerceIn(0f, 1f)
    }

    private fun fetchOpenMeteoWeather(
        lat: Double,
        lon: Double,
        cityName: String,
        rawCity: String,
        effectiveLang: String,
        locationSource: WeatherLocationSource
    ): WeatherData? {
        val url = String.format(
            Locale.US,
            "https://api.open-meteo.com/v1/forecast" +
                "?latitude=%.4f&longitude=%.4f" +
                "&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,surface_pressure,wind_speed_10m,wind_direction_10m,wind_gusts_10m,uv_index,dew_point_2m,visibility" +
                "&hourly=temperature_2m,weather_code,precipitation_probability,surface_pressure,uv_index" +
                "&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,sunrise,sunset,uv_index_max" +
                "&timezone=auto&forecast_days=6",
            lat,
            lon
        )

        val jsonStr = httpGet(url, timeoutMs = 5500) ?: return null
        val root = JSONObject(jsonStr)
        val current = root.optJSONObject("current") ?: return null
        val timezoneId = root.optString("timezone", "").trim()
        val utcOffsetSeconds = if (root.has("utc_offset_seconds") && !root.isNull("utc_offset_seconds")) {
            root.optInt("utc_offset_seconds")
        } else {
            null
        }
        val cityTimeZone = resolveCityTimeZone(timezoneId, utcOffsetSeconds)

        val currentTempC = current.optDouble("temperature_2m", 27.0).roundToInt()
        val feelsLikeC = current.optDouble("apparent_temperature", currentTempC.toDouble()).roundToInt()
        val humidity = current.optInt("relative_humidity_2m", 38).coerceIn(0, 100)
        val windSpeed = current.optDouble("wind_speed_10m", 14.0).roundToInt()
        val windGusts = current.optDouble("wind_gusts_10m", (windSpeed + 6).toDouble()).roundToInt().coerceAtLeast(windSpeed)
        val windDir = current.optInt("wind_direction_10m", 45)
        val pressure = current.optDouble("surface_pressure", 1014.0).roundToInt()
        val weatherCode = current.optInt("weather_code", 2)
        val isDay = current.optInt("is_day", 1) == 1
        val dewPointC = current.optDouble("dew_point_2m", (currentTempC - ((100 - humidity) / 5.0))).roundToInt()
        val visibilityMeters = current.optDouble("visibility", 10000.0)
        val visibilityKm = (visibilityMeters / 1000.0).coerceIn(0.2, 50.0)
        var uvIndex = current.optDouble("uv_index", Double.NaN).let {
            if (it.isNaN()) -1 else it.roundToInt()
        }

        // Parse hourly next 24h (8 points spaced by 3 hours) + pressure trend + rain chance
        val hourlyObj = root.optJSONObject("hourly")
        val hourlyTimes = hourlyObj?.optJSONArray("time")
        val hourlyTemps = hourlyObj?.optJSONArray("temperature_2m")
        val hourlyCodes = hourlyObj?.optJSONArray("weather_code")
        val hourlyPrecips = hourlyObj?.optJSONArray("precipitation_probability")
        val hourlyPressures = hourlyObj?.optJSONArray("surface_pressure")
        val hourlyUvs = hourlyObj?.optJSONArray("uv_index")

        val nowCal = Calendar.getInstance(cityTimeZone)
        val currentHour = nowCal.get(Calendar.HOUR_OF_DAY)
        val hourlyPoints = mutableListOf<HourlyTempPoint>()
        var pressureTrend = PressureTrend.STEADY
        var currentRainChance = 0

        if (hourlyTimes != null && hourlyTemps != null && hourlyTimes.length() >= 24) {
            var startIndex = 0
            val hourPrefix = String.format(Locale.US, "T%02d:", currentHour)
            for (i in 0 until minOf(26, hourlyTimes.length())) {
                if (hourlyTimes.optString(i, "").contains(hourPrefix)) {
                    startIndex = i
                    break
                }
            }
            if (uvIndex < 0 && hourlyUvs != null && startIndex < hourlyUvs.length()) {
                uvIndex = hourlyUvs.optDouble(startIndex, 5.0).roundToInt()
            }
            if (hourlyPrecips != null && startIndex < hourlyPrecips.length()) {
                currentRainChance = hourlyPrecips.optInt(startIndex, 0).coerceIn(0, 100)
            }
            if (hourlyPressures != null && hourlyPressures.length() > startIndex + 3) {
                val pNow = hourlyPressures.optDouble(startIndex, pressure.toDouble())
                val compareIdx = if (startIndex >= 3) startIndex - 3 else startIndex + 3
                val pRef = hourlyPressures.optDouble(compareIdx, pNow)
                val delta = if (startIndex >= 3) (pNow - pRef) else (pRef - pNow)
                pressureTrend = when {
                    delta >= 0.8 -> PressureTrend.RISING
                    delta <= -0.8 -> PressureTrend.FALLING
                    else -> PressureTrend.STEADY
                }
            }

            for (step in 0 until 8) {
                val idx = (startIndex + step * 3).coerceAtMost(hourlyTimes.length() - 1)
                val rawTime = hourlyTimes.optString(idx, "")
                val timeLabel = rawTime.substringAfter("T", "14:00").take(5).ifBlank {
                    String.format(Locale.US, "%02d:00", (currentHour + step * 3) % 24)
                }
                val t = hourlyTemps.optDouble(idx, currentTempC.toDouble()).roundToInt()
                val c = hourlyCodes?.optInt(idx, weatherCode) ?: weatherCode
                val precip = hourlyPrecips?.optInt(idx, 0)?.coerceIn(0, 100) ?: 0
                val hourInt = timeLabel.substringBefore(":").toIntOrNull() ?: 12
                val pointIsDay = hourInt in 6..18
                hourlyPoints.add(
                    HourlyTempPoint(
                        timeLabel = timeLabel,
                        tempC = t,
                        condition = mapWmoCodeToCondition(c, pointIsDay),
                        precipProbability = precip,
                        isNow = step == 0
                    )
                )
            }
        }

        if (hourlyPoints.size < 8) {
            hourlyPoints.clear()
            val offsets = listOf(0, 2, 3, 4, -2, -6, -4, -1)
            for (step in 0 until 8) {
                val h = (currentHour + step * 3) % 24
                hourlyPoints.add(
                    HourlyTempPoint(
                        timeLabel = String.format(Locale.US, "%02d:00", h),
                        tempC = currentTempC + offsets[step],
                        condition = mapWmoCodeToCondition(weatherCode, h in 6..18),
                        precipProbability = currentRainChance,
                        isNow = step == 0
                    )
                )
            }
        }

        if (uvIndex < 0) {
            uvIndex = if (isDay) 5 else 1
        }

        var highIdx = 0
        var lowIdx = 0
        for (i in hourlyPoints.indices) {
            if (hourlyPoints[i].tempC > hourlyPoints[highIdx].tempC) highIdx = i
            if (hourlyPoints[i].tempC < hourlyPoints[lowIdx].tempC) lowIdx = i
        }

        // Helper to extract 8 3-hourly points for a specific YYYY-MM-DD date string
        fun extractDayHourly(dateStr: String, fallbackMax: Int, fallbackMin: Int, fallbackCode: Int, fallbackPrecip: Int): List<HourlyTempPoint> {
            if (hourlyTimes != null && hourlyTemps != null && dateStr.isNotBlank()) {
                val dayIndices = mutableListOf<Int>()
                for (i in 0 until hourlyTimes.length()) {
                    if (hourlyTimes.optString(i, "").startsWith(dateStr)) {
                        dayIndices.add(i)
                    }
                }
                if (dayIndices.size >= 8) {
                    val result = mutableListOf<HourlyTempPoint>()
                    for (step in 0 until 8) {
                        val pickPos = (step * 3).coerceAtMost(dayIndices.lastIndex)
                        val idx = dayIndices[pickPos]
                        val rawTime = hourlyTimes.optString(idx, "")
                        val timeLabel = rawTime.substringAfter("T", String.format(Locale.US, "%02d:00", step * 3)).take(5)
                        val t = hourlyTemps.optDouble(idx, ((fallbackMax + fallbackMin) / 2.0)).roundToInt()
                        val c = hourlyCodes?.optInt(idx, fallbackCode) ?: fallbackCode
                        val p = hourlyPrecips?.optInt(idx, fallbackPrecip)?.coerceIn(0, 100) ?: fallbackPrecip
                        val hInt = timeLabel.substringBefore(":").toIntOrNull() ?: (step * 3)
                        result.add(
                            HourlyTempPoint(
                                timeLabel = timeLabel,
                                tempC = t,
                                condition = mapWmoCodeToCondition(c, hInt in 6..18),
                                precipProbability = p,
                                isNow = false
                            )
                        )
                    }
                    return result
                }
            }
            val wave = listOf(0.15f, 0.05f, 0.25f, 0.65f, 0.95f, 1.0f, 0.70f, 0.35f)
            return (0 until 8).map { step ->
                val h = step * 3
                val temp = (fallbackMin + (fallbackMax - fallbackMin) * wave[step]).roundToInt()
                HourlyTempPoint(
                    timeLabel = String.format(Locale.US, "%02d:00", h),
                    tempC = temp,
                    condition = mapWmoCodeToCondition(fallbackCode, h in 6..18),
                    precipProbability = fallbackPrecip,
                    isNow = false
                )
            }
        }

        // Parse 5-day forecast (starting Today so user can inspect Today + next 4 days on the chart!)
        val dailyObj = root.optJSONObject("daily")
        val dailyTimes = dailyObj?.optJSONArray("time")
        val dailyCodes = dailyObj?.optJSONArray("weather_code")
        val dailyMax = dailyObj?.optJSONArray("temperature_2m_max")
        val dailyMin = dailyObj?.optJSONArray("temperature_2m_min")
        val dailyPrecip = dailyObj?.optJSONArray("precipitation_probability_max")
        val dailySunrise = dailyObj?.optJSONArray("sunrise")
        val dailySunset = dailyObj?.optJSONArray("sunset")

        val todayHighC = dailyMax?.optDouble(0, hourlyPoints[highIdx].tempC.toDouble())?.roundToInt()
            ?: hourlyPoints[highIdx].tempC
        val todayLowC = dailyMin?.optDouble(0, hourlyPoints[lowIdx].tempC.toDouble())?.roundToInt()
            ?: hourlyPoints[lowIdx].tempC
        val todayRainMax = dailyPrecip?.optInt(0, currentRainChance)?.coerceIn(0, 100)
            ?: currentRainChance
        val todaySunrise = dailySunrise?.optString(0, "")?.substringAfter("T", "")?.take(5).orEmpty().ifBlank { "06:15" }
        val todaySunset = dailySunset?.optString(0, "")?.substringAfter("T", "")?.take(5).orEmpty().ifBlank { "18:20" }
        val sunProgress = computeSunProgress(todaySunrise, todaySunset, cityTimeZone)

        val dailyForecasts = mutableListOf<DailyForecastItem>()
        val sdfParse = SimpleDateFormat("yyyy-MM-dd", Locale.US)

        if (dailyTimes != null && dailyMax != null && dailyMin != null && dailyTimes.length() >= 1) {
            val count = minOf(5, dailyTimes.length())
            for (i in 0 until count) {
                val dateStr = dailyTimes.optString(i, "")
                val dateMillis = try {
                    sdfParse.parse(dateStr)?.time ?: (System.currentTimeMillis() + i * 86400_000L)
                } catch (_: Exception) {
                    System.currentTimeMillis() + i * 86400_000L
                }
                val code = dailyCodes?.optInt(i, weatherCode) ?: weatherCode
                val maxT = dailyMax.optDouble(i, (currentTempC + 3).toDouble()).roundToInt()
                val minT = dailyMin.optDouble(i, (currentTempC - 8).toDouble()).roundToInt()
                val precip = dailyPrecip?.optInt(i, 0)?.coerceIn(0, 100) ?: 0
                val sr = dailySunrise?.optString(i, "")?.substringAfter("T", "")?.take(5).orEmpty().ifBlank { todaySunrise }
                val ss = dailySunset?.optString(i, "")?.substringAfter("T", "")?.take(5).orEmpty().ifBlank { todaySunset }
                val dayLabel = if (i == 0) {
                    getLocalizedStrings(effectiveLang).todayLabel
                } else {
                    formatDayAndDate(dateMillis, effectiveLang)
                }
                val dayHourly = if (i == 0) {
                    hourlyPoints
                } else {
                    extractDayHourly(dateStr, maxT, minT, code, precip)
                }
                dailyForecasts.add(
                    DailyForecastItem(
                        dateMillis = dateMillis,
                        dayLabel = dayLabel,
                        condition = mapWmoCodeToCondition(code, isDay = true),
                        maxTempC = maxT,
                        minTempC = minT,
                        precipProbability = precip,
                        sunriseTime = sr,
                        sunsetTime = ss,
                        hourlyPoints = dayHourly
                    )
                )
            }
        }

        if (dailyForecasts.size < 5) {
            dailyForecasts.clear()
            for (i in 0 until 5) {
                val dm = System.currentTimeMillis() + i * 86400_000L
                val maxT = currentTempC + 4 - (i % 2)
                val minT = currentTempC - 8 + (i % 3)
                val cond = if (i % 2 == 1) WeatherConditionType.PARTLY_CLOUDY_DAY else WeatherConditionType.CLEAR_DAY
                dailyForecasts.add(
                    DailyForecastItem(
                        dateMillis = dm,
                        dayLabel = if (i == 0) getLocalizedStrings(effectiveLang).todayLabel else formatDayAndDate(dm, effectiveLang),
                        condition = cond,
                        maxTempC = maxT,
                        minTempC = minT,
                        precipProbability = if (i % 2 == 1) 15 else 5,
                        sunriseTime = todaySunrise,
                        sunsetTime = todaySunset,
                        hourlyPoints = if (i == 0) hourlyPoints else extractDayHourly("", maxT, minT, weatherCode, 10)
                    )
                )
            }
        }

        // Fetch Air Quality (Open-Meteo Air Quality endpoint — no API key)
        val aqi = fetchOpenMeteoAqi(lat, lon)
        val updatedTime = SimpleDateFormat("HH:mm", Locale.US).format(Date())

        return WeatherData(
            cityName = cityName,
            rawEnglishCity = rawCity,
            latitude = lat,
            longitude = lon,
            currentTempC = currentTempC,
            feelsLikeC = feelsLikeC,
            weatherCode = weatherCode,
            isDay = isDay,
            conditionType = mapWmoCodeToCondition(weatherCode, isDay),
            humidityPercent = humidity,
            windSpeedKmh = windSpeed,
            windDirectionDeg = windDir,
            pressureHpa = pressure,
            uvIndex = uvIndex.coerceIn(0, 12),
            hourlyPoints = hourlyPoints,
            high24hC = hourlyPoints[highIdx].tempC,
            low24hC = hourlyPoints[lowIdx].tempC,
            high24hIndex = highIdx,
            low24hIndex = lowIdx,
            dailyForecasts = dailyForecasts,
            lastUpdatedTime = updatedTime,
            fetchedAtMillis = System.currentTimeMillis(),
            languageCode = effectiveLang,
            isLoading = false,
            locationSource = locationSource,
            todayHighC = todayHighC,
            todayLowC = todayLowC,
            rainChancePercent = maxOf(currentRainChance, todayRainMax),
            windGustsKmh = windGusts,
            pressureTrend = pressureTrend,
            sunriseTime = todaySunrise,
            sunsetTime = todaySunset,
            sunProgress = sunProgress,
            visibilityKm = visibilityKm,
            dewPointC = dewPointC,
            aqiIndex = aqi,
            isOffline = false,
            hasError = false,
            errorMessage = null,
            hasLoadedData = true,
            timezoneId = timezoneId,
            utcOffsetSeconds = utcOffsetSeconds
        )
    }

    fun convertTemp(tempC: Int, isFahrenheit: Boolean): Int {
        return if (isFahrenheit) ((tempC * 9.0 / 5.0) + 32.0).roundToInt() else tempC
    }

    fun formatTempNumber(tempC: Int, isFahrenheit: Boolean, languageCode: String): String {
        val value = convertTemp(tempC, isFahrenheit)
        return formatLocalizedDigits(value.toString(), languageCode)
    }

    fun formatTempWithUnit(tempC: Int, isFahrenheit: Boolean, languageCode: String): String {
        val num = formatTempNumber(tempC, isFahrenheit, languageCode)
        val unit = if (isFahrenheit) "°F" else "°C"
        return "$num$unit"
    }

    fun formatWindSpeed(kmh: Int, isFahrenheit: Boolean, languageCode: String): Pair<String, String> {
        val strings = getLocalizedStrings(languageCode)
        return if (isFahrenheit) {
            val mph = (kmh * 0.621371).roundToInt()
            formatLocalizedDigits(mph.toString(), languageCode) to strings.mphUnit
        } else {
            formatLocalizedDigits(kmh.toString(), languageCode) to strings.kmhUnit
        }
    }

    fun formatVisibility(km: Double, isFahrenheit: Boolean, languageCode: String): Pair<String, String> {
        val strings = getLocalizedStrings(languageCode)
        return if (isFahrenheit) {
            val miles = km * 0.621371
            val txt = if (miles >= 10.0) miles.roundToInt().toString() else String.format(Locale.US, "%.1f", miles)
            formatLocalizedDigits(txt, languageCode) to strings.miUnit
        } else {
            val txt = if (km >= 10.0) km.roundToInt().toString() else String.format(Locale.US, "%.1f", km)
            formatLocalizedDigits(txt, languageCode) to strings.kmUnit
        }
    }

    fun formatLocalizedDigits(raw: String, languageCode: String): String {
        // Keep clean tabular ASCII digits for Arabic Cairo font clarity (matches Launcher LocaleHelper convention)
        val lang = LocaleHelper.getEffectiveLanguage(languageCode)
        return if (lang == "fa" || lang == "ur") raw else raw
    }

    fun getPressureTrendLabel(trend: PressureTrend, languageCode: String): String {
        val lang = LocaleHelper.getEffectiveLanguage(languageCode)
        return when (lang) {
            "ar" -> when (trend) {
                PressureTrend.RISING -> "مرتفع"
                PressureTrend.FALLING -> "منخفض"
                PressureTrend.STEADY -> "مستقر"
            }
            "fr" -> when (trend) {
                PressureTrend.RISING -> "En hausse"
                PressureTrend.FALLING -> "En baisse"
                PressureTrend.STEADY -> "Stable"
            }
            "de" -> when (trend) {
                PressureTrend.RISING -> "Steigend"
                PressureTrend.FALLING -> "Fallend"
                PressureTrend.STEADY -> "Stabil"
            }
            "tr" -> when (trend) {
                PressureTrend.RISING -> "Yükseliyor"
                PressureTrend.FALLING -> "Düşüyor"
                PressureTrend.STEADY -> "Sabit"
            }
            "es" -> when (trend) {
                PressureTrend.RISING -> "Subiendo"
                PressureTrend.FALLING -> "Bajando"
                PressureTrend.STEADY -> "Estable"
            }
            "ru" -> when (trend) {
                PressureTrend.RISING -> "Растёт"
                PressureTrend.FALLING -> "Падает"
                PressureTrend.STEADY -> "Стабильно"
            }
            "fa" -> when (trend) {
                PressureTrend.RISING -> "افزایشی"
                PressureTrend.FALLING -> "کاهشی"
                PressureTrend.STEADY -> "پایدار"
            }
            "ur" -> when (trend) {
                PressureTrend.RISING -> "بڑھتا ہوا"
                PressureTrend.FALLING -> "گرتا ہوا"
                PressureTrend.STEADY -> "مستحکم"
            }
            "it" -> when (trend) {
                PressureTrend.RISING -> "In aumento"
                PressureTrend.FALLING -> "In calo"
                PressureTrend.STEADY -> "Stabile"
            }
            "pt" -> when (trend) {
                PressureTrend.RISING -> "Subindo"
                PressureTrend.FALLING -> "Caindo"
                PressureTrend.STEADY -> "Estável"
            }
            "pl" -> when (trend) {
                PressureTrend.RISING -> "Rośnie"
                PressureTrend.FALLING -> "Spada"
                PressureTrend.STEADY -> "Stabilne"
            }
            "nl" -> when (trend) {
                PressureTrend.RISING -> "Stijgend"
                PressureTrend.FALLING -> "Dalend"
                PressureTrend.STEADY -> "Stabiel"
            }
            "el" -> when (trend) {
                PressureTrend.RISING -> "Ανοδική"
                PressureTrend.FALLING -> "Πτωτική"
                PressureTrend.STEADY -> "Σταθερή"
            }
            "id", "in" -> when (trend) {
                PressureTrend.RISING -> "Naik"
                PressureTrend.FALLING -> "Turun"
                PressureTrend.STEADY -> "Stabil"
            }
            "vi" -> when (trend) {
                PressureTrend.RISING -> "Tăng"
                PressureTrend.FALLING -> "Giảm"
                PressureTrend.STEADY -> "Ổn định"
            }
            "th" -> when (trend) {
                PressureTrend.RISING -> "เพิ่มขึ้น"
                PressureTrend.FALLING -> "ลดลง"
                PressureTrend.STEADY -> "คงที่"
            }
            "zh" -> when (trend) {
                PressureTrend.RISING -> "上升"
                PressureTrend.FALLING -> "下降"
                PressureTrend.STEADY -> "平稳"
            }
            "ja" -> when (trend) {
                PressureTrend.RISING -> "上昇"
                PressureTrend.FALLING -> "低下"
                PressureTrend.STEADY -> "安定"
            }
            "ko" -> when (trend) {
                PressureTrend.RISING -> "상승"
                PressureTrend.FALLING -> "하강"
                PressureTrend.STEADY -> "안정"
            }
            "hi" -> when (trend) {
                PressureTrend.RISING -> "बढ़ता हुआ"
                PressureTrend.FALLING -> "घटता हुआ"
                PressureTrend.STEADY -> "स्थिर"
            }
            else -> when (trend) {
                PressureTrend.RISING -> "Rising"
                PressureTrend.FALLING -> "Falling"
                PressureTrend.STEADY -> "Steady"
            }
        }
    }

    fun getAqiLabel(aqi: Int, languageCode: String): String {
        val lang = LocaleHelper.getEffectiveLanguage(languageCode)
        val bucket = when {
            aqi <= 50 -> 0
            aqi <= 100 -> 1
            aqi <= 150 -> 2
            aqi <= 200 -> 3
            else -> 4
        }
        return when (lang) {
            "ar" -> listOf("جيد", "متوسط", "حساس", "غير صحي", "خطير")[bucket]
            "fr" -> listOf("Bon", "Modéré", "Sensible", "Malsain", "Dangereux")[bucket]
            "de" -> listOf("Gut", "Mäßig", "Empfindlich", "Ungesund", "Gefährlich")[bucket]
            "tr" -> listOf("İyi", "Orta", "Hassas", "Sağlıksız", "Tehlikeli")[bucket]
            "es" -> listOf("Bueno", "Moderado", "Sensible", "Insalubre", "Peligroso")[bucket]
            "ru" -> listOf("Хорошо", "Умеренно", "Чувствит.", "Вредно", "Опасно")[bucket]
            "fa" -> listOf("خوب", "متوسط", "حساس", "ناسالم", "خطرناک")[bucket]
            "ur" -> listOf("اچھی", "معتدل", "حساس", "مضر", "خطرناک")[bucket]
            "it" -> listOf("Buona", "Moderata", "Sensibile", "Salubre", "Pericolosa")[bucket]
            "pt" -> listOf("Boa", "Moderada", "Sensível", "Insalubre", "Perigosa")[bucket]
            "pl" -> listOf("Dobra", "Umiarkowana", "Wrażliwa", "Niezdrowa", "Groźna")[bucket]
            "nl" -> listOf("Goed", "Matig", "Gevoelig", "Ongezond", "Gevaarlijk")[bucket]
            "el" -> listOf("Καλή", "Μέτρια", "Ευαίσθητη", "Ανθυγιεινή", "Επικίνδυνη")[bucket]
            "id", "in" -> listOf("Baik", "Sedang", "Sensitif", "Tidak Sehat", "Berbahaya")[bucket]
            "vi" -> listOf("Tốt", "Trung bình", "Nhạy cảm", "Có hại", "Nguy hiểm")[bucket]
            "th" -> listOf("ดี", "ปานกลาง", "อ่อนไหว", "ไม่ดี", "อันตราย")[bucket]
            "zh" -> listOf("优", "良", "敏感", "不健康", "严重")[bucket]
            "ja" -> listOf("良好", "普通", "敏感", "不健康", "危険")[bucket]
            "ko" -> listOf("좋음", "보통", "민감", "나쁨", "위험")[bucket]
            "hi" -> listOf("अच्छा", "मध्यम", "संवेदनशील", "अस्वस्थ", "खतरनाक")[bucket]
            else -> listOf("Good", "Moderate", "Sensitive", "Unhealthy", "Hazardous")[bucket]
        }
    }

    fun getVisibilityLabel(km: Double, languageCode: String): String {
        val lang = LocaleHelper.getEffectiveLanguage(languageCode)
        val bucket = when {
            km >= 10.0 -> 0
            km >= 5.0 -> 1
            km >= 2.0 -> 2
            else -> 3
        }
        return when (lang) {
            "ar" -> listOf("واضحة جداً", "جيدة", "متوسطة", "منخفضة")[bucket]
            "fr" -> listOf("Très claire", "Bonne", "Modérée", "Faible")[bucket]
            "de" -> listOf("Sehr klar", "Gut", "Mäßig", "Schlecht")[bucket]
            "tr" -> listOf("Çok net", "İyi", "Orta", "Düşük")[bucket]
            "es" -> listOf("Muy clara", "Buena", "Moderada", "Baja")[bucket]
            "ru" -> listOf("Отличная", "Хорошая", "Умеренная", "Низкая")[bucket]
            "fa" -> listOf("بسیار شفاف", "خوب", "متوسط", "کم")[bucket]
            "ur" -> listOf("بہت واضح", "اچھا", "معتدل", "کم")[bucket]
            "it" -> listOf("Ottima", "Buona", "Moderata", "Scarsa")[bucket]
            "pt" -> listOf("Muito nítida", "Boa", "Moderada", "Baixa")[bucket]
            "pl" -> listOf("Bardzo dobra", "Dobra", "Średnia", "Słaba")[bucket]
            "nl" -> listOf("Helder", "Goed", "Matig", "Slecht")[bucket]
            "el" -> listOf("Πολύ καθαρή", "Καλή", "Μέτρια", "Χαμηλή")[bucket]
            "id", "in" -> listOf("Sangat jelas", "Baik", "Sedang", "Buruk")[bucket]
            "vi" -> listOf("Rất rõ", "Tốt", "Trung bình", "Kém")[bucket]
            "th" -> listOf("ชัดเจนมาก", "ดี", "ปานกลาง", "ต่ำ")[bucket]
            "zh" -> listOf("极佳", "良好", "一般", "较差")[bucket]
            "ja" -> listOf("非常に良好", "良好", "普通", "不良")[bucket]
            "ko" -> listOf("매우 맑음", "좋음", "보통", "나쁨")[bucket]
            "hi" -> listOf("बिल्कुल साफ", "अच्छा", "मध्यम", "कम")[bucket]
            else -> listOf("Crystal clear", "Good", "Moderate", "Poor")[bucket]
        }
    }

    fun getDewPointLabel(dewPointC: Int, languageCode: String): String {
        val lang = LocaleHelper.getEffectiveLanguage(languageCode)
        val bucket = when {
            dewPointC < 10 -> 0
            dewPointC < 16 -> 1
            dewPointC < 21 -> 2
            else -> 3
        }
        return when (lang) {
            "ar" -> listOf("جاف ومريح", "مريح", "رطب نسبياً", "رطب جداً")[bucket]
            "fr" -> listOf("Sec et frais", "Confortable", "Humide", "Lourd")[bucket]
            "de" -> listOf("Trocken", "Angenehm", "Feucht", "Schwül")[bucket]
            "tr" -> listOf("Kuru ve ferah", "Rahat", "Nemli", "Bunaltıcı")[bucket]
            "es" -> listOf("Seco y fresco", "Agradable", "Húmedo", "Bochornoso")[bucket]
            "ru" -> listOf("Сухо", "Комфортно", "Влажно", "Душно")[bucket]
            "fa" -> listOf("خشک و مطبوع", "مطبوع", "مرطوب", "شرجی")[bucket]
            "ur" -> listOf("خشک اور آرام دہ", "آرام دہ", "نمی والا", "شدید نمی")[bucket]
            "it" -> listOf("Secco", "Gradevole", "Umido", "Afoso")[bucket]
            "pt" -> listOf("Seco", "Confortável", "Úmido", "Abafado")[bucket]
            "pl" -> listOf("Sucho", "Komfortowo", "Wilgotno", "Duszno")[bucket]
            "nl" -> listOf("Droog", "Comfortabel", "Vochtig", "Benauwd")[bucket]
            "el" -> listOf("Ξηρός", "Άνετος", "Υγρός", "Αποπνικτικός")[bucket]
            "id", "in" -> listOf("Kering", "Nyaman", "Lembap", "Gerah")[bucket]
            "vi" -> listOf("Khô ráo", "Dễ chịu", "Ẩm", "Oi bức")[bucket]
            "th" -> listOf("แห้งสบาย", "สบาย", "ชื้น", "อ้าว")[bucket]
            "zh" -> listOf("干爽", "舒适", "潮湿", "闷热")[bucket]
            "ja" -> listOf("乾燥", "快適", "多湿", "蒸し暑い")[bucket]
            "ko" -> listOf("건조함", "쾌적함", "습함", "무더움")[bucket]
            "hi" -> listOf("शुष्क", "आरामदायक", "नम", "उमस भरा")[bucket]
            else -> listOf("Dry & crisp", "Comfortable", "Humid", "Muggy")[bucket]
        }
    }

    fun getWeatherSummary(
        weather: WeatherData,
        isFahrenheit: Boolean,
        languageCode: String
    ): String {
        val lang = LocaleHelper.getEffectiveLanguage(languageCode)
        val strings = getLocalizedStrings(lang)
        val cond = getConditionLabel(weather.conditionType, lang)
        val hi = formatTempNumber(weather.todayHighC, isFahrenheit, lang)
        val lo = formatTempNumber(weather.todayLowC, isFahrenheit, lang)
        val (spd, unit) = formatWindSpeed(weather.windSpeedKmh, isFahrenheit, lang)
        val aqiText = getAqiLabel(weather.aqiIndex, lang)
        return when (lang) {
            "ar" -> if (weather.rainChancePercent >= 25) {
                "$cond اليوم • العظمى $hi° والصغرى $lo° • فرصة أمطار ${weather.rainChancePercent}% ورياح $spd $unit"
            } else {
                "$cond اليوم • العظمى $hi° والصغرى $lo° • رياح $spd $unit وجودة الهواء $aqiText"
            }
            "fa" -> if (weather.rainChancePercent >= 25) {
                "$cond امروز • بیشینه $hi° و کمینه $lo° • احتمال بارش ${weather.rainChancePercent}% و باد $spd $unit"
            } else {
                "$cond امروز • بیشینه $hi° و کمینه $lo° • باد $spd $unit و کیفیت هوا $aqiText"
            }
            "ur" -> if (weather.rainChancePercent >= 25) {
                "$cond آج • زیادہ $hi° / کم $lo° • بارش کا امکان ${weather.rainChancePercent}%، ہوا $spd $unit"
            } else {
                "$cond آج • زیادہ $hi° / کم $lo° • ہوا $spd $unit، معیارِ ہوا $aqiText"
            }
            "fr" -> if (weather.rainChancePercent >= 25) {
                "$cond • Max $hi° / Min $lo° • Pluie ${weather.rainChancePercent}%, vent $spd $unit"
            } else {
                "$cond • Max $hi° / Min $lo° • Vent $spd $unit, air $aqiText"
            }
            "de" -> if (weather.rainChancePercent >= 25) {
                "$cond • Max $hi° / Min $lo° • Regen ${weather.rainChancePercent}%, Wind $spd $unit"
            } else {
                "$cond • Max $hi° / Min $lo° • Wind $spd $unit, Luft $aqiText"
            }
            "tr" -> if (weather.rainChancePercent >= 25) {
                "$cond • Y $hi° / D $lo° • Yağış %${weather.rainChancePercent}, rüzgar $spd $unit"
            } else {
                "$cond • Y $hi° / D $lo° • Rüzgar $spd $unit, hava $aqiText"
            }
            "es" -> if (weather.rainChancePercent >= 25) {
                "$cond • Máx $hi° / Mín $lo° • Lluvia ${weather.rainChancePercent}%, viento $spd $unit"
            } else {
                "$cond • Máx $hi° / Mín $lo° • Viento $spd $unit, aire $aqiText"
            }
            "ru" -> if (weather.rainChancePercent >= 25) {
                "$cond • Макс $hi° / Мин $lo° • Осадки ${weather.rainChancePercent}%, ветер $spd $unit"
            } else {
                "$cond • Макс $hi° / Мин $lo° • Ветер $spd $unit, воздух: $aqiText"
            }
            "en" -> if (weather.rainChancePercent >= 25) {
                "$cond today • High $hi° / Low $lo° • ${weather.rainChancePercent}% chance of rain, wind $spd $unit"
            } else {
                "$cond today • High $hi° / Low $lo° • Wind $spd $unit, Air Quality $aqiText"
            }
            else -> if (weather.rainChancePercent >= 25) {
                "$cond (${strings.todayLabel}) • ${strings.highPrefix} $hi° / ${strings.lowPrefix} $lo° • ${strings.rainChanceLabel} ${weather.rainChancePercent}% • ${strings.wind} $spd $unit"
            } else {
                "$cond (${strings.todayLabel}) • ${strings.highPrefix} $hi° / ${strings.lowPrefix} $lo° • ${strings.wind} $spd $unit • ${strings.airQualityLabel}: $aqiText"
            }
        }
    }

    fun getWeatherAlert(weather: WeatherData, languageCode: String): WeatherAlert? {
        val lang = LocaleHelper.getEffectiveLanguage(languageCode)
        val strings = getLocalizedStrings(lang)
        val isAr = lang == "ar"
        val isEn = lang == "en"
        return when {
            weather.conditionType == WeatherConditionType.THUNDERSTORM -> WeatherAlert(
                title = when {
                    isAr -> "تنبيه عاصفة رعدية"
                    isEn -> "Thunderstorm Advisory"
                    else -> getConditionLabel(WeatherConditionType.THUNDERSTORM, lang)
                },
                message = when {
                    isAr -> "عواصف رعدية محتملة ورياح نشطة — تجنب الأماكن المكشوفة."
                    isEn -> "Thunderstorms and gusty winds detected nearby — stay indoors."
                    else -> "${getConditionLabel(WeatherConditionType.THUNDERSTORM, lang)} • ${strings.wind} ${weather.windGustsKmh} ${strings.kmhUnit}"
                },
                isSevere = true
            )
            weather.currentTempC >= 40 -> WeatherAlert(
                title = when {
                    isAr -> "تحذير حرارة شديدة"
                    isEn -> "Extreme Heat Advisory"
                    else -> "${strings.currentWeather}: ${weather.currentTempC}°C"
                },
                message = when {
                    isAr -> "درجات حرارة مرتفعة جداً — حافظ على شرب السوائل وتجنب الشمس المباشرة."
                    isEn -> "Very high temperatures — stay hydrated and limit direct sun exposure."
                    else -> "${strings.highPrefix} ${weather.currentTempC}°C • ${strings.uvIndex} ${weather.uvIndex}"
                },
                isSevere = true
            )
            weather.currentTempC <= 0 -> WeatherAlert(
                title = when {
                    isAr -> "تنبيه صقيع وتجمد"
                    isEn -> "Freeze Advisory"
                    else -> "${strings.currentWeather}: ${weather.currentTempC}°C"
                },
                message = when {
                    isAr -> "درجات حرارة دون الصفر — توخَّ الحذر على الطرقات."
                    isEn -> "Sub-freezing temperatures — watch for icy surfaces outdoors."
                    else -> "${strings.lowPrefix} ${weather.currentTempC}°C"
                },
                isSevere = true
            )
            weather.windGustsKmh >= 50 -> WeatherAlert(
                title = when {
                    isAr -> "تنبيه رياح قوية"
                    isEn -> "High Wind Advisory"
                    else -> "${strings.wind}: ${weather.windGustsKmh} ${strings.kmhUnit}"
                },
                message = when {
                    isAr -> "هبات رياح تصل إلى ${weather.windGustsKmh} كم/س."
                    isEn -> "Strong wind gusts up to ${weather.windGustsKmh} km/h expected."
                    else -> "${strings.gustsPrefix} ${weather.windGustsKmh} ${strings.kmhUnit}"
                },
                isSevere = false
            )
            weather.aqiIndex >= 120 -> WeatherAlert(
                title = when {
                    isAr -> "تنبيه جودة الهواء"
                    isEn -> "Air Quality Alert"
                    else -> "${strings.airQualityLabel}: ${getAqiLabel(weather.aqiIndex, lang)}"
                },
                message = when {
                    isAr -> "مؤشر جودة الهواء مرتفع (${weather.aqiIndex}) — يُنصح بتقليل الأنشطة الخارجية."
                    isEn -> "Elevated air pollution (AQI ${weather.aqiIndex}) — sensitive groups limit outdoor time."
                    else -> "${strings.airQualityLabel} ${weather.aqiIndex} (${getAqiLabel(weather.aqiIndex, lang)})"
                },
                isSevere = weather.aqiIndex >= 151
            )
            weather.uvIndex >= 8 -> WeatherAlert(
                title = when {
                    isAr -> "تنبيه أشعة UV مرتفعة"
                    isEn -> "High UV Index Alert"
                    else -> "${strings.uvIndex}: ${getUvCategoryLabel(weather.uvIndex, lang)}"
                },
                message = when {
                    isAr -> "مؤشر الأشعة فوق البنفسجية مرتفع (${weather.uvIndex}) — استخدم واقياً من الشمس."
                    isEn -> "High UV level (${weather.uvIndex}) — sun protection is strongly recommended."
                    else -> "${strings.uvIndex} ${weather.uvIndex} (${getUvCategoryLabel(weather.uvIndex, lang)})"
                },
                isSevere = false
            )
            weather.rainChancePercent >= 70 -> WeatherAlert(
                title = when {
                    isAr -> "تنبيه أمطار غزيرة"
                    isEn -> "Heavy Rain Expected"
                    else -> "${strings.rainChanceLabel}: ${weather.rainChancePercent}%"
                },
                message = when {
                    isAr -> "احتمال هطول أمطار بنسبة ${weather.rainChancePercent}% خلال الساعات القادمة."
                    isEn -> "${weather.rainChancePercent}% chance of heavy rainfall in the upcoming hours."
                    else -> "${strings.rainChanceLabel} ${weather.rainChancePercent}%"
                },
                isSevere = false
            )
            weather.visibilityKm <= 2.0 -> WeatherAlert(
                title = when {
                    isAr -> "تنبيه انخفاض الرؤية"
                    isEn -> "Low Visibility Advisory"
                    else -> "${strings.visibilityLabel}: ${getVisibilityLabel(weather.visibilityKm, lang)}"
                },
                message = when {
                    isAr -> "الضباب يقلل مدى الرؤية الأفقية — توخَّ الحذر أثناء القيادة."
                    isEn -> "Reduced visibility due to fog or haze — use caution outdoors."
                    else -> "${strings.visibilityLabel} ${String.format(Locale.US, "%.1f", weather.visibilityKm)} ${strings.kmUnit}"
                },
                isSevere = false
            )
            else -> null
        }
    }

    fun mapWmoCodeToCondition(code: Int, isDay: Boolean): WeatherConditionType {
        return when (code) {
            0, 1 -> if (isDay) WeatherConditionType.CLEAR_DAY else WeatherConditionType.CLEAR_NIGHT
            2 -> if (isDay) WeatherConditionType.PARTLY_CLOUDY_DAY else WeatherConditionType.PARTLY_CLOUDY_NIGHT
            3 -> WeatherConditionType.CLOUDY
            45, 48 -> WeatherConditionType.FOG
            51, 53, 55, 56, 57 -> WeatherConditionType.DRIZZLE
            61, 63, 65, 66, 67, 80, 81, 82 -> WeatherConditionType.RAIN
            71, 73, 75, 77, 85, 86 -> WeatherConditionType.SNOW
            95, 96, 99 -> WeatherConditionType.THUNDERSTORM
            else -> if (isDay) WeatherConditionType.PARTLY_CLOUDY_DAY else WeatherConditionType.PARTLY_CLOUDY_NIGHT
        }
    }

    private fun relocalizeWeatherData(data: WeatherData, effectiveLang: String): WeatherData {
        val localizedCity = translateKnownCityOrNull(data.rawEnglishCity, effectiveLang)
            ?: translateKnownCityOrNull(data.cityName, effectiveLang)
            ?: data.cityName
        val todayLabel = getLocalizedStrings(effectiveLang).todayLabel
        val updatedDaily = data.dailyForecasts.mapIndexed { idx, item ->
            item.copy(dayLabel = if (idx == 0) todayLabel else formatDayAndDate(item.dateMillis, effectiveLang))
        }
        return data.copy(
            cityName = localizedCity,
            dailyForecasts = updatedDaily,
            languageCode = effectiveLang
        )
    }

    fun formatDayAndDate(dateMillis: Long, effectiveLang: String): String {
        val locale = LocaleHelper.getLocale(effectiveLang)
        val cal = Calendar.getInstance().apply { timeInMillis = dateMillis }
        val dayNum = cal.get(Calendar.DAY_OF_MONTH)
        val dayName = SimpleDateFormat("EEE", locale).format(Date(dateMillis))
            .replace(".", "")
            .trim()
        val cleanDay = LocaleHelper.sanitizeForCairoFont(dayName)
        return "$cleanDay $dayNum"
    }

    fun getConditionLabel(condition: WeatherConditionType, languageCode: String): String {
        val lang = LocaleHelper.getEffectiveLanguage(languageCode)
        return when (lang) {
            "ar" -> when (condition) {
                WeatherConditionType.CLEAR_DAY -> "مشمس وصافٍ"
                WeatherConditionType.CLEAR_NIGHT -> "سماء صافية"
                WeatherConditionType.PARTLY_CLOUDY_DAY,
                WeatherConditionType.PARTLY_CLOUDY_NIGHT -> "غائم جزئياً"
                WeatherConditionType.CLOUDY -> "غائم"
                WeatherConditionType.FOG -> "ضبابي"
                WeatherConditionType.DRIZZLE -> "رذاذ خفيف"
                WeatherConditionType.RAIN -> "ممطر"
                WeatherConditionType.SNOW -> "ثلوج"
                WeatherConditionType.THUNDERSTORM -> "عاصفة رعدية"
            }
            "fr" -> when (condition) {
                WeatherConditionType.CLEAR_DAY -> "Ensoleillé"
                WeatherConditionType.CLEAR_NIGHT -> "Ciel dégagé"
                WeatherConditionType.PARTLY_CLOUDY_DAY,
                WeatherConditionType.PARTLY_CLOUDY_NIGHT -> "Partiellement nuageux"
                WeatherConditionType.CLOUDY -> "Nuageux"
                WeatherConditionType.FOG -> "Brouillard"
                WeatherConditionType.DRIZZLE -> "Bruine"
                WeatherConditionType.RAIN -> "Pluie"
                WeatherConditionType.SNOW -> "Neige"
                WeatherConditionType.THUNDERSTORM -> "Orage"
            }
            "de" -> when (condition) {
                WeatherConditionType.CLEAR_DAY -> "Sonnig"
                WeatherConditionType.CLEAR_NIGHT -> "Klar"
                WeatherConditionType.PARTLY_CLOUDY_DAY,
                WeatherConditionType.PARTLY_CLOUDY_NIGHT -> "Teilweise bewölkt"
                WeatherConditionType.CLOUDY -> "Bewölkt"
                WeatherConditionType.FOG -> "Nebel"
                WeatherConditionType.DRIZZLE -> "Nieselregen"
                WeatherConditionType.RAIN -> "Regen"
                WeatherConditionType.SNOW -> "Schnee"
                WeatherConditionType.THUNDERSTORM -> "Gewitter"
            }
            "tr" -> when (condition) {
                WeatherConditionType.CLEAR_DAY -> "Güneşli"
                WeatherConditionType.CLEAR_NIGHT -> "Açık"
                WeatherConditionType.PARTLY_CLOUDY_DAY,
                WeatherConditionType.PARTLY_CLOUDY_NIGHT -> "Parçalı Bulutlu"
                WeatherConditionType.CLOUDY -> "Bulutlu"
                WeatherConditionType.FOG -> "Sisli"
                WeatherConditionType.DRIZZLE -> "Çisenti"
                WeatherConditionType.RAIN -> "Yağmurlu"
                WeatherConditionType.SNOW -> "Karlı"
                WeatherConditionType.THUNDERSTORM -> "Fırtınalı"
            }
            "es" -> when (condition) {
                WeatherConditionType.CLEAR_DAY -> "Soleado"
                WeatherConditionType.CLEAR_NIGHT -> "Despejado"
                WeatherConditionType.PARTLY_CLOUDY_DAY,
                WeatherConditionType.PARTLY_CLOUDY_NIGHT -> "Parcialmente nublado"
                WeatherConditionType.CLOUDY -> "Nublado"
                WeatherConditionType.FOG -> "Niebla"
                WeatherConditionType.DRIZZLE -> "Llovizna"
                WeatherConditionType.RAIN -> "Lluvia"
                WeatherConditionType.SNOW -> "Nieve"
                WeatherConditionType.THUNDERSTORM -> "Tormenta"
            }
            "ru" -> when (condition) {
                WeatherConditionType.CLEAR_DAY -> "Солнечно"
                WeatherConditionType.CLEAR_NIGHT -> "Ясно"
                WeatherConditionType.PARTLY_CLOUDY_DAY,
                WeatherConditionType.PARTLY_CLOUDY_NIGHT -> "Переменная облачность"
                WeatherConditionType.CLOUDY -> "Облачно"
                WeatherConditionType.FOG -> "Туман"
                WeatherConditionType.DRIZZLE -> "Морось"
                WeatherConditionType.RAIN -> "Дождь"
                WeatherConditionType.SNOW -> "Снег"
                WeatherConditionType.THUNDERSTORM -> "Гроза"
            }
            "fa" -> when (condition) {
                WeatherConditionType.CLEAR_DAY -> "آفتابی"
                WeatherConditionType.CLEAR_NIGHT -> "آسمان صاف"
                WeatherConditionType.PARTLY_CLOUDY_DAY,
                WeatherConditionType.PARTLY_CLOUDY_NIGHT -> "نیمه‌ابری"
                WeatherConditionType.CLOUDY -> "ابری"
                WeatherConditionType.FOG -> "مه‌آلود"
                WeatherConditionType.DRIZZLE -> "نم‌نم باران"
                WeatherConditionType.RAIN -> "بارانی"
                WeatherConditionType.SNOW -> "برفی"
                WeatherConditionType.THUNDERSTORM -> "رعد و برق"
            }
            "ur" -> when (condition) {
                WeatherConditionType.CLEAR_DAY -> "دھوپ"
                WeatherConditionType.CLEAR_NIGHT -> "صاف آسمان"
                WeatherConditionType.PARTLY_CLOUDY_DAY,
                WeatherConditionType.PARTLY_CLOUDY_NIGHT -> "جزوی ابر آلود"
                WeatherConditionType.CLOUDY -> "ابر آلود"
                WeatherConditionType.FOG -> "دھند"
                WeatherConditionType.DRIZZLE -> "بوندا باندی"
                WeatherConditionType.RAIN -> "بارش"
                WeatherConditionType.SNOW -> "برف باری"
                WeatherConditionType.THUNDERSTORM -> "گرج چمک"
            }
            "it" -> when (condition) {
                WeatherConditionType.CLEAR_DAY -> "Soleggiato"
                WeatherConditionType.CLEAR_NIGHT -> "Sereno"
                WeatherConditionType.PARTLY_CLOUDY_DAY,
                WeatherConditionType.PARTLY_CLOUDY_NIGHT -> "Parzialmente nuvoloso"
                WeatherConditionType.CLOUDY -> "Nuvoloso"
                WeatherConditionType.FOG -> "Nebbia"
                WeatherConditionType.DRIZZLE -> "Pioviggine"
                WeatherConditionType.RAIN -> "Pioggia"
                WeatherConditionType.SNOW -> "Neve"
                WeatherConditionType.THUNDERSTORM -> "Temporale"
            }
            "pt" -> when (condition) {
                WeatherConditionType.CLEAR_DAY -> "Ensolarado"
                WeatherConditionType.CLEAR_NIGHT -> "Céu limpo"
                WeatherConditionType.PARTLY_CLOUDY_DAY,
                WeatherConditionType.PARTLY_CLOUDY_NIGHT -> "Parcialmente nublado"
                WeatherConditionType.CLOUDY -> "Nublado"
                WeatherConditionType.FOG -> "Nevoeiro"
                WeatherConditionType.DRIZZLE -> "Garoa"
                WeatherConditionType.RAIN -> "Chuva"
                WeatherConditionType.SNOW -> "Neve"
                WeatherConditionType.THUNDERSTORM -> "Tempestade"
            }
            "pl" -> when (condition) {
                WeatherConditionType.CLEAR_DAY -> "Słonecznie"
                WeatherConditionType.CLEAR_NIGHT -> "Bezchmurnie"
                WeatherConditionType.PARTLY_CLOUDY_DAY,
                WeatherConditionType.PARTLY_CLOUDY_NIGHT -> "Częściowe zachmurzenie"
                WeatherConditionType.CLOUDY -> "Pochmurno"
                WeatherConditionType.FOG -> "Mgła"
                WeatherConditionType.DRIZZLE -> "Mżawka"
                WeatherConditionType.RAIN -> "Deszcz"
                WeatherConditionType.SNOW -> "Śnieg"
                WeatherConditionType.THUNDERSTORM -> "Burza"
            }
            "nl" -> when (condition) {
                WeatherConditionType.CLEAR_DAY -> "Zonnig"
                WeatherConditionType.CLEAR_NIGHT -> "Helder"
                WeatherConditionType.PARTLY_CLOUDY_DAY,
                WeatherConditionType.PARTLY_CLOUDY_NIGHT -> "Halfbewolkt"
                WeatherConditionType.CLOUDY -> "Bewolkt"
                WeatherConditionType.FOG -> "Mist"
                WeatherConditionType.DRIZZLE -> "Motregen"
                WeatherConditionType.RAIN -> "Regen"
                WeatherConditionType.SNOW -> "Sneeuw"
                WeatherConditionType.THUNDERSTORM -> "Onweer"
            }
            "el" -> when (condition) {
                WeatherConditionType.CLEAR_DAY -> "Ηλιόλουστος"
                WeatherConditionType.CLEAR_NIGHT -> "Αίθριος"
                WeatherConditionType.PARTLY_CLOUDY_DAY,
                WeatherConditionType.PARTLY_CLOUDY_NIGHT -> "Μερική συννεφιά"
                WeatherConditionType.CLOUDY -> "Συννεφιά"
                WeatherConditionType.FOG -> "Ομίχλη"
                WeatherConditionType.DRIZZLE -> "Ψιχάλα"
                WeatherConditionType.RAIN -> "Βροχή"
                WeatherConditionType.SNOW -> "Χιόνι"
                WeatherConditionType.THUNDERSTORM -> "Καταιγίδα"
            }
            "id", "in" -> when (condition) {
                WeatherConditionType.CLEAR_DAY -> "Cerah"
                WeatherConditionType.CLEAR_NIGHT -> "Malam Cerah"
                WeatherConditionType.PARTLY_CLOUDY_DAY,
                WeatherConditionType.PARTLY_CLOUDY_NIGHT -> "Berawan Sebagian"
                WeatherConditionType.CLOUDY -> "Berawan"
                WeatherConditionType.FOG -> "Berkabut"
                WeatherConditionType.DRIZZLE -> "Gerimis"
                WeatherConditionType.RAIN -> "Hujan"
                WeatherConditionType.SNOW -> "Salju"
                WeatherConditionType.THUNDERSTORM -> "Badai Petir"
            }
            "vi" -> when (condition) {
                WeatherConditionType.CLEAR_DAY -> "Trời nắng"
                WeatherConditionType.CLEAR_NIGHT -> "Trời quang"
                WeatherConditionType.PARTLY_CLOUDY_DAY,
                WeatherConditionType.PARTLY_CLOUDY_NIGHT -> "Có mây rải rác"
                WeatherConditionType.CLOUDY -> "Nhiều mây"
                WeatherConditionType.FOG -> "Sương mù"
                WeatherConditionType.DRIZZLE -> "Mưa phùn"
                WeatherConditionType.RAIN -> "Mưa"
                WeatherConditionType.SNOW -> "Tuyết"
                WeatherConditionType.THUNDERSTORM -> "Giông bão"
            }
            "th" -> when (condition) {
                WeatherConditionType.CLEAR_DAY -> "แดดจัด"
                WeatherConditionType.CLEAR_NIGHT -> "ท้องฟ้าแจ่มใส"
                WeatherConditionType.PARTLY_CLOUDY_DAY,
                WeatherConditionType.PARTLY_CLOUDY_NIGHT -> "เมฆบางส่วน"
                WeatherConditionType.CLOUDY -> "มีเมฆมาก"
                WeatherConditionType.FOG -> "หมอก"
                WeatherConditionType.DRIZZLE -> "ฝนปรอยๆ"
                WeatherConditionType.RAIN -> "ฝนตก"
                WeatherConditionType.SNOW -> "หิมะ"
                WeatherConditionType.THUNDERSTORM -> "พายุฝนฟ้าคะนอง"
            }
            "zh" -> when (condition) {
                WeatherConditionType.CLEAR_DAY -> "晴朗"
                WeatherConditionType.CLEAR_NIGHT -> "晴夜"
                WeatherConditionType.PARTLY_CLOUDY_DAY,
                WeatherConditionType.PARTLY_CLOUDY_NIGHT -> "多云"
                WeatherConditionType.CLOUDY -> "阴天"
                WeatherConditionType.FOG -> "雾"
                WeatherConditionType.DRIZZLE -> "毛毛雨"
                WeatherConditionType.RAIN -> "降雨"
                WeatherConditionType.SNOW -> "降雪"
                WeatherConditionType.THUNDERSTORM -> "雷暴"
            }
            "ja" -> when (condition) {
                WeatherConditionType.CLEAR_DAY -> "快晴"
                WeatherConditionType.CLEAR_NIGHT -> "晴れ"
                WeatherConditionType.PARTLY_CLOUDY_DAY,
                WeatherConditionType.PARTLY_CLOUDY_NIGHT -> "晴れ時々曇り"
                WeatherConditionType.CLOUDY -> "曇り"
                WeatherConditionType.FOG -> "霧"
                WeatherConditionType.DRIZZLE -> "霧雨"
                WeatherConditionType.RAIN -> "雨"
                WeatherConditionType.SNOW -> "雪"
                WeatherConditionType.THUNDERSTORM -> "雷雨"
            }
            "ko" -> when (condition) {
                WeatherConditionType.CLEAR_DAY -> "맑음"
                WeatherConditionType.CLEAR_NIGHT -> "맑은 밤"
                WeatherConditionType.PARTLY_CLOUDY_DAY,
                WeatherConditionType.PARTLY_CLOUDY_NIGHT -> "구름 조금"
                WeatherConditionType.CLOUDY -> "흐림"
                WeatherConditionType.FOG -> "안개"
                WeatherConditionType.DRIZZLE -> "이슬비"
                WeatherConditionType.RAIN -> "비"
                WeatherConditionType.SNOW -> "눈"
                WeatherConditionType.THUNDERSTORM -> "뇌우"
            }
            "hi" -> when (condition) {
                WeatherConditionType.CLEAR_DAY -> "साफ धूप"
                WeatherConditionType.CLEAR_NIGHT -> "साफ रात"
                WeatherConditionType.PARTLY_CLOUDY_DAY,
                WeatherConditionType.PARTLY_CLOUDY_NIGHT -> "आंशिक बादल"
                WeatherConditionType.CLOUDY -> "बादल छाए"
                WeatherConditionType.FOG -> "कोहरा"
                WeatherConditionType.DRIZZLE -> "बूंदाबांदी"
                WeatherConditionType.RAIN -> "बारिश"
                WeatherConditionType.SNOW -> "बर्फबारी"
                WeatherConditionType.THUNDERSTORM -> "आंधी-तूफान"
            }
            else -> when (condition) {
                WeatherConditionType.CLEAR_DAY -> "Clear Sky"
                WeatherConditionType.CLEAR_NIGHT -> "Clear Night"
                WeatherConditionType.PARTLY_CLOUDY_DAY,
                WeatherConditionType.PARTLY_CLOUDY_NIGHT -> "Partly Cloudy"
                WeatherConditionType.CLOUDY -> "Cloudy"
                WeatherConditionType.FOG -> "Foggy"
                WeatherConditionType.DRIZZLE -> "Light Drizzle"
                WeatherConditionType.RAIN -> "Rainy"
                WeatherConditionType.SNOW -> "Snowy"
                WeatherConditionType.THUNDERSTORM -> "Thunderstorm"
            }
        }
    }

    fun getUvCategoryLabel(uvIndex: Int, languageCode: String): String {
        val lang = LocaleHelper.getEffectiveLanguage(languageCode)
        val level = when {
            uvIndex <= 2 -> 0 // Low
            uvIndex <= 5 -> 1 // Moderate
            uvIndex <= 7 -> 2 // High
            uvIndex <= 10 -> 3 // Very High
            else -> 4 // Extreme
        }
        return when (lang) {
            "ar" -> listOf("منخفض", "متوسط", "مرتفع", "مرتفع جداً", "شديد")[level]
            "fr" -> listOf("Faible", "Modéré", "Élevé", "Très élevé", "Extrême")[level]
            "de" -> listOf("Niedrig", "Mäßig", "Hoch", "Sehr hoch", "Extrem")[level]
            "tr" -> listOf("Düşük", "Orta", "Yüksek", "Çok Yüksek", "Aşırı")[level]
            "es" -> listOf("Bajo", "Moderado", "Alto", "Muy alto", "Extremo")[level]
            "ru" -> listOf("Низкий", "Умеренный", "Высокий", "Очень высокий", "Экстремальный")[level]
            "fa" -> listOf("کم", "متوسط", "زیاد", "بسیار زیاد", "شدید")[level]
            "ur" -> listOf("کم", "معتدل", "زیادہ", "بہت زیادہ", "شدید")[level]
            "it" -> listOf("Basso", "Moderato", "Alto", "Molto alto", "Estremo")[level]
            "pt" -> listOf("Baixo", "Moderado", "Alto", "Muito alto", "Extremo")[level]
            "pl" -> listOf("Niski", "Umiarkowany", "Wysoki", "Bardzo wysoki", "Ekstremalny")[level]
            "nl" -> listOf("Laag", "Matig", "Hoog", "Zeer hoog", "Extreem")[level]
            "el" -> listOf("Χαμηλός", "Μέτριος", "Υψηλός", "Πολύ υψηλός", "Ακραίος")[level]
            "id", "in" -> listOf("Rendah", "Sedang", "Tinggi", "Sangat Tinggi", "Ekstrem")[level]
            "vi" -> listOf("Thấp", "Trung bình", "Cao", "Rất cao", "Cực cao")[level]
            "th" -> listOf("ต่ำ", "ปานกลาง", "สูง", "สูงมาก", "รุนแรง")[level]
            "zh" -> listOf("低", "中等", "高", "很高", "极高")[level]
            "ja" -> listOf("弱い", "中程度", "強い", "非常に強い", "極端")[level]
            "ko" -> listOf("낮음", "보통", "높음", "매우 높음", "위험")[level]
            "hi" -> listOf("कम", "मध्यम", "अधिक", "बहुत अधिक", "अत्यधिक")[level]
            else -> listOf("Low", "Moderate", "High", "Very High", "Extreme")[level]
        }
    }

    fun getWindDirectionLabel(degrees: Int, languageCode: String): String {
        val lang = LocaleHelper.getEffectiveLanguage(languageCode)
        val idx = (((degrees % 360 + 360) % 360 + 22.5) / 45.0).toInt() % 8
        return when (lang) {
            "ar" -> listOf("شمال", "شمال شرق", "شرق", "جنوب شرق", "جنوب", "جنوب غرب", "غرب", "شمال غرب")[idx]
            "fa" -> listOf("شمال", "شمال شرق", "شرق", "جنوب شرق", "جنوب", "جنوب غرب", "غرب", "شمال غرب")[idx]
            "ur" -> listOf("شمال", "شمال مشرق", "مشرق", "جنوب مشرق", "جنوب", "جنوب مغرب", "مغرب", "شمال مغرب")[idx]
            "fr" -> listOf("N", "NE", "E", "SE", "S", "SO", "O", "NO")[idx]
            "de" -> listOf("N", "NO", "O", "SO", "S", "SW", "W", "NW")[idx]
            "es", "it", "pt" -> listOf("N", "NE", "E", "SE", "S", "SO", "O", "NO")[idx]
            "ru" -> listOf("С", "СВ", "В", "ЮВ", "Ю", "ЮЗ", "З", "СЗ")[idx]
            "tr" -> listOf("K", "KD", "D", "GD", "G", "GB", "B", "KB")[idx]
            "zh", "ja" -> listOf("北", "东北", "东", "东南", "南", "西南", "西", "西北")[idx]
            "ko" -> listOf("북", "북동", "동", "남동", "남", "남서", "서", "북서")[idx]
            else -> listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")[idx]
        }
    }

    fun getLocalizedStrings(languageCode: String): WeatherLocalizedStrings {
        val lang = LocaleHelper.getEffectiveLanguage(languageCode)
        return when (lang) {
            "ar" -> WeatherLocalizedStrings(
                currentWeather = "الطقس الحالي",
                feelsLikePrefix = "الشعور الفعلي",
                hourlyTitle = "الـ 24 ساعة القادمة",
                humidity = "الرطوبة",
                wind = "الرياح",
                kmhUnit = "كم/س",
                pressure = "الضغط الجوي",
                hpaUnit = "هكتوباسكال",
                uvIndex = "مؤشر الأشعة",
                lastUpdatedPrefix = "آخر تحديث:",
                liveBadge = "مباشر",
                highPrefix = "ع:",
                lowPrefix = "ص:",
                liveSettingTitle = "درجة الحرارة (الطقس)",
                showOption = "إظهار",
                hideOption = "إخفاء",
                openWeatherPageOption = "فتح صفحة الطقس الكاملة",
                refreshLocationOption = "تحديث المدينة تلقائياً",
                citySettingsTitle = "إعدادات المدينة",
                citySettingsButton = "تعيين المدينة",
                autoLocationTitle = "تحديد الموقع تلقائياً (الموقع / الشبكة)",
                autoLocationSubtitle = "اكتشاف مدينتك الحالية تلقائياً حسب موقع الجهاز",
                manualCitySectionTitle = "تحديد المدينة يدوياً",
                searchCityPlaceholder = "اكتب اسم المدينة للبحث (مثال: الرياض، دبي، القدس)...",
                searchActionLabel = "بحث",
                searchingLabel = "جاري البحث عن المدن...",
                noCitiesFoundLabel = "لم يتم العثور على مدينة مطابقة لهذا الاسم",
                searchErrorLabel = "تعذر الاتصال بخدمة البحث. تحقق من الإنترنت وحاول مجدداً.",
                popularCitiesTitle = "مدن مقترحة (اختيار سريع)",
                searchResultsTitle = "نتائج البحث",
                manualBadge = "يدوي",
                activeBadge = "مفعل",
                closeLabel = "إغلاق",
                refreshWeatherLabel = "تحديث",
                sunriseLabel = "الشروق",
                sunsetLabel = "الغروب",
                visibilityLabel = "مدى الرؤية",
                airQualityLabel = "جودة الهواء",
                dewPointLabel = "نقطة الندى",
                gustsPrefix = "هبات",
                rainChanceLabel = "أمطار",
                nowLabel = "الآن",
                todayLabel = "اليوم",
                offlineBadge = "دون إنترنت",
                offlineNotice = "عرض آخر توقعات محفوظة (وضع عدم الاتصال)",
                errorTitle = "تعذر تحديث بيانات الطقس",
                retryLabel = "إعادة المحاولة",
                gpsToggleLabel = "تفعيل تحديد الموقع التلقائي",
                gpsOnLabel = "مفعل",
                gpsOffLabel = "متوقف",
                fiveDayTitle = "توقعات 5 أيام",
                detailsTitle = "تفاصيل الطقس والجو",
                mphUnit = "ميل/س",
                kmUnit = "كم",
                miUnit = "ميل"
            )
            "fr" -> WeatherLocalizedStrings(
                currentWeather = "Météo actuelle",
                feelsLikePrefix = "Ressenti",
                hourlyTitle = "Prochaines 24 heures",
                humidity = "Humidité",
                wind = "Vent",
                kmhUnit = "km/h",
                pressure = "Pression",
                hpaUnit = "hPa",
                uvIndex = "Indice UV",
                lastUpdatedPrefix = "Mis à jour :",
                liveBadge = "En direct",
                highPrefix = "H:",
                lowPrefix = "B:",
                liveSettingTitle = "Température (Météo)",
                showOption = "Afficher",
                hideOption = "Masquer",
                openWeatherPageOption = "Ouvrir la page météo",
                refreshLocationOption = "Actualiser la ville auto",
                citySettingsTitle = "Paramètres de la ville",
                citySettingsButton = "Choisir la ville",
                autoLocationTitle = "Position automatique (GPS / Réseau)",
                autoLocationSubtitle = "Détecter automatiquement votre ville actuelle",
                manualCitySectionTitle = "Sélection manuelle de la ville",
                searchCityPlaceholder = "Rechercher une ville (ex. Paris, Riyad, Londres)...",
                searchActionLabel = "Rechercher",
                searchingLabel = "Recherche en cours...",
                noCitiesFoundLabel = "Aucune ville trouvée",
                searchErrorLabel = "Impossible de rechercher. Vérifiez votre connexion.",
                popularCitiesTitle = "Sélection rapide",
                searchResultsTitle = "Résultats de recherche",
                manualBadge = "Manuel",
                activeBadge = "Actif",
                closeLabel = "Fermer",
                refreshWeatherLabel = "Actualiser",
                sunriseLabel = "Lever",
                sunsetLabel = "Coucher",
                visibilityLabel = "Visibilité",
                airQualityLabel = "Qualité de l'air",
                dewPointLabel = "Point de rosée",
                gustsPrefix = "Rafales",
                rainChanceLabel = "Pluie",
                nowLabel = "Maint.",
                todayLabel = "Aujourd'hui",
                offlineBadge = "Hors ligne",
                offlineNotice = "Dernières prévisions enregistrées (Hors ligne)",
                errorTitle = "Impossible d'actualiser la météo",
                retryLabel = "Réessayer",
                gpsToggleLabel = "Localisation automatique",
                gpsOnLabel = "OUI",
                gpsOffLabel = "NON",
                fiveDayTitle = "Prévisions 5 jours",
                detailsTitle = "Détails atmosphériques"
            )
            "de" -> WeatherLocalizedStrings(
                currentWeather = "Aktuelles Wetter",
                feelsLikePrefix = "Gefühlt wie",
                hourlyTitle = "Nächste 24 Stunden",
                humidity = "Luftfeuchtigkeit",
                wind = "Wind",
                kmhUnit = "km/h",
                pressure = "Luftdruck",
                hpaUnit = "hPa",
                uvIndex = "UV-Index",
                lastUpdatedPrefix = "Aktualisiert:",
                liveBadge = "Live",
                highPrefix = "H:",
                lowPrefix = "T:",
                liveSettingTitle = "Temperatur (Wetter)",
                showOption = "Anzeigen",
                hideOption = "Ausblenden",
                openWeatherPageOption = "Wetterseite öffnen",
                refreshLocationOption = "Stadt automatisch aktualisieren",
                citySettingsTitle = "Stadteinstellungen",
                citySettingsButton = "Stadt wählen",
                autoLocationTitle = "Standort automatisch erkennen",
                autoLocationSubtitle = "Aktuelle Stadt automatisch ermitteln",
                manualCitySectionTitle = "Manuelle Stadtauswahl",
                searchCityPlaceholder = "Stadt suchen (z. B. Berlin, Riad, London)...",
                searchActionLabel = "Suchen",
                searchingLabel = "Städte werden gesucht...",
                noCitiesFoundLabel = "Keine passende Stadt gefunden",
                searchErrorLabel = "Suche fehlgeschlagen. Prüfen Sie Ihre Verbindung.",
                popularCitiesTitle = "Schnellauswahl",
                searchResultsTitle = "Suchergebnisse",
                manualBadge = "Manuell",
                activeBadge = "Aktiv",
                closeLabel = "Schließen",
                refreshWeatherLabel = "Aktualisieren",
                sunriseLabel = "Sonnenaufgang",
                sunsetLabel = "Sonnenuntergang",
                visibilityLabel = "Sichtweite",
                airQualityLabel = "Luftqualität",
                dewPointLabel = "Taupunkt",
                gustsPrefix = "Böen",
                rainChanceLabel = "Regen",
                nowLabel = "Jetzt",
                todayLabel = "Heute",
                offlineBadge = "Offline",
                offlineNotice = "Gespeicherte Vorhersage (Offline)",
                errorTitle = "Wetter konnte nicht aktualisiert werden",
                retryLabel = "Erneut versuchen",
                gpsToggleLabel = "Automatischer Standort",
                gpsOnLabel = "AN",
                gpsOffLabel = "AUS",
                fiveDayTitle = "5-Tage-Vorhersage",
                detailsTitle = "Atmosphärische Details"
            )
            "tr" -> WeatherLocalizedStrings(
                currentWeather = "Güncel Hava Durumu",
                feelsLikePrefix = "Hissedilen",
                hourlyTitle = "Gelecek 24 Saat",
                humidity = "Nem",
                wind = "Rüzgar",
                kmhUnit = "km/s",
                pressure = "Basınç",
                hpaUnit = "hPa",
                uvIndex = "UV İndeksi",
                lastUpdatedPrefix = "Son güncelleme:",
                liveBadge = "Canlı",
                highPrefix = "Y:",
                lowPrefix = "D:",
                liveSettingTitle = "Sıcaklık (Hava Durumu)",
                showOption = "Göster",
                hideOption = "Gizle",
                openWeatherPageOption = "Hava durumu sayfasını aç",
                refreshLocationOption = "Şehri otomatik yenile",
                citySettingsTitle = "Şehir Ayarları",
                citySettingsButton = "Şehir Seç",
                autoLocationTitle = "Konumu Otomatik Algıla",
                autoLocationSubtitle = "Bulunduğunuz şehri otomatik olarak algılar",
                manualCitySectionTitle = "Manuel Şehir Seçimi",
                searchCityPlaceholder = "Şehir adı ara (ör. İstanbul, Riyad, Londra)...",
                searchActionLabel = "Ara",
                searchingLabel = "Şehirler aranıyor...",
                noCitiesFoundLabel = "Eşleşen şehir bulunamadı",
                searchErrorLabel = "Arama yapılamadı. İnternet bağlantınızı kontrol edin.",
                popularCitiesTitle = "Hızlı Seçim Şehirler",
                searchResultsTitle = "Arama Sonuçları",
                manualBadge = "Manuel",
                activeBadge = "Aktif",
                closeLabel = "Kapat",
                refreshWeatherLabel = "Yenile",
                sunriseLabel = "Gün Doğumu",
                sunsetLabel = "Gün Batımı",
                visibilityLabel = "Görüş Mesafesi",
                airQualityLabel = "Hava Kalitesi",
                dewPointLabel = "Çiy Noktası",
                gustsPrefix = "Hamle",
                rainChanceLabel = "Yağış",
                nowLabel = "Şimdi",
                todayLabel = "Bugün",
                offlineBadge = "Çevrimdışı",
                offlineNotice = "Son kaydedilen tahmin gösteriliyor",
                errorTitle = "Hava durumu güncellenemedi",
                retryLabel = "Tekrar Dene",
                gpsToggleLabel = "Otomatik Konum Kullan",
                gpsOnLabel = "AÇIK",
                gpsOffLabel = "KAPALI",
                fiveDayTitle = "5 Günlük Tahmin",
                detailsTitle = "Atmosferik Detaylar"
            )
            "es" -> WeatherLocalizedStrings(
                currentWeather = "Clima actual",
                feelsLikePrefix = "Sensación de",
                hourlyTitle = "Próximas 24 horas",
                humidity = "Humedad",
                wind = "Viento",
                kmhUnit = "km/h",
                pressure = "Presión",
                hpaUnit = "hPa",
                uvIndex = "Índice UV",
                lastUpdatedPrefix = "Actualizado:",
                liveBadge = "En vivo",
                highPrefix = "Máx:",
                lowPrefix = "Mín:",
                liveSettingTitle = "Temperatura (Clima)",
                showOption = "Mostrar",
                hideOption = "Ocultar",
                openWeatherPageOption = "Abrir página del clima",
                refreshLocationOption = "Actualizar ciudad auto",
                citySettingsTitle = "Ajustes de ciudad",
                citySettingsButton = "Elegir ciudad",
                autoLocationTitle = "Detectar ubicación automáticamente",
                autoLocationSubtitle = "Detectar tu ciudad actual automáticamente",
                manualCitySectionTitle = "Selección manual de ciudad",
                searchCityPlaceholder = "Buscar ciudad (ej. Madrid, Riad, Londres)...",
                searchActionLabel = "Buscar",
                searchingLabel = "Buscando ciudades...",
                noCitiesFoundLabel = "No se encontraron ciudades",
                searchErrorLabel = "Error al buscar. Revisa tu conexión a internet.",
                popularCitiesTitle = "Ciudades rápidas",
                searchResultsTitle = "Resultados de búsqueda",
                manualBadge = "Manual",
                activeBadge = "Activo",
                closeLabel = "Cerrar",
                refreshWeatherLabel = "Actualizar",
                sunriseLabel = "Amanecer",
                sunsetLabel = "Atardecer",
                visibilityLabel = "Visibilidad",
                airQualityLabel = "Calidad del aire",
                dewPointLabel = "Punto de rocío",
                gustsPrefix = "Ráfagas",
                rainChanceLabel = "Lluvia",
                nowLabel = "Ahora",
                todayLabel = "Hoy",
                offlineBadge = "Sin conexión",
                offlineNotice = "Mostrando último pronóstico guardado",
                errorTitle = "No se pudo actualizar el clima",
                retryLabel = "Reintentar",
                gpsToggleLabel = "Usar ubicación automática",
                gpsOnLabel = "SÍ",
                gpsOffLabel = "NO",
                fiveDayTitle = "Pronóstico de 5 días",
                detailsTitle = "Detalles atmosféricos"
            )
            "ru" -> WeatherLocalizedStrings(
                currentWeather = "Текущая погода",
                feelsLikePrefix = "Ощущается как",
                hourlyTitle = "Ближайшие 24 часа",
                humidity = "Влажность",
                wind = "Ветер",
                kmhUnit = "км/ч",
                pressure = "Давление",
                hpaUnit = "гПа",
                uvIndex = "УФ-индекс",
                lastUpdatedPrefix = "Обновлено:",
                liveBadge = "Эфир",
                highPrefix = "Макс:",
                lowPrefix = "Мин:",
                liveSettingTitle = "Температура (Погода)",
                showOption = "Показать",
                hideOption = "Скрыть",
                openWeatherPageOption = "Открыть страницу погоды",
                refreshLocationOption = "Обновить город авто",
                citySettingsTitle = "Настройки города",
                citySettingsButton = "Выбрать город",
                autoLocationTitle = "Автоопределение местоположения",
                autoLocationSubtitle = "Автоматически определять ваш текущий город",
                manualCitySectionTitle = "Выбор города вручную",
                searchCityPlaceholder = "Поиск города (например, Москва, Дубай)...",
                searchActionLabel = "Найти",
                searchingLabel = "Поиск городов...",
                noCitiesFoundLabel = "Города не найдены",
                searchErrorLabel = "Не удалось выполнить поиск. Проверьте интернет.",
                popularCitiesTitle = "Быстрый выбор",
                searchResultsTitle = "Результаты поиска",
                manualBadge = "Вручную",
                activeBadge = "Активно",
                closeLabel = "Закрыть",
                refreshWeatherLabel = "Обновить",
                sunriseLabel = "Восход",
                sunsetLabel = "Закат",
                visibilityLabel = "Видимость",
                airQualityLabel = "Качество воздуха",
                dewPointLabel = "Точка росы",
                gustsPrefix = "Порывы",
                rainChanceLabel = "Осадки",
                nowLabel = "Сейчас",
                todayLabel = "Сегодня",
                offlineBadge = "Офлайн",
                offlineNotice = "Показан сохранённый прогноз",
                errorTitle = "Не удалось обновить погоду",
                retryLabel = "Повторить",
                gpsToggleLabel = "Автоопределение геолокации",
                gpsOnLabel = "ВКЛ",
                gpsOffLabel = "ВЫКЛ",
                fiveDayTitle = "Прогноз на 5 дней",
                detailsTitle = "Атмосферные данные"
            )
            "fa" -> WeatherLocalizedStrings(
                currentWeather = "آب‌وهوای فعلی",
                feelsLikePrefix = "دمای محسوس",
                hourlyTitle = "۲۴ ساعت آینده",
                humidity = "رطوبت",
                wind = "باد",
                kmhUnit = "کیلومتر/س",
                pressure = "فشار هوا",
                hpaUnit = "هکتوپاسکال",
                uvIndex = "شاخص اشعه",
                lastUpdatedPrefix = "آخرین بروزرسانی:",
                liveBadge = "زنده",
                highPrefix = "بیشینه:",
                lowPrefix = "کمینه:",
                liveSettingTitle = "دمای هوا (آب‌وهوا)",
                showOption = "نمایش",
                hideOption = "پنهان",
                openWeatherPageOption = "باز کردن صفحه آب‌وهوا",
                refreshLocationOption = "بروزرسانی خودکار شهر",
                citySettingsTitle = "تنظیمات شهر",
                citySettingsButton = "انتخاب شهر",
                autoLocationTitle = "تشخیص خودکار موقعیت",
                autoLocationSubtitle = "تشخیص خودکار شهر فعلی شما",
                manualCitySectionTitle = "انتخاب دستی شهر",
                searchCityPlaceholder = "جستجوی نام شهر...",
                searchActionLabel = "جستجو",
                searchingLabel = "در حال جستجوی شهرها...",
                noCitiesFoundLabel = "شهری با این نام یافت نشد",
                searchErrorLabel = "خطا در جستجو. اتصال اینترنت را بررسی کنید.",
                popularCitiesTitle = "شهرهای پیشنهادی",
                searchResultsTitle = "نتایج جستجو",
                manualBadge = "دستی",
                activeBadge = "فعال",
                closeLabel = "بستن",
                refreshWeatherLabel = "بروزرسانی",
                sunriseLabel = "طلوع",
                sunsetLabel = "غروب",
                visibilityLabel = "دید افقی",
                airQualityLabel = "کیفیت هوا",
                dewPointLabel = "نقطه شبنم",
                gustsPrefix = "تندباد",
                rainChanceLabel = "بارش",
                nowLabel = "اکنون",
                todayLabel = "امروز",
                offlineBadge = "آفلاین",
                offlineNotice = "نمایش آخرین پیش‌بینی ذخیره‌شده",
                errorTitle = "خطا در دریافت اطلاعات آب‌وهوا",
                retryLabel = "تلاش مجدد",
                gpsToggleLabel = "مکان‌یابی خودکار",
                gpsOnLabel = "فعال",
                gpsOffLabel = "غیرفعال",
                fiveDayTitle = "پیش‌بینی ۵ روزه",
                detailsTitle = "جزئیات جو",
                mphUnit = "مایل/س",
                kmUnit = "کیلومتر",
                miUnit = "مایل"
            )
            "ur" -> WeatherLocalizedStrings(
                currentWeather = "موجودہ موسم",
                feelsLikePrefix = "محسوس درجہ حرارت",
                hourlyTitle = "اگلے 24 گھنٹے",
                humidity = "نمی",
                wind = "ہوا",
                kmhUnit = "کلومیٹر/گھنٹہ",
                pressure = "ہوا کا دباؤ",
                hpaUnit = "ہیکٹوپاسکل",
                uvIndex = "شعاعوں کا اشاریہ",
                lastUpdatedPrefix = "آخری اپڈیٹ:",
                liveBadge = "لائیو",
                highPrefix = "زیادہ:",
                lowPrefix = "کم:",
                liveSettingTitle = "درجہ حرارت (موسم)",
                showOption = "دکھائیں",
                hideOption = "چھپائیں",
                openWeatherPageOption = "موسم کا مکمل صفحہ کھولیں",
                refreshLocationOption = "شہر خودکار تحدیث",
                citySettingsTitle = "شہر کی ترتیبات",
                citySettingsButton = "شہر منتخب کریں",
                autoLocationTitle = "خودکار مقام کی شناخت",
                autoLocationSubtitle = "اپنے موجودہ شہر کی خودکار شناخت کریں",
                manualCitySectionTitle = "دستی شہر کا انتخاب",
                searchCityPlaceholder = "شہر کا نام تلاش کریں...",
                searchActionLabel = "تلاش",
                searchingLabel = "شہر تلاش کیے جا رہے ہیں...",
                noCitiesFoundLabel = "کوئی شہر نہیں ملا",
                searchErrorLabel = "تلاش ممکن نہیں۔ انٹرنیٹ چیک کریں۔",
                popularCitiesTitle = "فوری انتخاب کے شہر",
                searchResultsTitle = "تلاش کے نتائج",
                manualBadge = "دستی",
                activeBadge = "فعال",
                closeLabel = "بند کریں",
                refreshWeatherLabel = "تازہ کریں",
                sunriseLabel = "طلوع آفتاب",
                sunsetLabel = "غروب آفتاب",
                visibilityLabel = "حدِ نگاہ",
                airQualityLabel = "ہوا کا معیار",
                dewPointLabel = "شبنم کا نقطہ",
                gustsPrefix = "جھونکے",
                rainChanceLabel = "بارش",
                nowLabel = "ابھی",
                todayLabel = "آج",
                offlineBadge = "آف لائن",
                offlineNotice = "آخری محفوظ شدہ موسم کی معلومات",
                errorTitle = "موسم کی معلومات تازہ نہیں ہو سکیں",
                retryLabel = "دوبارہ کوشش",
                gpsToggleLabel = "خودکار مقام فعال کریں",
                gpsOnLabel = "آن",
                gpsOffLabel = "آف",
                fiveDayTitle = "5 دن کی پیشگوئی",
                detailsTitle = "موسمی تفصیلات",
                mphUnit = "میل/گھنٹہ",
                kmUnit = "کلومیٹر",
                miUnit = "میل"
            )
            "it" -> WeatherLocalizedStrings(
                currentWeather = "Meteo attuale",
                feelsLikePrefix = "Percepiti",
                hourlyTitle = "Prossime 24 ore",
                humidity = "Umidità",
                wind = "Vento",
                kmhUnit = "km/h",
                pressure = "Pressione",
                hpaUnit = "hPa",
                uvIndex = "Indice UV",
                lastUpdatedPrefix = "Aggiornato:",
                liveBadge = "Live",
                highPrefix = "Max:",
                lowPrefix = "Min:",
                liveSettingTitle = "Temperatura (Meteo)",
                showOption = "Mostra",
                hideOption = "Nascondi",
                openWeatherPageOption = "Apri pagina Meteo",
                refreshLocationOption = "Rileva città automaticamente",
                citySettingsTitle = "Impostazioni città",
                citySettingsButton = "Imposta città",
                autoLocationTitle = "Rilevamento automatico posizione",
                autoLocationSubtitle = "Rileva automaticamente la tua città attuale",
                manualCitySectionTitle = "Selezione manuale città",
                searchCityPlaceholder = "Cerca città (es. Roma, Milano, Londra)...",
                searchActionLabel = "Cerca",
                searchingLabel = "Ricerca città...",
                noCitiesFoundLabel = "Nessuna città trovata",
                searchErrorLabel = "Impossibile cercare. Controlla la connessione.",
                popularCitiesTitle = "Città rapide",
                searchResultsTitle = "Risultati ricerca",
                manualBadge = "Manuale",
                activeBadge = "Attivo",
                closeLabel = "Chiudi",
                refreshWeatherLabel = "Aggiorna",
                sunriseLabel = "Alba",
                sunsetLabel = "Tramonto",
                visibilityLabel = "Visibilità",
                airQualityLabel = "Qualità aria",
                dewPointLabel = "Punto di rugiada",
                gustsPrefix = "Raffiche",
                rainChanceLabel = "Pioggia",
                nowLabel = "Ora",
                todayLabel = "Oggi",
                offlineBadge = "Offline",
                offlineNotice = "Ultima previsione salvata (Offline)",
                errorTitle = "Impossibile aggiornare il meteo",
                retryLabel = "Riprova",
                gpsToggleLabel = "Usa posizione automatica",
                gpsOnLabel = "ON",
                gpsOffLabel = "OFF",
                fiveDayTitle = "Previsioni 5 giorni",
                detailsTitle = "Dettagli atmosferici"
            )
            "pt" -> WeatherLocalizedStrings(
                currentWeather = "Clima atual",
                feelsLikePrefix = "Sensação",
                hourlyTitle = "Próximas 24 horas",
                humidity = "Umidade",
                wind = "Vento",
                kmhUnit = "km/h",
                pressure = "Pressão",
                hpaUnit = "hPa",
                uvIndex = "Índice UV",
                lastUpdatedPrefix = "Atualizado:",
                liveBadge = "Ao vivo",
                highPrefix = "Máx:",
                lowPrefix = "Mín:",
                liveSettingTitle = "Temperatura (Clima)",
                showOption = "Mostrar",
                hideOption = "Ocultar",
                openWeatherPageOption = "Abrir página do Clima",
                refreshLocationOption = "Detectar cidade automaticamente",
                citySettingsTitle = "Configurações de cidade",
                citySettingsButton = "Definir cidade",
                autoLocationTitle = "Detectar localização automaticamente",
                autoLocationSubtitle = "Detecta sua cidade atual automaticamente",
                manualCitySectionTitle = "Seleção manual de cidade",
                searchCityPlaceholder = "Buscar cidade (ex. Lisboa, São Paulo, Londres)...",
                searchActionLabel = "Buscar",
                searchingLabel = "Buscando cidades...",
                noCitiesFoundLabel = "Nenhuma cidade encontrada",
                searchErrorLabel = "Não foi possível buscar. Verifique a conexão.",
                popularCitiesTitle = "Cidades rápidas",
                searchResultsTitle = "Resultados da busca",
                manualBadge = "Manual",
                activeBadge = "Ativo",
                closeLabel = "Fechar",
                refreshWeatherLabel = "Atualizar",
                sunriseLabel = "Nascer do sol",
                sunsetLabel = "Pôr do sol",
                visibilityLabel = "Visibilidade",
                airQualityLabel = "Qualidade do ar",
                dewPointLabel = "Ponto de orvalho",
                gustsPrefix = "Rajadas",
                rainChanceLabel = "Chuva",
                nowLabel = "Agora",
                todayLabel = "Hoje",
                offlineBadge = "Offline",
                offlineNotice = "Mostrando última previsão salva",
                errorTitle = "Não foi possível atualizar o clima",
                retryLabel = "Tentar novamente",
                gpsToggleLabel = "Usar localização automática",
                gpsOnLabel = "SIM",
                gpsOffLabel = "NÃO",
                fiveDayTitle = "Previsão de 5 dias",
                detailsTitle = "Detalhes atmosféricos"
            )
            "pl" -> WeatherLocalizedStrings(
                currentWeather = "Aktualna pogoda",
                feelsLikePrefix = "Odczuwalna",
                hourlyTitle = "Najbliższe 24 godziny",
                humidity = "Wilgotność",
                wind = "Wiatr",
                kmhUnit = "km/h",
                pressure = "Ciśnienie",
                hpaUnit = "hPa",
                uvIndex = "Indeks UV",
                lastUpdatedPrefix = "Zaktualizowano:",
                liveBadge = "Na żywo",
                highPrefix = "Maks:",
                lowPrefix = "Min:",
                liveSettingTitle = "Temperatura (Pogoda)",
                showOption = "Pokaż",
                hideOption = "Ukryj",
                openWeatherPageOption = "Otwórz stronę Pogody",
                refreshLocationOption = "Wykryj miasto automatycznie",
                citySettingsTitle = "Ustawienia miasta",
                citySettingsButton = "Wybierz miasto",
                closeLabel = "Zamknij",
                refreshWeatherLabel = "Odśwież",
                sunriseLabel = "Wschód",
                sunsetLabel = "Zachód",
                visibilityLabel = "Widoczność",
                airQualityLabel = "Jakość powietrza",
                dewPointLabel = "Punkt rosy",
                gustsPrefix = "Porywy",
                rainChanceLabel = "Opady",
                nowLabel = "Teraz",
                todayLabel = "Dziś",
                offlineBadge = "Offline",
                errorTitle = "Nie można odświeżyć pogody",
                retryLabel = "Ponów",
                fiveDayTitle = "Prognoza 5-dniowa"
            )
            "nl" -> WeatherLocalizedStrings(
                currentWeather = "Huidig weer",
                feelsLikePrefix = "Gevoelstemperatuur",
                hourlyTitle = "Komende 24 uur",
                humidity = "Luchtvochtigheid",
                wind = "Wind",
                kmhUnit = "km/u",
                pressure = "Luchtdruk",
                hpaUnit = "hPa",
                uvIndex = "UV-index",
                lastUpdatedPrefix = "Bijgewerkt:",
                liveBadge = "Live",
                highPrefix = "Max:",
                lowPrefix = "Min:",
                liveSettingTitle = "Temperatuur (Weer)",
                showOption = "Tonen",
                hideOption = "Verbergen",
                openWeatherPageOption = "Volledige weerpagina openen",
                refreshLocationOption = "Stad automatisch detecteren",
                citySettingsTitle = "Stadsinstellingen",
                citySettingsButton = "Stad kiezen",
                closeLabel = "Sluiten",
                refreshWeatherLabel = "Vernieuwen",
                sunriseLabel = "Zonsopgang",
                sunsetLabel = "Zonsondergang",
                visibilityLabel = "Zicht",
                airQualityLabel = "Luchtkwaliteit",
                dewPointLabel = "Dauwpunt",
                gustsPrefix = "Windstoten",
                rainChanceLabel = "Regen",
                nowLabel = "Nu",
                todayLabel = "Vandaag",
                offlineBadge = "Offline",
                errorTitle = "Kan weer niet vernieuwen",
                retryLabel = "Opnieuw",
                fiveDayTitle = "5-daagse verwachting"
            )
            "el" -> WeatherLocalizedStrings(
                currentWeather = "Τρέχων καιρός",
                feelsLikePrefix = "Αίσθηση",
                hourlyTitle = "Επόμενες 24 ώρες",
                humidity = "Υγρασία",
                wind = "Άνεμος",
                kmhUnit = "χλμ/ώ",
                pressure = "Πίεση",
                hpaUnit = "hPa",
                uvIndex = "Δείκτης UV",
                lastUpdatedPrefix = "Ενημέρωση:",
                liveBadge = "Ζωντανά",
                highPrefix = "Μέγ:",
                lowPrefix = "Ελάχ:",
                liveSettingTitle = "Θερμοκρασία (Καιρός)",
                showOption = "Εμφάνιση",
                hideOption = "Απόκρυψη",
                openWeatherPageOption = "Άνοιγμα σελίδας Καιρού",
                refreshLocationOption = "Αυτόματος εντοπισμός πόλης",
                citySettingsTitle = "Ρυθμίσεις πόλης",
                citySettingsButton = "Ορισμός πόλης",
                closeLabel = "Κλείσιμο",
                refreshWeatherLabel = "Ανανέωση",
                sunriseLabel = "Ανατολή",
                sunsetLabel = "Δύση",
                visibilityLabel = "Ορατότητα",
                airQualityLabel = "Ποιότητα αέρα",
                dewPointLabel = "Σημείο δρόσου",
                gustsPrefix = "Ριπές",
                rainChanceLabel = "Βροχή",
                nowLabel = "Τώρα",
                todayLabel = "Σήμερα",
                offlineBadge = "Εκτός σύνδεσης",
                errorTitle = "Αδυναμία ανανέωσης καιρού",
                retryLabel = "Ξανά",
                fiveDayTitle = "Πρόγνωση 5 ημερών"
            )
            "id", "in" -> WeatherLocalizedStrings(
                currentWeather = "Cuaca saat ini",
                feelsLikePrefix = "Terasa seperti",
                hourlyTitle = "24 Jam ke Depan",
                humidity = "Kelembapan",
                wind = "Angin",
                kmhUnit = "km/j",
                pressure = "Tekanan",
                hpaUnit = "hPa",
                uvIndex = "Indeks UV",
                lastUpdatedPrefix = "Diperbarui:",
                liveBadge = "Langsung",
                highPrefix = "T:",
                lowPrefix = "R:",
                liveSettingTitle = "Suhu (Cuaca)",
                showOption = "Tampilkan",
                hideOption = "Sembunyikan",
                openWeatherPageOption = "Buka halaman Cuaca",
                refreshLocationOption = "Deteksi kota otomatis",
                citySettingsTitle = "Pengaturan Kota",
                citySettingsButton = "Pilih Kota",
                closeLabel = "Tutup",
                refreshWeatherLabel = "Segarkan",
                sunriseLabel = "Matahari Terbit",
                sunsetLabel = "Matahari Terbenam",
                visibilityLabel = "Jarak Pandang",
                airQualityLabel = "Kualitas Udara",
                dewPointLabel = "Titik Embun",
                gustsPrefix = "Hembusan",
                rainChanceLabel = "Hujan",
                nowLabel = "Sekarang",
                todayLabel = "Hari ini",
                offlineBadge = "Luring",
                errorTitle = "Gagal memuat cuaca",
                retryLabel = "Coba Lagi",
                fiveDayTitle = "Prakiraan 5 Hari"
            )
            "vi" -> WeatherLocalizedStrings(
                currentWeather = "Thời tiết hiện tại",
                feelsLikePrefix = "Cảm giác như",
                hourlyTitle = "24 giờ tới",
                humidity = "Độ ẩm",
                wind = "Gió",
                kmhUnit = "km/h",
                pressure = "Áp suất",
                hpaUnit = "hPa",
                uvIndex = "Chỉ số UV",
                lastUpdatedPrefix = "Cập nhật:",
                liveBadge = "Trực tiếp",
                highPrefix = "C:",
                lowPrefix = "T:",
                liveSettingTitle = "Nhiệt độ (Thời tiết)",
                showOption = "Hiện",
                hideOption = "Ẩn",
                openWeatherPageOption = "Mở trang Thời tiết",
                refreshLocationOption = "Tự động tìm thành phố",
                citySettingsTitle = "Cài đặt thành phố",
                citySettingsButton = "Chọn thành phố",
                closeLabel = "Đóng",
                refreshWeatherLabel = "Làm mới",
                sunriseLabel = "Bình minh",
                sunsetLabel = "Hoàng hôn",
                visibilityLabel = "Tầm nhìn",
                airQualityLabel = "Chất lượng KK",
                dewPointLabel = "Điểm sương",
                gustsPrefix = "Gió giật",
                rainChanceLabel = "Mưa",
                nowLabel = "Bây giờ",
                todayLabel = "Hôm nay",
                offlineBadge = "Ngoại tuyến",
                errorTitle = "Không thể cập nhật thời tiết",
                retryLabel = "Thử lại",
                fiveDayTitle = "Dự báo 5 ngày"
            )
            "th" -> WeatherLocalizedStrings(
                currentWeather = "สภาพอากาศปัจจุบัน",
                feelsLikePrefix = "รู้สึกเหมือน",
                hourlyTitle = "24 ชั่วโมงข้างหน้า",
                humidity = "ความชื้น",
                wind = "ลม",
                kmhUnit = "กม./ชม.",
                pressure = "ความกดอากาศ",
                hpaUnit = "hPa",
                uvIndex = "ดัชนี UV",
                lastUpdatedPrefix = "อัปเดตล่าสุด:",
                liveBadge = "สด",
                highPrefix = "สูง:",
                lowPrefix = "ต่ำ:",
                liveSettingTitle = "อุณหภูมิ (สภาพอากาศ)",
                showOption = "แสดง",
                hideOption = "ซ่อน",
                openWeatherPageOption = "เปิดหน้าสภาพอากาศ",
                refreshLocationOption = "ตรวจหาเมืองอัตโนมัติ",
                citySettingsTitle = "ตั้งค่าเมือง",
                citySettingsButton = "เลือกเมือง",
                closeLabel = "ปิด",
                refreshWeatherLabel = "รีเฟรช",
                sunriseLabel = "อาทิตย์ขึ้น",
                sunsetLabel = "อาทิตย์ตก",
                visibilityLabel = "ทัศนวิสัย",
                airQualityLabel = "คุณภาพอากาศ",
                dewPointLabel = "จุดน้ำค้าง",
                gustsPrefix = "ลมกระโชก",
                rainChanceLabel = "ฝน",
                nowLabel = "ตอนนี้",
                todayLabel = "วันนี้",
                offlineBadge = "ออฟไลน์",
                errorTitle = "ไม่สามารถอัปเดตสภาพอากาศได้",
                retryLabel = "ลองใหม่",
                fiveDayTitle = "พยากรณ์ 5 วัน"
            )
            "zh" -> WeatherLocalizedStrings(
                currentWeather = "当前天气",
                feelsLikePrefix = "体感温度",
                hourlyTitle = "未来24小时",
                humidity = "湿度",
                wind = "风速",
                kmhUnit = "公里/时",
                pressure = "气压",
                hpaUnit = "百帕",
                uvIndex = "紫外线指数",
                lastUpdatedPrefix = "最后更新:",
                liveBadge = "实时",
                highPrefix = "高:",
                lowPrefix = "低:",
                liveSettingTitle = "温度（天气）",
                showOption = "显示",
                hideOption = "隐藏",
                openWeatherPageOption = "打开完整天气页",
                refreshLocationOption = "自动定位城市",
                citySettingsTitle = "城市设置",
                citySettingsButton = "选择城市",
                closeLabel = "关闭",
                refreshWeatherLabel = "刷新",
                sunriseLabel = "日出",
                sunsetLabel = "日落",
                visibilityLabel = "能见度",
                airQualityLabel = "空气质量",
                dewPointLabel = "露点",
                gustsPrefix = "阵风",
                rainChanceLabel = "降水",
                nowLabel = "现在",
                todayLabel = "今天",
                offlineBadge = "离线缓存",
                errorTitle = "无法刷新天气数据",
                retryLabel = "重试",
                fiveDayTitle = "5天预报"
            )
            "ja" -> WeatherLocalizedStrings(
                currentWeather = "現在の天気",
                feelsLikePrefix = "体感温度",
                hourlyTitle = "今後24時間",
                humidity = "湿度",
                wind = "風速",
                kmhUnit = "km/h",
                pressure = "気圧",
                hpaUnit = "hPa",
                uvIndex = "UV指数",
                lastUpdatedPrefix = "最終更新:",
                liveBadge = "ライブ",
                highPrefix = "最高:",
                lowPrefix = "最低:",
                liveSettingTitle = "気温（天気）",
                showOption = "表示",
                hideOption = "非表示",
                openWeatherPageOption = "天気ページを開く",
                refreshLocationOption = "都市を自動検出",
                citySettingsTitle = "都市の設定",
                citySettingsButton = "都市を選択",
                closeLabel = "閉じる",
                refreshWeatherLabel = "更新",
                sunriseLabel = "日の出",
                sunsetLabel = "日の入り",
                visibilityLabel = "視程",
                airQualityLabel = "空気質",
                dewPointLabel = "露点",
                gustsPrefix = "突風",
                rainChanceLabel = "降水",
                nowLabel = "現在",
                todayLabel = "今日",
                offlineBadge = "オフライン",
                errorTitle = "天気を更新できませんでした",
                retryLabel = "再試行",
                fiveDayTitle = "5日間の予報"
            )
            "ko" -> WeatherLocalizedStrings(
                currentWeather = "현재 날씨",
                feelsLikePrefix = "체감 온도",
                hourlyTitle = "향후 24시간",
                humidity = "습도",
                wind = "바람",
                kmhUnit = "km/h",
                pressure = "기압",
                hpaUnit = "hPa",
                uvIndex = "자외선 지수",
                lastUpdatedPrefix = "업데이트:",
                liveBadge = "실시간",
                highPrefix = "최고:",
                lowPrefix = "최저:",
                liveSettingTitle = "기온 (날씨)",
                showOption = "표시",
                hideOption = "숨김",
                openWeatherPageOption = "전체 날씨 페이지 열기",
                refreshLocationOption = "도시 자동 감지",
                citySettingsTitle = "도시 설정",
                citySettingsButton = "도시 선택",
                closeLabel = "닫기",
                refreshWeatherLabel = "새로고침",
                sunriseLabel = "일출",
                sunsetLabel = "일몰",
                visibilityLabel = "가시거리",
                airQualityLabel = "대기질",
                dewPointLabel = "이슬점",
                gustsPrefix = "돌풍",
                rainChanceLabel = "강수",
                nowLabel = "지금",
                todayLabel = "오늘",
                offlineBadge = "오프라인",
                errorTitle = "날씨를 불러올 수 없습니다",
                retryLabel = "다시 시도",
                fiveDayTitle = "5일 예보"
            )
            "hi" -> WeatherLocalizedStrings(
                currentWeather = "वर्तमान मौसम",
                feelsLikePrefix = "महसूस तापमान",
                hourlyTitle = "अगले 24 घंटे",
                humidity = "नमी",
                wind = "हवा",
                kmhUnit = "किमी/घं",
                pressure = "दबाव",
                hpaUnit = "hPa",
                uvIndex = "यूवी इंडेक्स",
                lastUpdatedPrefix = "अंतिम अपडेट:",
                liveBadge = "लाइव",
                highPrefix = "अधिक:",
                lowPrefix = "न्यून:",
                liveSettingTitle = "तापमान (मौसम)",
                showOption = "दिखाएं",
                hideOption = "छिपाएं",
                openWeatherPageOption = "पूरा मौसम पेज खोलें",
                refreshLocationOption = "शहर स्वतः पहचानें",
                citySettingsTitle = "शहर सेटिंग्स",
                citySettingsButton = "शहर चुनें",
                closeLabel = "बंद करें",
                refreshWeatherLabel = "रीफ्रेश",
                sunriseLabel = "सूर्योदय",
                sunsetLabel = "सूर्यास्त",
                visibilityLabel = "दृश्यता",
                airQualityLabel = "वायु गुणवत्ता",
                dewPointLabel = "ओस बिंदु",
                gustsPrefix = "झोंके",
                rainChanceLabel = "बारिश",
                nowLabel = "अभी",
                todayLabel = "आज",
                offlineBadge = "ऑफ़लाइन",
                errorTitle = "मौसम अपडेट नहीं हो सका",
                retryLabel = "पुनः प्रयास",
                fiveDayTitle = "5-दिन का पूर्वानुमान"
            )
            else -> WeatherLocalizedStrings(
                currentWeather = "Current Weather",
                feelsLikePrefix = "Feels like",
                hourlyTitle = "Next 24 Hours",
                humidity = "Humidity",
                wind = "Wind",
                kmhUnit = "km/h",
                pressure = "Pressure",
                hpaUnit = "hPa",
                uvIndex = "UV Index",
                lastUpdatedPrefix = "Last updated:",
                liveBadge = "Live",
                highPrefix = "H:",
                lowPrefix = "L:",
                liveSettingTitle = "Temperature (Weather)",
                showOption = "Show",
                hideOption = "Hide",
                openWeatherPageOption = "Open Full Weather Page",
                refreshLocationOption = "Auto-Detect City Now"
            )
        }
    }

    private fun getFallbackLocationFromTimeZone(): Triple<String, Double, Double> {
        val tzId = TimeZone.getDefault().id
        return when {
            tzId.contains("Riyadh", ignoreCase = true) -> Triple("Riyadh", 24.7136, 46.6753)
            tzId.contains("Gaza", ignoreCase = true) -> Triple("Gaza", 31.5017, 34.4668)
            tzId.contains("Hebron", ignoreCase = true) ||
                tzId.contains("Jerusalem", ignoreCase = true) -> Triple("Jerusalem", 31.7683, 35.2137)
            tzId.contains("Cairo", ignoreCase = true) -> Triple("Cairo", 30.0444, 31.2357)
            tzId.contains("Dubai", ignoreCase = true) -> Triple("Dubai", 25.2048, 55.2708)
            tzId.contains("Qatar", ignoreCase = true) ||
                tzId.contains("Doha", ignoreCase = true) -> Triple("Doha", 25.2854, 51.5310)
            tzId.contains("Kuwait", ignoreCase = true) -> Triple("Kuwait City", 29.3759, 47.9774)
            tzId.contains("Amman", ignoreCase = true) -> Triple("Amman", 31.9454, 35.9284)
            tzId.contains("Beirut", ignoreCase = true) -> Triple("Beirut", 33.8938, 35.5018)
            tzId.contains("Baghdad", ignoreCase = true) -> Triple("Baghdad", 33.3152, 44.3661)
            tzId.contains("Damascus", ignoreCase = true) -> Triple("Damascus", 33.5138, 36.2765)
            tzId.contains("Casablanca", ignoreCase = true) -> Triple("Casablanca", 33.5731, -7.5898)
            tzId.contains("Algiers", ignoreCase = true) -> Triple("Algiers", 36.7538, 3.0588)
            tzId.contains("Tunis", ignoreCase = true) -> Triple("Tunis", 36.8065, 10.1815)
            tzId.contains("Istanbul", ignoreCase = true) -> Triple("Istanbul", 41.0082, 28.9784)
            tzId.contains("London", ignoreCase = true) -> Triple("London", 51.5072, -0.1276)
            tzId.contains("Paris", ignoreCase = true) -> Triple("Paris", 48.8566, 2.3522)
            tzId.contains("Berlin", ignoreCase = true) -> Triple("Berlin", 52.5200, 13.4050)
            tzId.contains("Madrid", ignoreCase = true) -> Triple("Madrid", 40.4168, -3.7038)
            tzId.contains("Rome", ignoreCase = true) -> Triple("Rome", 41.9028, 12.4964)
            tzId.contains("Moscow", ignoreCase = true) -> Triple("Moscow", 55.7558, 37.6173)
            else -> Triple("Riyadh", 24.7136, 46.6753)
        }
    }

    fun getDisplayCityName(weather: WeatherData, languageCode: String): String {
        val effectiveLang = LocaleHelper.getEffectiveLanguage(languageCode)
        val raw = weather.rawEnglishCity.trim()
        val current = weather.cityName.trim()
        return LocaleHelper.sanitizeForCairoFont(
            translateKnownCityOrNull(raw, effectiveLang)
                ?: translateKnownCityOrNull(current, effectiveLang)
                ?: current.ifBlank { raw }
        )
    }

    private fun translateKnownCity(rawCity: String, effectiveLang: String): String {
        return translateKnownCityOrNull(rawCity, effectiveLang) ?: rawCity
    }

    private fun translateKnownCityOrNull(rawCity: String, effectiveLang: String): String? {
        val norm = rawCity.trim()
            .lowercase(Locale.ROOT)
            .removeSuffix(" governorate")
            .removeSuffix(" district")
            .removeSuffix(" municipality")
            .removeSuffix(" city")
            .trim()
        val fullNorm = rawCity.trim().lowercase(Locale.ROOT)
        val table: Map<String, Pair<String, String>> = mapOf(
            // Saudi Arabia & Gulf
            "riyadh" to ("الرياض" to "Riyadh"),
            "الرياض" to ("الرياض" to "Riyadh"),
            "jeddah" to ("جدة" to "Jeddah"),
            "جدة" to ("جدة" to "Jeddah"),
            "mecca" to ("مكة المكرمة" to "Makkah"),
            "makkah" to ("مكة المكرمة" to "Makkah"),
            "مكة" to ("مكة المكرمة" to "Makkah"),
            "مكة المكرمة" to ("مكة المكرمة" to "Makkah"),
            "medina" to ("المدينة المنورة" to "Madinah"),
            "madinah" to ("المدينة المنورة" to "Madinah"),
            "المدينة المنورة" to ("المدينة المنورة" to "Madinah"),
            "dammam" to ("الدمام" to "Dammam"),
            "الدمام" to ("الدمام" to "Dammam"),
            "khobar" to ("الخبر" to "Al Khobar"),
            "al khobar" to ("الخبر" to "Al Khobar"),
            "الخبر" to ("الخبر" to "Al Khobar"),
            "dhahran" to ("الظهران" to "Dhahran"),
            "taif" to ("الطائف" to "Taif"),
            "الطائف" to ("الطائف" to "Taif"),
            "tabuk" to ("تبوك" to "Tabuk"),
            "تبوك" to ("تبوك" to "Tabuk"),
            "abha" to ("أبها" to "Abha"),
            "أبها" to ("أبها" to "Abha"),
            "buraidah" to ("بريدة" to "Buraidah"),
            "hail" to ("حائل" to "Hail"),
            "jazan" to ("جازان" to "Jazan"),
            "najran" to ("نجران" to "Najran"),
            "yanbu" to ("ينبع" to "Yanbu"),
            "jubail" to ("الجبيل" to "Jubail"),
            "dubai" to ("دبي" to "Dubai"),
            "دبي" to ("دبي" to "Dubai"),
            "abu dhabi" to ("أبوظبي" to "Abu Dhabi"),
            "أبوظبي" to ("أبوظبي" to "Abu Dhabi"),
            "أبو ظبي" to ("أبوظبي" to "Abu Dhabi"),
            "sharjah" to ("الشارقة" to "Sharjah"),
            "الشارقة" to ("الشارقة" to "Sharjah"),
            "ajman" to ("عجمان" to "Ajman"),
            "al ain" to ("العين" to "Al Ain"),
            "ras al khaimah" to ("رأس الخيمة" to "Ras Al Khaimah"),
            "fujairah" to ("الفجيرة" to "Fujairah"),
            "doha" to ("الدوحة" to "Doha"),
            "الدوحة" to ("الدوحة" to "Doha"),
            "kuwait city" to ("الكويت" to "Kuwait City"),
            "kuwait" to ("الكويت" to "Kuwait"),
            "الكويت" to ("الكويت" to "Kuwait"),
            "muscat" to ("مسقط" to "Muscat"),
            "مسقط" to ("مسقط" to "Muscat"),
            "salalah" to ("صلالة" to "Salalah"),
            "manama" to ("المنامة" to "Manama"),
            "المنامة" to ("المنامة" to "Manama"),
            // Palestine & Levant
            "jerusalem" to ("القدس" to "Jerusalem"),
            "al-quds" to ("القدس" to "Jerusalem"),
            "القدس" to ("القدس" to "Jerusalem"),
            "gaza" to ("غزة" to "Gaza"),
            "gaza strip" to ("غزة" to "Gaza"),
            "غزة" to ("غزة" to "Gaza"),
            "khan yunis" to ("خان يونس" to "Khan Yunis"),
            "khan younis" to ("خان يونس" to "Khan Yunis"),
            "خان يونس" to ("خان يونس" to "Khan Yunis"),
            "rafah" to ("رفح" to "Rafah"),
            "رفح" to ("رفح" to "Rafah"),
            "deir al-balah" to ("دير البلح" to "Deir al-Balah"),
            "jabalia" to ("جباليا" to "Jabalia"),
            "ramallah" to ("رام الله" to "Ramallah"),
            "رام الله" to ("رام الله" to "Ramallah"),
            "al-bireh" to ("البيرة" to "Al-Bireh"),
            "hebron" to ("الخليل" to "Hebron"),
            "al-khalil" to ("الخليل" to "Hebron"),
            "الخليل" to ("الخليل" to "Hebron"),
            "nablus" to ("نابلس" to "Nablus"),
            "نابلس" to ("نابلس" to "Nablus"),
            "jenin" to ("جنين" to "Jenin"),
            "جنين" to ("جنين" to "Jenin"),
            "bethlehem" to ("بيت لحم" to "Bethlehem"),
            "بيت لحم" to ("بيت لحم" to "Bethlehem"),
            "tulkarm" to ("طولكرم" to "Tulkarm"),
            "طولكرم" to ("طولكرم" to "Tulkarm"),
            "qalqilya" to ("قلقيلية" to "Qalqilya"),
            "قلقيلية" to ("قلقيلية" to "Qalqilya"),
            "jericho" to ("أريحا" to "Jericho"),
            "أريحا" to ("أريحا" to "Jericho"),
            "salfit" to ("سلفيت" to "Salfit"),
            "سلفيت" to ("سلفيت" to "Salfit"),
            "tubas" to ("طوباس" to "Tubas"),
            "طوباس" to ("طوباس" to "Tubas"),
            "haifa" to ("حيفا" to "Haifa"),
            "حيفا" to ("حيفا" to "Haifa"),
            "jaffa" to ("يافا" to "Jaffa"),
            "يافا" to ("يافا" to "Jaffa"),
            "acre" to ("عكا" to "Acre"),
            "akka" to ("عكا" to "Acre"),
            "عكا" to ("عكا" to "Acre"),
            "nazareth" to ("الناصرة" to "Nazareth"),
            "الناصرة" to ("الناصرة" to "Nazareth"),
            "amman" to ("عمّان" to "Amman"),
            "عمان" to ("عمّان" to "Amman"),
            "عمّان" to ("عمّان" to "Amman"),
            "irbid" to ("إربد" to "Irbid"),
            "إربد" to ("إربد" to "Irbid"),
            "zarqa" to ("الزرقاء" to "Zarqa"),
            "aqaba" to ("العقبة" to "Aqaba"),
            "العقبة" to ("العقبة" to "Aqaba"),
            "beirut" to ("بيروت" to "Beirut"),
            "بيروت" to ("بيروت" to "Beirut"),
            "tripoli" to ("طرابلس" to "Tripoli"),
            "طرابلس" to ("طرابلس" to "Tripoli"),
            "sidon" to ("صيدا" to "Sidon"),
            "damascus" to ("دمشق" to "Damascus"),
            "دمشق" to ("دمشق" to "Damascus"),
            "aleppo" to ("حلب" to "Aleppo"),
            "حلب" to ("حلب" to "Aleppo"),
            "homs" to ("حمص" to "Homs"),
            "latakia" to ("اللاذقية" to "Latakia"),
            "baghdad" to ("بغداد" to "Baghdad"),
            "بغداد" to ("بغداد" to "Baghdad"),
            "basra" to ("البصرة" to "Basra"),
            "البصرة" to ("البصرة" to "Basra"),
            "mosul" to ("الموصل" to "Mosul"),
            "الموصل" to ("الموصل" to "Mosul"),
            "erbil" to ("أربيل" to "Erbil"),
            "أربيل" to ("أربيل" to "Erbil"),
            "najaf" to ("النجف" to "Najaf"),
            "karbala" to ("كربلاء" to "Karbala"),
            "kirkuk" to ("كركوك" to "Kirkuk"),
            "sanaa" to ("صنعاء" to "Sanaa"),
            "صنعاء" to ("صنعاء" to "Sanaa"),
            "aden" to ("عدن" to "Aden"),
            "عدن" to ("عدن" to "Aden"),
            // Egypt & North Africa
            "cairo" to ("القاهرة" to "Cairo"),
            "القاهرة" to ("القاهرة" to "Cairo"),
            "giza" to ("الجيزة" to "Giza"),
            "الجيزة" to ("الجيزة" to "Giza"),
            "alexandria" to ("الإسكندرية" to "Alexandria"),
            "الإسكندرية" to ("الإسكندرية" to "Alexandria"),
            "sharm el-sheikh" to ("شرم الشيخ" to "Sharm El-Sheikh"),
            "hurghada" to ("الغردقة" to "Hurghada"),
            "luxor" to ("الأقصر" to "Luxor"),
            "aswan" to ("أسوان" to "Aswan"),
            "mansoura" to ("المنصورة" to "Mansoura"),
            "tanta" to ("طنطا" to "Tanta"),
            "port said" to ("بورسعيد" to "Port Said"),
            "suez" to ("السويس" to "Suez"),
            "khartoum" to ("الخرطوم" to "Khartoum"),
            "الخرطوم" to ("الخرطوم" to "Khartoum"),
            "casablanca" to ("الدار البيضاء" to "Casablanca"),
            "الدار البيضاء" to ("الدار البيضاء" to "Casablanca"),
            "rabat" to ("الرباط" to "Rabat"),
            "الرباط" to ("الرباط" to "Rabat"),
            "marrakesh" to ("مراكش" to "Marrakesh"),
            "marrakech" to ("مراكش" to "Marrakesh"),
            "tangier" to ("طنجة" to "Tangier"),
            "fes" to ("فاس" to "Fes"),
            "algiers" to ("الجزائر" to "Algiers"),
            "الجزائر" to ("الجزائر" to "Algiers"),
            "oran" to ("وهران" to "Oran"),
            "constantine" to ("قسنطينة" to "Constantine"),
            "tunis" to ("تونس" to "Tunis"),
            "تونس" to ("تونس" to "Tunis"),
            "sfax" to ("صفاقس" to "Sfax"),
            "nouakchott" to ("نواكشوط" to "Nouakchott"),
            "mogadishu" to ("مقديشو" to "Mogadishu"),
            // Turkey, Europe, Americas & Asia
            "istanbul" to ("إسطنبول" to "Istanbul"),
            "إسطنبول" to ("إسطنبول" to "Istanbul"),
            "اسطنبول" to ("إسطنبول" to "Istanbul"),
            "ankara" to ("أنقرة" to "Ankara"),
            "أنقرة" to ("أنقرة" to "Ankara"),
            "izmir" to ("إزمير" to "Izmir"),
            "antalya" to ("أنطاليا" to "Antalya"),
            "bursa" to ("بورصة" to "Bursa"),
            "london" to ("لندن" to "London"),
            "لندن" to ("لندن" to "London"),
            "manchester" to ("مانشستر" to "Manchester"),
            "birmingham" to ("برمنغهام" to "Birmingham"),
            "paris" to ("باريس" to "Paris"),
            "باريس" to ("باريس" to "Paris"),
            "marseille" to ("مرسيليا" to "Marseille"),
            "lyon" to ("ليون" to "Lyon"),
            "berlin" to ("برلين" to "Berlin"),
            "برلين" to ("برلين" to "Berlin"),
            "munich" to ("ميونخ" to "Munich"),
            "frankfurt" to ("فرانكفورت" to "Frankfurt"),
            "hamburg" to ("هامبورغ" to "Hamburg"),
            "madrid" to ("مدريد" to "Madrid"),
            "مدريد" to ("مدريد" to "Madrid"),
            "barcelona" to ("برشلونة" to "Barcelona"),
            "برشلونة" to ("برشلونة" to "Barcelona"),
            "rome" to ("روما" to "Rome"),
            "روما" to ("روما" to "Rome"),
            "milan" to ("ميلانو" to "Milan"),
            "amsterdam" to ("أمستردام" to "Amsterdam"),
            "أمستردام" to ("أمستردام" to "Amsterdam"),
            "brussels" to ("بروكسل" to "Brussels"),
            "vienna" to ("فيينا" to "Vienna"),
            "فيينا" to ("فيينا" to "Vienna"),
            "zurich" to ("زيورخ" to "Zurich"),
            "geneva" to ("جنيف" to "Geneva"),
            "stockholm" to ("ستوكهولم" to "Stockholm"),
            "oslo" to ("أوسلو" to "Oslo"),
            "copenhagen" to ("كوبنهاغن" to "Copenhagen"),
            "athens" to ("أثينا" to "Athens"),
            "أثينا" to ("أثينا" to "Athens"),
            "warsaw" to ("وارسو" to "Warsaw"),
            "lisbon" to ("لشبونة" to "Lisbon"),
            "moscow" to ("موسكو" to "Moscow"),
            "موسكو" to ("موسكو" to "Moscow"),
            "new york" to ("نيويورك" to "New York"),
            "new york city" to ("نيويورك" to "New York"),
            "نيويورك" to ("نيويورك" to "New York"),
            "los angeles" to ("لوس أنجلوس" to "Los Angeles"),
            "لوس أنجلوس" to ("لوس أنجلوس" to "Los Angeles"),
            "chicago" to ("شيكاغو" to "Chicago"),
            "houston" to ("هيوستن" to "Houston"),
            "washington" to ("واشنطن" to "Washington"),
            "miami" to ("ميامي" to "Miami"),
            "san francisco" to ("سان فرانسيسكو" to "San Francisco"),
            "toronto" to ("تورونتو" to "Toronto"),
            "تورونتو" to ("تورونتو" to "Toronto"),
            "montreal" to ("مونتريال" to "Montreal"),
            "sydney" to ("سيدني" to "Sydney"),
            "سيدني" to ("سيدني" to "Sydney"),
            "melbourne" to ("ملبورن" to "Melbourne"),
            "tokyo" to ("طوكيو" to "Tokyo"),
            "طوكيو" to ("طوكيو" to "Tokyo"),
            "beijing" to ("بكين" to "Beijing"),
            "بكين" to ("بكين" to "Beijing"),
            "shanghai" to ("شنغهاي" to "Shanghai"),
            "seoul" to ("سيول" to "Seoul"),
            "سيول" to ("سيول" to "Seoul"),
            "bangkok" to ("بانكوك" to "Bangkok"),
            "kuala lumpur" to ("كوالالمبور" to "Kuala Lumpur"),
            "jakarta" to ("جاكرتا" to "Jakarta"),
            "singapore" to ("سنغافورة" to "Singapore"),
            "سنغافورة" to ("سنغافورة" to "Singapore"),
            "new delhi" to ("نيودلهي" to "New Delhi"),
            "mumbai" to ("مومباي" to "Mumbai"),
            "tehran" to ("طهران" to "Tehran"),
            "طهران" to ("طهران" to "Tehran"),
            "karachi" to ("كراتشي" to "Karachi"),
            "lahore" to ("لاهور" to "Lahore"),
            "islamabad" to ("إسلام آباد" to "Islamabad")
        )
        val match = table[fullNorm] ?: table[norm] ?: return null
        return if (effectiveLang in setOf("ar", "fa", "ur")) match.first else match.second
    }

    private fun createDefaultWeather(effectiveLang: String): WeatherData {
        val tzFallback = getFallbackLocationFromTimeZone()
        val city = translateKnownCity(tzFallback.first, effectiveLang)
        val hourly = listOf(
            HourlyTempPoint("14:00", 27, WeatherConditionType.PARTLY_CLOUDY_DAY, 10, isNow = true),
            HourlyTempPoint("17:00", 29, WeatherConditionType.PARTLY_CLOUDY_DAY, 15),
            HourlyTempPoint("20:00", 30, WeatherConditionType.CLEAR_NIGHT, 5),
            HourlyTempPoint("23:00", 31, WeatherConditionType.CLEAR_NIGHT, 5),
            HourlyTempPoint("02:00", 23, WeatherConditionType.CLEAR_NIGHT, 0),
            HourlyTempPoint("05:00", 18, WeatherConditionType.CLEAR_NIGHT, 0),
            HourlyTempPoint("08:00", 22, WeatherConditionType.CLEAR_DAY, 5),
            HourlyTempPoint("11:00", 28, WeatherConditionType.PARTLY_CLOUDY_DAY, 10)
        )
        val now = System.currentTimeMillis()
        val todayStr = getLocalizedStrings(effectiveLang).todayLabel
        val daily = (0 until 5).map { dayOffset ->
            val dm = now + dayOffset * 86400_000L
            val maxT = 31 - (dayOffset % 2)
            val minT = when (dayOffset) {
                0 -> 18
                1 -> 19
                2 -> 16
                3 -> 18
                else -> 17
            }
            val cond = if (dayOffset in listOf(0, 2, 3)) WeatherConditionType.PARTLY_CLOUDY_DAY else WeatherConditionType.CLEAR_DAY
            DailyForecastItem(
                dateMillis = dm,
                dayLabel = if (dayOffset == 0) todayStr else formatDayAndDate(dm, effectiveLang),
                condition = cond,
                maxTempC = maxT,
                minTempC = minT,
                precipProbability = if (dayOffset == 2) 25 else 10,
                sunriseTime = "06:15",
                sunsetTime = "18:20",
                hourlyPoints = hourly
            )
        }
        return WeatherData(
            cityName = city,
            rawEnglishCity = tzFallback.first,
            latitude = tzFallback.second,
            longitude = tzFallback.third,
            currentTempC = 27,
            feelsLikeC = 26,
            weatherCode = 2,
            isDay = true,
            conditionType = WeatherConditionType.PARTLY_CLOUDY_DAY,
            humidityPercent = 38,
            windSpeedKmh = 14,
            windDirectionDeg = 45,
            pressureHpa = 1014,
            uvIndex = 5,
            hourlyPoints = hourly,
            high24hC = 31,
            low24hC = 18,
            high24hIndex = 3,
            low24hIndex = 5,
            dailyForecasts = daily,
            lastUpdatedTime = SimpleDateFormat("HH:mm", Locale.US).format(Date(now)),
            fetchedAtMillis = 0L,
            languageCode = effectiveLang,
            isLoading = false,
            todayHighC = 31,
            todayLowC = 18,
            rainChancePercent = 15,
            windGustsKmh = 22,
            pressureTrend = PressureTrend.STEADY,
            sunriseTime = "06:15",
            sunsetTime = "18:20",
            sunProgress = computeSunProgress("06:15", "18:20"),
            visibilityKm = 12.0,
            dewPointC = 11,
            aqiIndex = 30,
            hasLoadedData = false
        )
    }

    internal fun serializeWeatherJson(data: WeatherData): String {
        val root = JSONObject()
        root.put("cityName", data.cityName)
        root.put("rawEnglishCity", data.rawEnglishCity)
        root.put("lat", data.latitude)
        root.put("lon", data.longitude)
        root.put("currentTempC", data.currentTempC)
        root.put("feelsLikeC", data.feelsLikeC)
        root.put("weatherCode", data.weatherCode)
        root.put("isDay", data.isDay)
        root.put("humidity", data.humidityPercent)
        root.put("windSpeedKmh", data.windSpeedKmh)
        root.put("windGustsKmh", data.windGustsKmh)
        root.put("windDirectionDeg", data.windDirectionDeg)
        root.put("pressureHpa", data.pressureHpa)
        root.put("pressureTrend", data.pressureTrend.name)
        root.put("uvIndex", data.uvIndex)
        root.put("todayHighC", data.todayHighC)
        root.put("todayLowC", data.todayLowC)
        root.put("rainChancePercent", data.rainChancePercent)
        root.put("sunriseTime", data.sunriseTime)
        root.put("sunsetTime", data.sunsetTime)
        root.put("visibilityKm", data.visibilityKm)
        root.put("dewPointC", data.dewPointC)
        root.put("aqiIndex", data.aqiIndex)
        root.put("lastUpdatedTime", data.lastUpdatedTime)
        root.put("fetchedAtMillis", data.fetchedAtMillis)
        root.put("locationSource", data.locationSource.name)
        root.put("timezoneId", data.timezoneId)
        if (data.utcOffsetSeconds != null) {
            root.put("utcOffsetSeconds", data.utcOffsetSeconds)
        }

        fun encodeHourly(list: List<HourlyTempPoint>): JSONArray {
            val arr = JSONArray()
            list.forEach { pt ->
                arr.put(
                    JSONObject().apply {
                        put("t", pt.timeLabel)
                        put("c", pt.tempC)
                        put("cond", pt.condition.name)
                        put("p", pt.precipProbability)
                        put("now", pt.isNow)
                    }
                )
            }
            return arr
        }

        root.put("hourly", encodeHourly(data.hourlyPoints))
        val dailyArr = JSONArray()
        data.dailyForecasts.forEach { d ->
            dailyArr.put(
                JSONObject().apply {
                    put("dateMillis", d.dateMillis)
                    put("cond", d.condition.name)
                    put("maxT", d.maxTempC)
                    put("minT", d.minTempC)
                    put("p", d.precipProbability)
                    put("sr", d.sunriseTime)
                    put("ss", d.sunsetTime)
                    put("hourly", encodeHourly(d.hourlyPoints))
                }
            )
        }
        root.put("daily", dailyArr)
        return root.toString()
    }

    internal fun deserializeWeatherJson(json: String, effectiveLang: String): WeatherData? {
        return try {
            val root = JSONObject(json)
            val rawCity = root.optString("rawEnglishCity", "").trim()
            if (rawCity.isBlank()) return null
            val savedCity = root.optString("cityName", rawCity).trim()
            val localizedCity = translateKnownCityOrNull(rawCity, effectiveLang) ?: savedCity
            val code = root.optInt("weatherCode", 2)
            val isDay = root.optBoolean("isDay", true)

            fun decodeHourly(arr: JSONArray?): List<HourlyTempPoint> {
                if (arr == null) return emptyList()
                val out = mutableListOf<HourlyTempPoint>()
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val cond = try {
                        WeatherConditionType.valueOf(o.optString("cond", WeatherConditionType.PARTLY_CLOUDY_DAY.name))
                    } catch (_: Exception) {
                        WeatherConditionType.PARTLY_CLOUDY_DAY
                    }
                    out.add(
                        HourlyTempPoint(
                            timeLabel = o.optString("t", "12:00"),
                            tempC = o.optInt("c", 24),
                            condition = cond,
                            precipProbability = o.optInt("p", 0),
                            isNow = o.optBoolean("now", false)
                        )
                    )
                }
                return out
            }

            val hourly = decodeHourly(root.optJSONArray("hourly"))
            if (hourly.size < 2) return null

            var highIdx = 0
            var lowIdx = 0
            for (i in hourly.indices) {
                if (hourly[i].tempC > hourly[highIdx].tempC) highIdx = i
                if (hourly[i].tempC < hourly[lowIdx].tempC) lowIdx = i
            }

            val todayLabel = getLocalizedStrings(effectiveLang).todayLabel
            val dailyArr = root.optJSONArray("daily")
            val dailyList = mutableListOf<DailyForecastItem>()
            if (dailyArr != null) {
                for (i in 0 until dailyArr.length()) {
                    val o = dailyArr.optJSONObject(i) ?: continue
                    val dm = o.optLong("dateMillis", System.currentTimeMillis() + i * 86400_000L)
                    val cond = try {
                        WeatherConditionType.valueOf(o.optString("cond", WeatherConditionType.CLEAR_DAY.name))
                    } catch (_: Exception) {
                        WeatherConditionType.CLEAR_DAY
                    }
                    val dHourly = decodeHourly(o.optJSONArray("hourly")).ifEmpty { hourly }
                    dailyList.add(
                        DailyForecastItem(
                            dateMillis = dm,
                            dayLabel = if (i == 0) todayLabel else formatDayAndDate(dm, effectiveLang),
                            condition = cond,
                            maxTempC = o.optInt("maxT", 30),
                            minTempC = o.optInt("minT", 18),
                            precipProbability = o.optInt("p", 0),
                            sunriseTime = o.optString("sr", "06:15"),
                            sunsetTime = o.optString("ss", "18:20"),
                            hourlyPoints = dHourly
                        )
                    )
                }
            }

            val trend = try {
                PressureTrend.valueOf(root.optString("pressureTrend", PressureTrend.STEADY.name))
            } catch (_: Exception) {
                PressureTrend.STEADY
            }
            val src = try {
                WeatherLocationSource.valueOf(root.optString("locationSource", WeatherLocationSource.CACHE.name))
            } catch (_: Exception) {
                WeatherLocationSource.CACHE
            }
            val sr = root.optString("sunriseTime", "06:15")
            val ss = root.optString("sunsetTime", "18:20")
            val tzId = root.optString("timezoneId", "").trim()
            val tzOffset = if (root.has("utcOffsetSeconds") && !root.isNull("utcOffsetSeconds")) {
                root.optInt("utcOffsetSeconds")
            } else {
                null
            }
            val cityTz = resolveCityTimeZone(tzId, tzOffset)
            val base = createDefaultWeather(effectiveLang)

            WeatherData(
                cityName = localizedCity,
                rawEnglishCity = rawCity,
                latitude = root.optDouble("lat", base.latitude),
                longitude = root.optDouble("lon", base.longitude),
                currentTempC = root.optInt("currentTempC", 27),
                feelsLikeC = root.optInt("feelsLikeC", 26),
                weatherCode = code,
                isDay = isDay,
                conditionType = mapWmoCodeToCondition(code, isDay),
                humidityPercent = root.optInt("humidity", 38),
                windSpeedKmh = root.optInt("windSpeedKmh", 14),
                windDirectionDeg = root.optInt("windDirectionDeg", 45),
                pressureHpa = root.optInt("pressureHpa", 1014),
                uvIndex = root.optInt("uvIndex", 5),
                hourlyPoints = hourly,
                high24hC = hourly[highIdx].tempC,
                low24hC = hourly[lowIdx].tempC,
                high24hIndex = highIdx,
                low24hIndex = lowIdx,
                dailyForecasts = dailyList.ifEmpty { base.dailyForecasts },
                lastUpdatedTime = root.optString("lastUpdatedTime", base.lastUpdatedTime),
                fetchedAtMillis = root.optLong("fetchedAtMillis", 0L),
                languageCode = effectiveLang,
                isLoading = false,
                locationSource = src,
                todayHighC = root.optInt("todayHighC", hourly[highIdx].tempC),
                todayLowC = root.optInt("todayLowC", hourly[lowIdx].tempC),
                rainChancePercent = root.optInt("rainChancePercent", 0),
                windGustsKmh = root.optInt("windGustsKmh", root.optInt("windSpeedKmh", 14)),
                pressureTrend = trend,
                sunriseTime = sr,
                sunsetTime = ss,
                sunProgress = computeSunProgress(sr, ss, cityTz),
                visibilityKm = root.optDouble("visibilityKm", 10.0),
                dewPointC = root.optInt("dewPointC", 12),
                aqiIndex = root.optInt("aqiIndex", 28),
                isOffline = false,
                hasError = false,
                errorMessage = null,
                hasLoadedData = true,
                timezoneId = tzId,
                utcOffsetSeconds = tzOffset
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun saveCachedWeather(
        context: Context,
        data: WeatherData,
        profileId: String = currentProfileId(context)
    ) {
        try {
            val snapshotJson = serializeWeatherJson(data)
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit()
                .putString(scopedKey("city_name", profileId), data.cityName)
                .putString(scopedKey("raw_city", profileId), data.rawEnglishCity)
                .putFloat(scopedKey("lat", profileId), data.latitude.toFloat())
                .putFloat(scopedKey("lon", profileId), data.longitude.toFloat())
                .putInt(scopedKey("temp_c", profileId), data.currentTempC)
                .putInt(scopedKey("feels_c", profileId), data.feelsLikeC)
                .putInt(scopedKey("wmo_code", profileId), data.weatherCode)
                .putBoolean(scopedKey("is_day", profileId), data.isDay)
                .putInt(scopedKey("humidity", profileId), data.humidityPercent)
                .putInt(scopedKey("wind_kmh", profileId), data.windSpeedKmh)
                .putInt(scopedKey("wind_deg", profileId), data.windDirectionDeg)
                .putInt(scopedKey("pressure", profileId), data.pressureHpa)
                .putInt(scopedKey("uv", profileId), data.uvIndex)
                .putString(scopedKey("updated_time", profileId), data.lastUpdatedTime)
                .putString(scopedKey("location_source", profileId), data.locationSource.name)
                .putString(scopedKey("full_snapshot_json", profileId), snapshotJson)
                .apply()
            scope.launch {
                try {
                    WeatherPreferencesStore(context.applicationContext).saveCachedWeatherJson(snapshotJson, profileId)
                } catch (_: Exception) {}
            }
        } catch (_: Exception) {}
    }

    private fun loadCachedWeather(
        context: Context,
        effectiveLang: String,
        profileId: String = currentProfileId(context)
    ) {
        try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val savedManual = getSavedManualCity(context, effectiveLang, profileId)
            val fullJson = prefs.getString(scopedKey("full_snapshot_json", profileId), null)
            if (!fullJson.isNullOrBlank()) {
                val restored = deserializeWeatherJson(fullJson, effectiveLang)
                if (restored != null) {
                    _weatherState.value = if (savedManual != null) {
                        restored.copy(
                            cityName = savedManual.name,
                            rawEnglishCity = savedManual.rawEnglishName,
                            latitude = savedManual.latitude,
                            longitude = savedManual.longitude,
                            locationSource = WeatherLocationSource.MANUAL
                        )
                    } else {
                        restored
                    }
                    return
                }
            }

            if (!prefs.contains(scopedKey("temp_c", profileId))) {
                val base = createDefaultWeather(effectiveLang)
                _weatherState.value = if (savedManual != null) {
                    base.copy(
                        cityName = savedManual.name,
                        rawEnglishCity = savedManual.rawEnglishName,
                        latitude = savedManual.latitude,
                        longitude = savedManual.longitude,
                        locationSource = WeatherLocationSource.MANUAL
                    )
                } else {
                    base
                }
                return
            }
            val rawCity = savedManual?.rawEnglishName
                ?: (prefs.getString(scopedKey("raw_city", profileId), "Riyadh") ?: "Riyadh")
            val savedCity = savedManual?.name
                ?: (prefs.getString(scopedKey("city_name", profileId), rawCity) ?: rawCity)
            val localizedCity = translateKnownCityOrNull(rawCity, effectiveLang) ?: savedCity
            val code = prefs.getInt(scopedKey("wmo_code", profileId), 2)
            val isDay = prefs.getBoolean(scopedKey("is_day", profileId), true)
            val savedSource = if (savedManual != null) {
                WeatherLocationSource.MANUAL
            } else {
                try {
                    WeatherLocationSource.valueOf(
                        prefs.getString(scopedKey("location_source", profileId), WeatherLocationSource.CACHE.name)
                            ?: WeatherLocationSource.CACHE.name
                    )
                } catch (_: Exception) {
                    WeatherLocationSource.CACHE
                }
            }
            val defaultData = createDefaultWeather(effectiveLang)
            _weatherState.value = defaultData.copy(
                cityName = localizedCity,
                rawEnglishCity = rawCity,
                latitude = savedManual?.latitude
                    ?: prefs.getFloat(scopedKey("lat", profileId), defaultData.latitude.toFloat()).toDouble(),
                longitude = savedManual?.longitude
                    ?: prefs.getFloat(scopedKey("lon", profileId), defaultData.longitude.toFloat()).toDouble(),
                currentTempC = prefs.getInt(scopedKey("temp_c", profileId), 27),
                feelsLikeC = prefs.getInt(scopedKey("feels_c", profileId), 26),
                weatherCode = code,
                isDay = isDay,
                conditionType = mapWmoCodeToCondition(code, isDay),
                humidityPercent = prefs.getInt(scopedKey("humidity", profileId), 38),
                windSpeedKmh = prefs.getInt(scopedKey("wind_kmh", profileId), 14),
                windDirectionDeg = prefs.getInt(scopedKey("wind_deg", profileId), 45),
                pressureHpa = prefs.getInt(scopedKey("pressure", profileId), 1014),
                uvIndex = prefs.getInt(scopedKey("uv", profileId), 5),
                lastUpdatedTime = prefs.getString(scopedKey("updated_time", profileId), defaultData.lastUpdatedTime)
                    ?: defaultData.lastUpdatedTime,
                languageCode = effectiveLang,
                locationSource = savedSource,
                hasLoadedData = true
            )
        } catch (_: Exception) {}
    }

    private fun httpGet(urlStr: String, timeoutMs: Int): String? {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL(urlStr)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = timeoutMs
                readTimeout = timeoutMs
                setRequestProperty("User-Agent", "SalsaTVLauncher/${ps.salsa.tvlauncher.BuildConfig.VERSION_NAME}")
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode in 200..299) {
                BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
            } else null
        } catch (_: Exception) {
            null
        } finally {
            try {
                conn?.disconnect()
            } catch (_: Exception) {}
        }
    }
}
