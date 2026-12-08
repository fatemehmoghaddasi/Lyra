package com.example.lyra.di

import com.example.lyra.domain.repository.MusicRepository
import com.example.lyra.domain.repository.MusicRepositoryImpl
import com.example.lyra.domain.repository.PlaybackRepository
import com.example.lyra.playback.PlaybackRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PlaybackModule {
    @Binds
    @Singleton
    abstract fun bindsPlaybackRepository(
        playbackRepository: PlaybackRepositoryImpl
    ): PlaybackRepository


    @Binds
    @Singleton
    abstract fun bindMusicRepository(
        implementation: MusicRepositoryImpl
    ): MusicRepository
}
