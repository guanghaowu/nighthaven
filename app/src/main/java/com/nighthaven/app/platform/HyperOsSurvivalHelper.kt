package com.nighthaven.app.platform

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import com.nighthaven.app.ui.launcher.NightLauncherActivity

data class HyperOsHealthStatus(
    val accessibilityEnabled: Boolean,
    val overlayEnabled: Boolean,
    val batteryUnrestricted: Boolean,
    val recentsLockedConfirmed: Boolean,
    val isNightLauncherDefault: Boolean
) {
    val coreScore: Int
        get() = listOf(
            accessibilityEnabled,
            overlayEnabled,
            batteryUnrestricted,
            recentsLockedConfirmed
        ).count { it }
}

/**
 * Diagnostics & deep-link helper specifically tuned for Xiaomi HyperOS / MIUI (Redmi K70E).
 */
object HyperOsSurvivalHelper {

    fun checkStatus(context: Context, recentsLockedConfirmed: Boolean): HyperOsHealthStatus {
        return HyperOsHealthStatus(
            accessibilityEnabled = isAccessibilityEnabled(context),
            overlayEnabled = Settings.canDrawOverlays(context),
            batteryUnrestricted = isIgnoringBatteryOptimizations(context),
            recentsLockedConfirmed = recentsLockedConfirmed,
            isNightLauncherDefault = isNightLauncherDefaultHome(context)
        )
    }

    fun isAccessibilityEnabled(context: Context): Boolean {
        if (NightGuardAccessibilityService.isRunning()) return true
        val expected = "${context.packageName}/${NightGuardAccessibilityService::class.java.name}"
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabled.contains(expected) || enabled.contains(NightGuardAccessibilityService::class.java.simpleName)
    }

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun resolveSystemHomePackage(context: Context): String? {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.resolveActivity(
                intent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        return resolved?.activityInfo?.packageName
    }

    fun isNightLauncherDefaultHome(context: Context): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.resolveActivity(intent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()))
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        return resolved?.activityInfo?.packageName == context.packageName &&
            resolved.activityInfo.name == NightLauncherActivity::class.java.name
    }

    fun openAccessibilitySettings(context: Context) {
        safeStart(context, Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }

    fun openOverlaySettings(context: Context) {
        safeStart(
            context,
            Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}")
            )
        )
    }

    fun openBatterySettings(context: Context) {
        val req = Intent(
            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
            Uri.parse("package:${context.packageName}")
        )
        if (!safeStart(context, req)) {
            safeStart(context, Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        }
    }

    /**
     * Deep-links directly into Xiaomi HyperOS / MIUI Autostart permission manager.
     */
    fun openXiaomiAutostartSettings(context: Context) {
        val miuiIntent = Intent().apply {
            component = ComponentName(
                "com.miui.securitycenter",
                "com.miui.permcenter.autostart.AutoStartManagementActivity"
            )
        }
        if (!safeStart(context, miuiIntent)) {
            openAppDetailsSettings(context)
        }
    }

    /**
     * Deep-links into Xiaomi HyperOS "Other Permissions" where user can grant
     * "Display pop-up windows while running in the background" (后台弹出界面)
     * so unlock-to-sanctuary works seamlessly while keeping Full-Screen Gestures.
     */
    fun openXiaomiPopupPermission(context: Context) {
        val permIntent = Intent("miui.intent.action.APP_PERM_EDITOR").apply {
            setClassName(
                "com.miui.securitycenter",
                "com.miui.permcenter.permissions.PermissionsEditorActivity"
            )
            putExtra("extra_pkgname", context.packageName)
        }
        if (!safeStart(context, permIntent)) {
            openAppDetailsSettings(context)
        }
    }

    fun openDefaultHomeSettings(context: Context) {
        if (!safeStart(context, Intent(Settings.ACTION_HOME_SETTINGS))) {
            safeStart(context, Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
        }
    }

    fun openAppDetailsSettings(context: Context) {
        safeStart(
            context,
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${context.packageName}")
            )
        )
    }

    private fun safeStart(context: Context, intent: Intent): Boolean {
        return runCatching {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
