package com.example.lyra.ui.screens.player

import com.example.data.model.Music
import com.example.lyra.domain.model.LyricLine
import com.example.lyra.domain.model.Lyrics
import com.example.lyra.playback.PlaybackState

data class PlayerUiState(
    val musics: List<Music> = emptyList(),
    val favoriteMusics: List<Music> = emptyList(),
    val recentlyPlayedMusics: List<Music> = emptyList(),
    val playbackState: PlaybackState = PlaybackState(),
    val isConnecting: Boolean = true,
    val isConnected: Boolean = false,
    val errorMessage: String? = null,
    val amplitude: Float = 0f,
    val lyrics: Lyrics? = null,
    val isLoadingLyrics: Boolean = false,
    val lyricsError: String? = null,
    val lyricLines: List<LyricLine> = emptyList(),
    val currentLyricIndex: Int = -1
)
