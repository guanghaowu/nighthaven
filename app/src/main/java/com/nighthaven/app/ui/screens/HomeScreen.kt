package com.nighthaven.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.nighthaven.app.domain.engine.FlameCompanionEngine
import com.nighthaven.app.domain.engine.MicroCardLibrary
import com.nighthaven.app.domain.model.EmotionTag
import com.nighthaven.app.domain.model.NightHavenState
import com.nighthaven.app.platform.AffectiveHapticsEngine
import com.nighthaven.app.platform.HyperOsHealthStatus
import com.nighthaven.app.ui.components.LivingFlameCanvas
import com.nighthaven.app.ui.theme.NightPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    state: NightHavenState,
    health: HyperOsHealthStatus,
    isNightNow: Boolean,
    onOpenBreathing: () -> Unit,
    onOpenCardsWithEmotion: (EmotionTag) -> Unit,
    onOpenGuardSetup: () -> Unit
) {
    val context = LocalContext.current
    val haptics = remember { AffectiveHapticsEngine(context) }
    val greeting = remember(state.flame, isNightNow, state.lastEmotion) {
        FlameCompanionEngine.compassionateGreeting(state.flame, isNightNow, state.lastEmotion)
    }
    val recommendedCard = remember(state.lastEmotion, state.readCardIds) {
        MicroCardLibrary.recommendForEmotion(state.lastEmotion, state.readCardIds)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NightPalette.ObsidianBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top HyperOS Guard Status Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(NightPalette.DeepSurface)
                .border(1.dp, NightPalette.SubtleBorder, RoundedCornerShape(14.dp))
                .clickable { onOpenGuardSetup() }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (health.coreScore == 4) "澎湃 OS 守夜护栏已满配就绪"
                    else "澎湃 OS 防清后台体检：${health.coreScore}/4 项",
                    color = if (health.coreScore == 4) NightPalette.CalmSage else NightPalette.CandleAmber,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "深夜高危时段 ${state.settings.nightWindow.formattedRange()} · 点击配置",
                    color = NightPalette.MutedAsh,
                    fontSize = 11.sp
                )
            }
            Text(
                text = if (health.isNightLauncherDefault) "桌面接管中" else "去设置 →",
                color = NightPalette.WarmLinen.copy(alpha = 0.8f),
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Living Flame Companion
        LivingFlameCanvas(
            warmth = state.flame.warmth,
            size = 176.dp,
            modifier = Modifier.clickable {
                if (state.settings.hapticsEnabled) haptics.playWarmHeartbeat()
            }
        )
        Text(
            text = "${state.flame.stageName} · 暖意 ${state.flame.warmth}%",
            color = NightPalette.CandleAmber,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = greeting,
            color = NightPalette.WarmLinen.copy(alpha = 0.88f),
            fontSize = 14.sp,
            lineHeight = 21.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Quiet Metrics Strip (zero punitive streak reset)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricTile("今晚守住", "${state.flame.tonightResisted} 次", Modifier.weight(1f))
            MetricTile("累计拉回", "${state.flame.totalResisted} 次", Modifier.weight(1f))
            MetricTile("触觉呼吸", "${state.flame.totalBreathingSessions} 次", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Primary Silent Hardware Warmth Action
        Button(
            onClick = onOpenBreathing,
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
                text = "闭眼 · 60 秒掌心触觉呼吸（完全静音）",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Silent Emotion Check-in & Anti-Shame Repair
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(NightPalette.DeepSurface)
                .border(1.dp, NightPalette.SubtleBorder, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Text(
                text = "此刻不需要打字，点一下你最真实的状态：",
                color = NightPalette.WarmLinen,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "精准命名情绪本身就能让杏仁核安静下来；破功后点最后一项可立刻反羞耻修复。",
                color = NightPalette.MutedAsh,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EmotionTag.entries.forEach { tag ->
                    val isPostSlip = tag == EmotionTag.POST_SLIP_EMPTY
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isPostSlip) NightPalette.GentleCoral.copy(alpha = 0.14f)
                                else NightPalette.ElevatedCard
                            )
                            .border(
                                1.dp,
                                if (isPostSlip) NightPalette.GentleCoral.copy(alpha = 0.5f)
                                else NightPalette.SubtleBorder,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                if (state.settings.hapticsEnabled) haptics.playWarmHeartbeat()
                                NightHavenRepository.recordEmotionCheckIn(tag)
                                onOpenCardsWithEmotion(tag)
                            }
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = tag.label,
                            color = if (isPostSlip) NightPalette.GentleCoral else NightPalette.WarmLinen,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Tonight's Recommended Micro-Card preview
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(NightPalette.DeepSurface)
                .border(1.dp, NightPalette.SubtleBorder, RoundedCornerShape(18.dp))
                .clickable { onOpenCardsWithEmotion(state.lastEmotion ?: EmotionTag.LONELY) }
                .padding(16.dp)
        ) {
            Text(
                text = "今晚为你留的一张暗光微卡片 · ${recommendedCard.category.label}",
                color = NightPalette.CandleAmber,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = recommendedCard.title,
                color = NightPalette.WarmLinen,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = recommendedCard.summary,
                color = NightPalette.MutedAsh,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        }
    }
}

@Composable
private fun MetricTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(NightPalette.DeepSurface)
            .border(1.dp, NightPalette.SubtleBorder, RoundedCornerShape(14.dp))
            .padding(vertical = 12.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = value, color = NightPalette.WarmLinen, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = label, color = NightPalette.MutedAsh, fontSize = 11.sp)
    }
}
