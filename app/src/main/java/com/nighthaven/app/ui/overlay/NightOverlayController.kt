package com.nighthaven.app.ui.overlay

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.KeyEvent
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.Toast
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.nighthaven.app.R
import com.nighthaven.app.data.NightHavenRepository
import com.nighthaven.app.domain.engine.FrictionEngine
import com.nighthaven.app.platform.AffectiveHapticsEngine
import com.nighthaven.app.platform.NightGuardAccessibilityService
import com.nighthaven.app.ui.theme.NightHavenTheme

/**
 * Instant (<5ms) system-level overlay host for Redmi K70E HyperOS.
 * Uses TYPE_APPLICATION_OVERLAY with immediate opaque obsidian curtain so it covers
 * Bilibili/Douyin before splash screens flash, and supports soft keyboard for Tier 2/3 challenges.
 */
object NightOverlayController {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var windowManager: WindowManager? = null
    private var rootContainer: FrameLayout? = null
    private var lifecycleOwner: OverlayLifecycleOwner? = null
    private var currentTargetPackage: String? = null
    private var activeHaptics: AffectiveHapticsEngine? = null

    fun isShowing(): Boolean = rootContainer != null

    fun show(
        context: Context,
        targetPackage: String,
        appName: String,
        isPreview: Boolean,
        previewNightMode: Boolean = false,
        previewAttemptIndex: Int = 0
    ) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            showOnMain(
                context.applicationContext,
                targetPackage,
                appName,
                isPreview,
                previewNightMode,
                previewAttemptIndex
            )
        } else {
            mainHandler.post {
                showOnMain(
                    context.applicationContext,
                    targetPackage,
                    appName,
                    isPreview,
                    previewNightMode,
                    previewAttemptIndex
                )
            }
        }
    }

    fun dismiss(returnedHome: Boolean = false) {
        mainHandler.post { dismissOnMain(returnedHome) }
    }

    private fun showOnMain(
        appContext: Context,
        targetPackage: String,
        appName: String,
        isPreview: Boolean,
        previewNightMode: Boolean,
        previewAttemptIndex: Int
    ) {
        if (!Settings.canDrawOverlays(appContext)) {
            NightGuardAccessibilityService.markOverlayClosed(targetPackage.ifBlank { null }, returnedHome = false)
            Toast.makeText(appContext, "栖夜需要「悬浮窗权限」才能弹出深夜护栏", Toast.LENGTH_SHORT).show()
            return
        }

        if (rootContainer != null) {
            dismissOnMain(returnedHome = false)
        }

        NightHavenRepository.init(appContext)
        currentTargetPackage = targetPackage.ifBlank { null }

        val state = NightHavenRepository.state.value
        val isNight = if (isPreview) previewNightMode else NightHavenRepository.isNightWindowNow()
        val attempts = if (isPreview) previewAttemptIndex else state.flame.tonightAttempts
        val challenge = FrictionEngine.buildChallenge(
            isNightWindow = isNight,
            tonightAttemptsSoFar = attempts,
            appName = appName.ifBlank { "娱乐应用" }
        )

        val haptics = AffectiveHapticsEngine(appContext)
        activeHaptics = haptics

        val wm = appContext.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val owner = OverlayLifecycleOwner()
        owner.onCreate()
        val themedContext = ContextThemeWrapper(appContext, R.style.Theme_NightHaven)

        val container = object : FrameLayout(themedContext) {
            override fun dispatchKeyEvent(event: KeyEvent): Boolean {
                if (event.keyCode == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_UP) {
                    if (!isPreview) {
                        NightGuardAccessibilityService.performGoHome()
                        mainHandler.postDelayed({ dismissOnMain(returnedHome = true) }, 280L)
                    } else {
                        dismissOnMain(returnedHome = false)
                    }
                    return true
                }
                return super.dispatchKeyEvent(event)
            }
        }.apply {
            setBackgroundColor(0xFF0B0D12.toInt())
        }

        container.setViewTreeLifecycleOwner(owner)
        container.setViewTreeViewModelStoreOwner(owner)
        container.setViewTreeSavedStateRegistryOwner(owner)

        val layoutParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.OPAQUE
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            @Suppress("DEPRECATION")
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                fitInsetsTypes = 0
                fitInsetsSides = 0
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        val added = runCatching {
            wm.addView(container, layoutParams)
            windowManager = wm
            rootContainer = container
            lifecycleOwner = owner
            true
        }.getOrElse {
            owner.onDestroy()
            haptics.cancel()
            NightGuardAccessibilityService.markOverlayClosed(currentTargetPackage, returnedHome = false)
            false
        }
        if (!added) return

        val composeView = ComposeView(themedContext).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnLifecycleDestroyed(owner))
            setContent {
                NightHavenTheme {
                    NightOverlayContent(
                        appName = appName.ifBlank { "娱乐应用" },
                        challenge = challenge,
                        isNightWindow = isNight,
                        flameWarmth = state.flame.warmth,
                        hapticsEnabled = state.settings.hapticsEnabled,
                        haptics = haptics,
                        readCardIds = state.readCardIds,
                        onChooseRetreat = { emotion ->
                            haptics.cancel()
                            if (!isPreview) {
                                NightHavenRepository.recordResisted(targetPackage, emotion)
                                NightGuardAccessibilityService.performGoHome()
                                mainHandler.postDelayed({ dismissOnMain(returnedHome = true) }, 260L)
                            } else {
                                dismissOnMain(returnedHome = false)
                            }
                        },
                        onChooseProceed = { emotion, graceMinutes ->
                            haptics.cancel()
                            if (!isPreview) {
                                NightHavenRepository.recordProceeded(
                                    packageName = targetPackage,
                                    graceMinutes = graceMinutes,
                                    emotion = emotion
                                )
                                NightGuardAccessibilityService.scheduleGraceExpiry(
                                    packageName = targetPackage,
                                    appName = appName.ifBlank { "娱乐应用" },
                                    graceMinutes = graceMinutes
                                )
                            }
                            dismissOnMain(returnedHome = false)
                        }
                    )
                }
            }
        }

        composeView.setViewTreeLifecycleOwner(owner)
        composeView.setViewTreeViewModelStoreOwner(owner)
        composeView.setViewTreeSavedStateRegistryOwner(owner)
        container.addView(
            composeView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )
        owner.onResume()
    }

    private fun dismissOnMain(returnedHome: Boolean) {
        val pkg = currentTargetPackage
        currentTargetPackage = null
        activeHaptics?.cancel()
        activeHaptics = null

        val container = rootContainer
        val wm = windowManager
        val owner = lifecycleOwner
        rootContainer = null
        lifecycleOwner = null

        if (container != null && wm != null) {
            runCatching { wm.removeViewImmediate(container) }
        }
        owner?.onDestroy()
        NightGuardAccessibilityService.markOverlayClosed(pkg, returnedHome = returnedHome)
    }

    private class OverlayLifecycleOwner :
        LifecycleOwner,
        SavedStateRegistryOwner,
        ViewModelStoreOwner {

        private val lifecycleRegistry = LifecycleRegistry(this)
        private val savedStateController = SavedStateRegistryController.create(this)
        private val store = ViewModelStore()

        override val lifecycle: Lifecycle get() = lifecycleRegistry
        override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry
        override val viewModelStore: ViewModelStore get() = store

        fun onCreate() {
            savedStateController.performAttach()
            savedStateController.performRestore(null)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        }

        fun onResume() {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        }

        fun onDestroy() {
            runCatching {
                lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
                lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
                lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
            }
            store.clear()
        }
    }
}
