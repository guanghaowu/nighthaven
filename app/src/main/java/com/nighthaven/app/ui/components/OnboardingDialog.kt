package com.nighthaven.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nighthaven.app.ui.theme.NightPalette

/**
 * 15-second calm first-launch onboarding that establishes radical privacy trust
 * (0 network permission, 0 screen-content reading) for new external/open-source users.
 */
@Composable
fun OnboardingDialog(
    onCompleteGoGuard: () -> Unit,
    onCompleteStayHome: () -> Unit
) {
    Dialog(
        onDismissRequest = onCompleteStayHome,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .clip(RoundedCornerShape(26.dp))
                .background(NightPalette.DeepSurface)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LivingFlameCanvas(warmth = 78, size = 104.dp)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "欢迎来到「栖夜」",
                color = NightPalette.WarmLinen,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "一个为深夜刷手机停不下来的你，准备的静音暗夜安全屋。",
                color = NightPalette.MutedAsh,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                lineHeight = 19.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(NightPalette.ElevatedCard)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TrustBullet("物理级断网", "未申请 INTERNET 联网权限，绝不可能上传任何记录。")
                TrustBullet("不读屏幕内容", "无障碍服务仅识别应用包名，绝不读取聊天与密码。")
                TrustBullet("绝不羞耻惩罚", "没有破功清零惩罚，只用触觉呼吸与递增阻力稳稳接住你。")
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onCompleteGoGuard,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NightPalette.CandleAmber,
                    contentColor = Color(0xFF1A1208)
                ),
                shape = RoundedCornerShape(100.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("花 30 秒开启守夜护栏", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onCompleteStayHome,
                shape = RoundedCornerShape(100.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Text("先逛逛首页和小火苗", color = NightPalette.MutedAsh, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun TrustBullet(title: String, desc: String) {
    Column {
        Text(
            text = "✓ $title",
            color = NightPalette.CalmSage,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = desc,
            color = NightPalette.WarmLinen.copy(alpha = 0.82f),
            fontSize = 12.sp,
            lineHeight = 17.sp
        )
    }
}
