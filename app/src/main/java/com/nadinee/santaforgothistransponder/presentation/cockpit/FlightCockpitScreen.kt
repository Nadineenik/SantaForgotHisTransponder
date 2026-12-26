package com.nadinee.santaforgothistransponder.presentation.cockpit

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nadinee.santaforgothistransponder.R
import com.nadinee.santaforgothistransponder.animation.SantaSleighLayer
import com.nadinee.santaforgothistransponder.animation.rememberAircraftBobOffset
import com.nadinee.santaforgothistransponder.animation.rememberCloudDriftOffset
import com.nadinee.santaforgothistransponder.animation.rememberRadarSweepAngle
import com.nadinee.santaforgothistransponder.animation.rememberTargetBlinkAlpha
import com.nadinee.santaforgothistransponder.data.FlightEventProvider
import com.nadinee.santaforgothistransponder.domain.CameraMode
import com.nadinee.santaforgothistransponder.domain.FlightEvent
import com.nadinee.santaforgothistransponder.domain.FlightScreen
import com.nadinee.santaforgothistransponder.domain.FlightState
import com.nadinee.santaforgothistransponder.presentation.components.AttitudeIndicatorCanvas
import com.nadinee.santaforgothistransponder.presentation.components.AvionicsStatusBar
import com.nadinee.santaforgothistransponder.presentation.components.AvionicsSwitchButton
import com.nadinee.santaforgothistransponder.presentation.components.StatusBadge
import com.nadinee.santaforgothistransponder.ui.theme.AvionicsColors

