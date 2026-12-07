package ps.salsa.tvlauncher.data.weather

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ps.salsa.tvlauncher.ui.weather.WeatherViewModel

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WeatherFeatureTest {

    private fun sampleWeatherData(
        currentTempC: Int = 24,
        condition: WeatherConditionType = WeatherConditionType.PARTLY_CLOUDY_DAY,
        windGustsKmh: Int = 18,
        uvIndex: Int = 4,
        aqiIndex: Int = 32,
        rainChance: Int = 15,
        visibilityKm: Double = 12.0
    ): WeatherData {
        val todayHourly = listOf(
            HourlyTempPoint("09:00", 20, WeatherConditionType.CLEAR_DAY, 5, isNow = true),
            HourlyTempPoint("12:00", 26, WeatherConditionType.CLEAR_DAY, 10),
            HourlyTempPoint("15:00", 29, WeatherConditionType.PARTLY_CLOUDY_DAY, 15),
            HourlyTempPoint("18:00", 24, WeatherConditionType.PARTLY_CLOUDY_DAY, 10),
            HourlyTempPoint("21:00", 19, WeatherConditionType.CLEAR_NIGHT, 5),
            HourlyTempPoint("00:00", 16, WeatherConditionType.CLEAR_NIGHT, 0),
            HourlyTempPoint("03:00", 15, WeatherConditionType.CLEAR_NIGHT, 0),
            HourlyTempPoint("06:00", 17, WeatherConditionType.CLEAR_DAY, 5)
        )
        val day2Hourly = listOf(
            HourlyTempPoint("00:00", 12, WeatherConditionType.RAIN, 60),
            HourlyTempPoint("03:00", 11, WeatherConditionType.RAIN, 75),
            HourlyTempPoint("06:00", 13, WeatherConditionType.DRIZZLE, 50),
            HourlyTempPoint("09:00", 16, WeatherConditionType.CLOUDY, 35),
            HourlyTempPoint("12:00", 19, WeatherConditionType.CLOUDY, 30),
            HourlyTempPoint("15:00", 20, WeatherConditionType.PARTLY_CLOUDY_DAY, 20),
            HourlyTempPoint("18:00", 17, WeatherConditionType.CLOUDY, 25),
            HourlyTempPoint("21:00", 14, WeatherConditionType.CLEAR_NIGHT, 10)
        )
        val now = 1_732_700_000_000L
        return WeatherData(
            cityName = "Riyadh",
            rawEnglishCity = "Riyadh",
            latitude = 24.7136,
            longitude = 46.6753,
            currentTempC = currentTempC,
            feelsLikeC = currentTempC - 1,
            weatherCode = 2,
            isDay = true,
            conditionType = condition,
            humidityPercent = 40,
            windSpeedKmh = 14,
            windDirectionDeg = 135,
            pressureHpa = 1015,
            uvIndex = uvIndex,
            hourlyPoints = todayHourly,
            high24hC = 29,
            low24hC = 15,
            high24hIndex = 2,
            low24hIndex = 6,
            dailyForecasts = listOf(
                DailyForecastItem(now, "Today", condition, 29, 15, rainChance, "06:10", "17:45", todayHourly),
                DailyForecastItem(now + 86_400_000L, "Sat 28", WeatherConditionType.CLEAR_DAY, 30, 16, 10, "06:11", "17:45", todayHourly),
                DailyForecastItem(now + 172_800_000L, "Sun 29", WeatherConditionType.RAIN, 20, 11, 75, "06:12", "17:45", day2Hourly)
            ),
            lastUpdatedTime = "14:30",
            fetchedAtMillis = now,
            languageCode = "en",
            isLoading = false,
            locationSource = WeatherLocationSource.GPS,
            todayHighC = 29,
            todayLowC = 15,
            rainChancePercent = rainChance,
            windGustsKmh = windGustsKmh,
            pressureTrend = PressureTrend.RISING,
            sunriseTime = "06:10",
            sunsetTime = "17:45",
            sunProgress = 0.55f,
            visibilityKm = visibilityKm,
            dewPointC = 11,
            aqiIndex = aqiIndex,
            hasLoadedData = true
        )
    }

    @Test
    fun temperatureAndUnitConversions_areAccurate() {
        assertEquals(32, WeatherRepository.convertTemp(0, isFahrenheit = true))
        assertEquals(77, WeatherRepository.convertTemp(25, isFahrenheit = true))
        assertEquals(25, WeatherRepository.convertTemp(25, isFahrenheit = false))

        val (mphVal, mphUnit) = WeatherRepository.formatWindSpeed(16, isFahrenheit = true, languageCode = "en")
        assertEquals("10", mphVal)
        assertEquals("mph", mphUnit)

        val (kmVal, kmUnit) = WeatherRepository.formatVisibility(12.0, isFahrenheit = false, languageCode = "en")
        assertEquals("12", kmVal)
        assertEquals("km", kmUnit)
    }

    @Test
    fun weatherJsonCache_roundTripsAllExtendedFields() {
        val original = sampleWeatherData(windGustsKmh = 31, uvIndex = 6, aqiIndex = 44, rainChance = 35)
        val json = WeatherRepository.serializeWeatherJson(original)
        val restored = WeatherRepository.deserializeWeatherJson(json, effectiveLang = "en")

        assertNotNull(restored)
        restored!!
        assertEquals("Riyadh", restored.cityName)
        assertEquals(31, restored.windGustsKmh)
        assertEquals(PressureTrend.RISING, restored.pressureTrend)
        assertEquals("06:10", restored.sunriseTime)
        assertEquals("17:45", restored.sunsetTime)
        assertEquals(44, restored.aqiIndex)
        assertEquals(11, restored.dewPointC)
        assertEquals(35, restored.rainChancePercent)
        assertEquals(8, restored.hourlyPoints.size)
        assertTrue(restored.hourlyPoints.first().isNow)
        assertEquals(3, restored.dailyForecasts.size)
        assertEquals(75, restored.dailyForecasts[2].precipProbability)
        assertEquals(20, restored.dailyForecasts[2].hourlyPoints[5].tempC)
    }

    @Test
    fun weatherAlerts_onlyShowWhenRelevant() {
        val calm = sampleWeatherData()
        assertNull(WeatherRepository.getWeatherAlert(calm, "en"))

        val storm = sampleWeatherData(condition = WeatherConditionType.THUNDERSTORM)
        val stormAlert = WeatherRepository.getWeatherAlert(storm, "en")
        assertNotNull(stormAlert)
        assertTrue(stormAlert!!.isSevere)

        val highUvAr = sampleWeatherData(uvIndex = 9)
        val uvAlert = WeatherRepository.getWeatherAlert(highUvAr, "ar")
        assertNotNull(uvAlert)
        assertTrue(uvAlert!!.title.contains("UV"))
    }

    @Test
    fun localizedStringsAndSummary_matchArabicAndEnglish() {
        val enStrings = WeatherRepository.getLocalizedStrings("en")
        val arStrings = WeatherRepository.getLocalizedStrings("ar")
        assertEquals("Next 24 Hours", enStrings.hourlyTitle)
        assertEquals("الـ 24 ساعة القادمة", arStrings.hourlyTitle)

        val weather = sampleWeatherData(rainChance = 40)
        val summaryEn = WeatherRepository.getWeatherSummary(weather, isFahrenheit = false, languageCode = "en")
        val summaryAr = WeatherRepository.getWeatherSummary(weather, isFahrenheit = false, languageCode = "ar")
        assertTrue(summaryEn.contains("40%"))
        assertTrue(summaryAr.contains("40%"))
    }

    @Test
    fun viewModelBuildUiState_switchesHourlyChartWhenSelectingDay() {
        val weather = sampleWeatherData()
        val settings = WeatherUserSettings(isFahrenheit = false, isGpsEnabled = true)
        val enStrings = WeatherRepository.getLocalizedStrings("en")

        val todayState = WeatherViewModel.buildUiState(
            weather = weather,
            settings = settings,
            effectiveLang = "en",
            selectedDayIndex = 0,
            showCitySettings = false,
            isLowEndDevice = false
        )
        assertEquals("Next 24 Hours", todayState.activeChartTitle(enStrings))
        assertEquals(29, todayState.activeChartPoints[todayState.activeChartHighIndex].tempC)
        assertEquals(15, todayState.activeChartPoints[todayState.activeChartLowIndex].tempC)

        val day2State = WeatherViewModel.buildUiState(
            weather = weather,
            settings = settings,
            effectiveLang = "en",
            selectedDayIndex = 2,
            showCitySettings = false,
            isLowEndDevice = false
        )
        assertTrue(day2State.isShowingSelectedFutureDay)
        assertTrue(day2State.activeChartTitle(enStrings).startsWith("Sun 29"))
        assertEquals(20, day2State.activeChartPoints[day2State.activeChartHighIndex].tempC)
        assertEquals(11, day2State.activeChartPoints[day2State.activeChartLowIndex].tempC)
    }

    @Test
    fun preferencesStore_persistsUnitGpsManualCityAndCache() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = WeatherPreferencesStore(context)

        store.setFahrenheit(true)
        store.setGpsEnabled(false)
        val manual = WeatherCityCandidate(
            name = "Dubai",
            rawEnglishName = "Dubai",
            country = "UAE",
            latitude = 25.2048,
            longitude = 55.2708
        )
        store.saveManualCity(manual)
        store.saveCachedWeatherJson("""{"rawEnglishCity":"Dubai"}""")

        val saved = store.getSettings()
        assertTrue(saved.isFahrenheit)
        assertFalse(saved.isGpsEnabled)
        assertEquals("Dubai", saved.manualCity?.rawEnglishName)
        assertEquals("""{"rawEnglishCity":"Dubai"}""", store.readCachedWeatherJson())

        store.clearManualCity(enableGps = true)
        val reset = store.getSettings()
        assertTrue(reset.isGpsEnabled)
        assertNull(reset.manualCity)
    }
}
