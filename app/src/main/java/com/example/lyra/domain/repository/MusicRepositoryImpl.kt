package com.example.lyra.domain.repository

import com.example.data.model.Music
import com.example.data.repository.sampleMusics

class MusicRepositoryImpl : MusicRepository {
    override fun getMusics(): List<Music> {
        return sampleMusics
    }
}
