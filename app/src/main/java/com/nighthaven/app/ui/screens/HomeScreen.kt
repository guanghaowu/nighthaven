package com.nighthaven.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Brush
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF151210),
                        NightPalette.ObsidianBg,
                        NightPalette.ObsidianBg
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Minimalist top status pill (no heavy box border)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(NightPalette.DeepSurface)
                    .clickable { onOpenGuardSetup() }
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(
                            if (health.coreScore == 4) NightPalette.CalmSage
                            else NightPalette.CandleAmber
                        )
                )
                Text(
                    text = if (health.isNightLauncherDefault) "深夜桌面接管中 · ${state.settings.nightWindow.formattedRange()}"
                    else if (health.coreScore == 4) "澎湃护栏已就绪 · ${state.settings.nightWindow.formattedRange()}"
                    else "护栏体检 ${health.coreScore}/4 · 点击完善",
                    color = NightPalette.MutedAsh,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Hero Focal Point: Living Flame (tap for warm heartbeat!)
            LivingFlameCanvas(
                warmth = state.flame.warmth,
                size = 200.dp,
                modifier = Modifier.clickable {
                    if (state.settings.hapticsEnabled) haptics.playWarmHeartbeat()
                }
            )

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = state.flame.stageName,
                color = NightPalette.WarmLinen,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "暖意 ${state.flame.warmth}% · 今晚守住 ${state.flame.tonightResisted} 次 · 累计 ${state.flame.totalResisted} 次",
                color = NightPalette.CandleAmber.copy(alpha = 0.85f),
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = greeting,
                color = NightPalette.MutedAsh,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Single unmistakable Primary Action
            Button(
                onClick = onOpenBreathing,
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
                    text = "闭眼 · 掌心触觉呼吸",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Clean Emotion Check-in Strip (zero cluttered wrapper box)
            Text(
                text = "此刻最真实的感受（轻点即推荐微卡片）",
                color = NightPalette.MutedAsh,
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EmotionTag.entries.forEach { tag ->
                    val isPostSlip = tag == EmotionTag.POST_SLIP_EMPTY
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(
                                if (isPostSlip) NightPalette.GentleCoral.copy(alpha = 0.16f)
                                else NightPalette.DeepSurface
                            )
                            .clickable {
                                if (state.settings.hapticsEnabled) haptics.playWarmHeartbeat()
                                NightHavenRepository.recordEmotionCheckIn(tag)
                                onOpenCardsWithEmotion(tag)
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = tag.label,
                            color = if (isPostSlip) NightPalette.GentleCoral else NightPalette.WarmLinen,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Editorial Tonight's Micro-Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(NightPalette.DeepSurface)
                    .clickable { onOpenCardsWithEmotion(state.lastEmotion ?: EmotionTag.LONELY) }
                    .padding(18.dp)
            ) {
                Text(
                    text = recommendedCard.category.label,
                    color = NightPalette.CandleAmber,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = recommendedCard.title,
                    color = NightPalette.WarmLinen,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 22.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = recommendedCard.summary,
                    color = NightPalette.MutedAsh,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            }
        }
    }
}
