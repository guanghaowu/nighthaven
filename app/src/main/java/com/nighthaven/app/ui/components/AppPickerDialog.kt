package com.nighthaven.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nighthaven.app.platform.InstalledAppInfo
import com.nighthaven.app.ui.theme.NightPalette

/**
 * Reusable full-device searchable app picker dialog.
 * Allows extending both Monitored Apps and Night Launcher Whitelist to ANY installed app.
 */
@Composable
fun AppPickerDialog(
    title: String,
    subtitle: String,
    allApps: List<InstalledAppInfo>,
    selectedPackages: Set<String>,
    onTogglePackage: (String, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }

    val filtered = remember(allApps, query, selectedPackages) {
        val base = if (query.isBlank()) {
            allApps
        } else {
            val q = query.trim().lowercase()
            allApps.filter {
                it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
            }
        }
        // Keep currently selected apps pinned to the top for quick review
        base.sortedWith(
            compareByDescending<InstalledAppInfo> { it.packageName in selectedPackages }
                .thenBy { it.label.lowercase() }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.82f)
                .clip(RoundedCornerShape(24.dp))
                .background(NightPalette.DeepSurface)
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = NightPalette.WarmLinen,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = subtitle,
                        color = NightPalette.MutedAsh,
                        fontSize = 12.sp
                    )
                }
                TextButton(onClick = onDismiss) {
                    Text("完成", color = NightPalette.CandleAmber, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = { Text("搜索手机里的任意应用名或包名…", color = NightPalette.MutedAsh, fontSize = 13.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NightPalette.CandleAmber,
                    unfocusedBorderColor = NightPalette.SubtleBorder,
                    focusedTextColor = NightPalette.WarmLinen,
                    unfocusedTextColor = NightPalette.WarmLinen
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "已选 ${selectedPackages.size} 个 · 共扫描到 ${allApps.size} 个可启动应用",
                color = NightPalette.MutedAsh,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    val checked = app.packageName in selectedPackages
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (checked) NightPalette.CandleAmber.copy(alpha = 0.12f)
                                else NightPalette.ElevatedCard
                            )
                            .clickable { onTogglePackage(app.packageName, !checked) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = app.label,
                                color = NightPalette.WarmLinen,
                                fontSize = 14.sp,
                                fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal
                            )
                            Text(
                                text = app.packageName,
                                color = NightPalette.MutedAsh,
                                fontSize = 11.sp
                            )
                        }
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { onTogglePackage(app.packageName, it) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = NightPalette.CandleAmber,
                                checkmarkColor = Color(0xFF1A1208),
                                uncheckedColor = NightPalette.MutedAsh
                            )
                        )
                    }
                }
            }
        }
    }
}
