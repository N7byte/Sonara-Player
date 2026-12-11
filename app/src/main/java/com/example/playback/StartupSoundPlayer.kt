package com.example.playback

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import com.example.R

class StartupSoundPlayer(private val context: Context) {

    private var hasPlayed = false

    fun playOnceRespectingSilentMode() {
        if (hasPlayed) return
        hasPlayed = true

        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val isNormalRinger = audioManager.ringerMode == AudioManager.RINGER_MODE_NORMAL
        val mediaVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        if (!isNormalRinger || mediaVolume <= 0) {
            return
        }

        runCatching {
            val afd = context.resources.openRawResourceFd(R.raw.start_chime) ?: return
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setVolume(0.90f, 0.90f)
                setOnCompletionListener { it.release() }
                setOnErrorListener { mp, _, _ ->
                    mp.release()
                    true
                }
                prepare()
                start()
            }
            // Player releases itself via OnCompletionListener
            player.hashCode()
        }
    }
}
