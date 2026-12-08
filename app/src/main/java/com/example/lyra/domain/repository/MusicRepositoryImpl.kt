package com.example.lyra.domain.repository

import com.example.data.model.Music
import com.example.data.repository.sampleMusics
import javax.inject.Inject


class MusicRepositoryImpl @Inject constructor() : MusicRepository {
    override fun getMusics(): List<Music> {
        return sampleMusics
    }
}
