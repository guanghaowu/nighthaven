package com.nighthaven.app.ui.overlay

import android.content.Context
import android.content.Intent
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
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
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
import com.nighthaven.app.MainActivity
import com.nighthaven.app.R
import com.nighthaven.app.data.NightHavenRepository
import com.nighthaven.app.domain.model.UnlockSanctuaryMode
import com.nighthaven.app.platform.NightGuardAccessibilityService
import com.nighthaven.app.ui.launcher.NightLauncherActivity
import com.nighthaven.app.ui.launcher.NightSanctuaryContent
import com.nighthaven.app.ui.theme.NightHavenTheme

/**
 * Instant (<5ms) system-level overlay host for the Minimalist Sanctuary.
 *
 * Rendering the Sanctuary in a TYPE_APPLICATION_OVERLAY window completely bypasses
 * ActivityTaskManager, HyperOS Shell Transitions (transient-hide collision),
 * STOP_APP_SWITCHES, and Background Activity Launch throttling — eliminating the
 * 10–20s black screen and com.miui.home flash while keeping Xiaomi Full-Screen
 * Gestures 100% intact (no CATEGORY_HOME).
 */
object NightSanctuaryOverlayController {

    private const val DISMISS_ANIMATION_MS = 220L

    private val mainHandler = Handler(Looper.getMainLooper())
    private var windowManager: WindowManager? = null
    private var rootContainer: FrameLayout? = null
    private var lifecycleOwner: SanctuaryLifecycleOwner? = null
    private var visibleState: MutableState<Boolean>? = null
    private var backPressPulseState: MutableIntState? = null
    private var isDismissing: Boolean = false
    private var pendingDismissRunnable: Runnable? = null

    fun isShowing(): Boolean = rootContainer != null

    fun show(context: Context, fallbackToActivity: Boolean = true) {
        val appContext = context.applicationContext
        if (Looper.myLooper() == Looper.getMainLooper()) {
            showOnMain(appContext, fallbackToActivity)
        } else {
            mainHandler.post { showOnMain(appContext, fallbackToActivity) }
        }
    }

    fun dismiss(keepLockActive: Boolean, onDismissed: (() -> Unit)? = null) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            dismissOnMain(keepLockActive, onDismissed)
        } else {
            mainHandler.post { dismissOnMain(keepLockActive, onDismissed) }
        }
    }

    private fun showOnMain(appContext: Context, fallbackToActivity: Boolean) {
        // Never cover an active friction challenge overlay
        if (NightOverlayController.isShowing()) return

        if (!Settings.canDrawOverlays(appContext)) {
            Toast.makeText(
                appContext,
                "栖夜需要「悬浮窗权限」才能启用零延迟极简桌面",
                Toast.LENGTH_SHORT
            ).show()
            if (fallbackToActivity) {
                val intent = Intent(appContext, NightLauncherActivity::class.java).apply {
                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP or
                            Intent.FLAG_ACTIVITY_CLEAR_TOP
                    )
                }
                runCatching { appContext.startActivity(intent) }
            }
            return
        }

        NightHavenRepository.init(appContext)
        NightHavenRepository.updateSettings { it.copy(sanctuaryLockActive = true) }

        // If already attached: cancel any in-flight dismiss and smoothly restore visibility
        if (rootContainer != null) {
            if (isDismissing) {
                pendingDismissRunnable?.let { mainHandler.removeCallbacks(it) }
                pendingDismissRunnable = null
                isDismissing = false
                visibleState?.value = true
            }
            return
        }

        val wm = appContext.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val owner = SanctuaryLifecycleOwner()
        owner.onCreate()
        val themedContext = ContextThemeWrapper(appContext, R.style.Theme_NightHaven)

        val localVisible = mutableStateOf(false)
        val localBackPulse = mutableIntStateOf(0)

        val container = object : FrameLayout(themedContext) {
            override fun dispatchKeyEvent(event: KeyEvent): Boolean {
                if (event.keyCode == KeyEvent.KEYCODE_BACK) {
                    if (event.action == KeyEvent.ACTION_UP) {
                        localBackPulse.intValue += 1
                    }
                    return true
                }
                return super.dispatchKeyEvent(event)
            }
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
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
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
            visibleState = localVisible
            backPressPulseState = localBackPulse
            isDismissing = false
            true
        }.getOrElse {
            owner.onDestroy()
            false
        }
        if (!added) return

        val composeView = ComposeView(themedContext).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnLifecycleDestroyed(owner))
            setContent {
                NightHavenTheme {
                    NightSanctuaryContent(
                        visible = localVisible.value,
                        backPressPulse = localBackPulse.intValue,
                        onOpenBreathing = {
                            val intent = Intent(appContext, MainActivity::class.java).apply {
                                putExtra("open_tab", "breathing")
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                            }
                            runCatching { appContext.startActivity(intent) }
                            dismissOnMain(keepLockActive = true, onDismissed = null)
                        },
                        onOpenMainHome = {
                            val intent = Intent(appContext, MainActivity::class.java).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                            }
                            runCatching { appContext.startActivity(intent) }
                            dismissOnMain(keepLockActive = true, onDismissed = null)
                        },
                        onLaunchUtilityApp = { pkg ->
                            appContext.packageManager.getLaunchIntentForPackage(pkg)?.let { launchIntent ->
                                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                runCatching { appContext.startActivity(launchIntent) }
                            }
                            dismissOnMain(keepLockActive = true, onDismissed = null)
                        },
                        onConfirmedExit = {
                            NightHavenRepository.updateSettings { s ->
                                val nextMode = if (s.unlockSanctuaryMode == UnlockSanctuaryMode.ALWAYS_ON) {
                                    UnlockSanctuaryMode.NIGHT_ONLY
                                } else {
                                    s.unlockSanctuaryMode
                                }
                                s.copy(
                                    sanctuaryLockActive = false,
                                    unlockSanctuaryMode = nextMode
                                )
                            }
                            dismissOnMain(keepLockActive = false, onDismissed = null)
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

        // Trigger smooth fade-in on next frame after attachment
        mainHandler.post {
            if (rootContainer === container && !isDismissing) {
                localVisible.value = true
            }
        }
    }

    private fun dismissOnMain(keepLockActive: Boolean, onDismissed: (() -> Unit)?) {
        if (!keepLockActive) {
            NightHavenRepository.updateSettings { it.copy(sanctuaryLockActive = false) }
        }

        val container = rootContainer
        if (container == null) {
            NightGuardAccessibilityService.resetForegroundPackage()
            onDismissed?.invoke()
            return
        }

        if (isDismissing) {
            return
        }

        isDismissing = true
        visibleState?.value = false

        val cleanupTask = Runnable {
            pendingDismissRunnable = null
            removeWindowNow()
            onDismissed?.invoke()
        }
        pendingDismissRunnable = cleanupTask
        mainHandler.postDelayed(cleanupTask, DISMISS_ANIMATION_MS)
    }

    private fun removeWindowNow() {
        val container = rootContainer
        val wm = windowManager
        val owner = lifecycleOwner
        rootContainer = null
        lifecycleOwner = null
        visibleState = null
        backPressPulseState = null
        isDismissing = false

        if (container != null && wm != null) {
            runCatching { wm.removeViewImmediate(container) }
        }
        owner?.onDestroy()
        NightGuardAccessibilityService.resetForegroundPackage()
    }

    private class SanctuaryLifecycleOwner :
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
