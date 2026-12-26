package com.nadinee.santaforgothistransponder.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nadinee.santaforgothistransponder.audio.CockpitSoundEngine
import com.nadinee.santaforgothistransponder.domain.CinematicShot
import com.nadinee.santaforgothistransponder.domain.FlightController
import com.nadinee.santaforgothistransponder.domain.FlightEvent
import com.nadinee.santaforgothistransponder.domain.FlightScreen
import com.nadinee.santaforgothistransponder.domain.FlightStage
import com.nadinee.santaforgothistransponder.domain.FlightState
import com.nadinee.santaforgothistransponder.domain.REELS_DURATION_SEC
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FlightViewModel(
    private val controller: FlightController = FlightController(),
    private val soundEngine: CockpitSoundEngine = CockpitSoundEngine()
) : ViewModel() {

    private val _state = MutableStateFlow(controller.initialState())
    val state: StateFlow<FlightState> = _state.asStateFlow()

    private var tickCount = 0

    init {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                tickCount += 1
                var beatSecondToPlay: Int? = null
                var soundEnabledForBeat = false
                _state.update { current ->
                    val ticked = controller.advanceTick(current, tickCount)
                    if (ticked.reelsActive && !ticked.isPaused) {
                        val nextSec = ticked.reelsSecond + 1
                        if (nextSec > REELS_DURATION_SEC) {
                            ticked.copy(reelsActive = false, reelsSecond = REELS_DURATION_SEC)
                        } else {
                            beatSecondToPlay = nextSec
                            soundEnabledForBeat = ticked.isSoundEnabled
                            controller.applyReelsSecond(ticked, nextSec)
                        }
                    } else {
                        ticked
                    }
                }
                beatSecondToPlay?.let { sec -> playBeatAudio(sec, soundEnabledForBeat) }
                syncEngineIntensity(_state.value)
            }
        }
    }

    fun onEvent(event: FlightEvent) {
        val prevSound = _state.value.isSoundEnabled
        _state.update { controller.reduce(it, event) }
        val updated = _state.value
        val soundEnabled = updated.isSoundEnabled

        syncEngineIntensity(updated)

        when (event) {
            FlightEvent.StartFlight -> {
                soundEngine.playClick(soundEnabled)
                scheduleUnknownDetection()
            }
            FlightEvent.ToggleReelsDemo -> {
                if (updated.reelsActive) soundEngine.playClick(soundEnabled)
            }
            is FlightEvent.SeekReels -> playBeatAudio(event.second, soundEnabled)
            FlightEvent.TriggerPirouette -> {
                soundEngine.playFlybyWhoosh(soundEnabled)
                soundEngine.playSantaChime(soundEnabled)
            }
            FlightEvent.CycleCamera -> when (updated.shot) {
                CinematicShot.CLOSE_PASS -> {
                    soundEngine.playTcasAlert(soundEnabled)
                    soundEngine.playFlybyWhoosh(soundEnabled)
                }
                CinematicShot.PIROUETTE -> soundEngine.playFlybyWhoosh(soundEnabled)
                else -> soundEngine.playClick(soundEnabled)
            }
            FlightEvent.IdentifyTarget -> soundEngine.playIdentifyFail(soundEnabled)
            FlightEvent.ConfirmSanta -> {
                soundEngine.playFlybyWhoosh(soundEnabled)
                soundEngine.playCompleted(soundEnabled)
            }
            FlightEvent.CompleteFlight -> soundEngine.playCompleted(soundEnabled)
            FlightEvent.TapSanta -> {
                soundEngine.playSantaChime(soundEnabled)
                soundEngine.playFlybyWhoosh(soundEnabled)
            }
            FlightEvent.TapReindeer -> {
                soundEngine.playFlybyWhoosh(soundEnabled)
                soundEngine.playSantaChime(soundEnabled)
            }
            FlightEvent.BankRight -> soundEngine.playFlybyWhoosh(soundEnabled)
            FlightEvent.WaveBack, FlightEvent.TrackTarget -> soundEngine.playSantaChime(soundEnabled)
            FlightEvent.ToggleSound -> {
                if (!prevSound) soundEngine.playClick(true)
            }
            else -> soundEngine.playClick(soundEnabled)
        }
    }

    fun advanceRadarIdentify() {
        val step = _state.value.radarIdentifyStep
        when (step) {
            0 -> onEvent(FlightEvent.IdentifyTarget)
            1 -> onEvent(FlightEvent.ConfirmSanta)
            else -> onEvent(FlightEvent.Navigate(FlightScreen.ENCOUNTER))
        }
    }

    private fun playBeatAudio(sec: Int, soundEnabled: Boolean) {
        if (!soundEnabled) return
        when (sec) {
            5 -> soundEngine.playRadarAlert(true)
            12 -> soundEngine.playSantaChime(true)
            17 -> soundEngine.playFlybyWhoosh(true)
            22 -> {
                soundEngine.playTcasAlert(true)
                soundEngine.playFlybyWhoosh(true)
            }
            28 -> soundEngine.playIdentifyFail(true)
            31 -> soundEngine.playSantaChime(true)
            34 -> {
                soundEngine.playFlybyWhoosh(true)
                soundEngine.playSantaChime(true)
            }
            38 -> soundEngine.playCompleted(true)
        }
    }

    private fun syncEngineIntensity(s: FlightState) {
        if (!s.isSoundEnabled || s.isPaused) {
            soundEngine.setEngineIntensity(0f)
            return
        }
        val level = when (s.shot) {
            CinematicShot.PIROUETTE, CinematicShot.CLOSE_PASS -> 1.65f
            CinematicShot.CLIMB_AWAY -> 1.4f
            CinematicShot.THUMBS_UP, CinematicShot.PARALLEL -> 1.15f
            else -> 0.95f
        }
        soundEngine.setEngineIntensity(level)
    }

    private fun scheduleUnknownDetection() {
        viewModelScope.launch {
            delay(3200L)
            if (_state.value.stage == FlightStage.TAKEOFF && !_state.value.isPaused && !_state.value.reelsActive) {
                _state.update {
                    it.copy(
                        stage = FlightStage.UNKNOWN_DETECTED,
                        shot = CinematicShot.DISTANT,
                        hudPhase = "UNKNOWN OBJECT DETECTED",
                        atcMessage = "UNKNOWN OBJECT DETECTED · BRG 042° · NO XPDR",
                        targetDistanceNm = 2.8f
                    )
                }
                soundEngine.playRadarAlert(_state.value.isSoundEnabled)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}
