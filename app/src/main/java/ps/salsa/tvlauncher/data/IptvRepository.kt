package ps.salsa.tvlauncher.data

import android.content.Context
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.data.local.IptvDao
import ps.salsa.tvlauncher.data.local.LauncherPreferences
import ps.salsa.tvlauncher.data.model.IptvChannel
import ps.salsa.tvlauncher.data.model.IptvPlaylist
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

sealed class IptvPlaylistError {
    data class HttpError(val statusCode: Int) : IptvPlaylistError()
    data class RedirectError(val reason: RedirectFailureReason) : IptvPlaylistError()
    data class NetworkError(val detail: String = "") : IptvPlaylistError()
    data object EmptyPlaylist : IptvPlaylistError()
    data object EmptyUrl : IptvPlaylistError()
    data object PlaylistNotFound : IptvPlaylistError()
    data object NoActivePlaylist : IptvPlaylistError()

    fun toLocalizedMessage(context: Context): String = when (this) {
        is HttpError -> context.getString(R.string.iptv_playlist_error_http, statusCode)
        is RedirectError -> when (reason) {
            RedirectFailureReason.TOO_MANY_REDIRECTS ->
                context.getString(R.string.iptv_playlist_error_too_many_redirects)
            RedirectFailureReason.MISSING_LOCATION ->
                context.getString(R.string.iptv_playlist_error_invalid_redirect)
        }
        is NetworkError -> if (detail.isNotBlank()) {
            context.getString(
                R.string.iptv_playlist_error_network_detail,
                ps.salsa.tvlauncher.util.LocaleHelper.bidiIsolate(detail)
            )
        } else {
            context.getString(R.string.iptv_playlist_error_network)
        }
        EmptyPlaylist -> context.getString(R.string.iptv_playlist_error_empty_channels)
        EmptyUrl -> context.getString(R.string.iptv_playlist_error_empty_url)
        PlaylistNotFound -> context.getString(R.string.iptv_playlist_error_not_found)
        NoActivePlaylist -> context.getString(R.string.iptv_playlist_error_no_active)
    }
}

class IptvPlaylistLoadException(
    val error: IptvPlaylistError,
    cause: Throwable? = null
) : Exception(cause?.message ?: error.toString(), cause)

