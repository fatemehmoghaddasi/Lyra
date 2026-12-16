package com.example.lyra.playback

import com.example.data.model.Music

data class PlaybackState(
    val currentMusic: Music? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentPosition: Long = 0L,
    val duration: Long = 0L,
    val isRepeatOne: Boolean = false,
)
