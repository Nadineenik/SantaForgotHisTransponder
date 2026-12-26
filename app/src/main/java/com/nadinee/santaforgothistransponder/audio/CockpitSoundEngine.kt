package com.nadinee.santaforgothistransponder.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.ToneGenerator
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Real-time PCM aircraft cockpit soundscape (propeller rumble + wind airflow + Doppler whoosh)
 * combined with crisp avionics alert tones. Zero external audio assets required.
 */
class CockpitSoundEngine {
    private val sampleRate = 22050
    private val running = AtomicBoolean(false)
    private val engineIntensity = AtomicReference(0f)
    private var engineThread: Thread? = null
    private var engineTrack: AudioTrack? = null

    private val toneGenerator: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_SYSTEM, 55)
    } catch (_: Throwable) {
        null
    }

    fun setEngineIntensity(intensity: Float) {
        engineIntensity.set(intensity.coerceIn(0f, 1.8f))
        if (intensity > 0f && !running.get()) {
            startEngineLoop()
        }
    }

    private fun startEngineLoop() {
        if (running.getAndSet(true)) return
        engineThread = thread(start = true, isDaemon = true, name = "cockpit-engine-audio") {
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(minBuf, 4096))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                engineTrack = track
                track.play()

                val buffer = ShortArray(1024)
                var phaseA = 0.0
                var phaseB = 0.0
                var lfoPhase = 0.0
                var noiseState = 0.0
                var smoothedGain = 0f

                while (running.get()) {
                    val target = engineIntensity.get()
                    val baseFreq = 54.0 + ((target - 1f).coerceAtLeast(0f) * 14.0)
                    for (i in buffer.indices) {
                        smoothedGain += (target - smoothedGain) * 0.002f
                        phaseA += 2.0 * PI * baseFreq / sampleRate
                        phaseB += 2.0 * PI * (baseFreq * 2.02) / sampleRate
                        lfoPhase += 2.0 * PI * 6.2 / sampleRate

                        val white = Random.nextDouble(-1.0, 1.0)
                        noiseState = (noiseState + 0.05 * white) / 1.05

                        val prop = (sin(phaseA) * 0.55 + sin(phaseB) * 0.25) * (0.78 + 0.22 * sin(lfoPhase))
                        val wind = noiseState * 1.15
                        val sample = (prop * 0.14 + wind * 0.12) * smoothedGain
                        buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                    }
                    track.write(buffer, 0, buffer.size)
                }
            } catch (_: Throwable) {
                // Ignore audio hardware restrictions
            } finally {
                try {
                    engineTrack?.stop()
                    engineTrack?.release()
                } catch (_: Throwable) {
                }
                engineTrack = null
                running.set(false)
            }
        }
    }

    /** Doppler flyby whoosh burst for pirouettes, wingtip pass, and climb-away */
    fun playFlybyWhoosh(enabled: Boolean) {
        if (!enabled) return
        thread(start = true, isDaemon = true, name = "cockpit-whoosh") {
            try {
                val durSamples = (sampleRate * 1.25).toInt()
                val pcm = ShortArray(durSamples)
                var lp = 0.0
                for (i in 0 until durSamples) {
                    val t = i.toFloat() / durSamples
                    val env = sin(t * PI).toFloat()
                    val cutoff = 0.05 + 0.45 * env
                    val white = Random.nextDouble(-1.0, 1.0)
                    lp += cutoff * (white - lp)
                    pcm[i] = (lp * env * 0.42 * Short.MAX_VALUE).toInt().toShort()
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                Thread.sleep(1350L)
                track.stop()
                track.release()
            } catch (_: Throwable) {
            }
        }
    }

    fun playClick(enabled: Boolean) {
        if (!enabled) return
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 70)
    }

    fun playRadarAlert(enabled: Boolean) {
        if (!enabled) return
        toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 180)
    }

    fun playTcasAlert(enabled: Boolean) {
        if (!enabled) return
        toneGenerator?.startTone(ToneGenerator.TONE_SUP_PIP, 240)
    }

    fun playIdentifyFail(enabled: Boolean) {
        if (!enabled) return
        toneGenerator?.startTone(ToneGenerator.TONE_SUP_ERROR, 220)
    }

    fun playSantaChime(enabled: Boolean) {
        if (!enabled) return
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 180)
    }

    fun playCompleted(enabled: Boolean) {
        if (!enabled) return
        toneGenerator?.startTone(ToneGenerator.TONE_CDMA_CONFIRM, 280)
    }

    fun release() {
        running.set(false)
        engineIntensity.set(0f)
        toneGenerator?.release()
    }
}
