package com.nighthaven.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.nighthaven.app.ui.screens.BreathingScreen
import com.nighthaven.app.ui.screens.CardsScreen
import com.nighthaven.app.ui.screens.GuardSetupScreen
import com.nighthaven.app.ui.screens.HomeScreen
import com.nighthaven.app.ui.theme.NightHavenTheme
import com.nighthaven.app.ui.theme.NightPalette

private enum class MainTab(val label: String) {
    HOME("守夜"),
    BREATHING("触觉呼吸"),
    CARDS("微卡片"),
    GUARD("护栏")
}

class MainActivity : ComponentActivity() {

    private var initialTabOverride by mutableStateOf<MainTab?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NightHavenRepository.init(this)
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
    val state by NightHavenRepository.state.collectAsState()

    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var highlightedEmotion by remember { mutableStateOf<EmotionTag?>(null) }
    var health by remember {
        mutableStateOf(
            HyperOsSurvivalHelper.checkStatus(context, state.settings.hyperOsRecentsLockedConfirmed)
        )
    }

    if (tabOverride != null) {
        currentTab = tabOverride
        onConsumedOverride()
    }

    DisposableEffect(lifecycleOwner, state.settings.hyperOsRecentsLockedConfirmed) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                health = HyperOsSurvivalHelper.checkStatus(
                    context,
                    state.settings.hyperOsRecentsLockedConfirmed
                )
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        containerColor = NightPalette.ObsidianBg,
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NightPalette.DeepSurface)
                    .navigationBarsPadding()
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MainTab.entries.forEach { tab ->
                    val selected = currentTab == tab
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { currentTab = tab }
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = tab.label,
                            color = if (selected) NightPalette.CandleAmber else NightPalette.MutedAsh,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                MainTab.HOME -> HomeScreen(
                    state = state,
                    health = health,
                    isNightNow = NightHavenRepository.isNightWindowNow(),
                    onOpenBreathing = { currentTab = MainTab.BREATHING },
                    onOpenCardsWithEmotion = { emotion ->
                        highlightedEmotion = emotion
                        currentTab = MainTab.CARDS
                    },
                    onOpenGuardSetup = { currentTab = MainTab.GUARD }
                )

                MainTab.BREATHING -> BreathingScreen(
                    flameWarmth = state.flame.warmth,
                    hapticsEnabled = state.settings.hapticsEnabled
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
