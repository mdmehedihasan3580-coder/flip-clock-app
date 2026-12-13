package com.flipclock.app.util

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object AlertHelper {
    fun triggerCompletionAlert(
        context: Context,
        playSound: Boolean,
        vibrate: Boolean
    ) {
        if (vibrate) {
            vibrateDevice(context)
        }
        if (playSound) {
            playChime()
        }
    }

    private fun vibrateDevice(context: Context) {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }

            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val timings = longArrayOf(0, 220, 120, 220, 120, 360)
                    val amplitudes = intArrayOf(0, 200, 0, 200, 0, 255)
                    vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(longArrayOf(0, 220, 120, 220, 120, 360), -1)
                }
            }
        }
    }

    private fun playChime() {
        CoroutineScope(Dispatchers.Default).launch {
            runCatching {
                val generator = ToneGenerator(AudioManager.STREAM_ALARM, 85)
                try {
                    generator.startTone(ToneGenerator.TONE_PROP_BEEP2, 260)
                    delay(350)
                    generator.startTone(ToneGenerator.TONE_PROP_BEEP2, 320)
                    delay(400)
                } finally {
                    generator.release()
                }
            }
        }
    }
}
