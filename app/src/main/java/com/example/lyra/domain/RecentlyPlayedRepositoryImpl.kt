package com.example.lyra.domain

import com.example.data.local.RecentlyPlayedDao
import com.example.data.mapper.toMusic
import com.example.data.mapper.toRecentlyPlayed
import com.example.data.model.Music
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RecentlyPlayedRepositoryImpl @Inject constructor(
    private val recentlyPlayedDao: RecentlyPlayedDao
) : RecentlyPlayedRepository {

    override fun getRecentlyPlayed(): Flow<List<Music>> {
        return recentlyPlayedDao.getRecentlyPlayed().map { musics ->
            musics.map { music -> music.toMusic() }

        }
    }

    override suspend fun addRecentlyPlayed(music: Music) {
        return recentlyPlayedDao.addRecentlyPlayed(music.toRecentlyPlayed())
    }

    override suspend fun clearRecentlyPlayed() {
        return recentlyPlayedDao.clearRecentlyPlayed()
    }
}
