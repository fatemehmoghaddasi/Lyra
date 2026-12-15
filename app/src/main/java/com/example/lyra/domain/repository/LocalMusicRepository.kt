package com.example.lyra.domain.repository

import com.example.data.model.Music

interface LocalMusicRepository {
    fun getLocalMusics(): List<Music>

}