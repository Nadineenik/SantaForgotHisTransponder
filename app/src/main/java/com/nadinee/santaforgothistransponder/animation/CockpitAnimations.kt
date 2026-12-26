package com.nadinee.santaforgothistransponder.animation

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State

@Composable
fun rememberRadarSweepAngle(paused: Boolean): State<Float> {
    val transition = rememberInfiniteTransition(label = "radar_sweep")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = if (paused) 0f else 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep_angle"
    )
}

@Composable
fun rememberCloudDriftOffset(paused: Boolean): State<Float> {
    val transition = rememberInfiniteTransition(label = "cloud_drift")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = if (paused) 0f else -160f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cloud_offset"
    )
}

@Composable
fun rememberAircraftBobOffset(paused: Boolean): State<Float> {
    val transition = rememberInfiniteTransition(label = "aircraft_bob")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = if (paused) 0f else 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2250, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob_offset"
    )
}

@Composable
fun rememberTargetBlinkAlpha(paused: Boolean): State<Float> {
    val transition = rememberInfiniteTransition(label = "target_blink")
    return transition.animateFloat(
        initialValue = 1f,
        targetValue = if (paused) 1f else 0.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blink_alpha"
    )
}
