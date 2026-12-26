package com.nadinee.santaforgothistransponder.data

import com.nadinee.santaforgothistransponder.domain.Aircraft

class FlightRepository {
    fun getInitialTraffic(): List<Aircraft> = listOf(
        Aircraft(
            id = "unknown",
            callsign = "UNKNOWN",
            distanceNm = 0.8f,
            altitudeFt = 4200,
            bearingDeg = 42,
            squawk = "0000",
            closureKt = 18,
            isUnknown = true,
            radarXFraction = 0.686f,
            radarYFraction = 0.271f,
            summary = "Unidentified aircraft returning sleigh-shaped radar cross-section. No transponder reply."
        ),
        Aircraft(
            id = "aal412",
            callsign = "AAL412",
            distanceNm = 3.4f,
            altitudeFt = 11200,
            bearingDeg = 228,
            squawk = "4211",
            closureKt = -4,
            isUnknown = false,
            radarXFraction = 0.243f,
            radarYFraction = 0.661f,
            summary = "Commercial airliner on scheduled northern corridor. Transponder squawk 4211 normal."
        ),
        Aircraft(
            id = "dal108",
            callsign = "DAL108",
            distanceNm = 4.1f,
            altitudeFt = 9800,
            bearingDeg = 132,
            squawk = "2734",
            closureKt = 2,
            isUnknown = false,
            radarXFraction = 0.746f,
            radarYFraction = 0.718f,
            summary = "Regional jet descending toward approach fix. Transponder squawk 2734 normal."
        )
    )
}
