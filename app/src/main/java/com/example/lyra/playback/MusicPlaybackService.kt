package com.example.lyra.playback

import android.content.Context
import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import kotlinx.coroutines.flow.MutableStateFlow


class MusicPlaybackService : MediaSessionService() {
    companion object {
        val amplitudeFlow = MutableStateFlow(0f)
    }
    private var mediaSession: MediaSession? = null

    @Volatile
    private var latestAmplitude: Float = 0f


    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()

        val audioAmplitudeProcessor = AudioAmplitudeProcessor { amplitude ->
            latestAmplitude = amplitude
            amplitudeFlow.value = amplitude
        }


        val renderersFactory = object : DefaultRenderersFactory(this) {

            override fun buildAudioSink(
                context: Context,
                enableFloatOutput: Boolean,
                enableAudioOutputPlaybackParams: Boolean
            ): AudioSink? {

                return DefaultAudioSink.Builder(context)
                    .setEnableFloatOutput(enableFloatOutput)
                    .setEnableAudioOutputPlaybackParameters(
                        enableAudioOutputPlaybackParams
                    )
                    .setAudioProcessors(
                        arrayOf(audioAmplitudeProcessor)
                    )
                    .build()
            }
        }


        val player = ExoPlayer.Builder(
            this,
            renderersFactory
        )
            .build()
            .apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(C.USAGE_MEDIA)
                        .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                        .build(),
                    true
                )

                repeatMode = Player.REPEAT_MODE_ALL
            }

        mediaSession = MediaSession.Builder(this, player).build()
    }
    override fun onTaskRemoved(rootIntent: Intent?) {
        // Keep playback service alive when the app is removed from recent tasks.
        if (mediaSession?.player?.isPlaying == true) {
            return
        }

        super.onTaskRemoved(rootIntent)
    }

    override fun onGetSession(
        controllerInfo: MediaSession.ControllerInfo
    ): MediaSession? {
        return mediaSession
    }

    override fun onDestroy() {
        mediaSession?.let { session ->
            session.player.release()
            session.release()
        }
        mediaSession = null

        super.onDestroy()
    }
}

