package com.example.lyra.ui.screens.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Music
import com.example.lyra.domain.RecentlyPlayedRepository
import com.example.lyra.domain.repository.FavoriteRepository
import com.example.lyra.domain.repository.LocalMusicRepository
import com.example.lyra.domain.repository.MusicRepository
import com.example.lyra.domain.repository.PlaybackRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
    private val localMusicRepository: LocalMusicRepository
) : ViewModel() {
    private val _uiState: MutableStateFlow<PlayerUiState> = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    private var lastSavedMusicId: String? = null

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