@OptIn(ExperimentalCoroutinesApi::class)
class IptvRepository(
    private val iptvDao: IptvDao,
    private val preferences: LauncherPreferences
) {
    private val _playlistError = MutableStateFlow<IptvPlaylistError?>(null)
    val playlistError: StateFlow<IptvPlaylistError?> = _playlistError.asStateFlow()

    fun clearPlaylistError() {
        _playlistError.value = null
    }

    val activePlaylistFlow: Flow<IptvPlaylist?> = iptvDao.getActivePlaylist()
    val playlistsFlow: Flow<List<IptvPlaylist>> = iptvDao.getAllPlaylists().map { playlists ->
        playlists.filterNot {
            it.url.equals(REMOVED_ISRAEL_PLAYLIST_URL, ignoreCase = true) ||
                it.name.equals("Israel", ignoreCase = true)
        }.sortedWith(
            compareBy<IptvPlaylist> {
                if (
                    it.url.equals(ARABIC_PRESET_PLAYLIST_URL, ignoreCase = true) ||
                    it.name.equals("Arabic", ignoreCase = true)
                ) 0 else 1
            }.thenBy { it.id }
        )
    }

    fun channelKey(channel: IptvChannel): String = channelFavoriteKey(channel)

    private fun channelFavoriteKey(channel: IptvChannel): String =
        if (channel.streamUrl.isNotBlank()) channel.streamUrl.trim() else "name:${channel.name.trim()}"

    private val rawDbFavoritesFlow: Flow<List<IptvChannel>> = iptvDao.getFavoriteChannels()
        .map { channels ->
            channels.distinctBy { channel -> channelFavoriteKey(channel) }
        }

    private val activePlaylistChannelsFlow: Flow<List<IptvChannel>> = activePlaylistFlow.flatMapLatest { active ->
        if (active != null) iptvDao.getChannelsByPlaylist(active.id) else flowOf(emptyList())
    }

    private val customProfileChannelsFlow: Flow<List<IptvChannel>> = preferences.activeProfileIdFlow.flatMapLatest { profileId ->
        preferences.getCustomProfileChannelsForProfileFlow(profileId)
    }

    // Shared playlist + DB favorite channels (excludes per-profile custom channels)
    val sharedSelectableChannelsFlow: Flow<List<IptvChannel>> = kotlinx.coroutines.flow.combine(
        activePlaylistChannelsFlow,
        rawDbFavoritesFlow
    ) { activeChs, dbFavs ->
        val seen = LinkedHashSet<String>()
        val result = ArrayList<IptvChannel>(activeChs.size + dbFavs.size)
        for (ch in activeChs + dbFavs) {
            val k = channelFavoriteKey(ch)
            if (seen.add(k)) {
                result.add(ch)
            }
        }
        result
    }

    fun selectableChannelsForProfileFlow(profileId: String): Flow<List<IptvChannel>> =
        kotlinx.coroutines.flow.combine(
            sharedSelectableChannelsFlow,
            preferences.getCustomProfileChannelsForProfileFlow(profileId)
        ) { sharedChs, customChs ->
            val seen = LinkedHashSet<String>()
            val result = ArrayList<IptvChannel>(customChs.size + sharedChs.size)
            for (ch in customChs + sharedChs) {
                val k = channelFavoriteKey(ch)
                if (seen.add(k)) {
                    result.add(ch)
                }
            }
            result
        }

    // All selectable channels for the active profile (active profile's custom channels + active playlist + favorites)
    val allSelectableChannelsFlow: Flow<List<IptvChannel>> = kotlinx.coroutines.flow.combine(
        sharedSelectableChannelsFlow,
        customProfileChannelsFlow
    ) { sharedChs, customChs ->
        val seen = LinkedHashSet<String>()
        val result = ArrayList<IptvChannel>(sharedChs.size + customChs.size)
        for (ch in customChs + sharedChs) {
            val k = channelFavoriteKey(ch)
            if (seen.add(k)) {
                result.add(ch)
            }
        }
        result
    }

    // Per-profile Favorite Channels Flow (preserves custom channel ordering per user profile)
    val favoriteChannelsFlow: Flow<List<IptvChannel>> = kotlinx.coroutines.flow.combine(
        rawDbFavoritesFlow,
        activePlaylistChannelsFlow,
        customProfileChannelsFlow,
        preferences.profileFavoriteChannelKeysFlow
    ) { dbFavs, activeChs, customChs, profileFavKeys ->
        if (profileFavKeys == null) {
            dbFavs.map { it.copy(isFavorite = true) }
        } else if (profileFavKeys.isEmpty()) {
            emptyList()
        } else {
            val lookup = LinkedHashMap<String, IptvChannel>()
            for (ch in dbFavs) {
                lookup[channelFavoriteKey(ch)] = ch
            }
            for (ch in activeChs) {
                val k = channelFavoriteKey(ch)
                if (!lookup.containsKey(k)) {
                    lookup[k] = ch
                }
            }
            for (ch in customChs) {
                val k = channelFavoriteKey(ch)
                if (!lookup.containsKey(k)) {
                    lookup[k] = ch
                }
            }
            profileFavKeys.mapNotNull { key ->
                lookup[key]?.copy(isFavorite = true)
            }
        }
    }

    private val favoriteKeySetFlow: Flow<Set<String>> = favoriteChannelsFlow.map { favs ->
        favs.map { channelFavoriteKey(it) }.toSet()
    }

    val recentChannelsFlow: Flow<List<IptvChannel>> = kotlinx.coroutines.flow.combine(
        preferences.recentChannelIdsFlow,
        activePlaylistChannelsFlow,
        favoriteChannelsFlow
    ) { recentIds, activeChannels, favChannels ->
        if (recentIds.isEmpty()) {
            emptyList()
        } else {
            val favKeySet = favChannels.map { channelFavoriteKey(it) }.toSet()
            val byId = (activeChannels + favChannels).associateBy { it.id }
            recentIds.mapNotNull { id ->
                byId[id]?.let { ch -> ch.copy(isFavorite = favKeySet.contains(channelFavoriteKey(ch))) }
            }
        }
    }

    val categoriesFlow: Flow<List<String>> = activePlaylistFlow.flatMapLatest { active ->
        if (active != null) {
            iptvDao.getCategoriesByPlaylist(active.id).map { rawCategories ->
                IptvParser.extractUniqueCategories(rawCategories)
            }
        } else {
            flowOf(emptyList())
        }
    }

    fun getChannelsByCategory(category: String): Flow<List<IptvChannel>> {
        return when (category) {
            "Favorites", "المفضلة" -> favoriteChannelsFlow
            "Recent" -> recentChannelsFlow
            else -> {
                val baseFlow = activePlaylistFlow.flatMapLatest { active ->
                    when (category) {
                        "All", "" -> if (active != null) iptvDao.getChannelsByPlaylist(active.id) else flowOf(emptyList())
                        else -> if (active != null) {
                            iptvDao.getChannelsByPlaylist(active.id).map { channels ->
                                channels.filter { IptvParser.channelMatchesCategory(it.groupTitle, category) }
                            }
                        } else flowOf(emptyList())
                    }
                }
                kotlinx.coroutines.flow.combine(baseFlow, favoriteKeySetFlow) { list, favKeys ->
                    list.map { ch -> ch.copy(isFavorite = favKeys.contains(channelFavoriteKey(ch))) }
                }
            }
        }
    }

    fun searchChannels(query: String): Flow<List<IptvChannel>> {
        val baseFlow = activePlaylistFlow.flatMapLatest { active ->
            if (active != null) {
                iptvDao.getChannelsByPlaylist(active.id).map { channels ->
                    val trimmed = query.trim()
                    if (trimmed.isEmpty()) {
                        channels
                    } else {
                        channels
                            .mapNotNull { ch ->
                                val score = ps.salsa.tvlauncher.util.SmartSearchMatcher.scoreChannelMatch(ch, trimmed)
                                if (score > 0) ch to score else null
                            }
                            .sortedByDescending { it.second }
                            .map { it.first }
                    }
                }.flowOn(Dispatchers.Default)
            } else {
                flowOf(emptyList())
            }
        }
        return kotlinx.coroutines.flow.combine(baseFlow, favoriteKeySetFlow) { list, favKeys ->
            list.map { ch -> ch.copy(isFavorite = favKeys.contains(channelFavoriteKey(ch))) }
        }
    }

    companion object {
        const val ARABIC_PRESET_PLAYLIST_URL = "https://iptv-org.github.io/iptv/languages/ara.m3u"
        const val REMOVED_ISRAEL_PLAYLIST_URL = "https://www.free-codecs.com/tv/il.m3u"

        val PRESET_PLAYLISTS = listOf(
            IptvPlaylist(name = "Arabic", url = ARABIC_PRESET_PLAYLIST_URL),
            IptvPlaylist(name = "News", url = "https://www.free-codecs.com/tv/news.m3u"),
            IptvPlaylist(name = "Sports", url = "https://www.free-codecs.com/tv/sports.m3u"),
            IptvPlaylist(name = "Movies", url = "https://www.free-codecs.com/tv/movies.m3u"),
            IptvPlaylist(name = "Entertainment", url = "https://www.free-codecs.com/tv/entertainment.m3u"),
            IptvPlaylist(name = "Egypt", url = "https://www.free-codecs.com/tv/eg.m3u"),
            IptvPlaylist(name = "Morocco", url = "https://www.free-codecs.com/tv/ma.m3u"),
            IptvPlaylist(name = "Music", url = "https://www.free-codecs.com/tv/music.m3u"),
            IptvPlaylist(name = "Kids", url = "https://www.free-codecs.com/tv/kids.m3u"),
            IptvPlaylist(name = "Italy", url = "https://www.free-codecs.com/tv/it.m3u"),
            IptvPlaylist(name = "Ukraine", url = "https://www.free-codecs.com/tv/ua.m3u"),
            IptvPlaylist(name = "Russia", url = "https://www.free-codecs.com/tv/ru.m3u"),
            IptvPlaylist(name = "Full", url = "https://iptv-org.github.io/iptv/index.language.m3u")
        )

        fun mapError(throwable: Throwable): IptvPlaylistError = when (throwable) {
            is IptvPlaylistLoadException -> throwable.error
            is PlaylistHttpException -> IptvPlaylistError.HttpError(throwable.statusCode)
            is PlaylistRedirectException -> IptvPlaylistError.RedirectError(throwable.reason)
            else -> IptvPlaylistError.NetworkError(throwable.message.orEmpty().trim())
        }
    }

    suspend fun initializeDefaultsIfNeeded() = withContext(Dispatchers.IO) {
        // Purge any legacy "Israel" preset playlist from existing installations and ensure "Arabic" is present if presets were unlocked
        val currentPlaylists = iptvDao.getAllPlaylists().first()
        currentPlaylists.filter {
            it.url.equals(REMOVED_ISRAEL_PLAYLIST_URL, ignoreCase = true) ||
                it.name.equals("Israel", ignoreCase = true)
        }.forEach { removed ->
            iptvDao.deletePlaylist(removed.id)
            iptvDao.deleteChannelsForPlaylist(removed.id)
        }

        val remaining = iptvDao.getAllPlaylists().first()
        val presetUrlSet = PRESET_PLAYLISTS.map { it.url }.toSet()
        val hasUnlockedPresets = remaining.any { it.url in presetUrlSet }
        val hasArabicPreset = remaining.any { it.url.equals(ARABIC_PRESET_PLAYLIST_URL, ignoreCase = true) }
        if (hasUnlockedPresets && !hasArabicPreset) {
            iptvDao.insertPlaylist(
                IptvPlaylist(
                    name = "Arabic",
                    url = ARABIC_PRESET_PLAYLIST_URL,
                    isActive = false
                )
            )
        }

        // Built-in preset playlists are intentionally NOT auto-loaded at startup.
        // They are unlocked as a secret gift when IPTV has no playlists and the user presses OK 3 times.
        val active = iptvDao.getActivePlaylist().first()
        if (active != null && iptvDao.getCountByPlaylist(active.id) == 0) {
            refreshPlaylistChannels(active.id, active.url, surfaceError = false)
        } else if (active == null) {
            val firstPlaylist = playlistsFlow.first().firstOrNull()
            if (firstPlaylist != null) {
                switchActivePlaylistInternal(firstPlaylist.id, surfaceError = false)
            }
        }
    }

    suspend fun loadPresetPlaylists(): Result<Int> = withContext(Dispatchers.IO) {
        val currentPlaylists = iptvDao.getAllPlaylists().first()
        currentPlaylists.filter {
            it.url.equals(REMOVED_ISRAEL_PLAYLIST_URL, ignoreCase = true) ||
                it.name.equals("Israel", ignoreCase = true)
        }.forEach { removed ->
            iptvDao.deletePlaylist(removed.id)
            iptvDao.deleteChannelsForPlaylist(removed.id)
        }

        val existingPlaylists = iptvDao.getAllPlaylists().first()
        val existingUrls = existingPlaylists.map { it.url }.toSet()

        var addedCount = 0
        var activePlaylistToParse: IptvPlaylist? = null

        PRESET_PLAYLISTS.forEach { preset ->
            if (!existingUrls.contains(preset.url)) {
                val isFirst = iptvDao.getPlaylistCount() == 0
                val shouldActivate = isFirst && addedCount == 0
                val playlist = preset.copy(isActive = shouldActivate)
                val id = iptvDao.insertPlaylist(playlist)
                if (shouldActivate) {
                    activePlaylistToParse = playlist.copy(id = id)
                }
                addedCount++
            }
        }

        val activeResult = activePlaylistToParse?.let { active ->
            refreshPlaylistChannels(active.id, active.url, surfaceError = true)
        }
        if (activeResult != null && activeResult.isFailure) {
            return@withContext Result.failure(activeResult.exceptionOrNull()!!)
        }

        Result.success(addedCount)
    }

    suspend fun addPlaylist(name: String, url: String, activateImmediately: Boolean = true): Result<Int> = withContext(Dispatchers.IO) {
        if (url.isBlank()) {
            val err = IptvPlaylistError.EmptyUrl
            _playlistError.value = err
            return@withContext Result.failure(IptvPlaylistLoadException(err))
        }

        _playlistError.value = null
        val playlistName = if (name.isBlank()) "Playlist #${iptvDao.getPlaylistCount() + 1}" else name.trim()
        val isFirst = iptvDao.getPlaylistCount() == 0
        val shouldActivate = activateImmediately || isFirst

        val newPlaylist = IptvPlaylist(
            name = playlistName,
            url = url.trim(),
            isActive = shouldActivate
        )
        val playlistId = iptvDao.insertPlaylist(newPlaylist)

        if (shouldActivate) {
            switchActivePlaylist(playlistId)
        } else {
            Result.success(0)
        }
    }

    suspend fun switchActivePlaylist(playlistId: Long): Result<Int> = withContext(Dispatchers.IO) {
        switchActivePlaylistInternal(playlistId, surfaceError = true)
    }

    private suspend fun switchActivePlaylistInternal(playlistId: Long, surfaceError: Boolean): Result<Int> {
        val playlist = iptvDao.getPlaylistById(playlistId)
        if (playlist == null) {
            val err = IptvPlaylistError.PlaylistNotFound
            if (surfaceError) _playlistError.value = err
            return Result.failure(IptvPlaylistLoadException(err))
        }

        iptvDao.setActivePlaylistInternal(playlistId)

        // Parse and reload channels for this active playlist if not cached yet
        return if (iptvDao.getCountByPlaylist(playlistId) == 0) {
            refreshPlaylistChannels(playlistId, playlist.url, surfaceError = surfaceError)
        } else {
            if (surfaceError) _playlistError.value = null
            Result.success(iptvDao.getCountByPlaylist(playlistId))
        }
    }

    suspend fun refreshActivePlaylist(): Result<Int> = withContext(Dispatchers.IO) {
        val active = iptvDao.getActivePlaylist().first()
        if (active == null) {
            val err = IptvPlaylistError.NoActivePlaylist
            _playlistError.value = err
            return@withContext Result.failure(IptvPlaylistLoadException(err))
        }
        refreshPlaylistChannels(active.id, active.url, surfaceError = true)
    }

    suspend fun refreshActivePlaylistIfEmpty(): Result<Int> = withContext(Dispatchers.IO) {
        val active = iptvDao.getActivePlaylist().first()
            ?: return@withContext Result.success(0)
        if (iptvDao.getCountByPlaylist(active.id) > 0) {
            return@withContext Result.success(0)
        }
        refreshPlaylistChannels(active.id, active.url, surfaceError = false)
    }

    suspend fun deletePlaylist(playlistId: Long): Result<Unit> = withContext(Dispatchers.IO) {
        val active = iptvDao.getActivePlaylist().first()
        val wasActive = active?.id == playlistId

        iptvDao.deletePlaylist(playlistId)
        iptvDao.deleteChannelsForPlaylist(playlistId)

        val remainingPlaylists = iptvDao.getAllPlaylists().first()
        if (wasActive && remainingPlaylists.isNotEmpty()) {
            val nextActive = remainingPlaylists.first()
            switchActivePlaylist(nextActive.id)
        }
        Result.success(Unit)
    }

    suspend fun deleteAllPlaylists(): Result<Unit> = withContext(Dispatchers.IO) {
        iptvDao.clearAllPlaylists()
        iptvDao.clearAll()
        Result.success(Unit)
    }

    suspend fun updatePlaylistEpgUrl(playlistId: Long, epgUrl: String) = withContext(Dispatchers.IO) {
        val existingPlaylist = iptvDao.getPlaylistById(playlistId)
        if (existingPlaylist != null) {
            iptvDao.updatePlaylist(existingPlaylist.copy(epgUrl = epgUrl.trim()))
        }
    }

    private suspend fun refreshPlaylistChannels(
        playlistId: Long,
        url: String,
        surfaceError: Boolean = true
    ): Result<Int> {
        if (surfaceError) {
            _playlistError.value = null
        }
        return try {
            val result = IptvParser.parsePlaylistFromUrl(url)
            val parsedChannels = result.channels
            if (parsedChannels.isNotEmpty()) {
                // Keep favorite streams across reloads
                val existingFavUrls = iptvDao.getFavoriteChannels().first().map { it.streamUrl }.toSet()

                iptvDao.clearNonFavoritesByPlaylist(playlistId)

                val channelsToInsert = parsedChannels.map { channel ->
                    channel.copy(
                        playlistId = playlistId,
                        isFavorite = existingFavUrls.contains(channel.streamUrl)
                    )
                }
                iptvDao.insertAll(channelsToInsert)

                val existingPlaylist = iptvDao.getPlaylistById(playlistId)
                if (existingPlaylist != null) {
                    val effectiveEpg = result.epgUrl.ifBlank { existingPlaylist.epgUrl }
                    iptvDao.updatePlaylist(
                        existingPlaylist.copy(
                            channelCount = parsedChannels.size,
                            isActive = true,
                            epgUrl = effectiveEpg
                        )
                    )
                }
                Result.success(parsedChannels.size)
            } else {
                val err = IptvPlaylistError.EmptyPlaylist
                if (surfaceError) {
                    _playlistError.value = err
                }
                Result.failure(IptvPlaylistLoadException(err))
            }
        } catch (e: Exception) {
            val err = mapError(e)
            if (surfaceError) {
                _playlistError.value = err
            }
            Result.failure(IptvPlaylistLoadException(err, e))
        }
    }

    suspend fun toggleFavorite(channel: IptvChannel) = withContext(Dispatchers.IO) {
        val activeId = preferences.activeProfileIdFlow.first()
        val defaultKeysSnapshot = rawDbFavoritesFlow.first().map { channelFavoriteKey(it) }
        if (activeId != LauncherPreferences.DEFAULT_PROFILE_ID) {
            preferences.ensureDefaultProfileFavoritesSnapshot(defaultKeysSnapshot)
        }

        val targetKey = channelFavoriteKey(channel)
        val currentProfileKeys = preferences.getProfileFavoriteChannelKeysForProfileFlow(activeId).first()
            ?: if (activeId == LauncherPreferences.DEFAULT_PROFILE_ID) defaultKeysSnapshot else emptyList()
        val isCurrentlyFav = currentProfileKeys.contains(targetKey)
        val newStatus = !isCurrentlyFav

        val updatedKeys = if (newStatus) {
            (currentProfileKeys + targetKey).distinct()
        } else {
            currentProfileKeys.filterNot { it == targetKey }
        }
        preferences.setProfileFavoriteChannelKeysForProfile(activeId, updatedKeys)

        if (activeId == LauncherPreferences.DEFAULT_PROFILE_ID) {
            if (channel.streamUrl.isNotBlank()) {
                iptvDao.setFavoriteByStreamUrl(channel.id, channel.streamUrl, newStatus)
            } else {
                iptvDao.setFavorite(channel.id, newStatus)
            }
        }
    }

    suspend fun saveFavoriteOrder(channels: List<IptvChannel>) = withContext(Dispatchers.IO) {
        val orderedKeys = channels.map { channelFavoriteKey(it) }.distinct()
        preferences.setProfileFavoriteChannelKeys(orderedKeys)

        val activeId = preferences.activeProfileIdFlow.first()
        if (activeId == LauncherPreferences.DEFAULT_PROFILE_ID) {
            channels.forEachIndexed { index, channel ->
                iptvDao.updateOrderIndex(channel.id, index)
            }
        }
    }

    suspend fun addCustomProfileChannelForProfile(
        profileId: String,
        name: String,
        streamUrl: String,
        groupTitle: String = "Kids"
    ): IptvChannel? = withContext(Dispatchers.IO) {
        val targetId = profileId.ifBlank { LauncherPreferences.DEFAULT_PROFILE_ID }
        val channel = preferences.addCustomProfileChannelForProfile(targetId, name, streamUrl, groupTitle)
        if (channel != null) {
            val key = channelFavoriteKey(channel)
            val currentFavs = preferences.getProfileFavoriteChannelKeysForProfileFlow(targetId).first() ?: emptyList()
            if (!currentFavs.contains(key)) {
                preferences.setProfileFavoriteChannelKeysForProfile(targetId, (currentFavs + key).distinct())
            }
        }
        channel
    }

    suspend fun addCustomProfileChannel(
        name: String,
        streamUrl: String,
        groupTitle: String = "Kids"
    ): IptvChannel? = withContext(Dispatchers.IO) {
        val activeId = preferences.activeProfileIdFlow.first()
        addCustomProfileChannelForProfile(activeId, name, streamUrl, groupTitle)
    }

    data class BackupIptvPlaylist(
        val name: String,
        val url: String,
        val epgUrl: String = "",
        val isActive: Boolean = false
    )

    data class BackupIptvChannel(
        val name: String,
        val logoUrl: String = "",
        val groupTitle: String = "Uncategorized",
        val streamUrl: String,
        val isFavorite: Boolean = false,
        val orderIndex: Int = 0,
        val tvgId: String = "",
        val playlistUrl: String = ""
    )

    suspend fun exportBackupChannels(): List<BackupIptvChannel> = withContext(Dispatchers.IO) {
        val playlistUrlById = iptvDao.getAllPlaylists().first().associate { it.id to it.url.trim() }
        val referencedFavKeys = preferences.getAllProfileFavoriteKeysSnapshot()
        val allDbChannels = iptvDao.getAllChannels().first()
        val seenKeys = LinkedHashSet<String>()
        val result = mutableListOf<BackupIptvChannel>()

        for (channel in allDbChannels) {
            if (channel.playlistId < 0L) continue
            val key = channelFavoriteKey(channel)
            if (!channel.isFavorite && !referencedFavKeys.contains(key)) continue
            if (!seenKeys.add(key)) continue
            result.add(
                BackupIptvChannel(
                    name = channel.name,
                    logoUrl = channel.logoUrl,
                    groupTitle = channel.groupTitle,
                    streamUrl = channel.streamUrl,
                    isFavorite = channel.isFavorite,
                    orderIndex = channel.orderIndex,
                    tvgId = channel.tvgId,
                    playlistUrl = playlistUrlById[channel.playlistId].orEmpty()
                )
            )
            if (result.size >= 2000) break
        }
        result
    }

    suspend fun restoreBackupData(
        playlists: List<BackupIptvPlaylist>,
        channels: List<BackupIptvChannel>
    ) = withContext(Dispatchers.IO) {
        val existingByUrl = iptvDao.getAllPlaylists().first()
            .associateBy { it.url.trim() }
            .toMutableMap()

        var targetActiveId: Long? = null
        var targetActiveUrl: String? = null

        for (pl in playlists) {
            val url = pl.url.trim()
            val isSafeHttpUrl = url.startsWith("http://", ignoreCase = true) ||
                url.startsWith("https://", ignoreCase = true)
            if (!isSafeHttpUrl) continue

            val existing = existingByUrl[url]
            val resolvedId: Long = if (existing != null) {
                val updated = existing.copy(
                    name = pl.name.trim().ifBlank { existing.name },
                    epgUrl = pl.epgUrl.trim().ifBlank { existing.epgUrl }
                )
                if (updated != existing) {
                    iptvDao.updatePlaylist(updated)
                }
                existing.id
            } else {
                val insertedId = iptvDao.insertPlaylist(
                    IptvPlaylist(
                        name = pl.name.trim().ifBlank { "Playlist" },
                        url = url,
                        epgUrl = pl.epgUrl.trim(),
                        isActive = false
                    )
                )
                existingByUrl[url] = IptvPlaylist(
                    id = insertedId,
                    name = pl.name.trim().ifBlank { "Playlist" },
                    url = url,
                    epgUrl = pl.epgUrl.trim(),
                    isActive = false
                )
                insertedId
            }

            if (pl.isActive) {
                targetActiveId = resolvedId
                targetActiveUrl = url
            }
        }

        if (targetActiveId != null) {
            iptvDao.setActivePlaylistInternal(targetActiveId)
        }

        if (channels.isNotEmpty()) {
            val playlistIdByUrl = iptvDao.getAllPlaylists().first()
                .associate { it.url.trim() to it.id }
            val fallbackPlaylistId = targetActiveId ?: iptvDao.getActivePlaylist().first()?.id ?: 0L
            val existingChannels = iptvDao.getAllChannels().first()
            val existingByKey = existingChannels.associateBy { channelFavoriteKey(it) }
            val toInsert = mutableListOf<IptvChannel>()

            for (rec in channels) {
                val cleanName = rec.name.trim()
                val cleanUrl = rec.streamUrl.trim()
                if (cleanName.isBlank() && cleanUrl.isBlank()) continue
                val key = if (cleanUrl.isNotBlank()) cleanUrl else "name:$cleanName"
                val existing = existingByKey[key]
                if (existing != null) {
                    if (existing.orderIndex != rec.orderIndex) {
                        iptvDao.updateOrderIndex(existing.id, rec.orderIndex)
                    }
                    if (rec.isFavorite && !existing.isFavorite) {
                        iptvDao.setFavorite(existing.id, true)
                    }
                } else {
                    val resolvedPlaylistId = playlistIdByUrl[rec.playlistUrl.trim()] ?: fallbackPlaylistId
                    toInsert.add(
                        IptvChannel(
                            name = cleanName.ifBlank { cleanUrl },
                            logoUrl = rec.logoUrl,
                            groupTitle = rec.groupTitle.ifBlank { "Uncategorized" },
                            streamUrl = cleanUrl,
                            isFavorite = rec.isFavorite,
                            orderIndex = rec.orderIndex,
                            playlistId = resolvedPlaylistId,
                            tvgId = rec.tvgId
                        )
                    )
                }
            }

            if (toInsert.isNotEmpty()) {
                iptvDao.insertAll(toInsert)
            }
        }
    }
}

