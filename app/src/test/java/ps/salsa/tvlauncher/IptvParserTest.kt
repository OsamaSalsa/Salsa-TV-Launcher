package ps.salsa.tvlauncher

import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import ps.salsa.tvlauncher.data.IptvParser
import ps.salsa.tvlauncher.data.PlaylistHttpException
import ps.salsa.tvlauncher.data.PlaylistRedirectException
import ps.salsa.tvlauncher.data.RedirectFailureReason
import java.io.IOException
import java.net.InetSocketAddress

class IptvParserTest {

    @Test
    fun `strips leading utf8 bom before checking extm3u header`() {
        val m3u = "\uFEFF#EXTM3U url-tvg=\"https://example.com/epg.xml\"\n" +
            "#EXTINF:-1 tvg-id=\"ch1\" group-title=\"News\",Al Jazeera\n" +
            "https://example.com/aljazeera.m3u8\n"

        val channels = IptvParser.parseFromContent(m3u)
        assertEquals(1, channels.size)
        assertEquals("Al Jazeera", channels[0].name)
        assertEquals("News", channels[0].groupTitle)
        assertEquals("ch1", channels[0].tvgId)
    }

    @Test
    fun `preserves commas inside channel name and ignores commas inside double quotes`() {
        val m3u = """
            #EXTM3U
            #EXTINF:-1 tvg-name="World, News" group-title="News, Live",BBC World, HD, Europe
            https://example.com/bbc.m3u8
            #EXTINF:-1,Radio One, AM, FM
            https://example.com/radio.m3u8
        """.trimIndent()

        val channels = IptvParser.parseFromContent(m3u)
        assertEquals(2, channels.size)
        assertEquals("BBC World, HD, Europe", channels[0].name)
        assertEquals("News, Live", channels[0].groupTitle)
        assertEquals("World, News", channels[0].tvgId)
        assertEquals("Radio One, AM, FM", channels[1].name)
    }

    @Test
    fun `uses extgrp when group-title is missing and prefers explicit group-title when present`() {
        val m3u = """
            #EXTM3U
            #EXTINF:-1,Cartoon Channel
            #EXTGRP:Kids
            https://example.com/kids.m3u8
            #EXTINF:-1 group-title="",Documentary One
            #EXTGRP:Docs
            https://example.com/docs.m3u8
            #EXTINF:-1 group-title="Movies",Cinema HD
            #EXTGRP:IgnoredFallback
            https://example.com/cinema.m3u8
        """.trimIndent()

        val channels = IptvParser.parseFromContent(m3u)
        assertEquals(3, channels.size)
        assertEquals("Kids", channels[0].groupTitle)
        assertEquals("Docs", channels[1].groupTitle)
        assertEquals("Movies", channels[2].groupTitle)
    }

    @Test
    fun `defaults missing group-title and missing extgrp to General`() {
        val m3u = """
            #EXTM3U
            #EXTINF:-1 tvg-id="c1",Open Channel
            https://example.com/open.m3u8
        """.trimIndent()

        val channels = IptvParser.parseFromContent(m3u)
        assertEquals(1, channels.size)
        assertEquals("Open Channel", channels[0].name)
        assertEquals("General", channels[0].groupTitle)
    }

    @Test
    fun `ignores extvlcopt lines and empty lines without breaking channel association`() {
        val m3u = """
            #EXTM3U

            #EXTINF:-1 tvg-id="sport1" tvg-logo="https://example.com/s.png",Sports Live HD

            #EXTVLCOPT:http-user-agent=Mozilla/5.0
            #EXTVLCOPT:http-referrer=https://ref.example.com/
            #EXTGRP:Sports

            https://example.com/sports.m3u8


            #EXTINF:-1 group-title="Music",Music Hits
            #EXTVLCOPT:network-caching=1000
            https://example.com/music.m3u8
        """.trimIndent()

        val channels = IptvParser.parseFromContent(m3u)
        assertEquals(2, channels.size)
        assertEquals("Sports Live HD", channels[0].name)
        assertEquals("Sports", channels[0].groupTitle)
        assertEquals("sport1", channels[0].tvgId)
        assertEquals("https://example.com/s.png", channels[0].logoUrl)
        assertEquals("https://example.com/sports.m3u8", channels[0].streamUrl)

        assertEquals("Music Hits", channels[1].name)
        assertEquals("Music", channels[1].groupTitle)
        assertEquals("https://example.com/music.m3u8", channels[1].streamUrl)
    }

