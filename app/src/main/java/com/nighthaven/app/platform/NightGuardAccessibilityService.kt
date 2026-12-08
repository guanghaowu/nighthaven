package com.nighthaven.app.platform

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityWindowInfo
import com.nighthaven.app.data.NightHavenRepository
import com.nighthaven.app.domain.engine.UnlockSanctuaryPolicy
import com.nighthaven.app.ui.overlay.NightOverlayController
import com.nighthaven.app.ui.overlay.NightSanctuaryOverlayController
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean

class NightGuardAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        private var instance: NightGuardAccessibilityService? = null

        val isOverlayShowing = AtomicBoolean(false)

        @Volatile
        private var currentForegroundPackage: String? = null

        @Volatile
        private var ignoredPackage: String? = null

        @Volatile
        private var ignoreUntilMs: Long = 0L

        @Volatile
        private var lastSanctuaryRedirectMs: Long = 0L

        @Volatile
        private var cachedHomePackage: String? = null

        private val KNOWN_OEM_LAUNCHERS = setOf(
            "com.miui.home",                        // Xiaomi / Redmi HyperOS & MIUI
            "com.huawei.android.launcher",          // Huawei HarmonyOS / EMUI
            "com.hihonor.android.launcher",         // Honor MagicOS
            "com.oppo.launcher",                    // OPPO / OnePlus ColorOS
            "com.android.launcher",                 // OPPO / Realme / AOSP
            "com.bbk.launcher2",                    // vivo / iQOO OriginOS
            "com.sec.android.app.launcher",         // Samsung OneUI
            "com.google.android.apps.nexuslauncher" // Google Pixel
        )

        private val mainHandler = Handler(Looper.getMainLooper())
        private val expiryRunnables = ConcurrentHashMap<String, Runnable>()

        fun isRunning(): Boolean = instance != null

        fun resetForegroundPackage() {
            currentForegroundPackage = null
        }

        fun performGoHome(): Boolean {
            return instance?.performGlobalAction(GLOBAL_ACTION_HOME) ?: false
        }

        fun markOverlayClosed(packageName: String?, returnedHome: Boolean) {
            isOverlayShowing.set(false)
            if (returnedHome) {
                currentForegroundPackage = null
                ignoredPackage = packageName
                ignoreUntilMs = System.currentTimeMillis() + 450L
            } else {
                currentForegroundPackage = packageName
                ignoredPackage = null
                ignoreUntilMs = 0L
            }
        }

        fun scheduleGraceExpiry(packageName: String, appName: String, graceMinutes: Int) {
            if (packageName.isBlank() || graceMinutes <= 0) return
            cancelGraceExpiry(packageName)
            val task = Runnable {
                val svc = instance ?: return@Runnable
                val state = NightHavenRepository.state.value
                if (currentForegroundPackage == packageName &&
                    state.settings.guardEnabled &&
                    packageName in state.settings.monitoredPackages &&
                    !NightHavenRepository.isInGracePeriod(packageName) &&
                    !isOverlayShowing.get()
                ) {
                    svc.triggerOverlay(packageName, appName)
                }
            }
            expiryRunnables[packageName] = task
            mainHandler.postDelayed(task, graceMinutes * 60_000L + 500L)
        }

        fun cancelGraceExpiry(packageName: String) {
            expiryRunnables.remove(packageName)?.let { mainHandler.removeCallbacks(it) }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        NightHavenRepository.init(this)
        if (NightHavenRepository.state.value.settings.keepAliveNotification) {
            NightKeepAliveService.start(this)
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val type = event.eventType
        if (type != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            type != AccessibilityEvent.TYPE_WINDOWS_CHANGED
        ) {
            return
        }
        if (isOverlayShowing.get() ||
            NightOverlayController.isShowing() ||
            NightSanctuaryOverlayController.isShowing()
        ) {
            return
        }

        val activePkg = resolveForegroundPackage(event) ?: return
        if (activePkg == packageName) {
            // Track our own foreground state so returning from MainActivity to com.miui.home
            // is never skipped by the activePkg == currentForegroundPackage guard.
            currentForegroundPackage = packageName
            return
        }
        if (shouldIgnoreSystemPackage(activePkg)) return

        val now = System.currentTimeMillis()
        if (activePkg == ignoredPackage && now < ignoreUntilMs) return
        if (activePkg == currentForegroundPackage) return

        currentForegroundPackage = activePkg

        val state = NightHavenRepository.state.value

        // Cross-brand Ultra-Minimalist Sanctuary Lock (Xiaomi, Huawei, Honor, OPPO, vivo, Samsung, Pixel):
        // Dynamically matches the device's system HOME launcher so Full-Screen Gestures stay 100% intact.
        val systemHomePkg = cachedHomePackage ?: HyperOsSurvivalHelper.resolveSystemHomePackage(this)
            ?.also { cachedHomePackage = it }
        val isHomeLauncher = activePkg == systemHomePkg || activePkg in KNOWN_OEM_LAUNCHERS

        if (isHomeLauncher) {
            val shouldRedirect = UnlockSanctuaryPolicy.shouldRedirectHomeToSanctuary(
                sanctuaryLockActive = state.settings.sanctuaryLockActive,
                mode = state.settings.unlockSanctuaryMode,
                isNightWindow = NightHavenRepository.isNightWindowNow()
            )
            if (shouldRedirect && now - lastSanctuaryRedirectMs > 400L) {
                lastSanctuaryRedirectMs = now
                NightSanctuaryOverlayController.show(this)
            }
            return
        }

        if (!state.settings.guardEnabled) return
        if (activePkg !in state.settings.monitoredPackages) return
        if (NightHavenRepository.isInGracePeriod(activePkg)) return

        triggerOverlay(activePkg, resolveAppLabel(activePkg))
    }

    internal fun triggerOverlay(pkg: String, appName: String) {
        if (!isOverlayShowing.compareAndSet(false, true)) return
        NightOverlayController.show(
            context = this,
            targetPackage = pkg,
            appName = appName,
            isPreview = false
        )
    }

    private fun resolveForegroundPackage(event: AccessibilityEvent): String? {
        // Fast path: check event.packageName first on TYPE_WINDOW_STATE_CHANGED (<15ms latency)
        // so the overlay covers Bilibili/Douyin before the home feed renders a single frame.
        val directPkg = event.packageName?.toString()?.takeIf { it.isNotBlank() }
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED && directPkg != null) {
            return directPkg
        }
        val fromWindows = runCatching {
            windows?.firstOrNull {
                it.type == AccessibilityWindowInfo.TYPE_APPLICATION && it.isActive
            }?.root?.packageName?.toString()
        }.getOrNull()
        return fromWindows?.takeIf { it.isNotBlank() } ?: directPkg
    }

    private fun shouldIgnoreSystemPackage(pkg: String): Boolean {
        return pkg == "com.android.systemui" ||
            pkg.contains("inputmethod") ||
            pkg.contains("keyboard")
    }

    private fun resolveAppLabel(pkg: String): String {
        return runCatching {
            val info = packageManager.getApplicationInfo(pkg, 0)
            packageManager.getApplicationLabel(info).toString()
        }.getOrElse {
            when (pkg) {
                "tv.danmaku.bili" -> "哔哩哔哩"
                "com.ss.android.ugc.aweme" -> "抖音"
                "com.zhiliaoapp.musically", "com.ss.android.ugc.trill" -> "TikTok"
                "com.xingin.xhs" -> "小红书"
                "com.smile.gifmaker" -> "快手"
                else -> "娱乐应用"
            }
        }
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        super.onDestroy()
        instance = null
        expiryRunnables.values.forEach { mainHandler.removeCallbacks(it) }
        expiryRunnables.clear()
    }
}
