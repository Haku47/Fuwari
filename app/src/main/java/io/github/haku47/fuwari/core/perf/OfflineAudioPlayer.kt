package io.github.haku47.fuwari.core.perf

import android.content.Context
import android.media.MediaPlayer
import java.io.File

/**
 * Optional Offline Native Audio Pack Player (v1.4.5).
 * Checks local offline audio pack directory (`filesDir/audio_packs/<key>.ogg` or `.mp3`)
 * before gracefully falling back to Android Text-to-Speech.
 * 100% offline — zero INTERNET permission and zero APK bloat.
 */
class OfflineAudioPlayer(
    private val context: Context,
    private val ttsFallback: JapaneseTtsManager
) {
    private var activePlayer: MediaPlayer? = null

    fun audioPacksDir(): File = File(context.filesDir, "audio_packs")

    fun hasInstalledAudioPack(): Boolean {
        val dir = audioPacksDir()
        return dir.exists() && (dir.listFiles()?.any { it.extension in setOf("ogg", "mp3", "m4a") } == true)
    }

    fun playOrSpeak(
        audioKey: String?,
        fallbackText: String,
        slow: Boolean = false
    ) {
        val localFile = audioKey?.let { findLocalAudioFile(it) }
        if (localFile != null) {
            playLocalFile(localFile)
        } else if (fallbackText.isNotBlank()) {
            ttsFallback.speak(fallbackText, slow = slow)
        }
    }

    private fun findLocalAudioFile(key: String): File? {
        val safeKey = key.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "")
        if (safeKey.isEmpty()) return null
        val dir = audioPacksDir()
        if (!dir.exists()) return null
        for (ext in listOf("ogg", "mp3", "m4a")) {
            val f = File(dir, "$safeKey.$ext")
            if (f.exists() && f.length() > 0L) return f
        }
        return null
    }

    private fun playLocalFile(file: File) {
        stop()
        runCatching {
            val mp = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                setOnCompletionListener {
                    it.release()
                    if (activePlayer === it) activePlayer = null
                }
                prepare()
                start()
            }
            activePlayer = mp
        }
    }

    fun stop() {
        runCatching {
            activePlayer?.stop()
            activePlayer?.release()
        }
        activePlayer = null
    }
}
