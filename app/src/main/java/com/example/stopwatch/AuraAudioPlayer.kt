package com.example.stopwatch

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import com.example.R
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Helper for storing multiple user-picked MP3 tracks in private app storage,
 * migrating the legacy single-file track, and deleting individual or all custom tracks.
 * Requires zero storage permissions when paired with ActivityResultContracts.OpenDocument.
 */
object CustomAudioStorage {
    private const val CUSTOM_TRACKS_DIR = "custom_tracks"
    private const val LEGACY_CUSTOM_AUDIO_FILE = "custom_aura_bgm.mp3"

    private const val JSON_KEY_ID = "id"
    private const val JSON_KEY_NAME = "name"
    private const val JSON_KEY_FILE = "file"

    fun tracksDir(context: Context): File {
        val dir = File(context.applicationContext.filesDir, CUSTOM_TRACKS_DIR)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun fileForTrack(context: Context, track: AudioTrackItem): File? {
        val fileName = track.fileName ?: return null
        return File(tracksDir(context), fileName)
    }

    fun saveFromUri(context: Context, uri: Uri): AudioTrackItem? {
        val appContext = context.applicationContext
        val uuid = UUID.randomUUID().toString()
        val fileName = "$uuid.mp3"
        val target = File(tracksDir(appContext), fileName)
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
            val displayName = resolveDisplayName(appContext, uri)?.takeIf { it.isNotBlank() } ?: "custom.mp3"
            AudioTrackItem(
                id = "custom:$uuid",
                displayName = displayName,
                isBuiltIn = false,
                fileName = fileName,
            )
        } catch (e: Exception) {
            Log.w("CustomAudioStorage", "Failed to copy custom audio", e)
            target.delete()
            null
        }
    }

    fun migrateLegacyTrackIfNeeded(
        context: Context,
        legacyName: String?,
    ): AudioTrackItem? {
        val appContext = context.applicationContext
        val legacyFile = File(appContext.filesDir, LEGACY_CUSTOM_AUDIO_FILE)
        if (!legacyFile.exists() || legacyFile.length() == 0L) {
            return null
        }
        val uuid = UUID.randomUUID().toString()
        val fileName = "$uuid.mp3"
        val target = File(tracksDir(appContext), fileName)
        return try {
            legacyFile.copyTo(target, overwrite = true)
            legacyFile.delete()
            AudioTrackItem(
                id = "custom:$uuid",
                displayName = legacyName?.takeIf { it.isNotBlank() } ?: "custom.mp3",
                isBuiltIn = false,
                fileName = fileName,
            )
        } catch (e: Exception) {
            Log.w("CustomAudioStorage", "Failed to migrate legacy custom audio", e)
            target.delete()
            null
        }
    }

    fun deleteTrack(context: Context, track: AudioTrackItem) {
        if (track.isBuiltIn) return
        try {
            val target = fileForTrack(context, track) ?: return
            if (target.exists()) {
                target.delete()
            }
        } catch (_: Exception) {
            // Safe cleanup
        }
    }

    fun deleteAllCustomTracks(context: Context) {
        try {
            val dir = tracksDir(context)
            dir.listFiles()?.forEach { file ->
                try {
                    file.delete()
                } catch (_: Exception) {
                    // Safe cleanup
                }
            }
            val legacyFile = File(context.applicationContext.filesDir, LEGACY_CUSTOM_AUDIO_FILE)
            if (legacyFile.exists()) {
                legacyFile.delete()
            }
        } catch (_: Exception) {
            // Safe cleanup
        }
    }

    fun serializeTracks(tracks: List<AudioTrackItem>): String {
        val array = JSONArray()
        tracks.filter { !it.isBuiltIn && it.fileName != null }.forEach { track ->
            val obj = JSONObject().apply {
                put(JSON_KEY_ID, track.id)
                put(JSON_KEY_NAME, track.displayName)
                put(JSON_KEY_FILE, track.fileName)
            }
            array.put(obj)
        }
        return array.toString()
    }

    fun deserializeTracks(context: Context, json: String?): List<AudioTrackItem> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(json)
            val dir = tracksDir(context)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString(JSON_KEY_ID).takeIf { it.isNotBlank() } ?: continue
                    val name = obj.optString(JSON_KEY_NAME).takeIf { it.isNotBlank() } ?: continue
                    val fileName = obj.optString(JSON_KEY_FILE).takeIf { it.isNotBlank() } ?: continue
                    val file = File(dir, fileName)
                    if (file.exists() && file.length() > 0L) {
                        add(
                            AudioTrackItem(
                                id = id,
                                displayName = name,
                                isBuiltIn = false,
                                fileName = fileName,
                            ),
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.w("CustomAudioStorage", "Failed to deserialize custom tracks", e)
            emptyList()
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
 * Lightweight offline audio controller backed by built-in raw MP3 tracks
 * ("be su be su", "hai phút hơn") or any saved custom MP3 in internal storage.
 */
class AuraAudioPlayer(context: Context) {
    private val appContext = context.applicationContext
    private var mediaPlayer: MediaPlayer? = null
    private var loadedSourceKey: String? = null

    fun playFromStart(track: AudioTrackItem) {
        try {
            val customFile = if (!track.isBuiltIn) {
                CustomAudioStorage.fileForTrack(appContext, track)
            } else {
                null
            }
            val useCustom = customFile != null && customFile.exists() && customFile.length() > 0L
            val sourceKey = when {
                useCustom -> "custom:${track.id}:${customFile.lastModified()}:${customFile.length()}"
                track.id == AudioTrackItem.TRACK_ID_HAI_PHUT_HON -> AudioTrackItem.TRACK_ID_HAI_PHUT_HON
                else -> AudioTrackItem.TRACK_ID_BE_SU_BE_SU
            }

            if (loadedSourceKey != sourceKey) {
                resetPlayer()
            }

            val player = ensurePlayer(
                useCustom = useCustom,
                customFile = customFile,
                builtInResId = if (track.id == AudioTrackItem.TRACK_ID_HAI_PHUT_HON) {
                    R.raw.hai_phut_hon_bgm
                } else {
                    R.raw.aura_farming_bgm
                },
                sourceKey = sourceKey,
            ) ?: return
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

    private fun ensurePlayer(
        useCustom: Boolean,
        customFile: File?,
        builtInResId: Int,
        sourceKey: String,
    ): MediaPlayer? {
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
            if (useCustom && customFile != null) {
                created.setDataSource(customFile.absolutePath)
            } else {
                appContext.resources.openRawResourceFd(builtInResId).use { afd ->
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
                // Fall back gracefully to default built-in track if custom file is corrupt/unreadable
                resetPlayer()
                ensurePlayer(
                    useCustom = false,
                    customFile = null,
                    builtInResId = R.raw.aura_farming_bgm,
                    sourceKey = AudioTrackItem.TRACK_ID_BE_SU_BE_SU,
                )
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
