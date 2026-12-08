package com.nighthaven.app.ui.overlay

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nighthaven.app.domain.engine.FrictionEngine
import com.nighthaven.app.domain.engine.MicroCardLibrary
import com.nighthaven.app.domain.model.EmotionTag
import com.nighthaven.app.domain.model.FrictionChallenge
import com.nighthaven.app.domain.model.FrictionTier
import com.nighthaven.app.domain.model.UsageIntention
import com.nighthaven.app.platform.AffectiveHapticsEngine
import com.nighthaven.app.platform.HapticIntensity
import com.nighthaven.app.ui.components.LivingFlameCanvas
import com.nighthaven.app.ui.theme.NightPalette
import kotlinx.coroutines.delay

@Composable
fun NightOverlayContent(
    appName: String,
    challenge: FrictionChallenge,
    isNightWindow: Boolean,
    flameWarmth: Int,
    hapticsEnabled: Boolean,
    haptics: AffectiveHapticsEngine,
    readCardIds: Set<String>,
    onChooseRetreat: (EmotionTag?) -> Unit,
    onChooseProceed: (EmotionTag?, Int) -> Unit
) {
    var secondsLeft by remember(challenge) { mutableIntStateOf(challenge.waitSeconds) }
    var selectedEmotion by remember { mutableStateOf<EmotionTag?>(null) }
    var selectedIntention by remember(isNightWindow) {
        mutableStateOf(if (isNightWindow) UsageIntention.MINDLESS else UsageIntention.QUICK_BREAK)
    }
    var studyTopic by remember { mutableStateOf("") }
    var showMicroCard by remember { mutableStateOf(false) }

    val mathInputs = remember(challenge) {
        mutableStateListOf<String>().apply {
            repeat(challenge.mathQuestions.size) { add("") }
        }
    }
    var phraseInput by remember(challenge) { mutableStateOf("") }

    val isInputTier = challenge.tier == FrictionTier.NIGHT_TIER_2_MATH ||
        challenge.tier == FrictionTier.NIGHT_TIER_3_SOBER_TYPING

    LaunchedEffect(challenge) {
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
    }

    LaunchedEffect(challenge, hapticsEnabled) {
        if (!hapticsEnabled) return@LaunchedEffect
        haptics.playWarmHeartbeat(HapticIntensity.BALANCED)
        delay(600L)
        while (secondsLeft > 0) {
            haptics.playInhaleWave(HapticIntensity.BALANCED)
            delay(4000L)
            if (secondsLeft <= 0) break
            haptics.playExhaleWave(HapticIntensity.BALANCED)
            delay(6000L)
        }
    }

    DisposableEffect(Unit) {
        onDispose { haptics.cancel() }
    }

    val dynamicGraceMinutes = FrictionEngine.computeGraceMinutes(selectedIntention, isNightWindow)
    val needsNightStudyTopic = FrictionEngine.requiresStudyTopic(selectedIntention, isNightWindow)
    val studyGoalValid = FrictionEngine.isStudyGoalValid(selectedIntention, isNightWindow, studyTopic)

    val challengePassed = studyGoalValid && when (challenge.tier) {
        FrictionTier.DAYTIME_GENTLE, FrictionTier.NIGHT_TIER_1_BREATH -> secondsLeft == 0
        FrictionTier.NIGHT_TIER_2_MATH ->
            secondsLeft == 0 && FrictionEngine.isMathSolved(challenge.mathQuestions, mathInputs)
        FrictionTier.NIGHT_TIER_3_SOBER_TYPING ->
            secondsLeft == 0 && FrictionEngine.isSoberPhraseMatched(challenge.requiredPhrase, phraseInput)
    }

    val recommendedCard = remember(selectedEmotion, readCardIds) {
        MicroCardLibrary.recommendForEmotion(selectedEmotion, readCardIds)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NightPalette.ObsidianBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Compact header on keyboard input tiers so challenge stays 100% visible above IME
        if (isInputTier) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LivingFlameCanvas(warmth = flameWarmth, size = 48.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = challenge.headline,
                        color = NightPalette.WarmLinen,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (secondsLeft > 0) "冷静倒计时 ${secondsLeft}s · 目标：$appName"
                        else "完成下方验证，或直接把今晚留给自己",
                        color = NightPalette.CandleAmber.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        } else {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "栖夜 · 深夜静默护栏",
                color = NightPalette.CandleAmber.copy(alpha = 0.8f),
                fontSize = 12.sp,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            LivingFlameCanvas(warmth = flameWarmth, size = 148.dp)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = challenge.headline,
                color = NightPalette.WarmLinen,
                fontSize = 21.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = challenge.subline,
                color = NightPalette.MutedAsh,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(22.dp))
        }

        // Priority #1 on Tier 2 & 3: Challenge Card right at top (never occluded by keyboard!)
        if (challenge.tier == FrictionTier.NIGHT_TIER_2_MATH) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(NightPalette.DeepSurface)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "前额叶唤醒心算（全对解锁）",
                    color = NightPalette.CandleAmber,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                challenge.mathQuestions.forEachIndexed { idx, q ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = q.prompt,
                            color = NightPalette.WarmLinen,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = mathInputs[idx],
                            onValueChange = { mathInputs[idx] = it.filter { c -> c.isDigit() } },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            placeholder = { Text("输入答案", color = NightPalette.MutedAsh) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NightPalette.CandleAmber,
                                unfocusedBorderColor = NightPalette.SubtleBorder,
                                focusedTextColor = NightPalette.WarmLinen,
                                unfocusedTextColor = NightPalette.WarmLinen
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (challenge.tier == FrictionTier.NIGHT_TIER_3_SOBER_TYPING) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(NightPalette.DeepSurface)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "强阻力清醒锁 · 请完整对照手打下方句子：",
                    color = NightPalette.GentleCoral,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(NightPalette.ElevatedCard)
                        .padding(12.dp)
                ) {
                    Text(
                        text = challenge.requiredPhrase,
                        color = NightPalette.WarmLinen,
                        fontSize = 16.sp,
                        lineHeight = 23.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                OutlinedTextField(
                    value = phraseInput,
                    onValueChange = { phraseInput = it },
                    placeholder = { Text("在此逐字输入上方清醒确认语…", color = NightPalette.MutedAsh) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NightPalette.CandleAmber,
                        unfocusedBorderColor = NightPalette.SubtleBorder,
                        focusedTextColor = NightPalette.WarmLinen,
                        unfocusedTextColor = NightPalette.WarmLinen
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Intent-Gated Dynamic Grace Selector (3m mindless / 10m break / 45m or 60m study)
        Text(
            text = "这次打开「$appName」的真实目的？",
            color = NightPalette.MutedAsh,
            fontSize = 12.sp,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val intentions = if (isNightWindow) {
                listOf(UsageIntention.MINDLESS, UsageIntention.QUICK_BREAK, UsageIntention.STUDY_45)
            } else {
                UsageIntention.entries
            }
            intentions.forEach { intent ->
                val selected = selectedIntention == intent
                val mins = FrictionEngine.computeGraceMinutes(intent, isNightWindow)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(
                            if (selected) NightPalette.CandleAmber.copy(alpha = 0.22f)
                            else NightPalette.DeepSurface
                        )
                        .clickable {
                            selectedIntention = intent
                            if (hapticsEnabled) haptics.playWarmHeartbeat(HapticIntensity.GENTLE)
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "${intent.label} · ${mins}m",
                        color = if (selected) NightPalette.CandleAmber else NightPalette.WarmLinen,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }

        if (needsNightStudyTopic) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = studyTopic,
                onValueChange = { studyTopic = it.take(30) },
                singleLine = true,
                placeholder = { Text("深夜学习防自欺：写下具体学什么（至少 3 字）", color = NightPalette.MutedAsh, fontSize = 12.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NightPalette.CalmSage,
                    unfocusedBorderColor = NightPalette.SubtleBorder,
                    focusedTextColor = NightPalette.WarmLinen,
                    unfocusedTextColor = NightPalette.WarmLinen
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Primary Retreat Button (always reachable!)
        Button(
            onClick = { onChooseRetreat(selectedEmotion) },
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
                text = "不看了，把今晚和明天的精力留给自己",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = { onChooseProceed(selectedEmotion, dynamicGraceMinutes) },
            enabled = challengePassed,
            shape = RoundedCornerShape(100.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            val label = when {
                secondsLeft > 0 -> "先跟掌心呼吸停一停（还剩 ${secondsLeft} 秒）"
                !studyGoalValid -> "请先写下 3 字以上具体学习主题"
                !challengePassed -> "完成上方清醒验证后才可放行"
                else -> "按「${selectedIntention.label}」放行 $dynamicGraceMinutes 分钟"
            }
            Text(
                text = label,
                color = if (challengePassed) NightPalette.MutedAsh else NightPalette.SubtleBorder,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Clean single-row emotion pills (no clutter)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EmotionTag.entries.take(4).forEach { tag ->
                val selected = selectedEmotion == tag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(
                            if (selected) NightPalette.CandleAmber.copy(alpha = 0.22f)
                            else NightPalette.DeepSurface
                        )
                        .clickable {
                            selectedEmotion = tag
                            if (hapticsEnabled) haptics.playWarmHeartbeat()
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = tag.label,
                        color = if (selected) NightPalette.CandleAmber else NightPalette.MutedAsh,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Subtle expandable micro-card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(NightPalette.DeepSurface)
                .clickable { showMicroCard = !showMicroCard }
                .padding(16.dp)
        ) {
            Column {
                Text(
                    text = if (showMicroCard) "${recommendedCard.category.label} · ${recommendedCard.title}"
                    else "读 1 分钟暗光卡片：${recommendedCard.title}",
                    color = NightPalette.CandleAmber,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                if (showMicroCard) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = recommendedCard.body,
                        color = NightPalette.WarmLinen.copy(alpha = 0.9f),
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "此刻微行动：${recommendedCard.microAction}",
                        color = NightPalette.CalmSage,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
