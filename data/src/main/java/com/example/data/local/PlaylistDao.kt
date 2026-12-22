package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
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

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addMusicToPlaylist(playlistEntity: PlaylistMusicEntity): Long

    @Query("SELECT * FROM playlist_musics WHERE playlistId = :playlistId")
    fun getPlaylistMusics(playlistId: Int): Flow<List<PlaylistMusicEntity>>

    @Query("DELETE FROM playlist_musics WHERE playlistId = :playlistId AND musicId = :musicId")
    suspend fun removeMusicFromPlaylist(playlistId: Int, musicId: String)

    @Query("UPDATE playlists SET imageUri = :imageUri WHERE id = :playlistId")
    suspend fun updatePlaylistCover(
        playlistId: Int,
        imageUri: String?
    )

    @Query("UPDATE playlists SET name = :newName WHERE id = :playlistId")
    suspend fun updatePlaylistName(
        playlistId: Int,
        newName: String
    )

    @Query("SELECT EXISTS(SELECT 1 FROM playlists WHERE LOWER(TRIM(name)) = LOWER(TRIM(:name)))")
    suspend fun isPlaylistNameExists(name: String): Boolean
}
