package com.example.lyra.di

import com.example.lyra.domain.repository.ArtistRepository
import com.example.lyra.domain.repository.ArtistRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ArtistModule {
    @Binds
    @Singleton
    abstract fun bindsArtistRepository(artistRepository: ArtistRepositoryImpl): ArtistRepository
}
