package com.example.strangerdirectory

import android.content.Context
import android.media.MediaPlayer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

internal class SoundManager(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null
    private var inForeground = false

    var isMusicEnabled by mutableStateOf(LocalDataManager.isMusicEnabled(context))
        private set

    fun resumeMusic() {
        inForeground = true
        playIfEnabled()
    }

    fun pauseMusic() {
        inForeground = false
        val player = mediaPlayer
        if (player?.isPlaying == true) player.pause()
    }

    fun updateMusicPreference(enabled: Boolean) {
        isMusicEnabled = enabled
        LocalDataManager.setMusicEnabled(context, enabled)
        if (enabled) {
            playIfEnabled()
        } else {
            release()
        }
    }

    fun release() {
        mediaPlayer?.release()
        mediaPlayer = null
    }

    private fun playIfEnabled() {
        if (!inForeground || !isMusicEnabled) return

        val player = mediaPlayer ?: MediaPlayer.create(context, R.raw.fon1)?.apply {
            isLooping = true
            setOnErrorListener { failedPlayer, _, _ ->
                if (mediaPlayer === failedPlayer) release()
                true
            }
            mediaPlayer = this
        }
        player?.start()
    }
}
