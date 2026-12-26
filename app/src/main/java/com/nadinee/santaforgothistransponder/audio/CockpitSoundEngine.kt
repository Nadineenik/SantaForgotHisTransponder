package com.nadinee.santaforgothistransponder.audio

import android.media.AudioManager
import android.media.ToneGenerator

class CockpitSoundEngine {
    private val toneGenerator: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_SYSTEM, 45)
    } catch (_: Throwable) {
        null
    }

    fun playClick(enabled: Boolean) {
        if (!enabled) return
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 70)
    }

    fun playRadarAlert(enabled: Boolean) {
        if (!enabled) return
        toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 180)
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
        toneGenerator?.startTone(ToneGenerator.TONE_CDMA_CONFIRM, 260)
    }

    fun release() {
        toneGenerator?.release()
    }
}
