package com.nadinee.santaforgothistransponder.presentation.encounter

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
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
fun CloseEncounterScreen(
    state: FlightState,
    onEvent: (FlightEvent) -> Unit
) {
    val reactionText = FlightEventProvider.encounterReactions[
        state.encounterReactionIndex % FlightEventProvider.encounterReactions.size
    ]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AvionicsColors.Surface)
    ) {
        AvionicsStatusBar(
            title = "DAY 26 · CLOSE ENCOUNTER",
            dotColor = if (state.encounterCleared) AvionicsColors.Primary else AvionicsColors.ChristmasRed
        ) {
            StatusBadge(
                text = if (state.encounterCleared) "CLEAR" else "TCAS: TRAFFIC",
                isSuccess = state.encounterCleared
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .background(AvionicsColors.SkyTop)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.santa_close_encounter),
                    contentDescription = "Close encounter with Santa outside wingtip",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationZ = if (state.encounterCleared) -3f else 0f
                            scaleX = if (state.encounterCleared) 1.05f else 1f
                            scaleY = if (state.encounterCleared) 1.05f else 1f
                        }
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (state.encounterCleared) "CLEAR OF TRAFFIC: 0.45 NM" else "PROXIMITY ALERT: 0.12 NM",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = if (state.encounterCleared) AvionicsColors.Primary else AvionicsColors.OnErrorContainer,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (state.encounterCleared) AvionicsColors.SurfaceLowest.copy(alpha = 0.9f)
                                else AvionicsColors.ErrorContainer.copy(alpha = 0.9f)
                            )
                            .border(
                                1.dp,
                                if (state.encounterCleared) AvionicsColors.Primary else AvionicsColors.ChristmasRed,
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                    Text(
                        text = "ALT %,d FT".format(state.altitudeFt),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = AvionicsColors.OnSurface,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(AvionicsColors.SurfaceLowest.copy(alpha = 0.88f))
                            .border(1.dp, AvionicsColors.OutlineVariant, RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = reactionText,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = AvionicsColors.ChristmasGold,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(AvionicsColors.SurfaceLowest.copy(alpha = 0.9f))
                        .border(1.dp, AvionicsColors.ChristmasGold, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EncounterMetric(
                        "DISTANCE",
                        if (state.encounterCleared) "0.45 NM" else "0.12 NM",
                        if (state.encounterCleared) AvionicsColors.Primary else AvionicsColors.Tertiary,
                        Modifier.weight(1f)
                    )
                    EncounterMetric(
                        "VERT SEP",
                        if (state.encounterCleared) "+220 FT" else "+45 FT",
                        AvionicsColors.Secondary,
                        Modifier.weight(1f)
                    )
                    EncounterMetric("CLOSURE", "+32 KT", AvionicsColors.Primary, Modifier.weight(1f))
                }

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
                            text = "Close Encounter Advisory",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = AvionicsColors.OnSurface
                        )
                        Text(
                            text = "SQUAWK 0000",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = AvionicsColors.Secondary
                        )
                    }

                    Text(
                        text = if (state.encounterCleared) {
                            "Safe lateral separation restored. Sleigh accelerating ahead toward Lapland."
                        } else {
                            "TRAFFIC! Unidentified sleigh passing 45 FT above port wingtip. Pilot reports visual contact with Santa Claus checking his wristwatch."
                        },
                        fontSize = 14.sp,
                        color = AvionicsColors.OnSurfaceVariant,
                        lineHeight = 20.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AvionicsSwitchButton(
                            label = "BANK RIGHT",
                            onClick = { onEvent(FlightEvent.BankRight) },
                            containerColor = AvionicsColors.Secondary,
                            contentColor = AvionicsColors.OnSecondary,
                            borderColor = AvionicsColors.Secondary,
                            modifier = Modifier.weight(1f)
                        )
                        AvionicsSwitchButton(
                            label = "WAVE BACK",
                            onClick = { onEvent(FlightEvent.WaveBack) },
                            containerColor = AvionicsColors.Primary,
                            contentColor = AvionicsColors.OnPrimary,
                            borderColor = AvionicsColors.Primary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                AvionicsSwitchButton(
                    label = "RETURN TO COCKPIT",
                    onClick = { onEvent(FlightEvent.Navigate(FlightScreen.COCKPIT)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun EncounterMetric(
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
        Text(value, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = valueColor)
    }
}
