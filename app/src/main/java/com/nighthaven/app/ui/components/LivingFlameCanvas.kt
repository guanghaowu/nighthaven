package com.nighthaven.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Organic breathing "守夜小火苗" visual companion.
 * Scales its glow radius & warmth gently with `warmth` (25..100).
 */
@Composable
fun LivingFlameCanvas(
    warmth: Int,
    size: Dp = 172.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "living_flame")
    val breath by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flame_breath"
    )
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ember_drift"
    )

    val warmthFactor = (warmth.coerceIn(25, 100) / 100f)

    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val maxR = this.size.minDimension / 2f

        // Outer ambient candlelight halo
        val haloR = maxR * (0.58f + 0.24f * warmthFactor + 0.14f * breath)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFF4B860).copy(alpha = 0.34f * warmthFactor + 0.10f),
                    Color(0xFFD98A4E).copy(alpha = 0.14f * warmthFactor),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = haloR
            ),
            radius = haloR,
            center = Offset(cx, cy)
        )

        // Breathing ripple ring
        val ringR = maxR * (0.44f + 0.18f * breath)
        drawCircle(
            color = Color(0xFFFFE6BF).copy(alpha = 0.22f + 0.16f * breath),
            radius = ringR,
            center = Offset(cx, cy),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        )

        // Teardrop warm candle flame
        val flameH = maxR * (0.52f + 0.18f * warmthFactor + 0.06f * breath)
        val flameW = flameH * 0.56f
        val sway = sin(drift) * maxR * 0.025f
        val topY = cy - flameH * 0.58f
        val bottomY = cy + flameH * 0.42f

        val outerFlame = Path().apply {
            moveTo(cx + sway, topY)
            cubicTo(
                cx + flameW * 0.85f, cy - flameH * 0.10f,
                cx + flameW * 0.72f, bottomY,
                cx, bottomY
            )
            cubicTo(
                cx - flameW * 0.72f, bottomY,
                cx - flameW * 0.85f, cy - flameH * 0.10f,
                cx + sway, topY
            )
            close()
        }
        drawPath(
            path = outerFlame,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFFF2D6),
                    Color(0xFFF4B860),
                    Color(0xFFD1783C)
                ),
                startY = topY,
                endY = bottomY
            )
        )

        // Bright inner flame core
        val innerH = flameH * 0.52f
        val innerW = flameW * 0.48f
        val innerTop = cy - innerH * 0.35f
        val innerBottom = bottomY - flameH * 0.08f
        val innerPath = Path().apply {
            moveTo(cx + sway * 0.5f, innerTop)
            cubicTo(
                cx + innerW, cy + innerH * 0.08f,
                cx + innerW * 0.7f, innerBottom,
                cx, innerBottom
            )
            cubicTo(
                cx - innerW * 0.7f, innerBottom,
                cx - innerW, cy + innerH * 0.08f,
                cx + sway * 0.5f, innerTop
            )
            close()
        }
        drawPath(
            path = innerPath,
            color = Color(0xFFFFFAF0).copy(alpha = 0.88f)
        )

        // Floating warm embers
        val emberCount = 5
        for (i in 0 until emberCount) {
            val angle = drift + i * (2f * PI.toFloat() / emberCount)
            val orbit = maxR * (0.62f + 0.10f * sin(angle * 2f))
            val ex = cx + cos(angle) * orbit
            val ey = cy + sin(angle) * orbit
            val alpha = 0.25f + 0.45f * ((sin(angle + breath * 2.5f) + 1f) / 2f)
            drawCircle(
                color = Color(0xFFFFEAC7).copy(alpha = alpha),
                radius = 2.dp.toPx(),
                center = Offset(ex, ey)
            )
        }
    }
}
