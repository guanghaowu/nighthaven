package com.nighthaven.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.nighthaven.app.platform.AffectiveHapticsEngine
import com.nighthaven.app.platform.HapticIntensity
import com.nighthaven.app.ui.theme.NightPalette
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.random.Random

private val QUICK_WORRIES = listOf(
    "简历没回音，有点沮丧",
    "知识点没背完，心里紧绷",
    "宿舍太安静，有点孤单",
    "脑子超载，停不下来"
)

private data class EmberParticle(
    val startXFrac: Float,
    val speedY: Float,
    val swayAmp: Float,
    val swayFreq: Float,
    val phase: Float,
    val radiusDp: Float,
    val delayFrac: Float
)

/**
 * 10-second Silent Embodied Closure Ritual ("Burn-a-Worry") with real 24-particle
 * rising ember physics + thermal color cooling (white-gold -> amber -> deep ember)
 * synchronized with Redmi K70E's descending linear-motor exhale release wave.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BurnWorryDialog(
    hapticsEnabled: Boolean,
    haptics: AffectiveHapticsEngine,
    onWorryBurned: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var worryText by remember { mutableStateOf("") }
    var isBurning by remember { mutableStateOf(false) }

    val particles = remember {
        val rnd = Random(2026)
        List(26) {
            EmberParticle(
                startXFrac = 0.22f + rnd.nextFloat() * 0.56f,
                speedY = 0.65f + rnd.nextFloat() * 0.65f,
                swayAmp = 6f + rnd.nextFloat() * 14f,
                swayFreq = 3f + rnd.nextFloat() * 4f,
                phase = rnd.nextFloat() * 6.28f,
                radiusDp = 1.6f + rnd.nextFloat() * 2.8f,
                delayFrac = rnd.nextFloat() * 0.35f
            )
        }
    }

    val burnProgress by animateFloatAsState(
        targetValue = if (isBurning) 1f else 0f,
        animationSpec = tween(durationMillis = 1750, easing = LinearEasing),
        label = "burn_particles_progress"
    )

    val formAlpha = (1f - burnProgress * 1.6f).coerceIn(0f, 1f)

    LaunchedEffect(isBurning) {
        if (!isBurning) return@LaunchedEffect
        if (hapticsEnabled) haptics.playExhaleWave(HapticIntensity.DEEP)
        delay(1800L)
        onWorryBurned(worryText.ifBlank { "今日未名压力" })
    }

    Dialog(onDismissRequest = { if (!isBurning) onDismiss() }) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(NightPalette.DeepSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isBurning) "正在化作火星，飘散在夜色里…" else "睡前卸压 · 烧掉一件烦心事",
                    color = NightPalette.CandleAmber,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isBurning) "感受掌心渐弱的释压微震，今晚不用再扛着它睡了"
                    else "点一个或写半句话，把白天的沉重合上盖子。",
                    color = NightPalette.MutedAsh,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                LivingFlameCanvas(
                    warmth = if (isBurning) 100 else 72,
                    size = 116.dp,
                    isHugging = isBurning
                )

                Spacer(modifier = Modifier.height(10.dp))

                Column(modifier = Modifier.alpha(formAlpha)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        QUICK_WORRIES.forEach { preset ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(NightPalette.ElevatedCard)
                                    .clickable(enabled = !isBurning) { worryText = preset }
                                    .padding(horizontal = 11.dp, vertical = 7.dp)
                            ) {
                                Text(text = preset, color = NightPalette.WarmLinen, fontSize = 11.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = worryText,
                        onValueChange = { worryText = it.take(60) },
                        enabled = !isBurning,
                        singleLine = true,
                        placeholder = { Text("或者写下半句今天最压着你的事…", color = NightPalette.MutedAsh, fontSize = 12.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NightPalette.CandleAmber,
                            unfocusedBorderColor = NightPalette.SubtleBorder,
                            focusedTextColor = NightPalette.WarmLinen,
                            unfocusedTextColor = NightPalette.WarmLinen
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { isBurning = true },
                        enabled = worryText.isNotBlank() && !isBurning,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NightPalette.CandleAmber,
                            contentColor = Color(0xFF1A1208)
                        ),
                        shape = RoundedCornerShape(100.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("交给小火苗燃尽", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }

                    TextButton(
                        onClick = onDismiss,
                        enabled = !isBurning,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("先不写，待会儿再说", color = NightPalette.MutedAsh, fontSize = 12.sp)
                    }
                }
            }

            // Physics-driven rising ember particle layer
            if (isBurning && burnProgress > 0f) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val hotWhite = Color(0xFFFFF7E4)
                    val warmAmber = Color(0xFFF4B860)
                    val deepEmber = Color(0xFFD15B32)

                    particles.forEach { p ->
                        val localT = ((burnProgress - p.delayFrac) / (1f - p.delayFrac)).coerceIn(0f, 1f)
                        if (localT > 0f && localT < 1f) {
                            val startY = size.height * 0.72f
                            val y = startY - localT * size.height * 0.68f * p.speedY
                            val x = size.width * p.startXFrac +
                                sin(localT * p.swayFreq + p.phase) * p.swayAmp.dp.toPx()
                            val alpha = (1f - localT) * (if (localT < 0.15f) localT / 0.15f else 1f)
                            val color = if (localT < 0.35f) {
                                lerp(hotWhite, warmAmber, localT / 0.35f)
                            } else {
                                lerp(warmAmber, deepEmber, (localT - 0.35f) / 0.65f)
                            }
                            val radius = p.radiusDp.dp.toPx() * (1f - localT * 0.45f)
                            drawCircle(
                                color = color.copy(alpha = alpha.coerceIn(0f, 1f)),
                                radius = radius,
                                center = Offset(x, y)
                            )
                        }
                    }
                }
            }
        }
    }
}
