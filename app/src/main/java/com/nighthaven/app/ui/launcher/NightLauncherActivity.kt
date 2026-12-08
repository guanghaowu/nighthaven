package com.nighthaven.app.ui.launcher

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nighthaven.app.MainActivity
import com.nighthaven.app.data.NightHavenRepository
import com.nighthaven.app.domain.model.UnlockSanctuaryMode
import com.nighthaven.app.platform.AffectiveHapticsEngine
import com.nighthaven.app.platform.HapticIntensity
import com.nighthaven.app.ui.components.LivingFlameCanvas
import com.nighthaven.app.ui.overlay.NightSanctuaryOverlayController
import com.nighthaven.app.ui.theme.NightHavenTheme
import com.nighthaven.app.ui.theme.NightPalette
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Thin trampoline & fallback host for the Ultra-Minimalist Sanctuary.
 *
 * When overlay permission is granted (the standard HyperOS setup), immediately delegates
 * to NightSanctuaryOverlayController (TYPE_APPLICATION_OVERLAY) and finishes with zero
 * Activity transition so Xiaomi Full-Screen Gestures stay 100% native with zero black screen.
 */
class NightLauncherActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NightHavenRepository.init(this)

        if (Settings.canDrawOverlays(this)) {
            NightSanctuaryOverlayController.show(this, fallbackToActivity = false)
            finish()
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
            return
        }

        NightHavenRepository.updateSettings { it.copy(sanctuaryLockActive = true) }

        setContent {
            NightHavenTheme {
                var backPressPulse by remember { mutableIntStateOf(0) }
                var visible by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) { visible = true }

                BackHandler(enabled = true) {
                    backPressPulse += 1
                }

                NightSanctuaryContent(
                    visible = visible,
                    backPressPulse = backPressPulse,
                    onOpenBreathing = {
                        val intent = Intent(this@NightLauncherActivity, MainActivity::class.java).apply {
                            putExtra("open_tab", "breathing")
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        }
                        runCatching { startActivity(intent) }
                        finish()
                    },
                    onOpenMainHome = {
                        val intent = Intent(this@NightLauncherActivity, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        }
                        runCatching { startActivity(intent) }
                        finish()
                    },
                    onLaunchUtilityApp = { pkg ->
                        packageManager.getLaunchIntentForPackage(pkg)?.let {
                            runCatching { startActivity(it) }
                        }
                    },
                    onConfirmedExit = {
                        NightHavenRepository.updateSettings { s ->
                            val nextMode = if (s.unlockSanctuaryMode == UnlockSanctuaryMode.ALWAYS_ON) {
                                UnlockSanctuaryMode.NIGHT_ONLY
                            } else {
                                s.unlockSanctuaryMode
                            }
                            s.copy(
                                sanctuaryLockActive = false,
                                unlockSanctuaryMode = nextMode
                            )
                        }
                        finish()
                    }
                )
            }
        }
    }
}

private data class UtilityAppEntry(val packageName: String, val label: String)

