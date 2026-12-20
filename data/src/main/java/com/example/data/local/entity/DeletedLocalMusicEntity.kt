package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "deleted_local_musics")
data class DeletedLocalMusicEntity(
    @PrimaryKey
    val musicId: String
)