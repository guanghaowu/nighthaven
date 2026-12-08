package com.nighthaven.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Soulful, living "守夜小火苗" companion with subtle natural blinking,
 * warm happy crescent eyes (`^ ^`) while being hugged, and expanding golden aura.
 */
@Composable
fun LivingFlameCanvas(
    warmth: Int,
    size: Dp = 172.dp,
    isHugging: Boolean = false,
    isActive: Boolean = true,
    modifier: Modifier = Modifier
) {
    val breath: Float
    val drift: Float
    if (isActive) {
        val transition = rememberInfiniteTransition(label = "living_flame")
        val animatedBreath by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "flame_breath"
        )
        val animatedDrift by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ember_drift"
        )
        breath = animatedBreath
        drift = animatedDrift
    } else {
        // Zero GPU/CPU draw churn when tab is off-screen or app is paused
        breath = 0.35f
        drift = 0f
    }

    val hugScale by animateFloatAsState(
        targetValue = if (isHugging) 1.12f else 1.0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "hug_scale"
    )

    // Natural blinking every ~4.5 seconds (only while active)
    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(isActive) {
        if (!isActive) {
            isBlinking = false
            return@LaunchedEffect
        }
        while (true) {
            delay(4400L)
            isBlinking = true
            delay(150L)
            isBlinking = false
        }
    }

    val warmthFactor = (warmth.coerceIn(25, 100) / 100f)
    // Pre-allocated Path instances reused across frames for zero-GC 120Hz rendering
    val outerFlame = remember { Path() }
    val innerPath = remember { Path() }
    val eyePath = remember { Path() }

    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val maxR = this.size.minDimension / 2f

        // Outer ambient candlelight halo (expands warmly during Hold-to-Hug)
        val haloR = maxR * (0.58f + 0.22f * warmthFactor + 0.12f * breath) * hugScale
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFF4B860).copy(alpha = if (isHugging) 0.52f else 0.34f * warmthFactor + 0.10f),
                    Color(0xFFD98A4E).copy(alpha = if (isHugging) 0.24f else 0.14f * warmthFactor),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = haloR
            ),
            radius = haloR,
            center = Offset(cx, cy)
        )

        // Breathing ripple ring
        val ringR = maxR * (0.44f + 0.16f * breath) * hugScale
        drawCircle(
            color = Color(0xFFFFE6BF).copy(alpha = if (isHugging) 0.45f else 0.20f + 0.15f * breath),
            radius = ringR,
            center = Offset(cx, cy),
            style = Stroke(width = if (isHugging) 2.2.dp.toPx() else 1.5.dp.toPx(), cap = StrokeCap.Round)
        )

        // Teardrop warm candle flame body
        val flameH = maxR * (0.52f + 0.16f * warmthFactor + 0.05f * breath) * hugScale
        val flameW = flameH * 0.58f
        val sway = if (isHugging) 0f else sin(drift) * maxR * 0.025f
        val topY = cy - flameH * 0.56f
        val bottomY = cy + flameH * 0.44f

        outerFlame.reset()
        outerFlame.apply {
            moveTo(cx + sway, topY)
            cubicTo(
                cx + flameW * 0.88f, cy - flameH * 0.08f,
                cx + flameW * 0.74f, bottomY,
                cx, bottomY
            )
            cubicTo(
                cx - flameW * 0.74f, bottomY,
                cx - flameW * 0.88f, cy - flameH * 0.08f,
                cx + sway, topY
            )
            close()
        }
        drawPath(
            path = outerFlame,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFFF4DC),
                    Color(0xFFF4B860),
                    Color(0xFFD1783C)
                ),
                startY = topY,
                endY = bottomY
            )
        )

        // Bright inner flame core
        val innerH = flameH * 0.50f
        val innerW = flameW * 0.50f
        val innerTop = cy - innerH * 0.32f
        val innerBottom = bottomY - flameH * 0.08f
        innerPath.reset()
        innerPath.apply {
            moveTo(cx + sway * 0.5f, innerTop)
            cubicTo(
                cx + innerW, cy + innerH * 0.10f,
                cx + innerW * 0.7f, innerBottom,
                cx, innerBottom
            )
            cubicTo(
                cx - innerW * 0.7f, innerBottom,
                cx - innerW, cy + innerH * 0.10f,
                cx + sway * 0.5f, innerTop
            )
            close()
        }
        drawPath(
            path = innerPath,
            color = Color(0xFFFFFAF0).copy(alpha = 0.86f)
        )

        // Soulful minimalist eyes (Finch / Calcifer inspired) — only on sizes >= 80dp
        if (size >= 80.dp) {
            val eyeY = cy + flameH * 0.10f
            val eyeOffset = flameW * 0.24f
            val eyeColor = Color(0xFF2B1C10)
            val strokePx = (size.value * 0.016f).coerceIn(1.8f, 3.2f).dp.toPx()

            if (isHugging) {
                // Happy curved crescent eyes (^ ^) while hugged
                listOf(cx - eyeOffset, cx + eyeOffset).forEach { ex ->
                    val arcW = flameW * 0.12f
                    val arcH = flameH * 0.055f
                    eyePath.reset()
                    eyePath.moveTo(ex - arcW, eyeY)
                    eyePath.quadraticTo(ex, eyeY - arcH * 1.8f, ex + arcW, eyeY)
                    drawPath(
                        path = eyePath,
                        color = eyeColor,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                }
                // Warm rosy cheeks when hugged
                val cheekR = flameW * 0.09f
                drawCircle(
                    color = Color(0xFFE07A5F).copy(alpha = 0.45f),
                    radius = cheekR,
                    center = Offset(cx - eyeOffset * 1.45f, eyeY + flameH * 0.05f)
                )
                drawCircle(
                    color = Color(0xFFE07A5F).copy(alpha = 0.45f),
                    radius = cheekR,
                    center = Offset(cx + eyeOffset * 1.45f, eyeY + flameH * 0.05f)
                )
            } else if (isBlinking) {
                // Soft blink lines
                listOf(cx - eyeOffset, cx + eyeOffset).forEach { ex ->
                    val halfW = flameW * 0.09f
                    drawLine(
                        color = eyeColor,
                        start = Offset(ex - halfW, eyeY),
                        end = Offset(ex + halfW, eyeY),
                        strokeWidth = strokePx,
                        cap = StrokeCap.Round
                    )
                }
            } else {
                // Gentle round eyes with tiny light catchlight
                val eyeR = (flameW * 0.075f).coerceAtLeast(3f)
                listOf(cx - eyeOffset, cx + eyeOffset).forEach { ex ->
                    drawCircle(color = eyeColor, radius = eyeR, center = Offset(ex, eyeY))
                    drawCircle(
                        color = Color(0xFFFFFAF0),
                        radius = eyeR * 0.34f,
                        center = Offset(ex - eyeR * 0.28f, eyeY - eyeR * 0.28f)
                    )
                }
            }
        }

        // Floating warm embers
        val emberCount = 5
        for (i in 0 until emberCount) {
            val angle = drift + i * (2f * PI.toFloat() / emberCount)
            val orbit = maxR * (0.62f + 0.10f * sin(angle * 2f)) * hugScale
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
