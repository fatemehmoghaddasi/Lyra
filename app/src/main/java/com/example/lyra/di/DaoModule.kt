package com.example.lyra.di

import com.example.data.local.FavoriteDao
import com.example.data.local.LyraDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class DaoModule {
    @Provides
    @Singleton
    fun providesFavoriteDao(
        database: LyraDatabase
    ): FavoriteDao {
        return database.favoriteDao()
    }
}
