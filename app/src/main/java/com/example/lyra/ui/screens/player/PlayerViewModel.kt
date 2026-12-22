package com.example.lyra.ui.screens.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.RecentlyPlayedPlaylistEntity
import com.example.data.model.Music
import com.example.lyra.domain.RecentlyPlayedRepository
import com.example.lyra.domain.model.LyricLine
import com.example.lyra.domain.repository.FavoriteRepository
import com.example.lyra.domain.repository.LocalMusicRepository
import com.example.lyra.domain.repository.LyricsRepository
import com.example.lyra.domain.repository.MusicRepository
import com.example.lyra.domain.repository.PlaybackRepository
import com.example.lyra.domain.repository.PlaylistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playbackRepository: PlaybackRepository,
    private val musicRepository: MusicRepository,
    private val favoriteRepository: FavoriteRepository,
    private val recentlyPlayedRepository: RecentlyPlayedRepository,
    private val localMusicRepository: LocalMusicRepository,
    private val lyricsRepository: LyricsRepository,
    private val playlistRepository: PlaylistRepository
) : ViewModel() {
    private val _uiState: MutableStateFlow<PlayerUiState> = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    val playlists = playlistRepository.getAllPlaylists()
    val recentlyPlayedPlaylists: StateFlow<List<RecentlyPlayedPlaylistEntity>> =
        playlistRepository.getRecentlyPlayedPlaylists()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )
    private val _addMusicResult = MutableSharedFlow<Boolean>()
    val addMusicResult = _addMusicResult.asSharedFlow()
    private var lastSavedMusicId: String? = null
    private var lastLyricsMusicId: String? = null
    private fun loadLyrics(music: Music) {
        if (lastLyricsMusicId == music.id) return

        lastLyricsMusicId = music.id

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    lyrics = null,
                    lyricLines = emptyList(),
                    currentLyricIndex = -1,
                    isLoadingLyrics = true,
                    lyricsError = null
                )
            }

            try {
                val lyrics = lyricsRepository.getLyrics(
                    trackName = music.title,
                    artistName = music.artist
                )

                val lyricLines = lyrics?.syncedLyrics?.let { syncedText ->
                    parseSyncedLyrics(syncedText)
                } ?: emptyList()

                _uiState.update {
                    it.copy(
                        lyrics = lyrics,
                        lyricLines = lyricLines,
                        currentLyricIndex = -1,
                        isLoadingLyrics = false,
                        lyricsError = if (lyrics == null) "Lyrics not found" else null
                    )
                }

            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingLyrics = false,
                        lyricsError = exception.message ?: "Failed to load lyrics"
                    )
                }
            }
        }
    }

    private fun parseSyncedLyrics(syncedLyrics: String): List<LyricLine> {
        val result = mutableListOf<LyricLine>()

        val regex = Regex("""\[(\d{2}):(\d{2})\.(\d{2,3})](.*)""")

        syncedLyrics.lines().forEach { line ->
            val match = regex.find(line) ?: return@forEach

            val minutes = match.groupValues[1].toLong()
            val seconds = match.groupValues[2].toLong()
            val fraction = match.groupValues[3].padEnd(3, '0').take(3).toLong()
            val text = match.groupValues[4].trim()

            val time = minutes * 60_000 + seconds * 1_000 + fraction

            result.add(
                LyricLine(
                    time = time,
                    text = text
                )
            )
        }

        return result.sortedBy { it.time }
    }

    private fun updateCurrentLyric(position: Long) {
        val lines = _uiState.value.lyricLines

        if (lines.isEmpty()) return

        val index = lines.indexOfLast { line ->
            line.time <= position
        }

        _uiState.update {
            it.copy(currentLyricIndex = index)
        }
    }

    init {
        loadMusics()
        observePlaybackState()
        connectToPlayer()
        observeProgress()
        observeFavoriteMusics()
        observeRecentlyPlayed()
        observeAmplitude()
    }

    private fun loadMusics() {
        val musics = musicRepository.getMusics()

        _uiState.update {
            it.copy(musics = musics)
        }
    }

    private fun observePlaybackState() {
        viewModelScope.launch {
            playbackRepository.playbackState.collect { state ->

                _uiState.update {
                    it.copy(playbackState = state)
                }
                state.currentMusic?.let { music ->
                    loadLyrics(music)
                    if (lastSavedMusicId != music.id) {
                        lastSavedMusicId = music.id

                        viewModelScope.launch {
                            recentlyPlayedRepository.addRecentlyPlayed(music)
                        }
                    }
                }

            }
        }
    }

    private fun connectToPlayer() {
        viewModelScope.launch {

            try {
                playbackRepository.connect()

                _uiState.update {
                    it.copy(
                        isConnecting = false,
                        isConnected = true,
                        errorMessage = null
                    )
                }

            } catch (exception: Exception) {

                _uiState.update {
                    it.copy(
                        isConnecting = false,
                        isConnected = false,
                        errorMessage = exception.message
                            ?: "Could not connect to player"
                    )
                }
            }
        }
    }

    private fun observeProgress() {
        viewModelScope.launch {

            while (true) {

                if (_uiState.value.playbackState.isPlaying) {
                    playbackRepository.refreshProgress()

                    updateCurrentLyric(
                        _uiState.value.playbackState.currentPosition
                    )
                }

                delay(500.milliseconds)
            }
        }
    }

    private fun observeFavoriteMusics() {
        viewModelScope.launch {
            favoriteRepository.getAllFavorites().collect { favorites ->
                _uiState.update {
                    it.copy(favoriteMusics = favorites)
                }
            }
        }
    }

    private fun observeRecentlyPlayed() {
        viewModelScope.launch {
            recentlyPlayedRepository.getRecentlyPlayed().collect { musics ->
                _uiState.update {
                    it.copy(recentlyPlayedMusics = musics)
                }
            }
        }
    }
    fun clearRecentlyPlayed() {
        viewModelScope.launch {
            recentlyPlayedRepository.clearRecentlyPlayed()
        }
    }

    fun onSongSelected(songId: String) {

        if (!_uiState.value.isConnected) return

        viewModelScope.launch {
            // First, search in online music
            val onlineMusics = _uiState.value.musics

            val onlineIndex = onlineMusics.indexOfFirst {
                it.id == songId
            }

            if (onlineIndex != -1) {
                playbackRepository.playPlaylist(
                    musics = onlineMusics,
                    startIndex = onlineIndex
                )
                return@launch
            }

            // If not found, search in local music
            val localMusics = withContext(Dispatchers.IO) {
                localMusicRepository.getLocalMusics()
            }

            val localIndex = localMusics.indexOfFirst {
                it.id == songId
            }

            if (localIndex != -1) {
                playbackRepository.playPlaylist(
                    musics = localMusics,
                    startIndex = localIndex
                )
            }
        }
    }

    fun onFavoriteClick(music: Music) {
        viewModelScope.launch {
            val isFavorite = _uiState.value.favoriteMusics.any {
                it.id == music.id
            }

            if (isFavorite) {
                favoriteRepository.deleteFavorite(music)
            } else {
                favoriteRepository.insertFavorite(music)
            }
        }
    }
    fun addMusicToPlaylist(playlistId: Int, musicId: String) {
        viewModelScope.launch {
            val isAdded = playlistRepository.addMusicToPlaylist(
                playlistId = playlistId,
                musicId = musicId
            )

            _addMusicResult.emit(isAdded)
        }
    }

    fun onPlayPauseClick() {
        if (_uiState.value.isConnected) {
            playbackRepository.playPause()
        }
    }

    fun onNextClick() {
        if (_uiState.value.isConnected) {
            playbackRepository.next()
        }
    }

    fun onPreviousClick() {
        if (_uiState.value.isConnected) {
            playbackRepository.previous()
        }
    }
    fun onRepeatClick() {
        if (_uiState.value.isConnected) {
            playbackRepository.toggleRepeatOne()
        }
    }

    fun onSeek(position: Long) {
        if (_uiState.value.isConnected) {
            playbackRepository.seekTo(position)
        }
    }
    private fun observeAmplitude() {
        viewModelScope.launch {
            playbackRepository.amplitude.collect { amplitude ->
                _uiState.update {
                    it.copy(amplitude = amplitude)
                }
            }
        }
    }
}



