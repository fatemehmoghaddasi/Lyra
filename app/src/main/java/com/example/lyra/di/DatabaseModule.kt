package com.example.lyra.di

import android.content.Context
import androidx.room.Room
import com.example.data.local.LyraDatabase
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
        ).build()
    }
}
