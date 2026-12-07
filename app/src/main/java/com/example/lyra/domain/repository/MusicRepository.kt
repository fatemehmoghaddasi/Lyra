package com.example.lyra.domain.repository

import com.example.data.model.Music

interface MusicRepository {
    fun getMusics(): List<Music>
}
