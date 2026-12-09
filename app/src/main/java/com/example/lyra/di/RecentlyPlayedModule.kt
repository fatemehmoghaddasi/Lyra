package com.example.lyra.di

import com.example.lyra.domain.RecentlyPlayedRepository
import com.example.lyra.domain.RecentlyPlayedRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RecentlyPlayedModule {
    @Binds
    @Singleton
    abstract fun bindsRecentlyPlayed(
        recentlyPlayedRepository: RecentlyPlayedRepositoryImpl
    ): RecentlyPlayedRepository
}
