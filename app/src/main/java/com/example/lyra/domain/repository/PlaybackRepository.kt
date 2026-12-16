package com.example.lyra.domain.repository

import com.example.data.model.Music
import com.example.lyra.playback.PlaybackState
import kotlinx.coroutines.flow.StateFlow

interface PlaybackRepository {
    val playbackState: StateFlow<PlaybackState>

    val amplitude: StateFlow<Float>

    suspend fun connect()

    fun playPlaylist(
        musics: List<Music>,
        startIndex: Int = 0
    )

    fun playPause()

    fun next()

    fun previous()

    fun seekTo(position: Long)

    fun refreshProgress()

    fun toggleRepeatOne()
}