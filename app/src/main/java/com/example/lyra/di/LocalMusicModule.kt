package com.example.lyra.di

import com.example.lyra.domain.repository.LocalMusicRepository
import com.example.lyra.domain.repository.LocalMusicRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class LocalMusicModule {
    @Binds
    @Singleton
    abstract fun bindLocalMusicRepository(
        repository: LocalMusicRepositoryImpl
    ): LocalMusicRepository
}
