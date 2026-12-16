package com.example.lyra.di

import android.content.Context
import androidx.room.Room
import com.example.data.local.LyraDatabase
import com.example.data.local.PlaylistDao
import com.example.data.local.RecentlyPlayedDao
import com.example.data.migration.MIGRATION_1_2
import com.example.data.migration.MIGRATION_2_3
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class DatabaseModule {
    @Provides
    @Singleton
    fun providesDatabase(
        @ApplicationContext context: Context
    ): LyraDatabase {
        return Room.databaseBuilder(
            context,
            LyraDatabase::class.java,
            "lyra_db"
        )
            .addMigrations(
                MIGRATION_1_2,
                MIGRATION_2_3
            )
            .build()
    }

    @Provides
    @Singleton
    fun provideRecentlyPlayedDao(
        database: LyraDatabase
    ): RecentlyPlayedDao {
        return database.recentlyPlayedDao()
    }

    @Provides
    @Singleton
    fun providePlaylistDao(
        database: LyraDatabase
    ): PlaylistDao {
        return database.playlistDao()
    }
}


