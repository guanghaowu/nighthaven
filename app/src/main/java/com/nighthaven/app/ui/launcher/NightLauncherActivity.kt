package com.nighthaven.app.ui.launcher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import com.nighthaven.app.platform.HyperOsSurvivalHelper
import com.nighthaven.app.ui.components.LivingFlameCanvas
import com.nighthaven.app.ui.theme.NightHavenTheme
import com.nighthaven.app.ui.theme.NightPalette
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Optional Minimalist Night Launcher (HOME intent).
 * Key HyperOS breakthrough: Because this Activity IS the Home Launcher when selected,
 * Xiaomi's "Clear All Recents" CANNOT kill your night sanctuary.
 * Monitored entertainment apps (Bilibili, Douyin, TikTok) are intentionally omitted here.
 */
class NightLauncherActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NightHavenRepository.init(this)
        setContent {
            NightHavenTheme {
                NightLauncherScreen()
            }
        }
    }
}

private data class UtilityAppEntry(val packageName: String, val label: String)

@Composable
private fun NightLauncherScreen() {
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
            val launch = pm.getLaunchIntentForPackage(pkg) ?: return@mapNotNull null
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
            .padding(horizontal = 24.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val isDefaultLauncher = HyperOsSurvivalHelper.isNightLauncherDefaultHome(context)
        if (!isDefaultLauncher) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NightPalette.CandleAmber.copy(alpha = 0.15f))
                    .clickable { HyperOsSurvivalHelper.openDefaultHomeSettings(context) }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "当前为预览模式 · 点此将「栖夜·深夜桌面」设为默认桌面，解锁后就会自动直达这里 →",
                    color = NightPalette.CandleAmber,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
        Text(
            text = "栖夜 · 深夜极简桌面",
            color = NightPalette.CandleAmber.copy(alpha = 0.8f),
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = timeText,
            color = NightPalette.WarmLinen,
            fontSize = 48.sp,
            fontWeight = FontWeight.Light
        )
        Text(
            text = "娱乐与直播入口已折叠 · 清后台也不会关闭守护",
            color = NightPalette.MutedAsh,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(14.dp))
        LivingFlameCanvas(warmth = state.flame.warmth, size = 136.dp)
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
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("闭眼 · 60 秒掌心触觉呼吸", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }

        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "深夜白名单工具（仅保留必要联系与阅读）",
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
                        .clip(RoundedCornerShape(14.dp))
                        .background(NightPalette.DeepSurface)
                        .border(1.dp, NightPalette.SubtleBorder, RoundedCornerShape(14.dp))
                        .clickable {
                            context.packageManager.getLaunchIntentForPackage(app.packageName)?.let {
                                context.startActivity(it)
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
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
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("进入栖夜主页", color = NightPalette.WarmLinen, fontSize = 13.sp)
            }
            OutlinedButton(
                onClick = { HyperOsSurvivalHelper.openDefaultHomeSettings(context) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("切回小米桌面", color = NightPalette.MutedAsh, fontSize = 13.sp)
            }
        }
    }
}
