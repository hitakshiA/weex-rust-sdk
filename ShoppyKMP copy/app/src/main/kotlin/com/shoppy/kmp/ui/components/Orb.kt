package com.shoppy.kmp.ui.components

import androidx.compose.animation.core.EaseInOut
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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class OrbState {
    IDLE,
    LISTENING,
    SPEAKING,
    CONNECTING
}

@Composable
fun Orb(
    state: OrbState,
    vadScore: Float = 0f,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "orb")

    // Pulse animation for listening state
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    // Wave animation for speaking state
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave"
    )

    // Rotation for connecting state
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    // Glow intensity based on VAD score
    val glowIntensity by animateFloatAsState(
        targetValue = when (state) {
            OrbState.LISTENING -> 0.5f + vadScore * 0.5f
            OrbState.SPEAKING -> 0.8f
            OrbState.CONNECTING -> 0.6f
            OrbState.IDLE -> 0.3f
        },
        animationSpec = tween(100),
        label = "glow"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val backgroundColor = MaterialTheme.colorScheme.background

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(160.dp)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onClick() }
    ) {
        Canvas(modifier = Modifier.size(160.dp)) {
            val center = Offset(size.width / 2, size.height / 2)
            val baseRadius = size.minDimension / 4

            // Draw outer glow rings
            val glowColor = primaryColor.copy(alpha = glowIntensity * 0.3f)
            for (i in 3 downTo 1) {
                val ringRadius = when (state) {
                    OrbState.LISTENING -> baseRadius * (1.2f + i * 0.15f) * pulseScale
                    OrbState.SPEAKING -> baseRadius * (1.2f + i * 0.15f + sin(wavePhase + i) * 0.1f)
                    else -> baseRadius * (1.2f + i * 0.15f)
                }
                drawCircle(
                    color = glowColor.copy(alpha = glowColor.alpha / (i + 1)),
                    radius = ringRadius,
                    center = center
                )
            }

            // Draw wave rings for speaking state
            if (state == OrbState.SPEAKING) {
                drawSpeakingWaves(center, baseRadius, wavePhase, primaryColor, vadScore)
            }

            // Draw connecting animation
            if (state == OrbState.CONNECTING) {
                drawConnectingRing(center, baseRadius, rotation, primaryColor)
            }

            // Draw main orb with gradient
            val scale = when (state) {
                OrbState.LISTENING -> pulseScale
                else -> 1f
            }

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = glowIntensity),
                        surfaceColor.copy(alpha = 0.8f),
                        backgroundColor.copy(alpha = 0.6f)
                    ),
                    center = center,
                    radius = baseRadius * scale
                ),
                radius = baseRadius * scale,
                center = center
            )

            // Inner glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0.8f),
                        primaryColor.copy(alpha = 0f)
                    ),
                    center = center,
                    radius = baseRadius * 0.6f * scale
                ),
                radius = baseRadius * 0.6f * scale,
                center = center
            )
        }
    }
}

private fun DrawScope.drawSpeakingWaves(
    center: Offset,
    baseRadius: Float,
    phase: Float,
    color: Color,
    vadScore: Float
) {
    val waveCount = 3
    val amplitude = baseRadius * 0.15f * (0.5f + vadScore * 0.5f)

    for (i in 0 until waveCount) {
        val waveRadius = baseRadius * (1.4f + i * 0.2f)
        val points = 60
        val path = androidx.compose.ui.graphics.Path()

        for (j in 0..points) {
            val angle = (j.toFloat() / points) * 2 * PI.toFloat()
            val waveOffset = sin(angle * 6 + phase + i * PI.toFloat() / 3) * amplitude
            val r = waveRadius + waveOffset
            val x = center.x + cos(angle) * r
            val y = center.y + sin(angle) * r

            if (j == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }
        path.close()

        drawPath(
            path = path,
            color = color.copy(alpha = 0.3f / (i + 1)),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
        )
    }
}

private fun DrawScope.drawConnectingRing(
    center: Offset,
    baseRadius: Float,
    rotation: Float,
    color: Color
) {
    val ringRadius = baseRadius * 1.3f
    val arcLength = 90f

    for (i in 0 until 4) {
        val startAngle = rotation + i * 90f
        drawArc(
            color = color.copy(alpha = 0.6f - i * 0.1f),
            startAngle = startAngle,
            sweepAngle = arcLength - i * 15f,
            useCenter = false,
            topLeft = Offset(center.x - ringRadius, center.y - ringRadius),
            size = androidx.compose.ui.geometry.Size(ringRadius * 2, ringRadius * 2),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
        )
    }
}
