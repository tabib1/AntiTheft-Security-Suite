package com.example.funprime_antitheftapplication_tabiburrehman.audio


import android.content.Context
import android.media.AudioManager
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.funprime_antitheftapplication_tabiburrehman.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject


import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator

/**
 * Singleton Manages audio playback and haptic feedback (Vibration).
 * * Note: Configured with [C.USAGE_ALARM] to bypass system Silent Mode.
 * Audio Focus is manually managed (disabled) to ensure the alarm plays
 * concurrently with other media if necessary.
 */

class AlarmPlayer @Inject constructor(private val context: Context) {

    private var player: ExoPlayer? = null
    private val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying = _isPlaying.asStateFlow()

    fun startAlarm() {
        if (_isPlaying.value) return

        val attributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_ALARM)
            .setContentType(C.AUDIO_CONTENT_TYPE_SONIFICATION)
            .build()

        player = ExoPlayer.Builder(context).build().apply {
            // handleAudioFocus = false is critical for USAGE_ALARM to prevent crashes
            setAudioAttributes(attributes, false)
            setMediaItem(MediaItem.fromUri("android.resource://${context.packageName}/${R.raw.siren}"))
            repeatMode = Player.REPEAT_MODE_ONE
            prepare()
            play()
        }

        // Vibrate
        startVibration()
        _isPlaying.value = true
    }

    private fun startVibration() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = VibrationEffect.createWaveform(longArrayOf(0, 500, 500), 0)
            vibrator.vibrate(effect)
        } else {
            vibrator.vibrate(longArrayOf(0, 500, 500), 0)
        }
    }

    fun stopAlarm() {
        player?.stop()
        player?.release()
        player = null
        vibrator.cancel()
        _isPlaying.value = false
    }
}