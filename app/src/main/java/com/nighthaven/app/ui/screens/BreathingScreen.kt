package com.nighthaven.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nighthaven.app.data.NightHavenRepository
import com.nighthaven.app.platform.AffectiveHapticsEngine
import com.nighthaven.app.ui.components.LivingFlameCanvas
import com.nighthaven.app.ui.theme.NightPalette
import kotlinx.coroutines.delay

/**
 * Full-screen Dorm-Safe Palm Haptic Breathing.
 * Uses Redmi K70E X-axis linear motor for eyes-closed tactile warmth (4s inhale swell / 6s exhale fade).
 */
@Composable
fun BreathingScreen(
    flameWarmth: Int,
    hapticsEnabled: Boolean
) {
    val context = LocalContext.current
    val haptics = remember { AffectiveHapticsEngine(context) }

    var isRunning by remember { mutableStateOf(false) }
    var pureBlackDormMode by remember { mutableStateOf(false) }
    var durationSeconds by remember { mutableIntStateOf(60) }
    var secondsLeft by remember { mutableIntStateOf(60) }
    var phaseText by remember { mutableStateOf("把手机握在掌心或轻贴胸口，闭眼即可") }
    var completedMessage by remember { mutableStateOf<String?>(null) }

    // Countdown loop
    LaunchedEffect(isRunning) {
        if (!isRunning) return@LaunchedEffect
        completedMessage = null
        while (isRunning && secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
        if (secondsLeft == 0 && isRunning) {
            isRunning = false
            haptics.cancel()
            if (hapticsEnabled) haptics.playWarmHeartbeat()
            NightHavenRepository.recordBreathingCompleted()
            completedMessage = "已完成一轮掌心呼吸，火苗暖意 +5%。现在可以安心放下手机睡了。"
            secondsLeft = durationSeconds
        }
    }

    // Synced 4s inhale / 6s exhale Affective Haptics loop
    LaunchedEffect(isRunning, hapticsEnabled) {
        if (!isRunning) {
            haptics.cancel()
            return@LaunchedEffect
        }
        while (isRunning && secondsLeft > 0) {
            phaseText = "缓缓吸气 4 秒…（感受掌心微震渐强）"
            if (hapticsEnabled) haptics.playInhaleWave()
            delay(4000L)
            if (!isRunning || secondsLeft <= 0) break
            phaseText = "慢慢吐气 6 秒…（双肩下沉，震动渐弱）"
            if (hapticsEnabled) haptics.playExhaleWave()
            delay(6000L)
        }
    }

    DisposableEffect(Unit) {
        onDispose { haptics.cancel() }
    }

    if (pureBlackDormMode && isRunning) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .clickable { pureBlackDormMode = false },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${secondsLeft}s",
                    color = Color(0xFF3A3024),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Light
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "纯黑宿舍模式 · 闭眼感受掌心微震 · 轻触屏幕退出纯黑",
                    color = Color(0xFF453B30),
                    fontSize = 12.sp
                )
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NightPalette.ObsidianBg)
            .padding(horizontal = 24.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "掌心触觉呼吸 · Affective Haptics",
                color = NightPalette.CandleAmber,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (haptics.hasAmplitudeControl())
                    "已检测到线性马达精细波形支持（红米 K70E 最佳体验）"
                else "当前设备使用标准静音微震模式",
                color = NightPalette.MutedAsh,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            LivingFlameCanvas(warmth = flameWarmth, size = 196.dp)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "${secondsLeft} 秒",
                color = NightPalette.WarmLinen,
                fontSize = 36.sp,
                fontWeight = FontWeight.Light
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = completedMessage ?: phaseText,
                color = if (completedMessage != null) NightPalette.CalmSage else NightPalette.WarmLinen.copy(alpha = 0.85f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                lineHeight = 21.sp
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Duration selector when idle
            if (!isRunning) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(60, 90, 180).forEach { sec ->
                        val selected = durationSeconds == sec
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) NightPalette.CandleAmber.copy(alpha = 0.2f)
                                    else NightPalette.DeepSurface
                                )
                                .border(
                                    1.dp,
                                    if (selected) NightPalette.CandleAmber else NightPalette.SubtleBorder,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    durationSeconds = sec
                                    secondsLeft = sec
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${sec} 秒",
                                color = if (selected) NightPalette.CandleAmber else NightPalette.WarmLinen,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    if (isRunning) {
                        isRunning = false
                        haptics.cancel()
                        phaseText = "已暂停，随时可以重新开始"
                    } else {
                        if (secondsLeft <= 0) secondsLeft = durationSeconds
                        isRunning = true
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = NightPalette.CandleAmber,
                    contentColor = Color(0xFF1A1208)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = if (isRunning) "暂停触觉呼吸" else "开始掌心触觉呼吸",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { haptics.playWarmHeartbeat() },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("试一下心跳微震", color = NightPalette.WarmLinen, fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = {
                        if (!isRunning) isRunning = true
                        pureBlackDormMode = true
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("纯黑宿舍闭眼模式", color = NightPalette.CandleAmber, fontSize = 12.sp)
                }
            }
        }
    }
}
