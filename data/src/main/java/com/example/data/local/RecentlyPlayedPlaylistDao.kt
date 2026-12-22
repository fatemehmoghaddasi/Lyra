package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.RecentlyPlayedPlaylistEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentlyPlayedPlaylistDao {

    @Query(
        "SELECT * FROM recently_played_playlists " +
                "ORDER BY playedAt DESC"
    )
    fun getRecentlyPlayedPlaylists():
            Flow<List<RecentlyPlayedPlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addRecentlyPlayedPlaylist(
        playlist: RecentlyPlayedPlaylistEntity
    )

    @Query("DELETE FROM recently_played_playlists")
    suspend fun clearRecentlyPlayedPlaylists()

    @Query(
        "DELETE FROM recently_played_playlists " +
                "WHERE playlistId = :playlistId"
    )
    suspend fun deleteRecentlyPlayedPlaylist(playlistId: Int)
}