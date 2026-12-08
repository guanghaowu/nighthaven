package com.nighthaven.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nighthaven.app.platform.AffectiveHapticsEngine
import com.nighthaven.app.platform.HapticIntensity
import com.nighthaven.app.ui.theme.NightPalette
import kotlinx.coroutines.delay

/**
 * 10-Second Tactile Ignition "Aha Moment" Onboarding:
 * Instead of lecturing a new user with text walls, invites them to hold the dormant
 * ember for 1.8s -> feels 3 warm rising heartbeats via the linear motor -> flame awakens
 * with crescent eyes & golden glow -> then reveals the radical zero-network privacy promise.
 */
@Composable
fun OnboardingDialog(
    onCompleteGoGuard: () -> Unit,
    onCompleteStayHome: () -> Unit
) {
    val context = LocalContext.current
    val haptics = remember { AffectiveHapticsEngine(context) }

    var isHolding by remember { mutableStateOf(false) }
    var isIgnited by remember { mutableStateOf(false) }
    var holdProgress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isHolding, isIgnited) {
        if (!isHolding || isIgnited) {
            if (!isIgnited) holdProgress = 0f
            return@LaunchedEffect
        }
        val steps = 36
        for (i in 1..steps) {
            if (!isHolding) {
                holdProgress = 0f
                return@LaunchedEffect
            }
            holdProgress = i / steps.toFloat()
            if (i == 6) haptics.playWarmHeartbeat(HapticIntensity.GENTLE)
            if (i == 20) haptics.playWarmHeartbeat(HapticIntensity.BALANCED)
            if (i == steps) {
                haptics.playWarmHeartbeat(HapticIntensity.DEEP)
                isIgnited = true
            }
            delay(48L)
        }
    }

    val animatedProgress by animateFloatAsState(
        targetValue = if (isIgnited) 1f else holdProgress,
        animationSpec = tween(durationMillis = 120),
        label = "ignition_ring"
    )

    Dialog(
        onDismissRequest = { if (isIgnited) onCompleteStayHome() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF14110E),
                            NightPalette.ObsidianBg,
                            NightPalette.ObsidianBg
                        )
                    )
                )
                .padding(horizontal = 28.dp, vertical = 36.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isIgnited) "火种已点亮" else "栖夜 · NightHaven",
                    color = NightPalette.CandleAmber.copy(alpha = 0.85f),
                    fontSize = 13.sp,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isIgnited) "从今晚起，我替你守夜"
                    else "把手指按在火苗上 2 秒",
                    color = NightPalette.WarmLinen,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isIgnited) "不用说话，不评判你，只在深夜把你稳稳接住。"
                    else "闭上眼，感受掌心传来的第一下温暖心跳",
                    color = NightPalette.MutedAsh,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Interactive Ignition Flame with Progress Halo
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.pointerInput(isIgnited) {
                        detectTapGestures(
                            onPress = {
                                if (!isIgnited) {
                                    isHolding = true
                                    tryAwaitRelease()
                                    isHolding = false
                                }
                            }
                        )
                    }
                ) {
                    Canvas(modifier = Modifier.height(228.dp).fillMaxWidth()) {
                        val r = 104.dp.toPx()
                        val center = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(
                            color = NightPalette.SubtleBorder.copy(alpha = 0.45f),
                            radius = r,
                            center = center,
                            style = Stroke(width = 2.dp.toPx())
                        )
                        if (animatedProgress > 0f) {
                            drawArc(
                                color = NightPalette.CandleAmber,
                                startAngle = -90f,
                                sweepAngle = 360f * animatedProgress,
                                useCenter = false,
                                topLeft = Offset(center.x - r, center.y - r),
                                size = androidx.compose.ui.geometry.Size(r * 2, r * 2),
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }
                    LivingFlameCanvas(
                        warmth = if (isIgnited) 88 else if (isHolding) 68 else 32,
                        size = 186.dp,
                        isHugging = isHolding || isIgnited
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                if (!isIgnited) {
                    Text(
                        text = if (isHolding) "保持按住… 正在唤醒线性马达心跳" else "长按上方火苗，亲自感受一下它的温度",
                        color = if (isHolding) NightPalette.CandleAmber else NightPalette.MutedAsh,
                        fontSize = 13.sp
                    )
                }

                AnimatedVisibility(
                    visible = isIgnited,
                    enter = fadeIn(animationSpec = tween(450))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(NightPalette.DeepSurface)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "✓ 物理级零联网（未申请 INTERNET 权限）",
                                color = NightPalette.CalmSage,
                                fontSize = 12.sp
                            )
                            Text(
                                text = "✓ 无障碍仅看应用包名，绝不读取聊天与密码",
                                color = NightPalette.CalmSage,
                                fontSize = 12.sp
                            )
                            Text(
                                text = "✓ 绝不搞破功清零羞耻惩罚 · 开源可审计",
                                color = NightPalette.CalmSage,
                                fontSize = 12.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = onCompleteGoGuard,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NightPalette.CandleAmber,
                                contentColor = Color(0xFF1A1208)
                            ),
                            shape = RoundedCornerShape(100.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Text("花 30 秒开启守夜护栏", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = onCompleteStayHome,
                            shape = RoundedCornerShape(100.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Text("先进入首页", color = NightPalette.MutedAsh, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}
