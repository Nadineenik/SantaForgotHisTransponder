package com.nadinee.santaforgothistransponder.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nadinee.santaforgothistransponder.audio.CockpitSoundEngine
import com.nadinee.santaforgothistransponder.domain.FlightController
import com.nadinee.santaforgothistransponder.domain.FlightEvent
import com.nadinee.santaforgothistransponder.domain.FlightScreen
import com.nadinee.santaforgothistransponder.domain.FlightStage
import com.nadinee.santaforgothistransponder.domain.FlightState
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
                _state.update { current -> controller.advanceTick(current, tickCount) }
            }
        }
    }

    fun onEvent(event: FlightEvent) {
        val current = _state.value
        val soundEnabled = current.isSoundEnabled
        _state.update { controller.reduce(it, event) }

        when (event) {
            FlightEvent.StartFlight -> {
                soundEngine.playClick(soundEnabled)
                scheduleUnknownDetection()
            }
            FlightEvent.IdentifyTarget -> soundEngine.playIdentifyFail(soundEnabled)
            FlightEvent.ConfirmSanta, FlightEvent.CompleteFlight -> soundEngine.playCompleted(soundEnabled)
            FlightEvent.TapSanta, FlightEvent.TapReindeer, FlightEvent.WaveBack, FlightEvent.TrackTarget ->
                soundEngine.playSantaChime(soundEnabled)
            FlightEvent.ToggleSound -> {
                if (!soundEnabled) soundEngine.playClick(true)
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

    private fun scheduleUnknownDetection() {
        viewModelScope.launch {
            delay(3200L)
            if (_state.value.stage == FlightStage.TAKEOFF && !_state.value.isPaused) {
                _state.update {
                    it.copy(
                        stage = FlightStage.UNKNOWN_DETECTED,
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
