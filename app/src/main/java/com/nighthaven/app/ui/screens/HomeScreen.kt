package com.nighthaven.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nighthaven.app.data.NightHavenRepository
import com.nighthaven.app.domain.engine.CompanionDialogueEngine
import com.nighthaven.app.domain.engine.MemoryCompanionEngine
import com.nighthaven.app.domain.engine.MicroCardLibrary
import com.nighthaven.app.domain.model.EmotionTag
import com.nighthaven.app.domain.model.NightHavenState
import com.nighthaven.app.platform.AffectiveHapticsEngine
import com.nighthaven.app.platform.HapticIntensity
import com.nighthaven.app.platform.HyperOsHealthStatus
import com.nighthaven.app.ui.components.BurnWorryDialog
import com.nighthaven.app.ui.components.LivingFlameCanvas
import androidx.compose.material3.OutlinedButton
import com.nighthaven.app.ui.theme.NightPalette
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    state: NightHavenState,
    health: HyperOsHealthStatus,
    isNightNow: Boolean,
    isActive: Boolean = true,
    onOpenBreathing: () -> Unit,
    onOpenCardsWithEmotion: (EmotionTag) -> Unit,
    onOpenGuardSetup: () -> Unit
) {
    val context = LocalContext.current
    val haptics = remember { AffectiveHapticsEngine(context) }
    var isHugging by remember { mutableStateOf(false) }
    var showBurnWorry by remember { mutableStateOf(false) }
    val weeklyInsight = remember(state.recentEvents) {
        MemoryCompanionEngine.computeWeeklyInsight(state.recentEvents)
    }
    var speechBubble by remember(state.recentEvents.size, state.lastEmotion, isNightNow) {
        mutableStateOf(
            MemoryCompanionEngine.memoryAwareGreeting(state, weeklyInsight, isNightNow)
        )
    }
    var postcardExpanded by remember { mutableStateOf(false) }

    if (showBurnWorry) {
        BurnWorryDialog(
            hapticsEnabled = state.settings.hapticsEnabled,
            haptics = haptics,
            onWorryBurned = { text ->
                NightHavenRepository.recordWorryReleased(text, state.lastEmotion)
                showBurnWorry = false
                speechBubble = "「$text」已经烧成火星啦。暖意 +3%，今晚安心睡吧。"
            },
            onDismiss = { showBurnWorry = false }
        )
    }

    val pendingPostcard = remember(state.pendingPostcardId) {
        CompanionDialogueEngine.findPostcard(state.pendingPostcardId)
    }
    val recommendedCard = remember(state.lastEmotion, state.readCardIds) {
        MicroCardLibrary.recommendForEmotion(state.lastEmotion, state.readCardIds)
    }

    // While user holds/hugs the flame, emit warm slow heartbeat pulses via K70E linear motor
    LaunchedEffect(isHugging, state.settings.hapticsEnabled) {
        if (!isHugging || !state.settings.hapticsEnabled) return@LaunchedEffect
        while (isHugging) {
            haptics.playWarmHeartbeat(HapticIntensity.BALANCED)
            delay(1100L)
        }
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
            // Minimalist top status pill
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

            Spacer(modifier = Modifier.height(16.dp))

            // Reactive Companion Speech Bubble
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(NightPalette.DeepSurface)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = if (isHugging) "正在抱抱你… 感受掌心慢慢传来的心跳吧" else speechBubble,
                    color = if (isHugging) NightPalette.CandleAmber else NightPalette.WarmLinen.copy(alpha = 0.92f),
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Interactive Living Flame (Tap = blink + talk, Hold = warm hug + crescent eyes + heartbeats!)
            LivingFlameCanvas(
                warmth = state.flame.warmth,
                size = 204.dp,
                isHugging = isHugging,
                isActive = isActive,
                modifier = Modifier.pointerInput(isNightNow, state.lastEmotion, state.settings.hapticsEnabled) {
                    detectTapGestures(
                        onTap = {
                            if (state.settings.hapticsEnabled) {
                                haptics.playWarmHeartbeat(HapticIntensity.GENTLE)
                            }
                            speechBubble = CompanionDialogueEngine.nextTapBubble(isNightNow, state.lastEmotion)
                        },
                        onPress = {
                            val pressStart = System.currentTimeMillis()
                            isHugging = true
                            tryAwaitRelease()
                            val heldMs = System.currentTimeMillis() - pressStart
                            isHugging = false
                            if (heldMs >= 450L) {
                                NightHavenRepository.recordHug()
                                speechBubble = CompanionDialogueEngine.nextHugBubble()
                            }
                        }
                    )
                }
            )

            Text(
                text = "${state.flame.stageName} · 暖意 ${state.flame.warmth}%",
                color = NightPalette.WarmLinen,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "轻点对话 · 长按抱抱它（已拥抱 ${state.flame.totalHugs} 次 · 守住 ${state.flame.totalResisted} 次）",
                color = NightPalette.MutedAsh,
                fontSize = 11.sp
            )

            // Night-Patrol Postcard (Finch-style bidirectional care loop!)
            if (pendingPostcard != null) {
                Spacer(modifier = Modifier.height(18.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(NightPalette.CandleAmber.copy(alpha = 0.13f))
                        .clickable { postcardExpanded = !postcardExpanded }
                        .padding(16.dp)
                ) {
                    Text(
                        text = if (postcardExpanded) "小火苗的夜巡纸条 · ${pendingPostcard.title}"
                        else "小火苗刚带回一张新纸条：${pendingPostcard.title}（点开读一读）",
                        color = NightPalette.CandleAmber,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (postcardExpanded) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = pendingPostcard.message,
                            color = NightPalette.WarmLinen.copy(alpha = 0.92f),
                            fontSize = 13.sp,
                            lineHeight = 21.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = pendingPostcard.signOff,
                            color = NightPalette.MutedAsh,
                            fontSize = 12.sp,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                if (state.settings.hapticsEnabled) {
                                    haptics.playWarmHeartbeat(HapticIntensity.BALANCED)
                                }
                                NightHavenRepository.collectPendingPostcard()
                                postcardExpanded = false
                                speechBubble = "纸条收好啦～ 今晚也请好好照顾自己。"
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NightPalette.CandleAmber,
                                contentColor = Color(0xFF1A1208)
                            ),
                            shape = RoundedCornerShape(100.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("摸摸头 · 收下这张纸条", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Primary Action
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

            Spacer(modifier = Modifier.height(10.dp))

            // Embodied Closure Ritual CTA
            OutlinedButton(
                onClick = { showBurnWorry = true },
                shape = RoundedCornerShape(100.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Text(
                    text = "睡前卸压 · 把今天压着你的一件事烧进火苗",
                    color = NightPalette.WarmLinen.copy(alpha = 0.88f),
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 7-Day Local Behavioral Attribution Card (pure on-device insight)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(NightPalette.DeepSurface)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "近 7 天本地行为归因（纯离线数据）",
                    color = NightPalette.CalmSage,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "守住冲动 ${weeklyInsight.resistedLast7Days} 次 · 守住率 ${weeklyInsight.successRatePercent}%",
                        color = NightPalette.WarmLinen,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "已卸压 ${weeklyInsight.worriesReleasedLast7Days} 次",
                        color = NightPalette.CandleAmber,
                        fontSize = 12.sp
                    )
                }
                val triggerLine = buildString {
                    append(weeklyInsight.topTriggerEmotion?.let { "主要诱因：${it.label}" } ?: "持续记录中，用满 3 晚即可浮现你的情绪规律")
                    weeklyInsight.peakRiskHour?.let { append(" · 高危时段 %02d:00".format(it)) }
                }
                Text(
                    text = triggerLine,
                    color = NightPalette.MutedAsh,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Clean Emotion Check-in Strip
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

            Spacer(modifier = Modifier.height(18.dp))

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
                    text = "${recommendedCard.category.label} · 已收藏 ${state.collectedPostcardIds.size}/${CompanionDialogueEngine.allPostcards.size} 张夜巡纸条",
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
