package com.nadinee.santaforgothistransponder.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nadinee.santaforgothistransponder.domain.FlightScreen
import com.nadinee.santaforgothistransponder.ui.theme.AvionicsColors

@Composable
fun AvionicsStatusBar(
    title: String,
    dotColor: Color,
    trailing: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AvionicsColors.SurfaceLowest)
            .border(width = 1.dp, color = AvionicsColors.OutlineVariant)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = AvionicsColors.OnSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        trailing()
    }
}

@Composable
fun StatusBadge(
    text: String,
    isSuccess: Boolean
) {
    val bg = if (isSuccess) AvionicsColors.PrimaryContainer else AvionicsColors.ErrorContainer
    val fg = if (isSuccess) AvionicsColors.OnPrimaryContainer else AvionicsColors.OnErrorContainer
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
fun AvionicsSwitchButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = AvionicsColors.SurfaceHigh,
    contentColor: Color = AvionicsColors.OnSurface,
    borderColor: Color = AvionicsColors.OutlineVariant
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(4.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        border = BorderStroke(1.dp, borderColor),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun AttitudeIndicatorCanvas(
    pitchDeg: Float,
    rollDeg: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(42.dp)) {
        val r = size.minDimension / 2f
        val circlePath = Path().apply {
            addOval(androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height))
        }
        clipPath(circlePath) {
            rotate(degrees = rollDeg, pivot = center) {
                val shiftY = pitchDeg * 2f
                drawRect(
                    color = AvionicsColors.SkyTop,
                    topLeft = Offset(-r, -r + shiftY),
                    size = Size(size.width * 2f, r + r)
                )
                drawRect(
                    color = Color(0xFF5B3800),
                    topLeft = Offset(-r, r + shiftY),
                    size = Size(size.width * 2f, r * 2f)
                )
                drawLine(
                    color = Color.White,
                    start = Offset(-r, r + shiftY),
                    end = Offset(size.width + r, r + shiftY),
                    strokeWidth = 2f
                )
            }
        }
        val wingPath = Path().apply {
            moveTo(r * 0.6f, r)
            lineTo(r * 0.85f, r)
            lineTo(r, r * 1.15f)
            lineTo(r * 1.15f, r)
            lineTo(r * 1.4f, r)
        }
        drawPath(wingPath, color = AvionicsColors.ChristmasGold, style = Stroke(width = 3f))
        drawCircle(
            color = AvionicsColors.OutlineVariant,
            radius = r - 1f,
            style = Stroke(width = 2f)
        )
    }
}

@Composable
fun AvionicsBottomNav(
    currentScreen: FlightScreen,
    onSelect: (FlightScreen) -> Unit
) {
    val items = listOf(
        FlightScreen.COCKPIT to "COCKPIT",
        FlightScreen.RADAR to "RADAR",
        FlightScreen.FLIGHT_LOG to "FLIGHT LOG"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AvionicsColors.SurfaceLowest)
            .border(width = 1.dp, color = AvionicsColors.OutlineVariant)
    ) {
        items.forEach { (screen, label) ->
            val selected = currentScreen == screen
            val tint = if (selected) AvionicsColors.Primary else AvionicsColors.OnSurfaceVariant
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSelect(screen) }
                    .background(
                        if (selected) AvionicsColors.SurfaceLow.copy(alpha = 0.6f) else Color.Transparent
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(if (selected) AvionicsColors.Primary else Color.Transparent)
                )
                Text(
                    text = label,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = tint,
                    modifier = Modifier.padding(vertical = 16.dp),
                    maxLines = 1
                )
            }
        }
    }
}
