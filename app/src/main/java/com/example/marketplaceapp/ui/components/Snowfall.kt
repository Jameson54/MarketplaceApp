package com.example.marketplaceapp.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset

@Composable
fun SnowfallBackground(
    modifier: Modifier = Modifier,
    flakeCount: Int = 18
) {
    val transition = rememberInfiniteTransition(label = "snowfall")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "snowfall-progress"
    )

    val flakeColor = MaterialTheme.colorScheme.onSurface

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        for (index in 0 until flakeCount) {
            val seed = (index * 37 % 101) / 101f
            val x = ((seed + index * 0.137f) % 1f) * width
            val speed = 0.65f + (index % 5) * 0.14f
            val y = ((progress * speed + index * 0.173f) % 1f) * height
            val radius = 1.5f + (index % 4) * 0.9f
            drawCircle(
                color = flakeColor.copy(alpha = 0.12f + (index % 3) * 0.05f),
                radius = radius,
                center = Offset(x, y)
            )
        }
    }
}
