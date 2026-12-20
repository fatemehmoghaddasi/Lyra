package com.example.lyra.domain.repository

import com.example.data.model.Music

interface LocalMusicRepository {
    suspend fun getLocalMusics(): List<Music>
    suspend fun hideMusics(musicIds: List<String>)

}