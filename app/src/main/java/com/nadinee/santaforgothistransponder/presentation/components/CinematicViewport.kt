package com.nadinee.santaforgothistransponder.presentation.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.nadinee.santaforgothistransponder.R
import com.nadinee.santaforgothistransponder.domain.CinematicShot
import com.nadinee.santaforgothistransponder.ui.theme.AvionicsColors

@Composable
fun CinematicViewport(
    shot: CinematicShot,
    isNightMode: Boolean,
    isPaused: Boolean,
    onTapSanta: () -> Unit,
    modifier: Modifier = Modifier,
    overlayContent: @Composable BoxScope.() -> Unit
) {
    val inf = rememberInfiniteTransition(label = "cinematic_cam")

    val zoom by inf.animateFloat(
        initialValue = when (shot) {
            CinematicShot.DISTANT -> 1.02f
            CinematicShot.PIROUETTE -> 1.06f
            CinematicShot.CLOSE_PASS -> 1.05f
            CinematicShot.CLIMB_AWAY -> 1.03f
            else -> 1.0f
        },
        targetValue = if (isPaused) 1.0f else when (shot) {
            CinematicShot.CALM, CinematicShot.FINALE -> 1.07f
            CinematicShot.DISTANT -> 1.22f
            CinematicShot.PARALLEL -> 1.15f
            CinematicShot.PIROUETTE -> 1.22f
            CinematicShot.CLOSE_PASS -> 1.24f
            CinematicShot.THUMBS_UP -> 1.11f
            CinematicShot.CLIMB_AWAY -> 1.19f
        },
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cam_zoom"
    )

    val bankAngle by inf.animateFloat(
        initialValue = when (shot) {
            CinematicShot.PIROUETTE -> -4.5f
            CinematicShot.CLOSE_PASS -> -1.6f
            CinematicShot.CLIMB_AWAY -> -1.5f
            else -> -0.5f
        },
        targetValue = if (isPaused) 0f else when (shot) {
            CinematicShot.PIROUETTE -> 3.2f
            CinematicShot.CLOSE_PASS -> 1.4f
            CinematicShot.CLIMB_AWAY -> 2.4f
            else -> 0.6f
        },
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cam_bank"
    )

    val shakeX by inf.animateFloat(
        initialValue = if (shot == CinematicShot.PIROUETTE || shot == CinematicShot.CLOSE_PASS) -2.5f else 0f,
        targetValue = if (isPaused) 0f else if (shot == CinematicShot.PIROUETTE || shot == CinematicShot.CLOSE_PASS) 2.5f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 190, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wake_shake"
    )

    val streakProgress by inf.animateFloat(
        initialValue = 1.2f,
        targetValue = if (isPaused) 1.2f else -0.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "speed_streak"
    )

    val sparkleAlpha by inf.animateFloat(
        initialValue = 0.2f,
        targetValue = if (isPaused) 0.5f else 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sparkle_alpha"
    )

    Box(
        modifier = modifier
            .background(AvionicsColors.InstrumentBezel)
            .clickable(enabled = shot != CinematicShot.CALM && shot != CinematicShot.FINALE) {
                onTapSanta()
            }
    ) {
        Crossfade(
            targetState = shot to isNightMode,
            animationSpec = tween(durationMillis = 600),
            label = "shot_crossfade"
        ) { (currentShot, night) ->
            val resId = when (currentShot) {
                CinematicShot.CALM, CinematicShot.FINALE ->
                    if (night) R.drawable.santa_cockpit_night else R.drawable.santa_cockpit_day
                CinematicShot.DISTANT -> R.drawable.santa_distant_approach
                CinematicShot.PARALLEL ->
                    if (night) R.drawable.santa_cockpit_parallel_night else R.drawable.santa_cockpit_parallel
                CinematicShot.PIROUETTE -> R.drawable.santa_pirouette_bank
                CinematicShot.CLOSE_PASS -> R.drawable.santa_close_encounter
                CinematicShot.THUMBS_UP -> R.drawable.santa_thumbs_up_close
                CinematicShot.CLIMB_AWAY -> R.drawable.santa_climb_away
            }

            Image(
                painter = painterResource(id = resId),
                contentDescription = currentShot.label,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = zoom
                        scaleY = zoom
                        rotationZ = bankAngle
                        translationX = shakeX
                    }
            )
        }

        // Subtle night tint wash for daylight maneuver shots in Night Mode
        val needsNightWash = isNightMode &&
                shot != CinematicShot.CALM &&
                shot != CinematicShot.PARALLEL &&
                shot != CinematicShot.FINALE
        if (needsNightWash) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF071329).copy(alpha = 0.52f),
                                Color(0xFF0B2038).copy(alpha = 0.25f),
                                Color(0xFF040914).copy(alpha = 0.45f)
                            )
                        )
                    )
            )
        }

        // Airflow speed streaks during pirouette / wingtip close pass / climb
        if (shot == CinematicShot.PIROUETTE || shot == CinematicShot.CLOSE_PASS || shot == CinematicShot.CLIMB_AWAY) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawLine(
                    color = Color.White.copy(alpha = 0.55f),
                    start = Offset(w * streakProgress, h * 0.24f),
                    end = Offset(w * streakProgress + 110f, h * 0.24f),
                    strokeWidth = 2.5f
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.4f),
                    start = Offset(w * ((streakProgress + 0.45f) % 1.4f), h * 0.48f),
                    end = Offset(w * ((streakProgress + 0.45f) % 1.4f) + 140f, h * 0.48f),
                    strokeWidth = 3f
                )
                drawLine(
                    color = AvionicsColors.SkyHorizon.copy(alpha = 0.55f),
                    start = Offset(w * ((streakProgress + 0.78f) % 1.4f), h * 0.68f),
                    end = Offset(w * ((streakProgress + 0.78f) % 1.4f) + 90f, h * 0.68f),
                    strokeWidth = 2f
                )
            }
        }

        // Golden stardust sparkles during climb away & finale
        if (shot == CinematicShot.CLIMB_AWAY || shot == CinematicShot.FINALE) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val pts = listOf(0.42f to 0.52f, 0.54f to 0.44f, 0.66f to 0.36f, 0.72f to 0.28f, 0.58f to 0.58f)
                pts.forEach { (px, py) ->
                    drawCircle(
                        color = AvionicsColors.ChristmasGold.copy(alpha = sparkleAlpha * 0.45f),
                        radius = 12f,
                        center = Offset(size.width * px, size.height * py)
                    )
                    drawCircle(
                        color = AvionicsColors.ChristmasGold.copy(alpha = sparkleAlpha),
                        radius = 4f,
                        center = Offset(size.width * px, size.height * py)
                    )
                }
            }
        }

        // Top & bottom scrim for crisp HUD contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.48f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.38f)
                        )
                    )
                )
        )

        overlayContent()
    }
}
