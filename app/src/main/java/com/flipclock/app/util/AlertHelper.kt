package com.flipclock.app.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.ToneGenerator
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.flipclock.app.model.AlarmSound
import com.flipclock.app.model.AmbientSound
import com.flipclock.app.model.FlipSound
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object AlertHelper {
    private const val SAMPLE_RATE = 44100
    private val scope = CoroutineScope(Dispatchers.Default)

    @Volatile
    private var lastFlipSoundMs = 0L

    private fun buildFlipPcm(sound: FlipSound): ShortArray {
        val durationSec = when (sound) {
            FlipSound.SOFT_TAP -> 0.024
            FlipSound.WOODEN_TICK -> 0.028
            FlipSound.PAPER_BRUSH -> 0.038
            FlipSound.CLASSIC_LEAF -> 0.030
        }
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        var seed = 9876543
        var bandPrev = 0.0
        var lowPrev = 0.0

        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            seed = (seed * 1103515245 + 12345) and 0x7fffffff
            val white = (seed / 1073741824.0) - 1.0

            lowPrev = lowPrev * 0.72 + white * 0.28
            val hp = white - lowPrev
            bandPrev = bandPrev * 0.55 + hp * 0.45

            val mixed = when (sound) {
                FlipSound.SOFT_TAP -> {
                    val feltThud = sin(2.0 * PI * 240.0 * t) * exp(-t * 210.0)
                    val cushionTap = sin(2.0 * PI * 680.0 * t) * exp(-t * 320.0)
                    val warmNoise = lowPrev * exp(-t * 260.0)
                    val attack = (i / 22.0).coerceAtMost(1.0)
                    (feltThud * 0.56 + cushionTap * 0.20 + warmNoise * 0.16) * attack * 0.42
                }
                FlipSound.WOODEN_TICK -> {
                    val woodBody = sin(2.0 * PI * 540.0 * t) * exp(-t * 195.0)
                    val woodHarmonic = sin(2.0 * PI * 1080.0 * t) * exp(-t * 290.0)
                    val woodEdge = sin(2.0 * PI * 1620.0 * t) * exp(-t * 380.0)
                    val crispTransient = bandPrev * exp(-t * 280.0)
                    val attack = (i / 16.0).coerceAtMost(1.0)
                    (woodBody * 0.50 + woodHarmonic * 0.24 + woodEdge * 0.08 + crispTransient * 0.14) * attack * 0.44
                }
                FlipSound.PAPER_BRUSH -> {
                    val bell = sin(PI * (t / durationSec).coerceAtMost(1.0))
                    val breath = sin(2.0 * PI * 880.0 * t) * exp(-t * 130.0)
                    val fiber = sin(2.0 * PI * 1420.0 * t) * exp(-t * 180.0)
                    (bandPrev * 0.62 * bell + breath * 0.16 + fiber * 0.08) * 0.40
                }
                FlipSound.CLASSIC_LEAF -> {
                    val casingBody = sin(2.0 * PI * 310.0 * t) * exp(-t * 175.0)
                    val cardSlap = sin(2.0 * PI * 1180.0 * t) * exp(-t * 280.0)
                    val edgeClick = sin(2.0 * PI * 2550.0 * t) * exp(-t * 460.0)
                    val impulseNoise = bandPrev * exp(-t * 240.0)
                    val attack = (i / 18.0).coerceAtMost(1.0)
                    (casingBody * 0.42 + cardSlap * 0.30 + edgeClick * 0.18 + impulseNoise * 0.48) * attack * 0.48
                }
            }
            samples[i] = (mixed.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return samples
    }

    private val flipPcmCache: Map<FlipSound, ShortArray> by lazy {
        FlipSound.entries.associateWith { buildFlipPcm(it) }
    }

    private data class SoftNote(
        val start: Double,
        val dur: Double,
        val freq: Double,
        val amplitude: Double = 0.40,
        val attackSec: Double = 0.016,
        val decayRate: Double = 6.5,
        val harmonicRatio: Double = 2.0,
        val harmonicWeight: Double = 0.16
    )

    private fun buildSoftAlarmPcm(notes: List<SoftNote>, totalSec: Double): ShortArray {
        val count = (SAMPLE_RATE * totalSec).toInt()
        val buffer = DoubleArray(count)

        for (note in notes) {
            val startIdx = (note.start * SAMPLE_RATE).toInt()
            val len = (note.dur * SAMPLE_RATE).toInt()
            for (j in 0 until len) {
                val idx = startIdx + j
                if (idx >= count) break
                val t = j.toDouble() / SAMPLE_RATE
                val attack = (t / note.attackSec).coerceAtMost(1.0)
                val decay = exp(-t * note.decayRate)
                val harmonic = if (note.harmonicWeight > 0.0) {
                    sin(2.0 * PI * note.freq * note.harmonicRatio * t) * note.harmonicWeight
                } else {
                    0.0
                }
                val tone = sin(2.0 * PI * note.freq * t) * 0.78 + harmonic
                buffer[idx] += tone * attack * decay * note.amplitude
            }
        }

        return ShortArray(count) { i ->
            (buffer[i].coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private val alarmPcmCache: Map<AlarmSound, ShortArray> by lazy {
        mapOf(
            AlarmSound.CLASSIC_CHIME to buildSoftAlarmPcm(
                notes = listOf(
                    SoftNote(0.00, 0.28, 587.33), // D5
                    SoftNote(0.18, 0.30, 739.99), // F#5
                    SoftNote(0.36, 0.44, 880.00), // A5
                    SoftNote(0.76, 0.28, 587.33), // D5
                    SoftNote(0.94, 0.30, 739.99), // F#5
                    SoftNote(1.12, 0.50, 880.00)  // A5
                ),
                totalSec = 1.66
            ),
            AlarmSound.SOFT_BELL to buildSoftAlarmPcm(
                notes = listOf(
                    SoftNote(0.00, 0.62, 523.25, amplitude = 0.38, attackSec = 0.018, decayRate = 4.6, harmonicRatio = 1.5, harmonicWeight = 0.18),
                    SoftNote(0.72, 0.85, 523.25, amplitude = 0.36, attackSec = 0.018, decayRate = 3.8, harmonicRatio = 1.5, harmonicWeight = 0.18)
                ),
                totalSec = 1.62
            ),
            AlarmSound.WARM_HARP to buildSoftAlarmPcm(
                notes = listOf(
                    SoftNote(0.00, 0.52, 523.25, amplitude = 0.34, attackSec = 0.016, decayRate = 5.0, harmonicRatio = 2.0, harmonicWeight = 0.14),
                    SoftNote(0.14, 0.56, 659.25, amplitude = 0.34, attackSec = 0.016, decayRate = 4.8, harmonicRatio = 2.0, harmonicWeight = 0.14),
                    SoftNote(0.28, 0.62, 783.99, amplitude = 0.35, attackSec = 0.016, decayRate = 4.5, harmonicRatio = 2.0, harmonicWeight = 0.14),
                    SoftNote(0.42, 0.78, 987.77, amplitude = 0.32, attackSec = 0.018, decayRate = 3.8, harmonicRatio = 2.0, harmonicWeight = 0.10)
                ),
                totalSec = 1.25
            ),
            AlarmSound.MUSIC_BOX to buildSoftAlarmPcm(
                notes = listOf(
                    SoftNote(0.00, 0.42, 783.99, amplitude = 0.34, attackSec = 0.014, decayRate = 5.8, harmonicRatio = 2.0, harmonicWeight = 0.16),
                    SoftNote(0.20, 0.42, 659.25, amplitude = 0.34, attackSec = 0.014, decayRate = 5.8, harmonicRatio = 2.0, harmonicWeight = 0.16),
                    SoftNote(0.40, 0.44, 587.33, amplitude = 0.34, attackSec = 0.014, decayRate = 5.5, harmonicRatio = 2.0, harmonicWeight = 0.16),
                    SoftNote(0.62, 0.72, 523.25, amplitude = 0.36, attackSec = 0.016, decayRate = 4.0, harmonicRatio = 2.0, harmonicWeight = 0.14)
                ),
                totalSec = 1.38
            ),
            AlarmSound.CALM_GONG to buildSoftAlarmPcm(
                notes = listOf(
                    SoftNote(0.00, 1.55, 392.00, amplitude = 0.40, attackSec = 0.024, decayRate = 2.5, harmonicRatio = 1.5, harmonicWeight = 0.24),
                    SoftNote(0.00, 1.10, 783.99, amplitude = 0.12, attackSec = 0.030, decayRate = 3.2, harmonicRatio = 1.0, harmonicWeight = 0.0)
                ),
                totalSec = 1.60
            )
        )
    }

    private val hourlyChimePcm: ShortArray by lazy {
        buildSoftAlarmPcm(
            notes = listOf(
                SoftNote(
                    start = 0.0,
                    dur = 1.15,
                    freq = 523.25,
                    amplitude = 0.28,
                    attackSec = 0.022,
                    decayRate = 3.2,
                    harmonicRatio = 1.5,
                    harmonicWeight = 0.14
                )
            ),
            totalSec = 1.20
        )
    }

    private fun applyLoopCrossfade(raw: DoubleArray, crossSec: Double): ShortArray {
        val count = raw.size
        val cross = (SAMPLE_RATE * crossSec).toInt()
        return ShortArray(count) { i ->
            val v = if (i < cross) {
                val k = i.toDouble() / cross
                val tailIdx = count - cross + i
                raw[i] * k + raw[tailIdx] * (1.0 - k)
            } else {
                raw[i]
            }
            (v.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private val ambientPcmCache: Map<AmbientSound, ShortArray> by lazy {
        mapOf(
            AmbientSound.SOFT_RAIN to run {
                val durationSec = 4.0
                val count = (SAMPLE_RATE * durationSec).toInt()
                val raw = DoubleArray(count)
                var seed = 1357911
                var brown = 0.0
                var soft = 0.0
                for (i in 0 until count) {
                    seed = (seed * 1103515245 + 12345) and 0x7fffffff
                    val white = (seed / 1073741824.0) - 1.0
                    brown = (brown + white * 0.045) / 1.015
                    soft = soft * 0.88 + brown * 0.12
                    val shimmer = white * 0.015
                    val t = i.toDouble() / SAMPLE_RATE
                    val wave = 0.82 + 0.18 * sin(2.0 * PI * (t / durationSec))
                    raw[i] = ((soft * 2.2 + shimmer) * wave).coerceIn(-0.9, 0.9) * 0.18
                }
                applyLoopCrossfade(raw, 0.18)
            },
            AmbientSound.FIREPLACE to run {
                val durationSec = 5.0
                val count = (SAMPLE_RATE * durationSec).toInt()
                val raw = DoubleArray(count)
                var seed = 2468135
                var rumble = 0.0
                var warm = 0.0
                var crackleEnv = 0.0
                var crackleFreq = 420.0
                var cracklePhase = 0.0
                for (i in 0 until count) {
                    seed = (seed * 1103515245 + 12345) and 0x7fffffff
                    val white = (seed / 1073741824.0) - 1.0
                    val r = ((seed ushr 8) and 0xffff) / 65535.0
                    rumble = (rumble + white * 0.032) / 1.012
                    warm = warm * 0.92 + rumble * 0.08
                    if (crackleEnv < 0.01 && r > 0.99935) {
                        crackleEnv = 0.22 + ((seed ushr 4) and 0xff) / 1100.0
                        crackleFreq = 280.0 + ((seed ushr 12) and 0x1ff)
                        cracklePhase = 0.0
                    }
                    crackleEnv *= 0.9965
                    cracklePhase += (2.0 * PI * crackleFreq) / SAMPLE_RATE
                    val crackle = sin(cracklePhase) * crackleEnv * (0.65 + white * 0.25)
                    val t = i.toDouble() / SAMPLE_RATE
                    val wave = 0.85 + 0.15 * sin(2.0 * PI * (t / durationSec))
                    raw[i] = ((warm * 2.5 + crackle * 0.55) * wave).coerceIn(-0.9, 0.9) * 0.18
                }
                applyLoopCrossfade(raw, 0.20)
            },
            AmbientSound.NIGHT_CRICKETS to run {
                val durationSec = 5.0
                val count = (SAMPLE_RATE * durationSec).toInt()
                val raw = DoubleArray(count)
                var seed = 8642097
                var nightAir = 0.0
                val chirpStarts = doubleArrayOf(0.35, 1.35, 2.55, 3.65)
                for (i in 0 until count) {
                    seed = (seed * 1103515245 + 12345) and 0x7fffffff
                    val white = (seed / 1073741824.0) - 1.0
                    nightAir = nightAir * 0.96 + white * 0.04
                    val t = i.toDouble() / SAMPLE_RATE
                    var cricket = 0.0
                    for (c in chirpStarts.indices) {
                        val dt = t - chirpStarts[c]
                        if (dt >= 0.0 && dt < 0.34) {
                            val pulse = sin(PI * (dt / 0.11)).coerceAtLeast(0.0)
                            val env = sin(PI * (dt / 0.34))
                            val freq = if (c % 2 == 0) 3020.0 else 3180.0
                            cricket += sin(2.0 * PI * freq * t) * pulse * env * 0.075
                        }
                    }
                    val airWave = 0.80 + 0.20 * sin(2.0 * PI * (t / durationSec))
                    raw[i] = (nightAir * 0.95 * airWave + cricket).coerceIn(-0.9, 0.9) * 0.18
                }
                applyLoopCrossfade(raw, 0.20)
            }
        )
    }

    @Volatile
    private var ambientTrack: AudioTrack? = null
    @Volatile
    private var currentAmbientSound: AmbientSound? = null
    @Volatile
    private var isAmbientContinuous: Boolean = false
    private var ambientPreviewJob: Job? = null
    private val ambientLock = Any()

    private fun startAmbientLoop(sound: AmbientSound) {
        synchronized(ambientLock) {
            if (ambientTrack != null && currentAmbientSound == sound) return
            ambientTrack?.let { prev ->
                ambientTrack = null
                currentAmbientSound = null
                runCatching { prev.stop() }
                runCatching { prev.release() }
            }
            runCatching {
                val samples = ambientPcmCache[sound] ?: ambientPcmCache.getValue(AmbientSound.SOFT_RAIN)
                val byteSize = samples.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(byteSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.setLoopPoints(0, samples.size, -1)
                track.play()
                ambientTrack = track
                currentAmbientSound = sound
            }
        }
    }

    private fun stopAmbientLoop() {
        synchronized(ambientLock) {
            val track = ambientTrack ?: return
            ambientTrack = null
            currentAmbientSound = null
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }

    fun startAmbientFocusSound(sound: AmbientSound = AmbientSound.SOFT_RAIN) {
        isAmbientContinuous = true
        ambientPreviewJob?.cancel()
        ambientPreviewJob = null
        startAmbientLoop(sound)
    }

    fun stopAmbientFocusSound() {
        isAmbientContinuous = false
        ambientPreviewJob?.cancel()
        ambientPreviewJob = null
        stopAmbientLoop()
    }

    fun previewAmbientSound(sound: AmbientSound = AmbientSound.SOFT_RAIN) {
        ambientPreviewJob?.cancel()
        ambientPreviewJob = scope.launch {
            startAmbientLoop(sound)
            if (!isAmbientContinuous) {
                delay(2400L)
                if (!isAmbientContinuous) {
                    stopAmbientLoop()
                }
            }
        }
    }

    fun playHourlyChime() {
        scope.launch {
            playPcm(hourlyChimePcm, AudioAttributes.USAGE_NOTIFICATION_EVENT)
        }
    }

    fun playFlipSound(sound: FlipSound = FlipSound.CLASSIC_LEAF) {
        val now = SystemClock.elapsedRealtime()
        if (now - lastFlipSoundMs < 95L) return
        lastFlipSoundMs = now

        scope.launch {
            val pcm = flipPcmCache[sound] ?: flipPcmCache.getValue(FlipSound.CLASSIC_LEAF)
            playPcm(pcm, AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
        }
    }

    fun previewFlipSound(sound: FlipSound = FlipSound.CLASSIC_LEAF) {
        scope.launch {
            val pcm = flipPcmCache[sound] ?: flipPcmCache.getValue(FlipSound.CLASSIC_LEAF)
            playPcm(pcm, AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
        }
    }

    fun previewAlarmSound(sound: AlarmSound = AlarmSound.CLASSIC_CHIME) {
        playGentleAlarm(sound)
    }

    fun triggerCompletionAlert(
        context: Context,
        playSound: Boolean,
        vibrate: Boolean,
        alarmSound: AlarmSound = AlarmSound.CLASSIC_CHIME
    ) {
        if (vibrate) {
            vibrateDevice(context)
        }
        if (playSound) {
            playGentleAlarm(alarmSound)
        }
    }

    private fun playGentleAlarm(sound: AlarmSound = AlarmSound.CLASSIC_CHIME) {
        scope.launch {
            val pcm = alarmPcmCache[sound] ?: alarmPcmCache.getValue(AlarmSound.CLASSIC_CHIME)
            val played = playPcm(pcm, AudioAttributes.USAGE_ALARM)
            if (!played) {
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

    private fun playPcm(samples: ShortArray, usage: Int): Boolean {
        return runCatching {
            val byteSize = samples.size * 2
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(usage)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(byteSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            try {
                track.write(samples, 0, samples.size)
                track.play()
                val durationMs = (samples.size * 1000L) / SAMPLE_RATE + 50L
                Thread.sleep(durationMs)
            } finally {
                runCatching { track.stop() }
                track.release()
            }
            true
        }.getOrDefault(false)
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
}
