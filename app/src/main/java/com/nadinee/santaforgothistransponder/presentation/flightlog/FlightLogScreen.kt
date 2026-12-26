package com.nadinee.santaforgothistransponder.presentation.flightlog

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nadinee.santaforgothistransponder.R
import com.nadinee.santaforgothistransponder.data.FlightEventProvider
import com.nadinee.santaforgothistransponder.domain.FlightEvent
import com.nadinee.santaforgothistransponder.domain.FlightScreen
import com.nadinee.santaforgothistransponder.domain.FlightState
import com.nadinee.santaforgothistransponder.presentation.components.AvionicsStatusBar
import com.nadinee.santaforgothistransponder.presentation.components.AvionicsSwitchButton
import com.nadinee.santaforgothistransponder.presentation.components.StatusBadge
import com.nadinee.santaforgothistransponder.ui.theme.AvionicsColors

@Composable
fun FlightLogScreen(
    state: FlightState,
    onEvent: (FlightEvent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AvionicsColors.Surface)
    ) {
        AvionicsStatusBar(
            title = "DAY 26 · FLIGHT LOG",
            dotColor = AvionicsColors.Primary
        ) {
            StatusBadge(
                text = if (state.isSantaIdentified) "COMPLETED" else "ACTIVE",
                isSuccess = state.isSantaIdentified
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Mission Patch Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(AvionicsColors.SurfaceContainer)
                    .border(1.dp, AvionicsColors.OutlineVariant, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.flight_log_patch),
                    contentDescription = "Santa Flight Day 26 embroidered patch",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .border(1.dp, AvionicsColors.ChristmasGold, CircleShape)
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Santa Flight Log",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = AvionicsColors.OnSurface
                    )
                    Text(
                        text = "DESTINATION: LAPLAND ROUTE",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = AvionicsColors.ChristmasGold
                    )
                }
            }

            // Metrics Grid (2x2)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LogMetricCard("DURATION", state.formattedDuration, AvionicsColors.Primary, Modifier.weight(1f))
                    LogMetricCard("OBJECTS DETECTED", "3", AvionicsColors.OnSurface, Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LogMetricCard("UNKNOWN TARGETS", "1", AvionicsColors.Secondary, Modifier.weight(1f))
                    LogMetricCard(
                        "IDENTIFICATION",
                        if (state.isSantaIdentified) "SANTA CLAUS" else "PENDING",
                        AvionicsColors.Primary,
                        Modifier.weight(1f)
                    )
                }
            }

            // Pilot Report & ATC Transcript
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(AvionicsColors.SurfaceContainer)
                    .border(1.dp, AvionicsColors.OutlineVariant, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Pilot Report",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = AvionicsColors.OnSurface
                    )
                    Text(
                        text = "SQUAWK ${state.squawkCode}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = AvionicsColors.Secondary
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(AvionicsColors.SurfaceLowest)
                        .border(1.dp, AvionicsColors.OutlineVariant, RoundedCornerShape(4.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = FlightEventProvider.atcTranscript[0],
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = AvionicsColors.OnSurfaceVariant
                    )
                    Text(
                        text = FlightEventProvider.atcTranscript[1],
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = AvionicsColors.Secondary
                    )
                    Text(
                        text = FlightEventProvider.atcTranscript[2],
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = AvionicsColors.Primary
                    )
                }

                Text(
                    text = "Unidentified sleigh-shaped aircraft overtook us off the port wingtip at 4,200 FT. Driver waved, checked his watch, and accelerated toward Lapland.",
                    fontSize = 14.sp,
                    color = AvionicsColors.OnSurfaceVariant,
                    lineHeight = 20.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AvionicsSwitchButton(
                    label = "FLY AGAIN",
                    onClick = {
                        onEvent(FlightEvent.RestartFlight)
                        onEvent(FlightEvent.Navigate(FlightScreen.COCKPIT))
                    },
                    containerColor = AvionicsColors.Primary,
                    contentColor = AvionicsColors.OnPrimary,
                    borderColor = AvionicsColors.Primary,
                    modifier = Modifier.weight(1f)
                )
                AvionicsSwitchButton(
                    label = "OPEN RADAR",
                    onClick = { onEvent(FlightEvent.Navigate(FlightScreen.RADAR)) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun LogMetricCard(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(AvionicsColors.SurfaceLowest)
            .border(1.dp, AvionicsColors.OutlineVariant, RoundedCornerShape(8.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(label, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = AvionicsColors.OnSurfaceVariant)
        Text(value, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = valueColor)
    }
}
