package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ai.AssistantActivityState
import com.example.ai.ConnectionState
import com.example.ui.theme.JarvisCrimson
import com.example.ui.theme.JarvisNeonRed
import com.example.ui.theme.JarvisStatusConnecting
import com.example.ui.theme.JarvisSteelBorder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Battery-friendly futuristic HUD core visualization.
 * Uses a single lightweight animation clock when active and calm ambient rings when idle.
 */
@Composable
fun JarvisCoreOrb(
    activityState: AssistantActivityState,
    connectionState: ConnectionState,
    modifier: Modifier = Modifier,
    size: Dp = 156.dp
) {
    val isActive = activityState == AssistantActivityState.THINKING ||
        activityState == AssistantActivityState.RESPONDING ||
        connectionState is ConnectionState.Connecting

    val transition = rememberInfiniteTransition(label = "jarvis_core_motion")

    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when {
                    activityState == AssistantActivityState.RESPONDING -> 950
                    activityState == AssistantActivityState.THINKING -> 1250
                    connectionState is ConnectionState.Connecting -> 1400
                    else -> 3200
                },
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "core_pulse"
    )

    val sweepAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isActive) 2200 else 14000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "core_sweep"
    )

    val coreColor = when {
        connectionState is ConnectionState.ConnectionFailed ||
            activityState == AssistantActivityState.ERROR -> JarvisNeonRed.copy(alpha = 0.72f)
        connectionState is ConnectionState.Connecting -> JarvisStatusConnecting
        activityState == AssistantActivityState.RESPONDING -> JarvisNeonRed
        else -> JarvisCrimson
    }

    val coreCd = stringResource(R.string.cd_jarvis_core)

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = coreCd },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val minDim = min(this.size.width, this.size.height)
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val outerRadius = minDim * 0.46f
            val midRadius = minDim * 0.35f
            val innerHexRadius = minDim * (0.20f + 0.025f * pulse)

            // Subtle ambient radial glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        coreColor.copy(alpha = if (isActive) 0.32f + 0.14f * pulse else 0.18f + 0.07f * pulse),
                        coreColor.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = minDim * 0.50f
                ),
                radius = minDim * 0.50f,
                center = center
            )

            // Outer technical track ring
            drawCircle(
                color = JarvisSteelBorder.copy(alpha = 0.75f),
                radius = outerRadius,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Active segmented scanning arcs
            val arcTopLeft = Offset(center.x - outerRadius, center.y - outerRadius)
            val arcSize = Size(outerRadius * 2f, outerRadius * 2f)
            val arcStroke = Stroke(width = if (isActive) 3.dp.toPx() else 2.dp.toPx(), cap = StrokeCap.Round)

            drawArc(
                color = coreColor,
                startAngle = sweepAngle,
                sweepAngle = if (isActive) 78f else 48f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = arcStroke
            )
            drawArc(
                color = coreColor.copy(alpha = 0.45f),
                startAngle = sweepAngle + 180f,
                sweepAngle = if (isActive) 56f else 32f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = arcStroke
            )

            // Middle geometric hexagon outline
            drawHexagon(
                center = center,
                radius = midRadius,
                color = coreColor.copy(alpha = 0.40f + 0.25f * pulse),
                strokeWidth = 1.5.dp.toPx()
            )

            // Inner glowing core hexagon
            drawHexagonFilled(
                center = center,
                radius = innerHexRadius,
                brush = Brush.radialGradient(
                    colors = listOf(
                        JarvisNeonRed.copy(alpha = 0.85f),
                        coreColor.copy(alpha = 0.45f),
                        Color(0xFF1A0507)
                    ),
                    center = center,
                    radius = innerHexRadius * 1.25f
                )
            )
            drawHexagon(
                center = center,
                radius = innerHexRadius,
                color = if (isActive) JarvisNeonRed else coreColor.copy(alpha = 0.9f),
                strokeWidth = 2.dp.toPx()
            )

            // Precision center dot
            drawCircle(
                color = Color.White.copy(alpha = 0.85f + 0.15f * pulse),
                radius = minDim * 0.032f,
                center = center
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHexagon(
    center: Offset,
    radius: Float,
    color: Color,
    strokeWidth: Float
) {
    val path = createHexPath(center, radius)
    drawPath(path = path, color = color, style = Stroke(width = strokeWidth))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHexagonFilled(
    center: Offset,
    radius: Float,
    brush: Brush
) {
    val path = createHexPath(center, radius)
    drawPath(path = path, brush = brush)
}

private fun createHexPath(center: Offset, radius: Float): Path {
    return Path().apply {
        for (i in 0 until 6) {
            val angleRad = (60.0 * i - 30.0) * PI / 180.0
            val x = center.x + (radius * cos(angleRad)).toFloat()
            val y = center.y + (radius * sin(angleRad)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
}
