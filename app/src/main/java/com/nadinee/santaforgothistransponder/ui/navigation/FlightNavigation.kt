package com.nadinee.santaforgothistransponder.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.nadinee.santaforgothistransponder.domain.FlightEvent
import com.nadinee.santaforgothistransponder.domain.FlightScreen
import com.nadinee.santaforgothistransponder.presentation.FlightViewModel
import com.nadinee.santaforgothistransponder.presentation.cockpit.FlightCockpitScreen
import com.nadinee.santaforgothistransponder.presentation.components.AvionicsBottomNav
import com.nadinee.santaforgothistransponder.presentation.encounter.CloseEncounterScreen
import com.nadinee.santaforgothistransponder.presentation.flightlog.FlightLogScreen
import com.nadinee.santaforgothistransponder.presentation.radar.RadarViewScreen

@Composable
fun SantaFlightApp(viewModel: FlightViewModel) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        Box(modifier = Modifier.weight(1f)) {
            when (state.currentScreen) {
                FlightScreen.COCKPIT -> FlightCockpitScreen(
                    state = state,
                    onEvent = viewModel::onEvent
                )
                FlightScreen.RADAR -> RadarViewScreen(
                    state = state,
                    onEvent = viewModel::onEvent,
                    onAdvanceIdentify = viewModel::advanceRadarIdentify
                )
                FlightScreen.ENCOUNTER -> CloseEncounterScreen(
                    state = state,
                    onEvent = viewModel::onEvent
                )
                FlightScreen.FLIGHT_LOG -> FlightLogScreen(
                    state = state,
                    onEvent = viewModel::onEvent
                )
            }
        }

        AvionicsBottomNav(
            currentScreen = state.currentScreen,
            onSelect = { screen -> viewModel.onEvent(FlightEvent.Navigate(screen)) }
        )
    }
}
