package com.example.lyra.di

import com.example.lyra.domain.repository.PlaylistRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PlaylistModule {
    @Binds
    @Singleton
    abstract fun bindsPlaylistModule(playlistRepository: PlaylistRepository): PlaylistRepository
}
