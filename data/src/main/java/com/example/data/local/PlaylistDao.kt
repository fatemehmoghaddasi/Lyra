package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.data.local.entity.PlaylistEntity
import com.example.data.local.entity.PlaylistMusicEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistDao {

    @Query("SELECT * FROM playlists ORDER BY id DESC")
    fun getAllPlaylists(): Flow<List<PlaylistEntity>>

    @Insert
    suspend fun createPlaylist(playlistEntity: PlaylistEntity)

    @Delete
    suspend fun deletePlaylist(playlistEntity: PlaylistEntity)

    @Insert
    suspend fun addMusicToPlaylist(playlistEntity: PlaylistMusicEntity)

    @Query("SELECT * FROM playlist_musics WHERE playlistId = :playlistId")
    fun getPlaylistMusics(playlistId: Int): Flow<List<PlaylistMusicEntity>>

    @Query("DELETE FROM playlist_musics WHERE playlistId = :playlistId AND musicId = :musicId")
    suspend fun removeMusicFromPlaylist(playlistId: Int, musicId: String)
}
