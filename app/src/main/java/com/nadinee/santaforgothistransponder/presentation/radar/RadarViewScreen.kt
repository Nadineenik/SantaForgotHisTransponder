package com.nadinee.santaforgothistransponder.presentation.radar

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nadinee.santaforgothistransponder.animation.rememberRadarSweepAngle
import com.nadinee.santaforgothistransponder.animation.rememberTargetBlinkAlpha
import com.nadinee.santaforgothistransponder.domain.FlightEvent
import com.nadinee.santaforgothistransponder.domain.FlightScreen
import com.nadinee.santaforgothistransponder.domain.FlightState
import com.nadinee.santaforgothistransponder.presentation.components.AvionicsStatusBar
import com.nadinee.santaforgothistransponder.presentation.components.AvionicsSwitchButton
import com.nadinee.santaforgothistransponder.presentation.components.StatusBadge
import com.nadinee.santaforgothistransponder.ui.theme.AvionicsColors
import kotlin.math.hypot

@Composable
fun RadarViewScreen(
    state: FlightState,
    onEvent: (FlightEvent) -> Unit,
    onAdvanceIdentify: () -> Unit
) {
    val sweepAngle by rememberRadarSweepAngle(state.isPaused)
    val blinkAlpha by rememberTargetBlinkAlpha(state.isPaused)
    val contact = state.selectedContact ?: return
    val isUnknownConfirmed = contact.isUnknown && state.isSantaIdentified

    val statusText = when {
        contact.isUnknown && state.isSantaIdentified ->
            "IDENTIFICATION: DEFINITELY SANTA CLAUS · ROUTE: LAPLAND"
        contact.isUnknown && state.radarIdentifyStep == 1 ->
            "TRANSPONDER STATUS: NO SIGNAL · POSSIBLE MATCH: SANTA CLAUS"
        else -> contact.summary
    }

    val buttonLabel = when {
        !contact.isUnknown -> "SELECT UNKNOWN"
        state.radarIdentifyStep == 0 -> "IDENTIFY"
        state.radarIdentifyStep == 1 -> "CONFIRM"
        else -> "CLOSE ENCOUNTER"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AvionicsColors.Surface)
    ) {
        AvionicsStatusBar(
            title = "DAY 26 · RADAR VIEW",
            dotColor = if (state.isPaused) AvionicsColors.Secondary else AvionicsColors.Primary
        ) {
            Text(
                text = "RANGE: 5.0 NM",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = AvionicsColors.Primary
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(AvionicsColors.RadarBg)
                    .border(1.dp, AvionicsColors.RadarGrid, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Canvas(
                    modifier = Modifier
                        .size(280.dp)
                        .pointerInput(state.contacts) {
                            detectTapGestures { tapOffset ->
                                val nearest = state.contacts.minByOrNull { c ->
                                    hypot(
                                        tapOffset.x - size.width * c.radarXFraction,
                                        tapOffset.y - size.height * c.radarYFraction
                                    )
                                }
                                if (nearest != null) {
                                    onEvent(FlightEvent.SelectContact(nearest.id))
                                }
                            }
                        }
                ) {
                    val outerRadius = size.minDimension / 2f - 8f
                    val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)

                    drawCircle(AvionicsColors.RadarGrid, radius = outerRadius, style = Stroke(3f))
                    drawCircle(AvionicsColors.RadarGrid, radius = outerRadius * 0.72f, style = Stroke(2f, pathEffect = dash))
                    drawCircle(AvionicsColors.RadarGrid, radius = outerRadius * 0.45f, style = Stroke(2f, pathEffect = dash))
                    drawCircle(AvionicsColors.RadarGrid, radius = outerRadius * 0.18f, style = Stroke(1.5f))

                    drawLine(AvionicsColors.RadarGrid, Offset(center.x, 8f), Offset(center.x, size.height - 8f))
                    drawLine(AvionicsColors.RadarGrid, Offset(8f, center.y), Offset(size.width - 8f, center.y))

                    rotate(sweepAngle, center) {
                        drawArc(
                            color = AvionicsColors.Primary.copy(alpha = 0.18f),
                            startAngle = -90f,
                            sweepAngle = 48f,
                            useCenter = true,
                            topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
                            size = Size(outerRadius * 2f, outerRadius * 2f)
                        )
                        drawLine(
                            color = AvionicsColors.Primary,
                            start = center,
                            end = Offset(center.x, center.y - outerRadius),
                            strokeWidth = 3f
                        )
                    }

                    // Own aircraft triangle
                    val ownPath = Path().apply {
                        moveTo(center.x, center.y - 11f)
                        lineTo(center.x - 8f, center.y + 8f)
                        lineTo(center.x + 8f, center.y + 8f)
                        close()
                    }
                    drawPath(ownPath, AvionicsColors.Primary)

                    // Airspace contacts
                    state.contacts.forEach { target ->
                        val pos = Offset(size.width * target.radarXFraction, size.height * target.radarYFraction)
                        if (target.isUnknown) {
                            val ringColor = if (state.isSantaIdentified) AvionicsColors.Primary else AvionicsColors.Secondary
                            val coreColor = if (state.isSantaIdentified) AvionicsColors.Primary else AvionicsColors.ChristmasRed
                            drawCircle(
                                color = ringColor.copy(alpha = blinkAlpha),
                                radius = 14f,
                                center = pos,
                                style = Stroke(2.5f)
                            )
                            drawCircle(
                                color = coreColor.copy(alpha = blinkAlpha),
                                radius = 6.5f,
                                center = pos
                            )
                        } else {
                            if (state.selectedContactId == target.id) {
                                drawCircle(
                                    color = AvionicsColors.Primary,
                                    radius = 12f,
                                    center = pos,
                                    style = Stroke(2f)
                                )
                            }
                            drawRect(
                                color = AvionicsColors.Primary,
                                topLeft = Offset(pos.x - 4.5f, pos.y - 4.5f),
                                size = Size(9f, 9f)
                            )
                        }
                    }
                }
            }

            // Selected Target Telemetry Card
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Target: ${if (isUnknownConfirmed) "SANTA CLAUS" else contact.callsign}",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = AvionicsColors.OnSurface
                        )
                        Text(
                            text = "BRG %03d° · ALT %,d FT".format(contact.bearingDeg, contact.altitudeFt),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = AvionicsColors.Secondary
                        )
                    }
                    StatusBadge(
                        text = if (contact.isUnknown) {
                            if (isUnknownConfirmed) "SANTA CLAUS" else "NO SIGNAL"
                        } else {
                            "NORMAL"
                        },
                        isSuccess = !contact.isUnknown || isUnknownConfirmed
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val distVal = if (contact.isUnknown) state.targetDistanceNm else contact.distanceNm
                    RadarMetricCell("DISTANCE", "%.1f NM".format(distVal), AvionicsColors.Secondary, Modifier.weight(1f))
                    RadarMetricCell(
                        "SQUAWK",
                        contact.squawk,
                        if (contact.isUnknown && !isUnknownConfirmed) AvionicsColors.Tertiary else AvionicsColors.Primary,
                        Modifier.weight(1f)
                    )
                    RadarMetricCell(
                        "CLOSURE",
                        "%+d KT".format(contact.closureKt),
                        AvionicsColors.Primary,
                        Modifier.weight(1f)
                    )
                }

                Text(
                    text = statusText,
                    fontSize = 14.sp,
                    color = AvionicsColors.OnSurfaceVariant,
                    lineHeight = 20.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AvionicsSwitchButton(
                        label = buttonLabel,
                        onClick = {
                            if (!contact.isUnknown) {
                                onEvent(FlightEvent.SelectContact("unknown"))
                            } else {
                                onAdvanceIdentify()
                            }
                        },
                        containerColor = AvionicsColors.Secondary,
                        contentColor = AvionicsColors.OnSecondary,
                        borderColor = AvionicsColors.Secondary,
                        modifier = Modifier.weight(1f)
                    )
                    AvionicsSwitchButton(
                        label = "COCKPIT VIEW",
                        onClick = { onEvent(FlightEvent.Navigate(FlightScreen.COCKPIT)) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun RadarMetricCell(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(AvionicsColors.SurfaceLowest)
            .border(1.dp, AvionicsColors.OutlineVariant, RoundedCornerShape(4.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            color = AvionicsColors.OnSurfaceVariant
        )
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = valueColor
        )
    }
}
