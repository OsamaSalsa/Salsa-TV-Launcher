package ps.salsa.tvlauncher.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import ps.salsa.tvlauncher.data.model.IptvChannel
import ps.salsa.tvlauncher.data.model.UserProfile
import ps.salsa.tvlauncher.data.model.WebBookmark
import android.util.Base64
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.security.GeneralSecurityException
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

class BackupPasswordRequiredException : Exception("Backup password required to decrypt saved PINs")
class BackupWrongPasswordException : Exception("Incorrect backup password")

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "launcher_prefs")

class LauncherPreferences(private val context: Context) {

    companion object {
        const val DEFAULT_PROFILE_ID = "default"
        const val DEFAULT_IPTV_URL = "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlist.m3u8"
        val KEY_ACTIVE_PROFILE_ID = stringPreferencesKey("active_user_profile_id")
        val KEY_USER_PROFILES = stringPreferencesKey("user_profiles_list_v1")
        val KEY_HIDDEN_HOME_SECTIONS = stringSetPreferencesKey("hidden_home_sections")
        val KEY_LOCKED_HOME_SECTIONS = stringSetPreferencesKey("locked_home_sections")
        val KEY_PROFILE_FAV_CHANNEL_KEYS = stringPreferencesKey("profile_fav_channel_keys")

        val KEY_APP_ORDER = stringPreferencesKey("custom_app_order")
        val KEY_HIDDEN_APPS = stringSetPreferencesKey("hidden_apps")
        val KEY_DYNAMIC_BG = booleanPreferencesKey("dynamic_background_enabled")
        val KEY_CLOCK_24H = booleanPreferencesKey("clock_24h_format")
        val KEY_APPS_PER_ROW = intPreferencesKey("apps_per_row")
        val KEY_IPTV_URL = stringPreferencesKey("iptv_playlist_url")
        val KEY_WALLPAPER_MODE = stringPreferencesKey("wallpaper_mode")
        val KEY_DYNAMIC_AURORA_PALETTE = stringPreferencesKey("dynamic_aurora_palette")
        val KEY_CUSTOM_WALLPAPER_URL = stringPreferencesKey("custom_wallpaper_url")
        val KEY_WALLPAPER_VISIBILITY = intPreferencesKey("wallpaper_visibility_percent")
        val KEY_LANGUAGE = stringPreferencesKey("app_language")
        val KEY_HAS_PROMPTED_LAUNCHER = booleanPreferencesKey("has_prompted_launcher")
        val KEY_HAS_PROMPTED_STORAGE = booleanPreferencesKey("has_prompted_storage")
        val KEY_CUSTOM_GAMES = stringSetPreferencesKey("custom_game_packages")
        val KEY_CUSTOM_NON_GAMES = stringSetPreferencesKey("custom_non_game_packages")
        val KEY_CUSTOM_WEB_APPS = stringSetPreferencesKey("custom_web_packages")
        val KEY_CUSTOM_NON_WEB_APPS = stringSetPreferencesKey("custom_non_web_packages")
        val KEY_ADS_BLOCKER_ENABLED = booleanPreferencesKey("ads_blocker_enabled")
        val KEY_DNS_BLOCKER_MODE = stringPreferencesKey("dns_blocker_mode")
        val KEY_GLASS_OPACITY = intPreferencesKey("glass_opacity_percent")
        val KEY_SHOW_ONLY_TV_APPS = booleanPreferencesKey("show_only_tv_apps")
        val KEY_LOCKED_APPS = stringSetPreferencesKey("locked_apps")
        val KEY_APP_LOCK_PIN = stringPreferencesKey("app_lock_pin")
        val KEY_SCREENSAVER_TIMEOUT = stringPreferencesKey("screensaver_timeout")
        val KEY_SCREENSAVER_MODE = stringPreferencesKey("screensaver_mode")
        val KEY_SCREENSAVER_CLOCK_THEME = stringPreferencesKey("screensaver_clock_theme")
        val KEY_SCREENSAVER_WALLPAPER = stringPreferencesKey("screensaver_wallpaper")
        val KEY_SCREENSAVER_VIDEO = stringPreferencesKey("screensaver_video_id")
        val KEY_APPS_TOP_OFFSET = intPreferencesKey("apps_top_offset_dp")
        val KEY_CLOCK_SHOW_SECONDS = booleanPreferencesKey("clock_show_seconds")
        val KEY_CLOCK_SIZE = stringPreferencesKey("clock_font_size_mode")
        val KEY_DATE_FORMAT_STYLE = stringPreferencesKey("date_format_style")
        val KEY_GREETING_MODE = stringPreferencesKey("greeting_display_mode")
        val KEY_CUSTOM_GREETING_TEXT = stringPreferencesKey("custom_greeting_text")
        val KEY_IPTV_PRESETS_INITIALIZED = booleanPreferencesKey("iptv_presets_initialized")
        val KEY_CUSTOM_SCREENSAVER_VIDEOS = stringSetPreferencesKey("custom_screensaver_videos")
        val KEY_DELETED_SCREENSAVER_PRESETS = stringSetPreferencesKey("deleted_screensaver_presets")
        val KEY_AUTO_CHECK_UPDATES = booleanPreferencesKey("auto_check_updates")
        val KEY_LAST_PLAYED_CHANNEL_ID = longPreferencesKey("last_played_channel_id")
        val KEY_AUTO_RESUME_LAST_CHANNEL = booleanPreferencesKey("auto_resume_last_channel")
        val KEY_IPTV_PLAYBACK_STABILITY = stringPreferencesKey("iptv_playback_stability")
        val KEY_LOCKED_IPTV_CATEGORIES = stringSetPreferencesKey("locked_iptv_categories")
        val KEY_EPG_URL_OVERRIDE = stringPreferencesKey("epg_url_override")
        val KEY_SHOW_RECENT_APPS = booleanPreferencesKey("show_recent_apps_row")
        val KEY_RECENT_APPS = stringPreferencesKey("recent_app_packages")
        val KEY_CUSTOM_WEB_BOOKMARKS = stringSetPreferencesKey("custom_web_bookmarks")
        val KEY_CUSTOM_PROFILE_CHANNELS = stringSetPreferencesKey("custom_profile_channels")
        val KEY_ENABLED_PRESET_WEB_BOOKMARKS = stringSetPreferencesKey("enabled_preset_web_bookmarks")
        val KEY_DISABLED_PRESET_WEB_BOOKMARKS = stringSetPreferencesKey("disabled_preset_web_bookmarks")
        val KEY_DELETED_PRESET_WEB_BOOKMARKS = stringSetPreferencesKey("deleted_preset_web_bookmarks")
        val KEY_PRESET_WEB_BOOKMARK_ICONS = stringSetPreferencesKey("preset_web_bookmark_icons")
        val KEY_USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_material_color")
        val KEY_SLIDESHOW_SOURCE = stringPreferencesKey("slideshow_source")
        val KEY_SLIDESHOW_FOLDER_URI = stringPreferencesKey("slideshow_folder_uri")
        val KEY_SLIDESHOW_CUSTOM_PHOTOS = stringSetPreferencesKey("slideshow_custom_photos")
        val KEY_SLIDESHOW_INTERVAL_SEC = intPreferencesKey("slideshow_interval_sec")
        val KEY_SLIDESHOW_MOTION = stringPreferencesKey("slideshow_motion")
        val KEY_SLIDESHOW_TRANSITION = stringPreferencesKey("slideshow_transition")
        val KEY_SLIDESHOW_EFFECT = stringPreferencesKey("slideshow_visual_effect")
        val KEY_SLIDESHOW_CLOCK_MODE = stringPreferencesKey("slideshow_clock_mode")
        val KEY_SLIDESHOW_MUSIC_MODE = stringPreferencesKey("slideshow_music_mode")
        val KEY_SLIDESHOW_CUSTOM_MUSIC_URI = stringPreferencesKey("slideshow_custom_music_uri")
        val KEY_SLIDESHOW_MUSIC_VOLUME = intPreferencesKey("slideshow_music_volume")
        val KEY_SLIDESHOW_SHUFFLE = booleanPreferencesKey("slideshow_shuffle")
        val KEY_SLIDESHOW_DIM_LEVEL = intPreferencesKey("slideshow_dim_level")
        val KEY_BROADCAST_TEXT_LINES = stringPreferencesKey("broadcast_text_lines")
        val KEY_BROADCAST_LINE_DURATION_SEC = intPreferencesKey("broadcast_line_duration_sec")
        val KEY_BROADCAST_MUSIC_MODE = stringPreferencesKey("broadcast_music_mode")
        val KEY_BROADCAST_CUSTOM_MUSIC_URI = stringPreferencesKey("broadcast_custom_music_uri")
        val KEY_BROADCAST_MUSIC_VOLUME = intPreferencesKey("broadcast_music_volume")
        val KEY_BROADCAST_THEME = stringPreferencesKey("broadcast_text_theme")
        val KEY_BROADCAST_VOICE_ENABLED = booleanPreferencesKey("broadcast_voice_reader_enabled")
        val KEY_HEADER_CONTROL_MODE = stringPreferencesKey("header_control_mode")
        val KEY_RECENT_CHANNELS = stringPreferencesKey("recent_iptv_channel_ids")
        val KEY_LOW_RAM_MODE = booleanPreferencesKey("low_ram_lite_mode")
        val KEY_NIGHT_COMFORT_MODE = stringPreferencesKey("night_comfort_mode")
        val KEY_DELETED_ONLINE_WALLPAPERS = stringSetPreferencesKey("deleted_online_wallpapers")
        val KEY_CUSTOM_ONLINE_WALLPAPERS = stringSetPreferencesKey("custom_online_wallpapers")
        val KEY_WEATHER_ENABLED = booleanPreferencesKey("weather_home_enabled")
        val KEY_SHOW_TECH_INFO_BAR = booleanPreferencesKey("show_tech_info_bar")
        val KEY_TECH_INFO_SECTIONS = stringPreferencesKey("tech_info_visible_sections")
        val ALL_TECH_INFO_SECTION_IDS = listOf(
            "device", "network", "ram", "storage",
            "cpu", "temperature", "uptime", "bluetooth", "power"
        )
        val DEFAULT_TECH_INFO_SECTIONS = listOf("device", "network", "ram", "storage")
        val KEY_NEWS_VOICE_ENABLED = booleanPreferencesKey("news_voice_reader_enabled")
        val KEY_DASHBOARD_SOUND_MODE = stringPreferencesKey("dashboard_ambient_sound_mode")
        val KEY_DASHBOARD_CUSTOM_SOUND_URI = stringPreferencesKey("dashboard_custom_sound_uri")
        val KEY_DASHBOARD_SOUND_VOLUME = intPreferencesKey("dashboard_ambient_sound_volume")
        val KEY_ECONOMIC_INDICES = stringPreferencesKey("economic_selected_indices")
        val KEY_ECONOMIC_COMMODITIES = stringPreferencesKey("economic_selected_commodities")
        val KEY_ECONOMIC_FOREX = stringPreferencesKey("economic_selected_forex")
        val KEY_FOOTBALL_LEAGUES = stringPreferencesKey("football_selected_leagues")
        val KEY_FOOTBALL_CLUBS = stringPreferencesKey("football_favorite_clubs")
        val DEFAULT_PRESET_VIDEO_IDS = listOf(
            "EG_g7BFaL5s",
            "TtLeec_DR-Y",
            "8xXHeRnLwNQ",
            "c7UpQJLhmnA",
            "yoYD_3p5Ihg"
        )
        val PRESET_WEB_BOOKMARKS = listOf(
            WebBookmark(id = "preset_youtube", title = "YouTube", url = "https://www.youtube.com/tv", iconUrl = "res://ic_youtube_web_banner", isEnabled = true, isPreset = true, defaultIsGame = false, defaultEnabled = true),
            WebBookmark(id = "preset_facebook", title = "Facebook", url = "https://www.facebook.com", iconUrl = "res://ic_facebook_web_banner", isEnabled = true, isPreset = true, defaultIsGame = false, defaultEnabled = true),
            WebBookmark(id = "preset_google", title = "Google", url = "https://www.google.com", iconUrl = "res://ic_google_web_banner", isEnabled = true, isPreset = true, defaultIsGame = false, defaultEnabled = true),
            WebBookmark(id = "preset_technobaldy", title = "TechnoBaldy", url = "https://www.technobaldy.com/", iconUrl = "https://i.postimg.cc/nhsk6kcx/Picture6.webp", isEnabled = true, isPreset = true, defaultIsGame = false, defaultEnabled = true),
            WebBookmark(id = "preset_crazygames", title = "CrazyGames", url = "https://www.crazygames.com", iconUrl = "res://ic_crazygames_banner", isEnabled = true, isPreset = true, defaultIsGame = true, defaultEnabled = true),
            WebBookmark(id = "preset_poki", title = "Poki", url = "https://poki.com/ar", iconUrl = "res://ic_poki_banner", isEnabled = true, isPreset = true, defaultIsGame = true, defaultEnabled = true),
            WebBookmark(id = "preset_playhop", title = "Playhop", url = "https://playhop.com", iconUrl = "res://ic_playhop_banner", isEnabled = true, isPreset = true, defaultIsGame = true, defaultEnabled = true),
            WebBookmark(id = "preset_easygames", title = "EasyGames", url = "https://www.easygames.net", iconUrl = "res://ic_easygames_banner", isEnabled = true, isPreset = true, defaultIsGame = true, defaultEnabled = true)
        )

        fun isPresetWebBookmarkId(id: String): Boolean = PRESET_WEB_BOOKMARKS.any { it.id == id }

        private val _activeProfileIdNotifier = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)

        fun getActiveProfileIdSync(context: Context): String {
            _activeProfileIdNotifier.value?.takeIf { it.isNotBlank() }?.let { return it }
            return try {
                val qp = context.applicationContext.getSharedPreferences("salsa_quick_prefs", Context.MODE_PRIVATE)
                val id = qp.getString("active_profile_id", null)?.ifBlank { DEFAULT_PROFILE_ID } ?: DEFAULT_PROFILE_ID
                _activeProfileIdNotifier.compareAndSet(null, id)
                id
            } catch (_: Exception) {
                DEFAULT_PROFILE_ID
            }
        }

        fun activeProfileIdEventsFlow(context: Context): Flow<String> {
            getActiveProfileIdSync(context)
            return _activeProfileIdNotifier
                .map { it?.ifBlank { DEFAULT_PROFILE_ID } ?: DEFAULT_PROFILE_ID }
                .distinctUntilChanged()
        }

        internal fun updateCachedActiveProfileId(context: Context, profileId: String) {
            val clean = profileId.ifBlank { DEFAULT_PROFILE_ID }
            try {
                val qp = context.applicationContext.getSharedPreferences("salsa_quick_prefs", Context.MODE_PRIVATE)
                if (qp.getString("active_profile_id", null) != clean) {
                    qp.edit().putString("active_profile_id", clean).apply()
                }
            } catch (_: Exception) {}
            _activeProfileIdNotifier.value = clean
        }

        fun kidsClockThemeForKidsThemeId(kidsThemeId: String?): String = when (kidsThemeId?.trim()?.lowercase()) {
            "garden" -> "kids_garden"
            "space" -> "kids_space"
            "dino" -> "kids_dino"
            else -> "kids_unicorn"
        }

        fun normalizeScreensaverMode(rawMode: String?): String = when (rawMode) {
            "clock_aurora_reflection",
            "clock_smartwatch_rings",
            "clock_luxury_chronograph",
            "clock_kids_unicorn",
            "clock_kids_garden",
            "clock_kids_space",
            "clock_kids_dino" -> "clock_date"
            null, "" -> "clock_date"
            else -> rawMode
        }

        fun normalizeClockTheme(rawTheme: String?): String = when (rawTheme) {
            "aurora_reflection", "clock_aurora_reflection" -> "aurora_reflection"
            "smartwatch_rings", "clock_smartwatch_rings" -> "smartwatch_rings"
            "luxury_chronograph", "clock_luxury_chronograph" -> "luxury_chronograph"
            "kids_unicorn", "clock_kids_unicorn" -> "kids_unicorn"
            "kids_garden", "clock_kids_garden" -> "kids_garden"
            "kids_space", "clock_kids_space" -> "kids_space"
            "kids_dino", "clock_kids_dino" -> "kids_dino"
            else -> "classic"
        }

        private val GLOBAL_KEY_NAMES = setOf(
            KEY_ACTIVE_PROFILE_ID.name,
            KEY_USER_PROFILES.name,
            KEY_HAS_PROMPTED_LAUNCHER.name,
            KEY_HAS_PROMPTED_STORAGE.name,
            KEY_IPTV_PRESETS_INITIALIZED.name,
            KEY_AUTO_CHECK_UPDATES.name,
            KEY_PRESET_WEB_BOOKMARK_ICONS.name
        )

        private val BOOLEAN_KEY_NAMES = setOf(
            KEY_DYNAMIC_BG.name,
            KEY_CLOCK_24H.name,
            KEY_HAS_PROMPTED_LAUNCHER.name,
            KEY_HAS_PROMPTED_STORAGE.name,
            KEY_ADS_BLOCKER_ENABLED.name,
            KEY_SHOW_ONLY_TV_APPS.name,
            KEY_CLOCK_SHOW_SECONDS.name,
            KEY_IPTV_PRESETS_INITIALIZED.name,
            KEY_AUTO_CHECK_UPDATES.name,
            KEY_AUTO_RESUME_LAST_CHANNEL.name,
            KEY_SHOW_RECENT_APPS.name,
            KEY_USE_DYNAMIC_COLOR.name,
            KEY_SLIDESHOW_SHUFFLE.name,
            KEY_BROADCAST_VOICE_ENABLED.name,
            KEY_LOW_RAM_MODE.name,
            KEY_WEATHER_ENABLED.name,
            KEY_SHOW_TECH_INFO_BAR.name,
            KEY_NEWS_VOICE_ENABLED.name
        )

