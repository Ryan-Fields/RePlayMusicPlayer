package com.example.replaymusicplayer

import android.content.Intent
import android.media.audiofx.Visualizer
import android.content.pm.PackageManager
import android.Manifest
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

@OptIn(UnstableApi::class)
class RePlayPlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private lateinit var exoPlayer: ExoPlayer
    private var visualizer: Visualizer? = null
    
    companion object {
        @Volatile
        var latestMagnitudes = FloatArray(64) { 0f }
    }

    override fun onCreate() {
        super.onCreate()

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        exoPlayer = ExoPlayer.Builder(this)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build()

        exoPlayer.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                if (audioSessionId != C.AUDIO_SESSION_ID_UNSET) {
                    setupVisualizer(audioSessionId)
                }
            }
            
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying && visualizer == null) {
                    val sessionId = exoPlayer.audioSessionId
                    if (sessionId != C.AUDIO_SESSION_ID_UNSET) {
                        setupVisualizer(sessionId)
                    }
                }
                visualizer?.enabled = isPlaying
            }
        })

        mediaSession = MediaSession.Builder(this, exoPlayer)
            .setCallback(RePlaySessionCallback())
            .build()
            
        // Initial setup if session ID is already available
        val sessionId = exoPlayer.audioSessionId
        if (sessionId != C.AUDIO_SESSION_ID_UNSET) {
            setupVisualizer(sessionId)
        }
    }

    private fun setupVisualizer(audioSessionId: Int) {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            return
        }
        
        try {
            visualizer?.release()
            visualizer = Visualizer(audioSessionId).apply {
                captureSize = Visualizer.getCaptureSizeRange()[1]
                setDataCaptureListener(object : Visualizer.OnDataCaptureListener {
                    override fun onWaveFormDataCapture(v: Visualizer?, waveform: ByteArray?, samplingRate: Int) {}
                    
                    override fun onFftDataCapture(v: Visualizer?, fft: ByteArray?, samplingRate: Int) {
                        if (fft != null) {
                            val magnitudes = FloatArray(64)
                            // Index 0 is DC, index 1 is Nyquist.
                            magnitudes[0] = (Math.abs(fft[0].toInt()).toFloat() / 128f).coerceIn(0f, 1f)
                            
                            for (i in 1 until 64) {
                                val r = fft[i * 2].toInt()
                                val j = fft[i * 2 + 1].toInt()
                                val mag = Math.hypot(r.toDouble(), j.toDouble()).toFloat()
                                // Increase sensitivity for better movement
                                magnitudes[i] = (mag / 64f).coerceIn(0f, 1f)
                            }
                            latestMagnitudes = magnitudes
                        }
                    }
                }, Visualizer.getMaxCaptureRate(), false, true)
                enabled = true
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player != null && !player.playWhenReady) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        visualizer?.release()
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }
}

class RePlaySessionCallback : MediaSession.Callback {
    override fun onCustomCommand(
        session: MediaSession,
        controller: MediaSession.ControllerInfo,
        customCommand: androidx.media3.session.SessionCommand,
        args: android.os.Bundle
    ): com.google.common.util.concurrent.ListenableFuture<androidx.media3.session.SessionResult> {

        if (customCommand.customAction == "TRIGGER_ANTI_SKIP") {
            val player = session.player
            val currentPos = player.currentPosition
            player.seekTo(currentPos + 300)
            return com.google.common.util.concurrent.Futures.immediateFuture(
                androidx.media3.session.SessionResult(androidx.media3.session.SessionResult.RESULT_SUCCESS)
            )
        }

        return com.google.common.util.concurrent.Futures.immediateFuture(
            androidx.media3.session.SessionResult(androidx.media3.session.SessionResult.RESULT_ERROR_NOT_SUPPORTED)
        )
    }
}