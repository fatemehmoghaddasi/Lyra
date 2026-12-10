package com.example.lyra.playback

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.data.model.Music
import com.example.lyra.domain.repository.PlaybackRepository
import com.example.lyra.mappers.toMediaItem
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaybackRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context
) : PlaybackRepository {
    private val _amplitude = MutableStateFlow(0f)

    override val amplitude: StateFlow<Float> = _amplitude.asStateFlow()
    private var controller: MediaController? = null

    private var playlist: List<Music> = emptyList()

    private val _playbackState = MutableStateFlow(PlaybackState())

    override val playbackState = _playbackState.asStateFlow()

    private val playerListener = object : Player.Listener {

        override fun onEvents(
            player: Player,
            events: Player.Events
        ) {
            updatePlaybackState(player)
        }
    }

    override suspend fun connect() {

        if (controller != null) return

        val sessionToken = SessionToken(
            context,
            ComponentName(
                context,
                MusicPlaybackService::class.java
            )
        )

        val controllerFuture =
            MediaController.Builder(context, sessionToken)
                .buildAsync()

        val mediaController = withContext(Dispatchers.IO) {
            controllerFuture.get()
        }

        controller = mediaController

        mediaController.addListener(playerListener)

        updatePlaybackState(mediaController)
        MusicPlaybackService.amplitudeFlow
            .onEach { amplitude ->
                _amplitude.value = amplitude
            }
            .launchIn(CoroutineScope(Dispatchers.Main))
    }

    override fun playPlaylist(
        musics: List<Music>,
        startIndex: Int
    ) {

        val player = controller ?: return

        if (musics.isEmpty()) return

        if (startIndex !in musics.indices) return

        playlist = musics

        val mediaItems = musics.map {
            it.toMediaItem()
        }

        player.setMediaItems(
            mediaItems,
            startIndex,
            0L
        )

        player.prepare()
        player.play()
    }

    override fun playPause() {

        val player = controller ?: return

        if (player.isPlaying) {
            player.pause()
        } else {
            player.play()
        }
    }

    override fun next() {
        controller?.seekToNextMediaItem()
    }

    override fun previous() {
        controller?.seekToPreviousMediaItem()
    }

    override fun seekTo(position: Long) {
        controller?.seekTo(position)
    }

    private fun updatePlaybackState(player: Player) {

        val currentSong = playlist.firstOrNull {
            it.id == player.currentMediaItem?.mediaId
        }

        _playbackState.value = PlaybackState(
            currentMusic = currentSong,
            isPlaying = player.isPlaying,
            isBuffering =
                player.playbackState == Player.STATE_BUFFERING,
            currentPosition = player.currentPosition.coerceAtLeast(0L),
            duration = player.duration.coerceAtLeast(0L)
        )
    }

    override fun refreshProgress() {
        controller?.let { player ->
            updatePlaybackState(player)
        }
    }
}


