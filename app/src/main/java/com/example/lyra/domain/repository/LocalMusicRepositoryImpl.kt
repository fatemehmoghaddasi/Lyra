package com.example.lyra.domain.repository

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import androidx.core.net.toUri
import com.example.data.local.DeletedLocalMusicDao
import com.example.data.local.entity.DeletedLocalMusicEntity
import com.example.data.model.Music
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import jakarta.inject.Singleton

@Singleton
class LocalMusicRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val deletedLocalMusicDao: DeletedLocalMusicDao

) : LocalMusicRepository {
    override suspend fun getLocalMusics(): List<Music> {
        val deletedMusicIds = deletedLocalMusicDao
            .getAllDeletedMusicIds()
            .toSet()
        val musics = mutableListOf<Music>()

        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM_ID
        )

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"

        context.contentResolver.query(
            collection,
            projection,
            selection,
            null,
            "${MediaStore.Audio.Media.TITLE} ASC"
        )?.use { cursor ->

            val idColumn = cursor.getColumnIndexOrThrow(
                MediaStore.Audio.Media._ID
            )

            val titleColumn = cursor.getColumnIndexOrThrow(
                MediaStore.Audio.Media.TITLE
            )

            val artistColumn = cursor.getColumnIndexOrThrow(
                MediaStore.Audio.Media.ARTIST
            )

            val albumIdColumn = cursor.getColumnIndexOrThrow(
                MediaStore.Audio.Media.ALBUM_ID
            )

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val musicId = "local_$id"

                if (musicId in deletedMusicIds) {
                    continue
                }

                val title = cursor.getString(titleColumn)
                val artist = cursor.getString(artistColumn)
                val albumId = cursor.getLong(albumIdColumn)

                val audioUri = ContentUris.withAppendedId(
                    collection,
                    id
                )

                val imageUri = ContentUris.withAppendedId(
                    "content://media/external/audio/albumart".toUri(),

                    albumId
                )

                musics.add(
                    Music(
                        id = musicId,
                        title = title,
                        artist = artist,
                        audioUrl = audioUri.toString(),
                        imageUrl = imageUri.toString()
                    )
                )
            }
        }

        return musics
    }

    override suspend fun hideMusics(musicIds: List<String>) {
        musicIds.forEach { musicId ->
            deletedLocalMusicDao.insert(
                DeletedLocalMusicEntity(
                    musicId = musicId
                )
            )
        }
    }
}
