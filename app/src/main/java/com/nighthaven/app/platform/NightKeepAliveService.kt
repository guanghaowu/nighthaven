package com.nighthaven.app.platform

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.nighthaven.app.MainActivity
import com.nighthaven.app.R
import com.nighthaven.app.data.NightHavenRepository
import com.nighthaven.app.domain.engine.UnlockSanctuaryPolicy
import com.nighthaven.app.ui.launcher.NightLauncherActivity
import com.nighthaven.app.ui.overlay.NightOverlayController

class NightKeepAliveService : Service() {

    companion object {
        private const val CHANNEL_ID = "nighthaven_guardian_channel"
        private const val NOTIFICATION_ID = 2026

        fun start(context: Context) {
            val intent = Intent(context, NightKeepAliveService::class.java)
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            }
        }

        fun stop(context: Context) {
            runCatching {
                context.stopService(Intent(context, NightKeepAliveService::class.java))
            }
        }
    }

    private var unlockReceiverRegistered = false

    /**
     * Listens for screen unlock (ACTION_USER_PRESENT) so NightHaven can open the
     * Minimalist Sanctuary automatically according to user's chosen mode (OFF / NIGHT_ONLY / ALWAYS_ON)
     * WITHOUT replacing Xiaomi's default Home Launcher (preserving Full-Screen Gestures 100%).
     */
    private val unlockReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent?) {
            if (intent?.action != Intent.ACTION_USER_PRESENT) return
            NightHavenRepository.init(context)
            val state = NightHavenRepository.state.value
            val shouldOpen = UnlockSanctuaryPolicy.shouldLaunchOnUnlock(
                mode = state.settings.unlockSanctuaryMode,
                isNightWindow = NightHavenRepository.isNightWindowNow()
            )
            if (!shouldOpen) return
            if (NightOverlayController.isShowing()) return

            val launchIntent = Intent(context, NightLauncherActivity::class.java).apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP
                )
            }
            runCatching { context.startActivity(launchIntent) }
        }
    }

    override fun onCreate() {
        super.onCreate()
        registerUnlockReceiver()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        NightHavenRepository.init(this)
        registerUnlockReceiver()
        createChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        return START_STICKY
    }

    override fun onDestroy() {
        if (unlockReceiverRegistered) {
            runCatching { unregisterReceiver(unlockReceiver) }
            unlockReceiverRegistered = false
        }
        super.onDestroy()
    }

    private fun registerUnlockReceiver() {
        if (unlockReceiverRegistered) return
        val filter = IntentFilter(Intent.ACTION_USER_PRESENT)
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(unlockReceiver, filter, RECEIVER_NOT_EXPORTED)
            } else {
                @Suppress("DEPRECATION")
                registerReceiver(unlockReceiver, filter)
            }
            unlockReceiverRegistered = true
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                CHANNEL_ID,
                "栖夜深夜守护常驻通知",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "静音保持栖夜在澎湃OS后台稳定运行与解锁唤起极简台"
                setShowBadge(false)
            }
            mgr.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val state = NightHavenRepository.state.value
        val text = "火苗暖意 ${state.flame.warmth}% · 解锁极简台：${state.settings.unlockSanctuaryMode.label}"

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_nighthaven)
            .setContentTitle("栖夜正在安静守夜")
            .setContentText(text)
            .setContentIntent(pi)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
