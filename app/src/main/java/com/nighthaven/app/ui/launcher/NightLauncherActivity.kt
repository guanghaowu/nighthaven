package com.nighthaven.app.ui.launcher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nighthaven.app.MainActivity
import com.nighthaven.app.data.NightHavenRepository
import com.nighthaven.app.ui.components.LivingFlameCanvas
import com.nighthaven.app.ui.theme.NightHavenTheme
import com.nighthaven.app.ui.theme.NightPalette
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Minimalist Night Sanctuary screen.
 * Auto-opens on screen unlock (when enabled in OFF / NIGHT_ONLY / ALWAYS_ON)
 * while preserving Xiaomi HyperOS's native Full-Screen Gestures 100%.
 */
class NightLauncherActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NightHavenRepository.init(this)
        setContent {
            NightHavenTheme {
                NightSanctuaryScreen(onExitToXiaomiHome = { finish() })
            }
        }
    }
}

private data class UtilityAppEntry(val packageName: String, val label: String)

@Composable
private fun NightSanctuaryScreen(onExitToXiaomiHome: () -> Unit) {
    val context = LocalContext.current
    val state by NightHavenRepository.state.collectAsState()
    var timeText by remember { mutableStateOf(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))) }

    LaunchedEffect(Unit) {
        while (true) {
            timeText = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
            delay(15_000L)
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NightPalette.ObsidianBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "栖夜 · 极简沉浸桌面（全面屏手势模式）",
            color = NightPalette.CandleAmber.copy(alpha = 0.8f),
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = timeText,
            color = NightPalette.WarmLinen,
            fontSize = 52.sp,
            fontWeight = FontWeight.ExtraLight
        )
        Text(
            text = "解锁直达：${state.settings.unlockSanctuaryMode.label} · 娱乐流已隐藏",
            color = NightPalette.MutedAsh,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(14.dp))
        LivingFlameCanvas(warmth = state.flame.warmth, size = 140.dp)
        Text(
            text = "${state.flame.stageName} · 暖意 ${state.flame.warmth}%",
            color = NightPalette.CandleAmber,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = {
                val intent = Intent(context, MainActivity::class.java).apply {
                    putExtra("open_tab", "breathing")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                }
                context.startActivity(intent)
            },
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
            text = "我的极简白名单工具（在护栏页可自由增删）",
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
                        .clickable {
                            context.packageManager.getLaunchIntentForPackage(app.packageName)?.let {
                                context.startActivity(it)
                            }
                        }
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

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    val intent = Intent(context, MainActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    }
                    context.startActivity(intent)
                },
                shape = RoundedCornerShape(100.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("进入栖夜主页", color = NightPalette.WarmLinen, fontSize = 13.sp)
            }
            OutlinedButton(
                onClick = onExitToXiaomiHome,
                shape = RoundedCornerShape(100.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("返回小米桌面", color = NightPalette.MutedAsh, fontSize = 13.sp)
            }
        }
    }
}