        private val INT_KEY_NAMES = setOf(
            KEY_APPS_PER_ROW.name,
            KEY_WALLPAPER_VISIBILITY.name,
            KEY_GLASS_OPACITY.name,
            KEY_APPS_TOP_OFFSET.name,
            KEY_SLIDESHOW_INTERVAL_SEC.name,
            KEY_SLIDESHOW_MUSIC_VOLUME.name,
            KEY_SLIDESHOW_DIM_LEVEL.name,
            KEY_BROADCAST_LINE_DURATION_SEC.name,
            KEY_BROADCAST_MUSIC_VOLUME.name,
            KEY_DASHBOARD_SOUND_VOLUME.name
        )

        private val LONG_KEY_NAMES = setOf(
            KEY_LAST_PLAYED_CHANNEL_ID.name
        )

        private val STRING_SET_KEY_NAMES = setOf(
            KEY_HIDDEN_HOME_SECTIONS.name,
            KEY_LOCKED_HOME_SECTIONS.name,
            KEY_HIDDEN_APPS.name,
            KEY_CUSTOM_GAMES.name,
            KEY_CUSTOM_NON_GAMES.name,
            KEY_CUSTOM_WEB_APPS.name,
            KEY_CUSTOM_NON_WEB_APPS.name,
            KEY_LOCKED_APPS.name,
            KEY_CUSTOM_SCREENSAVER_VIDEOS.name,
            KEY_DELETED_SCREENSAVER_PRESETS.name,
            KEY_LOCKED_IPTV_CATEGORIES.name,
            KEY_CUSTOM_WEB_BOOKMARKS.name,
            KEY_ENABLED_PRESET_WEB_BOOKMARKS.name,
            KEY_DISABLED_PRESET_WEB_BOOKMARKS.name,
            KEY_DELETED_PRESET_WEB_BOOKMARKS.name,
            KEY_PRESET_WEB_BOOKMARK_ICONS.name,
            KEY_SLIDESHOW_CUSTOM_PHOTOS.name,
            KEY_DELETED_ONLINE_WALLPAPERS.name,
            KEY_CUSTOM_ONLINE_WALLPAPERS.name,
            KEY_CUSTOM_PROFILE_CHANNELS.name
        )

        private val STRING_KEY_NAMES = setOf(
            KEY_PROFILE_FAV_CHANNEL_KEYS.name,
            KEY_APP_ORDER.name,
            KEY_IPTV_URL.name,
            KEY_WALLPAPER_MODE.name,
            KEY_DYNAMIC_AURORA_PALETTE.name,
            KEY_CUSTOM_WALLPAPER_URL.name,
            KEY_LANGUAGE.name,
            KEY_DNS_BLOCKER_MODE.name,
            KEY_SCREENSAVER_TIMEOUT.name,
            KEY_SCREENSAVER_MODE.name,
            KEY_SCREENSAVER_CLOCK_THEME.name,
            KEY_SCREENSAVER_WALLPAPER.name,
            KEY_SCREENSAVER_VIDEO.name,
            KEY_CLOCK_SIZE.name,
            KEY_DATE_FORMAT_STYLE.name,
            KEY_GREETING_MODE.name,
            KEY_CUSTOM_GREETING_TEXT.name,
            KEY_IPTV_PLAYBACK_STABILITY.name,
            KEY_EPG_URL_OVERRIDE.name,
            KEY_RECENT_APPS.name,
            KEY_SLIDESHOW_SOURCE.name,
            KEY_SLIDESHOW_FOLDER_URI.name,
            KEY_SLIDESHOW_MOTION.name,
            KEY_SLIDESHOW_TRANSITION.name,
            KEY_SLIDESHOW_EFFECT.name,
            KEY_SLIDESHOW_CLOCK_MODE.name,
            KEY_SLIDESHOW_MUSIC_MODE.name,
            KEY_SLIDESHOW_CUSTOM_MUSIC_URI.name,
            KEY_BROADCAST_TEXT_LINES.name,
            KEY_BROADCAST_MUSIC_MODE.name,
            KEY_BROADCAST_CUSTOM_MUSIC_URI.name,
            KEY_BROADCAST_THEME.name,
            KEY_HEADER_CONTROL_MODE.name,
            KEY_RECENT_CHANNELS.name,
            KEY_NIGHT_COMFORT_MODE.name,
            KEY_TECH_INFO_SECTIONS.name,
            KEY_DASHBOARD_SOUND_MODE.name,
            KEY_DASHBOARD_CUSTOM_SOUND_URI.name,
            KEY_ECONOMIC_INDICES.name,
            KEY_ECONOMIC_COMMODITIES.name,
            KEY_ECONOMIC_FOREX.name,
            KEY_FOOTBALL_LEAGUES.name,
            KEY_FOOTBALL_CLUBS.name
        )

        private val ALL_BACKUP_BASE_KEY_NAMES: List<String> = (
            STRING_KEY_NAMES +
                BOOLEAN_KEY_NAMES +
                INT_KEY_NAMES +
                LONG_KEY_NAMES +
                STRING_SET_KEY_NAMES
            ).distinct().sortedByDescending { it.length }

        const val KEY_BACKUP_SEALED_PINS = "profile_pins_sealed"

        private data class SealedPinRecord(
            val pin: String,
            val requirePinEntryOnSwitch: Boolean
        )

        private object BackupPinVault {
            private const val TRANSFORMATION = "AES/GCM/NoPadding"
            private const val GCM_TAG_BITS = 128
            private const val IV_BYTES = 12
            private const val SALT_BYTES = 16
            private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"
            private const val PBKDF2_ITERATIONS = 65536
            private const val PBKDF2_KEY_BITS = 256
            private const val PAYLOAD_PREFIX_V2 = "v2:"
            private const val PAYLOAD_PREFIX_V3 = "v3:"

            private val legacyV2CipherKey: SecretKeySpec by lazy {
                val digest = MessageDigest.getInstance("SHA-256")
                    .digest("ps.salsa.tvlauncher::backup_pin_vault::v2".toByteArray(Charsets.UTF_8))
                SecretKeySpec(digest, "AES")
            }

            private fun deriveV3Key(password: String, salt: ByteArray): SecretKeySpec {
                val chars = password.toCharArray()
                val spec = PBEKeySpec(chars, salt, PBKDF2_ITERATIONS, PBKDF2_KEY_BITS)
                return try {
                    val keyBytes = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM).generateSecret(spec).encoded
                    SecretKeySpec(keyBytes, "AES")
                } finally {
                    spec.clearPassword()
                }
            }