    @Test
    fun `parsePlaylistFromUrl follows relative and multi-hop redirects up to 5 times`() = runBlocking {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        val port = server.address.port
        try {
            server.createContext("/hop1") { ex ->
                ex.responseHeaders.add("Location", "/nested/hop2")
                ex.sendResponseHeaders(302, -1)
                ex.close()
            }
            server.createContext("/nested/hop2") { ex ->
                ex.responseHeaders.add("Location", "hop3")
                ex.sendResponseHeaders(301, -1)
                ex.close()
            }
            server.createContext("/nested/hop3") { ex ->
                ex.responseHeaders.add("Location", "/nested/hop4?token=abc")
                ex.sendResponseHeaders(307, -1)
                ex.close()
            }
            server.createContext("/nested/hop4") { ex ->
                ex.responseHeaders.add("Location", "http://127.0.0.1:$port/nested/hop5")
                ex.sendResponseHeaders(308, -1)
                ex.close()
            }
            server.createContext("/nested/hop5") { ex ->
                ex.responseHeaders.add("Location", "/final")
                ex.sendResponseHeaders(303, -1)
                ex.close()
            }
            server.createContext("/final") { ex ->
                val body = (
                    "\uFEFF#EXTM3U url-tvg=\"https://example.com/guide.xml\"\n" +
                        "#EXTINF:-1,Redirected, Channel One\n" +
                        "#EXTGRP:Live\n" +
                        "https://example.com/live1.m3u8\n"
                    ).toByteArray(Charsets.UTF_8)
                ex.sendResponseHeaders(200, body.size.toLong())
                ex.responseBody.use { it.write(body) }
            }
            server.start()

            val result = IptvParser.parsePlaylistFromUrl("http://127.0.0.1:$port/hop1")
            assertEquals("https://example.com/guide.xml", result.epgUrl)
            assertEquals(1, result.channels.size)
            assertEquals("Redirected, Channel One", result.channels[0].name)
            assertEquals("Live", result.channels[0].groupTitle)
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun `parsePlaylistFromUrl throws IOException when redirects exceed 5 hops or location is missing`() = runBlocking {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        val port = server.address.port
        try {
            server.createContext("/loop") { ex ->
                ex.responseHeaders.add("Location", "/loop")
                ex.sendResponseHeaders(302, -1)
                ex.close()
            }
            server.createContext("/missing-location") { ex ->
                ex.sendResponseHeaders(302, -1)
                ex.close()
            }
            server.createContext("/not-found") { ex ->
                val body = "Missing".toByteArray(Charsets.UTF_8)
                ex.sendResponseHeaders(404, body.size.toLong())
                ex.responseBody.use { it.write(body) }
            }
            server.createContext("/server-error") { ex ->
                val body = "Error".toByteArray(Charsets.UTF_8)
                ex.sendResponseHeaders(500, body.size.toLong())
                ex.responseBody.use { it.write(body) }
            }
            server.start()

            try {
                IptvParser.parsePlaylistFromUrl("http://127.0.0.1:$port/loop")
                fail("Expected PlaylistRedirectException for >5 redirects")
            } catch (e: IOException) {
                assertTrue(e is PlaylistRedirectException)
                assertEquals(RedirectFailureReason.TOO_MANY_REDIRECTS, (e as PlaylistRedirectException).reason)
            }

            try {
                IptvParser.parsePlaylistFromUrl("http://127.0.0.1:$port/missing-location")
                fail("Expected PlaylistRedirectException for missing Location header")
            } catch (e: IOException) {
                assertTrue(e is PlaylistRedirectException)
                assertEquals(RedirectFailureReason.MISSING_LOCATION, (e as PlaylistRedirectException).reason)
            }

            try {
                IptvParser.parsePlaylistFromUrl("http://127.0.0.1:$port/not-found")
                fail("Expected PlaylistHttpException for 404")
            } catch (e: IOException) {
                assertTrue(e is PlaylistHttpException)
                assertEquals(404, (e as PlaylistHttpException).statusCode)
            }

            try {
                IptvParser.parsePlaylistFromUrl("http://127.0.0.1:$port/server-error")
                fail("Expected PlaylistHttpException for 500")
            } catch (e: IOException) {
                assertTrue(e is PlaylistHttpException)
                assertEquals(500, (e as PlaylistHttpException).statusCode)
            }
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun `resolveRedirectUrl supports http to https, https to http, protocol-relative, and relative paths while rejecting non-http schemes`() {
        val httpBase = java.net.URL("http://example.com/dir/playlist.m3u")
        val httpsBase = java.net.URL("https://cdn.example.com/v1/list.m3u")

        assertEquals(
            "https://secure.example.com/list.m3u",
            IptvParser.resolveRedirectUrl(httpBase, "https://secure.example.com/list.m3u").toString()
        )
        assertEquals(
            "http://legacy.example.com/list.m3u",
            IptvParser.resolveRedirectUrl(httpsBase, "http://legacy.example.com/list.m3u").toString()
        )
        assertEquals(
            "https://mirror.example.com/tv.m3u",
            IptvParser.resolveRedirectUrl(httpsBase, "//mirror.example.com/tv.m3u").toString()
        )
        assertEquals(
            "http://example.com/other/tv.m3u",
            IptvParser.resolveRedirectUrl(httpBase, "../other/tv.m3u").toString()
        )
        assertEquals(
            "https://cdn.example.com/v1/list.m3u?token=xyz",
            IptvParser.resolveRedirectUrl(httpsBase, "?token=xyz").toString()
        )

        try {
            IptvParser.resolveRedirectUrl(httpsBase, "ftp://files.example.com/list.m3u")
            fail("Expected IOException for ftp redirect scheme")
        } catch (_: IOException) {
            // Expected
        }
    }

    @Test
    fun `parsePlaylistFromUrl rejects blank or non-http url and enforces 5 redirect limit`() = runBlocking {
        try {
            IptvParser.parsePlaylistFromUrl("   ")
            fail("Expected IOException for blank URL")
        } catch (_: IOException) {
            // Expected
        }

        try {
            IptvParser.parsePlaylistFromUrl("ftp://example.com/list.m3u")
            fail("Expected IOException for ftp URL")
        } catch (_: IOException) {
            // Expected
        }

        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        val port = server.address.port
        try {
            for (hop in 1..6) {
                server.createContext("/chain$hop") { ex ->
                    val next = if (hop < 6) "/chain${hop + 1}" else "/end"
                    ex.responseHeaders.add("Location", next)
                    ex.sendResponseHeaders(302, -1)
                    ex.close()
                }
            }
            server.createContext("/end") { ex ->
                val body = "#EXTM3U\n#EXTINF:-1,Done\nhttps://example.com/done.m3u8\n".toByteArray(Charsets.UTF_8)
                ex.sendResponseHeaders(200, body.size.toLong())
                ex.responseBody.use { it.write(body) }
            }
            server.start()

            try {
                IptvParser.parsePlaylistFromUrl("http://127.0.0.1:$port/chain1")
                fail("Expected TOO_MANY_REDIRECTS after 6th redirect")
            } catch (e: PlaylistRedirectException) {
                assertEquals(RedirectFailureReason.TOO_MANY_REDIRECTS, e.reason)
            }
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun `handles bom with leading whitespace and escaped backslashes before closing attribute quote`() {
        val m3u = "  \uFEFF#EXTM3U url-tvg=\"https://example.com/epg.xml\"\n" +
            "#EXTINF:-1 tvg-name=\"Show\\\\\" group-title=\"Shows\",Evening, Live\n" +
            "https://example.com/show.m3u8\n"

        val channels = IptvParser.parseFromContent(m3u)
        assertEquals(1, channels.size)
        assertEquals("Evening, Live", channels[0].name)
        assertEquals("Shows", channels[0].groupTitle)
    }
}
