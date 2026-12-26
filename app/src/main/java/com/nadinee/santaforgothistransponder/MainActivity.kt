package com.nadinee.santaforgothistransponder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.nadinee.santaforgothistransponder.presentation.FlightViewModel
import com.nadinee.santaforgothistransponder.ui.navigation.SantaFlightApp
import com.nadinee.santaforgothistransponder.ui.theme.SantaFlightTheme

class MainActivity : ComponentActivity() {
    private val flightViewModel: FlightViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SantaFlightTheme {
                SantaFlightApp(viewModel = flightViewModel)
            }
        }
    }
}
