package com.logosforgestudios.rustudio.compose.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.logosforgestudios.rustudio.compose.theme.GothicCursiveFontFamily
import com.logosforgestudios.rustudio.compose.theme.GothicPalette
import kotlinx.coroutines.launch

@Composable
fun AnimatedCursiveHeader(
    projectCount: Int,
    modifier: Modifier = Modifier
) {
    val reveal = remember { Animatable(0f) }
    val rise = remember { Animatable(18f) }
    val ornamentScale = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            reveal.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1050, easing = FastOutSlowInEasing)
            )
        }
        launch {
            rise.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            ornamentScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 900, delayMillis = 240, easing = FastOutSlowInEasing)
            )
        }
    }

    val infinite = rememberInfiniteTransition(label = "cursive_shimmer")
    val shimmerX by infinite.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_sweep"
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            GothicPalette.SilverText.copy(alpha = 0.82f),
            GothicPalette.PureIvory,
            GothicPalette.SilverText.copy(alpha = 0.78f)
        ),
        start = Offset(shimmerX * 680f - 180f, 0f),
        end = Offset(shimmerX * 680f + 180f, 120f)
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Rustudio",
            style = TextStyle(
                fontFamily = GothicCursiveFontFamily,
                fontSize = 58.sp,
                lineHeight = 64.sp,
                brush = shimmerBrush
            ),
            modifier = Modifier
                .graphicsLayer {
                    translationY = rise.value
                }
                .drawWithContent {
                    clipRect(right = size.width * reveal.value) {
                        this@drawWithContent.drawContent()
                    }
                }
        )

        Spacer(modifier = Modifier.height(2.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth(0.72f)
                .height(14.dp)
                .alpha(ornamentScale.value)
        ) {
            val midY = size.height * 0.5f
            val midX = size.width * 0.5f
            val span = (size.width * 0.46f) * ornamentScale.value

            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, GothicPalette.SilverRim, GothicPalette.BoneWhite),
                    startX = midX - span,
                    endX = midX - 10f
                ),
                start = Offset(midX - span, midY),
                end = Offset(midX - 10f, midY),
                strokeWidth = 1.5f
            )
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(GothicPalette.BoneWhite, GothicPalette.SilverRim, Color.Transparent),
                    startX = midX + 10f,
                    endX = midX + span
                ),
                start = Offset(midX + 10f, midY),
                end = Offset(midX + span, midY),
                strokeWidth = 1.5f
            )

            val diamond = Path().apply {
                moveTo(midX, midY - 5.5f)
                lineTo(midX + 6.5f, midY)
                lineTo(midX, midY + 5.5f)
                lineTo(midX - 6.5f, midY)
                close()
            }
            drawPath(path = diamond, color = GothicPalette.BoneWhite)
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (projectCount == 1) "1 ARCHIVED WORKSPACE" else "$projectCount ARCHIVED WORKSPACES",
            style = MaterialTheme.typography.labelSmall,
            color = GothicPalette.AshMuted,
            modifier = Modifier.alpha(ornamentScale.value)
        )
    }
}
