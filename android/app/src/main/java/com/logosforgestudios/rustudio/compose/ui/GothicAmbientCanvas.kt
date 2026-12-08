package com.logosforgestudios.rustudio.compose.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.logosforgestudios.rustudio.compose.theme.GothicPalette
import kotlin.math.PI
import kotlin.math.sin

private data class GothicMote(
    val xFrac: Float,
    val yOffset: Float,
    val radius: Float,
    val speed: Float,
    val alpha: Float,
    val phase: Float
)

@Composable
fun GothicAmbientCanvas(modifier: Modifier = Modifier) {
    val motes = remember {
        List(26) { i ->
            val seed = (i + 1) * 37
            GothicMote(
                xFrac = ((seed * 19) % 100) / 100f,
                yOffset = ((seed * 43) % 100) / 100f,
                radius = 1.2f + (i % 4) * 0.75f,
                speed = 0.45f + (i % 5) * 0.14f,
                alpha = 0.06f + (i % 4) * 0.045f,
                phase = (i * 0.85f)
            )
        }
    }
    val transition = rememberInfiniteTransition(label = "gothic_ambient")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mote_drift"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.05f,
        targetValue = 0.13f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "moon_glow"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(color = GothicPalette.VoidBlack)

        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = pulse),
                    GothicPalette.Obsidian.copy(alpha = 0.4f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.5f, size.height * 0.06f),
                radius = size.maxDimension * 0.65f
            )
        )

        for (m in motes) {
            val progress = (m.yOffset - drift * m.speed + 2f) % 1f
            val sway = sin((drift * 2f * PI + m.phase).toDouble()).toFloat() * 14f
            val cx = m.xFrac * size.width + sway
            val cy = progress * size.height
            val edgeFade = (1f - kotlin.math.abs(progress - 0.5f) * 2f).coerceIn(0f, 1f)
            drawCircle(
                color = GothicPalette.BoneWhite.copy(alpha = m.alpha * edgeFade),
                radius = m.radius * density,
                center = Offset(cx, cy)
            )
        }
    }
}