@Composable
fun FlightCockpitScreen(
    state: FlightState,
    onEvent: (FlightEvent) -> Unit
) {
    val sweepAngle by rememberRadarSweepAngle(state.isPaused)
    val cloudOffset by rememberCloudDriftOffset(state.isPaused)
    val bobOffset by rememberAircraftBobOffset(state.isPaused)
    val blinkAlpha by rememberTargetBlinkAlpha(state.isPaused)

    val cameraScale = when (state.cameraMode) {
        CameraMode.COCKPIT -> 1f
        CameraMode.WINGTIP -> 1.08f
        CameraMode.CLOSE_ENCOUNTER -> 1.24f
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AvionicsColors.Surface)
    ) {
        AvionicsStatusBar(
            title = "DAY 26 · SANTA FLIGHT",
            dotColor = if (state.isPaused) AvionicsColors.Secondary else AvionicsColors.Primary
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AvionicsSwitchButton(
                    label = if (state.isNightMode) "DAY" else "NIGHT",
                    onClick = { onEvent(FlightEvent.ToggleLights) }
                )
                AvionicsSwitchButton(
                    label = if (state.isSoundEnabled) "SND ON" else "MUTE",
                    onClick = { onEvent(FlightEvent.ToggleSound) },
                    contentColor = if (state.isSoundEnabled) AvionicsColors.Primary else AvionicsColors.OnSurfaceVariant
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Panoramic Windshield Viewport
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(AvionicsColors.SkyTop)
            ) {
                val skyRes = if (state.isNightMode) {
                    R.drawable.santa_cockpit_night
                } else {
                    R.drawable.santa_cockpit_day
                }
                Image(
                    painter = painterResource(id = skyRes),
                    contentDescription = "Santa Claus flying outside the cockpit windshield",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = cameraScale
                            scaleY = cameraScale
                        }
                )

                // Drifting cloud wisps layer
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .align(Alignment.BottomCenter)
                ) {
                    val shift = cloudOffset
                    drawOval(
                        color = Color.White.copy(alpha = 0.28f),
                        topLeft = Offset(30f + shift, 18f),
                        size = Size(180f, 54f)
                    )
                    drawOval(
                        color = Color.White.copy(alpha = 0.22f),
                        topLeft = Offset(260f + shift, 24f),
                        size = Size(220f, 56f)
                    )
                    drawOval(
                        color = Color.White.copy(alpha = 0.26f),
                        topLeft = Offset(490f + shift, 16f),
                        size = Size(190f, 52f)
                    )
                }

                // Independent articulated Santa + sleigh + reindeer layer
                SantaSleighLayer(
                    stage = state.stage,
                    isNightMode = state.isNightMode,
                    isPaused = state.isPaused,
                    reaction = state.activeReaction,
                    reindeerBoost = state.reindeerBoostActive,
                    onTapSanta = { onEvent(FlightEvent.TapSanta) },
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(top = 12.dp)
                )

                // Windshield center post
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(width = 5.dp, height = 260.dp)
                        .background(AvionicsColors.InstrumentBezel.copy(alpha = 0.8f))
                )

                // Top HUD banner
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HudPill(
                        text = state.hudPhase,
                        borderColor = AvionicsColors.Primary,
                        textColor = AvionicsColors.Primary
                    )
                    HudPill(
                        text = state.cameraMode.label,
                        borderColor = AvionicsColors.OutlineVariant,
                        textColor = AvionicsColors.OnSurface
                    )
                }

                // Interactive bottom controls over windshield
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HudPill(
                        text = "${state.activeReaction.quote} · ${state.activeReaction.badge}",
                        borderColor = AvionicsColors.ChristmasGold,
                        textColor = AvionicsColors.ChristmasGold,
                        onClick = { onEvent(FlightEvent.TapSanta) }
                    )
                    HudPill(
                        text = "CLOSE-UP",
                        borderColor = AvionicsColors.OutlineVariant,
                        textColor = AvionicsColors.OnSurface,
                        onClick = { onEvent(FlightEvent.Navigate(FlightScreen.ENCOUNTER)) }
                    )
                }
            }

            // Instrument Bezel Divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(AvionicsColors.InstrumentBezel)
            )

            // Instrument Panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset { IntOffset(0, bobOffset.dp.roundToPx()) }
                    .background(AvionicsColors.SurfaceLow)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Primary Flight Instruments (4-up)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InstrumentTile(
                        label = "IAS",
                        value = "${state.airspeedKts}",
                        unit = "KTS",
                        valueColor = AvionicsColors.Primary,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onEvent(FlightEvent.ShowTip(FlightEventProvider.instrumentTips.getValue("IAS")))
                        }
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(AvionicsColors.SurfaceLowest)
                            .border(1.dp, AvionicsColors.OutlineVariant, RoundedCornerShape(8.dp))
                            .clickable {
                                onEvent(FlightEvent.ShowTip(FlightEventProvider.instrumentTips.getValue("ATT")))
                            }
                            .padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "ATT",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = AvionicsColors.OnSurfaceVariant
                        )
                        AttitudeIndicatorCanvas(
                            pitchDeg = state.pitchDeg,
                            rollDeg = state.rollDeg
                        )
                    }
                    InstrumentTile(
                        label = "ALT",
                        value = "%,d".format(state.altitudeFt),
                        unit = "FT",
                        valueColor = AvionicsColors.Primary,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onEvent(FlightEvent.ShowTip(FlightEventProvider.instrumentTips.getValue("ALT")))
                        }
                    )
                    InstrumentTile(
                        label = "HDG",
                        value = "%03d°".format(state.headingDeg),
                        unit = "NNE",
                        valueColor = AvionicsColors.Secondary,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onEvent(FlightEvent.ShowTip(FlightEventProvider.instrumentTips.getValue("HDG")))
                        }
                    )
                }

                // Mini Radar + XPDR Bay
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.44f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AvionicsColors.RadarBg)
                            .border(1.dp, AvionicsColors.RadarGrid, RoundedCornerShape(12.dp))
                            .clickable {
                                onEvent(
                                    FlightEvent.ShowTip(
                                        "TARGET 042° · %.1f NM · ALT %,d FT".format(
                                            state.targetDistanceNm,
                                            state.altitudeFt
                                        )
                                    )
                                )
                            }
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Canvas(modifier = Modifier.size(96.dp)) {
                            val r = size.minDimension / 2f - 2f
                            drawCircle(color = AvionicsColors.RadarGrid, radius = r, style = Stroke(2f))
                            drawCircle(color = AvionicsColors.RadarGrid, radius = r * 0.66f, style = Stroke(1f))
                            drawCircle(color = AvionicsColors.RadarGrid, radius = r * 0.33f, style = Stroke(1f))
                            drawLine(AvionicsColors.RadarGrid, Offset(center.x, 2f), Offset(center.x, size.height - 2f))
                            drawLine(AvionicsColors.RadarGrid, Offset(2f, center.y), Offset(size.width - 2f, center.y))

                            rotate(sweepAngle, center) {
                                drawArc(
                                    color = AvionicsColors.Primary.copy(alpha = 0.2f),
                                    startAngle = -90f,
                                    sweepAngle = 45f,
                                    useCenter = true,
                                    topLeft = Offset(center.x - r, center.y - r),
                                    size = Size(r * 2f, r * 2f)
                                )
                                drawLine(
                                    color = AvionicsColors.Primary,
                                    start = center,
                                    end = Offset(center.x, center.y - r),
                                    strokeWidth = 2f
                                )
                            }

                            val own = Path().apply {
                                moveTo(center.x, center.y - 6f)
                                lineTo(center.x - 5f, center.y + 5f)
                                lineTo(center.x + 5f, center.y + 5f)
                                close()
                            }
                            drawPath(own, AvionicsColors.Primary)

                            drawCircle(
                                color = AvionicsColors.Secondary.copy(alpha = blinkAlpha),
                                radius = 4.5f,
                                center = Offset(size.width * 0.71f, size.height * 0.27f)
                            )
                        }
                        Text(
                            text = "TGT: %.1f NM".format(state.targetDistanceNm),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = AvionicsColors.Secondary
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.56f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AvionicsColors.SurfaceContainer)
                            .border(1.dp, AvionicsColors.OutlineVariant, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "XPDR",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = AvionicsColors.OnSurfaceVariant
                            )
                            StatusBadge(
                                text = state.xpdrStatus,
                                isSuccess = state.isSantaIdentified
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "SQUAWK CODE: ${state.squawkCode}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = AvionicsColors.Secondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = state.atcMessage,
                            fontSize = 13.sp,
                            color = AvionicsColors.OnSurface,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        AvionicsSwitchButton(
                            label = if (state.isSantaIdentified) "CONFIRMED" else "CONFIRM",
                            onClick = { onEvent(FlightEvent.ConfirmSanta) },
                            containerColor = AvionicsColors.Primary,
                            contentColor = AvionicsColors.OnPrimary,
                            borderColor = AvionicsColors.Primary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // 6 Cockpit Control Switches
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AvionicsSwitchButton(
                        label = "START FLIGHT",
                        onClick = { onEvent(FlightEvent.StartFlight) },
                        containerColor = AvionicsColors.Primary,
                        contentColor = AvionicsColors.OnPrimary,
                        borderColor = AvionicsColors.Primary,
                        modifier = Modifier.weight(1f)
                    )
                    AvionicsSwitchButton(
                        label = "TRACK",
                        onClick = { onEvent(FlightEvent.TrackTarget) },
                        modifier = Modifier.weight(1f)
                    )
                    AvionicsSwitchButton(
                        label = "IDENTIFY",
                        onClick = { onEvent(FlightEvent.IdentifyTarget) },
                        containerColor = AvionicsColors.Secondary,
                        contentColor = AvionicsColors.OnSecondary,
                        borderColor = AvionicsColors.Secondary,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AvionicsSwitchButton(
                        label = if (state.isPaused) "RESUME" else "PAUSE",
                        onClick = { onEvent(FlightEvent.TogglePause) },
                        modifier = Modifier.weight(1f)
                    )
                    AvionicsSwitchButton(
                        label = "CAMERA",
                        onClick = { onEvent(FlightEvent.CycleCamera) },
                        modifier = Modifier.weight(1f)
                    )
                    AvionicsSwitchButton(
                        label = "RESTART",
                        onClick = { onEvent(FlightEvent.RestartFlight) },
                        contentColor = AvionicsColors.Tertiary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HudPill(
    text: String,
    borderColor: Color,
    textColor: Color,
    onClick: (() -> Unit)? = null
) {
    val mod = Modifier
        .clip(RoundedCornerShape(4.dp))
        .background(AvionicsColors.SurfaceLowest.copy(alpha = 0.88f))
        .border(1.dp, borderColor, RoundedCornerShape(4.dp))
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }
        .padding(horizontal = 8.dp, vertical = 5.dp)

    Box(modifier = mod) {
        Text(
            text = text,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
private fun InstrumentTile(
    label: String,
    value: String,
    unit: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(AvionicsColors.SurfaceLowest)
            .border(1.dp, AvionicsColors.OutlineVariant, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = AvionicsColors.OnSurfaceVariant
        )
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = valueColor
        )
        Text(
            text = unit,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            color = AvionicsColors.OnSurfaceVariant
        )
    }
}
