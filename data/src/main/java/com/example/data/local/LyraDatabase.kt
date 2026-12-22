package com.example.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.data.local.entity.DeletedLocalMusicEntity
import com.example.data.local.entity.FavoriteEntity
import com.example.data.local.entity.PlaylistEntity
import com.example.data.local.entity.PlaylistFavoriteEntity
import com.example.data.local.entity.PlaylistMusicEntity
import com.example.data.local.entity.RecentlyPlayedEntity
import com.example.data.local.entity.RecentlyPlayedPlaylistEntity

@Database(
    entities = [
        FavoriteEntity::class,
        RecentlyPlayedEntity::class,
        PlaylistEntity::class,
        PlaylistMusicEntity::class,
        PlaylistFavoriteEntity::class,
        DeletedLocalMusicEntity::class,
        RecentlyPlayedPlaylistEntity::class,
    ],
    version = 7,
    exportSchema = false
)
abstract class LyraDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun recentlyPlayedDao(): RecentlyPlayedDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun playlistFavoriteDao(): PlaylistFavoriteDao
    abstract fun deletedLocalMusicDao(): DeletedLocalMusicDao

    abstract fun recentlyPlayedPlaylistDao(): RecentlyPlayedPlaylistDao

}


