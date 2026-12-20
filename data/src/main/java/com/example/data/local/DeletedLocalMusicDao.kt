package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.DeletedLocalMusicEntity

@Dao
interface DeletedLocalMusicDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(deletedMusic: DeletedLocalMusicEntity)

    @Query("SELECT musicId FROM deleted_local_musics")
    suspend fun getAllDeletedMusicIds(): List<String>
}