package com.nighthaven.app.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nighthaven.app.data.NightHavenRepository
import com.nighthaven.app.domain.model.NightHavenState
import com.nighthaven.app.domain.model.NightWindow
import com.nighthaven.app.platform.HyperOsHealthStatus
import com.nighthaven.app.platform.HyperOsSurvivalHelper
import com.nighthaven.app.ui.launcher.NightLauncherActivity
import com.nighthaven.app.ui.overlay.NightOverlayController
import com.nighthaven.app.ui.theme.NightPalette

private val PRESET_APPS = listOf(
    "tv.danmaku.bili" to "哔哩哔哩 (B站)",
    "com.ss.android.ugc.aweme" to "抖音",
    "com.zhiliaoapp.musically" to "TikTok",
    "com.xingin.xhs" to "小红书",
    "com.smile.gifmaker" to "快手"
)

private val NIGHT_WINDOW_PRESETS = listOf(
    NightWindow(22, 30, 2, 30),
    NightWindow(23, 0, 3, 0),
    NightWindow(22, 0, 6, 0)
)

@Composable
fun GuardSetupScreen(
    state: NightHavenState,
    health: HyperOsHealthStatus,
    onRefreshHealth: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NightPalette.ObsidianBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "硬核守夜护栏 · 澎湃 OS 专项配置",
            color = NightPalette.WarmLinen,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )

        // Master Switch + Haptics Switch
        SectionCard(title = "核心开关") {
            ToggleRow(
                title = "启用深夜护栏拦截",
                subtitle = "开启后监测下方选中的直播/短视频应用",
                checked = state.settings.guardEnabled,
                onCheckedChange = { enabled ->
                    NightHavenRepository.updateSettings { it.copy(guardEnabled = enabled) }
                }
            )
            ToggleRow(
                title = "开启线性马达掌心触觉呼吸",
                subtitle = "完全静音，用红米 K70E 线性马达模拟呼吸起伏",
                checked = state.settings.hapticsEnabled,
                onCheckedChange = { enabled ->
                    NightHavenRepository.updateSettings { it.copy(hapticsEnabled = enabled) }
                }
            )
        }

        // HyperOS 4-Step Anti-Kill Wizard
        SectionCard(title = "红米 K70E 澎湃 OS 防清后台 4 步体检（${health.coreScore}/4）") {
            Text(
                text = "为什么以前一键清后台就会失效？因为澎湃 OS 清理未加锁应用会触发强杀并撤销无障碍权限。按顺序完成以下 4 步即可稳如磐石：",
                color = NightPalette.MutedAsh,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            CheckStepRow(
                title = "1. 开启悬浮窗权限",
                done = health.overlayEnabled,
                actionLabel = "去开启",
                onClick = { HyperOsSurvivalHelper.openOverlaySettings(context) }
            )
            CheckStepRow(
                title = "2. 开启「栖夜深夜守护服务」无障碍",
                done = health.accessibilityEnabled,
                actionLabel = "去开启",
                onClick = { HyperOsSurvivalHelper.openAccessibilitySettings(context) }
            )
            CheckStepRow(
                title = "3. 电池无限制 + 澎湃自启动",
                done = health.batteryUnrestricted,
                actionLabel = "去设置",
                onClick = {
                    HyperOsSurvivalHelper.openBatterySettings(context)
                }
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { HyperOsSurvivalHelper.openXiaomiAutostartSettings(context) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("直达小米自启动管理", color = NightPalette.WarmLinen, fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = onRefreshHealth,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("刷新体检", color = NightPalette.CandleAmber, fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            ToggleRow(
                title = "4. 我已在多任务界面长按「栖夜」点了小锁图标",
                subtitle = "最关键一步！加锁后点击一键清理也不会杀死栖夜",
                checked = state.settings.hyperOsRecentsLockedConfirmed,
                onCheckedChange = { confirmed ->
                    NightHavenRepository.updateSettings { it.copy(hyperOsRecentsLockedConfirmed = confirmed) }
                }
            )
        }

        // Optional Minimalist Night Launcher
        SectionCard(title = "终极防绕过：可选「深夜极简桌面」") {
            Text(
                text = if (health.isNightLauncherDefault)
                    "当前已设为系统默认桌面：一键清后台也绝不会退出守护，娱乐入口已隐藏。"
                else
                    "如果仍担心自己清后台，可将「栖夜·深夜桌面」设为默认桌面（白天随时可一键切回小米桌面）。",
                color = NightPalette.MutedAsh,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { HyperOsSurvivalHelper.openDefaultHomeSettings(context) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NightPalette.CandleAmber,
                        contentColor = Color(0xFF1A1208)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("切换默认桌面", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = {
                        context.startActivity(Intent(context, NightLauncherActivity::class.java))
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("直接预览深夜桌面", color = NightPalette.WarmLinen, fontSize = 13.sp)
                }
            }
        }

        // Night Window Selector
        SectionCard(title = "深夜高危时段（触发 3 阶递增阻力）") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NIGHT_WINDOW_PRESETS.forEach { preset ->
                    val selected = state.settings.nightWindow == preset
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (selected) NightPalette.CandleAmber.copy(alpha = 0.22f)
                                else NightPalette.ElevatedCard
                            )
                            .border(
                                1.dp,
                                if (selected) NightPalette.CandleAmber else NightPalette.SubtleBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                NightHavenRepository.updateSettings { it.copy(nightWindow = preset) }
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = preset.formattedRange(),
                            color = if (selected) NightPalette.CandleAmber else NightPalette.WarmLinen,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Monitored Apps
        SectionCard(title = "受守护的娱乐/直播应用") {
            PRESET_APPS.forEach { (pkg, label) ->
                val enabled = pkg in state.settings.monitoredPackages
                ToggleRow(
                    title = label,
                    subtitle = pkg,
                    checked = enabled,
                    onCheckedChange = { checked ->
                        NightHavenRepository.updateSettings { s ->
                            val next = if (checked) s.monitoredPackages + pkg else s.monitoredPackages - pkg
                            s.copy(monitoredPackages = next)
                        }
                    }
                )
            }
        }

        // Live 3-Tier Friction Preview for instant verification on K70E
        SectionCard(title = "实机验收：立即体验 3 阶递增护栏") {
            Text(
                text = "无需等到半夜，直接在这里点击预览深夜第 1/2/3 阶的真实拦截效果：",
                color = NightPalette.MutedAsh,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("第1阶·呼吸", "第2阶·心算", "第3阶·手打").forEachIndexed { idx, label ->
                    OutlinedButton(
                        onClick = {
                            NightOverlayController.show(
                                context = context,
                                targetPackage = "tv.danmaku.bili",
                                appName = "哔哩哔哩",
                                isPreview = true,
                                previewNightMode = true,
                                previewAttemptIndex = idx
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(label, color = NightPalette.CandleAmber, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(NightPalette.DeepSurface)
            .border(1.dp, NightPalette.SubtleBorder, RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = title,
            color = NightPalette.WarmLinen,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
        content()
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(text = title, color = NightPalette.WarmLinen, fontSize = 13.sp)
            Text(text = subtitle, color = NightPalette.MutedAsh, fontSize = 11.sp, lineHeight = 16.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF1A1208),
                checkedTrackColor = NightPalette.CandleAmber
            )
        )
    }
}

@Composable
private fun CheckStepRow(
    title: String,
    done: Boolean,
    actionLabel: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(NightPalette.ElevatedCard)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            color = NightPalette.WarmLinen,
            fontSize = 13.sp,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = if (done) "已就绪 ✓" else "$actionLabel →",
            color = if (done) NightPalette.CalmSage else NightPalette.CandleAmber,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
