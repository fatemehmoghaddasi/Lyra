package com.example.lyra.di

import android.content.Context
import androidx.room.Room
import com.example.data.local.DeletedLocalMusicDao
import com.example.data.local.LyraDatabase
import com.example.data.local.PlaylistDao
import com.example.data.local.PlaylistFavoriteDao
import com.example.data.local.RecentlyPlayedDao
import com.example.data.local.RecentlyPlayedPlaylistDao
import com.example.data.migration.MIGRATION_1_2
import com.example.data.migration.MIGRATION_2_3
import com.example.data.migration.MIGRATION_3_4
import com.example.data.migration.MIGRATION_4_5
import com.example.data.migration.MIGRATION_5_6
import com.example.data.migration.MIGRATION_6_7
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
                MIGRATION_2_3,
                MIGRATION_3_4,
                MIGRATION_4_5,
                MIGRATION_5_6,
                MIGRATION_6_7,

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


    @Provides
    @Singleton
    fun providePlaylistFavoriteDao(
        database: LyraDatabase
    ): PlaylistFavoriteDao {
        return database.playlistFavoriteDao()
    }

    @Provides
    @Singleton
    fun provideDeletedLocalMusicDao(
        database: LyraDatabase
    ): DeletedLocalMusicDao {
        return database.deletedLocalMusicDao()
    }

    @Provides
    @Singleton
    fun provideRecentlyPlayedPlaylistDao(
        database: LyraDatabase
    ): RecentlyPlayedPlaylistDao {
        return database.recentlyPlayedPlaylistDao()
    }

}


