package com.nadinee.santaforgothistransponder.domain

const val REELS_DURATION_SEC = 52

enum class FlightScreen {
    COCKPIT,
    RADAR,
    ENCOUNTER,
    FLIGHT_LOG
}

enum class FlightStage {
    TAKEOFF,
    UNKNOWN_DETECTED,
    VISUAL_CONTACT,
    TRANSPONDER_CHECK,
    SANTA_INTERACTION,
    COMPLETED
}

enum class CinematicShot(val label: String) {
    CALM("CAM: FRONT CRUISE"),
    DISTANT("CAM: HORIZON ZOOM"),
    PARALLEL("CAM: PORT FORMATION"),
    PIROUETTE("CAM: BANKED TURN"),
    CLOSE_PASS("CAM: WINGTIP PASS"),
    THUMBS_UP("CAM: CLOSE-UP"),
    CLIMB_AWAY("CAM: HIGH CLIMB"),
    FINALE("CAM: LAPLAND ROUTE")
}

data class ReelsBeat(
    val id: String,
    val label: String,
    val startSec: Int,
    val endSec: Int
)

val REELS_BEATS: List<ReelsBeat> = listOf(
    ReelsBeat("calm", "0–5s", 0, 5),
    ReelsBeat("radar", "5–12s", 5, 12),
    ReelsBeat("visual", "12–22s", 12, 22),
    ReelsBeat("close", "22–38s", 22, 38),
    ReelsBeat("finish", "38–52s", 38, 52)
)

enum class CameraMode(val label: String) {
    COCKPIT("CAM: COCKPIT"),
    WINGTIP("CAM: WINGTIP"),
    CLOSE_ENCOUNTER("CAM: CLOSE ENCOUNTER")
}

enum class SantaReaction(val quote: String, val badge: String) {
    WAVE("MERRY CHRISTMAS!", "WAVING"),
    WATCH("RUNNING LATE!", "CHECKING WATCH"),
    THUMBS_UP("SEE YOU SOON!", "THUMBS UP"),
    BOOST("HO HO HO!", "ACCELERATING")
}

data class Aircraft(
    val id: String,
    val callsign: String,
    val distanceNm: Float,
    val altitudeFt: Int,
    val bearingDeg: Int,
    val squawk: String,
    val closureKt: Int,
    val isUnknown: Boolean,
    val radarXFraction: Float,
    val radarYFraction: Float,
    val summary: String
)

sealed interface FlightEvent {
    data object StartFlight : FlightEvent
    data object ToggleReelsDemo : FlightEvent
    data class SeekReels(val second: Int) : FlightEvent
    data object TogglePause : FlightEvent
    data object ToggleLights : FlightEvent
    data object ToggleSound : FlightEvent
    data object CycleCamera : FlightEvent
    data object TriggerPirouette : FlightEvent
    data object TrackTarget : FlightEvent
    data object IdentifyTarget : FlightEvent
    data object ConfirmSanta : FlightEvent
    data object CompleteFlight : FlightEvent
    data object RestartFlight : FlightEvent
    data object TapSanta : FlightEvent
    data object TapReindeer : FlightEvent
    data object BankRight : FlightEvent
    data object WaveBack : FlightEvent
    data class SelectContact(val contactId: String) : FlightEvent
    data class ShowTip(val message: String) : FlightEvent
    data class Navigate(val screen: FlightScreen) : FlightEvent
}

data class FlightState(
    val currentScreen: FlightScreen = FlightScreen.COCKPIT,
    val stage: FlightStage = FlightStage.VISUAL_CONTACT,
    val shot: CinematicShot = CinematicShot.PARALLEL,
    val reelsActive: Boolean = false,
    val reelsSecond: Int = 0,
    val hudPhase: String = "VISUAL CONTACT ESTABLISHED",
    val atcMessage: String = "POSSIBLE MATCH: SANTA CLAUS",
    val xpdrStatus: String = "NO SIGNAL",
    val isSantaIdentified: Boolean = false,
    val squawkCode: String = "0000",
    val isPaused: Boolean = false,
    val isNightMode: Boolean = false,
    val isSoundEnabled: Boolean = true,
    val cameraMode: CameraMode = CameraMode.COCKPIT,
    val santaReactionIndex: Int = 0,
    val reindeerBoostActive: Boolean = false,
    val encounterCleared: Boolean = false,
    val encounterReactionIndex: Int = 0,
    val radarIdentifyStep: Int = 0,
    val selectedContactId: String = "unknown",
    val targetDistanceNm: Float = 0.8f,
    val airspeedKts: Int = 124,
    val altitudeFt: Int = 4200,
    val headingDeg: Int = 35,
    val pitchDeg: Float = 0f,
    val rollDeg: Float = 0f,
    val elapsedSeconds: Int = 258,
    val flightsCompleted: Int = 1,
    val contacts: List<Aircraft> = emptyList()
) {
    val activeReaction: SantaReaction
        get() = SantaReaction.entries[santaReactionIndex % SantaReaction.entries.size]

    val selectedContact: Aircraft?
        get() = contacts.firstOrNull { it.id == selectedContactId } ?: contacts.firstOrNull()

    val formattedDuration: String
        get() {
            val mins = elapsedSeconds / 60
            val secs = elapsedSeconds % 60
            return "%02d:%02d".format(mins, secs)
        }
}
