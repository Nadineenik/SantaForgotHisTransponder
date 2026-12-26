package com.nadinee.santaforgothistransponder.domain

import com.nadinee.santaforgothistransponder.data.FlightRepository
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

class FlightController(
    private val repository: FlightRepository = FlightRepository()
) {
    fun initialState(): FlightState = FlightState(
        contacts = repository.getInitialTraffic()
    )

    fun reduce(state: FlightState, event: FlightEvent): FlightState = when (event) {
        is FlightEvent.Navigate -> state.copy(currentScreen = event.screen)

        FlightEvent.StartFlight -> state.copy(
            stage = FlightStage.TAKEOFF,
            hudPhase = "FLIGHT STARTED",
            atcMessage = "UNKNOWN OBJECT DETECTED ON RADAR",
            xpdrStatus = "NO SIGNAL",
            isSantaIdentified = false,
            encounterCleared = false,
            radarIdentifyStep = 0,
            targetDistanceNm = 4.2f,
            elapsedSeconds = 0,
            isPaused = false
        )

        FlightEvent.TogglePause -> state.copy(isPaused = !state.isPaused)

        FlightEvent.ToggleLights -> {
            val nextNight = !state.isNightMode
            state.copy(
                isNightMode = nextNight,
                hudPhase = if (nextNight) "NIGHT FLIGHT ACTIVE" else "VISUAL CONTACT ESTABLISHED",
                atcMessage = if (nextNight) {
                    "STARRY SKY · SLEIGH LIGHTS ILLUMINATED"
                } else {
                    "DAYLIGHT CRUISE · SANTA IN SIGHT"
                }
            )
        }

        FlightEvent.ToggleSound -> state.copy(isSoundEnabled = !state.isSoundEnabled)

        FlightEvent.CycleCamera -> {
            val entries = CameraMode.entries
            val next = entries[(state.cameraMode.ordinal + 1) % entries.size]
            val (phase, msg, dist) = when (next) {
                CameraMode.COCKPIT -> Triple(
                    if (state.isNightMode) "NIGHT FLIGHT ACTIVE" else "VISUAL CONTACT ESTABLISHED",
                    state.atcMessage,
                    0.8f
                )
                CameraMode.WINGTIP -> Triple("VISUAL CONTACT ESTABLISHED", "WINGTIP CAM ACTIVE", 0.5f)
                CameraMode.CLOSE_ENCOUNTER -> Triple(
                    "CLOSE ENCOUNTER · TRAFFIC",
                    "WARNING: SLEIGH WITHIN 0.2 NM!",
                    0.12f
                )
            }
            state.copy(
                cameraMode = next,
                hudPhase = phase,
                atcMessage = msg,
                targetDistanceNm = dist
            )
        }

        FlightEvent.TrackTarget -> state.copy(
            stage = FlightStage.VISUAL_CONTACT,
            hudPhase = "VISUAL CONTACT ESTABLISHED",
            atcMessage = "TRACKING TARGET AT 0.8 NM · NO XPDR",
            selectedContactId = "unknown",
            targetDistanceNm = 0.8f
        )

        FlightEvent.IdentifyTarget -> state.copy(
            stage = FlightStage.TRANSPONDER_CHECK,
            hudPhase = "IDENTIFICATION FAILED",
            xpdrStatus = "NO SIGNAL",
            atcMessage = "POSSIBLE MATCH: SANTA CLAUS",
            radarIdentifyStep = 1
        )

        FlightEvent.ConfirmSanta -> state.copy(
            stage = FlightStage.SANTA_INTERACTION,
            hudPhase = "IDENTIFICATION: SANTA CLAUS",
            xpdrStatus = "SANTA CLAUS",
            isSantaIdentified = true,
            atcMessage = "PILOT REPORT: DEFINITELY SANTA CLAUS · ROUTE: LAPLAND",
            radarIdentifyStep = 2,
            flightsCompleted = if (state.isSantaIdentified) state.flightsCompleted else state.flightsCompleted + 1
        )

        FlightEvent.CompleteFlight -> state.copy(
            stage = FlightStage.COMPLETED,
            hudPhase = "FLIGHT COMPLETED",
            xpdrStatus = "SANTA CLAUS",
            isSantaIdentified = true,
            atcMessage = "PILOT REPORT: DEFINITELY SANTA CLAUS · ROUTE: LAPLAND",
            targetDistanceNm = 4.8f
        )

        FlightEvent.RestartFlight -> state.copy(
            stage = FlightStage.TAKEOFF,
            hudPhase = "FLIGHT STARTED",
            xpdrStatus = "NO SIGNAL",
            isSantaIdentified = false,
            atcMessage = "SCANNING AIRSPACE...",
            santaReactionIndex = 0,
            encounterCleared = false,
            encounterReactionIndex = 0,
            radarIdentifyStep = 0,
            cameraMode = CameraMode.COCKPIT,
            selectedContactId = "unknown",
            targetDistanceNm = 4.2f,
            elapsedSeconds = 0,
            isPaused = false
        )

        FlightEvent.TapSanta -> state.copy(
            santaReactionIndex = (state.santaReactionIndex + 1) % SantaReaction.entries.size
        )

        FlightEvent.TapReindeer -> state.copy(
            reindeerBoostActive = true,
            atcMessage = "REINDEER TEAM ACCELERATING · RED NOSE BEACON ACTIVE"
        )

        FlightEvent.BankRight -> state.copy(
            encounterCleared = true,
            targetDistanceNm = 0.45f,
            atcMessage = "CLEAR OF TRAFFIC · SLEIGH EN ROUTE TO LAPLAND"
        )

        FlightEvent.WaveBack -> state.copy(
            encounterReactionIndex = (state.encounterReactionIndex + 1) % 4
        )

        is FlightEvent.SelectContact -> state.copy(selectedContactId = event.contactId)

        is FlightEvent.ShowTip -> state.copy(atcMessage = event.message)
    }

    fun advanceTick(state: FlightState, tick: Int): FlightState {
        if (state.isPaused) return state
        val nextDist = if (state.stage == FlightStage.UNKNOWN_DETECTED) {
            (state.targetDistanceNm - 0.35f).coerceAtLeast(0.8f)
        } else {
            state.targetDistanceNm
        }
        return state.copy(
            elapsedSeconds = state.elapsedSeconds + 1,
            airspeedKts = 124 + (sin(tick * 0.7) * 1.6).roundToInt(),
            altitudeFt = 4200 + (sin(tick * 0.45) * 10.0).roundToInt(),
            headingDeg = (35 + (sin(tick * 0.35) * 1.2).roundToInt() + 360) % 360,
            pitchDeg = (sin(tick * 0.5) * 1.2).toFloat(),
            rollDeg = if (state.encounterCleared) -10f else (cos(tick * 0.4) * 1.8).toFloat(),
            targetDistanceNm = nextDist,
            reindeerBoostActive = if (tick % 3 == 0) false else state.reindeerBoostActive
        )
    }
}
