package com.nadinee.santaforgothistransponder.animation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.nadinee.santaforgothistransponder.domain.FlightStage
import com.nadinee.santaforgothistransponder.domain.SantaReaction
import com.nadinee.santaforgothistransponder.ui.theme.AvionicsColors

@Composable
fun SantaSleighLayer(
    stage: FlightStage,
    isNightMode: Boolean,
    isPaused: Boolean,
    reaction: SantaReaction,
    reindeerBoost: Boolean,
    onTapSanta: () -> Unit,
    modifier: Modifier = Modifier
) {
    val targetOffsetX = when (stage) {
        FlightStage.TAKEOFF, FlightStage.UNKNOWN_DETECTED -> -480f
        FlightStage.VISUAL_CONTACT -> 0f
        FlightStage.TRANSPONDER_CHECK -> 12f
        FlightStage.SANTA_INTERACTION -> if (reaction == SantaReaction.BOOST) 42f else 14f
        FlightStage.COMPLETED -> 520f
    }

    val targetAlpha = when (stage) {
        FlightStage.TAKEOFF, FlightStage.UNKNOWN_DETECTED, FlightStage.COMPLETED -> 0f
        else -> 1f
    }

    val animatedX by animateFloatAsState(
        targetValue = targetOffsetX,
        animationSpec = tween(
            durationMillis = if (stage == FlightStage.COMPLETED) 2200 else 1300,
            easing = FastOutSlowInEasing
        ),
        label = "sleigh_x"
    )
    val animatedAlpha by animateFloatAsState(
        targetValue = targetAlpha,
        animationSpec = tween(durationMillis = 800),
        label = "sleigh_alpha"
    )

    val inf = rememberInfiniteTransition(label = "sleigh_motion")
    val bobY by inf.animateFloat(
        initialValue = -6f,
        targetValue = if (isPaused) -6f else 6f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob_y"
    )
    val waveAngle by inf.animateFloat(
        initialValue = -8f,
        targetValue = if (isPaused) -8f else -34f,
        animationSpec = infiniteRepeatable(tween(680, easing = LinearEasing), RepeatMode.Reverse),
        label = "santa_wave"
    )
    val gallopShift by inf.animateFloat(
        initialValue = -3f,
        targetValue = if (isPaused) -3f else 3f,
        animationSpec = infiniteRepeatable(
            tween(if (reindeerBoost) 300 else 620, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "gallop"
    )
    val twinkle by inf.animateFloat(
        initialValue = 0.45f,
        targetValue = if (isPaused) 1f else 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Reverse),
        label = "twinkle"
    )

    val deerColor = if (isNightMode) Color(0xFF6C4A32) else Color(0xFF7D5538)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(130.dp)
            .graphicsLayer {
                translationX = animatedX
                translationY = bobY
                alpha = animatedAlpha
            }
            .clickable(enabled = targetAlpha > 0.5f, onClick = onTapSanta)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val sx = size.width / 390f
            val sy = size.height / 128f

            // Reins
            drawLine(
                color = AvionicsColors.ChristmasGold.copy(alpha = 0.85f),
                start = Offset(148f * sx, 56f * sy),
                end = Offset(324f * sx, 48f * sy),
                strokeWidth = 2f
            )

            // Contrail wake
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.55f)),
                    startX = 0f,
                    endX = 72f * sx
                ),
                start = Offset(0f, 92f * sy),
                end = Offset(72f * sx, 88f * sy),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )

            // Sleigh body
            val sleighPath = Path().apply {
                moveTo(68f * sx, 58f * sy)
                lineTo(148f * sx, 58f * sy)
                lineTo(160f * sx, 84f * sy)
                lineTo(78f * sx, 84f * sy)
                close()
            }
            drawPath(sleighPath, color = AvionicsColors.ChristmasRed)
            drawPath(sleighPath, color = AvionicsColors.ChristmasGold, style = Stroke(width = 2.5f))

            // Gold runner
            drawLine(
                color = AvionicsColors.ChristmasGold,
                start = Offset(66f * sx, 95f * sy),
                end = Offset(158f * sx, 95f * sy),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )

            // Twinkling fairy lights along sleigh
            listOf(80f, 98f, 116f, 134f, 150f).forEach { lx ->
                drawCircle(
                    color = Color(0xFFFDE68A).copy(alpha = twinkle),
                    radius = if (isNightMode) 5f else 3.5f,
                    center = Offset(lx * sx, 72f * sy)
                )
            }

            // Santa torso + head + waving arm
            drawRect(
                color = Color(0xFFB91C1C),
                topLeft = Offset(108f * sx, 42f * sy),
                size = Size(22f * sx, 22f * sy)
            )
            drawCircle(
                color = Color(0xFFFDE2C8),
                radius = 8f * sx,
                center = Offset(119f * sx, 34f * sy)
            )
            rotate(degrees = waveAngle, pivot = Offset(128f * sx, 46f * sy)) {
                drawLine(
                    color = Color(0xFFB91C1C),
                    start = Offset(128f * sx, 46f * sy),
                    end = Offset(140f * sx, 26f * sy),
                    strokeWidth = 5.5f,
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = Color.White,
                    radius = 3.5f * sx,
                    center = Offset(140f * sx, 26f * sy)
                )
            }

            // 4 articulated reindeer with glowing lead nose
            listOf(188f, 234f, 278f, 322f).forEachIndexed { idx, rx ->
                val yOffset = (if (idx % 2 == 0) gallopShift else -gallopShift) * sy
                val baseY = (58f - idx * 3f) * sy + yOffset
                drawOval(
                    color = deerColor,
                    topLeft = Offset((rx - 15f) * sx, baseY - 7f * sy),
                    size = Size(30f * sx, 14f * sy)
                )
                drawLine(
                    color = deerColor,
                    start = Offset((rx - 10f) * sx, baseY + 5f * sy),
                    end = Offset((rx - 15f) * sx, baseY + 18f * sy),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = deerColor,
                    start = Offset((rx + 10f) * sx, baseY + 5f * sy),
                    end = Offset((rx + 17f) * sx, baseY + 18f * sy),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
                // Head & Rudolph nose on lead deer
                drawCircle(
                    color = deerColor,
                    radius = 6f * sx,
                    center = Offset((rx + 18f) * sx, baseY - 10f * sy)
                )
                if (idx == 3) {
                    drawCircle(
                        color = Color(0xFFEF4444).copy(alpha = 0.35f * twinkle),
                        radius = 12f * sx,
                        center = Offset((rx + 25f) * sx, baseY - 9f * sy)
                    )
                    drawCircle(
                        color = Color(0xFFEF4444),
                        radius = 3.2f * sx,
                        center = Offset((rx + 25f) * sx, baseY - 9f * sy)
                    )
                }
            }
        }
    }
}
