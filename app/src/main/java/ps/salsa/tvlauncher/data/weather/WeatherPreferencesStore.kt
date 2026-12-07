package ps.salsa.tvlauncher.data.weather

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import ps.salsa.tvlauncher.data.local.LauncherPreferences
import java.io.IOException

private val Context.weatherPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "weather_feature_prefs"
)

data class WeatherUserSettings(
    val isFahrenheit: Boolean = false,
    val isGpsEnabled: Boolean = true,
    val manualCity: WeatherCityCandidate? = null
)

class WeatherPreferencesStore(context: Context) {

    private val appContext = context.applicationContext
    private val dataStore = appContext.weatherPreferencesDataStore

    companion object {
        private const val KEY_NAME_IS_FAHRENHEIT = "weather_is_fahrenheit"
        private const val KEY_NAME_IS_GPS_ENABLED = "weather_is_gps_enabled"
        private const val KEY_NAME_MANUAL_ENABLED = "weather_manual_enabled"
        private const val KEY_NAME_MANUAL_NAME = "weather_manual_name"
        private const val KEY_NAME_MANUAL_RAW_NAME = "weather_manual_raw_name"
        private const val KEY_NAME_MANUAL_ADMIN = "weather_manual_admin"
        private const val KEY_NAME_MANUAL_COUNTRY = "weather_manual_country"
        private const val KEY_NAME_MANUAL_LAT = "weather_manual_lat"
        private const val KEY_NAME_MANUAL_LON = "weather_manual_lon"
        private const val KEY_NAME_CACHED_WEATHER_JSON = "weather_cached_snapshot_v2"

        private val WEATHER_BOOLEAN_KEYS = setOf(
            KEY_NAME_IS_FAHRENHEIT,
            KEY_NAME_IS_GPS_ENABLED,
            KEY_NAME_MANUAL_ENABLED
        )
        private val WEATHER_STRING_KEYS = setOf(
            KEY_NAME_MANUAL_NAME,
            KEY_NAME_MANUAL_RAW_NAME,
            KEY_NAME_MANUAL_ADMIN,
            KEY_NAME_MANUAL_COUNTRY
        )
        private val WEATHER_DOUBLE_KEYS = setOf(
            KEY_NAME_MANUAL_LAT,
            KEY_NAME_MANUAL_LON
        )
        private val ALL_WEATHER_SETTINGS_BASE_KEYS: List<String> = (
            WEATHER_BOOLEAN_KEYS + WEATHER_STRING_KEYS + WEATHER_DOUBLE_KEYS
            ).distinct().sortedByDescending { it.length }

        private fun parseScopedWeatherKey(rawKeyName: String): Pair<String, String>? {
            if (ALL_WEATHER_SETTINGS_BASE_KEYS.contains(rawKeyName)) {
                return LauncherPreferences.DEFAULT_PROFILE_ID to rawKeyName
            }
            if (rawKeyName.startsWith("p_")) {
                for (base in ALL_WEATHER_SETTINGS_BASE_KEYS) {
                    val suffix = "_$base"
                    if (rawKeyName.endsWith(suffix) && rawKeyName.length > 2 + suffix.length) {
                        val profileId = rawKeyName.substring(2, rawKeyName.length - suffix.length)
                        if (profileId.isNotBlank()) {
                            return profileId to base
                        }
                    }
                }
            }
            return null
        }

        private fun scopedKeyName(baseName: String, profileId: String): String {
            val clean = profileId.ifBlank { LauncherPreferences.DEFAULT_PROFILE_ID }
            return if (clean == LauncherPreferences.DEFAULT_PROFILE_ID) baseName else "p_${clean}_$baseName"
        }

        private fun boolKey(baseName: String, profileId: String) =
            booleanPreferencesKey(scopedKeyName(baseName, profileId))

        private fun stringKey(baseName: String, profileId: String) =
            stringPreferencesKey(scopedKeyName(baseName, profileId))

        private fun doubleKey(baseName: String, profileId: String) =
            doublePreferencesKey(scopedKeyName(baseName, profileId))
    }

    private fun currentProfileId(): String = LauncherPreferences.getActiveProfileIdSync(appContext)

