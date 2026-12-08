package com.example.lyra.di

import com.example.lyra.domain.repository.FavoriteRepository
import com.example.lyra.domain.repository.FavoriteRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class FavoriteModule {
    @Binds
    @Singleton
    abstract fun bindsFavoriteRepository(
        favoriteRepository: FavoriteRepositoryImpl
    ): FavoriteRepository
}