@Composable
fun NightSanctuaryContent(
    visible: Boolean = true,
    backPressPulse: Int = 0,
    onOpenBreathing: () -> Unit,
    onOpenMainHome: () -> Unit,
    onLaunchUtilityApp: (String) -> Unit,
    onConfirmedExit: () -> Unit
) {
    val context = LocalContext.current
    val haptics = remember { AffectiveHapticsEngine(context) }
    val state by NightHavenRepository.state.collectAsState()
    var timeText by remember { mutableStateOf(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))) }
    var showBackLockBanner by remember { mutableStateOf(false) }
    var isHoldingExit by remember { mutableStateOf(false) }

    // Smooth calm entrance (240ms) and exit (220ms) — never abruptly teleporting
    val containerAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (visible) 240 else 220,
            easing = FastOutSlowInEasing
        ),
        label = "sanctuary_alpha"
    )
    val contentScale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.96f,
        animationSpec = tween(
            durationMillis = if (visible) 240 else 220,
            easing = FastOutSlowInEasing
        ),
        label = "sanctuary_scale"
    )

    // Clear, calm visual & haptic feedback whenever Back swipe/press is trapped
    LaunchedEffect(backPressPulse) {
        if (backPressPulse <= 0) return@LaunchedEffect
        if (state.settings.hapticsEnabled) {
            haptics.playWarmHeartbeat(HapticIntensity.GENTLE)
        }
        showBackLockBanner = true
        delay(2600L)
        showBackLockBanner = false
    }

    // Hold-to-exit 1.5s deliberate safety hatch
    LaunchedEffect(isHoldingExit) {
        if (!isHoldingExit) return@LaunchedEffect
        delay(1500L)
        if (isHoldingExit) {
            if (state.settings.hapticsEnabled) haptics.playWarmHeartbeat(HapticIntensity.DEEP)
            onConfirmedExit()
        }
    }

    val exitProgress by animateFloatAsState(
        targetValue = if (isHoldingExit) 1f else 0f,
        animationSpec = tween(durationMillis = if (isHoldingExit) 1500 else 200),
        label = "exit_hold_progress"
    )

    // Align wakeups strictly to minute boundaries (4x fewer battery wakeups than 15s polling)
    LaunchedEffect(Unit) {
        while (true) {
            timeText = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
            val msIntoMinute = System.currentTimeMillis() % 60_000L
            delay((60_000L - msIntoMinute).coerceAtLeast(1000L))
        }
    }

    val utilityApps = remember(state.settings.pinnedUtilityPackages) {
        val pm = context.packageManager
        state.settings.pinnedUtilityPackages.mapNotNull { pkg ->
            pm.getLaunchIntentForPackage(pkg) ?: return@mapNotNull null
            val label = runCatching {
                pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
            }.getOrDefault(pkg)
            UtilityAppEntry(pkg, label)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = containerAlpha }
            .background(NightPalette.ObsidianBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = contentScale
                    scaleY = contentScale
                }
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "栖夜 · 极限极简桌面（全面屏手势完整保留）",
                color = NightPalette.CandleAmber.copy(alpha = 0.85f),
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = timeText,
                color = NightPalette.WarmLinen,
                fontSize = 54.sp,
                fontWeight = FontWeight.ExtraLight
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp),
                contentAlignment = Alignment.Center
            ) {
                if (!showBackLockBanner) {
                    Text(
                        text = "极限极简模式已锁定 · 滑动返回不会退出",
                        color = NightPalette.MutedAsh,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
                androidx.compose.animation.AnimatedVisibility(
                    visible = showBackLockBanner,
                    enter = fadeIn(animationSpec = tween(180)),
                    exit = fadeOut(animationSpec = tween(300))
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(NightPalette.CandleAmber.copy(alpha = 0.18f))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "极简守夜已锁定 · 长按右下角 1.5 秒退出",
                            color = NightPalette.CandleAmber,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            LivingFlameCanvas(warmth = state.flame.warmth, size = 140.dp)
            Text(
                text = "${state.flame.stageName} · 暖意 ${state.flame.warmth}%",
                color = NightPalette.CandleAmber,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = onOpenBreathing,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NightPalette.CandleAmber,
                    contentColor = Color(0xFF1A1208)
                ),
                shape = RoundedCornerShape(100.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("闭眼 · 60 秒掌心触觉呼吸", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "白名单工具（用完上滑回桌面也会自动回到这里）",
                color = NightPalette.MutedAsh,
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(utilityApps) { app ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(NightPalette.DeepSurface)
                            .clickable { onLaunchUtilityApp(app.packageName) }
                            .padding(horizontal = 18.dp, vertical = 15.dp)
                    ) {
                        Text(
                            text = app.label,
                            color = NightPalette.WarmLinen,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onOpenMainHome,
                    shape = RoundedCornerShape(100.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Text("进入栖夜主页", color = NightPalette.WarmLinen, fontSize = 13.sp)
                }

                // Deliberate 1.5s Hold-to-Exit button with amber fill bar
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(100.dp))
                        .background(NightPalette.DeepSurface)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    isHoldingExit = true
                                    tryAwaitRelease()
                                    isHoldingExit = false
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (exitProgress > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(exitProgress)
                                .align(Alignment.CenterStart)
                                .background(NightPalette.CandleAmber.copy(alpha = 0.35f))
                        )
                    }
                    Text(
                        text = if (isHoldingExit) "松手取消 · 保持按住…" else "长按退出极简",
                        color = if (isHoldingExit) NightPalette.CandleAmber else NightPalette.MutedAsh,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
