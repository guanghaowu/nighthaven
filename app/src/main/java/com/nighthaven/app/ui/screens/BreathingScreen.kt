package com.nighthaven.app.ui.screens

import androidx.compose.foundation.background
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
import com.nighthaven.app.platform.HapticIntensity
import com.nighthaven.app.ui.components.LivingFlameCanvas
import com.nighthaven.app.ui.theme.NightPalette
import kotlinx.coroutines.delay

@Composable
fun BreathingScreen(
    flameWarmth: Int,
    hapticsEnabled: Boolean,
    isActive: Boolean = true
) {
    val context = LocalContext.current
    val haptics = remember { AffectiveHapticsEngine(context) }

    var isRunning by remember { mutableStateOf(false) }
    var pureBlackDormMode by remember { mutableStateOf(false) }
    var intensity by remember { mutableStateOf(HapticIntensity.BALANCED) }
    var durationSeconds by remember { mutableIntStateOf(60) }
    var secondsLeft by remember { mutableIntStateOf(60) }
    var phaseText by remember { mutableStateOf("把手机稳稳握在掌心或轻贴胸口，闭眼跟随微震") }
    var completedMessage by remember { mutableStateOf<String?>(null) }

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
            if (hapticsEnabled) haptics.playWarmHeartbeat(intensity)
            NightHavenRepository.recordBreathingCompleted()
            completedMessage = "一轮掌心呼吸已完成，火苗暖意 +5%。现在可以安心闭眼睡了。"
            secondsLeft = durationSeconds
        }
    }

    LaunchedEffect(isRunning, hapticsEnabled, intensity) {
        if (!isRunning) {
            haptics.cancel()
            return@LaunchedEffect
        }
        while (isRunning && secondsLeft > 0) {
            phaseText = "吸气 4 秒 · 掌心温润震感渐强"
            if (hapticsEnabled) haptics.playInhaleWave(intensity)
            delay(4000L)
            if (!isRunning || secondsLeft <= 0) break
            phaseText = "吐气 6 秒 · 双肩下沉，震感渐弱"
            if (hapticsEnabled) haptics.playExhaleWave(intensity)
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
                    color = Color(0xFF3E3224),
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Light
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "纯黑宿舍模式 · 闭眼感受掌心微震 · 轻触屏幕退出",
                    color = Color(0xFF4B3F31),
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
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Intensity segmented pill (lets K70E user dial in exact tactile warmth)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "掌心触觉呼吸",
                color = NightPalette.WarmLinen,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(NightPalette.DeepSurface)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                HapticIntensity.entries.forEach { level ->
                    val selected = intensity == level
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(
                                if (selected) NightPalette.CandleAmber.copy(alpha = 0.22f)
                                else Color.Transparent
                            )
                            .clickable {
                                intensity = level
                                haptics.playWarmHeartbeat(level)
                            }
                            .padding(horizontal = 16.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "震感·${level.label}",
                            color = if (selected) NightPalette.CandleAmber else NightPalette.MutedAsh,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            LivingFlameCanvas(warmth = flameWarmth, size = 204.dp, isActive = isActive)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "${secondsLeft}s",
                color = NightPalette.WarmLinen,
                fontSize = 44.sp,
                fontWeight = FontWeight.ExtraLight
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = completedMessage ?: phaseText,
                color = if (completedMessage != null) NightPalette.CalmSage else NightPalette.MutedAsh,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                lineHeight = 21.sp
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!isRunning) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(60, 90, 180).forEach { sec ->
                        val selected = durationSeconds == sec
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(100.dp))
                                .background(
                                    if (selected) NightPalette.CandleAmber.copy(alpha = 0.2f)
                                    else NightPalette.DeepSurface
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
                                color = if (selected) NightPalette.CandleAmber else NightPalette.MutedAsh,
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
                shape = RoundedCornerShape(100.dp),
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
                    onClick = { haptics.playWarmHeartbeat(intensity) },
                    shape = RoundedCornerShape(100.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("试心跳微震", color = NightPalette.WarmLinen, fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = {
                        if (!isRunning) isRunning = true
                        pureBlackDormMode = true
                    },
                    shape = RoundedCornerShape(100.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("纯黑宿舍模式", color = NightPalette.CandleAmber, fontSize = 12.sp)
                }
            }
        }
    }
}
