package com.shoppy.kmp.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun PixelCanvas(
    vadScore: Float = 0f,
    isActive: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pixels")

    val time by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "time"
    )

    val backgroundColor = MaterialTheme.colorScheme.background
    val surfaceColor = MaterialTheme.colorScheme.surface
    val primaryColor = MaterialTheme.colorScheme.primary

    // Pre-generate random offsets for pixels
    val randomOffsets = remember {
        List(100) { Random.nextFloat() * 1000f }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val pixelSize = 8f
        val cols = (size.width / pixelSize).toInt()
        val rows = (size.height / pixelSize).toInt()
        val spacing = 4f

        // Draw background
        drawRect(color = backgroundColor)

        // Draw pixel grid
        for (row in 0 until rows step 3) {
            for (col in 0 until cols step 3) {
                val index = (row * cols + col) % randomOffsets.size
                val randomOffset = randomOffsets[index]

                // Calculate wave effect
                val distanceFromCenter = kotlin.math.sqrt(
                    ((col - cols / 2f) * (col - cols / 2f) +
                            (row - rows / 2f) * (row - rows / 2f)).toDouble()
                ).toFloat()

                val wave = sin((distanceFromCenter * 0.1f + time * 0.01f + randomOffset) * 0.1f)
                val intensity = if (isActive) {
                    (0.05f + wave * 0.03f + vadScore * 0.1f).coerceIn(0f, 0.3f)
                } else {
                    (0.02f + wave * 0.01f).coerceIn(0f, 0.1f)
                }

                // Determine pixel color
                val pixelColor = when {
                    isActive && vadScore > 0.5f && Random.nextFloat() < vadScore * 0.1f -> {
                        primaryColor.copy(alpha = intensity * 2)
                    }
                    Random.nextFloat() < intensity -> {
                        surfaceColor.copy(alpha = intensity)
                    }
                    else -> Color.Transparent
                }

                if (pixelColor != Color.Transparent) {
                    drawRect(
                        color = pixelColor,
                        topLeft = Offset(
                            col * pixelSize + spacing / 2,
                            row * pixelSize + spacing / 2
                        ),
                        size = Size(pixelSize - spacing, pixelSize - spacing)
                    )
                }
            }
        }

        // Draw scanlines effect
        for (y in 0 until size.height.toInt() step 4) {
            drawLine(
                color = backgroundColor.copy(alpha = 0.1f),
                start = Offset(0f, y.toFloat()),
                end = Offset(size.width, y.toFloat()),
                strokeWidth = 1f
            )
        }
    }
}
