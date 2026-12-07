package com.nighthaven.app.ui.overlay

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
import com.nighthaven.app.platform.AffectiveHapticsEngine
import com.nighthaven.app.ui.components.LivingFlameCanvas
import com.nighthaven.app.ui.theme.NightPalette
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NightOverlayContent(
    appName: String,
    challenge: FrictionChallenge,
    flameWarmth: Int,
    hapticsEnabled: Boolean,
    haptics: AffectiveHapticsEngine,
    readCardIds: Set<String>,
    onChooseRetreat: (EmotionTag?) -> Unit,
    onChooseProceed: (EmotionTag?) -> Unit
) {
    var secondsLeft by remember(challenge) { mutableIntStateOf(challenge.waitSeconds) }
    var selectedEmotion by remember { mutableStateOf<EmotionTag?>(null) }
    var showMicroCard by remember { mutableStateOf(false) }

    val mathInputs = remember(challenge) {
        mutableStateListOf<String>().apply {
            repeat(challenge.mathQuestions.size) { add("") }
        }
    }
    var phraseInput by remember(challenge) { mutableStateOf("") }

    // Countdown timer
    LaunchedEffect(challenge) {
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
    }

    // Silent Affective Haptics breathing loop during countdown
    LaunchedEffect(challenge, hapticsEnabled) {
        if (!hapticsEnabled) return@LaunchedEffect
        haptics.playWarmHeartbeat()
        delay(600L)
        while (secondsLeft > 0) {
            haptics.playInhaleWave()
            delay(4000L)
            if (secondsLeft <= 0) break
            haptics.playExhaleWave()
            delay(6000L)
        }
    }

    DisposableEffect(Unit) {
        onDispose { haptics.cancel() }
    }

    val challengePassed = when (challenge.tier) {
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
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "栖夜 · 深夜静默护栏",
            color = NightPalette.CandleAmber.copy(alpha = 0.85f),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(10.dp))

        LivingFlameCanvas(warmth = flameWarmth, size = 128.dp)

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = challenge.headline,
            color = NightPalette.WarmLinen,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = challenge.subline,
            color = NightPalette.MutedAsh,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Quick silent emotion check-in (zero typing required)
        Text(
            text = "此刻最真实的底层感觉是？（轻点一下）",
            color = NightPalette.WarmLinen.copy(alpha = 0.8f),
            fontSize = 13.sp,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EmotionTag.entries.take(4).forEach { tag ->
                val selected = selectedEmotion == tag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selected) NightPalette.CandleAmber.copy(alpha = 0.22f)
                            else NightPalette.DeepSurface
                        )
                        .border(
                            1.dp,
                            if (selected) NightPalette.CandleAmber else NightPalette.SubtleBorder,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            selectedEmotion = tag
                            if (hapticsEnabled) haptics.playWarmHeartbeat()
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = tag.label,
                        color = if (selected) NightPalette.CandleAmber else NightPalette.WarmLinen,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Optional inline dark micro-card to replace the livestream urge immediately
        Spacer(modifier = Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(NightPalette.DeepSurface)
                .border(1.dp, NightPalette.SubtleBorder, RoundedCornerShape(16.dp))
                .clickable { showMicroCard = !showMicroCard }
                .padding(14.dp)
        ) {
            Column {
                Text(
                    text = if (showMicroCard) "▼ 暗光微卡片 · ${recommendedCard.category.label}"
                    else "▶ 用 1 分钟看一张写给此刻的暗光微卡片：${recommendedCard.title}",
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
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Tier 2 Math Puzzle Friction
        if (challenge.tier == FrictionTier.NIGHT_TIER_2_MATH) {
            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(NightPalette.ElevatedCard)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "前额叶唤醒题（全对才解锁放行）",
                    color = NightPalette.CandleAmber,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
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
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = mathInputs[idx],
                            onValueChange = { mathInputs[idx] = it.filter { c -> c.isDigit() } },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            placeholder = { Text("答案", color = NightPalette.MutedAsh) },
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
        }

        // Tier 3 Sober Typing Friction
        if (challenge.tier == FrictionTier.NIGHT_TIER_3_SOBER_TYPING) {
            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(NightPalette.ElevatedCard)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "强阻力清醒锁 · 请完整手打下方句子：",
                    color = NightPalette.GentleCoral,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = challenge.requiredPhrase,
                    color = NightPalette.WarmLinen,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
                OutlinedTextField(
                    value = phraseInput,
                    onValueChange = { phraseInput = it },
                    placeholder = { Text("在此逐字输入清醒确认语…", color = NightPalette.MutedAsh) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NightPalette.CandleAmber,
                        unfocusedBorderColor = NightPalette.SubtleBorder,
                        focusedTextColor = NightPalette.WarmLinen,
                        unfocusedTextColor = NightPalette.WarmLinen
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Primary warm action: Retreat & protect tonight
        Button(
            onClick = { onChooseRetreat(selectedEmotion) },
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
                text = "不看了，把今晚和明天的精力留给自己",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Secondary gated action: Proceed only after friction satisfied
        OutlinedButton(
            onClick = { onChooseProceed(selectedEmotion) },
            enabled = challengePassed,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            val label = when {
                secondsLeft > 0 -> "先跟掌心呼吸停一停（还剩 ${secondsLeft} 秒）"
                !challengePassed -> "完成上方清醒挑战后才可放行"
                else -> "仍要进入「$appName」（仅放行 ${challenge.graceMinutesIfProceed} 分钟）"
            }
            Text(
                text = label,
                color = if (challengePassed) NightPalette.MutedAsh else NightPalette.SubtleBorder,
                fontSize = 13.sp
            )
        }
    }
}
