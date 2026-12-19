package com.example.stopwatch

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.example.R

/**
 * Lightweight offline audio controller backed by a bundled raw MP3 track.
 * Loops seamlessly while the stopwatch runs and rewinds cleanly when stopped.
 */
class AuraAudioPlayer(context: Context) {
    private val appContext = context.applicationContext
    private var mediaPlayer: MediaPlayer? = null

    fun playFromStart() {
        try {
            val player = ensurePlayer() ?: return
            if (player.isPlaying) {
                player.seekTo(0)
            } else {
                player.seekTo(0)
                player.start()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to start aura audio playback", e)
            resetPlayer()
        }
    }

    fun stopAndRewind() {
        try {
            val player = mediaPlayer ?: return
            if (player.isPlaying) {
                player.pause()
            }
            player.seekTo(0)
        } catch (e: Exception) {
            Log.w(TAG, "Unable to stop aura audio playback", e)
            resetPlayer()
        }
    }

    fun release() {
        resetPlayer()
    }

    private fun ensurePlayer(): MediaPlayer? {
        mediaPlayer?.let { return it }
        return try {
            val created = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build(),
                )
                isLooping = true
            }
            appContext.resources.openRawResourceFd(R.raw.aura_farming_bgm).use { afd ->
                created.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            }
            created.prepare()
            mediaPlayer = created
            created
        } catch (e: Exception) {
            Log.w(TAG, "Failed to initialize MediaPlayer", e)
            null
        }
    }

    private fun resetPlayer() {
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
            // Safe cleanup
        } finally {
            mediaPlayer = null
        }
    }

    companion object {
        private const val TAG = "AuraAudioPlayer"
    }
}
