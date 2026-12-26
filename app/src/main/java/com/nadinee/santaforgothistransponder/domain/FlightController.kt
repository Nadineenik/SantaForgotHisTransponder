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
            reelsActive = false,
            stage = FlightStage.TAKEOFF,
            shot = CinematicShot.CALM,
            hudPhase = "DAY 26 — SANTA FLIGHT",
            atcMessage = "CLIMBING TO 4,200 FT · RADAR ACTIVE",
            xpdrStatus = "NO SIGNAL",
            isSantaIdentified = false,
            encounterCleared = false,
            radarIdentifyStep = 0,
            targetDistanceNm = 4.2f,
            elapsedSeconds = 0,
            isPaused = false
        )

        FlightEvent.ToggleReelsDemo -> {
            if (state.reelsActive) {
                state.copy(reelsActive = false)
            } else {
                applyReelsSecond(
                    state.copy(
                        currentScreen = FlightScreen.COCKPIT,
                        isPaused = false,
                        reelsActive = true,
                        reelsSecond = 0,
                        elapsedSeconds = 0,
                        encounterCleared = false
                    ),
                    0
                )
            }
        }

        is FlightEvent.SeekReels -> {
            val sec = event.second.coerceIn(0, REELS_DURATION_SEC)
            applyReelsSecond(state.copy(elapsedSeconds = sec), sec)
        }

        FlightEvent.TogglePause -> state.copy(isPaused = !state.isPaused)

        FlightEvent.ToggleLights -> {
            val nextNight = !state.isNightMode
            state.copy(
                isNightMode = nextNight,
                hudPhase = if (state.reelsActive) {
                    state.hudPhase
                } else if (nextNight) {
                    "NIGHT FLIGHT ACTIVE"
                } else {
                    "VISUAL CONTACT ESTABLISHED"
                },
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
            val nextShot = when (next) {
                CameraMode.COCKPIT -> CinematicShot.PARALLEL
                CameraMode.WINGTIP -> CinematicShot.PIROUETTE
                CameraMode.CLOSE_ENCOUNTER -> CinematicShot.CLOSE_PASS
            }
            val (phase, msg, dist) = when (next) {
                CameraMode.COCKPIT -> Triple(
                    if (state.isNightMode) "NIGHT FLIGHT ACTIVE" else "VISUAL CONTACT ESTABLISHED",
                    state.atcMessage,
                    0.8f
                )
                CameraMode.WINGTIP -> Triple("BANKED TURN · ACROBATIC PASS", "SLEIGH BANKING 45° AHEAD!", 0.35f)
                CameraMode.CLOSE_ENCOUNTER -> Triple(
                    "CLOSE ENCOUNTER · TRAFFIC",
                    "WARNING: SLEIGH WITHIN 0.12 NM!",
                    0.12f
                )
            }
            state.copy(
                cameraMode = next,
                shot = nextShot,
                hudPhase = phase,
                atcMessage = msg,
                targetDistanceNm = dist
            )
        }

        FlightEvent.TriggerPirouette -> state.copy(
            reelsActive = false,
            stage = FlightStage.VISUAL_CONTACT,
            shot = CinematicShot.PIROUETTE,
            targetDistanceNm = 0.32f,
            hudPhase = "BANKED TURN · ACROBATIC PASS",
            atcMessage = "SLEIGH EXECUTING SHARP 45° BANK!"
        )

        FlightEvent.TrackTarget -> state.copy(
            reelsActive = false,
            stage = FlightStage.VISUAL_CONTACT,
            shot = CinematicShot.PARALLEL,
            hudPhase = "VISUAL CONTACT ESTABLISHED",
            atcMessage = "TRACKING TARGET AT 0.8 NM · NO XPDR",
            selectedContactId = "unknown",
            targetDistanceNm = 0.8f
        )

        FlightEvent.IdentifyTarget -> state.copy(
            reelsActive = false,
            stage = FlightStage.TRANSPONDER_CHECK,
            shot = CinematicShot.THUMBS_UP,
            hudPhase = "IDENTIFICATION FAILED",
            xpdrStatus = "NO SIGNAL",
            atcMessage = "TRANSPONDER STATUS: NO SIGNAL · POSSIBLE MATCH: SANTA CLAUS",
            radarIdentifyStep = 1
        )

        FlightEvent.ConfirmSanta -> state.copy(
            reelsActive = false,
            stage = FlightStage.SANTA_INTERACTION,
            shot = CinematicShot.CLIMB_AWAY,
            hudPhase = "IDENTIFICATION: SANTA CLAUS",
            xpdrStatus = "SANTA CLAUS",
            isSantaIdentified = true,
            atcMessage = "PILOT REPORT: DEFINITELY SANTA CLAUS · ROUTE: LAPLAND",
            radarIdentifyStep = 2,
            flightsCompleted = if (state.isSantaIdentified) state.flightsCompleted else state.flightsCompleted + 1
        )

        FlightEvent.CompleteFlight -> state.copy(
            reelsActive = false,
            stage = FlightStage.COMPLETED,
            shot = CinematicShot.FINALE,
            hudPhase = "IDENTIFICATION: SANTA CLAUS",
            xpdrStatus = "SANTA CLAUS",
            isSantaIdentified = true,
            atcMessage = "PILOT REPORT: DEFINITELY SANTA CLAUS · ROUTE: LAPLAND",
            targetDistanceNm = 4.8f
        )

        FlightEvent.RestartFlight -> state.copy(
            reelsActive = false,
            reelsSecond = 0,
            stage = FlightStage.TAKEOFF,
            shot = CinematicShot.CALM,
            hudPhase = "DAY 26 — SANTA FLIGHT",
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
            reelsActive = false,
            santaReactionIndex = (state.santaReactionIndex + 1) % SantaReaction.entries.size,
            shot = if (state.shot == CinematicShot.THUMBS_UP) CinematicShot.PIROUETTE else CinematicShot.THUMBS_UP
        )

        FlightEvent.TapReindeer -> state.copy(
            reelsActive = false,
            shot = CinematicShot.CLIMB_AWAY,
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

    fun applyReelsSecond(state: FlightState, sec: Int): FlightState = when {
        sec < 5 -> state.copy(
            reelsSecond = sec,
            stage = FlightStage.TAKEOFF,
            shot = CinematicShot.CALM,
            cameraMode = CameraMode.COCKPIT,
            xpdrStatus = "NO SIGNAL",
            isSantaIdentified = false,
            targetDistanceNm = 4.5f,
            hudPhase = "DAY 26 — SANTA FLIGHT",
            atcMessage = "NORMAL CRUISE · AIRSPACE CLEAR",
            radarIdentifyStep = 0
        )
        sec < 12 -> {
            val progress = (sec - 5) / 7f
            state.copy(
                reelsSecond = sec,
                stage = FlightStage.UNKNOWN_DETECTED,
                shot = CinematicShot.DISTANT,
                cameraMode = CameraMode.COCKPIT,
                xpdrStatus = "NO SIGNAL",
                targetDistanceNm = (4.2f - progress * 3.1f).coerceAtLeast(1.1f),
                hudPhase = "UNKNOWN OBJECT DETECTED",
                atcMessage = "UNKNOWN AIRCRAFT — NO TRANSPONDER SIGNAL",
                radarIdentifyStep = 0
            )
        }
        sec < 17 -> state.copy(
            reelsSecond = sec,
            stage = FlightStage.VISUAL_CONTACT,
            shot = CinematicShot.PARALLEL,
            cameraMode = CameraMode.COCKPIT,
            xpdrStatus = "NO SIGNAL",
            targetDistanceNm = 0.8f,
            hudPhase = "VISUAL CONTACT ESTABLISHED",
            atcMessage = "SLEIGH IN FORMATION OFF PORT WING",
            santaReactionIndex = 0
        )
        sec < 22 -> state.copy(
            reelsSecond = sec,
            stage = FlightStage.VISUAL_CONTACT,
            shot = CinematicShot.PIROUETTE,
            targetDistanceNm = 0.35f,
            hudPhase = "BANKED TURN · ACROBATIC PASS",
            atcMessage = "CAUTION: SLEIGH EXECUTING SHARP BANK!"
        )
        sec < 28 -> state.copy(
            reelsSecond = sec,
            stage = FlightStage.VISUAL_CONTACT,
            shot = CinematicShot.CLOSE_PASS,
            targetDistanceNm = 0.12f,
            hudPhase = "PROXIMITY ALERT: 0.12 NM",
            atcMessage = "TCAS TRAFFIC! WINGTIP PASS AT 45 FT"
        )
        sec < 34 -> {
            val identified = sec >= 31
            state.copy(
                reelsSecond = sec,
                stage = FlightStage.SANTA_INTERACTION,
                shot = CinematicShot.THUMBS_UP,
                xpdrStatus = if (identified) "SANTA CLAUS" else "NO SIGNAL",
                isSantaIdentified = identified,
                targetDistanceNm = 0.18f,
                hudPhase = if (identified) "IDENTIFICATION: SANTA CLAUS?" else "SQUAWK 0000 · NO SIGNAL",
                atcMessage = if (identified) {
                    "SANTA CHECKS WATCH · THUMBS UP!"
                } else {
                    "TRANSPONDER FAILED · POSSIBLE MATCH: SANTA CLAUS"
                },
                radarIdentifyStep = if (identified) 2 else 1,
                santaReactionIndex = 1
            )
        }
        sec < 38 -> state.copy(
            reelsSecond = sec,
            stage = FlightStage.SANTA_INTERACTION,
            shot = CinematicShot.CLIMB_AWAY,
            xpdrStatus = "SANTA CLAUS",
            isSantaIdentified = true,
            targetDistanceNm = 0.8f + (sec - 34) * 0.65f,
            hudPhase = "DEPARTING · LAPLAND ROUTE",
            atcMessage = "SLEIGH CLIMBING RAPIDLY · MERRY CHRISTMAS!",
            santaReactionIndex = 2
        )
        else -> state.copy(
            reelsSecond = sec,
            stage = FlightStage.COMPLETED,
            shot = CinematicShot.FINALE,
            xpdrStatus = "SANTA CLAUS",
            isSantaIdentified = true,
            targetDistanceNm = 3.4f + (sec - 38) * 0.15f,
            hudPhase = "IDENTIFICATION: SANTA CLAUS",
            atcMessage = "PILOT REPORT: DEFINITELY SANTA CLAUS · ROUTE: LAPLAND"
        )
    }

    fun advanceTick(state: FlightState, tick: Int): FlightState {
        if (state.isPaused) return state
        val nextDist = if (!state.reelsActive && state.stage == FlightStage.UNKNOWN_DETECTED) {
            (state.targetDistanceNm - 0.35f).coerceAtLeast(0.8f)
        } else {
            state.targetDistanceNm
        }
        val ias = if (state.shot == CinematicShot.PIROUETTE || state.shot == CinematicShot.CLOSE_PASS) {
            142 + (sin(tick * 1.4) * 3.0).roundToInt()
        } else {
            124 + (sin(tick * 0.7) * 1.6).roundToInt()
        }
        val alt = if (state.shot == CinematicShot.CLIMB_AWAY) {
            4340 + (sin(tick * 0.6) * 20.0).roundToInt()
        } else {
            4200 + (sin(tick * 0.45) * 10.0).roundToInt()
        }
        val pitch = if (state.shot == CinematicShot.CLIMB_AWAY) 5.5f else (sin(tick * 0.5) * 1.2).toFloat()
        val roll = when {
            state.encounterCleared -> -10f
            state.shot == CinematicShot.PIROUETTE -> (sin(tick * 1.5) * 14.0).toFloat()
            state.shot == CinematicShot.CLOSE_PASS -> (cos(tick * 1.1) * 6.0).toFloat()
            else -> (cos(tick * 0.4) * 1.8).toFloat()
        }
        return state.copy(
            elapsedSeconds = state.elapsedSeconds + 1,
            airspeedKts = ias,
            altitudeFt = alt,
            headingDeg = (35 + (sin(tick * 0.35) * 1.2).roundToInt() + 360) % 360,
            pitchDeg = pitch,
            rollDeg = roll,
            targetDistanceNm = nextDist,
            reindeerBoostActive = if (tick % 3 == 0) false else state.reindeerBoostActive
        )
    }
}
