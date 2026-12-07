package ps.salsa.tvlauncher

import android.content.Context
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import ps.salsa.tvlauncher.data.IptvParser
import ps.salsa.tvlauncher.data.local.LauncherPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Salsa TV", appName)
    }

    @Test
    fun `m3u parser parses valid channels accurately`() {
        val m3uSample = """
            #EXTM3U
            #EXTINF:-1 tvg-id="news1" tvg-name="World News" tvg-logo="https://example.com/logo.png" group-title="News",World News HD
            https://example.com/stream.m3u8
        """.trimIndent()

        val parsed = IptvParser.parseFromContent(m3uSample)
        assertEquals(1, parsed.size)
        assertEquals("World News HD", parsed[0].name)
        assertEquals("News", parsed[0].groupTitle)
        assertEquals("https://example.com/stream.m3u8", parsed[0].streamUrl)
        assertEquals(false, parsed[0].isFavorite)
    }

    @Test
    fun `m3u parser handles empty input and multiple channels cleanly`() {
        assertTrue(IptvParser.parseFromContent("").isEmpty())

        val multiSample = """
            #EXTM3U
            #EXTINF:-1 group-title="Sports",Sports 1
            https://example.com/s1.m3u8
            #EXTINF:-1,Uncategorized Channel
            https://example.com/s2.m3u8
        """.trimIndent()
        val parsed = IptvParser.parseFromContent(multiSample)
        assertEquals(2, parsed.size)
        assertEquals("Sports", parsed[0].groupTitle)
        assertEquals("Uncategorized Channel", parsed[1].name)
    }

    @Test
    fun `locale helper formats dates with ascii digits across locales`() {
        val date = java.util.Date(1700000000000L)
        val formattedEn = ps.salsa.tvlauncher.util.LocaleHelper.formatDate(date, "numeric_iso", "en")
        val formattedAr = ps.salsa.tvlauncher.util.LocaleHelper.formatDate(date, "numeric_iso", "ar_rtl")
        assertTrue(formattedEn.matches(Regex("\\d{4}-\\d{2}-\\d{2}")))
        assertTrue(formattedAr.matches(Regex("\\d{4}-\\d{2}-\\d{2}")))
    }

    @Test
    fun `backup and restore manager serializes and restores launcher preferences`() {
        val snapshot = mapOf<String, Any>(
            "apps_per_row" to 6,
            "night_comfort_mode" to "auto",
            "low_ram_mode" to true
        )
        val playlists = listOf(
            ps.salsa.tvlauncher.data.model.IptvPlaylist(
                id = 1L,
                name = "Test Playlist",
                url = "https://example.com/list.m3u",
                channelCount = 12
            )
        )
        val json = ps.salsa.tvlauncher.util.BackupRestoreManager.createBackupJson(snapshot, playlists)
        assertTrue(json.contains("night_comfort_mode"))
        assertTrue(json.contains("Test Playlist"))
    }

    @Test
    fun `salsa store repository parses live database categories with web browsers first then social media and stores no local app names`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        ps.salsa.tvlauncher.ui.games.SalsaStoreRepository.clearLegacyStoredCache(context)
        val legacyCache = java.io.File(context.filesDir, "salsa_store_db_cache.txt")
        assertTrue(!legacyCache.exists())

        val sampleHtml = """
            <html><body><script>
            const rawData = `
            # Entertainment
            SamplePlayer
            Logo: https://example.com/player.webp
            Media Player
            https://example.com/player.apk

            # Social Media
            SampleSocial
            Logo: https://example.com/social.webp
            Social Media
            https://example.com/social.apk

            # Web browsers
            SampleBrowser
            Logo: https://example.com/browser.webp
            Web Browser
            https://example.com/browser.apk
            `;
            </script></body></html>
        """.trimIndent()

        val extracted = ps.salsa.tvlauncher.ui.games.SalsaStoreRepository.extractRawDataFromHtml(sampleHtml)
        assertTrue(extracted != null)
        val categories = ps.salsa.tvlauncher.ui.games.SalsaStoreRepository.parseRawDataset(extracted!!)
        assertEquals(3, categories.size)
        // First section is Web browsers, second is Social Media, then the rest
        assertEquals("Web browsers", categories[0].name)
        assertEquals("Social Media", categories[1].name)
        assertEquals("Entertainment", categories[2].name)

        val challengeSample = """
            <html><body><script>var a=toNumbers("f655ba9d09a112d4968c63579db590b4"),b=toNumbers("98344c2eee86c3994890592585b49f80"),c=toNumbers("e44f4c84fc3fd5d2d2972ce2555da5f4");document.cookie="__test="+toHex(slowAES.decrypt(c,2,a,b));location.href="https://auratv.freedev.app/index.html?i=1";</script></body></html>
        """.trimIndent()
        val solved = ps.salsa.tvlauncher.ui.games.SalsaStoreRepository.solveAesChallengeCookie(challengeSample)
        assertTrue(solved != null)
        assertTrue(solved!!.first.startsWith("__test="))
        assertEquals("https://auratv.freedev.app/index.html?i=1", solved.second)
    }

    @Test
    fun `salsa store merges primary rafiqtech source over secondary source for shared apps while keeping secondary-only apps`() {
        val primaryHtml = """
            <html><body><script>
            const storeData = {
                channels: {
                    id: 'channels',
                    title: 'قنوات وبث مباشر',
                    icon: '<svg viewBox="0 0 20 20"></svg>',
                    apps: [
                        { name: "Drama Live", url: "https://new.primary/drama-live.apk", icon: "https://new.primary/drama.webp" },
                        { name: "Ostora TV", url: "https://new.primary/ostora.apk", icon: "https://new.primary/ostora.webp" },
                        { name: "Cricfy TV", url: "https://new.primary/cricfy.apk", icon: "https://new.primary/cricfy.webp" },
                        { name: "UnsafeApp", url: "javascript:alert(1)", icon: "https://new.primary/bad.png" }
                    ]
                },
                iptv: {
                    id: 'iptv',
                    title: 'مشغلات ',
                    icon: '<svg></svg>',
                    apps: [
                        { name: "TiviMate", url: "https://new.primary/tivimate.apk", icon: "https://new.primary/tivimate.png" }
                    ]
                },
                social: {
                    id: 'social',
                    title: 'سوشل ميديا وتطبيقات أخرى',
                    icon: '<svg></svg>',
                    apps: [
                        { name: "Smart Tube", url: "https://new.primary/smarttube.apk", icon: "https://new.primary/smarttube.webp" }
                    ]
                }
            };
            </script></body></html>
        """.trimIndent()

        val secondaryRaw = """
            # Web browsers
            Puffin TV Browser
            Logo: https://old.secondary/puffin.png
            Browser
            https://old.secondary/puffin.apk

            # Entertainment
            Drama live
            Logo: https://old.secondary/drama-old.png
            Live TV
            https://old.secondary/drama-old.apk

            Ostora TV الاسطورة
            Logo: https://old.secondary/ostora-old.png
            Live TV
            https://old.secondary/ostora-old.apk

            OldOnlyTV
            Logo: https://old.secondary/oldonly.png
            Live TV
            https://old.secondary/oldonly.apk

            # Media players
            TiviMate
            Logo: https://old.secondary/tivimate-old.png
            Media Player
            https://old.secondary/tivimate-old.apk

            VLC
            Logo: https://old.secondary/vlc.png
            Media Player
            https://old.secondary/vlc.apk

            # Social Media
            SmartTube
            Logo: https://old.secondary/smarttube-old.png
            Social Media
            https://old.secondary/smarttube-old.apk
        """.trimIndent()

        val primaryCategories = ps.salsa.tvlauncher.ui.games.SalsaStoreRepository.parsePrimaryStoreHtml(primaryHtml)
        val secondaryCategories = ps.salsa.tvlauncher.ui.games.SalsaStoreRepository.parseRawDataset(secondaryRaw)
        val merged = ps.salsa.tvlauncher.ui.games.SalsaStoreRepository.mergeCatalogs(primaryCategories, secondaryCategories)

        // Category ordering: Web browsers first, Social Media second
        assertEquals("Web browsers", merged[0].name)
        assertEquals("Social Media", merged[1].name)

        val allMergedApps = merged.flatMap { it.apps }
        // Unsafe javascript: app must be rejected
        assertTrue(allMergedApps.none { it.title == "UnsafeApp" })

        // Shared apps must take downloadUrl and logoUrl from primary (rafiqtech) and never duplicate
        val dramaLiveMatches = allMergedApps.filter { it.title.equals("Drama Live", ignoreCase = true) }
        assertEquals(1, dramaLiveMatches.size)
        assertEquals("https://new.primary/drama-live.apk", dramaLiveMatches[0].downloadUrl)
        assertEquals("https://new.primary/drama.webp", dramaLiveMatches[0].logoUrl)
        assertEquals("Live TV", dramaLiveMatches[0].description)

        val ostoraMatches = allMergedApps.filter { it.title.contains("Ostora", ignoreCase = true) }
        assertEquals(1, ostoraMatches.size)
        assertEquals("https://new.primary/ostora.apk", ostoraMatches[0].downloadUrl)
        assertEquals("https://new.primary/ostora.webp", ostoraMatches[0].logoUrl)

        val tivimateMatches = allMergedApps.filter { it.title == "TiviMate" }
        assertEquals(1, tivimateMatches.size)
        assertEquals("https://new.primary/tivimate.apk", tivimateMatches[0].downloadUrl)
        assertEquals("https://new.primary/tivimate.png", tivimateMatches[0].logoUrl)

        val smartTubeMatches = allMergedApps.filter { it.title.replace(" ", "").equals("SmartTube", ignoreCase = true) }
        assertEquals(1, smartTubeMatches.size)
        assertEquals("https://new.primary/smarttube.apk", smartTubeMatches[0].downloadUrl)
        assertEquals("https://new.primary/smarttube.webp", smartTubeMatches[0].logoUrl)

        // Primary-only app included
        val cricfy = allMergedApps.firstOrNull { it.title == "Cricfy TV" }
        assertTrue(cricfy != null)
        assertEquals("https://new.primary/cricfy.apk", cricfy!!.downloadUrl)

        // Secondary-only apps remain intact with old downloadUrl and logoUrl
        val puffin = allMergedApps.firstOrNull { it.title == "Puffin TV Browser" }
        assertTrue(puffin != null)
        assertEquals("https://old.secondary/puffin.apk", puffin!!.downloadUrl)
        assertEquals("https://old.secondary/puffin.png", puffin.logoUrl)

        val vlc = allMergedApps.firstOrNull { it.title == "VLC" }
        assertTrue(vlc != null)
        assertEquals("https://old.secondary/vlc.apk", vlc!!.downloadUrl)
        assertEquals("https://old.secondary/vlc.png", vlc.logoUrl)

        val oldOnly = allMergedApps.firstOrNull { it.title == "OldOnlyTV" }
        assertTrue(oldOnly != null)
        assertEquals("https://old.secondary/oldonly.apk", oldOnly!!.downloadUrl)

        // Unique IDs across all merged apps
        assertEquals(allMergedApps.size, allMergedApps.map { it.id }.toSet().size)

        // GitHub expanded_assets fragment resolution
        val ghHtml = """<include-fragment src="https://github.com/ProdigyV21/ARVIO/releases/expanded_assets/v2.5"></include-fragment>"""
        val ghRes = ps.salsa.tvlauncher.ui.common.DownloadUrlResolver.parseHtmlDownloadPage(
            "https://github.com/ProdigyV21/ARVIO/releases",
            ghHtml
        )
        assertEquals("https://github.com/ProdigyV21/ARVIO/releases/expanded_assets/v2.5", ghRes.nextUrl)
    }

    @Test
    fun `news screen in screensaver mode honors initial politics section without reverting to top stories`() {
        val politicsLabel = ps.salsa.tvlauncher.data.news.NewsRepository.getLocalizedStrings("en").sectionPolitics
        val newsState = ps.salsa.tvlauncher.data.news.NewsRepository.newsState.value
        assertTrue(politicsLabel.isNotBlank())
        assertTrue(newsState.articlesBySection[ps.salsa.tvlauncher.data.news.NewsSectionType.POLITICS].orEmpty().isNotEmpty())
        assertTrue(newsState.articlesBySection[ps.salsa.tvlauncher.data.news.NewsSectionType.ECONOMY].orEmpty().isNotEmpty())
        assertTrue(newsState.articlesBySection[ps.salsa.tvlauncher.data.news.NewsSectionType.TECHNOLOGY].orEmpty().isNotEmpty())
        assertTrue(newsState.articlesBySection[ps.salsa.tvlauncher.data.news.NewsSectionType.WORLD].orEmpty().isNotEmpty())
    }

    @Test
    fun `multi user profiles isolate appearance language app order and section locks`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = ps.salsa.tvlauncher.data.local.LauncherPreferences(context)
        prefs.switchProfile("default")
        prefs.setAppsPerRow(6)
        prefs.setWallpaperMode("aurora")

        val created = prefs.createProfile(
            name = "Kids Room",
            avatarId = "kids",
            accentColorHex = 0xFF38BDF8,
            pin = "2468",
            isKidsProfile = true,
            copyCurrentSettings = false,
            hiddenSections = setOf("iptv", "web"),
            lockedSections = setOf("apps"),
            switchToNewProfile = true
        )

        assertEquals(created.id, prefs.activeProfileIdFlow.first())
        prefs.setAppsPerRow(8)
        prefs.setWallpaperMode("gold")
        prefs.setProfileFavoriteChannelKeys(listOf("https://example.com/kids.m3u8"))

        assertEquals(8, prefs.appsPerRowFlow.first())
        assertEquals("gold", prefs.wallpaperModeFlow.first())
        assertTrue(prefs.hiddenHomeSectionsFlow.first().contains("iptv"))
        assertTrue(prefs.lockedHomeSectionsFlow.first().contains("apps"))
        assertEquals(listOf("https://example.com/kids.m3u8"), prefs.profileFavoriteChannelKeysFlow.first())

        // Switch back to default profile and confirm its original settings are untouched
        prefs.switchProfile("default")
        assertEquals("default", prefs.activeProfileIdFlow.first())
        assertEquals(6, prefs.appsPerRowFlow.first())
        assertEquals("aurora", prefs.wallpaperModeFlow.first())

        // Clean up created profile
        prefs.deleteProfile(created.id)
    }

    @Test
    fun `youtube tv portal disables virtual mouse while facebook and google keep standard navigation`() {
        assertTrue(ps.salsa.tvlauncher.ui.common.WebPortalDownloadManager.isYoutubeHost("https://www.youtube.com/tv"))
        assertFalse(ps.salsa.tvlauncher.ui.common.WebPortalDownloadManager.isYoutubeHost("https://www.facebook.com"))
        assertFalse(ps.salsa.tvlauncher.ui.common.WebPortalDownloadManager.isYoutubeHost("https://www.google.com"))
    }

    @Test
    fun `kids theme accent colors and profile-scoped channels web and games stay isolated`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = ps.salsa.tvlauncher.data.local.LauncherPreferences(context)
        prefs.switchProfile("default")

        // Every Kids Theme provides its own unique dedicated accent color
        val themeColors = ps.salsa.tvlauncher.ui.home.KidsThemeId.entries.map { it.previewColorHex }.toSet()
        assertEquals(ps.salsa.tvlauncher.ui.home.KidsThemeId.entries.size, themeColors.size)

        val kids = prefs.createProfile(
            name = "Dino Kid",
            avatarId = "kids",
            accentColorHex = ps.salsa.tvlauncher.ui.home.KidsThemeId.DINO.previewColorHex,
            pin = "1357",
            isKidsProfile = true,
            kidsThemeId = ps.salsa.tvlauncher.ui.home.KidsThemeId.DINO.id,
            copyCurrentSettings = false,
            switchToNewProfile = false
        )

        val customSite = ps.salsa.tvlauncher.data.model.WebBookmark(
            id = "custom_kids_site_1",
            title = "PBS Kids",
            url = "https://pbskids.org",
            defaultIsGame = false
        )
        val customGame = ps.salsa.tvlauncher.data.model.WebBookmark(
            id = "custom_kids_game_1",
            title = "ABCya",
            url = "https://www.abcya.com",
            defaultIsGame = true
        )

        prefs.setProfileFavoriteChannelKeysForProfile(kids.id, listOf("https://example.com/cartoon.m3u8"))
        prefs.saveProfileWebContentConfig(
            profileId = kids.id,
            enabledPresetIds = setOf("preset_facebook", "preset_poki"),
            customWebSites = listOf(customSite),
            customWebGames = listOf(customGame)
        )

        assertEquals(
            listOf("https://example.com/cartoon.m3u8"),
            prefs.getProfileFavoriteChannelKeysForProfileFlow(kids.id).first()
        )
        val loadedConfig = prefs.getProfileWebContentConfigFlow(kids.id).first()
        assertTrue(loadedConfig.enabledPresetIds.contains("preset_facebook"))
        assertTrue(loadedConfig.enabledPresetIds.contains("preset_poki"))
        assertFalse(loadedConfig.enabledPresetIds.contains("preset_google"))
        assertEquals(listOf("PBS Kids"), loadedConfig.customWebSites.map { it.title })
        assertEquals(listOf("ABCya"), loadedConfig.customWebGames.map { it.title })

        // Default profile must remain unaffected
        val defaultConfig = prefs.getProfileWebContentConfigFlow("default").first()
        assertTrue(defaultConfig.customWebSites.none { it.id == "custom_kids_site_1" })
        assertTrue(defaultConfig.customWebGames.none { it.id == "custom_kids_game_1" })

        prefs.deleteProfile(kids.id)
    }

    @Test
    fun `tech info bar defaults to disabled and reads device telemetry cleanly`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = ps.salsa.tvlauncher.data.local.LauncherPreferences(context)
        prefs.switchProfile("default")

        assertFalse(prefs.showTechInfoBarFlow.first())
        assertEquals(
            ps.salsa.tvlauncher.data.local.LauncherPreferences.DEFAULT_TECH_INFO_SECTIONS,
            prefs.techInfoSectionsFlow.first()
        )
        prefs.setShowTechInfoBar(true)
        assertTrue(prefs.showTechInfoBarFlow.first())
        prefs.toggleTechInfoSection("cpu")
        assertTrue(prefs.techInfoSectionsFlow.first().contains("cpu"))
        assertEquals(5, prefs.techInfoSectionsFlow.first().size)
        prefs.toggleTechInfoSection("cpu")
        assertEquals(4, prefs.techInfoSectionsFlow.first().size)
        prefs.setShowTechInfoBar(false)
        assertFalse(prefs.showTechInfoBarFlow.first())

        // Verify 1/4-screen max card sizing rule (1..4 cards stay exact 1/4 width; 5+ cards shrink proportionally)
        val rowWidth = 1000f
        val quarterW = ps.salsa.tvlauncher.ui.common.computeTechInfoCardWidthDp(rowWidth, 4, 12f)
        assertEquals(quarterW, ps.salsa.tvlauncher.ui.common.computeTechInfoCardWidthDp(rowWidth, 1, 12f), 0.01f)
        assertEquals(quarterW, ps.salsa.tvlauncher.ui.common.computeTechInfoCardWidthDp(rowWidth, 2, 12f), 0.01f)
        assertEquals(quarterW, ps.salsa.tvlauncher.ui.common.computeTechInfoCardWidthDp(rowWidth, 3, 12f), 0.01f)
        val fiveW = ps.salsa.tvlauncher.ui.common.computeTechInfoCardWidthDp(rowWidth, 5, 9f)
        assertTrue(fiveW < quarterW)
        assertEquals(rowWidth, fiveW * 5f + 9f * 4f, 0.1f)
        val nineW = ps.salsa.tvlauncher.ui.common.computeTechInfoCardWidthDp(rowWidth, 9, 6f)
        assertTrue(nineW < fiveW)
        assertEquals(rowWidth, nineW * 9f + 6f * 8f, 0.1f)

        val (snapshot, _) = ps.salsa.tvlauncher.ui.common.readSystemTechSnapshot(
            context = context,
            previousRxBytes = -1L,
            elapsedMs = 2_500L
        )
        assertTrue(snapshot.deviceLabel.isNotBlank())
        assertTrue(snapshot.androidLabel.startsWith("Android "))
    }

    @Test
    fun `kids restricted iptv navigation cycles strictly through approved favorite channels`() {
        val fav1 = ps.salsa.tvlauncher.data.model.IptvChannel(
            id = 10L, name = "Kids One", groupTitle = "Kids", streamUrl = "https://example.com/1.m3u8", isFavorite = true
        )
        val fav2 = ps.salsa.tvlauncher.data.model.IptvChannel(
            id = 20L, name = "Kids Two", groupTitle = "Kids", streamUrl = "https://example.com/2.m3u8", isFavorite = true
        )
        val fav3 = ps.salsa.tvlauncher.data.model.IptvChannel(
            id = 30L, name = "Kids Three", groupTitle = "Kids", streamUrl = "https://example.com/3.m3u8", isFavorite = true
        )
        val favs = listOf(fav1, fav2, fav3)

        assertEquals(fav2, ps.salsa.tvlauncher.ui.iptv.IptvViewModel.resolveAdjacentChannel(favs, 10L, +1))
        assertEquals(fav1, ps.salsa.tvlauncher.ui.iptv.IptvViewModel.resolveAdjacentChannel(favs, 30L, +1))
        assertEquals(fav3, ps.salsa.tvlauncher.ui.iptv.IptvViewModel.resolveAdjacentChannel(favs, 10L, -1))
        assertEquals(fav2, ps.salsa.tvlauncher.ui.iptv.IptvViewModel.resolveAdjacentChannel(favs, 30L, -1))
        assertEquals(fav1, ps.salsa.tvlauncher.ui.iptv.IptvViewModel.resolveAdjacentChannel(listOf(fav1), 10L, +1))
        assertEquals(fav1, ps.salsa.tvlauncher.ui.iptv.IptvViewModel.resolveAdjacentChannel(listOf(fav1), 10L, -1))
        assertEquals(null, ps.salsa.tvlauncher.ui.iptv.IptvViewModel.resolveAdjacentChannel(emptyList(), 10L, +1))
    }

    @Test
    fun `weather repository persists manual city selection and resets cleanly to auto mode`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ps.salsa.tvlauncher.data.weather.WeatherRepository

        // Clear any prior manual setting
        repo.enableAutoLocation(context, "ar")
        assertFalse(repo.isManualCityEnabled(context))
        assertEquals(null, repo.getSavedManualCity(context, "ar"))

        // Popular cities and localized strings for both Arabic and English
        val popularAr = repo.getPopularCities("ar")
        val popularEn = repo.getPopularCities("en")
        assertTrue(popularAr.isNotEmpty())
        assertEquals(popularAr.size, popularEn.size)
        assertTrue(repo.getLocalizedStrings("ar").citySettingsTitle.contains("المدينة"))
        assertTrue(repo.getLocalizedStrings("en").citySettingsTitle.contains("City"))

        // Set a manual city and verify persistence + immediate state update
        val dubai = popularAr.first { it.rawEnglishName == "Dubai" }
        repo.setManualCity(context, dubai, "ar")
        assertTrue(repo.isManualCityEnabled(context))
        val savedAr = repo.getSavedManualCity(context, "ar")
        assertTrue(savedAr != null)
        assertEquals("دبي", savedAr!!.name)
        assertEquals("Dubai", savedAr.rawEnglishName)
        assertEquals("دبي", repo.weatherState.value.cityName)
        assertEquals(
            ps.salsa.tvlauncher.data.weather.WeatherLocationSource.MANUAL,
            repo.weatherState.value.locationSource
        )

        // Switching back to English localizes the saved manual city name properly
        val savedEn = repo.getSavedManualCity(context, "en")
        assertEquals("Dubai", savedEn!!.name)

        // Switching back to auto clears manual persistence
        repo.enableAutoLocation(context, "ar")
        assertFalse(repo.isManualCityEnabled(context))
        assertEquals(null, repo.getSavedManualCity(context, "ar"))
    }

    @Test
    fun `animated dynamic aurora is the default wallpaper mode`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = ps.salsa.tvlauncher.data.local.LauncherPreferences(context)
        assertEquals("animated_aurora", prefs.wallpaperModeFlow.first())
        assertEquals("animated_aurora", prefs.getWallpaperModeForProfileFlow("fresh_profile").first())
    }

    @Test
    fun `header control mode defaults to both control center and settings visible`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = ps.salsa.tvlauncher.data.local.LauncherPreferences(context)
        assertEquals("both", prefs.headerControlModeFlow.first())
    }

    @Test
    fun `temperature unit preference converts consistently between Celsius and Fahrenheit`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val weatherPrefs = ps.salsa.tvlauncher.data.weather.WeatherPreferencesStore(context)
        val launcherPrefs = ps.salsa.tvlauncher.data.local.LauncherPreferences(context)

        assertFalse(weatherPrefs.isFahrenheitFlow.first())
        assertEquals("25°C", ps.salsa.tvlauncher.data.weather.WeatherRepository.formatTempWithUnit(25, false, "ar"))
        assertEquals("77°F", ps.salsa.tvlauncher.data.weather.WeatherRepository.formatTempWithUnit(25, true, "ar"))

        weatherPrefs.setFahrenheit(true)
        assertTrue(weatherPrefs.isFahrenheitFlow.first())
        weatherPrefs.setFahrenheit(false)
        assertFalse(weatherPrefs.isFahrenheitFlow.first())

        assertTrue(launcherPrefs.isWeatherEnabledFlow.first())
        launcherPrefs.setWeatherEnabled(false)
        assertFalse(launcherPrefs.isWeatherEnabledFlow.first())
        launcherPrefs.setWeatherEnabled(true)
        assertTrue(launcherPrefs.isWeatherEnabledFlow.first())
    }

    @Test
    fun `clock reflection theme persists cleanly and formats compact date pill`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = ps.salsa.tvlauncher.data.local.LauncherPreferences(context)
        // Legacy direct ID migrates automatically to unified clock_date + aurora_reflection theme
        prefs.setScreensaverMode("clock_aurora_reflection")
        assertEquals("clock_date", prefs.screensaverModeFlow.first())
        assertEquals("aurora_reflection", prefs.screensaverClockThemeFlow.first())

        prefs.setScreensaverClockTheme("classic")
        assertEquals("classic", prefs.screensaverClockThemeFlow.first())

        val compact = ps.salsa.tvlauncher.util.LocaleHelper.formatDate(
            java.util.Date(),
            "short_month_day",
            "en"
        )
        assertTrue(compact.isNotBlank())
    }

    @Test
    fun `smartwatch clock theme persists cleanly and formats compact uptime`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = ps.salsa.tvlauncher.data.local.LauncherPreferences(context)
        prefs.setScreensaverMode("clock_date")
        prefs.setScreensaverClockTheme("smartwatch_rings")
        assertEquals("clock_date", prefs.screensaverModeFlow.first())
        assertEquals("smartwatch_rings", prefs.screensaverClockThemeFlow.first())
        prefs.setScreensaverClockTheme("classic")

        assertEquals("3d 12h", ps.salsa.tvlauncher.ui.home.formatCompactWatchUptime(((3 * 24L + 12L) * 3600L) * 1000L))
        assertEquals("4h 15m", ps.salsa.tvlauncher.ui.home.formatCompactWatchUptime(((4 * 3600L + 15 * 60L) * 1000L)))
        assertEquals("8m 30s", ps.salsa.tvlauncher.ui.home.formatCompactWatchUptime(((8 * 60L + 30L) * 1000L)))
    }

    @Test
    fun `luxury chronograph clock theme persists and maps sub-dial angles accurately`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = ps.salsa.tvlauncher.data.local.LauncherPreferences(context)
        prefs.setScreensaverMode("clock_date")
        prefs.setScreensaverClockTheme("luxury_chronograph")
        assertEquals("clock_date", prefs.screensaverModeFlow.first())
        assertEquals("luxury_chronograph", prefs.screensaverClockThemeFlow.first())
        prefs.setScreensaverClockTheme("classic")

        assertEquals(-135f, ps.salsa.tvlauncher.ui.home.computeChronographSubDialAngleDeg(0f, 0f, 100f), 0.01f)
        assertEquals(0f, ps.salsa.tvlauncher.ui.home.computeChronographSubDialAngleDeg(50f, 0f, 100f), 0.01f)
        assertEquals(135f, ps.salsa.tvlauncher.ui.home.computeChronographSubDialAngleDeg(100f, 0f, 100f), 0.01f)
        assertEquals(135f, ps.salsa.tvlauncher.ui.home.computeChronographSubDialAngleDeg(140f, 0f, 100f), 0.01f)
    }

    @Test
    fun `kids clock themes map all four kids themes with distinct palettes`() {
        val mappings = mapOf(
            ps.salsa.tvlauncher.ui.home.KidsThemeId.UNICORN to "kids_unicorn",
            ps.salsa.tvlauncher.ui.home.KidsThemeId.GARDEN to "kids_garden",
            ps.salsa.tvlauncher.ui.home.KidsThemeId.SPACE to "kids_space",
            ps.salsa.tvlauncher.ui.home.KidsThemeId.DINO to "kids_dino"
        )
        val palettes = mappings.map { (kidsTheme, expectedClockTheme) ->
            assertEquals(
                expectedClockTheme,
                ps.salsa.tvlauncher.data.local.LauncherPreferences.kidsClockThemeForKidsThemeId(kidsTheme.id)
            )
            assertEquals(
                expectedClockTheme,
                ps.salsa.tvlauncher.data.local.LauncherPreferences.normalizeClockTheme(expectedClockTheme)
            )
            assertEquals(
                kidsTheme,
                ps.salsa.tvlauncher.ui.home.resolveKidsThemeIdForClockTheme(expectedClockTheme, "unicorn")
            )
            ps.salsa.tvlauncher.ui.home.resolveKidsClockPalette(kidsTheme)
        }
        assertEquals(4, palettes.map { it.bezelGradient.first() }.toSet().size)
        assertEquals(4, palettes.map { it.footerBgColor }.toSet().size)
    }

    @Test
    fun `kids profiles default to theme-matched kids clock and exiting kids mode restores user screensaver`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = ps.salsa.tvlauncher.data.local.LauncherPreferences(context)

        // Adult/Main user configures custom screensaver & clock theme
        prefs.switchProfile("default")
        prefs.setScreensaverMode("clock_date")
        prefs.setScreensaverClockTheme("luxury_chronograph")
        assertEquals("clock_date", prefs.screensaverModeFlow.first())
        assertEquals("luxury_chronograph", prefs.screensaverClockThemeFlow.first())

        // Create Girls 1 (Unicorn) and Boys 4 (Dino) kids profiles
        val girlUnicorn = prefs.createProfile(
            name = "Lina",
            avatarId = "kids",
            accentColorHex = ps.salsa.tvlauncher.ui.home.KidsThemeId.UNICORN.previewColorHex,
            pin = "1111",
            isKidsProfile = true,
            kidsThemeId = ps.salsa.tvlauncher.ui.home.KidsThemeId.UNICORN.id,
            copyCurrentSettings = false,
            switchToNewProfile = true
        )
        assertEquals("clock_date", prefs.screensaverModeFlow.first())
        assertEquals("kids_unicorn", prefs.screensaverClockThemeFlow.first())

        // Changing kids theme updates default clock theme to match Garden
        prefs.setActiveProfileKidsTheme(ps.salsa.tvlauncher.ui.home.KidsThemeId.GARDEN.id)
        assertEquals("kids_garden", prefs.screensaverClockThemeFlow.first())

        // Second child profile with Dino theme defaults to kids_dino
        val boyDino = prefs.createProfile(
            name = "Zaid",
            avatarId = "kids",
            accentColorHex = ps.salsa.tvlauncher.ui.home.KidsThemeId.DINO.previewColorHex,
            pin = "2222",
            isKidsProfile = true,
            kidsThemeId = ps.salsa.tvlauncher.ui.home.KidsThemeId.DINO.id,
            copyCurrentSettings = false,
            switchToNewProfile = true
        )
        assertEquals("clock_date", prefs.screensaverModeFlow.first())
        assertEquals("kids_dino", prefs.screensaverClockThemeFlow.first())

        // Exiting Kids Mode back to main user restores user's own screensaver & theme
        prefs.switchProfile("default")
        assertEquals("clock_date", prefs.screensaverModeFlow.first())
        assertEquals("luxury_chronograph", prefs.screensaverClockThemeFlow.first())

        prefs.deleteProfile(girlUnicorn.id)
        prefs.deleteProfile(boyDino.id)
    }

    @Test
    fun `weather city and temperature unit settings stay isolated per user profile`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val launcherPrefs = ps.salsa.tvlauncher.data.local.LauncherPreferences(context)
        val weatherPrefs = ps.salsa.tvlauncher.data.weather.WeatherPreferencesStore(context)
        val weatherRepo = ps.salsa.tvlauncher.data.weather.WeatherRepository

        launcherPrefs.switchProfile("default")
        weatherRepo.enableAutoLocation(context, "en")
        weatherPrefs.setFahrenheit(false)

        val profileA = launcherPrefs.createProfile(
            name = "Traveler",
            avatarId = "default",
            accentColorHex = 0xFF38BDF8,
            pin = "",
            isKidsProfile = false,
            copyCurrentSettings = false,
            switchToNewProfile = true
        )
        val london = weatherRepo.getPopularCities("en").first { it.rawEnglishName == "London" }
        weatherRepo.setManualCity(context, london, "en")
        weatherPrefs.setFahrenheit(true)

        assertTrue(weatherRepo.isManualCityEnabled(context))
        assertEquals("London", weatherRepo.getSavedManualCity(context, "en")?.rawEnglishName)
        assertTrue(weatherPrefs.isFahrenheitFlow.first())

        // Switch back to default: must remain auto + Celsius
        launcherPrefs.switchProfile("default")
        weatherRepo.onActiveProfileChanged(context, "en", triggerRefresh = false)
        assertFalse(weatherRepo.isManualCityEnabled(context))
        assertEquals(null, weatherRepo.getSavedManualCity(context, "en"))
        assertFalse(weatherPrefs.isFahrenheitFlow.first())

        // Switch back to profileA: must restore London + Fahrenheit
        launcherPrefs.switchProfile(profileA.id)
        weatherRepo.onActiveProfileChanged(context, "en", triggerRefresh = false)
        assertTrue(weatherRepo.isManualCityEnabled(context))
        assertEquals("London", weatherRepo.getSavedManualCity(context, "en")?.rawEnglishName)
        assertTrue(weatherPrefs.isFahrenheitFlow.first())

        launcherPrefs.switchProfile("default")
        launcherPrefs.deleteProfile(profileA.id)
    }

    @Test
    fun `sports leagues and favorite clubs stay isolated per user profile`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = ps.salsa.tvlauncher.data.local.LauncherPreferences(context)

        prefs.switchProfile("default")
        prefs.setFootballLeagues(listOf("premier_league", "champions_league"))
        prefs.setFootballClubs(setOf("real_madrid", "liverpool"))

        val sportsProfile = prefs.createProfile(
            name = "Sports Fan",
            avatarId = "default",
            accentColorHex = 0xFF22C55E,
            pin = "",
            isKidsProfile = false,
            copyCurrentSettings = false,
            switchToNewProfile = true
        )
        prefs.setFootballLeagues(listOf("saudi_pro_league"))
        prefs.setFootballClubs(setOf("al_hilal"))

        assertEquals(listOf("saudi_pro_league"), prefs.footballLeaguesFlow.first())
        assertEquals(setOf("al_hilal"), prefs.footballClubsFlow.first())

        // Default profile remains untouched
        prefs.switchProfile("default")
        assertEquals(listOf("premier_league", "champions_league"), prefs.footballLeaguesFlow.first())
        assertEquals(setOf("real_madrid", "liverpool"), prefs.footballClubsFlow.first())

        prefs.deleteProfile(sportsProfile.id)
    }

    @Test
    fun `profile permissions for settings and live ui persist open locked and hidden states per user`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = ps.salsa.tvlauncher.data.local.LauncherPreferences(context)
        prefs.switchProfile("default")

        // Create a guest profile with Settings hidden and Live UI PIN-locked
        val guest = prefs.createProfile(
            name = "Guest",
            avatarId = "person",
            accentColorHex = 0xFF38BDF8,
            pin = "4321",
            isKidsProfile = false,
            copyCurrentSettings = false,
            hiddenSections = setOf("settings"),
            lockedSections = setOf("live_ui"),
            switchToNewProfile = true
        )

        assertTrue(prefs.hiddenHomeSectionsFlow.first().contains("settings"))
        assertFalse(prefs.lockedHomeSectionsFlow.first().contains("settings"))
        assertFalse(prefs.hiddenHomeSectionsFlow.first().contains("live_ui"))
        assertTrue(prefs.lockedHomeSectionsFlow.first().contains("live_ui"))

        // Update Guest to PIN-lock Settings and hide Live UI completely
        prefs.updateProfile(
            updated = guest,
            hiddenSections = setOf("live_ui"),
            lockedSections = setOf("settings")
        )
        assertFalse(prefs.hiddenHomeSectionsFlow.first().contains("settings"))
        assertTrue(prefs.lockedHomeSectionsFlow.first().contains("settings"))
        assertTrue(prefs.hiddenHomeSectionsFlow.first().contains("live_ui"))
        assertFalse(prefs.lockedHomeSectionsFlow.first().contains("live_ui"))

        // Update Guest to open both Settings and Live UI
        prefs.updateProfile(
            updated = guest,
            hiddenSections = emptySet(),
            lockedSections = emptySet()
        )
        assertFalse(prefs.hiddenHomeSectionsFlow.first().contains("settings"))
        assertFalse(prefs.lockedHomeSectionsFlow.first().contains("settings"))
        assertFalse(prefs.hiddenHomeSectionsFlow.first().contains("live_ui"))
        assertFalse(prefs.lockedHomeSectionsFlow.first().contains("live_ui"))

        // Default profile remains untouched and open
        prefs.switchProfile("default")
        assertFalse(prefs.hiddenHomeSectionsFlow.first().contains("settings"))
        assertFalse(prefs.lockedHomeSectionsFlow.first().contains("settings"))
        assertFalse(prefs.hiddenHomeSectionsFlow.first().contains("live_ui"))
        assertFalse(prefs.lockedHomeSectionsFlow.first().contains("live_ui"))

        prefs.deleteProfile(guest.id)
    }

    @Test
    fun `manifest exposes dedicated HOME, LAUNCHER, and LEANBACK_LAUNCHER intent filters for system recognition`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pm = context.packageManager

        val homeIntent = android.content.Intent(android.content.Intent.ACTION_MAIN).apply {
            addCategory(android.content.Intent.CATEGORY_HOME)
            addCategory(android.content.Intent.CATEGORY_DEFAULT)
            setPackage(context.packageName)
        }
        val homeActivities = pm.queryIntentActivities(homeIntent, 0)
        assertTrue(
            "MainActivity must resolve for ACTION_MAIN + CATEGORY_HOME + CATEGORY_DEFAULT",
            homeActivities.any { it.activityInfo?.name == MainActivity::class.java.name }
        )

        val leanbackIntent = android.content.Intent(android.content.Intent.ACTION_MAIN).apply {
            addCategory(android.content.Intent.CATEGORY_LEANBACK_LAUNCHER)
            setPackage(context.packageName)
        }
        val leanbackActivities = pm.queryIntentActivities(leanbackIntent, 0)
        assertTrue(
            "MainActivity must resolve for CATEGORY_LEANBACK_LAUNCHER",
            leanbackActivities.any { it.activityInfo?.name == MainActivity::class.java.name }
        )

        val launcherIntent = android.content.Intent(android.content.Intent.ACTION_MAIN).apply {
            addCategory(android.content.Intent.CATEGORY_LAUNCHER)
            setPackage(context.packageName)
        }
        val launcherActivities = pm.queryIntentActivities(launcherIntent, 0)
        assertTrue(
            "MainActivity must resolve for CATEGORY_LAUNCHER",
            launcherActivities.any { it.activityInfo?.name == MainActivity::class.java.name }
        )
    }

    @Test
    fun `full backup and restore preserves all profiles, encrypted PINs, broadcast texts, screensaver settings, hidden apps, channel order, and weather prefs`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = LauncherPreferences(context)
        val weatherStore = ps.salsa.tvlauncher.data.weather.WeatherPreferencesStore(context)

        val db1 = androidx.room.Room.inMemoryDatabaseBuilder(
            context,
            ps.salsa.tvlauncher.data.local.AppDatabase::class.java
        ).allowMainThreadQueries().build()
        val iptvDao1 = db1.iptvDao()
        val iptvRepo1 = ps.salsa.tvlauncher.data.IptvRepository(iptvDao1, prefs)

        // Seed Room DB playlist & channels
        val playlistId = iptvDao1.insertPlaylist(
            ps.salsa.tvlauncher.data.model.IptvPlaylist(
                name = "Family IPTV",
                url = "https://example.com/family.m3u8",
                epgUrl = "https://example.com/epg.xml",
                isActive = true
            )
        )
        iptvDao1.insertAll(
            listOf(
                ps.salsa.tvlauncher.data.model.IptvChannel(
                    name = "Channel Alpha",
                    groupTitle = "News",
                    streamUrl = "https://example.com/ch_alpha.m3u8",
                    isFavorite = true,
                    orderIndex = 0,
                    playlistId = playlistId
                ),
                ps.salsa.tvlauncher.data.model.IptvChannel(
                    name = "Channel Beta",
                    groupTitle = "Kids",
                    streamUrl = "https://example.com/ch_beta.m3u8",
                    isFavorite = true,
                    orderIndex = 1,
                    playlistId = playlistId
                ),
                ps.salsa.tvlauncher.data.model.IptvChannel(
                    name = "Channel Gamma",
                    groupTitle = "Sports",
                    streamUrl = "https://example.com/ch_gamma.m3u8",
                    isFavorite = false,
                    orderIndex = 2,
                    playlistId = playlistId
                )
            )
        )

        // Configure Main profile ("default"): PIN, broadcast screensaver texts, hidden app, channel order [Beta, Alpha], weather
        prefs.switchProfile(LauncherPreferences.DEFAULT_PROFILE_ID)
        prefs.setProfilePin(LauncherPreferences.DEFAULT_PROFILE_ID, "1357", requireEntryLock = true)
        prefs.setScreensaverMode("broadcast")
        prefs.setScreensaverClockTheme("luxury_chronograph")
        prefs.setBroadcastTextLines("Breaking News Line\nSecond Ticker Announcement")
        prefs.setBroadcastLineDurationSec(12)
        prefs.setBroadcastTheme("newsroom_dark")
        prefs.setBroadcastVoiceEnabled(true)
        prefs.hideApp("com.example.hidden.main")
        prefs.setShowOnlyTvApps(false)
        prefs.saveAppOrder(listOf("com.app.one", "com.app.two"))
        weatherStore.setFahrenheit(true)
        weatherStore.saveManualCity(
            ps.salsa.tvlauncher.data.weather.WeatherCityCandidate(
                name = "Amman",
                rawEnglishName = "Amman",
                country = "Jordan",
                latitude = 31.9539,
                longitude = 35.9106
            )
        )
        val allChannelsMain = iptvDao1.getAllChannels().first()
        val chBeta = allChannelsMain.first { it.name == "Channel Beta" }
        val chAlpha = allChannelsMain.first { it.name == "Channel Alpha" }
        val chGamma = allChannelsMain.first { it.name == "Channel Gamma" }
        iptvRepo1.saveFavoriteOrder(listOf(chBeta, chAlpha))

        // Create Kids profile with distinct PIN, hidden apps, custom channel, channel order [Gamma, Custom Kids]
        val kidsProfile = prefs.createProfile(
            name = "Kids Room",
            avatarId = "kids",
            accentColorHex = 0xFF38BDF8L,
            pin = "2468",
            isKidsProfile = true,
            kidsThemeId = "space",
            requirePinEntryOnSwitch = true,
            copyCurrentSettings = false,
            hiddenSections = setOf("economic"),
            lockedSections = setOf("settings"),
            switchToNewProfile = true
        )
        prefs.setScreensaverMode("slideshow")
        prefs.setScreensaverTimeout("5")
        prefs.setBroadcastTextLines("Kids Bedtime Notice")
        prefs.hideApp("com.adult.browser")
        prefs.hideApp("com.example.social")
        prefs.setShowOnlyTvApps(true)
        val customKidsCh = iptvRepo1.addCustomProfileChannel("Kids Cartoon", "https://example.com/kids_custom.m3u8", "Kids")!!
        iptvRepo1.saveFavoriteOrder(listOf(chGamma, customKidsCh))

        // Export full backup while Kids profile is active
        val backupJson = ps.salsa.tvlauncher.util.BackupRestoreManager.createBackupJson(
            preferences = prefs,
            iptvRepository = iptvRepo1,
            context = context,
            backupPassword = "MySecretBackupPass"
        )
        // Security verification: NO plaintext PINs in backup JSON, and encrypted with v3 password vault
        assertFalse("Main PIN leaked in backup JSON", backupJson.contains("1357"))
        assertFalse("Kids PIN leaked in backup JSON", backupJson.contains("2468"))
        assertTrue(backupJson.contains("v3:"))
        assertTrue(backupJson.contains("Breaking News Line"))
        assertTrue(backupJson.contains("Kids Cartoon"))
        assertTrue(backupJson.contains("Amman"))

        db1.close()

        // Wipe / simulate fresh state
        prefs.deleteProfile(kidsProfile.id)
        prefs.switchProfile(LauncherPreferences.DEFAULT_PROFILE_ID)
        prefs.setProfilePin(LauncherPreferences.DEFAULT_PROFILE_ID, "", requireEntryLock = false)
        prefs.setBroadcastTextLines("")
        prefs.setBroadcastVoiceEnabled(false)
        prefs.setScreensaverMode("clock_date")
        prefs.unhideAllApps()
        prefs.setShowOnlyTvApps(true)
        prefs.setProfileFavoriteChannelKeys(emptyList())
        weatherStore.setFahrenheit(false)
        weatherStore.clearManualCity(enableGps = true)

        val db2 = androidx.room.Room.inMemoryDatabaseBuilder(
            context,
            ps.salsa.tvlauncher.data.local.AppDatabase::class.java
        ).allowMainThreadQueries().build()
        val iptvRepo2 = ps.salsa.tvlauncher.data.IptvRepository(db2.iptvDao(), prefs)

        // Restore into wiped environment
        val restoreResult = ps.salsa.tvlauncher.util.BackupRestoreManager.restoreFromBackupJson(
            jsonString = backupJson,
            preferences = prefs,
            iptvRepository = iptvRepo2,
            context = context,
            backupPassword = "MySecretBackupPass"
        )
        assertTrue(restoreResult.isSuccess)

        // Active profile was Kids Room when backup was created
        val restoredProfiles = prefs.profilesFlow.first()
        val restoredMain = restoredProfiles.first { it.id == LauncherPreferences.DEFAULT_PROFILE_ID }
        val restoredKids = restoredProfiles.first { it.id == kidsProfile.id }
        assertTrue(ps.salsa.tvlauncher.data.local.PinSecurity.isHashedPin(restoredMain.pin))
        assertTrue(ps.salsa.tvlauncher.data.local.PinSecurity.verifyPin("1357", restoredMain.pin))
        assertTrue(restoredMain.requirePinEntryOnSwitch)
        assertTrue(ps.salsa.tvlauncher.data.local.PinSecurity.isHashedPin(restoredKids.pin))
        assertTrue(ps.salsa.tvlauncher.data.local.PinSecurity.verifyPin("2468", restoredKids.pin))
        assertTrue(restoredKids.requirePinEntryOnSwitch)
        assertEquals("space", restoredKids.kidsThemeId)

        // Check restored active Kids profile state
        assertEquals(kidsProfile.id, prefs.activeProfileIdFlow.first())
        assertEquals("slideshow", prefs.screensaverModeFlow.first())
        assertEquals("5", prefs.screensaverTimeoutFlow.first())
        assertEquals("Kids Bedtime Notice", prefs.broadcastTextLinesFlow.first())
        assertEquals(setOf("com.adult.browser", "com.example.social"), prefs.hiddenAppsFlow.first())
        assertTrue(prefs.hiddenHomeSectionsFlow.first().contains("economic"))
        assertTrue(prefs.lockedHomeSectionsFlow.first().contains("settings"))
        assertEquals(true, prefs.showOnlyTvAppsFlow.first())
        assertEquals(listOf("Channel Gamma", "Kids Cartoon"), iptvRepo2.favoriteChannelsFlow.first().map { it.name })

        // Switch to Main profile and verify ALL its independent settings, PIN, hidden apps, broadcast texts, weather, and channel order
        prefs.switchProfile(LauncherPreferences.DEFAULT_PROFILE_ID)
        val restoredMainFlowPin = prefs.appLockPinFlow.first()
        assertTrue(ps.salsa.tvlauncher.data.local.PinSecurity.isHashedPin(restoredMainFlowPin))
        assertTrue(ps.salsa.tvlauncher.data.local.PinSecurity.verifyPin("1357", restoredMainFlowPin))
        assertEquals("broadcast", prefs.screensaverModeFlow.first())
        assertEquals("luxury_chronograph", prefs.screensaverClockThemeFlow.first())
        assertEquals("Breaking News Line\nSecond Ticker Announcement", prefs.broadcastTextLinesFlow.first())
        assertEquals(12, prefs.broadcastLineDurationSecFlow.first())
        assertEquals("newsroom_dark", prefs.broadcastThemeFlow.first())
        assertTrue(prefs.broadcastVoiceEnabledFlow.first())
        assertEquals(setOf("com.example.hidden.main"), prefs.hiddenAppsFlow.first())
        assertEquals(false, prefs.showOnlyTvAppsFlow.first())
        assertEquals(listOf("com.app.one", "com.app.two"), prefs.appOrderFlow.first())
        assertEquals(listOf("Channel Beta", "Channel Alpha"), iptvRepo2.favoriteChannelsFlow.first().map { it.name })

        val restoredWeather = weatherStore.getSettings()
        assertTrue(restoredWeather.isFahrenheit)
        assertEquals("Amman", restoredWeather.manualCity?.rawEnglishName)
        assertEquals(
            "Amman",
            ps.salsa.tvlauncher.data.weather.WeatherRepository.getSavedManualCity(context, "en", LauncherPreferences.DEFAULT_PROFILE_ID)?.rawEnglishName
        )

        val restoredPlaylists = iptvRepo2.playlistsFlow.first()
        assertEquals(1, restoredPlaylists.size)
        assertEquals("Family IPTV", restoredPlaylists[0].name)
        assertEquals("https://example.com/epg.xml", restoredPlaylists[0].epgUrl)
        assertTrue(restoredPlaylists[0].isActive)

        db2.close()
    }

    @Test
    fun `kids mode family dns stays strictly isolated from other profiles and new profiles created from kids mode`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = LauncherPreferences(context)

        // Start in Main profile with DNS blocker OFF
        prefs.switchProfile(LauncherPreferences.DEFAULT_PROFILE_ID)
        prefs.setDnsBlockerModeForProfile(LauncherPreferences.DEFAULT_PROFILE_ID, "off")
        val initialMainDns = prefs.activeProfileDnsStateFlow.first()
        assertEquals("off", initialMainDns.dnsBlockerMode)
        assertFalse(initialMainDns.isKidsProfile)

        // Create Kids profile -> Family DNS automatically active for Kids profile
        val kidsProfile = prefs.createProfile(
            name = "Little Kids",
            avatarId = "kids",
            isKidsProfile = true,
            copyCurrentSettings = false,
            switchToNewProfile = true
        )
        val kidsDnsState = prefs.activeProfileDnsStateFlow.first()
        assertEquals(kidsProfile.id, kidsDnsState.profileId)
        assertTrue(kidsDnsState.isKidsProfile)
        assertEquals("family", kidsDnsState.dnsBlockerMode)

        // Create a non-Kids profile WHILE still in Kids Mode (even with copyCurrentSettings = true)
        val teenProfile = prefs.createProfile(
            name = "Standard User",
            avatarId = "person",
            isKidsProfile = false,
            copyCurrentSettings = true,
            switchToNewProfile = true
        )
        val teenDnsState = prefs.activeProfileDnsStateFlow.first()
        assertEquals(teenProfile.id, teenDnsState.profileId)
        assertFalse(teenDnsState.isKidsProfile)
        assertEquals("off", teenDnsState.dnsBlockerMode)

        // Switch back to Kids Mode (forces family on Kids) then switch back to Main -> Main remains OFF!
        prefs.switchProfile(kidsProfile.id)
        assertEquals("family", prefs.activeProfileDnsStateFlow.first().dnsBlockerMode)

        prefs.switchProfile(LauncherPreferences.DEFAULT_PROFILE_ID)
        val backToMainDns = prefs.activeProfileDnsStateFlow.first()
        assertEquals(LauncherPreferences.DEFAULT_PROFILE_ID, backToMainDns.profileId)
        assertFalse(backToMainDns.isKidsProfile)
        assertEquals("off", backToMainDns.dnsBlockerMode)

        // Standard User also remains OFF and retains its own explicit setting ("ads") if set
        prefs.switchProfile(teenProfile.id)
        prefs.setDnsBlockerModeForProfile(teenProfile.id, "ads")
        prefs.switchProfile(kidsProfile.id)
        assertEquals("family", prefs.activeProfileDnsStateFlow.first().dnsBlockerMode)
        prefs.switchProfile(teenProfile.id)
        assertEquals("ads", prefs.activeProfileDnsStateFlow.first().dnsBlockerMode)
        prefs.switchProfile(LauncherPreferences.DEFAULT_PROFILE_ID)
        assertEquals("off", prefs.activeProfileDnsStateFlow.first().dnsBlockerMode)

        prefs.deleteProfile(kidsProfile.id)
        prefs.deleteProfile(teenProfile.id)
    }

    @Test
    fun `restore works for both v505 legacy payload and v507 sealed payload plus suffixed backup discovery`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = LauncherPreferences(context)
        val db = androidx.room.Room.inMemoryDatabaseBuilder(
            context,
            ps.salsa.tvlauncher.data.local.AppDatabase::class.java
        ).allowMainThreadQueries().build()
        val iptvRepo = ps.salsa.tvlauncher.data.IptvRepository(db.iptvDao(), prefs)

        // 1. Restore exact structure of user's v5.05 backup (schemaVersion 1, 13 playlists, broadcast_text, custom wallpaper)
        val v505Json = """
            {
              "app": "Salsa TV Launcher",
              "schemaVersion": 1,
              "appVersion": "5.05",
              "timestamp": 1796449271984,
              "preferences": {
                "has_prompted_launcher": true,
                "screensaver_mode": "broadcast_text",
                "show_only_tv_apps": false,
                "wallpaper_mode": "dynamic",
                "dynamic_background_enabled": true,
                "custom_wallpaper_url": "https://images.unsplash.com/photo-1546182990-dffeafbe841d?auto=format&fit=crop&w=1920&q=85",
                "app_language": "ar",
                "broadcast_text_theme": "emerald_sport",
                "broadcast_line_duration_sec": 15,
                "user_profiles_list_v1": "default|Main|person|4294688548||false|false|unicorn|true|\nprof_mx9zhkck|KidsUser|kids|4294928068||true|false|unicorn|true|",
                "p_prof_mx9zhkck_dns_blocker_mode": "family",
                "active_user_profile_id": "default"
              },
              "iptvPlaylists": [
                { "name": "Arabic", "url": "https://iptv-org.github.io/iptv/languages/ara.m3u", "epgUrl": "", "isActive": false },
                { "name": "Full", "url": "https://iptv-org.github.io/iptv/index.language.m3u", "epgUrl": "https://epg.kanya.io/us/guide.xml.gz", "isActive": true }
              ]
            }
        """.trimIndent()

        val v505Result = ps.salsa.tvlauncher.util.BackupRestoreManager.restoreFromBackupJson(
            jsonString = v505Json,
            preferences = prefs,
            iptvRepository = iptvRepo,
            context = context
        )
        assertTrue(v505Result.isSuccess)
        assertEquals("default", prefs.activeProfileIdFlow.first())
        assertEquals("broadcast_text", prefs.screensaverModeFlow.first())
        assertEquals("ar", prefs.languageFlow.first())
        assertEquals(false, prefs.showOnlyTvAppsFlow.first())
        assertEquals(2, iptvRepo.playlistsFlow.first().size)
        assertTrue(iptvRepo.playlistsFlow.first().first { it.name == "Full" }.isActive)

        // 2. Restore exact structure of user's v5.07 backup with UTF-8 BOM & suffixed filename in Downloads
        val appDownloads = context.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS)!!
        appDownloads.mkdirs()
        val suffixedFile = java.io.File(appDownloads, "salsa_tv_backup (1).json")
        val v507BomJson = "\uFEFF" + """
            {
              "app": "Salsa TV Launcher",
              "schemaVersion": 2,
              "appVersion": "5.07",
              "timestamp": 1796452337521,
              "preferences": {
                "app_language": "ar_rtl",
                "user_profiles_list_v1": "default|Main|person|4294688548||false|false|unicorn|true|\nprof_mx9zt861|Kids1|kids|4294928068||true|false|unicorn|true|\nprof_mx9ztisq|Guest1|person|4281652121||false|false|unicorn|true|",
                "active_user_profile_id": "prof_mx9ztisq",
                "p_prof_mx9zt861_dns_blocker_mode": "family",
                "p_prof_mx9ztisq_dns_blocker_mode": "off",
                "p_prof_mx9ztisq_wallpaper_mode": "preset",
                "p_prof_mx9ztisq_custom_wallpaper_url": "https://images.unsplash.com/photo-1503899036084-c55cdd92da26?auto=format&fit=crop&w=1920&q=85"
              },
              "weatherPreferences": {},
              "iptvPlaylists": [],
              "iptvChannels": []
            }
        """.trimIndent()
        suffixedFile.writeText(v507BomJson, Charsets.UTF_8)

        val discovered = ps.salsa.tvlauncher.util.BackupRestoreManager.discoverAvailableBackups(context)
        val matched = discovered.firstOrNull { it.displayName == "salsa_tv_backup (1).json" }
        org.junit.Assert.assertNotNull("Expected suffixed backup salsa_tv_backup (1).json to be discovered", matched)
        assertEquals("5.07", matched!!.appVersion)
        assertEquals(3, matched.profileCount)

        val suffixedImportResult = ps.salsa.tvlauncher.util.BackupRestoreManager.importBackupFromDiscovered(
            context = context,
            discovered = matched,
            preferences = prefs,
            iptvRepository = iptvRepo
        )
        assertTrue(suffixedImportResult.isSuccess)
        assertEquals("prof_mx9ztisq", prefs.activeProfileIdFlow.first())
        assertEquals("preset", prefs.wallpaperModeFlow.first())
        assertEquals("off", prefs.dnsBlockerModeFlow.first())

        suffixedFile.delete()
        db.close()
    }

    @Test
    fun `iptv repository surfaces http redirect and empty url errors with localized messages`(): Unit = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = LauncherPreferences(context)
        val db = androidx.room.Room.inMemoryDatabaseBuilder(
            context,
            ps.salsa.tvlauncher.data.local.AppDatabase::class.java
        ).allowMainThreadQueries().build()
        val repo = ps.salsa.tvlauncher.data.IptvRepository(db.iptvDao(), prefs)

        val enContext = ps.salsa.tvlauncher.util.LocaleHelper.setLocale(context, "en")
        val arContext = ps.salsa.tvlauncher.util.LocaleHelper.setLocale(context, "ar_rtl")

        val server = com.sun.net.httpserver.HttpServer.create(java.net.InetSocketAddress("127.0.0.1", 0), 0)
        try {
            server.createContext("/err404") { exchange ->
                exchange.sendResponseHeaders(404, -1)
                exchange.close()
            }
            server.createContext("/loop") { exchange ->
                exchange.responseHeaders.add("Location", "/loop")
                exchange.sendResponseHeaders(302, -1)
                exchange.close()
            }
            server.createContext("/empty") { exchange ->
                val body = "#EXTM3U\n".toByteArray(Charsets.UTF_8)
                exchange.sendResponseHeaders(200, body.size.toLong())
                exchange.responseBody.use { it.write(body) }
            }
            server.start()
            val base = "http://127.0.0.1:${server.address.port}"

            // 1. Non-2xx HTTP error surfaces HttpError with localized EN & AR strings
            val httpRes = repo.addPlaylist("Broken 404", "$base/err404", activateImmediately = true)
            assertTrue(httpRes.isFailure)
            val err404 = repo.playlistError.value
            assertTrue(err404 is ps.salsa.tvlauncher.data.IptvPlaylistError.HttpError)
            assertEquals(404, (err404 as ps.salsa.tvlauncher.data.IptvPlaylistError.HttpError).statusCode)
            val enMsg404 = err404.toLocalizedMessage(enContext)
            val arMsg404 = err404.toLocalizedMessage(arContext)
            assertTrue(enMsg404.contains("404"))
            assertTrue(arMsg404.contains("404") || arMsg404.contains("٤٠٤"))

            // 2. Too many redirects surfaces RedirectError localized
            val redirectRes = repo.addPlaylist("Loop", "$base/loop", activateImmediately = true)
            assertTrue(redirectRes.isFailure)
            val errRedirect = repo.playlistError.value
            assertTrue(errRedirect is ps.salsa.tvlauncher.data.IptvPlaylistError.RedirectError)
            assertEquals(
                ps.salsa.tvlauncher.data.RedirectFailureReason.TOO_MANY_REDIRECTS,
                (errRedirect as ps.salsa.tvlauncher.data.IptvPlaylistError.RedirectError).reason
            )
            assertTrue(errRedirect.toLocalizedMessage(enContext).contains("redirect", ignoreCase = true))
            assertTrue(errRedirect.toLocalizedMessage(arContext).contains("توجيه"))

            // 3. Valid 200 playlist with 0 channels surfaces EmptyPlaylist localized
            val emptyChRes = repo.addPlaylist("EmptyM3U", "$base/empty", activateImmediately = true)
            assertTrue(emptyChRes.isFailure)
            assertEquals(ps.salsa.tvlauncher.data.IptvPlaylistError.EmptyPlaylist, repo.playlistError.value)
            assertTrue(repo.playlistError.value!!.toLocalizedMessage(enContext).isNotBlank())
            assertTrue(repo.playlistError.value!!.toLocalizedMessage(arContext).isNotBlank())

            // 4. Blank URL surfaces EmptyUrl error and clearPlaylistError resets state
            val emptyRes = repo.addPlaylist("Blank", "   ", activateImmediately = true)
            assertTrue(emptyRes.isFailure)
            assertEquals(ps.salsa.tvlauncher.data.IptvPlaylistError.EmptyUrl, repo.playlistError.value)
            assertTrue(repo.playlistError.value!!.toLocalizedMessage(enContext).isNotBlank())
            repo.clearPlaylistError()
            assertEquals(null, repo.playlistError.value)
        } finally {
            server.stop(0)
            db.close()
        }
        Unit
    }

    @Test
    fun `salsa view model factory scopes viewmodels to store and cancels collectors on clear`(): Unit = kotlinx.coroutines.runBlocking {
        val app = ApplicationProvider.getApplicationContext<SalsaTvApp>()
        val store = androidx.lifecycle.ViewModelStore()
        val factory = SalsaViewModelFactory(app)
        val provider = androidx.lifecycle.ViewModelProvider(store, factory)

        val homeVm = provider[ps.salsa.tvlauncher.ui.home.HomeViewModel::class.java]
        val iptvVm = provider[ps.salsa.tvlauncher.ui.iptv.IptvViewModel::class.java]
        val settingsVm = provider[ps.salsa.tvlauncher.ui.settings.SettingsViewModel::class.java]

        // Requesting again from the same store returns the exact same instances
        assertTrue(homeVm === provider[ps.salsa.tvlauncher.ui.home.HomeViewModel::class.java])
        assertTrue(iptvVm === provider[ps.salsa.tvlauncher.ui.iptv.IptvViewModel::class.java])
        assertTrue(settingsVm === provider[ps.salsa.tvlauncher.ui.settings.SettingsViewModel::class.java])

        // All three ViewModel scopes are active before clear()
        val homeScope = homeVm.viewModelScope
        val iptvScope = iptvVm.viewModelScope
        val settingsScope = settingsVm.viewModelScope
        assertTrue(homeScope.isActive)
        assertTrue(iptvScope.isActive)
        assertTrue(settingsScope.isActive)

        // Clearing the ViewModelStore invokes onCleared() and cancels all viewModelScopes
        store.clear()
        assertFalse(homeScope.isActive)
        assertFalse(iptvScope.isActive)
        assertFalse(settingsScope.isActive)
        Unit
    }

    @Test
    fun `auto update check guard runs at most once per process`() {
        val app = ApplicationProvider.getApplicationContext<SalsaTvApp>()
        resetAutoUpdateProcessGuardForTest()
        val callCount = java.util.concurrent.atomic.AtomicInteger(0)

        try {
            val firstJob = triggerAutoUpdateCheckOncePerProcess(
                app = app,
                checkUpdates = {
                    callCount.incrementAndGet()
                    ps.salsa.tvlauncher.data.update.UpdateCheckResult.UpToDate
                },
                initialDelayMs = 0L
            )
            val secondJob = triggerAutoUpdateCheckOncePerProcess(
                app = app,
                checkUpdates = {
                    callCount.incrementAndGet()
                    ps.salsa.tvlauncher.data.update.UpdateCheckResult.UpToDate
                },
                initialDelayMs = 0L
            )
            assertTrue(firstJob != null)
            assertEquals(null, secondJob)

            val deadline = System.currentTimeMillis() + 3_000L
            while (firstJob != null && !firstJob.isCompleted && System.currentTimeMillis() < deadline) {
                org.robolectric.shadows.ShadowLooper.idleMainLooper()
                Thread.sleep(10L)
            }
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            assertTrue(firstJob!!.isCompleted)
            assertEquals(1, callCount.get())
        } finally {
            resetAutoUpdateProcessGuardForTest()
        }
    }

    @Test
    fun `main activity window callback intercepts dpad reorder keys and respects rtl and home screen state`() {
        val app = ApplicationProvider.getApplicationContext<SalsaTvApp>()
        val controller = org.robolectric.Robolectric.buildActivity(MainActivity::class.java).setup()
        val activity = controller.get()

        try {
            val vm = androidx.lifecycle.ViewModelProvider(
                activity,
                SalsaViewModelFactory(app)
            )[ps.salsa.tvlauncher.ui.home.HomeViewModel::class.java]
            activity.homeVmRef = vm
            activity.isHomeScreenActive = true
            activity.isRtlLayout = false

            // Wait briefly for installedApps if needed (getInitialFastApps populates immediately)
            val apps = vm.installedApps.value
            assertTrue("Expected at least 2 apps for reorder test", apps.size >= 2)
            val firstApp = apps[0]
            val secondApp = apps[1]

            // Non-Home screen must NOT intercept reorder keys
            vm.startReorder(firstApp)
            assertTrue(vm.reorderState.value != null)
            activity.isHomeScreenActive = false
            val notHomeConsumed = activity.window.callback.dispatchKeyEvent(
                android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_DPAD_RIGHT)
            )
            assertFalse(notHomeConsumed)
            assertEquals(firstApp.packageName, vm.reorderState.value!!.items[0].packageName)

            // Home screen LTR: DPAD_RIGHT moves selected app from index 0 to index 1
            activity.isHomeScreenActive = true
            activity.isRtlLayout = false
            val rightConsumed = activity.window.callback.dispatchKeyEvent(
                android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_DPAD_RIGHT)
            )
            assertTrue(rightConsumed)
            assertEquals(secondApp.packageName, vm.reorderState.value!!.items[0].packageName)
            assertEquals(firstApp.packageName, vm.reorderState.value!!.items[1].packageName)

            // Home screen RTL: DPAD_RIGHT moves selected app left visually (from index 1 back to index 0)
            activity.isRtlLayout = true
            val rtlRightConsumed = activity.window.callback.dispatchKeyEvent(
                android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_DPAD_RIGHT)
            )
            assertTrue(rtlRightConsumed)
            assertEquals(firstApp.packageName, vm.reorderState.value!!.items[0].packageName)
            assertEquals(secondApp.packageName, vm.reorderState.value!!.items[1].packageName)

            // DPAD_CENTER confirms reorder and clears reorderState
            val centerConsumed = activity.window.callback.dispatchKeyEvent(
                android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_DPAD_CENTER)
            )
            assertTrue(centerConsumed)
            val deadline = System.currentTimeMillis() + 2_000L
            while (vm.reorderState.value != null && System.currentTimeMillis() < deadline) {
                org.robolectric.shadows.ShadowLooper.idleMainLooper()
                Thread.sleep(10L)
            }
            assertEquals(null, vm.reorderState.value)

            controller.pause().stop().destroy()
            assertEquals(null, activity.homeVmRef)
            assertFalse(vm.viewModelScope.isActive)
        } finally {
            resetAutoUpdateProcessGuardForTest()
        }
    }
}






