package com.example.lyra.di

import com.example.lyra.domain.repository.PlaylistRepository
import com.example.lyra.domain.repository.PlaylistRepositoryImpl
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
    abstract fun bindPlaylistModule(playlistRepository: PlaylistRepositoryImpl): PlaylistRepository
}