            fun seal(pins: Map<String, SealedPinRecord>, backupPassword: String?): String? {
                if (pins.isEmpty() || backupPassword.isNullOrBlank()) return null
                return try {
                    val pinsObj = JSONObject()
                    for ((profileId, rec) in pins) {
                        val cleanPin = PinSecurity.sanitizePinOrHash(rec.pin).ifEmpty { continue }
                        pinsObj.put(
                            profileId,
                            JSONObject().apply {
                                put("pin", cleanPin)
                                put("switchLock", rec.requirePinEntryOnSwitch)
                            }
                        )
                    }
                    if (pinsObj.length() == 0) return null
                    val wrapper = JSONObject().put("pins", pinsObj).toString().toByteArray(Charsets.UTF_8)
                    val random = SecureRandom()
                    val salt = ByteArray(SALT_BYTES).also { random.nextBytes(it) }
                    val iv = ByteArray(IV_BYTES).also { random.nextBytes(it) }
                    val key = deriveV3Key(backupPassword, salt)
                    val cipher = Cipher.getInstance(TRANSFORMATION)
                    cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
                    val encrypted = cipher.doFinal(wrapper)
                    val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
                    val ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP)
                    val ctB64 = Base64.encodeToString(encrypted, Base64.NO_WRAP)
                    "$PAYLOAD_PREFIX_V3$saltB64:$ivB64:$ctB64"
                } catch (_: Exception) {
                    null
                }
            }

            fun unseal(sealedPayload: String?, backupPassword: String? = null): Map<String, SealedPinRecord>? {
                if (sealedPayload.isNullOrBlank()) return null
                return when {
                    sealedPayload.startsWith(PAYLOAD_PREFIX_V3) -> unsealV3(sealedPayload, backupPassword)
                    sealedPayload.startsWith(PAYLOAD_PREFIX_V2) -> unsealLegacyV2(sealedPayload)
                    else -> null
                }
            }

            private fun unsealV3(sealedPayload: String, backupPassword: String?): Map<String, SealedPinRecord> {
                if (backupPassword.isNullOrBlank()) {
                    throw BackupPasswordRequiredException()
                }
                val body = sealedPayload.removePrefix(PAYLOAD_PREFIX_V3)
                val parts = body.split(':')
                if (parts.size != 3 || parts.any { it.isBlank() }) {
                    throw BackupWrongPasswordException()
                }
                val salt: ByteArray
                val iv: ByteArray
                val ct: ByteArray
                try {
                    salt = Base64.decode(parts[0], Base64.NO_WRAP)
                    iv = Base64.decode(parts[1], Base64.NO_WRAP)
                    ct = Base64.decode(parts[2], Base64.NO_WRAP)
                } catch (_: IllegalArgumentException) {
                    throw BackupWrongPasswordException()
                }
                if (salt.isEmpty() || iv.size != IV_BYTES || ct.isEmpty()) {
                    throw BackupWrongPasswordException()
                }
                val plain = try {
                    val key = deriveV3Key(backupPassword, salt)
                    val cipher = Cipher.getInstance(TRANSFORMATION)
                    cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
                    cipher.doFinal(ct).toString(Charsets.UTF_8)
                } catch (_: GeneralSecurityException) {
                    throw BackupWrongPasswordException()
                }
                return parsePinsJson(plain) ?: throw BackupWrongPasswordException()
            }

            // Read-only backward compatibility for older backups exported with v2 format
            private fun unsealLegacyV2(sealedPayload: String): Map<String, SealedPinRecord>? {
                return try {
                    val body = sealedPayload.removePrefix(PAYLOAD_PREFIX_V2)
                    val sep = body.indexOf(':')
                    if (sep <= 0) return null
                    val iv = Base64.decode(body.substring(0, sep), Base64.NO_WRAP)
                    val ct = Base64.decode(body.substring(sep + 1), Base64.NO_WRAP)
                    if (iv.size != IV_BYTES || ct.isEmpty()) return null
                    val cipher = Cipher.getInstance(TRANSFORMATION)
                    cipher.init(Cipher.DECRYPT_MODE, legacyV2CipherKey, GCMParameterSpec(GCM_TAG_BITS, iv))
                    val plain = cipher.doFinal(ct).toString(Charsets.UTF_8)
                    parsePinsJson(plain)
                } catch (_: Exception) {
                    null
                }
            }

            private fun parsePinsJson(plainJson: String): Map<String, SealedPinRecord>? {
                return try {
                    val root = JSONObject(plainJson)
                    val pinsObj = root.optJSONObject("pins") ?: return null
                    val result = linkedMapOf<String, SealedPinRecord>()
                    val keys = pinsObj.keys()
                    while (keys.hasNext()) {
                        val profileId = keys.next().trim()
                        if (profileId.isEmpty()) continue
                        val entry = pinsObj.optJSONObject(profileId) ?: continue
                        val pin = PinSecurity.sanitizePinOrHash(entry.optString("pin", ""))
                            .ifEmpty { continue }
                        val switchLock = entry.optBoolean("switchLock", false)
                        result[profileId] = SealedPinRecord(
                            pin = pin,
                            requirePinEntryOnSwitch = switchLock
                        )
                    }
                    result
                } catch (_: Exception) {
                    null
                }
            }
        }

        private fun parseBackupScopedKey(rawKeyName: String): Pair<String, String>? {
            if (ALL_BACKUP_BASE_KEY_NAMES.contains(rawKeyName)) {
                return DEFAULT_PROFILE_ID to rawKeyName
            }
            if (rawKeyName.startsWith("p_")) {
                for (baseName in ALL_BACKUP_BASE_KEY_NAMES) {
                    val suffix = "_$baseName"
                    if (rawKeyName.endsWith(suffix) && rawKeyName.length > 2 + suffix.length) {
                        val profileId = rawKeyName.substring(2, rawKeyName.length - suffix.length)
                        if (profileId.isNotBlank() && !GLOBAL_KEY_NAMES.contains(baseName)) {
                            return profileId to baseName
                        }
                    }
                }
            }
            return null
        }

        @Suppress("UNCHECKED_CAST")
        fun <T> resolveScopedKey(key: Preferences.Key<T>, profileId: String): Preferences.Key<T> {
            val cleanProfileId = profileId.ifBlank { DEFAULT_PROFILE_ID }
            if (cleanProfileId == DEFAULT_PROFILE_ID || GLOBAL_KEY_NAMES.contains(key.name)) {
                return key
            }
            val scopedName = "p_${cleanProfileId}_${key.name}"
            return when {
                BOOLEAN_KEY_NAMES.contains(key.name) -> booleanPreferencesKey(scopedName) as Preferences.Key<T>
                INT_KEY_NAMES.contains(key.name) -> intPreferencesKey(scopedName) as Preferences.Key<T>
                LONG_KEY_NAMES.contains(key.name) -> longPreferencesKey(scopedName) as Preferences.Key<T>
                STRING_SET_KEY_NAMES.contains(key.name) -> stringSetPreferencesKey(scopedName) as Preferences.Key<T>
                else -> stringPreferencesKey(scopedName) as Preferences.Key<T>
            }
        }
    }

    class ProfilePrefsReader(val raw: Preferences, val profileId: String) {
        operator fun <T> get(key: Preferences.Key<T>): T? =
            raw[resolveScopedKey(key, profileId)]
    }

    class ProfilePrefsEditor(val raw: MutablePreferences, val profileId: String) {
        operator fun <T> get(key: Preferences.Key<T>): T? =
            raw[resolveScopedKey(key, profileId)]

        operator fun <T> set(key: Preferences.Key<T>, value: T) {
            raw[resolveScopedKey(key, profileId)] = value
        }

        fun <T> remove(key: Preferences.Key<T>) {
            raw.remove(resolveScopedKey(key, profileId))
        }
    }

    private inline fun <T> prefFlow(crossinline transform: (ProfilePrefsReader) -> T): Flow<T> =
        context.dataStore.data.map { raw ->
            val activeId = raw[KEY_ACTIVE_PROFILE_ID]?.ifBlank { DEFAULT_PROFILE_ID } ?: DEFAULT_PROFILE_ID
            updateCachedActiveProfileId(context, activeId)
            transform(ProfilePrefsReader(raw, activeId))
        }.distinctUntilChanged()

    private suspend fun editProfilePrefs(transform: (ProfilePrefsEditor) -> Unit) {
        context.dataStore.edit { raw ->
            val activeId = raw[KEY_ACTIVE_PROFILE_ID]?.ifBlank { DEFAULT_PROFILE_ID } ?: DEFAULT_PROFILE_ID
            transform(ProfilePrefsEditor(raw, activeId))
        }
    }

    val showOnlyTvAppsFlow: Flow<Boolean> = prefFlow { prefs ->
        prefs[KEY_SHOW_ONLY_TV_APPS] ?: true
    }

    suspend fun setShowOnlyTvApps(tvOnly: Boolean) {
        editProfilePrefs { prefs ->
            prefs[KEY_SHOW_ONLY_TV_APPS] = tvOnly
        }
    }

    val glassOpacityFlow: Flow<Int> = prefFlow { prefs ->
        prefs[KEY_GLASS_OPACITY] ?: 75
    }

    suspend fun setGlassOpacity(percent: Int) {
        editProfilePrefs { prefs ->
            prefs[KEY_GLASS_OPACITY] = percent.coerceIn(25, 100)
        }
    }

    val hasPromptedLauncherFlow: Flow<Boolean> = prefFlow { prefs ->
        prefs[KEY_HAS_PROMPTED_LAUNCHER] ?: false
    }

    suspend fun setHasPromptedLauncher(hasPrompted: Boolean) {
        editProfilePrefs { prefs ->
            prefs[KEY_HAS_PROMPTED_LAUNCHER] = hasPrompted
        }
    }

    val hasPromptedStorageFlow: Flow<Boolean> = prefFlow { prefs ->
        prefs[KEY_HAS_PROMPTED_STORAGE] ?: false
    }

    suspend fun setHasPromptedStorage(hasPrompted: Boolean) {
        editProfilePrefs { prefs ->
            prefs[KEY_HAS_PROMPTED_STORAGE] = hasPrompted
        }
    }

    val appOrderFlow: Flow<List<String>> = prefFlow { prefs ->
        val raw = prefs[KEY_APP_ORDER] ?: ""
        if (raw.isBlank()) emptyList() else raw.split(",").map { pkg ->
            val trimmed = pkg.trim()
            if (trimmed == "com.bookmark.preset_youtube_kids.portal") {
                "com.bookmark.preset_facebook.portal"
            } else {
                trimmed
            }
        }.distinct()
    }

    val hiddenAppsFlow: Flow<Set<String>> = prefFlow { prefs ->
        prefs[KEY_HIDDEN_APPS] ?: emptySet()
    }

    val isDynamicBackgroundEnabled: Flow<Boolean> = prefFlow { prefs ->
        prefs[KEY_DYNAMIC_BG] ?: true
    }

    val wallpaperModeFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_WALLPAPER_MODE] ?: "animated_aurora"
    }

    val dynamicAuroraPaletteFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_DYNAMIC_AURORA_PALETTE] ?: "aurora_classic"
    }

    val customWallpaperUrlFlow: Flow<String> = prefFlow { prefs ->
        val url = prefs[KEY_CUSTOM_WALLPAPER_URL] ?: ""
        if (url == "aurora_gradient" || url.contains("1543946207")) "" else url
    }

    val wallpaperVisibilityFlow: Flow<Int> = prefFlow { prefs ->
        val raw = prefs[KEY_WALLPAPER_VISIBILITY] ?: 100
        when {
            raw in setOf(100, 90, 80, 70, 60, 50, 40, 30, 20, 10) -> raw
            else -> ((raw.coerceIn(10, 100) + 5) / 10) * 10
        }
    }

    suspend fun setWallpaperVisibility(percent: Int) {
        editProfilePrefs { prefs ->
            prefs[KEY_WALLPAPER_VISIBILITY] = percent.coerceIn(10, 100)
        }
    }

    val isClock24h: Flow<Boolean> = prefFlow { prefs ->
        prefs[KEY_CLOCK_24H] ?: true
    }

    val appsPerRowFlow: Flow<Int> = prefFlow { prefs ->
        prefs[KEY_APPS_PER_ROW] ?: 5
    }

    val appsTopOffsetFlow: Flow<Int> = prefFlow { prefs ->
        when (val raw = prefs[KEY_APPS_TOP_OFFSET] ?: 450) {
            in setOf(300, 350, 400, 450, 500) -> raw
            100, 220, 250, 280 -> 300
            340 -> 400
            700, 900 -> 450
            else -> 450
        }
    }

    suspend fun setAppsTopOffset(offsetDp: Int) {
        editProfilePrefs { prefs ->
            prefs[KEY_APPS_TOP_OFFSET] = offsetDp
        }
    }

    val isClockSecondsEnabled: Flow<Boolean> = prefFlow { prefs ->
        prefs[KEY_CLOCK_SHOW_SECONDS] ?: false
    }

    suspend fun setClockSecondsEnabled(enabled: Boolean) {
        editProfilePrefs { prefs ->
            prefs[KEY_CLOCK_SHOW_SECONDS] = enabled
        }
    }

    val clockSizeFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_CLOCK_SIZE] ?: "large"
    }

    suspend fun setClockSize(size: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_CLOCK_SIZE] = size
        }
    }

    val dateFormatStyleFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_DATE_FORMAT_STYLE] ?: "full"
    }

    suspend fun setDateFormatStyle(style: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_DATE_FORMAT_STYLE] = style
        }
    }

    val greetingModeFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_GREETING_MODE] ?: "poetic"
    }

    suspend fun setGreetingMode(mode: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_GREETING_MODE] = mode
        }
    }

    val customGreetingTextFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_CUSTOM_GREETING_TEXT] ?: ""
    }

    suspend fun setCustomGreetingText(text: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_CUSTOM_GREETING_TEXT] = text
        }
    }

    val iptvPlaylistUrlFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_IPTV_URL] ?: DEFAULT_IPTV_URL
    }

    private val quickPrefs by lazy {
        context.applicationContext.getSharedPreferences("salsa_quick_prefs", Context.MODE_PRIVATE)
    }

    fun getCachedLanguage(): String {
        return quickPrefs.getString("app_language", null) ?: "system"
    }

    fun getCachedAccentColorHex(): Long {
        return quickPrefs.getLong("active_profile_accent_hex", ps.salsa.tvlauncher.ui.theme.DEFAULT_GOLD_ACCENT_HEX)
    }

    private fun cacheAccentColorHex(hex: Long) {
        if (quickPrefs.getLong("active_profile_accent_hex", -1L) != hex) {
            quickPrefs.edit().putLong("active_profile_accent_hex", hex).apply()
        }
    }

    val languageFlow: Flow<String> = prefFlow { prefs ->
        val lang = prefs[KEY_LANGUAGE] ?: "system"
        if (quickPrefs.getString("app_language", null) != lang) {
            quickPrefs.edit().putString("app_language", lang).apply()
        }
        lang
    }

    suspend fun saveAppOrder(orderList: List<String>) {
        editProfilePrefs { prefs ->
            prefs[KEY_APP_ORDER] = orderList.joinToString(",")
        }
    }

    suspend fun hideApp(packageName: String) {
        editProfilePrefs { prefs ->
            val current = (prefs[KEY_HIDDEN_APPS] ?: emptySet()).toMutableSet()
            current.add(packageName)
            prefs[KEY_HIDDEN_APPS] = current
        }
    }

    suspend fun unhideApp(packageName: String) {
        editProfilePrefs { prefs ->
            val current = (prefs[KEY_HIDDEN_APPS] ?: emptySet()).toMutableSet()
            current.remove(packageName)
            prefs[KEY_HIDDEN_APPS] = current
        }
    }

    suspend fun unhideAllApps() {
        editProfilePrefs { prefs ->
            prefs[KEY_HIDDEN_APPS] = emptySet()
        }
    }

    suspend fun resetAppOrder() {
        editProfilePrefs { prefs ->
            prefs[KEY_APP_ORDER] = ""
        }
    }

    suspend fun setDynamicBackgroundEnabled(enabled: Boolean) {
        editProfilePrefs { prefs ->
            prefs[KEY_DYNAMIC_BG] = enabled
        }
    }

    suspend fun setClock24h(is24h: Boolean) {
        editProfilePrefs { prefs ->
            prefs[KEY_CLOCK_24H] = is24h
        }
    }

    suspend fun setAppsPerRow(count: Int) {
        editProfilePrefs { prefs ->
            prefs[KEY_APPS_PER_ROW] = count
        }
    }

    suspend fun setIptvPlaylistUrl(url: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_IPTV_URL] = url
        }
    }

    suspend fun setWallpaperMode(mode: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_WALLPAPER_MODE] = mode
        }
    }

    suspend fun setDynamicAuroraPalette(paletteId: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_DYNAMIC_AURORA_PALETTE] = paletteId.ifBlank { "aurora_classic" }
        }
    }

    suspend fun setCustomWallpaperUrl(url: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_CUSTOM_WALLPAPER_URL] = url
        }
    }

    suspend fun setLanguage(lang: String) {
        quickPrefs.edit().putString("app_language", lang).apply()
        editProfilePrefs { prefs ->
            prefs[KEY_LANGUAGE] = lang
        }
    }

    val customGamesFlow: Flow<Set<String>> = prefFlow { prefs ->
        prefs[KEY_CUSTOM_GAMES] ?: emptySet()
    }

    val customNonGamesFlow: Flow<Set<String>> = prefFlow { prefs ->
        prefs[KEY_CUSTOM_NON_GAMES] ?: emptySet()
    }

    val customWebAppsFlow: Flow<Set<String>> = prefFlow { prefs ->
        prefs[KEY_CUSTOM_WEB_APPS] ?: emptySet()
    }

    val customNonWebAppsFlow: Flow<Set<String>> = prefFlow { prefs ->
        prefs[KEY_CUSTOM_NON_WEB_APPS] ?: emptySet()
    }

    suspend fun setAppSection(packageName: String, section: ps.salsa.tvlauncher.data.model.AppSection) {
        setAppSectionsBatch(mapOf(packageName to section))
    }

    suspend fun setAppSectionsBatch(changes: Map<String, ps.salsa.tvlauncher.data.model.AppSection>) {
        if (changes.isEmpty()) return
        editProfilePrefs { prefs ->
            val games = (prefs[KEY_CUSTOM_GAMES] ?: emptySet()).toMutableSet()
            val nonGames = (prefs[KEY_CUSTOM_NON_GAMES] ?: emptySet()).toMutableSet()
            val webApps = (prefs[KEY_CUSTOM_WEB_APPS] ?: emptySet()).toMutableSet()
            val nonWebApps = (prefs[KEY_CUSTOM_NON_WEB_APPS] ?: emptySet()).toMutableSet()
            for ((packageName, section) in changes) {
                when (section) {
                    ps.salsa.tvlauncher.data.model.AppSection.GAMES -> {
                        games.add(packageName)
                        nonGames.remove(packageName)
                        webApps.remove(packageName)
                        nonWebApps.add(packageName)
                    }
                    ps.salsa.tvlauncher.data.model.AppSection.WEB -> {
                        webApps.add(packageName)
                        nonWebApps.remove(packageName)
                        games.remove(packageName)
                        nonGames.add(packageName)
                    }
                    ps.salsa.tvlauncher.data.model.AppSection.APPS -> {
                        nonGames.add(packageName)
                        games.remove(packageName)
                        nonWebApps.add(packageName)
                        webApps.remove(packageName)
                    }
                }
            }
            prefs[KEY_CUSTOM_GAMES] = games
            prefs[KEY_CUSTOM_NON_GAMES] = nonGames
            prefs[KEY_CUSTOM_WEB_APPS] = webApps
            prefs[KEY_CUSTOM_NON_WEB_APPS] = nonWebApps
        }
    }

    suspend fun setAppIsGame(packageName: String, isGame: Boolean) {
        setAppSection(
            packageName,
            if (isGame) ps.salsa.tvlauncher.data.model.AppSection.GAMES else ps.salsa.tvlauncher.data.model.AppSection.APPS
        )
    }
    data class ActiveProfileDnsState(
        val profileId: String,
        val isKidsProfile: Boolean,
        val dnsBlockerMode: String
    )

    val activeProfileDnsStateFlow: Flow<ActiveProfileDnsState> = context.dataStore.data
        .map { raw ->
            val profiles = parseUserProfiles(raw[KEY_USER_PROFILES])
            val activeId = raw[KEY_ACTIVE_PROFILE_ID]?.ifBlank { DEFAULT_PROFILE_ID } ?: DEFAULT_PROFILE_ID
            val active = profiles.firstOrNull { it.id == activeId } ?: profiles.first()
            val storedMode = raw[resolveScopedKey(KEY_DNS_BLOCKER_MODE, active.id)] ?: "off"
            ActiveProfileDnsState(
                profileId = active.id,
                isKidsProfile = active.isKidsProfile,
                dnsBlockerMode = storedMode
            )
        }
        .distinctUntilChanged()

    val dnsBlockerModeFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_DNS_BLOCKER_MODE] ?: "off"
    }

    suspend fun setDnsBlockerModeForProfile(profileId: String, mode: String) {
        val targetId = profileId.ifBlank { DEFAULT_PROFILE_ID }
        val cleanMode = mode.trim().ifBlank { "off" }
        context.dataStore.edit { raw ->
            raw[resolveScopedKey(KEY_DNS_BLOCKER_MODE, targetId)] = cleanMode
            raw[resolveScopedKey(KEY_ADS_BLOCKER_ENABLED, targetId)] = (cleanMode != "off")
        }
    }

    suspend fun setDnsBlockerMode(mode: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_DNS_BLOCKER_MODE] = mode
            // Also sync legacy enabled key for safety
            prefs[KEY_ADS_BLOCKER_ENABLED] = (mode != "off")
        }
    }

    val lockedAppsFlow: Flow<Set<String>> = prefFlow { prefs ->
        prefs[KEY_LOCKED_APPS] ?: emptySet()
    }

    val appLockPinFlow: Flow<String> = context.dataStore.data
        .map { raw ->
            val profiles = parseUserProfiles(raw[KEY_USER_PROFILES])
            val activeId = raw[KEY_ACTIVE_PROFILE_ID]?.ifBlank { DEFAULT_PROFILE_ID } ?: DEFAULT_PROFILE_ID
            val activeProfile = profiles.firstOrNull { it.id == activeId }
            val profilePin = activeProfile?.pin?.trim().orEmpty()
            val storedScopedPin = raw[resolveScopedKey(KEY_APP_LOCK_PIN, activeId)]?.trim().orEmpty()
            profilePin.ifBlank { storedScopedPin }
        }
        .distinctUntilChanged()

    val masterAppLockPinFlow: Flow<String> = context.dataStore.data
        .map { raw ->
            val profiles = parseUserProfiles(raw[KEY_USER_PROFILES])
            val mainProfile = profiles.firstOrNull { it.id == DEFAULT_PROFILE_ID }
            val mainProfilePin = mainProfile?.pin?.trim().orEmpty()
            val storedMainPin = raw[resolveScopedKey(KEY_APP_LOCK_PIN, DEFAULT_PROFILE_ID)]?.trim().orEmpty()
            mainProfilePin.ifBlank { storedMainPin }
        }
        .distinctUntilChanged()

    fun getPinForProfileFlow(profileId: String): Flow<String> = context.dataStore.data
        .map { raw ->
            val cleanId = profileId.ifBlank { DEFAULT_PROFILE_ID }
            val profiles = parseUserProfiles(raw[KEY_USER_PROFILES])
            val profilePin = profiles.firstOrNull { it.id == cleanId }?.pin?.trim().orEmpty()
            val storedPin = raw[resolveScopedKey(KEY_APP_LOCK_PIN, cleanId)]?.trim().orEmpty()
            profilePin.ifBlank { storedPin }
        }
        .distinctUntilChanged()

    suspend fun setAppLocked(packageName: String, locked: Boolean) {
        editProfilePrefs { prefs ->
            val current = (prefs[KEY_LOCKED_APPS] ?: emptySet()).toMutableSet()
            if (locked) current.add(packageName) else current.remove(packageName)
            prefs[KEY_LOCKED_APPS] = current
        }
    }

    suspend fun setAppLockPin(pin: String) {
        val storedPin = PinSecurity.normalizeForStorage(context, pin)
        context.dataStore.edit { raw ->
            val activeId = raw[KEY_ACTIVE_PROFILE_ID]?.ifBlank { DEFAULT_PROFILE_ID } ?: DEFAULT_PROFILE_ID
            if (storedPin.isEmpty()) {
                raw.remove(resolveScopedKey(KEY_APP_LOCK_PIN, activeId))
            } else {
                raw[resolveScopedKey(KEY_APP_LOCK_PIN, activeId)] = storedPin
            }
            val currentProfiles = parseUserProfiles(raw[KEY_USER_PROFILES]).toMutableList()
            val idx = currentProfiles.indexOfFirst { it.id == activeId }
            if (idx != -1) {
                val existing = currentProfiles[idx]
                currentProfiles[idx] = existing.copy(
                    pin = storedPin,
                    requirePinEntryOnSwitch = if (storedPin.isEmpty()) false else existing.requirePinEntryOnSwitch
                )
                raw[KEY_USER_PROFILES] = serializeUserProfiles(currentProfiles)
            }
        }
    }

    suspend fun setProfilePin(profileId: String, pin: String, requireEntryLock: Boolean? = null) {
        val targetId = profileId.ifBlank { DEFAULT_PROFILE_ID }
        val storedPin = PinSecurity.normalizeForStorage(context, pin)
        context.dataStore.edit { raw ->
            if (storedPin.isEmpty()) {
                raw.remove(resolveScopedKey(KEY_APP_LOCK_PIN, targetId))
            } else {
                raw[resolveScopedKey(KEY_APP_LOCK_PIN, targetId)] = storedPin
            }
            val currentProfiles = parseUserProfiles(raw[KEY_USER_PROFILES]).toMutableList()
            val idx = currentProfiles.indexOfFirst { it.id == targetId }
            if (idx != -1) {
                val existing = currentProfiles[idx]
                val nextEntryLock = if (storedPin.isEmpty()) {
                    false
                } else {
                    requireEntryLock ?: existing.requirePinEntryOnSwitch
                }
                currentProfiles[idx] = existing.copy(
                    pin = storedPin,
                    requirePinEntryOnSwitch = nextEntryLock
                )
                raw[KEY_USER_PROFILES] = serializeUserProfiles(currentProfiles)
            }
        }
    }

    suspend fun migratePlaintextPinsIfNeeded() {
        context.dataStore.edit { raw ->
            var profilesChanged = false
            val currentProfiles = parseUserProfiles(raw[KEY_USER_PROFILES]).toMutableList()

            for (i in currentProfiles.indices) {
                val profile = currentProfiles[i]
                val rawProfilePin = profile.pin.trim()
                val scopedKey = resolveScopedKey(KEY_APP_LOCK_PIN, profile.id)
                val rawScopedPin = raw[scopedKey]?.trim().orEmpty()

                val effectiveSource = rawProfilePin.ifBlank { rawScopedPin }
                val normalized = PinSecurity.normalizeForStorage(context, effectiveSource)

                if (normalized.isNotEmpty()) {
                    if (rawProfilePin != normalized) {
                        currentProfiles[i] = profile.copy(pin = normalized)
                        profilesChanged = true
                    }
                    if (rawScopedPin != normalized) {
                        raw[scopedKey] = normalized
                    }
                } else if (rawProfilePin.isNotEmpty() || rawScopedPin.isNotEmpty()) {
                    if (rawProfilePin.isNotEmpty()) {
                        currentProfiles[i] = profile.copy(pin = "", requirePinEntryOnSwitch = false)
                        profilesChanged = true
                    }
                    if (rawScopedPin.isNotEmpty()) {
                        raw.remove(scopedKey)
                    }
                }
            }

            // Also migrate any orphaned scoped KEY_APP_LOCK_PIN keys not matched above
            val pinKeys = raw.asMap().keys.filter { key ->
                key.name == KEY_APP_LOCK_PIN.name || key.name.endsWith("_${KEY_APP_LOCK_PIN.name}")
            }
            for (pinKey in pinKeys) {
                val rawVal = (raw[pinKey] as? String)?.trim().orEmpty()
                if (PinSecurity.isValidPlainPin(rawVal)) {
                    raw[stringPreferencesKey(pinKey.name)] = PinSecurity.hashPin(context, rawVal)
                }
            }

            if (profilesChanged) {
                raw[KEY_USER_PROFILES] = serializeUserProfiles(currentProfiles)
            }
        }
    }

    @androidx.annotation.VisibleForTesting
    internal suspend fun seedLegacyPlaintextPinsForTest(plainPin: String) {
        context.dataStore.edit { raw ->
            raw[KEY_APP_LOCK_PIN] = plainPin
            val currentProfiles = parseUserProfiles(raw[KEY_USER_PROFILES]).toMutableList()
            val idx = currentProfiles.indexOfFirst { it.id == DEFAULT_PROFILE_ID }
            if (idx != -1) {
                currentProfiles[idx] = currentProfiles[idx].copy(pin = plainPin)
            } else {
                currentProfiles.add(UserProfile(id = DEFAULT_PROFILE_ID, name = "Main", pin = plainPin))
            }
            raw[KEY_USER_PROFILES] = serializeUserProfiles(currentProfiles)
        }
    }

    suspend fun hasAnyProfilePin(): Boolean {
        val prefs = context.dataStore.data.first()
        val profiles = parseUserProfiles(prefs[KEY_USER_PROFILES])
        if (profiles.any { PinSecurity.sanitizePinOrHash(it.pin).isNotEmpty() }) {
            return true
        }
        return prefs.asMap().any { (key, value) ->
            (key.name == KEY_APP_LOCK_PIN.name || key.name.endsWith("_${KEY_APP_LOCK_PIN.name}")) &&
                PinSecurity.sanitizePinOrHash(value as? String).isNotEmpty()
        }
    }

    val screensaverTimeoutFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_SCREENSAVER_TIMEOUT] ?: "10"
    }

    suspend fun setScreensaverTimeout(timeout: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_SCREENSAVER_TIMEOUT] = timeout
        }
    }

    val screensaverModeFlow: Flow<String> = prefFlow { prefs ->
        normalizeScreensaverMode(prefs[KEY_SCREENSAVER_MODE])
    }

    suspend fun setScreensaverMode(mode: String) {
        val cleanMode = normalizeScreensaverMode(mode)
        val isLegacyClockVariant = mode in setOf(
            "clock_aurora_reflection",
            "clock_smartwatch_rings",
            "clock_luxury_chronograph"
        )
        editProfilePrefs { prefs ->
            prefs[KEY_SCREENSAVER_MODE] = cleanMode
            if (isLegacyClockVariant) {
                prefs[KEY_SCREENSAVER_CLOCK_THEME] = normalizeClockTheme(mode)
            }
        }
    }

    val screensaverClockThemeFlow: Flow<String> = context.dataStore.data
        .map { raw ->
            val profiles = parseUserProfiles(raw[KEY_USER_PROFILES])
            val activeId = raw[KEY_ACTIVE_PROFILE_ID]?.ifBlank { DEFAULT_PROFILE_ID } ?: DEFAULT_PROFILE_ID
            updateCachedActiveProfileId(context, activeId)
            val activeProfile = profiles.firstOrNull { it.id == activeId } ?: profiles.first()
            val savedTheme = raw[resolveScopedKey(KEY_SCREENSAVER_CLOCK_THEME, activeId)]
            if (savedTheme != null) {
                normalizeClockTheme(savedTheme)
            } else if (activeProfile.isKidsProfile) {
                kidsClockThemeForKidsThemeId(activeProfile.kidsThemeId)
            } else {
                when (raw[resolveScopedKey(KEY_SCREENSAVER_MODE, activeId)]) {
                    "clock_aurora_reflection" -> "aurora_reflection"
                    "clock_smartwatch_rings" -> "smartwatch_rings"
                    "clock_luxury_chronograph" -> "luxury_chronograph"
                    else -> "classic"
                }
            }
        }
        .distinctUntilChanged()

    suspend fun setScreensaverClockTheme(themeId: String) {
        val normalized = normalizeClockTheme(themeId)
        editProfilePrefs { prefs ->
            prefs[KEY_SCREENSAVER_CLOCK_THEME] = normalized
            if (normalizeScreensaverMode(prefs[KEY_SCREENSAVER_MODE]) == "clock_date") {
                prefs[KEY_SCREENSAVER_MODE] = "clock_date"
            }
        }
    }

    val screensaverWallpaperFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_SCREENSAVER_WALLPAPER] ?: "current"
    }

    suspend fun setScreensaverWallpaper(wallpaper: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_SCREENSAVER_WALLPAPER] = wallpaper
        }
    }

    val screensaverVideoFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_SCREENSAVER_VIDEO] ?: "EG_g7BFaL5s"
    }

    suspend fun setScreensaverVideo(videoId: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_SCREENSAVER_VIDEO] = videoId
        }
    }

    val iptvPresetsInitializedFlow: Flow<Boolean> = prefFlow { prefs ->
        prefs[KEY_IPTV_PRESETS_INITIALIZED] ?: false
    }

    suspend fun setIptvPresetsInitialized(initialized: Boolean) {
        editProfilePrefs { prefs ->
            prefs[KEY_IPTV_PRESETS_INITIALIZED] = initialized
        }
    }

    val customScreensaverVideosFlow: Flow<Set<String>> = prefFlow { prefs ->
        prefs[KEY_CUSTOM_SCREENSAVER_VIDEOS] ?: emptySet()
    }

    val deletedScreensaverPresetsFlow: Flow<Set<String>> = prefFlow { prefs ->
        prefs[KEY_DELETED_SCREENSAVER_PRESETS] ?: emptySet()
    }

    suspend fun addCustomScreensaverVideo(videoId: String, customTitle: String = "") {
        val cleanId = videoId.trim()
        if (cleanId.isBlank()) return
        editProfilePrefs { prefs ->
            // If it was a deleted preset, restore it
            val deletedPresets = (prefs[KEY_DELETED_SCREENSAVER_PRESETS] ?: emptySet()).toMutableSet()
            if (deletedPresets.remove(cleanId)) {
                prefs[KEY_DELETED_SCREENSAVER_PRESETS] = deletedPresets
            }
            // If not one of the built-in presets, add to custom videos set
            if (!DEFAULT_PRESET_VIDEO_IDS.contains(cleanId)) {
                val currentCustom = (prefs[KEY_CUSTOM_SCREENSAVER_VIDEOS] ?: emptySet()).toMutableSet()
                currentCustom.removeAll { it.substringBefore("|") == cleanId }
                val entry = if (customTitle.isNotBlank()) "$cleanId|${customTitle.trim()}" else cleanId
                currentCustom.add(entry)
                prefs[KEY_CUSTOM_SCREENSAVER_VIDEOS] = currentCustom
            }
            prefs[KEY_SCREENSAVER_VIDEO] = cleanId
        }
    }

    suspend fun deleteScreensaverVideo(videoId: String) {
        val cleanId = videoId.trim()
        editProfilePrefs { prefs ->
            val currentCustom = (prefs[KEY_CUSTOM_SCREENSAVER_VIDEOS] ?: emptySet()).toMutableSet()
            currentCustom.removeAll { it.substringBefore("|") == cleanId }
            prefs[KEY_CUSTOM_SCREENSAVER_VIDEOS] = currentCustom

            val deletedPresets = (prefs[KEY_DELETED_SCREENSAVER_PRESETS] ?: emptySet()).toMutableSet()
            if (DEFAULT_PRESET_VIDEO_IDS.contains(cleanId)) {
                deletedPresets.add(cleanId)
                prefs[KEY_DELETED_SCREENSAVER_PRESETS] = deletedPresets
            }

            val currentSelected = prefs[KEY_SCREENSAVER_VIDEO] ?: "EG_g7BFaL5s"
            if (currentSelected == cleanId) {
                val remainingPresets = DEFAULT_PRESET_VIDEO_IDS.filterNot { deletedPresets.contains(it) }
                val remainingCustom = currentCustom.map { it.substringBefore("|") }
                val nextVideo = (remainingCustom + remainingPresets).firstOrNull() ?: ""
                prefs[KEY_SCREENSAVER_VIDEO] = nextVideo
            }
        }
    }

    suspend fun restoreDefaultScreensaverVideos() {
        editProfilePrefs { prefs ->
            prefs[KEY_DELETED_SCREENSAVER_PRESETS] = emptySet()
            val currentSelected = prefs[KEY_SCREENSAVER_VIDEO] ?: ""
            if (currentSelected.isBlank()) {
                prefs[KEY_SCREENSAVER_VIDEO] = "EG_g7BFaL5s"
            }
        }
    }

    val autoCheckUpdatesFlow: Flow<Boolean> = prefFlow { prefs ->
        prefs[KEY_AUTO_CHECK_UPDATES] ?: true
    }

    suspend fun setAutoCheckUpdates(enabled: Boolean) {
        editProfilePrefs { prefs ->
            prefs[KEY_AUTO_CHECK_UPDATES] = enabled
        }
    }

    val lastPlayedChannelIdFlow: Flow<Long> = prefFlow { prefs ->
        prefs[KEY_LAST_PLAYED_CHANNEL_ID] ?: -1L
    }

    val recentChannelIdsFlow: Flow<List<Long>> = prefFlow { prefs ->
        val raw = prefs[KEY_RECENT_CHANNELS] ?: ""
        if (raw.isBlank()) emptyList()
        else raw.split(",").mapNotNull { it.trim().toLongOrNull() }.filter { it > 0L }
    }

    suspend fun setLastPlayedChannelId(channelId: Long) {
        editProfilePrefs { prefs ->
            prefs[KEY_LAST_PLAYED_CHANNEL_ID] = channelId
            if (channelId > 0L) {
                val existing = (prefs[KEY_RECENT_CHANNELS] ?: "")
                    .split(",")
                    .mapNotNull { it.trim().toLongOrNull() }
                    .filter { it > 0L && it != channelId }
                val updated = (listOf(channelId) + existing).take(12)
                prefs[KEY_RECENT_CHANNELS] = updated.joinToString(",")
            }
        }
    }

    val autoResumeLastChannelFlow: Flow<Boolean> = prefFlow { prefs ->
        prefs[KEY_AUTO_RESUME_LAST_CHANNEL] ?: false
    }

    suspend fun setAutoResumeLastChannel(enabled: Boolean) {
        editProfilePrefs { prefs ->
            prefs[KEY_AUTO_RESUME_LAST_CHANNEL] = enabled
        }
    }

    fun getCachedIptvPlaybackStability(): String {
        return normalizeIptvPlaybackStability(
            quickPrefs.getString("iptv_playback_stability", null) ?: "balanced"
        )
    }

    val iptvPlaybackStabilityFlow: Flow<String> = prefFlow { prefs ->
        val mode = normalizeIptvPlaybackStability(prefs[KEY_IPTV_PLAYBACK_STABILITY] ?: "balanced")
        if (quickPrefs.getString("iptv_playback_stability", null) != mode) {
            quickPrefs.edit().putString("iptv_playback_stability", mode).apply()
        }
        mode
    }

    suspend fun setIptvPlaybackStability(mode: String) {
        val clean = normalizeIptvPlaybackStability(mode)
        quickPrefs.edit().putString("iptv_playback_stability", clean).apply()
        editProfilePrefs { prefs ->
            prefs[KEY_IPTV_PLAYBACK_STABILITY] = clean
        }
    }

    private fun normalizeIptvPlaybackStability(raw: String): String {
        return when (raw.trim().lowercase()) {
            "fast_zapping", "balanced", "high_buffer", "ultra_stable" -> raw.trim().lowercase()
            else -> "balanced"
        }
    }

    val lockedIptvCategoriesFlow: Flow<Set<String>> = prefFlow { prefs ->
        prefs[KEY_LOCKED_IPTV_CATEGORIES] ?: emptySet()
    }

    suspend fun setIptvCategoryLocked(category: String, locked: Boolean) {
        val clean = category.trim()
        if (clean.isBlank() || clean == "Favorites" || clean == "All") return
        editProfilePrefs { prefs ->
            val current = (prefs[KEY_LOCKED_IPTV_CATEGORIES] ?: emptySet()).toMutableSet()
            if (locked) current.add(clean) else current.remove(clean)
            prefs[KEY_LOCKED_IPTV_CATEGORIES] = current
        }
    }

    val epgUrlOverrideFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_EPG_URL_OVERRIDE] ?: ""
    }

    suspend fun setEpgUrlOverride(url: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_EPG_URL_OVERRIDE] = url.trim()
        }
    }

    val showRecentAppsFlow: Flow<Boolean> = prefFlow { prefs ->
        prefs[KEY_SHOW_RECENT_APPS] ?: false
    }

    suspend fun setShowRecentApps(enabled: Boolean) {
        editProfilePrefs { prefs ->
            prefs[KEY_SHOW_RECENT_APPS] = enabled
        }
    }

    val showTechInfoBarFlow: Flow<Boolean> = prefFlow { prefs ->
        prefs[KEY_SHOW_TECH_INFO_BAR] ?: false
    }

    suspend fun setShowTechInfoBar(enabled: Boolean) {
        editProfilePrefs { prefs ->
            prefs[KEY_SHOW_TECH_INFO_BAR] = enabled
        }
    }

    val techInfoSectionsFlow: Flow<List<String>> = prefFlow { prefs ->
        val raw = prefs[KEY_TECH_INFO_SECTIONS]
        when {
            raw == null -> DEFAULT_TECH_INFO_SECTIONS
            raw == "__none__" || raw.isBlank() -> emptyList()
            else -> {
                val chosen = raw.split(",").map { it.trim() }.toSet()
                ALL_TECH_INFO_SECTION_IDS.filter { it in chosen }
            }
        }
    }

    suspend fun setTechInfoSections(sections: Collection<String>) {
        val ordered = ALL_TECH_INFO_SECTION_IDS.filter { it in sections }
        editProfilePrefs { prefs ->
            prefs[KEY_TECH_INFO_SECTIONS] = if (ordered.isEmpty()) "__none__" else ordered.joinToString(",")
        }
    }

    suspend fun toggleTechInfoSection(sectionId: String) {
        if (sectionId !in ALL_TECH_INFO_SECTION_IDS) return
        editProfilePrefs { prefs ->
            val raw = prefs[KEY_TECH_INFO_SECTIONS]
            val current = when {
                raw == null -> DEFAULT_TECH_INFO_SECTIONS.toMutableSet()
                raw == "__none__" || raw.isBlank() -> mutableSetOf()
                else -> raw.split(",").map { it.trim() }.filter { it in ALL_TECH_INFO_SECTION_IDS }.toMutableSet()
            }
            if (sectionId in current) {
                current.remove(sectionId)
            } else {
                current.add(sectionId)
            }
            val ordered = ALL_TECH_INFO_SECTION_IDS.filter { it in current }
            prefs[KEY_TECH_INFO_SECTIONS] = if (ordered.isEmpty()) "__none__" else ordered.joinToString(",")
        }
    }

    val recentAppsFlow: Flow<List<String>> = prefFlow { prefs ->
        val raw = prefs[KEY_RECENT_APPS] ?: ""
        if (raw.isBlank()) emptyList() else raw.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }

    suspend fun recordRecentApp(packageName: String) {
        val clean = packageName.trim()
        if (clean.isBlank()) return
        editProfilePrefs { prefs ->
            val current = (prefs[KEY_RECENT_APPS] ?: "")
                .split(",")
                .map { it.trim() }
                .filter { it.isNotBlank() && it != clean }
            val updated = (listOf(clean) + current).take(6)
            prefs[KEY_RECENT_APPS] = updated.joinToString(",")
        }
    }

    val customWebBookmarksFlow: Flow<List<WebBookmark>> = prefFlow { prefs ->
        val rawSet = prefs[KEY_CUSTOM_WEB_BOOKMARKS] ?: emptySet()
        val disabledIds = prefs[KEY_DISABLED_PRESET_WEB_BOOKMARKS] ?: emptySet()
        rawSet.mapNotNull { entry ->
            val parts = entry.split("|", limit = 4)
            if (
                parts.size >= 3 &&
                parts[0].isNotBlank() &&
                parts[1].isNotBlank() &&
                parts[2].isNotBlank() &&
                parts[0] != "preset_youtube_kids" &&
                !parts[2].contains("youtubekids.com", ignoreCase = true)
            ) {
                WebBookmark(
                    id = parts[0],
                    title = parts[1],
                    url = parts[2],
                    iconUrl = parts.getOrElse(3) { "" },
                    isEnabled = !disabledIds.contains(parts[0]),
                    isPreset = false
                )
            } else null
        }.sortedBy { it.title.lowercase() }
    }

    private fun isPresetBookmarkActive(
        preset: WebBookmark,
        enabledIds: Set<String>,
        disabledIds: Set<String>,
        deletedIds: Set<String>
    ): Boolean {
        if (deletedIds.contains(preset.id)) return false
        return if (preset.defaultEnabled) {
            !disabledIds.contains(preset.id)
        } else {
            enabledIds.contains(preset.id)
        }
    }

    val deletedPresetWebBookmarksFlow: Flow<Set<String>> = prefFlow { prefs ->
        prefs[KEY_DELETED_PRESET_WEB_BOOKMARKS] ?: emptySet()
    }

    val presetWebBookmarksFlow: Flow<List<WebBookmark>> = prefFlow { prefs ->
        val enabledIds = prefs[KEY_ENABLED_PRESET_WEB_BOOKMARKS] ?: emptySet()
        val disabledIds = prefs[KEY_DISABLED_PRESET_WEB_BOOKMARKS] ?: emptySet()
        val deletedIds = prefs[KEY_DELETED_PRESET_WEB_BOOKMARKS] ?: emptySet()
        val iconMap = (prefs[KEY_PRESET_WEB_BOOKMARK_ICONS] ?: emptySet()).associate { entry ->
            entry.substringBefore("|") to entry.substringAfter("|", "")
        }
        PRESET_WEB_BOOKMARKS
            .filter { !deletedIds.contains(it.id) }
            .map { preset ->
                val resolvedIcon = preset.iconUrl.ifBlank { iconMap[preset.id].orEmpty() }
                preset.copy(
                    iconUrl = resolvedIcon,
                    isEnabled = isPresetBookmarkActive(preset, enabledIds, disabledIds, deletedIds),
                    isPreset = true
                )
            }
    }

    val activeWebBookmarksFlow: Flow<List<WebBookmark>> = prefFlow { prefs ->
        val enabledIds = prefs[KEY_ENABLED_PRESET_WEB_BOOKMARKS] ?: emptySet()
        val disabledIds = prefs[KEY_DISABLED_PRESET_WEB_BOOKMARKS] ?: emptySet()
        val deletedIds = prefs[KEY_DELETED_PRESET_WEB_BOOKMARKS] ?: emptySet()

        val rawSet = prefs[KEY_CUSTOM_WEB_BOOKMARKS] ?: emptySet()
        val custom = rawSet.mapNotNull { entry ->
            val parts = entry.split("|", limit = 4)
            if (
                parts.size >= 3 &&
                parts[0].isNotBlank() &&
                parts[1].isNotBlank() &&
                parts[2].isNotBlank() &&
                parts[0] != "preset_youtube_kids" &&
                !parts[2].contains("youtubekids.com", ignoreCase = true) &&
                !disabledIds.contains(parts[0])
            ) {
                WebBookmark(
                    id = parts[0],
                    title = parts[1],
                    url = parts[2],
                    iconUrl = parts.getOrElse(3) { "" },
                    isEnabled = true,
                    isPreset = false
                )
            } else null
        }.sortedBy { it.title.lowercase() }

        val iconMap = (prefs[KEY_PRESET_WEB_BOOKMARK_ICONS] ?: emptySet()).associate { entry ->
            entry.substringBefore("|") to entry.substringAfter("|", "")
        }
        val enabledPresets = PRESET_WEB_BOOKMARKS
            .filter { isPresetBookmarkActive(it, enabledIds, disabledIds, deletedIds) }
            .map { preset ->
                val resolvedIcon = preset.iconUrl.ifBlank { iconMap[preset.id].orEmpty() }
                preset.copy(
                    iconUrl = resolvedIcon,
                    isEnabled = true,
                    isPreset = true
                )
            }

        enabledPresets + custom
    }

    suspend fun setPresetWebBookmarkEnabled(id: String, enabled: Boolean) {
        val cleanId = id.trim()
        if (cleanId.isBlank()) return
        editProfilePrefs { prefs ->
            val enabledSet = (prefs[KEY_ENABLED_PRESET_WEB_BOOKMARKS] ?: emptySet()).toMutableSet()
            val disabledSet = (prefs[KEY_DISABLED_PRESET_WEB_BOOKMARKS] ?: emptySet()).toMutableSet()
            val deletedSet = (prefs[KEY_DELETED_PRESET_WEB_BOOKMARKS] ?: emptySet()).toMutableSet()
            if (enabled) {
                enabledSet.add(cleanId)
                disabledSet.remove(cleanId)
                deletedSet.remove(cleanId)
                val pkg = "com.bookmark.$cleanId.portal"
                val hidden = (prefs[KEY_HIDDEN_APPS] ?: emptySet()).toMutableSet()
                if (hidden.remove(pkg)) {
                    prefs[KEY_HIDDEN_APPS] = hidden
                }
            } else {
                enabledSet.remove(cleanId)
                disabledSet.add(cleanId)
            }
            prefs[KEY_ENABLED_PRESET_WEB_BOOKMARKS] = enabledSet
            prefs[KEY_DISABLED_PRESET_WEB_BOOKMARKS] = disabledSet
            prefs[KEY_DELETED_PRESET_WEB_BOOKMARKS] = deletedSet
        }
    }

    suspend fun deletePresetWebBookmark(id: String) {
        val cleanId = id.trim()
        if (!isPresetWebBookmarkId(cleanId)) return
        editProfilePrefs { prefs ->
            val enabledSet = (prefs[KEY_ENABLED_PRESET_WEB_BOOKMARKS] ?: emptySet()).toMutableSet()
            val disabledSet = (prefs[KEY_DISABLED_PRESET_WEB_BOOKMARKS] ?: emptySet()).toMutableSet()
            val deletedSet = (prefs[KEY_DELETED_PRESET_WEB_BOOKMARKS] ?: emptySet()).toMutableSet()
            enabledSet.remove(cleanId)
            disabledSet.add(cleanId)
            deletedSet.add(cleanId)
            prefs[KEY_ENABLED_PRESET_WEB_BOOKMARKS] = enabledSet
            prefs[KEY_DISABLED_PRESET_WEB_BOOKMARKS] = disabledSet
            prefs[KEY_DELETED_PRESET_WEB_BOOKMARKS] = deletedSet
        }
    }

    suspend fun restoreDeletedPresetWebBookmarks() {
        editProfilePrefs { prefs ->
            prefs[KEY_DELETED_PRESET_WEB_BOOKMARKS] = emptySet()
        }
    }

    suspend fun addCustomWebBookmark(title: String, url: String, iconUrl: String = ""): String {
        val cleanTitle = title.trim().replace("|", " ")
        var cleanUrl = url.trim()
        if (cleanTitle.isBlank() || cleanUrl.isBlank()) return ""
        if (!cleanUrl.startsWith("http://", ignoreCase = true) &&
            !cleanUrl.startsWith("https://", ignoreCase = true)
        ) {
            cleanUrl = "https://$cleanUrl"
        }
        val cleanIcon = iconUrl.trim().replace("|", "%7C")
        val id = System.currentTimeMillis().toString(36)
        editProfilePrefs { prefs ->
            val current = (prefs[KEY_CUSTOM_WEB_BOOKMARKS] ?: emptySet()).toMutableSet()
            current.add(if (cleanIcon.isNotBlank()) "$id|$cleanTitle|$cleanUrl|$cleanIcon" else "$id|$cleanTitle|$cleanUrl")
            prefs[KEY_CUSTOM_WEB_BOOKMARKS] = current
        }
        return id
    }

    suspend fun updateCustomWebBookmarkIcon(id: String, iconUrl: String) {
        val cleanId = id.trim()
        val cleanIcon = iconUrl.trim().replace("|", "%7C")
        if (cleanId.isBlank() || cleanIcon.isBlank()) return
        editProfilePrefs { prefs ->
            if (isPresetWebBookmarkId(cleanId)) {
                val icons = (prefs[KEY_PRESET_WEB_BOOKMARK_ICONS] ?: emptySet()).toMutableSet()
                icons.removeAll { it.substringBefore("|") == cleanId }
                icons.add("$cleanId|$cleanIcon")
                prefs[KEY_PRESET_WEB_BOOKMARK_ICONS] = icons
                return@editProfilePrefs
            }
            val current = (prefs[KEY_CUSTOM_WEB_BOOKMARKS] ?: emptySet()).toMutableSet()
            val existing = current.firstOrNull { it.substringBefore("|") == cleanId } ?: return@editProfilePrefs
            val parts = existing.split("|", limit = 4)
            if (parts.size >= 3) {
                current.remove(existing)
                current.add("${parts[0]}|${parts[1]}|${parts[2]}|$cleanIcon")
                prefs[KEY_CUSTOM_WEB_BOOKMARKS] = current
            }
        }
    }

    suspend fun removeCustomWebBookmark(id: String) {
        val cleanId = id.trim()
        if (cleanId.isBlank()) return
        if (isPresetWebBookmarkId(cleanId)) {
            deletePresetWebBookmark(cleanId)
            return
        }
        ps.salsa.tvlauncher.util.WebBookmarkIconResolver.deleteCachedIcon(context, cleanId)
        editProfilePrefs { prefs ->
            val current = (prefs[KEY_CUSTOM_WEB_BOOKMARKS] ?: emptySet()).toMutableSet()
            current.removeAll { it.substringBefore("|") == cleanId }
            prefs[KEY_CUSTOM_WEB_BOOKMARKS] = current

            val enabledSet = (prefs[KEY_ENABLED_PRESET_WEB_BOOKMARKS] ?: emptySet()).toMutableSet()
            val disabledSet = (prefs[KEY_DISABLED_PRESET_WEB_BOOKMARKS] ?: emptySet()).toMutableSet()
            if (enabledSet.remove(cleanId)) prefs[KEY_ENABLED_PRESET_WEB_BOOKMARKS] = enabledSet
            if (disabledSet.remove(cleanId)) prefs[KEY_DISABLED_PRESET_WEB_BOOKMARKS] = disabledSet
        }
    }

    val useDynamicColorFlow: Flow<Boolean> = prefFlow { prefs ->
        prefs[KEY_USE_DYNAMIC_COLOR] ?: false
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        editProfilePrefs { prefs ->
            prefs[KEY_USE_DYNAMIC_COLOR] = enabled
        }
    }

    // --- Photo Slideshow Screensaver Preferences ---

    val slideshowSourceFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_SLIDESHOW_SOURCE] ?: "online_all"
    }

    suspend fun setSlideshowSource(source: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_SLIDESHOW_SOURCE] = source
        }
    }

    val slideshowFolderUriFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_SLIDESHOW_FOLDER_URI] ?: ""
    }

    suspend fun setSlideshowFolderUri(uri: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_SLIDESHOW_FOLDER_URI] = uri.trim()
        }
    }

    val slideshowCustomPhotosFlow: Flow<Set<String>> = prefFlow { prefs ->
        prefs[KEY_SLIDESHOW_CUSTOM_PHOTOS] ?: emptySet()
    }

    suspend fun addSlideshowCustomPhotos(uris: Collection<String>) {
        editProfilePrefs { prefs ->
            val current = (prefs[KEY_SLIDESHOW_CUSTOM_PHOTOS] ?: emptySet()).toMutableSet()
            uris.map { it.trim() }.filter { it.isNotBlank() }.forEach { current.add(it) }
            prefs[KEY_SLIDESHOW_CUSTOM_PHOTOS] = current
        }
    }

    suspend fun clearSlideshowCustomPhotos() {
        editProfilePrefs { prefs ->
            prefs[KEY_SLIDESHOW_CUSTOM_PHOTOS] = emptySet()
        }
    }

    val slideshowIntervalSecFlow: Flow<Int> = prefFlow { prefs ->
        prefs[KEY_SLIDESHOW_INTERVAL_SEC] ?: 10
    }

    suspend fun setSlideshowIntervalSec(seconds: Int) {
        editProfilePrefs { prefs ->
            prefs[KEY_SLIDESHOW_INTERVAL_SEC] = seconds.coerceIn(3, 600)
        }
    }

    val slideshowMotionFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_SLIDESHOW_MOTION] ?: "ken_burns"
    }

    suspend fun setSlideshowMotion(motion: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_SLIDESHOW_MOTION] = motion
        }
    }

    val slideshowTransitionFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_SLIDESHOW_TRANSITION] ?: "crossfade"
    }

    suspend fun setSlideshowTransition(transition: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_SLIDESHOW_TRANSITION] = transition
        }
    }

    val slideshowEffectFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_SLIDESHOW_EFFECT] ?: "snow"
    }

    suspend fun setSlideshowEffect(effect: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_SLIDESHOW_EFFECT] = effect
        }
    }

    val slideshowClockModeFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_SLIDESHOW_CLOCK_MODE] ?: "corner_full"
    }

    suspend fun setSlideshowClockMode(mode: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_SLIDESHOW_CLOCK_MODE] = mode
        }
    }

    val slideshowMusicModeFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_SLIDESHOW_MUSIC_MODE] ?: "off"
    }

    suspend fun setSlideshowMusicMode(mode: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_SLIDESHOW_MUSIC_MODE] = mode
        }
    }

    val slideshowCustomMusicUriFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_SLIDESHOW_CUSTOM_MUSIC_URI] ?: ""
    }

    suspend fun setSlideshowCustomMusicUri(uri: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_SLIDESHOW_CUSTOM_MUSIC_URI] = uri.trim()
        }
    }

    val slideshowMusicVolumeFlow: Flow<Int> = prefFlow { prefs ->
        prefs[KEY_SLIDESHOW_MUSIC_VOLUME] ?: 50
    }

    suspend fun setSlideshowMusicVolume(percent: Int) {
        editProfilePrefs { prefs ->
            prefs[KEY_SLIDESHOW_MUSIC_VOLUME] = percent.coerceIn(10, 100)
        }
    }

    val slideshowShuffleFlow: Flow<Boolean> = prefFlow { prefs ->
        prefs[KEY_SLIDESHOW_SHUFFLE] ?: true
    }

    suspend fun setSlideshowShuffle(shuffle: Boolean) {
        editProfilePrefs { prefs ->
            prefs[KEY_SLIDESHOW_SHUFFLE] = shuffle
        }
    }

    val slideshowDimLevelFlow: Flow<Int> = prefFlow { prefs ->
        prefs[KEY_SLIDESHOW_DIM_LEVEL] ?: 20
    }

    suspend fun setSlideshowDimLevel(percent: Int) {
        editProfilePrefs { prefs ->
            prefs[KEY_SLIDESHOW_DIM_LEVEL] = percent.coerceIn(0, 70)
        }
    }

    val broadcastTextLinesFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_BROADCAST_TEXT_LINES] ?: ""
    }

    suspend fun setBroadcastTextLines(text: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_BROADCAST_TEXT_LINES] = text
        }
    }

    val broadcastLineDurationSecFlow: Flow<Int> = prefFlow { prefs ->
        prefs[KEY_BROADCAST_LINE_DURATION_SEC] ?: 5
    }

    suspend fun setBroadcastLineDurationSec(seconds: Int) {
        editProfilePrefs { prefs ->
            prefs[KEY_BROADCAST_LINE_DURATION_SEC] = seconds.coerceIn(3, 30)
        }
    }

    val broadcastMusicModeFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_BROADCAST_MUSIC_MODE] ?: "off"
    }

    suspend fun setBroadcastMusicMode(mode: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_BROADCAST_MUSIC_MODE] = mode
        }
    }

    val broadcastCustomMusicUriFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_BROADCAST_CUSTOM_MUSIC_URI] ?: ""
    }

    suspend fun setBroadcastCustomMusicUri(uri: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_BROADCAST_CUSTOM_MUSIC_URI] = uri.trim()
        }
    }

    val broadcastMusicVolumeFlow: Flow<Int> = prefFlow { prefs ->
        prefs[KEY_BROADCAST_MUSIC_VOLUME] ?: 50
    }

    suspend fun setBroadcastMusicVolume(percent: Int) {
        editProfilePrefs { prefs ->
            prefs[KEY_BROADCAST_MUSIC_VOLUME] = percent.coerceIn(10, 100)
        }
    }

    val broadcastThemeFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_BROADCAST_THEME] ?: "studio_classic"
    }

    suspend fun setBroadcastTheme(themeId: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_BROADCAST_THEME] = themeId
        }
    }

    val broadcastVoiceEnabledFlow: Flow<Boolean> = prefFlow { prefs ->
        prefs[KEY_BROADCAST_VOICE_ENABLED] ?: false
    }

    suspend fun setBroadcastVoiceEnabled(enabled: Boolean) {
        editProfilePrefs { prefs ->
            prefs[KEY_BROADCAST_VOICE_ENABLED] = enabled
        }
    }

    val headerControlModeFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_HEADER_CONTROL_MODE] ?: "both"
    }

    suspend fun setHeaderControlMode(mode: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_HEADER_CONTROL_MODE] = mode
        }
    }

    val lowRamModeFlow: Flow<Boolean> = prefFlow { prefs ->
        prefs[KEY_LOW_RAM_MODE] ?: run {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? android.app.ActivityManager
            am?.isLowRamDevice == true
        }
    }

    suspend fun setLowRamMode(enabled: Boolean) {
        editProfilePrefs { prefs ->
            prefs[KEY_LOW_RAM_MODE] = enabled
        }
    }

    val nightComfortModeFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_NIGHT_COMFORT_MODE] ?: "off"
    }

    suspend fun setNightComfortMode(mode: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_NIGHT_COMFORT_MODE] = mode
        }
    }

    val isWeatherEnabledFlow: Flow<Boolean> = prefFlow { prefs ->
        prefs[KEY_WEATHER_ENABLED] ?: true
    }

    suspend fun setWeatherEnabled(enabled: Boolean) {
        editProfilePrefs { prefs ->
            prefs[KEY_WEATHER_ENABLED] = enabled
        }
    }

    val newsVoiceEnabledFlow: Flow<Boolean> = prefFlow { prefs ->
        prefs[KEY_NEWS_VOICE_ENABLED] ?: false
    }

    suspend fun setNewsVoiceEnabled(enabled: Boolean) {
        editProfilePrefs { prefs ->
            prefs[KEY_NEWS_VOICE_ENABLED] = enabled
        }
    }

    val dashboardSoundModeFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_DASHBOARD_SOUND_MODE] ?: "off"
    }

    suspend fun setDashboardSoundMode(mode: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_DASHBOARD_SOUND_MODE] = mode
        }
    }

    val dashboardCustomSoundUriFlow: Flow<String> = prefFlow { prefs ->
        prefs[KEY_DASHBOARD_CUSTOM_SOUND_URI] ?: ""
    }

    suspend fun setDashboardCustomSoundUri(uri: String) {
        editProfilePrefs { prefs ->
            prefs[KEY_DASHBOARD_CUSTOM_SOUND_URI] = uri.trim()
        }
    }

    val dashboardSoundVolumeFlow: Flow<Int> = prefFlow { prefs ->
        prefs[KEY_DASHBOARD_SOUND_VOLUME] ?: 25
    }

    suspend fun setDashboardSoundVolume(percent: Int) {
        editProfilePrefs { prefs ->
            prefs[KEY_DASHBOARD_SOUND_VOLUME] = percent.coerceIn(5, 100)
        }
    }

    val economicIndicesFlow: Flow<List<String>> = prefFlow { prefs ->
        val raw = prefs[KEY_ECONOMIC_INDICES] ?: "sp500,nasdaq,dow,dxy"
        raw.split(",").map { it.trim() }.filter { it.isNotBlank() }.ifEmpty {
            listOf("sp500", "nasdaq", "dow", "dxy")
        }
    }

    suspend fun setEconomicIndices(ids: List<String>) {
        editProfilePrefs { prefs ->
            prefs[KEY_ECONOMIC_INDICES] = ids.joinToString(",")
        }
    }

    val economicCommoditiesFlow: Flow<List<String>> = prefFlow { prefs ->
        val raw = prefs[KEY_ECONOMIC_COMMODITIES] ?: "gold,brent,btc,eth"
        raw.split(",").map { it.trim() }.filter { it.isNotBlank() }.ifEmpty {
            listOf("gold", "brent", "btc", "eth")
        }
    }

    suspend fun setEconomicCommodities(ids: List<String>) {
        editProfilePrefs { prefs ->
            prefs[KEY_ECONOMIC_COMMODITIES] = ids.joinToString(",")
        }
    }

    val economicForexFlow: Flow<List<String>> = prefFlow { prefs ->
        val raw = prefs[KEY_ECONOMIC_FOREX] ?: "eur_usd,gbp_usd,usd_jpy,usd_sar"
        raw.split(",").map { it.trim() }.filter { it.isNotBlank() }.ifEmpty {
            listOf("eur_usd", "gbp_usd", "usd_jpy", "usd_sar")
        }
    }

    suspend fun setEconomicForex(ids: List<String>) {
        editProfilePrefs { prefs ->
            prefs[KEY_ECONOMIC_FOREX] = ids.joinToString(",")
        }
    }

    val footballLeaguesFlow: Flow<List<String>> = prefFlow { prefs ->
        val raw = prefs[KEY_FOOTBALL_LEAGUES] ?: "premier_league,la_liga,serie_a,champions_league"
        raw.split(",").map { it.trim() }.filter { it.isNotBlank() }.ifEmpty {
            listOf("premier_league", "la_liga", "serie_a", "champions_league")
        }
    }

    suspend fun setFootballLeagues(ids: List<String>) {
        editProfilePrefs { prefs ->
            prefs[KEY_FOOTBALL_LEAGUES] = ids.joinToString(",")
        }
    }

    val footballClubsFlow: Flow<Set<String>> = prefFlow { prefs ->
        val raw = prefs[KEY_FOOTBALL_CLUBS] ?: ""
        if (raw.isBlank()) emptySet()
        else raw.split(",").map { it.trim() }.filter { it.isNotBlank() }.toSet()
    }

    suspend fun setFootballClubs(ids: Set<String>) {
        editProfilePrefs { prefs ->
            prefs[KEY_FOOTBALL_CLUBS] = ids.joinToString(",")
        }
    }

    val deletedOnlineWallpapersFlow: Flow<Set<String>> = prefFlow { prefs ->
        prefs[KEY_DELETED_ONLINE_WALLPAPERS] ?: emptySet()
    }

    suspend fun deleteOnlineWallpaper(wallpaperId: String) {
        editProfilePrefs { prefs ->
            val currentDeleted = prefs[KEY_DELETED_ONLINE_WALLPAPERS] ?: emptySet()
            prefs[KEY_DELETED_ONLINE_WALLPAPERS] = currentDeleted + wallpaperId
            val currentCustom = prefs[KEY_CUSTOM_ONLINE_WALLPAPERS] ?: emptySet()
            val updatedCustom = currentCustom.filterNot { it.startsWith("$wallpaperId|||") }.toSet()
            if (updatedCustom.size != currentCustom.size) {
                prefs[KEY_CUSTOM_ONLINE_WALLPAPERS] = updatedCustom
            }
        }
    }

    suspend fun restoreDeletedOnlineWallpapers() {
        editProfilePrefs { prefs ->
            prefs[KEY_DELETED_ONLINE_WALLPAPERS] = emptySet()
        }
    }

    val customOnlineWallpapersFlow: Flow<List<ps.salsa.tvlauncher.ui.settings.UnsplashWallpaper>> = prefFlow { prefs ->
        val rawSet = prefs[KEY_CUSTOM_ONLINE_WALLPAPERS] ?: emptySet()
        rawSet.mapNotNull { entry ->
            val parts = entry.split("|||")
            if (parts.size >= 4) {
                ps.salsa.tvlauncher.ui.settings.UnsplashWallpaper(
                    id = parts[0],
                    title = parts[1],
                    photoId = parts[3],
                    customThumbUrl = parts[2],
                    customFullUrl = parts[3]
                )
            } else {
                null
            }
        }
    }

    suspend fun addCustomOnlineWallpaper(wallpaper: ps.salsa.tvlauncher.ui.settings.UnsplashWallpaper) {
        editProfilePrefs { prefs ->
            val current = prefs[KEY_CUSTOM_ONLINE_WALLPAPERS] ?: emptySet()
            val cleanTitle = wallpaper.title.replace("|||", " ").trim().ifBlank { "4K Wallpaper" }
            val cleanFullUrl = wallpaper.fullUrl.trim()
            val serialized = "${wallpaper.id}|||$cleanTitle|||${wallpaper.thumbnailUrl.trim()}|||$cleanFullUrl"
            val filtered = current.filterNot { entry ->
                val parts = entry.split("|||")
                entry.startsWith("${wallpaper.id}|||") || parts.getOrNull(3)?.trim() == cleanFullUrl
            }.toSet()
            prefs[KEY_CUSTOM_ONLINE_WALLPAPERS] = filtered + serialized
            val deleted = prefs[KEY_DELETED_ONLINE_WALLPAPERS] ?: emptySet()
            if (wallpaper.id in deleted) {
                prefs[KEY_DELETED_ONLINE_WALLPAPERS] = deleted - wallpaper.id
            }
        }
    }

    // --- Multi-User Profiles & Per-Profile Section Visibility / Locks ---

    private fun parseUserProfiles(raw: String?): List<UserProfile> {
        val list = mutableListOf<UserProfile>()
        if (!raw.isNullOrBlank()) {
            for (line in raw.split("\n")) {
                if (line.isBlank()) continue
                val parts = line.split("|")
                if (parts.size >= 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
                    val rawAvatar = parts.getOrElse(2) { "person" }.trim()
                    val normalizedAvatar = when (rawAvatar) {
                        "", "crown", "star" -> "person"
                        "rocket" -> "tv"
                        else -> rawAvatar
                    }
                    val parsedPin = parts.getOrElse(4) { "" }.trim()
                    val hasExplicitSwitchLock = parts.size >= 7
                    val requireSwitchLock = if (hasExplicitSwitchLock) {
                        parts.getOrElse(6) { "false" }.toBoolean() && parsedPin.isNotEmpty()
                    } else {
                        parsedPin.isNotEmpty()
                    }
                    val parsedKidsThemeId = parts.getOrElse(7) { "unicorn" }.trim().ifBlank { "unicorn" }
                    val parsedKidsSoundsEnabled = parts.getOrElse(8) { "true" }.trim().toBooleanStrictOrNull() ?: true
                    val parsedKidsWallpaperUri = parts.getOrElse(9) { "" }.trim()
                    list.add(
                        UserProfile(
                            id = parts[0].trim(),
                            name = parts[1].trim(),
                            avatarId = normalizedAvatar,
                            accentColorHex = parts.getOrElse(3) { "" }.toLongOrNull() ?: ps.salsa.tvlauncher.ui.theme.DEFAULT_GOLD_ACCENT_HEX,
                            pin = parsedPin,
                            isKidsProfile = parts.getOrElse(5) { "false" }.toBoolean(),
                            requirePinEntryOnSwitch = requireSwitchLock,
                            kidsThemeId = parsedKidsThemeId,
                            kidsSoundsEnabled = parsedKidsSoundsEnabled,
                            kidsWallpaperUri = parsedKidsWallpaperUri
                        )
                    )
                }
            }
        }
        if (list.none { it.id == DEFAULT_PROFILE_ID }) {
            list.add(
                0,
                UserProfile(
                    id = DEFAULT_PROFILE_ID,
                    name = "Main",
                    avatarId = "person",
                    accentColorHex = ps.salsa.tvlauncher.ui.theme.DEFAULT_GOLD_ACCENT_HEX,
                    pin = "",
                    isKidsProfile = false,
                    requirePinEntryOnSwitch = false
                )
            )
        }
        return list
    }

    private fun serializeUserProfiles(profiles: List<UserProfile>): String {
        return profiles.joinToString("\n") { p ->
            val cleanName = p.name.replace("|", " ").replace("\n", " ").trim().ifBlank { "User" }
            val cleanPin = p.pin.replace("|", "").replace("\n", "").trim()
            val lockOnSwitch = p.requirePinEntryOnSwitch && cleanPin.isNotEmpty()
            val cleanTheme = p.kidsThemeId.replace("|", "").replace("\n", "").trim().ifBlank { "unicorn" }
            val cleanKidsWallpaper = p.kidsWallpaperUri.replace("|", "").replace("\n", "").trim()
            "${p.id}|$cleanName|${p.avatarId}|${p.accentColorHex}|$cleanPin|${p.isKidsProfile}|$lockOnSwitch|$cleanTheme|${p.kidsSoundsEnabled}|$cleanKidsWallpaper"
        }
    }

    val profilesFlow: Flow<List<UserProfile>> = context.dataStore.data
        .map { raw -> parseUserProfiles(raw[KEY_USER_PROFILES]) }
        .distinctUntilChanged()

    val activeProfileIdFlow: Flow<String> = context.dataStore.data
        .map { raw ->
            val profiles = parseUserProfiles(raw[KEY_USER_PROFILES])
            val savedId = raw[KEY_ACTIVE_PROFILE_ID]?.ifBlank { DEFAULT_PROFILE_ID } ?: DEFAULT_PROFILE_ID
            val resolved = if (profiles.any { it.id == savedId }) savedId else DEFAULT_PROFILE_ID
            updateCachedActiveProfileId(context, resolved)
            resolved
        }
        .distinctUntilChanged()

    val activeProfileFlow: Flow<UserProfile> = context.dataStore.data
        .map { raw ->
            val profiles = parseUserProfiles(raw[KEY_USER_PROFILES])
            val savedId = raw[KEY_ACTIVE_PROFILE_ID]?.ifBlank { DEFAULT_PROFILE_ID } ?: DEFAULT_PROFILE_ID
            val active = profiles.firstOrNull { it.id == savedId } ?: profiles.first()
            updateCachedActiveProfileId(context, active.id)
            cacheAccentColorHex(active.accentColorHex)
            active
        }
        .distinctUntilChanged()

    val hiddenHomeSectionsFlow: Flow<Set<String>> = prefFlow { prefs ->
        prefs[KEY_HIDDEN_HOME_SECTIONS] ?: emptySet()
    }

    val lockedHomeSectionsFlow: Flow<Set<String>> = prefFlow { prefs ->
        prefs[KEY_LOCKED_HOME_SECTIONS] ?: emptySet()
    }

    fun getHiddenSectionsForProfileFlow(profileId: String): Flow<Set<String>> =
        context.dataStore.data.map { raw ->
            raw[resolveScopedKey(KEY_HIDDEN_HOME_SECTIONS, profileId)] ?: emptySet()
        }.distinctUntilChanged()

    fun getLockedSectionsForProfileFlow(profileId: String): Flow<Set<String>> =
        context.dataStore.data.map { raw ->
            raw[resolveScopedKey(KEY_LOCKED_HOME_SECTIONS, profileId)] ?: emptySet()
        }.distinctUntilChanged()

    suspend fun setHomeSectionHidden(sectionId: String, hidden: Boolean) {
        val clean = sectionId.trim().lowercase()
        if (clean.isBlank()) return
        editProfilePrefs { prefs ->
            val current = (prefs[KEY_HIDDEN_HOME_SECTIONS] ?: emptySet()).toMutableSet()
            if (hidden) current.add(clean) else current.remove(clean)
            prefs[KEY_HIDDEN_HOME_SECTIONS] = current
        }
    }

    suspend fun setHomeSectionLocked(sectionId: String, locked: Boolean) {
        val clean = sectionId.trim().lowercase()
        if (clean.isBlank()) return
        editProfilePrefs { prefs ->
            val current = (prefs[KEY_LOCKED_HOME_SECTIONS] ?: emptySet()).toMutableSet()
            if (locked) current.add(clean) else current.remove(clean)
            prefs[KEY_LOCKED_HOME_SECTIONS] = current
        }
    }

    suspend fun setProfileSectionsConfig(
        profileId: String,
        hiddenSections: Set<String>,
        lockedSections: Set<String>
    ) {
        context.dataStore.edit { raw ->
            raw[resolveScopedKey(KEY_HIDDEN_HOME_SECTIONS, profileId)] =
                hiddenSections.map { it.trim().lowercase() }.filter { it.isNotBlank() }.toSet()
            raw[resolveScopedKey(KEY_LOCKED_HOME_SECTIONS, profileId)] =
                lockedSections.map { it.trim().lowercase() }.filter { it.isNotBlank() }.toSet()
        }
    }

    val profileFavoriteChannelKeysFlow: Flow<List<String>?> = prefFlow { prefs ->
        val raw = prefs[KEY_PROFILE_FAV_CHANNEL_KEYS]
        when {
            raw == null -> null
            raw.isBlank() -> emptyList()
            else -> raw.split("|||").map { it.trim() }.filter { it.isNotBlank() }
        }
    }

    suspend fun setProfileFavoriteChannelKeys(keys: List<String>) {
        editProfilePrefs { prefs ->
            prefs[KEY_PROFILE_FAV_CHANNEL_KEYS] = keys.map { it.trim() }.filter { it.isNotBlank() }.distinct().joinToString("|||")
        }
    }

    fun getProfileFavoriteChannelKeysForProfileFlow(profileId: String): Flow<List<String>?> =
        context.dataStore.data.map { raw ->
            val rawVal = raw[resolveScopedKey(KEY_PROFILE_FAV_CHANNEL_KEYS, profileId)]
            when {
                rawVal == null -> null
                rawVal.isBlank() -> emptyList()
                else -> rawVal.split("|||").map { it.trim() }.filter { it.isNotBlank() }
            }
        }.distinctUntilChanged()

    suspend fun setProfileFavoriteChannelKeysForProfile(profileId: String, keys: List<String>) {
        context.dataStore.edit { raw ->
            raw[resolveScopedKey(KEY_PROFILE_FAV_CHANNEL_KEYS, profileId)] =
                keys.map { it.trim() }.filter { it.isNotBlank() }.distinct().joinToString("|||")
        }
    }

    data class ProfileWebContentConfig(
        val enabledPresetIds: Set<String> = PRESET_WEB_BOOKMARKS.filter { it.defaultEnabled }.map { it.id }.toSet(),
        val customWebSites: List<WebBookmark> = emptyList(),
        val customWebGames: List<WebBookmark> = emptyList()
    )

    fun getProfileWebContentConfigFlow(profileId: String): Flow<ProfileWebContentConfig> =
        context.dataStore.data.map { raw ->
            val enabledIds = raw[resolveScopedKey(KEY_ENABLED_PRESET_WEB_BOOKMARKS, profileId)] ?: emptySet()
            val disabledIds = raw[resolveScopedKey(KEY_DISABLED_PRESET_WEB_BOOKMARKS, profileId)] ?: emptySet()
            val deletedIds = raw[resolveScopedKey(KEY_DELETED_PRESET_WEB_BOOKMARKS, profileId)] ?: emptySet()
            val hiddenApps = raw[resolveScopedKey(KEY_HIDDEN_APPS, profileId)] ?: emptySet()
            val customGames = raw[resolveScopedKey(KEY_CUSTOM_GAMES, profileId)] ?: emptySet()

            val activePresets = PRESET_WEB_BOOKMARKS
                .filter { preset ->
                    isPresetBookmarkActive(preset, enabledIds, disabledIds, deletedIds) &&
                        !hiddenApps.contains("com.bookmark.${preset.id}.portal")
                }
                .map { it.id }
                .toSet()

            val rawCustom = raw[resolveScopedKey(KEY_CUSTOM_WEB_BOOKMARKS, profileId)] ?: emptySet()
            val sites = mutableListOf<WebBookmark>()
            val games = mutableListOf<WebBookmark>()
            for (entry in rawCustom) {
                val parts = entry.split("|", limit = 4)
                if (
                    parts.size >= 3 &&
                    parts[0].isNotBlank() &&
                    parts[1].isNotBlank() &&
                    parts[2].isNotBlank() &&
                    parts[0] != "preset_youtube_kids" &&
                    !parts[2].contains("youtubekids.com", ignoreCase = true)
                ) {
                    val id = parts[0]
                    val pkg = "com.bookmark.$id.portal"
                    val isGame = customGames.contains(pkg)
                    val bm = WebBookmark(
                        id = id,
                        title = parts[1],
                        url = parts[2],
                        iconUrl = parts.getOrElse(3) { "" },
                        isEnabled = !disabledIds.contains(id) && !hiddenApps.contains(pkg),
                        isPreset = false,
                        defaultIsGame = isGame
                    )
                    if (isGame) games.add(bm) else sites.add(bm)
                }
            }
            ProfileWebContentConfig(
                enabledPresetIds = activePresets,
                customWebSites = sites.sortedBy { it.title.lowercase() },
                customWebGames = games.sortedBy { it.title.lowercase() }
            )
        }.distinctUntilChanged()

    fun getCustomProfileChannelsForProfileFlow(profileId: String): Flow<List<IptvChannel>> =
        context.dataStore.data.map { raw ->
            val set = raw[resolveScopedKey(KEY_CUSTOM_PROFILE_CHANNELS, profileId)] ?: emptySet()
            val list = mutableListOf<IptvChannel>()
            var idx = 0
            for (entry in set) {
                val parts = entry.split("|", limit = 5)
                if (parts.size >= 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
                    idx++
                    val name = parts[0]
                    val url = parts[1]
                    val group = parts.getOrElse(2) { "Kids" }.ifBlank { "Kids" }
                    val logo = parts.getOrElse(3) { "" }
                    val tvg = parts.getOrElse(4) { "" }
                    list.add(
                        IptvChannel(
                            id = -(idx.toLong()),
                            name = name,
                            logoUrl = logo,
                            groupTitle = group,
                            streamUrl = url,
                            isFavorite = true,
                            orderIndex = idx,
                            playlistId = -1L,
                            tvgId = tvg
                        )
                    )
                }
            }
            list
        }.distinctUntilChanged()

    suspend fun addCustomProfileChannelForProfile(
        profileId: String,
        name: String,
        streamUrl: String,
        groupTitle: String = "Kids"
    ): IptvChannel? {
        val cleanName = name.trim()
        val cleanUrl = streamUrl.trim()
        if (cleanName.isBlank() || cleanUrl.isBlank()) return null
        val normalizedUrl = if (
            cleanUrl.startsWith("http://", ignoreCase = true) ||
            cleanUrl.startsWith("https://", ignoreCase = true) ||
            cleanUrl.startsWith("rtmp://", ignoreCase = true) ||
            cleanUrl.startsWith("rtsp://", ignoreCase = true)
        ) {
            cleanUrl
        } else {
            "https://$cleanUrl"
        }
        val cleanGroup = groupTitle.trim().ifBlank { "Kids" }
        var added: IptvChannel? = null
        context.dataStore.edit { raw ->
            val key = resolveScopedKey(KEY_CUSTOM_PROFILE_CHANNELS, profileId)
            val current = (raw[key] ?: emptySet()).toMutableSet()
            val entry = "$cleanName|$normalizedUrl|$cleanGroup||"
            current.add(entry)
            raw[key] = current
            added = IptvChannel(
                id = -(current.size.toLong()),
                name = cleanName,
                logoUrl = "",
                groupTitle = cleanGroup,
                streamUrl = normalizedUrl,
                isFavorite = true,
                orderIndex = current.size,
                playlistId = -1L,
                tvgId = ""
            )
        }
        return added
    }

    suspend fun saveProfileWebContentConfig(
        profileId: String,
        enabledPresetIds: Set<String>,
        customWebSites: List<WebBookmark>,
        customWebGames: List<WebBookmark>
    ) {
        context.dataStore.edit { raw ->
            val allPresetIds = PRESET_WEB_BOOKMARKS.map { it.id }.toSet()
            val cleanEnabledPresets = enabledPresetIds.intersect(allPresetIds)
            val cleanDisabledPresets = allPresetIds - cleanEnabledPresets

            val deletedSet = (raw[resolveScopedKey(KEY_DELETED_PRESET_WEB_BOOKMARKS, profileId)] ?: emptySet()).toMutableSet()
            deletedSet.removeAll(cleanEnabledPresets)

            val hiddenApps = (raw[resolveScopedKey(KEY_HIDDEN_APPS, profileId)] ?: emptySet()).toMutableSet()
            val customGames = (raw[resolveScopedKey(KEY_CUSTOM_GAMES, profileId)] ?: emptySet()).toMutableSet()
            val customNonGames = (raw[resolveScopedKey(KEY_CUSTOM_NON_GAMES, profileId)] ?: emptySet()).toMutableSet()
            val customWebApps = (raw[resolveScopedKey(KEY_CUSTOM_WEB_APPS, profileId)] ?: emptySet()).toMutableSet()
            val customNonWebApps = (raw[resolveScopedKey(KEY_CUSTOM_NON_WEB_APPS, profileId)] ?: emptySet()).toMutableSet()

            for (presetId in cleanEnabledPresets) {
                hiddenApps.remove("com.bookmark.$presetId.portal")
            }

            val serializedCustom = linkedSetOf<String>()
            for (site in customWebSites) {
                val cleanId = site.id.trim().ifBlank { System.currentTimeMillis().toString(36) }
                val cleanTitle = site.title.trim().replace("|", " ")
                val rawUrl = site.url.trim()
                if (cleanTitle.isBlank() || rawUrl.isBlank()) continue
                val cleanUrl = if (
                    rawUrl.startsWith("http://", ignoreCase = true) ||
                    rawUrl.startsWith("https://", ignoreCase = true)
                ) rawUrl else "https://$rawUrl"
                val cleanIcon = site.iconUrl.trim().replace("|", "%7C")
                serializedCustom.add(
                    if (cleanIcon.isNotBlank()) "$cleanId|$cleanTitle|$cleanUrl|$cleanIcon"
                    else "$cleanId|$cleanTitle|$cleanUrl"
                )
                val pkg = "com.bookmark.$cleanId.portal"
                customGames.remove(pkg)
                customNonWebApps.remove(pkg)
                customWebApps.add(pkg)
                hiddenApps.remove(pkg)
            }

            for (game in customWebGames) {
                val cleanId = game.id.trim().ifBlank { System.currentTimeMillis().toString(36) }
                val cleanTitle = game.title.trim().replace("|", " ")
                val rawUrl = game.url.trim()
                if (cleanTitle.isBlank() || rawUrl.isBlank()) continue
                val cleanUrl = if (
                    rawUrl.startsWith("http://", ignoreCase = true) ||
                    rawUrl.startsWith("https://", ignoreCase = true)
                ) rawUrl else "https://$rawUrl"
                val cleanIcon = game.iconUrl.trim().replace("|", "%7C")
                serializedCustom.add(
                    if (cleanIcon.isNotBlank()) "$cleanId|$cleanTitle|$cleanUrl|$cleanIcon"
                    else "$cleanId|$cleanTitle|$cleanUrl"
                )
                val pkg = "com.bookmark.$cleanId.portal"
                customGames.add(pkg)
                customNonGames.remove(pkg)
                customWebApps.remove(pkg)
                hiddenApps.remove(pkg)
            }

            raw[resolveScopedKey(KEY_ENABLED_PRESET_WEB_BOOKMARKS, profileId)] = cleanEnabledPresets
            raw[resolveScopedKey(KEY_DISABLED_PRESET_WEB_BOOKMARKS, profileId)] = cleanDisabledPresets
            raw[resolveScopedKey(KEY_DELETED_PRESET_WEB_BOOKMARKS, profileId)] = deletedSet
            raw[resolveScopedKey(KEY_CUSTOM_WEB_BOOKMARKS, profileId)] = serializedCustom
            raw[resolveScopedKey(KEY_CUSTOM_GAMES, profileId)] = customGames
            raw[resolveScopedKey(KEY_CUSTOM_NON_GAMES, profileId)] = customNonGames
            raw[resolveScopedKey(KEY_CUSTOM_WEB_APPS, profileId)] = customWebApps
            raw[resolveScopedKey(KEY_CUSTOM_NON_WEB_APPS, profileId)] = customNonWebApps
            raw[resolveScopedKey(KEY_HIDDEN_APPS, profileId)] = hiddenApps
        }
    }

    suspend fun ensureDefaultProfileFavoritesSnapshot(defaultFavKeys: List<String>) {
        context.dataStore.edit { raw ->
            if (raw[KEY_PROFILE_FAV_CHANNEL_KEYS] == null) {
                raw[KEY_PROFILE_FAV_CHANNEL_KEYS] = defaultFavKeys
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
                    .distinct()
                    .joinToString("|||")
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun copyProfilePreferences(
        raw: MutablePreferences,
        fromProfileId: String,
        toProfileId: String,
        fromIsKids: Boolean = false,
        toIsKids: Boolean = false
    ) {
        if (fromProfileId == toProfileId) return
        val snapshot = raw.asMap().toMap()
        val fromPrefix = if (fromProfileId == DEFAULT_PROFILE_ID) "" else "p_${fromProfileId}_"

        for ((key, value) in snapshot) {
            val keyName = key.name
            if (GLOBAL_KEY_NAMES.contains(keyName)) continue
            val baseKeyName: String = if (fromProfileId == DEFAULT_PROFILE_ID) {
                if (keyName.startsWith("p_")) continue
                keyName
            } else {
                if (!keyName.startsWith(fromPrefix)) continue
                keyName.removePrefix(fromPrefix)
            }
            if (GLOBAL_KEY_NAMES.contains(baseKeyName) || baseKeyName == KEY_CUSTOM_PROFILE_CHANNELS.name) continue
            if (fromIsKids && !toIsKids && (baseKeyName == KEY_DNS_BLOCKER_MODE.name || baseKeyName == KEY_ADS_BLOCKER_ENABLED.name)) {
                continue
            }
            val targetName = if (toProfileId == DEFAULT_PROFILE_ID) baseKeyName else "p_${toProfileId}_$baseKeyName"
            when (value) {
                is Boolean -> raw[booleanPreferencesKey(targetName)] = value
                is Int -> raw[intPreferencesKey(targetName)] = value
                is Long -> raw[longPreferencesKey(targetName)] = value
                is String -> raw[stringPreferencesKey(targetName)] = value
                is Set<*> -> raw[stringSetPreferencesKey(targetName)] = value.filterIsInstance<String>().toSet()
            }
        }
    }

    suspend fun createProfile(
        name: String,
        avatarId: String = "person",
        accentColorHex: Long = 0xFF60A5FAL,
        pin: String = "",
        isKidsProfile: Boolean = false,
        kidsThemeId: String = "unicorn",
        kidsSoundsEnabled: Boolean = true,
        kidsWallpaperUri: String = "",
        requirePinEntryOnSwitch: Boolean = false,
        copyCurrentSettings: Boolean = true,
        hiddenSections: Set<String> = emptySet(),
        lockedSections: Set<String> = emptySet(),
        switchToNewProfile: Boolean = true
    ): UserProfile {
        val cleanName = name.replace("|", " ").replace("\n", " ").trim().ifBlank { "User" }
        val cleanPin = PinSecurity.normalizeForStorage(context, pin)
        val cleanTheme = kidsThemeId.trim().ifBlank { "unicorn" }
        val cleanWallpaper = kidsWallpaperUri.replace("|", "").replace("\n", "").trim()
        val newId = "prof_${System.currentTimeMillis().toString(36)}"
        val newProfile = UserProfile(
            id = newId,
            name = cleanName,
            avatarId = avatarId.ifBlank { if (isKidsProfile) "kids" else "person" },
            accentColorHex = accentColorHex,
            pin = cleanPin,
            isKidsProfile = isKidsProfile,
            requirePinEntryOnSwitch = requirePinEntryOnSwitch && cleanPin.isNotEmpty(),
            kidsThemeId = cleanTheme,
            kidsSoundsEnabled = kidsSoundsEnabled,
            kidsWallpaperUri = cleanWallpaper
        )

        var newActiveLang: String? = null
        context.dataStore.edit { raw ->
            val currentProfiles = parseUserProfiles(raw[KEY_USER_PROFILES]).toMutableList()
            val currentActiveId = raw[KEY_ACTIVE_PROFILE_ID]?.ifBlank { DEFAULT_PROFILE_ID } ?: DEFAULT_PROFILE_ID
            val fromIsKids = currentProfiles.firstOrNull { it.id == currentActiveId }?.isKidsProfile == true

            if (copyCurrentSettings) {
                copyProfilePreferences(
                    raw = raw,
                    fromProfileId = currentActiveId,
                    toProfileId = newId,
                    fromIsKids = fromIsKids,
                    toIsKids = isKidsProfile
                )
            } else {
                val currentLang = raw[resolveScopedKey(KEY_LANGUAGE, currentActiveId)] ?: "system"
                raw[resolveScopedKey(KEY_LANGUAGE, newId)] = currentLang
                // Initialize empty favorites list for fresh non-copied profile so it doesn't inherit global favorites
                raw[resolveScopedKey(KEY_PROFILE_FAV_CHANNEL_KEYS, newId)] = ""
            }

            if (isKidsProfile) {
                raw[resolveScopedKey(KEY_DNS_BLOCKER_MODE, newId)] = "family"
                raw[resolveScopedKey(KEY_ADS_BLOCKER_ENABLED, newId)] = true
                raw[resolveScopedKey(KEY_SCREENSAVER_MODE, newId)] = "clock_date"
                raw[resolveScopedKey(KEY_SCREENSAVER_CLOCK_THEME, newId)] = kidsClockThemeForKidsThemeId(cleanTheme)
            } else if (fromIsKids || !copyCurrentSettings) {
                raw[resolveScopedKey(KEY_DNS_BLOCKER_MODE, newId)] = "off"
                raw[resolveScopedKey(KEY_ADS_BLOCKER_ENABLED, newId)] = false
                if (fromIsKids) {
                    val copiedClockTheme = raw[resolveScopedKey(KEY_SCREENSAVER_CLOCK_THEME, newId)].orEmpty()
                    if (copiedClockTheme.startsWith("kids_")) {
                        raw[resolveScopedKey(KEY_SCREENSAVER_CLOCK_THEME, newId)] = "classic"
                    }
                }
            }

            if (cleanPin.isNotEmpty()) {
                raw[resolveScopedKey(KEY_APP_LOCK_PIN, newId)] = cleanPin
            } else {
                // Never copy another profile's PIN into a new profile unless explicitly set
                raw.remove(resolveScopedKey(KEY_APP_LOCK_PIN, newId))
            }

            if (hiddenSections.isNotEmpty()) {
                raw[resolveScopedKey(KEY_HIDDEN_HOME_SECTIONS, newId)] =
                    hiddenSections.map { it.trim().lowercase() }.toSet()
            }
            if (lockedSections.isNotEmpty()) {
                raw[resolveScopedKey(KEY_LOCKED_HOME_SECTIONS, newId)] =
                    lockedSections.map { it.trim().lowercase() }.toSet()
            }

            currentProfiles.add(newProfile)
            raw[KEY_USER_PROFILES] = serializeUserProfiles(currentProfiles)

            if (switchToNewProfile) {
                raw[KEY_ACTIVE_PROFILE_ID] = newId
                newActiveLang = raw[resolveScopedKey(KEY_LANGUAGE, newId)] ?: "system"
            }
        }
        newActiveLang?.let { lang ->
            quickPrefs.edit().putString("app_language", lang).apply()
        }
        if (switchToNewProfile) {
            updateCachedActiveProfileId(context, newProfile.id)
            cacheAccentColorHex(newProfile.accentColorHex)
        }
        return newProfile
    }

    suspend fun updateProfile(
        updated: UserProfile,
        hiddenSections: Set<String>? = null,
        lockedSections: Set<String>? = null
    ) {
        val cleanName = updated.name.replace("|", " ").replace("\n", " ").trim().ifBlank { "User" }
        val cleanPin = PinSecurity.normalizeForStorage(context, updated.pin)
        val sanitized = updated.copy(
            name = cleanName,
            pin = cleanPin,
            requirePinEntryOnSwitch = updated.requirePinEntryOnSwitch && cleanPin.isNotEmpty()
        )
        var updatedActiveAccentHex: Long? = null

        context.dataStore.edit { raw ->
            val currentProfiles = parseUserProfiles(raw[KEY_USER_PROFILES]).toMutableList()
            val idx = currentProfiles.indexOfFirst { it.id == sanitized.id }
            val previousProfile = if (idx != -1) currentProfiles[idx] else null
            if (idx != -1) {
                currentProfiles[idx] = sanitized
            } else {
                currentProfiles.add(sanitized)
            }
            raw[KEY_USER_PROFILES] = serializeUserProfiles(currentProfiles)
            val currentActiveId = raw[KEY_ACTIVE_PROFILE_ID]?.ifBlank { DEFAULT_PROFILE_ID } ?: DEFAULT_PROFILE_ID
            if (currentActiveId == sanitized.id) {
                updatedActiveAccentHex = sanitized.accentColorHex
            }

            if (cleanPin.isNotEmpty()) {
                raw[resolveScopedKey(KEY_APP_LOCK_PIN, sanitized.id)] = cleanPin
            } else {
                raw.remove(resolveScopedKey(KEY_APP_LOCK_PIN, sanitized.id))
            }
            val wasKids = previousProfile?.isKidsProfile == true
            if (sanitized.isKidsProfile) {
                raw[resolveScopedKey(KEY_DNS_BLOCKER_MODE, sanitized.id)] = "family"
                raw[resolveScopedKey(KEY_ADS_BLOCKER_ENABLED, sanitized.id)] = true
                val themeKey = resolveScopedKey(KEY_SCREENSAVER_CLOCK_THEME, sanitized.id)
                val modeKey = resolveScopedKey(KEY_SCREENSAVER_MODE, sanitized.id)
                val existingClockTheme = raw[themeKey]
                val kidsThemeChanged = wasKids && previousProfile?.kidsThemeId != sanitized.kidsThemeId
                if (!wasKids) {
                    raw[modeKey] = "clock_date"
                    raw[themeKey] = kidsClockThemeForKidsThemeId(sanitized.kidsThemeId)
                } else if (kidsThemeChanged && (existingClockTheme == null || existingClockTheme == "classic" || existingClockTheme.startsWith("kids_"))) {
                    raw[themeKey] = kidsClockThemeForKidsThemeId(sanitized.kidsThemeId)
                }
            } else if (wasKids) {
                val dnsKey = resolveScopedKey(KEY_DNS_BLOCKER_MODE, sanitized.id)
                if (raw[dnsKey] == "family") {
                    raw[dnsKey] = "off"
                    raw[resolveScopedKey(KEY_ADS_BLOCKER_ENABLED, sanitized.id)] = false
                }
            }
            if (hiddenSections != null) {
                raw[resolveScopedKey(KEY_HIDDEN_HOME_SECTIONS, sanitized.id)] =
                    hiddenSections.map { it.trim().lowercase() }.filter { it.isNotBlank() }.toSet()
            }
            if (lockedSections != null) {
                raw[resolveScopedKey(KEY_LOCKED_HOME_SECTIONS, sanitized.id)] =
                    lockedSections.map { it.trim().lowercase() }.filter { it.isNotBlank() }.toSet()
            }
        }
        updatedActiveAccentHex?.let { cacheAccentColorHex(it) }
    }

    suspend fun setActiveProfileKidsTheme(themeId: String) {
        val cleanTheme = themeId.trim().ifBlank { "unicorn" }
        context.dataStore.edit { raw ->
            val currentProfiles = parseUserProfiles(raw[KEY_USER_PROFILES]).toMutableList()
            val activeId = raw[KEY_ACTIVE_PROFILE_ID]?.ifBlank { DEFAULT_PROFILE_ID } ?: DEFAULT_PROFILE_ID
            val idx = currentProfiles.indexOfFirst { it.id == activeId }
            if (idx != -1) {
                val existing = currentProfiles[idx]
                currentProfiles[idx] = existing.copy(kidsThemeId = cleanTheme)
                raw[KEY_USER_PROFILES] = serializeUserProfiles(currentProfiles)
                if (existing.isKidsProfile) {
                    val themeKey = resolveScopedKey(KEY_SCREENSAVER_CLOCK_THEME, activeId)
                    val curClockTheme = raw[themeKey]
                    if (curClockTheme == null || curClockTheme == "classic" || curClockTheme.startsWith("kids_")) {
                        raw[themeKey] = kidsClockThemeForKidsThemeId(cleanTheme)
                    }
                }
            }
        }
    }

    fun getWallpaperModeForProfileFlow(profileId: String): Flow<String> =
        context.dataStore.data.map { raw ->
            raw[resolveScopedKey(KEY_WALLPAPER_MODE, profileId)] ?: "animated_aurora"
        }.distinctUntilChanged()

    fun getCustomWallpaperUrlForProfileFlow(profileId: String): Flow<String> =
        context.dataStore.data.map { raw ->
            raw[resolveScopedKey(KEY_CUSTOM_WALLPAPER_URL, profileId)] ?: ""
        }.distinctUntilChanged()

    suspend fun setProfileWallpaper(profileId: String, mode: String, customUrl: String) {
        val targetId = profileId.ifBlank { DEFAULT_PROFILE_ID }
        val cleanMode = mode.trim().ifBlank { "animated_aurora" }
        val cleanUrl = customUrl.trim()
        context.dataStore.edit { raw ->
            raw[resolveScopedKey(KEY_WALLPAPER_MODE, targetId)] = cleanMode
            raw[resolveScopedKey(KEY_DYNAMIC_BG, targetId)] = (cleanMode == "dynamic" || cleanMode == "animated_aurora")
            raw[resolveScopedKey(KEY_CUSTOM_WALLPAPER_URL, targetId)] = cleanUrl
        }
    }

    fun getLanguageForProfileFlow(profileId: String): Flow<String> =
        context.dataStore.data.map { raw ->
            raw[resolveScopedKey(KEY_LANGUAGE, profileId.ifBlank { DEFAULT_PROFILE_ID })] ?: "system"
        }.distinctUntilChanged()

    suspend fun setLanguageForProfile(profileId: String, lang: String) {
        val targetId = profileId.ifBlank { DEFAULT_PROFILE_ID }
        val cleanLang = lang.trim().ifBlank { "system" }
        var isTargetActive = false
        context.dataStore.edit { raw ->
            raw[resolveScopedKey(KEY_LANGUAGE, targetId)] = cleanLang
            val activeId = raw[KEY_ACTIVE_PROFILE_ID]?.ifBlank { DEFAULT_PROFILE_ID } ?: DEFAULT_PROFILE_ID
            isTargetActive = (activeId == targetId)
        }
        if (isTargetActive) {
            quickPrefs.edit().putString("app_language", cleanLang).apply()
        }
    }

    suspend fun switchProfile(profileId: String) {
        val targetId = profileId.ifBlank { DEFAULT_PROFILE_ID }
        var resolvedProfileId = DEFAULT_PROFILE_ID
        var targetLang = "system"
        var targetAccentHex = ps.salsa.tvlauncher.ui.theme.DEFAULT_GOLD_ACCENT_HEX
        context.dataStore.edit { raw ->
            val profiles = parseUserProfiles(raw[KEY_USER_PROFILES])
            val resolvedProfile = profiles.firstOrNull { it.id == targetId } ?: profiles.first()
            val resolvedId = resolvedProfile.id
            resolvedProfileId = resolvedId
            raw[KEY_ACTIVE_PROFILE_ID] = resolvedId
            if (resolvedProfile.isKidsProfile) {
                raw[resolveScopedKey(KEY_DNS_BLOCKER_MODE, resolvedId)] = "family"
                raw[resolveScopedKey(KEY_ADS_BLOCKER_ENABLED, resolvedId)] = true
            }
            targetLang = raw[resolveScopedKey(KEY_LANGUAGE, resolvedId)] ?: "system"
            targetAccentHex = resolvedProfile.accentColorHex
        }
        quickPrefs.edit().putString("app_language", targetLang).apply()
        updateCachedActiveProfileId(context, resolvedProfileId)
        cacheAccentColorHex(targetAccentHex)
    }

    suspend fun deleteProfile(profileId: String) {
        if (profileId.isBlank() || profileId == DEFAULT_PROFILE_ID) return
        var switchedToDefaultLang: String? = null
        var fallbackAccentHex: Long? = null
        var didSwitchToDefault = false
        context.dataStore.edit { raw ->
            val currentProfiles = parseUserProfiles(raw[KEY_USER_PROFILES])
                .filterNot { it.id == profileId }
            raw[KEY_USER_PROFILES] = serializeUserProfiles(currentProfiles)

            val prefix = "p_${profileId}_"
            val keysToRemove = raw.asMap().keys.filter { it.name.startsWith(prefix) }
            for (k in keysToRemove) {
                raw.remove(k)
            }

            val currentActive = raw[KEY_ACTIVE_PROFILE_ID] ?: DEFAULT_PROFILE_ID
            if (currentActive == profileId) {
                raw[KEY_ACTIVE_PROFILE_ID] = DEFAULT_PROFILE_ID
                didSwitchToDefault = true
                switchedToDefaultLang = raw[resolveScopedKey(KEY_LANGUAGE, DEFAULT_PROFILE_ID)] ?: "system"
                fallbackAccentHex = currentProfiles.firstOrNull { it.id == DEFAULT_PROFILE_ID }?.accentColorHex
                    ?: ps.salsa.tvlauncher.ui.theme.DEFAULT_GOLD_ACCENT_HEX
            }
        }
        try {
            ps.salsa.tvlauncher.data.weather.WeatherRepository.clearProfileCache(context, profileId)
            ps.salsa.tvlauncher.data.weather.WeatherPreferencesStore(context).clearProfileData(profileId)
        } catch (_: Exception) {}
        switchedToDefaultLang?.let { lang ->
            quickPrefs.edit().putString("app_language", lang).apply()
        }
        if (didSwitchToDefault) {
            updateCachedActiveProfileId(context, DEFAULT_PROFILE_ID)
        }
        fallbackAccentHex?.let { cacheAccentColorHex(it) }
    }

    suspend fun getAllProfileFavoriteKeysSnapshot(): Set<String> {
        val raw = context.dataStore.data.first()
        val profiles = parseUserProfiles(raw[KEY_USER_PROFILES])
        val keys = linkedSetOf<String>()
        for (profile in profiles) {
            val serialized = raw[resolveScopedKey(KEY_PROFILE_FAV_CHANNEL_KEYS, profile.id)].orEmpty()
            if (serialized.isNotBlank()) {
                serialized.split("|||")
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
                    .forEach { keys.add(it) }
            }
        }
        return keys
    }

    suspend fun getProfileIdsSnapshot(): Set<String> {
        val raw = context.dataStore.data.first()
        return parseUserProfiles(raw[KEY_USER_PROFILES]).map { it.id }.toSet()
    }

    suspend fun exportPreferencesSnapshot(backupPassword: String? = null): Map<String, Any> {
        migratePlaintextPinsIfNeeded()
        val result = linkedMapOf<String, Any>()
        val prefs = context.dataStore.data.first()
        val parsedProfiles = parseUserProfiles(prefs[KEY_USER_PROFILES])
        val pinsToSeal = linkedMapOf<String, SealedPinRecord>()

        for (profile in parsedProfiles) {
            val scopedStoredPin = prefs[resolveScopedKey(KEY_APP_LOCK_PIN, profile.id)]?.trim().orEmpty()
            val effectivePin = PinSecurity.sanitizePinOrHash(profile.pin.trim().ifBlank { scopedStoredPin })
            if (effectivePin.isNotEmpty()) {
                pinsToSeal[profile.id] = SealedPinRecord(
                    pin = effectivePin,
                    requirePinEntryOnSwitch = profile.requirePinEntryOnSwitch
                )
            }
        }

        for ((key, value) in prefs.asMap()) {
            // Never export parental lock PIN keys or secrets
            if (key.name == KEY_APP_LOCK_PIN.name ||
                key.name.endsWith("_${KEY_APP_LOCK_PIN.name}") ||
                key.name.endsWith("::${KEY_APP_LOCK_PIN.name}")
            ) {
                continue
            }
            if (key.name == KEY_USER_PROFILES.name && value is String) {
                val scrubbedProfiles = parseUserProfiles(value).map { profile ->
                    profile.copy(pin = "", requirePinEntryOnSwitch = false)
                }
                result[key.name] = serializeUserProfiles(scrubbedProfiles)
                continue
            }
            when (value) {
                is Boolean, is Int, is Long, is Float, is Double, is String -> result[key.name] = value
                is Set<*> -> result[key.name] = value.filterIsInstance<String>()
            }
        }

        BackupPinVault.seal(pinsToSeal, backupPassword)?.let { sealedPayload ->
            result[KEY_BACKUP_SEALED_PINS] = sealedPayload
        }

        return result
    }

    suspend fun importPreferencesSnapshot(
        entries: Map<String, Any?>,
        backupPassword: String? = null,
        skipEncryptedPins: Boolean = false
    ) {
        val sealedPayload = entries[KEY_BACKUP_SEALED_PINS] as? String
        val unsealedPins = if (skipEncryptedPins) {
            null
        } else {
            BackupPinVault.unseal(sealedPayload, backupPassword)
        }

        var resolvedActiveIdForQuickPrefs = DEFAULT_PROFILE_ID
        var resolvedLangForQuickPrefs = "system"
        var resolvedAccentForQuickPrefs = ps.salsa.tvlauncher.ui.theme.DEFAULT_GOLD_ACCENT_HEX
        var shouldSyncQuickPrefs = false

        context.dataStore.edit { prefs ->
            val existingProfiles = parseUserProfiles(prefs[KEY_USER_PROFILES]).associateBy { it.id }

            val rawProfilesEntry = entries[KEY_USER_PROFILES.name] as? String
            if (rawProfilesEntry != null) {
                val restoredProfilesRaw = parseUserProfiles(rawProfilesEntry)

                // Full backup restore: clear all existing profile-scoped keys (default and p_<id>_*)
                // so stale settings from before the restore never survive across profiles
                val staleKeys = prefs.asMap().keys.filter { key ->
                    val name = key.name
                    if (GLOBAL_KEY_NAMES.contains(name)) return@filter false
                    if (name == KEY_APP_LOCK_PIN.name ||
                        name.endsWith("_${KEY_APP_LOCK_PIN.name}") ||
                        name.endsWith("::${KEY_APP_LOCK_PIN.name}")
                    ) {
                        return@filter false
                    }
                    name.startsWith("p_") || ALL_BACKUP_BASE_KEY_NAMES.contains(name)
                }
                for (stale in staleKeys) {
                    prefs.remove(stale)
                }

                val mergedProfiles = restoredProfilesRaw.map { profile ->
                    val sealed = unsealedPins?.get(profile.id)
                    val restoredPin: String
                    val restoredSwitchLock: Boolean
                    if (sealed != null) {
                        restoredPin = PinSecurity.normalizeForStorage(context, sealed.pin)
                        restoredSwitchLock = sealed.requirePinEntryOnSwitch && restoredPin.isNotEmpty()
                    } else if (unsealedPins != null || skipEncryptedPins) {
                        restoredPin = ""
                        restoredSwitchLock = false
                    } else {
                        // Backup without sealed PIN vault: preserve existing local PIN if matching profile exists
                        val existing = existingProfiles[profile.id]
                        val existingScoped = prefs[resolveScopedKey(KEY_APP_LOCK_PIN, profile.id)]?.trim().orEmpty()
                        val preservedPin = PinSecurity.normalizeForStorage(
                            context,
                            existing?.pin?.trim().orEmpty().ifBlank { existingScoped }
                        )
                        restoredPin = preservedPin
                        restoredSwitchLock = existing?.requirePinEntryOnSwitch == true && preservedPin.isNotEmpty()
                    }
                    if (restoredPin.isNotEmpty()) {
                        prefs[resolveScopedKey(KEY_APP_LOCK_PIN, profile.id)] = restoredPin
                    } else {
                        prefs.remove(resolveScopedKey(KEY_APP_LOCK_PIN, profile.id))
                    }
                    profile.copy(
                        pin = restoredPin,
                        requirePinEntryOnSwitch = restoredSwitchLock
                    )
                }

                prefs[KEY_USER_PROFILES] = serializeUserProfiles(mergedProfiles)

                val candidateActiveId = (entries[KEY_ACTIVE_PROFILE_ID.name] as? String)
                    ?.trim()
                    ?.ifBlank { DEFAULT_PROFILE_ID }
                    ?: DEFAULT_PROFILE_ID
                val finalActiveProfile = mergedProfiles.firstOrNull { it.id == candidateActiveId }
                    ?: mergedProfiles.first()
                prefs[KEY_ACTIVE_PROFILE_ID] = finalActiveProfile.id
                resolvedActiveIdForQuickPrefs = finalActiveProfile.id
                resolvedAccentForQuickPrefs = finalActiveProfile.accentColorHex
                shouldSyncQuickPrefs = true
            } else if (unsealedPins != null) {
                // Sealed pins provided without profile list: apply PINs cleanly for existing profiles
                val updatedProfiles = parseUserProfiles(prefs[KEY_USER_PROFILES]).map { profile ->
                    val sealed = unsealedPins[profile.id]
                    if (sealed != null) {
                        val normalizedPin = PinSecurity.normalizeForStorage(context, sealed.pin)
                        if (normalizedPin.isNotEmpty()) {
                            prefs[resolveScopedKey(KEY_APP_LOCK_PIN, profile.id)] = normalizedPin
                            profile.copy(
                                pin = normalizedPin,
                                requirePinEntryOnSwitch = sealed.requirePinEntryOnSwitch
                            )
                        } else {
                            profile
                        }
                    } else {
                        profile
                    }
                }
                prefs[KEY_USER_PROFILES] = serializeUserProfiles(updatedProfiles)
            }

            // Write all global and profile-scoped typed keys (default + p_<profileId>_*)
            for ((rawKeyName, rawValue) in entries) {
                if (rawValue == null || rawValue == JSONObject.NULL) continue
                if (rawKeyName == KEY_USER_PROFILES.name ||
                    rawKeyName == KEY_ACTIVE_PROFILE_ID.name ||
                    rawKeyName == KEY_BACKUP_SEALED_PINS ||
                    rawKeyName == KEY_APP_LOCK_PIN.name ||
                    rawKeyName.endsWith("_${KEY_APP_LOCK_PIN.name}") ||
                    rawKeyName.endsWith("::${KEY_APP_LOCK_PIN.name}")
                ) {
                    continue
                }

                val parsed = parseBackupScopedKey(rawKeyName) ?: continue
                val (targetProfileId, baseKeyName) = parsed
                val storageKeyName = if (targetProfileId == DEFAULT_PROFILE_ID || GLOBAL_KEY_NAMES.contains(baseKeyName)) {
                    baseKeyName
                } else {
                    "p_${targetProfileId}_$baseKeyName"
                }

                when {
                    BOOLEAN_KEY_NAMES.contains(baseKeyName) -> {
                        val boolVal = when (rawValue) {
                            is Boolean -> rawValue
                            is String -> rawValue.toBooleanStrictOrNull()
                            else -> null
                        }
                        if (boolVal != null) {
                            prefs[booleanPreferencesKey(storageKeyName)] = boolVal
                        }
                    }
                    INT_KEY_NAMES.contains(baseKeyName) -> {
                        val intVal = when (rawValue) {
                            is Number -> rawValue.toInt()
                            is String -> rawValue.toIntOrNull()
                            else -> null
                        }
                        if (intVal != null) {
                            prefs[intPreferencesKey(storageKeyName)] = intVal
                        }
                    }
                    LONG_KEY_NAMES.contains(baseKeyName) -> {
                        val longVal = when (rawValue) {
                            is Number -> rawValue.toLong()
                            is String -> rawValue.toLongOrNull()
                            else -> null
                        }
                        if (longVal != null) {
                            prefs[longPreferencesKey(storageKeyName)] = longVal
                        }
                    }
                    STRING_SET_KEY_NAMES.contains(baseKeyName) -> {
                        val setVal: Set<String>? = when (rawValue) {
                            is Collection<*> -> rawValue.mapNotNull { it as? String }.toSet()
                            is JSONArray -> buildSet {
                                for (i in 0 until rawValue.length()) {
                                    rawValue.optString(i)?.let { add(it) }
                                }
                            }
                            else -> null
                        }
                        if (setVal != null) {
                            prefs[stringSetPreferencesKey(storageKeyName)] = setVal
                        }
                    }
                    STRING_KEY_NAMES.contains(baseKeyName) -> {
                        if (rawValue is String) {
                            prefs[stringPreferencesKey(storageKeyName)] = rawValue
                        }
                    }
                }
            }

            if (shouldSyncQuickPrefs) {
                resolvedLangForQuickPrefs = prefs[resolveScopedKey(KEY_LANGUAGE, resolvedActiveIdForQuickPrefs)] ?: "system"
            }
        }

        if (shouldSyncQuickPrefs) {
            quickPrefs.edit().putString("app_language", resolvedLangForQuickPrefs).apply()
            updateCachedActiveProfileId(context, resolvedActiveIdForQuickPrefs)
            cacheAccentColorHex(resolvedAccentForQuickPrefs)
        }
    }
}


