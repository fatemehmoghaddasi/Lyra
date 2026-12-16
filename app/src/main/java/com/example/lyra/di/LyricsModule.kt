package com.example.lyra.di

import com.example.lyra.domain.repository.LyricsRepository
import com.example.lyra.domain.repository.LyricsRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class LyricsModule {
    @Binds
    @Singleton
    abstract fun bindsLyricsRepository(
        lyricsRepository: LyricsRepositoryImpl
    ): LyricsRepository
}
