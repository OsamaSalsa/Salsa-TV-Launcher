package ps.salsa.tvlauncher

import ps.salsa.tvlauncher.data.local.LauncherPreferences
import ps.salsa.tvlauncher.data.update.AppUpdateManager
import ps.salsa.tvlauncher.service.DnsBlockerService
import ps.salsa.tvlauncher.ui.common.YOUTUBE_TV_USER_AGENT
import ps.salsa.tvlauncher.util.LocaleHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun `default web presets contain youtube tv, facebook, google, technobaldy, and four web games`() {
        val presets = LauncherPreferences.PRESET_WEB_BOOKMARKS
        assertEquals(8, presets.size)
        val youtube = presets.first { it.id == "preset_youtube" }
        assertEquals("https://www.youtube.com/tv", youtube.url)
        val facebook = presets.first { it.id == "preset_facebook" }
        assertEquals("https://www.facebook.com", facebook.url)
        assertFalse(facebook.defaultIsGame)
        assertTrue(facebook.defaultEnabled)
        val google = presets.first { it.id == "preset_google" }
        assertEquals("https://www.google.com", google.url)
        val technobaldy = presets.first { it.id == "preset_technobaldy" }
        assertEquals("https://www.technobaldy.com/", technobaldy.url)
        assertEquals(
            setOf(
                "preset_youtube",
                "preset_facebook",
                "preset_google",
                "preset_technobaldy",
                "preset_crazygames",
                "preset_poki",
                "preset_playhop",
                "preset_easygames"
            ),
            presets.map { it.id }.toSet()
        )
    }

    @Test
    fun `youtube tv user agent targets smart tv browser`() {
        assertTrue(YOUTUBE_TV_USER_AGENT.contains("SMART-TV"))
    }

    @Test
    fun `app build version is 5_14 with versionCode 37 and supports auto update checks`() {
        assertEquals("5.14", BuildConfig.VERSION_NAME)
        assertEquals(37, BuildConfig.VERSION_CODE)
        assertEquals("ps.salsa.tvlauncher", BuildConfig.APPLICATION_ID)
        // Older v5.13 (code 36), v5.12 (code 35), v5.11 (code 34), and v4.0 (code 20) upgrade cleanly to v5.14 (code 37)
        assertTrue(AppUpdateManager.isRemoteNewer(37, "5.14", 36, "5.13"))
        assertTrue(AppUpdateManager.isRemoteNewer(37, "5.14", 35, "5.12"))
        assertTrue(AppUpdateManager.isRemoteNewer(37, "5.14", 34, "5.11"))
        assertTrue(AppUpdateManager.isRemoteNewer(37, "5.14", 20, "4.0"))
        assertTrue(AppUpdateManager.compareVersions("5.14", "5.13") > 0)
        // Current v5.14 (code 37) upgrades to future v5.15 (code 38)
        assertTrue(AppUpdateManager.isRemoteNewer(38, "5.15", 37, "5.14"))
        // Same version does not trigger update
        assertFalse(AppUpdateManager.isRemoteNewer(37, "5.14", 37, "5.14"))
        // Lower versionCode never triggers downgrade
        assertFalse(AppUpdateManager.isRemoteNewer(36, "5.13", 37, "5.14"))
        assertFalse(AppUpdateManager.isRemoteNewer(20, "9.9", 37, "5.14"))
    }

    @Test
    fun `app update manager compares semantic versions accurately`() {
        assertTrue(AppUpdateManager.compareVersions("1.4", "1.3") > 0)
        assertTrue(AppUpdateManager.compareVersions("v1.10", "v1.4") > 0)
        assertEquals(0, AppUpdateManager.compareVersions("v1.4", "1.4"))
        assertTrue(AppUpdateManager.compareVersions("1.3.9", "1.4") < 0)
    }

    @Test
    fun `app update manager converts github blob urls to raw`() {
        val raw = AppUpdateManager.normalizeDownloadUrl(
            "https://github.com/OsamaSalsa/Salsa-TV-Launcher/blob/main/salsa-tv-launcher.apk"
        )
        assertEquals(
            "https://raw.githubusercontent.com/OsamaSalsa/Salsa-TV-Launcher/main/salsa-tv-launcher.apk",
            raw
        )
    }

    @Test
    fun `dns blocker configures distinct ipv4 and ipv6 adguard profiles`() {
        assertEquals(4, DnsBlockerService.ADS_DNS_SERVERS.size)
        assertEquals(4, DnsBlockerService.FAMILY_DNS_SERVERS.size)
        assertTrue(DnsBlockerService.ADS_DNS_SERVERS.contains("94.140.14.14"))
        assertTrue(DnsBlockerService.FAMILY_DNS_SERVERS.contains("94.140.14.15"))
    }

    @Test
    fun `dns packet codec parses ipv4 and ipv6 dns udp packets and builds valid swapped responses`() {
        val dnsQuery = byteArrayOf(0x12, 0x34, 0x01, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00)
        val dnsReply = byteArrayOf(0x12, 0x34, 0x81.toByte(), 0x80.toByte(), 0x00, 0x01, 0x00, 0x01)

        // Build IPv4 UDP packet to 94.140.14.14:53
        val v4UdpLen = 8 + dnsQuery.size
        val v4TotalLen = 20 + v4UdpLen
        val v4Packet = ByteArray(v4TotalLen)
        v4Packet[0] = 0x45
        v4Packet[2] = ((v4TotalLen ushr 8) and 0xFF).toByte()
        v4Packet[3] = (v4TotalLen and 0xFF).toByte()
        v4Packet[9] = 17 // UDP
        // src = 10.0.0.2, dst = 94.140.14.14
        byteArrayOf(10, 0, 0, 2).copyInto(v4Packet, 12)
        byteArrayOf(94, 140.toByte(), 14, 14).copyInto(v4Packet, 16)
        // srcPort = 51234, dstPort = 53
        v4Packet[20] = (51234 ushr 8).toByte()
        v4Packet[21] = (51234 and 0xFF).toByte()
        v4Packet[22] = 0
        v4Packet[23] = 53
        v4Packet[24] = (v4UdpLen ushr 8).toByte()
        v4Packet[25] = (v4UdpLen and 0xFF).toByte()
        dnsQuery.copyInto(v4Packet, 28)

        val parsedV4 = ps.salsa.tvlauncher.service.DnsPacketCodec.parseUdpDnsPacket(v4Packet, v4Packet.size)
        org.junit.Assert.assertNotNull(parsedV4)
        assertEquals(4, parsedV4!!.version)
        assertEquals(51234, parsedV4.srcPort)
        assertEquals(53, parsedV4.dstPort)
        assertTrue(dnsQuery.contentEquals(parsedV4.payload))

        val builtV4 = ps.salsa.tvlauncher.service.DnsPacketCodec.buildUdpResponsePacket(parsedV4, dnsReply)
        org.junit.Assert.assertNotNull(builtV4)
        assertEquals(20 + 8 + dnsReply.size, builtV4!!.size)
        // Swapped src/dst IP and ports
        assertTrue(byteArrayOf(94, 140.toByte(), 14, 14).contentEquals(builtV4.copyOfRange(12, 16)))
        assertTrue(byteArrayOf(10, 0, 0, 2).contentEquals(builtV4.copyOfRange(16, 20)))
        assertEquals(53, ((builtV4[20].toInt() and 0xFF) shl 8) or (builtV4[21].toInt() and 0xFF))
        assertEquals(51234, ((builtV4[22].toInt() and 0xFF) shl 8) or (builtV4[23].toInt() and 0xFF))
        // Non-zero IPv4 header checksum & UDP checksum
        val ipCs = ((builtV4[10].toInt() and 0xFF) shl 8) or (builtV4[11].toInt() and 0xFF)
        val udpCsV4 = ((builtV4[26].toInt() and 0xFF) shl 8) or (builtV4[27].toInt() and 0xFF)
        assertTrue(ipCs != 0)
        assertTrue(udpCsV4 != 0)

        // Reject non-port-53 UDP packet
        v4Packet[23] = 80
        org.junit.Assert.assertNull(ps.salsa.tvlauncher.service.DnsPacketCodec.parseUdpDnsPacket(v4Packet, v4Packet.size))
        // Reject TCP packet
        v4Packet[23] = 53
        v4Packet[9] = 6
        org.junit.Assert.assertNull(ps.salsa.tvlauncher.service.DnsPacketCodec.parseUdpDnsPacket(v4Packet, v4Packet.size))

        // Build IPv6 UDP packet to 2a10:50c0::ad1:ff:53
        val v6UdpLen = 8 + dnsQuery.size
        val v6Packet = ByteArray(40 + v6UdpLen)
        v6Packet[0] = 0x60
        v6Packet[4] = (v6UdpLen ushr 8).toByte()
        v6Packet[5] = (v6UdpLen and 0xFF).toByte()
        v6Packet[6] = 17 // UDP
        val srcV6 = java.net.InetAddress.getByName("fd00:1::2").address
        val dstV6 = java.net.InetAddress.getByName("2a10:50c0::ad1:ff").address
        srcV6.copyInto(v6Packet, 8)
        dstV6.copyInto(v6Packet, 24)
        v6Packet[40] = (40000 ushr 8).toByte()
        v6Packet[41] = (40000 and 0xFF).toByte()
        v6Packet[42] = 0
        v6Packet[43] = 53
        v6Packet[44] = (v6UdpLen ushr 8).toByte()
        v6Packet[45] = (v6UdpLen and 0xFF).toByte()
        dnsQuery.copyInto(v6Packet, 48)

        val parsedV6 = ps.salsa.tvlauncher.service.DnsPacketCodec.parseUdpDnsPacket(v6Packet, v6Packet.size)
        org.junit.Assert.assertNotNull(parsedV6)
        assertEquals(6, parsedV6!!.version)
        assertEquals(40000, parsedV6.srcPort)

        val builtV6 = ps.salsa.tvlauncher.service.DnsPacketCodec.buildUdpResponsePacket(parsedV6, dnsReply)
        org.junit.Assert.assertNotNull(builtV6)
        assertEquals(40 + 8 + dnsReply.size, builtV6!!.size)
        assertTrue(dstV6.contentEquals(builtV6.copyOfRange(8, 24)))
        assertTrue(srcV6.contentEquals(builtV6.copyOfRange(24, 40)))
        val udpCsV6 = ((builtV6[46].toInt() and 0xFF) shl 8) or (builtV6[47].toInt() and 0xFF)
        assertTrue(udpCsV6 != 0)
    }

    @Test
    fun `locale helper identifies rtl and sanitizes invisible marks for cairo font`() {
        assertTrue(LocaleHelper.isRtlLanguage("ar_rtl"))
        assertTrue(LocaleHelper.isRtlLanguage("fa"))
        assertTrue(LocaleHelper.isRtlLanguage("ur"))
        assertFalse(LocaleHelper.isRtlLanguage("en"))
        assertEquals("ar", LocaleHelper.getEffectiveLanguage("ar_rtl"))
        assertEquals("id", LocaleHelper.getEffectiveLanguage("in"))

        val dirty = "\u061Cالأحد\u202F2026\u200F"
        assertEquals("الأحد 2026", LocaleHelper.sanitizeForCairoFont(dirty))
    }

    @Test
    fun `extract youtube video id handles standard, short, embed, live, and raw ids`() {
        assertEquals("EG_g7BFaL5s", ps.salsa.tvlauncher.ui.home.extractYouTubeVideoId("https://www.youtube.com/watch?v=EG_g7BFaL5s&t=12s"))
        assertEquals("TtLeec_DR-Y", ps.salsa.tvlauncher.ui.home.extractYouTubeVideoId("https://youtu.be/TtLeec_DR-Y?si=abc"))
        assertEquals("8xXHeRnLwNQ", ps.salsa.tvlauncher.ui.home.extractYouTubeVideoId("https://www.youtube.com/embed/8xXHeRnLwNQ?autoplay=1"))
        assertEquals("EG_g7BFaL5s", ps.salsa.tvlauncher.ui.home.extractYouTubeVideoId("EG_g7BFaL5s"))
        assertEquals("EG_g7BFaL5s", ps.salsa.tvlauncher.ui.home.extractYouTubeVideoId(""))
    }

    @Test
    fun `broadcast text parser splits multi-line text and falls back to defaults`() {
        val parsed = ps.salsa.tvlauncher.ui.home.parseBroadcastLines(
            rawText = "  السطر الأول  \r\n\nالسطر الثاني\n   \nالسطر الثالث",
            fallbackDefaultText = "افتراضي 1\nافتراضي 2"
        )
        assertEquals(listOf("السطر الأول", "السطر الثاني", "السطر الثالث"), parsed)

        val fallback = ps.salsa.tvlauncher.ui.home.parseBroadcastLines(
            rawText = "   \n  ",
            fallbackDefaultText = "افتراضي 1\nافتراضي 2"
        )
        assertEquals(listOf("افتراضي 1", "افتراضي 2"), fallback)

        assertEquals("", ps.salsa.tvlauncher.ui.home.resolveAmbientMusicUrl("off", "content://audio/1"))
        assertEquals("content://audio/1", ps.salsa.tvlauncher.ui.home.resolveAmbientMusicUrl("custom_file", "content://audio/1"))
        val expectedTracks = listOf(
            "lofi_chill",
            "nature_rain",
            "ambient_space",
            "oriental_cafe",
            "bossa_lounge",
            "smooth_jazz",
            "ocean_waves",
            "classic_chill"
        )
        for (track in expectedTracks) {
            val resolved = ps.salsa.tvlauncher.ui.home.resolveAmbientMusicUrl(track, "")
            assertTrue("Track $track must resolve to HTTPS ($resolved)", resolved.startsWith("https://"))
            assertTrue("Track $track must not use blocked Pixabay CDN", !resolved.contains("pixabay.com"))
            assertTrue(
                "Track $track must have a fallback mirror",
                ps.salsa.tvlauncher.ui.home.SHARED_AMBIENT_MUSIC_FALLBACK_STREAMS[track].orEmpty().startsWith("https://")
            )
        }
        assertEquals("lofi_chill", ps.salsa.tvlauncher.ui.home.normalizeScreensaverMusicMode("studio_pulse"))
        assertEquals("classic_chill", ps.salsa.tvlauncher.ui.home.normalizeScreensaverMusicMode("warm_piano"))
        assertEquals("nature_rain", ps.salsa.tvlauncher.ui.home.normalizeScreensaverMusicMode("soft_rain"))
        assertEquals("ambient_space", ps.salsa.tvlauncher.ui.home.normalizeScreensaverMusicMode("night_horizon"))
        assertEquals("bossa_lounge", ps.salsa.tvlauncher.ui.home.normalizeScreensaverMusicMode("soft_chime"))
    }

    @Test
    fun `dashboard screensaver cycle gives news one minute and advances news section every football wrap`() {
        assertEquals(60_000L, ps.salsa.tvlauncher.ui.home.DashboardScreensaverSlide.NEWS.durationMs)
        assertEquals(10_000L, ps.salsa.tvlauncher.ui.home.DashboardScreensaverSlide.WEATHER.durationMs)
        assertEquals(10_000L, ps.salsa.tvlauncher.ui.home.DashboardScreensaverSlide.ECONOMIC.durationMs)
        assertEquals(10_000L, ps.salsa.tvlauncher.ui.home.DashboardScreensaverSlide.SPORTS.durationMs)

        ps.salsa.tvlauncher.ui.home.DashboardScreensaverCycleTracker.resetForTest()
        assertEquals(ps.salsa.tvlauncher.data.news.NewsSectionType.TOP_STORIES, ps.salsa.tvlauncher.ui.home.DashboardScreensaverCycleTracker.resolveNewsSectionForCycle(0))
        assertEquals(ps.salsa.tvlauncher.data.news.NewsSectionType.POLITICS, ps.salsa.tvlauncher.ui.home.DashboardScreensaverCycleTracker.resolveNewsSectionForCycle(ps.salsa.tvlauncher.ui.home.DashboardScreensaverCycleTracker.advanceNextNewsCycle()))
        assertEquals(ps.salsa.tvlauncher.data.news.NewsSectionType.ECONOMY, ps.salsa.tvlauncher.ui.home.DashboardScreensaverCycleTracker.resolveNewsSectionForCycle(ps.salsa.tvlauncher.ui.home.DashboardScreensaverCycleTracker.advanceNextNewsCycle()))
        assertEquals(ps.salsa.tvlauncher.data.news.NewsSectionType.TECHNOLOGY, ps.salsa.tvlauncher.ui.home.DashboardScreensaverCycleTracker.resolveNewsSectionForCycle(ps.salsa.tvlauncher.ui.home.DashboardScreensaverCycleTracker.advanceNextNewsCycle()))
        assertEquals(ps.salsa.tvlauncher.data.news.NewsSectionType.WORLD, ps.salsa.tvlauncher.ui.home.DashboardScreensaverCycleTracker.resolveNewsSectionForCycle(ps.salsa.tvlauncher.ui.home.DashboardScreensaverCycleTracker.advanceNextNewsCycle()))
        assertEquals(ps.salsa.tvlauncher.data.news.NewsSectionType.TOP_STORIES, ps.salsa.tvlauncher.ui.home.DashboardScreensaverCycleTracker.resolveNewsSectionForCycle(ps.salsa.tvlauncher.ui.home.DashboardScreensaverCycleTracker.advanceNextNewsCycle()))
        assertEquals(2, ps.salsa.tvlauncher.ui.home.DashboardScreensaverCycleTracker.resolveStoryOffsetForCycle(5))
        ps.salsa.tvlauncher.ui.home.DashboardScreensaverCycleTracker.resetForTest()
    }

    @Test
    fun `news repository provides dedicated source configs and distinct section feeds for all 21 supported languages`() {
        val effectiveLanguages = LocaleHelper.SUPPORTED_LANGUAGES
            .map { LocaleHelper.getEffectiveLanguage(it) }
            .distinct()
        assertEquals(21, effectiveLanguages.size)

        for (lang in effectiveLanguages) {
            val config = ps.salsa.tvlauncher.data.news.NewsRepository.getBestSourceConfigForLanguage(lang)
            assertEquals("Expected dedicated langCode for $lang", lang, config.langCode)
            assertEquals(5, config.sectionFeeds.size)

            val feedSets = ps.salsa.tvlauncher.data.news.NewsSectionType.entries.map { section ->
                val feeds = config.sectionFeeds[section].orEmpty()
                assertTrue("Expected non-empty feeds for $lang/$section", feeds.isNotEmpty())
                feeds.first()
            }
            // Every language must have distinct primary feeds across all 5 sections
            assertEquals("Expected 5 distinct primary section feeds for $lang", 5, feedSets.toSet().size)
        }
    }

    @Test
    fun `news repository deduplicates overlapping headlines across sections and keeps baseline sections distinct`() {
        val sharedHeadline = "Global Summit Reaches Historic Climate Agreement - Reuters"
        val uniqueHeadlineA = "Local Parliament Approves Annual Infrastructure Budget"
        val uniqueHeadlineB = "Stock Markets Surge Following Central Bank Guidance"
        val uniqueHeadlineC = "Next-Generation AI Chip Achieves Record Efficiency"
        val uniqueHeadlineD = "United Nations Launches Clean Water Initiative"

        fun makeItem(section: ps.salsa.tvlauncher.data.news.NewsSectionType, idx: Int, title: String) =
            ps.salsa.tvlauncher.data.news.NewsArticleItem(
                id = "${section.id}_live_$idx",
                section = section,
                categoryLabel = section.name,
                headline = title,
                summary = "Summary for $title",
                sourceName = "Test Source",
                timeAgo = "6 min ago",
                imageUrl = "https://example.com/img.jpg",
                visualTheme = "trading_floor"
            )

        val candidates = mapOf(
            ps.salsa.tvlauncher.data.news.NewsSectionType.TOP_STORIES to listOf(
                makeItem(ps.salsa.tvlauncher.data.news.NewsSectionType.TOP_STORIES, 0, sharedHeadline)
            ),
            ps.salsa.tvlauncher.data.news.NewsSectionType.POLITICS to listOf(
                makeItem(ps.salsa.tvlauncher.data.news.NewsSectionType.POLITICS, 0, sharedHeadline),
                makeItem(ps.salsa.tvlauncher.data.news.NewsSectionType.POLITICS, 1, uniqueHeadlineA)
            ),
            ps.salsa.tvlauncher.data.news.NewsSectionType.ECONOMY to listOf(
                makeItem(ps.salsa.tvlauncher.data.news.NewsSectionType.ECONOMY, 0, sharedHeadline),
                makeItem(ps.salsa.tvlauncher.data.news.NewsSectionType.ECONOMY, 1, uniqueHeadlineB)
            ),
            ps.salsa.tvlauncher.data.news.NewsSectionType.TECHNOLOGY to listOf(
                makeItem(ps.salsa.tvlauncher.data.news.NewsSectionType.TECHNOLOGY, 0, uniqueHeadlineC)
            ),
            ps.salsa.tvlauncher.data.news.NewsSectionType.WORLD to listOf(
                makeItem(ps.salsa.tvlauncher.data.news.NewsSectionType.WORLD, 0, sharedHeadline),
                makeItem(ps.salsa.tvlauncher.data.news.NewsSectionType.WORLD, 1, uniqueHeadlineD)
            )
        )

        val baseline = ps.salsa.tvlauncher.data.news.NewsRepository.buildBaselineState("en")
        val assigned = ps.salsa.tvlauncher.data.news.NewsRepository.assignDistinctSectionArticles(
            candidatesBySection = candidates,
            baselineBySection = baseline.articlesBySection,
            strings = ps.salsa.tvlauncher.data.news.NewsRepository.getLocalizedStrings("en"),
            effLang = "en"
        )

        val allAssignedHeadlines = assigned.values.flatten().map {
            ps.salsa.tvlauncher.data.news.NewsRepository.normalizeHeadlineKey(it.headline)
        }
        assertEquals("Headlines across all 5 sections must be unique", allAssignedHeadlines.size, allAssignedHeadlines.toSet().size)
        assertEquals(uniqueHeadlineA, assigned[ps.salsa.tvlauncher.data.news.NewsSectionType.POLITICS]?.firstOrNull()?.headline)
        assertEquals(uniqueHeadlineB, assigned[ps.salsa.tvlauncher.data.news.NewsSectionType.ECONOMY]?.firstOrNull()?.headline)
        assertEquals(uniqueHeadlineC, assigned[ps.salsa.tvlauncher.data.news.NewsSectionType.TECHNOLOGY]?.firstOrNull()?.headline)
        assertEquals(uniqueHeadlineD, assigned[ps.salsa.tvlauncher.data.news.NewsSectionType.WORLD]?.firstOrNull()?.headline)

        for (lang in listOf("ar", "en", "fr", "fa", "ur")) {
            val state = ps.salsa.tvlauncher.data.news.NewsRepository.buildBaselineState(lang)
            val headlines = state.articlesBySection.values.flatten().map { it.headline }
            assertEquals("Baseline for $lang must have 30 distinct articles across 5 sections", 30, headlines.toSet().size)
        }
    }

    @Test
    fun `news voice reader builds spoken text without publication date or duplicate headline`() {
        val storyWithDate = ps.salsa.tvlauncher.data.news.NewsArticleItem(
            id = "ar_top_1",
            section = ps.salsa.tvlauncher.data.news.NewsSectionType.TOP_STORIES,
            categoryLabel = "أهم الأخبار",
            headline = "إطلاق مبادرة اقتصادية جديدة لتعزيز الاستثمار",
            summary = "تتضمن المبادرة حزمة تسهيلات للقطاع الصناعي والتقني • منذ 15 دقيقة • 2026-11-23",
            sourceName = "الجزيرة",
            timeAgo = "منذ 6 دقائق",
            imageUrl = ""
        )
        val spoken = ps.salsa.tvlauncher.ui.news.buildSpokenNewsText(storyWithDate)
        assertTrue(spoken.contains("إطلاق مبادرة اقتصادية جديدة لتعزيز الاستثمار"))
        assertTrue(spoken.contains("تتضمن المبادرة حزمة تسهيلات للقطاع الصناعي والتقني"))
        assertFalse("Must not speak timeAgo", spoken.contains("منذ 6 دقائق"))
        assertFalse("Must not speak embedded relative time", spoken.contains("منذ 15 دقيقة"))
        assertFalse("Must not speak embedded ISO date", spoken.contains("2026-11-23"))

        val storyWithRedundantSummary = ps.salsa.tvlauncher.data.news.NewsArticleItem(
            id = "fr_top_1",
            section = ps.salsa.tvlauncher.data.news.NewsSectionType.WORLD,
            categoryLabel = "Monde",
            headline = "Accord historique sur le climat",
            summary = "Actualités en direct : Accord historique sur le climat.",
            sourceName = "France 24",
            timeAgo = "12 min ago",
            imageUrl = ""
        )
        val spokenFrench = ps.salsa.tvlauncher.ui.news.buildSpokenNewsText(storyWithRedundantSummary)
        assertEquals("Accord historique sur le climat", spokenFrench)

        val effectiveLanguages = LocaleHelper.SUPPORTED_LANGUAGES
            .map { LocaleHelper.getEffectiveLanguage(it) }
            .distinct()
        for (lang in effectiveLanguages) {
            val strings = ps.salsa.tvlauncher.data.news.NewsRepository.getLocalizedStrings(lang)
            assertTrue("voiceOnLabel missing for $lang", strings.voiceOnLabel.isNotBlank())
            assertTrue("voiceOffLabel missing for $lang", strings.voiceOffLabel.isNotBlank())
            assertTrue("voiceSpeakingLabel missing for $lang", strings.voiceSpeakingLabel.isNotBlank())
        }
    }

    @Test
    fun `news cycle holds before switching screens until all six stories finish speaking when voice is enabled`() {
        assertEquals(6, ps.salsa.tvlauncher.ui.home.NEWS_VOICE_CYCLE_STORY_TARGET)

        assertTrue(
            ps.salsa.tvlauncher.ui.home.shouldWaitForNewsVoiceCycle(
                isCycleMode = true,
                activeSlide = ps.salsa.tvlauncher.ui.home.DashboardScreensaverSlide.NEWS,
                isVoiceEnabled = true,
                cycleStoriesCompleted = false
            )
        )
        assertFalse(
            ps.salsa.tvlauncher.ui.home.shouldWaitForNewsVoiceCycle(
                isCycleMode = true,
                activeSlide = ps.salsa.tvlauncher.ui.home.DashboardScreensaverSlide.NEWS,
                isVoiceEnabled = true,
                cycleStoriesCompleted = true
            )
        )
        assertFalse(
            ps.salsa.tvlauncher.ui.home.shouldWaitForNewsVoiceCycle(
                isCycleMode = true,
                activeSlide = ps.salsa.tvlauncher.ui.home.DashboardScreensaverSlide.NEWS,
                isVoiceEnabled = false,
                cycleStoriesCompleted = false
            )
        )
        assertFalse(
            ps.salsa.tvlauncher.ui.home.shouldWaitForNewsVoiceCycle(
                isCycleMode = true,
                activeSlide = ps.salsa.tvlauncher.ui.home.DashboardScreensaverSlide.WEATHER,
                isVoiceEnabled = true,
                cycleStoriesCompleted = false
            )
        )
    }

    @Test
    fun `dashboard ambient sound engine renders silence when off and soft bounded waveforms for all built-in presets`() {
        val buf = ShortArray(4096)

        val offState = ps.salsa.tvlauncher.ui.home.DashboardAmbientSoundEngine.SynthState()
        ps.salsa.tvlauncher.ui.home.DashboardAmbientSoundEngine.renderBlock(
            mode = ps.salsa.tvlauncher.ui.home.DashboardAmbientSoundPresets.OFF,
            targetAmplitude = 0.25f,
            output = buf,
            state = offState
        )
        assertTrue("OFF mode must render pure silence", buf.all { it.toInt() == 0 })

        for (mode in ps.salsa.tvlauncher.ui.home.DashboardAmbientSoundPresets.BUILT_IN_MODES) {
            val state = ps.salsa.tvlauncher.ui.home.DashboardAmbientSoundEngine.SynthState()
            ps.salsa.tvlauncher.ui.home.DashboardAmbientSoundEngine.renderBlock(
                mode = mode,
                targetAmplitude = 0.25f,
                output = buf,
                state = state
            )
            // Advance a second block past initial fade-in ramp
            ps.salsa.tvlauncher.ui.home.DashboardAmbientSoundEngine.renderBlock(
                mode = mode,
                targetAmplitude = 0.25f,
                output = buf,
                state = state
            )
            val peak = buf.maxOf { kotlin.math.abs(it.toInt()) }
            assertTrue("Preset $mode must produce audible PCM samples (peak=$peak)", peak > 50)
            assertTrue("Preset $mode must remain soft without clipping (peak=$peak)", peak < Short.MAX_VALUE)

            // Jump forward to 60 seconds and verify long-term stability (zero clipping / drift)
            state.sampleIndex = ps.salsa.tvlauncher.ui.home.DashboardAmbientSoundEngine.SAMPLE_RATE.toLong() * 60L
            ps.salsa.tvlauncher.ui.home.DashboardAmbientSoundEngine.renderBlock(
                mode = mode,
                targetAmplitude = 0.25f,
                output = buf,
                state = state
            )
            val latePeak = buf.maxOf { kotlin.math.abs(it.toInt()) }
            assertTrue("Preset $mode must stay audible at 60s (peak=$latePeak)", latePeak > 50)
            assertTrue("Preset $mode must stay bounded at 60s (peak=$latePeak)", latePeak < Short.MAX_VALUE)
        }
    }

    @Test
    fun `broadcast text themes provide twelve distinct motions layouts frames and clean fallback`() {
        val themeIds = listOf(
            ps.salsa.tvlauncher.ui.home.BroadcastThemeIds.STUDIO_CLASSIC,
            ps.salsa.tvlauncher.ui.home.BroadcastThemeIds.BREAKING_NEWS,
            ps.salsa.tvlauncher.ui.home.BroadcastThemeIds.ROYAL_CINEMA,
            ps.salsa.tvlauncher.ui.home.BroadcastThemeIds.NEON_CYBER,
            ps.salsa.tvlauncher.ui.home.BroadcastThemeIds.EMERALD_SPORT,
            ps.salsa.tvlauncher.ui.home.BroadcastThemeIds.MINIMAL_ZEN,
            ps.salsa.tvlauncher.ui.home.BroadcastThemeIds.AURORA_WAVE,
            ps.salsa.tvlauncher.ui.home.BroadcastThemeIds.SYNTHWAVE_RETRO,
            ps.salsa.tvlauncher.ui.home.BroadcastThemeIds.COSMIC_ORBIT,
            ps.salsa.tvlauncher.ui.home.BroadcastThemeIds.GOLD_ARABESQUE,
            ps.salsa.tvlauncher.ui.home.BroadcastThemeIds.VINYL_EQUALIZER,
            ps.salsa.tvlauncher.ui.home.BroadcastThemeIds.PRISM_HOLOGRAM
        )
        val specs = themeIds.map { ps.salsa.tvlauncher.ui.home.resolveBroadcastThemeSpec(it) }
        assertEquals(12, specs.map { it.id }.toSet().size)
        assertEquals(12, specs.map { it.secondaryColor }.toSet().size)
        assertEquals(12, specs.map { it.motionStyle }.toSet().size)
        assertEquals(12, specs.map { it.layoutMode }.toSet().size)
        assertEquals(12, specs.map { it.frameStyle }.toSet().size)
        assertEquals(12, specs.map { it.backdropPalette.baseTop }.toSet().size)
        assertEquals(12, specs.map { it.backdropPalette.shiftTop }.toSet().size)
        assertEquals(12, specs.map { it.backdropPalette.shadowColorContrast }.toSet().size)
        assertTrue(specs.all { it.backdropPalette.shadowColorPrimary != it.backdropPalette.shadowColorContrast })
        assertTrue(specs.first { it.id == ps.salsa.tvlauncher.ui.home.BroadcastThemeIds.NEON_CYBER }.showCyberGrid)
        assertFalse(specs.first { it.id == ps.salsa.tvlauncher.ui.home.BroadcastThemeIds.STUDIO_CLASSIC }.showCyberGrid)
        assertEquals(
            ps.salsa.tvlauncher.ui.home.BroadcastThemeIds.STUDIO_CLASSIC,
            ps.salsa.tvlauncher.ui.home.resolveBroadcastThemeSpec("unknown_theme").id
        )
    }

    @Test
    fun `broadcast voice wait and typewriter codepoint helpers behave cleanly`() {
        assertTrue(ps.salsa.tvlauncher.ui.home.shouldWaitForBroadcastLineSpeech(isVoiceEnabled = true, speechCompleted = false))
        assertFalse(ps.salsa.tvlauncher.ui.home.shouldWaitForBroadcastLineSpeech(isVoiceEnabled = true, speechCompleted = true))
        assertFalse(ps.salsa.tvlauncher.ui.home.shouldWaitForBroadcastLineSpeech(isVoiceEnabled = false, speechCompleted = false))

        assertEquals(
            "broadcast_2_${"أهلاً بكم".hashCode()}",
            ps.salsa.tvlauncher.ui.home.buildBroadcastSpeechKey(2, "أهلاً بكم")
        )

        val arabicWithEmoji = "مرحبا 🎬 بكم"
        assertEquals("", ps.salsa.tvlauncher.ui.home.takeBroadcastCodePoints(arabicWithEmoji, 0f))
        assertEquals(arabicWithEmoji, ps.salsa.tvlauncher.ui.home.takeBroadcastCodePoints(arabicWithEmoji, 1f))
        val half = ps.salsa.tvlauncher.ui.home.takeBroadcastCodePoints(arabicWithEmoji, 0.6f)
        assertTrue(half.isNotEmpty() && half.length < arabicWithEmoji.length)
        // Ensure no dangling high surrogate
        assertFalse(Character.isHighSurrogate(half.last()))
    }

    @Test
    fun `remote select and menu key helpers recognize tv dpad and menu buttons`() {
        assertTrue(ps.salsa.tvlauncher.ui.common.isRemoteSelectKey(android.view.KeyEvent.KEYCODE_DPAD_CENTER))
        assertTrue(ps.salsa.tvlauncher.ui.common.isRemoteSelectKey(android.view.KeyEvent.KEYCODE_ENTER))
        assertTrue(ps.salsa.tvlauncher.ui.common.isRemoteSelectKey(android.view.KeyEvent.KEYCODE_NUMPAD_ENTER))
        assertTrue(ps.salsa.tvlauncher.ui.common.isRemoteSelectKey(android.view.KeyEvent.KEYCODE_BUTTON_A))
        assertFalse(ps.salsa.tvlauncher.ui.common.isRemoteSelectKey(android.view.KeyEvent.KEYCODE_DPAD_LEFT))

        assertTrue(ps.salsa.tvlauncher.ui.common.isRemoteMenuKey(android.view.KeyEvent.KEYCODE_MENU))
        assertTrue(ps.salsa.tvlauncher.ui.common.isRemoteMenuKey(android.view.KeyEvent.KEYCODE_SETTINGS))
        assertFalse(ps.salsa.tvlauncher.ui.common.isRemoteMenuKey(android.view.KeyEvent.KEYCODE_DPAD_CENTER))
    }

    @Test
    fun `virtual mouse reaches exact top bottom left and right borders before scrolling`() {
        val width = 1920f
        val height = 1080f
        val step = 50f

        // Moving UP from inside top 120px must still move cursor all the way to 0f (top border)
        val upIntoTopBar = ps.salsa.tvlauncher.ui.common.stepVirtualMouse(
            currentX = 960f,
            currentY = 90f,
            viewportWidth = width,
            viewportHeight = height,
            direction = ps.salsa.tvlauncher.ui.common.VirtualMouseDirection.UP,
            stepPx = step,
            scrollStepPx = 220,
            canScrollInDirection = true
        )
        assertEquals(40f, upIntoTopBar.nextY, 0.01f)
        assertEquals(0, upIntoTopBar.scrollDy)

        val upToExactTop = ps.salsa.tvlauncher.ui.common.stepVirtualMouse(
            currentX = 960f,
            currentY = upIntoTopBar.nextY,
            viewportWidth = width,
            viewportHeight = height,
            direction = ps.salsa.tvlauncher.ui.common.VirtualMouseDirection.UP,
            stepPx = step,
            scrollStepPx = 220,
            canScrollInDirection = true
        )
        assertEquals(0f, upToExactTop.nextY, 0.01f)
        assertEquals(0, upToExactTop.scrollDy)

        // Pressing UP once already at 0f scrolls upward cleanly
        val scrollUpAtTop = ps.salsa.tvlauncher.ui.common.stepVirtualMouse(
            currentX = 960f,
            currentY = 0f,
            viewportWidth = width,
            viewportHeight = height,
            direction = ps.salsa.tvlauncher.ui.common.VirtualMouseDirection.UP,
            stepPx = step,
            scrollStepPx = 220,
            canScrollInDirection = true
        )
        assertEquals(0f, scrollUpAtTop.nextY, 0.01f)
        assertEquals(-220, scrollUpAtTop.scrollDy)
        assertFalse(scrollUpAtTop.reachedEdgeBeyondLimit)

        // Moving DOWN from inside bottom 140px must reach height - 2f (exact bottom edge)
        val downToEdge = ps.salsa.tvlauncher.ui.common.stepVirtualMouse(
            currentX = 960f,
            currentY = height - 40f,
            viewportWidth = width,
            viewportHeight = height,
            direction = ps.salsa.tvlauncher.ui.common.VirtualMouseDirection.DOWN,
            stepPx = step,
            scrollStepPx = 220,
            canScrollInDirection = false
        )
        assertEquals(height - 2f, downToEdge.nextY, 0.01f)
        assertEquals(0, downToEdge.scrollDy)

        // Left & Right borders reach 0f and width - 2f
        val leftToEdge = ps.salsa.tvlauncher.ui.common.stepVirtualMouse(
            currentX = 8f,
            currentY = 500f,
            viewportWidth = width,
            viewportHeight = height,
            direction = ps.salsa.tvlauncher.ui.common.VirtualMouseDirection.LEFT,
            stepPx = step,
            scrollStepPx = 220,
            canScrollInDirection = false
        )
        assertEquals(0f, leftToEdge.nextX, 0.01f)

        val rightToEdge = ps.salsa.tvlauncher.ui.common.stepVirtualMouse(
            currentX = width - 8f,
            currentY = 500f,
            viewportWidth = width,
            viewportHeight = height,
            direction = ps.salsa.tvlauncher.ui.common.VirtualMouseDirection.RIGHT,
            stepPx = step,
            scrollStepPx = 220,
            canScrollInDirection = false
        )
        assertEquals(width - 2f, rightToEdge.nextX, 0.01f)
    }

    @Test
    fun `user profile defaults to empty pin without hardcoded 1234 and supports profile entry lock`() {
        val defaultMain = ps.salsa.tvlauncher.data.model.UserProfile(
            id = LauncherPreferences.DEFAULT_PROFILE_ID,
            name = "Main"
        )
        assertEquals("", defaultMain.pin)
        assertFalse(defaultMain.requirePinEntryOnSwitch)

        val lockedProfile = defaultMain.copy(
            id = "u_family",
            name = "Family",
            pin = "7531",
            requirePinEntryOnSwitch = true
        )
        assertEquals("7531", lockedProfile.pin)
        assertTrue(lockedProfile.requirePinEntryOnSwitch)
    }

    @Test
    fun `iptv preset playlists place arabic playlist first and exclude israel playlist`() {
        val presets = ps.salsa.tvlauncher.data.IptvRepository.PRESET_PLAYLISTS
        assertTrue(presets.isNotEmpty())
        assertEquals("Arabic", presets.first().name)
        assertEquals("https://iptv-org.github.io/iptv/languages/ara.m3u", presets.first().url)
        assertFalse(presets.any { it.name.equals("Israel", ignoreCase = true) })
        assertFalse(presets.any { it.url.contains("/il.m3u", ignoreCase = true) })
    }

    @Test
    fun `kids mode double tap guard requires two taps on same action within two seconds`() {
        assertEquals(2000L, ps.salsa.tvlauncher.util.KidsModeDoubleTapGuard.DOUBLE_TAP_WINDOW_MS)
        assertEquals(2000L, ps.salsa.tvlauncher.util.KidsModeDoubleTapGuard.HINT_DURATION_MS)

        // First tap never proceeds and records action + timestamp
        val firstTap = ps.salsa.tvlauncher.util.KidsModeDoubleTapGuard.evaluateTap(
            actionKey = "kids_profiles",
            lastActionKey = "",
            lastTapTimestampMs = 0L,
            nowMs = 10_000L
        )
        assertFalse(firstTap.shouldProceed)
        assertEquals("kids_profiles", firstTap.lastActionKey)
        assertEquals(10_000L, firstTap.lastTapTimestampMs)

        // Tapping a different action within window resets instead of unlocking
        val wrongTarget = ps.salsa.tvlauncher.util.KidsModeDoubleTapGuard.evaluateTap(
            actionKey = "kids_iptv",
            lastActionKey = firstTap.lastActionKey,
            lastTapTimestampMs = firstTap.lastTapTimestampMs,
            nowMs = 10_800L
        )
        assertFalse(wrongTarget.shouldProceed)
        assertEquals("kids_iptv", wrongTarget.lastActionKey)

        // Second tap on same action within 2000ms proceeds and resets state
        val secondTapWithinWindow = ps.salsa.tvlauncher.util.KidsModeDoubleTapGuard.evaluateTap(
            actionKey = "kids_iptv",
            lastActionKey = wrongTarget.lastActionKey,
            lastTapTimestampMs = wrongTarget.lastTapTimestampMs,
            nowMs = 12_500L
        )
        assertTrue(secondTapWithinWindow.shouldProceed)
        assertEquals("", secondTapWithinWindow.lastActionKey)
        assertEquals(0L, secondTapWithinWindow.lastTapTimestampMs)

        // Expired tap (>2000ms) requires starting again
        val expiredTap = ps.salsa.tvlauncher.util.KidsModeDoubleTapGuard.evaluateTap(
            actionKey = "kids_settings",
            lastActionKey = "kids_settings",
            lastTapTimestampMs = 10_000L,
            nowMs = 12_100L
        )
        assertFalse(expiredTap.shouldProceed)
        assertEquals(12_100L, expiredTap.lastTapTimestampMs)
    }

    @Test
    fun `file permission helper resolves runtime permissions accurately per android api level`() {
        val api28 = ps.salsa.tvlauncher.util.FilePermissionHelper.requiredStoragePermissions(28).toList()
        assertEquals(
            listOf(
                android.Manifest.permission.READ_EXTERNAL_STORAGE,
                android.Manifest.permission.WRITE_EXTERNAL_STORAGE
            ),
            api28
        )

        val api30 = ps.salsa.tvlauncher.util.FilePermissionHelper.requiredStoragePermissions(30).toList()
        assertEquals(listOf(android.Manifest.permission.READ_EXTERNAL_STORAGE), api30)

        val api33 = ps.salsa.tvlauncher.util.FilePermissionHelper.requiredStoragePermissions(33).toList()
        assertEquals(
            listOf(
                android.Manifest.permission.READ_MEDIA_IMAGES,
                android.Manifest.permission.READ_MEDIA_VIDEO,
                android.Manifest.permission.READ_MEDIA_AUDIO
            ),
            api33
        )
    }

    @Test
    fun `online wallpapers kids themes preset videos and aurora palettes contain zero duplicates`() {
        val generalWallpapers = ps.salsa.tvlauncher.ui.settings.onlineWallpaperCategories.flatMap { it.wallpapers }
        val kidsWallpapers = ps.salsa.tvlauncher.ui.home.KidsThemeId.entries.flatMap { theme ->
            ps.salsa.tvlauncher.ui.settings.kidsThemeSuggestedWallpapers(theme)
        }
        val allWallpapers = generalWallpapers + kidsWallpapers

        assertTrue(generalWallpapers.isNotEmpty())
        assertTrue(kidsWallpapers.isNotEmpty())
        assertEquals(
            "Every wallpaper id must be unique across general and kids themes",
            allWallpapers.size,
            allWallpapers.map { it.id }.toSet().size
        )
        assertEquals(
            "Every wallpaper photoId must be unique across general and kids themes",
            allWallpapers.size,
            allWallpapers.map { it.photoId }.toSet().size
        )
        assertEquals(
            "Every wallpaper thumbnailUrl must be unique across general and kids themes",
            allWallpapers.size,
            allWallpapers.map { it.thumbnailUrl }.toSet().size
        )
        assertEquals(
            "Every wallpaper fullUrl must be unique across general and kids themes",
            allWallpapers.size,
            allWallpapers.map { it.fullUrl }.toSet().size
        )

        val videoPresets = ps.salsa.tvlauncher.ui.home.screensaverPresetVideos
        assertEquals(videoPresets.size, videoPresets.map { it.id }.toSet().size)

        val auroraPalettes = ps.salsa.tvlauncher.ui.common.DYNAMIC_AURORA_PALETTES
        assertEquals(auroraPalettes.size, auroraPalettes.map { it.id }.toSet().size)
    }

    @Test
    fun `iptv parser strips utf8 bom, preserves commas in channel names, supports extgrp and ignores extvlcopt and empty lines`() {
        val m3u = "\uFEFF" + """
            #EXTM3U url-tvg="https://example.com/epg.xml"

            #EXTINF:-1 tvg-id="c1" group-title="Sports, Live" tvg-name="Fox, HD",Channel One, HD

            #EXTVLCOPT:http-user-agent=CustomAgent/1.0
            https://stream.example.com/one.m3u8

            #EXTINF:-1 tvg-id="c2",News, Live & Breaking
            #EXTGRP:Documentaries

            #EXTVLCOPT:http-referrer=https://example.com
            https://stream.example.com/two.m3u8

            #EXTINF:-1,No Group Channel
            https://stream.example.com/three.m3u8

            #EXTINF:-1 group-title="Movies",Explicit Group Wins
            #EXTGRP:IgnoredGroup
            https://stream.example.com/four.m3u8
        """.trimIndent()

        val channels = ps.salsa.tvlauncher.data.IptvParser.parseFromContent(m3u)
        assertEquals(4, channels.size)

        // Comma inside quoted attributes is ignored, comma in channel name is preserved
        assertEquals("Channel One, HD", channels[0].name)
        assertEquals("Sports, Live", channels[0].groupTitle)
        assertEquals("https://stream.example.com/one.m3u8", channels[0].streamUrl)

        // #EXTGRP supplies group when group-title is missing, across empty lines and #EXTVLCOPT
        assertEquals("News, Live & Breaking", channels[1].name)
        assertEquals("Documentaries", channels[1].groupTitle)
        assertEquals("https://stream.example.com/two.m3u8", channels[1].streamUrl)

        // Missing group-title and no #EXTGRP falls back to General
        assertEquals("No Group Channel", channels[2].name)
        assertEquals("General", channels[2].groupTitle)
        assertEquals("https://stream.example.com/three.m3u8", channels[2].streamUrl)

        // Explicit non-blank group-title is preserved even if #EXTGRP appears
        assertEquals("Explicit Group Wins", channels[3].name)
        assertEquals("Movies", channels[3].groupTitle)
        assertEquals("https://stream.example.com/four.m3u8", channels[3].streamUrl)
    }

    @Test
    fun `iptv parser follows relative redirects manually and throws IOException on non-2xx or excessive redirects`(): Unit = kotlinx.coroutines.runBlocking {
        val server = com.sun.net.httpserver.HttpServer.create(java.net.InetSocketAddress("127.0.0.1", 0), 0)
        try {
            server.createContext("/start") { exchange ->
                exchange.responseHeaders.add("Location", "/nested/hop2")
                exchange.sendResponseHeaders(302, -1)
                exchange.close()
            }
            server.createContext("/nested/hop2") { exchange ->
                exchange.responseHeaders.add("Location", "../final.m3u")
                exchange.sendResponseHeaders(307, -1)
                exchange.close()
            }
            server.createContext("/final.m3u") { exchange ->
                val body = ("\uFEFF#EXTM3U url-tvg=\"https://epg.example.com/guide.xml\"\n" +
                    "#EXTINF:-1,Redirected, Channel\nhttps://stream.example.com/final.m3u8\n").toByteArray(Charsets.UTF_8)
                exchange.sendResponseHeaders(200, body.size.toLong())
                exchange.responseBody.use { it.write(body) }
            }
            server.createContext("/loop") { exchange ->
                exchange.responseHeaders.add("Location", "/loop")
                exchange.sendResponseHeaders(302, -1)
                exchange.close()
            }
            server.createContext("/bad-redirect") { exchange ->
                exchange.sendResponseHeaders(302, -1)
                exchange.close()
            }
            server.createContext("/missing") { exchange ->
                val body = "Not Found".toByteArray(Charsets.UTF_8)
                exchange.sendResponseHeaders(404, body.size.toLong())
                exchange.responseBody.use { it.write(body) }
            }
            server.start()

            val base = "http://127.0.0.1:${server.address.port}"

            // Relative redirects follow cleanly and preserve BOM + comma in title
            val okResult = ps.salsa.tvlauncher.data.IptvParser.parsePlaylistFromUrl("$base/start")
            assertEquals("https://epg.example.com/guide.xml", okResult.epgUrl)
            assertEquals(1, okResult.channels.size)
            assertEquals("Redirected, Channel", okResult.channels[0].name)

            // Non-2xx status throws PlaylistHttpException (subclass of IOException)
            var httpThrown: ps.salsa.tvlauncher.data.PlaylistHttpException? = null
            try {
                ps.salsa.tvlauncher.data.IptvParser.parsePlaylistFromUrl("$base/missing")
            } catch (e: ps.salsa.tvlauncher.data.PlaylistHttpException) {
                httpThrown = e
            }
            assertEquals(404, httpThrown?.statusCode)

            // >5 redirects throws PlaylistRedirectException (TOO_MANY_REDIRECTS)
            var loopThrown: ps.salsa.tvlauncher.data.PlaylistRedirectException? = null
            try {
                ps.salsa.tvlauncher.data.IptvParser.parsePlaylistFromUrl("$base/loop")
            } catch (e: ps.salsa.tvlauncher.data.PlaylistRedirectException) {
                loopThrown = e
            }
            assertEquals(
                ps.salsa.tvlauncher.data.RedirectFailureReason.TOO_MANY_REDIRECTS,
                loopThrown?.reason
            )

            // Missing Location header throws PlaylistRedirectException (MISSING_LOCATION)
            var missingLocThrown: ps.salsa.tvlauncher.data.PlaylistRedirectException? = null
            try {
                ps.salsa.tvlauncher.data.IptvParser.parsePlaylistFromUrl("$base/bad-redirect")
            } catch (e: ps.salsa.tvlauncher.data.PlaylistRedirectException) {
                missingLocThrown = e
            }
            assertEquals(
                ps.salsa.tvlauncher.data.RedirectFailureReason.MISSING_LOCATION,
                missingLocThrown?.reason
            )
        } finally {
            server.stop(0)
        }
        Unit
    }

    @Test
    fun resolveIptvBufferProfile_mapsAllStabilityModes() {
        val fast = ps.salsa.tvlauncher.ui.iptv.resolveIptvBufferProfile("fast_zapping")
        assertEquals(3_000, fast.minBufferMs)
        assertEquals(10_000, fast.maxBufferMs)
        assertEquals(600, fast.bufferForPlaybackMs)

        val balanced = ps.salsa.tvlauncher.ui.iptv.resolveIptvBufferProfile("balanced")
        assertEquals(6_000, balanced.minBufferMs)
        assertEquals(18_000, balanced.maxBufferMs)

        val high = ps.salsa.tvlauncher.ui.iptv.resolveIptvBufferProfile("high_buffer")
        assertEquals(12_000, high.minBufferMs)
        assertEquals(35_000, high.maxBufferMs)

        val ultra = ps.salsa.tvlauncher.ui.iptv.resolveIptvBufferProfile("ultra_stable")
        assertEquals(20_000, ultra.minBufferMs)
        assertEquals(55_000, ultra.maxBufferMs)

        val fallback = ps.salsa.tvlauncher.ui.iptv.resolveIptvBufferProfile("unknown_mode")
        assertEquals(balanced, fallback)
    }

    @Test
    fun localeHelper_bidiIsolate_wrapsNonEmptyStrings() {
        assertEquals("", LocaleHelper.bidiIsolate(""))
        assertEquals("   ", LocaleHelper.bidiIsolate("   "))
        assertEquals("\u2068https://example.com/list.m3u\u2069", LocaleHelper.bidiIsolate("https://example.com/list.m3u"))
        assertEquals("\u2068/storage/emulated/0/Download\u2069", LocaleHelper.bidiIsolate("/storage/emulated/0/Download"))
    }

    @Test
    fun iptvParser_splitsMultiGroupsAndDeduplicatesCaseInsensitively() {
        val tokens = ps.salsa.tvlauncher.data.IptvParser.parseGroupTokens(" Sports ; news ; SPORTS ;  ; Arabic ")
        assertEquals(listOf("Sports", "news", "Arabic"), tokens)
        assertEquals("Sports; news; Arabic", ps.salsa.tvlauncher.data.IptvParser.normalizeGroupTitle(" Sports ; news ; SPORTS ; Arabic "))

        val uniqueCategories = ps.salsa.tvlauncher.data.IptvParser.extractUniqueCategories(
            listOf("Sports;Movies", "sports ; News", "movies")
        )
        assertEquals(listOf("Movies", "News", "Sports"), uniqueCategories)

        assertTrue(ps.salsa.tvlauncher.data.IptvParser.channelMatchesCategory("Sports; Arabic", "arabic"))
        assertFalse(ps.salsa.tvlauncher.data.IptvParser.channelMatchesCategory("Sports; Arabic", "Movies"))
    }

    @Test
    fun iptvChannelHelpers_extractQualityBadgesAndMonograms() {
        assertEquals("4K", ps.salsa.tvlauncher.ui.iptv.extractChannelQualityBadge("beIN Sports 4K UHD"))
        assertEquals("FHD", ps.salsa.tvlauncher.ui.iptv.extractChannelQualityBadge("Al Jazeera [1080p]"))
        assertEquals("HD", ps.salsa.tvlauncher.ui.iptv.extractChannelQualityBadge("MBC 1 HD"))
        assertEquals("SD", ps.salsa.tvlauncher.ui.iptv.extractChannelQualityBadge("Channel SD", "Movies"))
        assertEquals(null, ps.salsa.tvlauncher.ui.iptv.extractChannelQualityBadge("HGTV Home"))
        assertEquals(null, ps.salsa.tvlauncher.ui.iptv.extractChannelQualityBadge("HBO Cinema"))

        assertEquals("AJ", ps.salsa.tvlauncher.ui.iptv.extractChannelMonogram("[HD] Al Jazeera"))
        assertEquals("BB", ps.salsa.tvlauncher.ui.iptv.extractChannelMonogram("BBC"))
        assertEquals("TV", ps.salsa.tvlauncher.ui.iptv.extractChannelMonogram("1234"))
    }

    @Test
    fun appDisplayLocalization_translatesDownloaderAndYouTubeAcrossAll21Languages() {
        val localization = ps.salsa.tvlauncher.util.AppDisplayLocalization
        val effectiveLanguages = LocaleHelper.SUPPORTED_LANGUAGES
            .map { LocaleHelper.getEffectiveLanguage(it) }
            .distinct()
        assertEquals(21, effectiveLanguages.size)

        for (lang in effectiveLanguages) {
            assertTrue("Downloader label blank for $lang", localization.downloaderLabel(lang).isNotBlank())
            assertTrue("YouTube label blank for $lang", localization.youtubeLabel(lang).isNotBlank())
            assertTrue("TechnoBaldy label blank for $lang", localization.technoBaldyLabel(lang).isNotBlank())
            assertTrue("Salsa Store label blank for $lang", localization.salsaStoreLabel(lang).isNotBlank())
            assertTrue("Facebook label blank for $lang", localization.facebookLabel(lang).isNotBlank())
            assertTrue("Google label blank for $lang", localization.googleLabel(lang).isNotBlank())
        }

        assertEquals("Downloader", localization.downloaderLabel("en"))
        assertEquals("داونلودر", localization.downloaderLabel("ar_rtl"))
        assertEquals("Téléchargeur", localization.downloaderLabel("fr"))
        assertEquals("Descargador", localization.downloaderLabel("es"))
        assertEquals("Загрузчик", localization.downloaderLabel("ru"))

        assertEquals("YouTube", localization.youtubeLabel("en"))
        assertEquals("يوتيوب", localization.youtubeLabel("ar"))
        assertEquals("ユーチューブ", localization.youtubeLabel("ja"))
        assertEquals("유튜브", localization.youtubeLabel("ko"))
        assertEquals("Ютуб", localization.youtubeLabel("ru"))

        assertEquals("TechnoBaldy", localization.technoBaldyLabel("en"))
        assertEquals("تكنوبالدي", localization.technoBaldyLabel("ar"))
        assertEquals("تکنوبالدی", localization.technoBaldyLabel("fa"))
        assertEquals("ТехноБалди", localization.technoBaldyLabel("ru"))
        assertEquals("テクノバルディ", localization.technoBaldyLabel("ja"))
        assertEquals("متجر صلصة", localization.salsaStoreLabel("ar"))
        assertEquals("فيسبوك", localization.facebookLabel("ar"))
        assertEquals("جوجل", localization.googleLabel("ar"))

        assertEquals("داونلودر", localization.resolveLocalizedAppLabel(localization.PKG_DOWNLOADER, "Mini Downloader", "ar"))
        assertEquals("Downloader", localization.resolveLocalizedAppLabel(localization.PKG_DOWNLOADER, "Mini Downloader", "en"))
        assertEquals("تكنوبالدي", localization.resolveLocalizedBookmarkTitle(localization.BOOKMARK_ID_TECHNOBALDY, "TechnoBaldy", "ar"))
        assertEquals("يوتيوب", localization.resolveLocalizedBookmarkTitle(localization.BOOKMARK_ID_YOUTUBE, "YouTube", "ar"))
        assertEquals("YouTube", localization.resolveLocalizedBookmarkTitle(localization.BOOKMARK_ID_YOUTUBE, "يوتيوب", "en"))
    }

    @Test
    fun smartSearchMatcher_supportsMultilingualNamesTyposSimilarWordsAndVoiceCommands() {
        val matcher = ps.salsa.tvlauncher.util.SmartSearchMatcher
        val youtubeApp = ps.salsa.tvlauncher.data.model.AppItem(
            packageName = ps.salsa.tvlauncher.util.AppDisplayLocalization.PKG_YOUTUBE_BOOKMARK,
            activityName = "https://www.youtube.com/tv",
            label = "YouTube"
        )
        val downloaderApp = ps.salsa.tvlauncher.data.model.AppItem(
            packageName = ps.salsa.tvlauncher.util.AppDisplayLocalization.PKG_DOWNLOADER,
            activityName = "DownloaderScreen",
            label = "Downloader"
        )
        val technoBaldyApp = ps.salsa.tvlauncher.data.model.AppItem(
            packageName = ps.salsa.tvlauncher.util.AppDisplayLocalization.PKG_TECHNOBALDY_BOOKMARK,
            activityName = "https://www.technobaldy.com/",
            label = "TechnoBaldy"
        )
        val salsaStoreApp = ps.salsa.tvlauncher.data.model.AppItem(
            packageName = ps.salsa.tvlauncher.util.AppDisplayLocalization.PKG_SALSA_STORE,
            activityName = "SalsaStoreScreen",
            label = "Salsa Store"
        )
        val beinChannel = ps.salsa.tvlauncher.data.model.IptvChannel(
            id = 1L,
            playlistId = 1L,
            name = "beIN Sports HD 1",
            groupTitle = "Sports",
            streamUrl = "https://example.com/bein.m3u8"
        )
        val jazeeraChannel = ps.salsa.tvlauncher.data.model.IptvChannel(
            id = 2L,
            playlistId = 1L,
            name = "الجزيرة الوثائقية",
            groupTitle = "Documentary",
            streamUrl = "https://example.com/jazeera.m3u8"
        )
        val dramaChannel = ps.salsa.tvlauncher.data.model.IptvChannel(
            id = 3L,
            playlistId = 1L,
            name = "MBC Drama",
            groupTitle = "Drama",
            streamUrl = "https://example.com/drama.m3u8"
        )

        // Cross-language lookup
        assertTrue(matcher.scoreAppMatch(youtubeApp, "يوتيوب") > 0)
        assertTrue(matcher.scoreAppMatch(youtubeApp, "ユーチューブ") > 0)
        assertTrue(matcher.scoreAppMatch(downloaderApp, "داونلودر") > 0)
        assertTrue(matcher.scoreAppMatch(downloaderApp, "تحميل") > 0)
        assertTrue(matcher.scoreAppMatch(downloaderApp, "téléchargeur") > 0)
        assertTrue(matcher.scoreAppMatch(technoBaldyApp, "تكنوبالدي") > 0)
        assertTrue(matcher.scoreAppMatch(technoBaldyApp, "تكنوبلدي") > 0)
        assertTrue(matcher.scoreAppMatch(technoBaldyApp, "ТехноБалди") > 0)
        assertTrue(matcher.scoreAppMatch(salsaStoreApp, "متجر صلصة") > 0)

        // Typo tolerance
        assertTrue(matcher.scoreAppMatch(youtubeApp, "yutube") > 0)
        assertTrue(matcher.scoreAppMatch(youtubeApp, "يوتوب") > 0)
        assertTrue(matcher.scoreAppMatch(downloaderApp, "downloder") > 0)
        assertTrue(matcher.scoreAppMatch(downloaderApp, "دنلودر") > 0)
        assertTrue(matcher.scoreChannelMatch(jazeeraChannel, "aljazera") > 0)

        // Similar / derived / abbreviated / category words
        assertTrue(matcher.scoreChannelMatch(beinChannel, "sporting") > 0)
        assertTrue(matcher.scoreChannelMatch(dramaChannel, "مسلسلات") > 0)
        assertTrue(matcher.scoreChannelMatch(jazeeraChannel, "وثائقي") > 0)
        assertTrue(matcher.scoreAppMatch(youtubeApp, "ytb") > 0)

        // Voice command detection
        assertTrue(matcher.isSettingsCommandQuery("الاعدادات"))
        assertTrue(matcher.isSettingsCommandQuery("settings"))
        assertTrue(matcher.isIptvCommandQuery("تلفزيون"))
        assertTrue(matcher.isIptvCommandQuery("channels"))
    }
}
