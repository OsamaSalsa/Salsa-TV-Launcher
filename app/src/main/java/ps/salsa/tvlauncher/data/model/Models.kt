package ps.salsa.tvlauncher.data.model

import android.graphics.drawable.Drawable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AppSection {
    APPS, WEB, GAMES
}

/**
 * Represents a real installed application on the device.
 */
@Immutable
data class AppItem(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: Drawable? = null,
    val banner: Drawable? = null,
    val iconBitmap: ImageBitmap? = null,
    val bannerBitmap: ImageBitmap? = null,
    val dominantColor: Int? = null,
    val isHidden: Boolean = false,
    val displayOrder: Int = 0,
    val auroraColors: ps.salsa.tvlauncher.ui.common.AuroraColors? = null,
    val isGame: Boolean = false,
    val isWeb: Boolean = false,
    val isTvApp: Boolean = false,
    val isLocked: Boolean = false,
    val bookmarkUrl: String? = null,
    val bookmarkIconUrl: String? = null
) {
    val section: AppSection
        get() = when {
            isGame -> AppSection.GAMES
            isWeb -> AppSection.WEB
            else -> AppSection.APPS
        }
}

@Immutable
data class WebBookmark(
    val id: String,
    val title: String,
    val url: String,
    val iconUrl: String = "",
    val isEnabled: Boolean = true,
    val isPreset: Boolean = false,
    val defaultIsGame: Boolean = false,
    val defaultEnabled: Boolean = false
)

@Entity(tableName = "iptv_channels")
data class IptvChannel(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val logoUrl: String = "",
    val groupTitle: String = "General",
    val streamUrl: String,
    val isFavorite: Boolean = false,
    val orderIndex: Int = 0,
    val playlistId: Long = 0,
    val tvgId: String = ""
)

/**
 * Represents a saved IPTV playlist M3U list.
 */
@Entity(tableName = "iptv_playlists")
data class IptvPlaylist(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val url: String,
    val isActive: Boolean = false,
    val channelCount: Int = 0,
    val epgUrl: String = ""
)

@Immutable
data class UserProfile(
    val id: String,
    val name: String,
    val avatarId: String = "person",
    val accentColorHex: Long = 0xFFD4AF37,
    val pin: String = "",
    val isKidsProfile: Boolean = false,
    val requirePinEntryOnSwitch: Boolean = false,
    val kidsThemeId: String = "unicorn",
    val kidsSoundsEnabled: Boolean = true,
    val kidsWallpaperUri: String = ""
)

