package ps.salsa.tvlauncher.ui.iptv

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ps.salsa.tvlauncher.data.ChannelEpgInfo
import ps.salsa.tvlauncher.data.EpgManager
import ps.salsa.tvlauncher.data.EpgProgram
import ps.salsa.tvlauncher.data.IptvParser
import ps.salsa.tvlauncher.data.IptvPlaylistError
import ps.salsa.tvlauncher.data.IptvRepository
import ps.salsa.tvlauncher.data.local.LauncherPreferences
import ps.salsa.tvlauncher.data.model.IptvChannel
import ps.salsa.tvlauncher.data.model.IptvPlaylist
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class IptvViewModel(
    private val iptvRepository: IptvRepository,
    private val preferences: LauncherPreferences
) : ViewModel() {

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    val playlistError: StateFlow<IptvPlaylistError?> = iptvRepository.playlistError

    fun clearPlaylistError() {
        iptvRepository.clearPlaylistError()
    }

    val playlists: StateFlow<List<IptvPlaylist>> = iptvRepository.playlistsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activePlaylist: StateFlow<IptvPlaylist?> = iptvRepository.activePlaylistFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val rawCategories: StateFlow<List<String>> = iptvRepository.categoriesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteChannels: StateFlow<List<IptvChannel>> = iptvRepository.favoriteChannelsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentChannels: StateFlow<List<IptvChannel>> = iptvRepository.recentChannelsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _miniPlayerChannel = MutableStateFlow<IptvChannel?>(null)
    val miniPlayerChannel: StateFlow<IptvChannel?> = _miniPlayerChannel.asStateFlow()

    // Category Lock & PIN Protection
    val lockedCategories: StateFlow<Set<String>> = preferences.lockedIptvCategoriesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val appLockPin: StateFlow<String> = preferences.appLockPinFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val masterAppLockPin: StateFlow<String> = preferences.masterAppLockPinFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    fun setAppLockPin(pin: String) {
        viewModelScope.launch {
            preferences.setAppLockPin(pin)
        }
    }

    private val _sessionUnlockedCategories = MutableStateFlow<Set<String>>(emptySet())
    val sessionUnlockedCategories: StateFlow<Set<String>> = _sessionUnlockedCategories.asStateFlow()

    // Resume Last Played Channel
    val lastPlayedChannelId: StateFlow<Long> = preferences.lastPlayedChannelIdFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), -1L)

    val autoResumeLastChannel: StateFlow<Boolean> = preferences.autoResumeLastChannelFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    // EPG Guide State
    val epgUrlOverride: StateFlow<String> = preferences.epgUrlOverrideFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val epgState: StateFlow<Map<String, List<EpgProgram>>> = EpgManager.epgState
    val epgIsLoading: StateFlow<Boolean> = EpgManager.isLoading

    private var epgObserverStarted = false

    fun ensureEpgLoaded() {
        if (epgObserverStarted) return
        epgObserverStarted = true
        viewModelScope.launch {
            combine(activePlaylist, epgUrlOverride) { playlist, override ->
                override.ifBlank { playlist?.epgUrl.orEmpty() }
            }.collectLatest { url ->
                if (url.isNotBlank()) {
                    EpgManager.loadEpgIfNeeded(url)
                }
            }
        }
    }

    val lastPlayedChannel: StateFlow<IptvChannel?> = combine(
        iptvRepository.getChannelsByCategory("All"),
        lastPlayedChannelId,
        lockedCategories,
        _sessionUnlockedCategories
    ) { allChannels, lastId, locked, unlocked ->
        if (lastId <= 0L) return@combine null
        val ch = allChannels.firstOrNull { it.id == lastId } ?: return@combine null
        val hiddenLocked = locked - unlocked
        val blocked = isGroupLocked(ch.groupTitle, hiddenLocked)
        if (blocked) null else ch
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun switchPlaylist(playlistId: Long) {
        viewModelScope.launch {
            _isSyncing.value = true
            _selectedCategory.value = "All"
            _searchQuery.value = ""
            iptvRepository.switchActivePlaylist(playlistId)
            _isSyncing.value = false
        }
    }

    fun refreshActivePlaylist() {
        viewModelScope.launch {
            _isSyncing.value = true
            iptvRepository.refreshActivePlaylist()
            val effectiveEpg = epgUrlOverride.value.ifBlank { activePlaylist.value?.epgUrl.orEmpty() }
            if (effectiveEpg.isNotBlank()) {
                EpgManager.loadEpgIfNeeded(effectiveEpg, force = true)
            }
            _isSyncing.value = false
        }
    }

    fun refreshEpg(force: Boolean = true) {
        viewModelScope.launch {
            val effectiveEpg = epgUrlOverride.value.ifBlank { activePlaylist.value?.epgUrl.orEmpty() }
            if (effectiveEpg.isNotBlank()) {
                EpgManager.loadEpgIfNeeded(effectiveEpg, force = force)
            }
        }
    }

    fun setEpgUrlOverride(url: String) {
        viewModelScope.launch {
            val trimmed = url.trim()
            preferences.setEpgUrlOverride(trimmed)
            val effectiveEpg = trimmed.ifBlank { activePlaylist.value?.epgUrl.orEmpty() }
            if (effectiveEpg.isNotBlank()) {
                EpgManager.loadEpgIfNeeded(effectiveEpg, force = true)
            }
        }
    }

    fun addPlaylist(name: String, url: String) {
        viewModelScope.launch {
            _isSyncing.value = true
            iptvRepository.addPlaylist(name, url, activateImmediately = true)
            _isSyncing.value = false
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch {
            iptvRepository.deletePlaylist(playlistId)
        }
    }

    fun deleteAllPlaylists() {
        viewModelScope.launch {
            iptvRepository.deleteAllPlaylists()
        }
    }

    fun loadPresetPlaylists() {
        viewModelScope.launch {
            _isSyncing.value = true
            iptvRepository.loadPresetPlaylists()
            _isSyncing.value = false
        }
    }

    val channels: StateFlow<List<IptvChannel>> = combine(
        _selectedCategory,
        _searchQuery,
        lockedCategories,
        _sessionUnlockedCategories
    ) { category, query, locked, unlocked ->
        QuadChannelQuery(category, query, locked, unlocked)
    }.flatMapLatest { q ->
        val rawFlow = if (q.query.isNotBlank()) {
            iptvRepository.searchChannels(q.query)
        } else {
            iptvRepository.getChannelsByCategory(q.category)
        }
        combine(rawFlow, MutableStateFlow(q)) { list, queryInfo ->
            val hiddenLocked = queryInfo.locked - queryInfo.unlocked
            if (hiddenLocked.isEmpty()) {
                list
            } else {
                list.filter { !isGroupLocked(it.groupTitle, hiddenLocked) }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private fun isGroupLocked(groupTitle: String, hiddenLocked: Set<String>): Boolean {
        if (hiddenLocked.isEmpty()) return false
        return IptvParser.parseGroupTokens(groupTitle).any { token ->
            hiddenLocked.any { it.equals(token, ignoreCase = true) }
        }
    }

    private data class QuadChannelQuery(
        val category: String,
        val query: String,
        val locked: Set<String>,
        val unlocked: Set<String>
    )

    private val _currentPlayingChannel = MutableStateFlow<IptvChannel?>(null)
    val currentPlayingChannel: StateFlow<IptvChannel?> = _currentPlayingChannel.asStateFlow()

    private val _playbackError = MutableStateFlow<String?>(null)
    val playbackError: StateFlow<String?> = _playbackError.asStateFlow()

    fun selectCategory(category: String) {
        _selectedCategory.value = category
        _searchQuery.value = ""
    }

    fun unlockCategory(category: String) {
        _sessionUnlockedCategories.value = _sessionUnlockedCategories.value + category
    }

    fun toggleCategoryLock(category: String) {
        if (category == "All" || category == "Favorites" || category == "Recent") return
        viewModelScope.launch {
            val isCurrentlyLocked = lockedCategories.value.contains(category)
            val willLock = !isCurrentlyLocked
            preferences.setIptvCategoryLocked(category, willLock)
            if (willLock) {
                _sessionUnlockedCategories.value = _sessionUnlockedCategories.value - category
                if (_selectedCategory.value == category) {
                    _selectedCategory.value = "All"
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun playChannel(channel: IptvChannel) {
        _playbackError.value = null
        _miniPlayerChannel.value = null
        _currentPlayingChannel.value = channel
        viewModelScope.launch {
            preferences.setLastPlayedChannelId(channel.id)
        }
    }

    fun minimizeToPiP() {
        val current = _currentPlayingChannel.value ?: return
        _currentPlayingChannel.value = null
        _playbackError.value = null
        _miniPlayerChannel.value = current
    }

    fun expandMiniPlayer(): IptvChannel? {
        val mini = _miniPlayerChannel.value ?: return null
        _miniPlayerChannel.value = null
        _currentPlayingChannel.value = mini
        return mini
    }

    fun closeMiniPlayer() {
        _miniPlayerChannel.value = null
    }

    fun nextMiniPlayerChannel() {
        val currentList = channels.value.ifEmpty { favoriteChannels.value }
        val current = _miniPlayerChannel.value ?: return
        val currentIndex = currentList.indexOfFirst { it.id == current.id }
        if (currentIndex != -1 && currentList.isNotEmpty()) {
            val nextCh = currentList[(currentIndex + 1) % currentList.size]
            _miniPlayerChannel.value = nextCh
            viewModelScope.launch {
                preferences.setLastPlayedChannelId(nextCh.id)
            }
        }
    }

    fun resumeLastChannel() {
        lastPlayedChannel.value?.let { playChannel(it) }
    }

    fun getChannelEpg(channel: IptvChannel, programsMap: Map<String, List<EpgProgram>>): ChannelEpgInfo {
        return EpgManager.getChannelNowNext(channel, programsById = programsMap)
    }

    fun closePlayer() {
        _currentPlayingChannel.value = null
        _playbackError.value = null
    }

    fun nextChannel() {
        val currentList = channels.value
        val current = _currentPlayingChannel.value ?: return
        val currentIndex = currentList.indexOfFirst { it.id == current.id }
        if (currentIndex != -1 && currentList.isNotEmpty()) {
            val nextIndex = (currentIndex + 1) % currentList.size
            playChannel(currentList[nextIndex])
        }
    }

    fun prevChannel() {
        val currentList = channels.value
        val current = _currentPlayingChannel.value ?: return
        val currentIndex = currentList.indexOfFirst { it.id == current.id }
        if (currentIndex != -1 && currentList.isNotEmpty()) {
            val prevIndex = if (currentIndex - 1 < 0) currentList.lastIndex else currentIndex - 1
            playChannel(currentList[prevIndex])
        }
    }

    fun nextFavoriteChannel() {
        val current = _currentPlayingChannel.value ?: return
        val next = resolveAdjacentChannel(favoriteChannels.value, current.id, step = +1) ?: return
        if (next.id != current.id) {
            playChannel(next)
        }
    }

    fun prevFavoriteChannel() {
        val current = _currentPlayingChannel.value ?: return
        val prev = resolveAdjacentChannel(favoriteChannels.value, current.id, step = -1) ?: return
        if (prev.id != current.id) {
            playChannel(prev)
        }
    }

    companion object {
        fun resolveAdjacentChannel(
            list: List<IptvChannel>,
            currentId: Long,
            step: Int
        ): IptvChannel? {
            if (list.isEmpty()) return null
            if (list.size == 1) return list[0]
            val currentIndex = list.indexOfFirst { it.id == currentId }
            if (currentIndex == -1) return list.first()
            val targetIndex = (currentIndex + step).mod(list.size)
            return list[targetIndex]
        }
    }

    fun toggleFavorite(channel: IptvChannel) {
        viewModelScope.launch {
            iptvRepository.toggleFavorite(channel)
            val current = _currentPlayingChannel.value
            if (current != null && current.id == channel.id) {
                _currentPlayingChannel.value = current.copy(isFavorite = !current.isFavorite)
            }
        }
    }

    fun setPlaybackError(error: String?) {
        _playbackError.value = error
    }

    fun retryPlayback() {
        if (_currentPlayingChannel.value != null) {
            _playbackError.value = null
        }
    }
}
