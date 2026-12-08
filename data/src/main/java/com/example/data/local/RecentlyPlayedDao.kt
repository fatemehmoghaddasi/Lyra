package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.RecentlyPlayedEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentlyPlayedDao {
    @Query("SELECT * FROM recently_played ORDER BY playedAt DESC")
    fun getRecentlyPlayed(): Flow<List<RecentlyPlayedEntity>>

    @Query("DELETE FROM recently_played")
    suspend fun clearRecentlyPlayed()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addRecentlyPlayed(music: RecentlyPlayedEntity)
}
