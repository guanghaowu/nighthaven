package com.nighthaven.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.nighthaven.app.data.NightHavenRepository
import com.nighthaven.app.domain.model.EmotionTag
import com.nighthaven.app.platform.HyperOsSurvivalHelper
import com.nighthaven.app.platform.NightKeepAliveService
import com.nighthaven.app.ui.components.OnboardingDialog
import com.nighthaven.app.ui.screens.BreathingScreen
import com.nighthaven.app.ui.screens.CardsScreen
import com.nighthaven.app.ui.screens.GuardSetupScreen
import com.nighthaven.app.ui.screens.HomeScreen
import com.nighthaven.app.ui.theme.NightHavenTheme
import com.nighthaven.app.ui.theme.NightPalette
import kotlinx.coroutines.launch

private enum class MainTab(val label: String, val icon: ImageVector) {
    HOME("守夜", Icons.Rounded.LocalFireDepartment),
    BREATHING("触觉", Icons.Rounded.Air),
    CARDS("微卡片", Icons.Rounded.AutoStories),
    GUARD("护栏", Icons.Rounded.Shield)
}

class MainActivity : ComponentActivity() {

    private var initialTabOverride by mutableStateOf<MainTab?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NightHavenRepository.init(this)
        if (NightHavenRepository.state.value.settings.keepAliveNotification) {
            NightKeepAliveService.start(this)
        }
        handleIntent(intent)
        setContent {
            NightHavenTheme {
                NightHavenRoot(initialTabOverride) { initialTabOverride = null }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.getStringExtra("open_tab") == "breathing") {
            initialTabOverride = MainTab.BREATHING
        }
    }
}

@Composable
private fun NightHavenRoot(
    tabOverride: MainTab?,
    onConsumedOverride: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val state by NightHavenRepository.state.collectAsState()

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { MainTab.entries.size })
    var highlightedEmotion by remember { mutableStateOf<EmotionTag?>(null) }
    var health by remember {
        mutableStateOf(
            HyperOsSurvivalHelper.checkStatus(context, state.settings.hyperOsRecentsLockedConfirmed)
        )
    }

    fun smoothNavigateTo(tab: MainTab) {
        coroutineScope.launch {
            pagerState.animateScrollToPage(
                page = tab.ordinal,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    LaunchedEffect(tabOverride) {
        if (tabOverride != null) {
            pagerState.animateScrollToPage(tabOverride.ordinal)
            onConsumedOverride()
        }
    }

    // Track lifecycle RESUMED state so animations drop to 0% GPU when backgrounded
    var isAppResumed by remember { mutableStateOf(true) }

    DisposableEffect(lifecycleOwner, state.settings.hyperOsRecentsLockedConfirmed) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    isAppResumed = true
                    health = HyperOsSurvivalHelper.checkStatus(
                        context,
                        state.settings.hyperOsRecentsLockedConfirmed
                    )
                }
                Lifecycle.Event.ON_PAUSE -> isAppResumed = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val showOnboarding = !state.settings.hasCompletedOnboarding && state.recentEvents.isEmpty()
    if (showOnboarding) {
        OnboardingDialog(
            onCompleteGoGuard = {
                NightHavenRepository.updateSettings { it.copy(hasCompletedOnboarding = true) }
                smoothNavigateTo(MainTab.GUARD)
            },
            onCompleteStayHome = {
                NightHavenRepository.updateSettings { it.copy(hasCompletedOnboarding = true) }
            }
        )
    }

    Scaffold(
        containerColor = NightPalette.ObsidianBg,
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NightPalette.ObsidianBg)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(100.dp))
                        .background(NightPalette.DeepSurface)
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MainTab.entries.forEach { tab ->
                        val selected = pagerState.currentPage == tab.ordinal
                        val pillBg by animateColorAsState(
                            targetValue = if (selected) NightPalette.CandleAmber.copy(alpha = 0.16f)
                            else Color.Transparent,
                            label = "tab_pill_bg"
                        )
                        val contentColor by animateColorAsState(
                            targetValue = if (selected) NightPalette.CandleAmber else NightPalette.MutedAsh,
                            label = "tab_content_color"
                        )
                        val interactionSource = remember { MutableInteractionSource() }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(100.dp))
                                .background(pillBg)
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null
                                ) { smoothNavigateTo(tab) }
                                .padding(vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = contentColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                color = contentColor,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        // 120Hz swipeable HorizontalPager; beyondViewportPageCount = 1 keeps adjacent swipe instant
        // while avoiding extra off-screen GPU/RAM overhead, and isActive pauses hidden animations at 0% GPU.
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(innerPadding)
        ) { pageIndex ->
            val pageActive = isAppResumed && pagerState.currentPage == pageIndex
            when (MainTab.entries[pageIndex]) {
                MainTab.HOME -> HomeScreen(
                    state = state,
                    health = health,
                    isNightNow = NightHavenRepository.isNightWindowNow(),
                    isActive = pageActive,
                    onOpenBreathing = { smoothNavigateTo(MainTab.BREATHING) },
                    onOpenCardsWithEmotion = { emotion ->
                        highlightedEmotion = emotion
                        smoothNavigateTo(MainTab.CARDS)
                    },
                    onOpenGuardSetup = { smoothNavigateTo(MainTab.GUARD) }
                )

                MainTab.BREATHING -> BreathingScreen(
                    flameWarmth = state.flame.warmth,
                    hapticsEnabled = state.settings.hapticsEnabled,
                    isActive = pageActive
                )

                MainTab.CARDS -> CardsScreen(
                    readCardIds = state.readCardIds,
                    highlightedEmotion = highlightedEmotion
                )

                MainTab.GUARD -> GuardSetupScreen(
                    state = state,
                    health = health,
                    onRefreshHealth = {
                        health = HyperOsSurvivalHelper.checkStatus(
                            context,
                            state.settings.hyperOsRecentsLockedConfirmed
                        )
                    }
                )
            }
        }
    }
}
