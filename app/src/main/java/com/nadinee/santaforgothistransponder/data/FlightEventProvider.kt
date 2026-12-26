package com.nadinee.santaforgothistransponder.data

object FlightEventProvider {
    val encounterReactions: List<String> = listOf(
        "SANTA: RUNNING LATE!",
        "SANTA: THUMBS UP!",
        "SANTA: MERRY CHRISTMAS!",
        "SANTA: SEE YOU SOON!"
    )

    val instrumentTips: Map<String, String> = mapOf(
        "IAS" to "Indicated Airspeed (IAS) in knots",
        "ATT" to "Attitude Indicator — Pitch & Roll",
        "ALT" to "Barometric Altimeter in feet",
        "HDG" to "Magnetic Heading Indicator"
    )

    val atcTranscript: List<String> = listOf(
        "ATC: Identify yourself.",
        "PILOT: I think it's Santa.",
        "ATC: ...Merry Christmas, then."
    )
}