    val settingsFlow: Flow<WeatherUserSettings> = combine(
        dataStore.data.catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        },
        LauncherPreferences.activeProfileIdEventsFlow(appContext)
    ) { prefs, profileId ->
        prefs.toWeatherUserSettings(profileId)
    }.distinctUntilChanged()

    val isFahrenheitFlow: Flow<Boolean> = settingsFlow
        .map { it.isFahrenheit }
        .distinctUntilChanged()

    val isGpsEnabledFlow: Flow<Boolean> = settingsFlow
        .map { it.isGpsEnabled }
        .distinctUntilChanged()

    suspend fun getSettings(): WeatherUserSettings {
        val profileId = currentProfileId()
        return try {
            dataStore.data.first().toWeatherUserSettings(profileId)
        } catch (_: Exception) {
            WeatherUserSettings()
        }
    }

    suspend fun setFahrenheit(isFahrenheit: Boolean) {
        val profileId = currentProfileId()
        dataStore.edit { prefs ->
            prefs[boolKey(KEY_NAME_IS_FAHRENHEIT, profileId)] = isFahrenheit
        }
    }

    suspend fun setGpsEnabled(enabled: Boolean) {
        val profileId = currentProfileId()
        dataStore.edit { prefs ->
            prefs[boolKey(KEY_NAME_IS_GPS_ENABLED, profileId)] = enabled
        }
    }

    suspend fun saveManualCity(city: WeatherCityCandidate) {
        val profileId = currentProfileId()
        dataStore.edit { prefs ->
            prefs[boolKey(KEY_NAME_MANUAL_ENABLED, profileId)] = true
            prefs[stringKey(KEY_NAME_MANUAL_NAME, profileId)] = city.name
            prefs[stringKey(KEY_NAME_MANUAL_RAW_NAME, profileId)] = city.rawEnglishName
            prefs[stringKey(KEY_NAME_MANUAL_ADMIN, profileId)] = city.adminArea
            prefs[stringKey(KEY_NAME_MANUAL_COUNTRY, profileId)] = city.country
            prefs[doubleKey(KEY_NAME_MANUAL_LAT, profileId)] = city.latitude
            prefs[doubleKey(KEY_NAME_MANUAL_LON, profileId)] = city.longitude
        }
    }

    suspend fun clearManualCity(enableGps: Boolean = true) {
        val profileId = currentProfileId()
        dataStore.edit { prefs ->
            prefs[boolKey(KEY_NAME_MANUAL_ENABLED, profileId)] = false
            prefs.remove(stringKey(KEY_NAME_MANUAL_NAME, profileId))
            prefs.remove(stringKey(KEY_NAME_MANUAL_RAW_NAME, profileId))
            prefs.remove(stringKey(KEY_NAME_MANUAL_ADMIN, profileId))
            prefs.remove(stringKey(KEY_NAME_MANUAL_COUNTRY, profileId))
            prefs.remove(doubleKey(KEY_NAME_MANUAL_LAT, profileId))
            prefs.remove(doubleKey(KEY_NAME_MANUAL_LON, profileId))
            if (enableGps) {
                prefs[boolKey(KEY_NAME_IS_GPS_ENABLED, profileId)] = true
            }
        }
    }

    suspend fun saveCachedWeatherJson(json: String, profileId: String = currentProfileId()) {
        dataStore.edit { prefs ->
            prefs[stringKey(KEY_NAME_CACHED_WEATHER_JSON, profileId)] = json
        }
    }

    suspend fun readCachedWeatherJson(profileId: String = currentProfileId()): String? {
        return try {
            dataStore.data.first()[stringKey(KEY_NAME_CACHED_WEATHER_JSON, profileId)]
        } catch (_: Exception) {
            null
        }
    }

    suspend fun clearProfileData(profileId: String) {
        if (profileId.isBlank() || profileId == LauncherPreferences.DEFAULT_PROFILE_ID) return
        val prefix = "p_${profileId}_"
        dataStore.edit { prefs ->
            val keysToRemove = prefs.asMap().keys.filter { it.name.startsWith(prefix) }
            for (k in keysToRemove) {
                prefs.remove(k)
            }
        }
    }

    suspend fun exportWeatherPreferencesSnapshot(): Map<String, Any> {
        val result = linkedMapOf<String, Any>()
        val raw = try {
            dataStore.data.first()
        } catch (_: Exception) {
            return result
        }
        for ((key, value) in raw.asMap()) {
            val name = key.name
            if (name == KEY_NAME_CACHED_WEATHER_JSON || name.endsWith("_$KEY_NAME_CACHED_WEATHER_JSON")) {
                continue
            }
            if (parseScopedWeatherKey(name) == null) continue
            when (value) {
                is Boolean, is Double, is Float, is Int, is Long, is String -> result[name] = value
            }
        }
        return result
    }

    suspend fun importWeatherPreferencesSnapshot(
        entries: Map<String, Any?>,
        validProfileIds: Set<String>? = null
    ) {
        val syncedProfileSettings = linkedMapOf<String, WeatherUserSettings>()
        dataStore.edit { prefs ->
            if (validProfileIds != null) {
                val staleKeys = prefs.asMap().keys.filter { k ->
                    parseScopedWeatherKey(k.name) != null
                }
                for (k in staleKeys) {
                    prefs.remove(k)
                }
            }

            val touchedProfiles = linkedSetOf<String>()
            for ((rawKeyName, rawValue) in entries) {
                if (rawValue == null || rawValue == org.json.JSONObject.NULL) continue
                val parsed = parseScopedWeatherKey(rawKeyName) ?: continue
                val (profileId, baseName) = parsed
                touchedProfiles.add(profileId)
                when {
                    WEATHER_BOOLEAN_KEYS.contains(baseName) -> {
                        val b = when (rawValue) {
                            is Boolean -> rawValue
                            is String -> rawValue.toBooleanStrictOrNull()
                            else -> null
                        }
                        if (b != null) prefs[boolKey(baseName, profileId)] = b
                    }
                    WEATHER_DOUBLE_KEYS.contains(baseName) -> {
                        val d = when (rawValue) {
                            is Number -> rawValue.toDouble()
                            is String -> rawValue.toDoubleOrNull()
                            else -> null
                        }
                        if (d != null && !d.isNaN() && !d.isInfinite()) {
                            prefs[doubleKey(baseName, profileId)] = d
                        }
                    }
                    WEATHER_STRING_KEYS.contains(baseName) -> {
                        if (rawValue is String) {
                            prefs[stringKey(baseName, profileId)] = rawValue
                        }
                    }
                }
            }

            val allSyncIds = (touchedProfiles + (validProfileIds ?: emptySet()) + LauncherPreferences.DEFAULT_PROFILE_ID)
            for (profileId in allSyncIds) {
                syncedProfileSettings[profileId] = prefs.toWeatherUserSettings(profileId)
            }
        }

        WeatherRepository.syncProfilesFromWeatherStore(
            context = appContext,
            profileSettings = syncedProfileSettings,
            validProfileIds = validProfileIds
        )
    }

    private fun Preferences.toWeatherUserSettings(profileId: String): WeatherUserSettings {
        val isManual = this[boolKey(KEY_NAME_MANUAL_ENABLED, profileId)] == true
        val lat = this[doubleKey(KEY_NAME_MANUAL_LAT, profileId)]
        val lon = this[doubleKey(KEY_NAME_MANUAL_LON, profileId)]
        val manualCity = if (isManual && lat != null && lon != null && !lat.isNaN() && !lon.isNaN()) {
            val raw = this[stringKey(KEY_NAME_MANUAL_RAW_NAME, profileId)].orEmpty().trim()
            val name = this[stringKey(KEY_NAME_MANUAL_NAME, profileId)].orEmpty().trim().ifBlank { raw }
            if (name.isNotBlank()) {
                WeatherCityCandidate(
                    name = name,
                    rawEnglishName = raw.ifBlank { name },
                    adminArea = this[stringKey(KEY_NAME_MANUAL_ADMIN, profileId)].orEmpty(),
                    country = this[stringKey(KEY_NAME_MANUAL_COUNTRY, profileId)].orEmpty(),
                    latitude = lat,
                    longitude = lon
                )
            } else null
        } else null

        return WeatherUserSettings(
            isFahrenheit = this[boolKey(KEY_NAME_IS_FAHRENHEIT, profileId)] ?: false,
            isGpsEnabled = this[boolKey(KEY_NAME_IS_GPS_ENABLED, profileId)] ?: true,
            manualCity = manualCity
        )
    }
}
