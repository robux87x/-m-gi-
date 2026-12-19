package com.example.stopwatch

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import com.example.R
import java.io.File
import java.io.FileOutputStream

/**
 * Helper for copying a user-picked MP3 into private app storage and deleting it back to default.
 * Requires zero storage permissions when paired with ActivityResultContracts.OpenDocument.
 */
object CustomAudioStorage {
    private const val CUSTOM_AUDIO_FILE = "custom_aura_bgm.mp3"

    fun customFile(context: Context): File = File(context.applicationContext.filesDir, CUSTOM_AUDIO_FILE)

    fun saveFromUri(context: Context, uri: Uri): String? {
        val appContext = context.applicationContext
        val target = customFile(appContext)
        return try {
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(target).use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            if (!target.exists() || target.length() == 0L) {
                target.delete()
                return null
            }
            resolveDisplayName(appContext, uri) ?: "custom.mp3"
        } catch (e: Exception) {
            Log.w("CustomAudioStorage", "Failed to copy custom audio", e)
            target.delete()
            null
        }
    }

    fun deleteCustom(context: Context) {
        try {
            val target = customFile(context)
            if (target.exists()) {
                target.delete()
            }
        } catch (_: Exception) {
            // Safe cleanup
        }
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else {
                        null
                    }
                }
        } catch (_: Exception) {
            null
        }
    }
}

/**
 * Lightweight offline audio controller backed by either a user-selected MP3 in internal storage
 * or the bundled default raw MP3 track.
 */
class AuraAudioPlayer(context: Context) {
    private val appContext = context.applicationContext
    private var mediaPlayer: MediaPlayer? = null
    private var loadedSourceKey: String? = null

    fun playFromStart(useCustomAudio: Boolean) {
        try {
            val customFile = CustomAudioStorage.customFile(appContext)
            val resolvedCustom = useCustomAudio && customFile.exists() && customFile.length() > 0L
            val sourceKey = if (resolvedCustom) "custom:${customFile.lastModified()}:${customFile.length()}" else "default"

            if (loadedSourceKey != sourceKey) {
                resetPlayer()
            }

            val player = ensurePlayer(resolvedCustom, customFile, sourceKey) ?: return
            player.seekTo(0)
            if (!player.isPlaying) {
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

    fun invalidateSource() {
        resetPlayer()
    }

    fun release() {
        resetPlayer()
    }

    private fun ensurePlayer(useCustom: Boolean, customFile: File, sourceKey: String): MediaPlayer? {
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
            if (useCustom) {
                created.setDataSource(customFile.absolutePath)
            } else {
                appContext.resources.openRawResourceFd(R.raw.aura_farming_bgm).use { afd ->
                    created.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                }
            }
            created.prepare()
            mediaPlayer = created
            loadedSourceKey = sourceKey
            created
        } catch (e: Exception) {
            Log.w(TAG, "Failed to initialize MediaPlayer (useCustom=$useCustom)", e)
            if (useCustom) {
                // Fall back gracefully to default bundled track if custom file is corrupt/unreadable
                resetPlayer()
                ensurePlayer(useCustom = false, customFile = customFile, sourceKey = "default")
            } else {
                null
            }
        }
    }

    private fun resetPlayer() {
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
            // Safe cleanup
        } finally {
            mediaPlayer = null
            loadedSourceKey = null
        }
    }

    companion object {
        private const val TAG = "AuraAudioPlayer"
    }
}
