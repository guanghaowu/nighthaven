package com.nighthaven.app.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nighthaven.app.data.NightHavenRepository
import com.nighthaven.app.domain.model.NightHavenState
import com.nighthaven.app.domain.model.NightWindow
import com.nighthaven.app.domain.model.UnlockSanctuaryMode
import com.nighthaven.app.platform.HyperOsHealthStatus
import com.nighthaven.app.platform.HyperOsSurvivalHelper
import com.nighthaven.app.platform.InstalledAppInfo
import com.nighthaven.app.platform.InstalledAppsHelper
import com.nighthaven.app.ui.components.AppPickerDialog
import com.nighthaven.app.ui.overlay.NightOverlayController
import com.nighthaven.app.ui.overlay.NightSanctuaryOverlayController
import com.nighthaven.app.ui.theme.NightPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val NIGHT_WINDOW_PRESETS = listOf(
    NightWindow(22, 30, 2, 30),
    NightWindow(23, 0, 3, 0),
    NightWindow(22, 0, 6, 0)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GuardSetupScreen(
    state: NightHavenState,
    health: HyperOsHealthStatus,
    onRefreshHealth: () -> Unit
) {
    val context = LocalContext.current
    var installedApps by remember { mutableStateOf<List<InstalledAppInfo>>(emptyList()) }
    var showMonitoredPicker by remember { mutableStateOf(false) }
    var showWhitelistPicker by remember { mutableStateOf(false) }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val ok = runCatching {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(NightHavenRepository.exportStateJson().toByteArray(Charsets.UTF_8))
            }
            true
        }.getOrDefault(false)
        Toast.makeText(
            context,
            if (ok) "本地数据已备份为 JSON 文件 ✓" else "导出失败，请重试",
            Toast.LENGTH_SHORT
        ).show()
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val ok = runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.readText()
                ?: return@runCatching false
            NightHavenRepository.importStateJson(raw)
        }.getOrDefault(false)
        Toast.makeText(
            context,
            if (ok) "已无损恢复本地备份 ✓" else "备份文件格式无效，原数据未受影响",
            Toast.LENGTH_SHORT
        ).show()
    }

    LaunchedEffect(Unit) {
        installedApps = withContext(Dispatchers.IO) {
            InstalledAppsHelper.queryLaunchableApps(context)
        }
    }

    val appLabelMap = remember(installedApps) {
        installedApps.associate { it.packageName to it.label }
    }

    if (showMonitoredPicker) {
        AppPickerDialog(
            title = "自定义受守护的娱乐/直播应用",
            subtitle = "手机里任何容易让你深夜滑入的应用都可以勾选加入",
            allApps = installedApps,
            selectedPackages = state.settings.monitoredPackages,
            onTogglePackage = { pkg, checked ->
                NightHavenRepository.updateSettings { s ->
                    val next = if (checked) s.monitoredPackages + pkg else s.monitoredPackages - pkg
                    s.copy(monitoredPackages = next)
                }
            },
            onDismiss = { showMonitoredPicker = false }
        )
    }

    if (showWhitelistPicker) {
        AppPickerDialog(
            title = "自定义深夜桌面白名单工具",
            subtitle = "音频软件（网易云/Spotify/小宇宙）、阅读、微光等任意添加",
            allApps = installedApps,
            selectedPackages = state.settings.pinnedUtilityPackages,
            onTogglePackage = { pkg, checked ->
                NightHavenRepository.updateSettings { s ->
                    val next = if (checked) s.pinnedUtilityPackages + pkg else s.pinnedUtilityPackages - pkg
                    s.copy(pinnedUtilityPackages = next)
                }
            },
            onDismiss = { showWhitelistPicker = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NightPalette.ObsidianBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "硬核守夜护栏",
            color = NightPalette.WarmLinen,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold
        )

        // Core Switches
        SectionCard(title = "核心开关") {
            ToggleRow(
                title = "启用深夜护栏拦截",
                subtitle = "开启后监测下方你自由选择的全部应用",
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

        // Extensible Monitored Apps
        SectionCard(title = "受守护的娱乐/直播应用（已选 ${state.settings.monitoredPackages.size} 个）") {
            Text(
                text = "支持扫描手机上全部已安装应用，自由添加/移除任意容易让你分心的 App：",
                color = NightPalette.MutedAsh,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                state.settings.monitoredPackages.forEach { pkg ->
                    val label = appLabelMap[pkg] ?: fallbackLabel(pkg)
                    AppTagChip(label = label, isAccent = false)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { showMonitoredPicker = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = NightPalette.ElevatedCard,
                    contentColor = NightPalette.CandleAmber
                ),
                shape = RoundedCornerShape(100.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("+ 从手机全部应用中自由扩展/管理", fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        }

        // Extensible Minimalist Sanctuary (Unlock Auto-Launch — 100% preserves Xiaomi Full-Screen Gestures!)
        SectionCard(title = "极简沉浸桌面 & 白名单工具（已选 ${state.settings.pinnedUtilityPackages.size} 个）") {
            Text(
                text = "完全保留小米全面屏手势（绝不变三键）！自由决定什么时候解锁手机自动直达极简桌面：",
                color = NightPalette.MutedAsh,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                UnlockSanctuaryMode.entries.forEach { mode ->
                    val selected = state.settings.unlockSanctuaryMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(100.dp))
                            .background(
                                if (selected) NightPalette.CandleAmber.copy(alpha = 0.22f)
                                else NightPalette.ElevatedCard
                            )
                            .clickable {
                                NightHavenRepository.updateSettings { it.copy(unlockSanctuaryMode = mode) }
                            }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.label,
                            color = if (selected) NightPalette.CandleAmber else NightPalette.WarmLinen,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                state.settings.pinnedUtilityPackages.forEach { pkg ->
                    val label = appLabelMap[pkg] ?: fallbackLabel(pkg)
                    AppTagChip(label = label, isAccent = true)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { showWhitelistPicker = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = NightPalette.ElevatedCard,
                    contentColor = NightPalette.CalmSage
                ),
                shape = RoundedCornerShape(100.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("+ 自定义白名单工具（音频/阅读/学习软件）", fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { HyperOsSurvivalHelper.openXiaomiPopupPermission(context) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NightPalette.CandleAmber,
                        contentColor = Color(0xFF1A1208)
                    ),
                    shape = RoundedCornerShape(100.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("开「后台弹出界面」", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = {
                        NightSanctuaryOverlayController.show(context)
                    },
                    shape = RoundedCornerShape(100.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("立即进入极简桌面", color = NightPalette.WarmLinen, fontSize = 12.sp)
                }
            }
        }

        // HyperOS 4-Step Anti-Kill Wizard
        SectionCard(title = "澎湃 OS 防清后台 4 步体检（${health.coreScore}/4）") {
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
                onClick = { HyperOsSurvivalHelper.openBatterySettings(context) }
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { HyperOsSurvivalHelper.openXiaomiAutostartSettings(context) },
                    shape = RoundedCornerShape(100.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("直达小米自启动", color = NightPalette.WarmLinen, fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = onRefreshHealth,
                    shape = RoundedCornerShape(100.dp)
                ) {
                    Text("刷新体检", color = NightPalette.CandleAmber, fontSize = 12.sp)
                }
            }
            ToggleRow(
                title = "4. 已在多任务界面长按「栖夜」点了小锁",
                subtitle = "加锁后一键清后台不会杀死无障碍守护",
                checked = state.settings.hyperOsRecentsLockedConfirmed,
                onCheckedChange = { confirmed ->
                    NightHavenRepository.updateSettings { it.copy(hyperOsRecentsLockedConfirmed = confirmed) }
                }
            )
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
                            .clip(RoundedCornerShape(100.dp))
                            .background(
                                if (selected) NightPalette.CandleAmber.copy(alpha = 0.22f)
                                else NightPalette.ElevatedCard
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

        // Local JSON Backup & Restore (100% Data Sovereignty)
        SectionCard(title = "本地数据主权 · 一键备份与恢复") {
            Text(
                text = "零联网、零云端上传。换机或卸载前可一键导出 JSON 备份，随时无损恢复全部暖意与行为记录：",
                color = NightPalette.MutedAsh,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { exportBackupLauncher.launch("nighthaven_backup.json") },
                    shape = RoundedCornerShape(100.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("导出 JSON 备份", color = NightPalette.CandleAmber, fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = { importBackupLauncher.launch(arrayOf("application/json", "text/plain")) },
                    shape = RoundedCornerShape(100.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("从备份恢复", color = NightPalette.WarmLinen, fontSize = 12.sp)
                }
            }
        }

        // Live 3-Tier Friction Preview
        SectionCard(title = "实机验收：立即预览 3 阶递增护栏") {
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
                        shape = RoundedCornerShape(100.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(label, color = NightPalette.CandleAmber, fontSize = 11.sp)
                    }
                }
            }
        }

        // Open-Source Trust & Ethical Support Card
        SectionCard(title = "开源透明与隐私自证 · 栖夜 v1.0.0-beta1") {
            Text(
                text = "✓ 未申请 INTERNET 联网权限（系统底层物理断网）\n" +
                    "✓ 无障碍仅识别应用包名，已关闭屏幕文字读取\n" +
                    "✓ 永久无广告、不贩卖焦虑、代码开源可审计",
                color = NightPalette.CalmSage,
                fontSize = 12.sp,
                lineHeight = 19.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "由 20 岁独立开发者从真实深夜自救出发打造。如果栖夜帮你守住了几个本会被算法吞掉的夜晚，欢迎在开源社区分享给同样需要的同路人。",
                color = NightPalette.MutedAsh,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }
    }
}

private fun fallbackLabel(pkg: String): String = when (pkg) {
    "tv.danmaku.bili" -> "哔哩哔哩"
    "com.ss.android.ugc.aweme" -> "抖音"
    "com.zhiliaoapp.musically", "com.ss.android.ugc.trill" -> "TikTok"
    "com.xingin.xhs" -> "小红书"
    "com.smile.gifmaker" -> "快手"
    "com.tencent.mm" -> "微信"
    "com.tencent.mobileqq" -> "QQ"
    "com.tencent.weread" -> "微信读书"
    "com.android.deskclock" -> "时钟"
    "com.android.settings" -> "设置"
    else -> pkg.substringAfterLast('.')
}

@Composable
private fun AppTagChip(label: String, isAccent: Boolean) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(100.dp))
            .background(
                if (isAccent) NightPalette.CalmSage.copy(alpha = 0.14f)
                else NightPalette.ElevatedCard
            )
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = if (isAccent) NightPalette.CalmSage else NightPalette.WarmLinen,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NightPalette.DeepSurface)
            .padding(18.dp),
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
