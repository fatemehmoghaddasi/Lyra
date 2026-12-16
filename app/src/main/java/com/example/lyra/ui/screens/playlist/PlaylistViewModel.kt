package com.example.lyra.ui.screens.playlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.PlaylistEntity
import com.example.lyra.domain.repository.PlaylistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaylistViewModel @Inject constructor(private val playlistRepository: PlaylistRepository) :
    ViewModel() {
    val playlists: StateFlow<List<PlaylistEntity>> =
        playlistRepository.getAllPlaylists()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    fun createPlaylist(name: String) {
        if (name.isBlank()) return

        viewModelScope.launch {
            playlistRepository.createPlaylist(name.trim())
        }
    }

    fun deletePlaylist(playlist: PlaylistEntity) {
        viewModelScope.launch {
            playlistRepository.deletePlaylist(playlist)
        }
    }

    fun addMusicToPlaylist(
        playlistId: Int,
        musicId: String,
    ) {
        viewModelScope.launch {
            playlistRepository.addMusicToPlaylist(playlistId, musicId)
        }
    }

    fun removeMusicFromPlaylist(
        playlistId: Int,
        musicId: String
    ) {
        viewModelScope.launch {
            playlistRepository.removeMusicFromPlaylist(playlistId, musicId)
        }
    }

    fun getPlaylistMusic(playlistId: Int) =
        playlistRepository.getPlaylistMusics(playlistId)
}
