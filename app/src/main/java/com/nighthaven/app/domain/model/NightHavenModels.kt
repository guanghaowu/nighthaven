package com.nighthaven.app.domain.model

enum class FrictionTier {
    DAYTIME_GENTLE,
    NIGHT_TIER_1_BREATH,
    NIGHT_TIER_2_MATH,
    NIGHT_TIER_3_SOBER_TYPING
}

enum class UsageIntention(val label: String) {
    MINDLESS("漫无目的"),
    QUICK_BREAK("短暂放松"),
    STUDY_45("刷课学习"),
    STUDY_60("深度刷课")
}

enum class EmotionTag(val label: String, val subtitle: String) {
    LONELY("宿舍太安静 · 有点孤单", "想找点活生生的人气陪着"),
    JOB_STRESS("求职/备考压力大", "脑子紧绷，想找个出口麻痹一下"),
    BORED_DRIFT("无聊放空 · 习惯性点开", "大拇指自己滑过去了"),
    EXHAUSTED("身体很累但睡不着", "精力耗竭，前额叶已下线"),
    POST_SLIP_EMPTY("刚看完 · 空虚或自责", "先接住自己，不要陷入羞耻闭环")
}

enum class CardCategory(val label: String) {
    ALGORITHM_HOOK("拆穿擦边钩子"),
    INTIMACY_SCIENCE("科学性认知与亲密"),
    STRESS_RECOVERY("高压求职/备考减压"),
    SOCIAL_MICRO_STEP("现实社交无痛微步")
}

data class MicroCard(
    val id: String,
    val category: CardCategory,
    val title: String,
    val summary: String,
    val body: String,
    val microAction: String,
    val targetEmotions: Set<EmotionTag>
)

data class NightWindow(
    val startHour: Int = 22,
    val startMinute: Int = 30,
    val endHour: Int = 2,
    val endMinute: Int = 30
) {
    fun formattedRange(): String =
        "%02d:%02d - %02d:%02d".format(startHour, startMinute, endHour, endMinute)
}

data class MathQuestion(
    val prompt: String,
    val answer: Int
)

data class FrictionChallenge(
    val tier: FrictionTier,
    val waitSeconds: Int,
    val mathQuestions: List<MathQuestion> = emptyList(),
    val requiredPhrase: String = "",
    val headline: String,
    val subline: String,
    val graceMinutesIfProceed: Int
)

data class FlameState(
    val warmth: Int = 55,           // 0..100, never resets to 0 on slip
    val totalResisted: Int = 0,
    val totalBreathingSessions: Int = 0,
    val totalSlipsRepaired: Int = 0,
    val totalHugs: Int = 0,
    val totalWorriesReleased: Int = 0,
    val tonightAttempts: Int = 0,
    val tonightResisted: Int = 0,
    val lastSessionDateKey: String = ""
) {
    val stageName: String
        get() = when {
            warmth >= 85 -> "澄明守夜灯"
            warmth >= 65 -> "安稳暖火苗"
            warmth >= 40 -> "静谧微光"
            else -> "休养中的余烬"
        }
}

data class NightPostcard(
    val id: String,
    val title: String,
    val message: String,
    val signOff: String
)

data class NightEvent(
    val timestampMs: Long,
    val type: String, // RESISTED, PROCEEDED, BREATHING_DONE, SLIP_REPAIRED, EMOTION_CHECKIN
    val packageName: String = "",
    val emotion: String = "",
    val note: String = ""
)

enum class UnlockSanctuaryMode(val label: String) {
    OFF("关闭"),
    NIGHT_ONLY("仅深夜时段"),
    ALWAYS_ON("全天候开启")
}

data class GuardSettings(
    val guardEnabled: Boolean = true,
    val nightWindow: NightWindow = NightWindow(),
    val hapticsEnabled: Boolean = true,
    val unlockSanctuaryMode: UnlockSanctuaryMode = UnlockSanctuaryMode.NIGHT_ONLY,
    val sanctuaryLockActive: Boolean = false,
    val hasCompletedOnboarding: Boolean = false,
    val monitoredPackages: Set<String> = DEFAULT_MONITORED_PACKAGES,
    val pinnedUtilityPackages: Set<String> = DEFAULT_UTILITY_PACKAGES,
    val keepAliveNotification: Boolean = true,
    val hyperOsRecentsLockedConfirmed: Boolean = false
) {
    companion object {
        val DEFAULT_MONITORED_PACKAGES = setOf(
            "tv.danmaku.bili",              // B站
            "com.ss.android.ugc.aweme",     // 抖音
            "com.zhiliaoapp.musically",     // TikTok
            "com.ss.android.ugc.trill",     // TikTok Asia
            "com.xingin.xhs",               // 小红书
            "com.smile.gifmaker"            // 快手
        )

        val DEFAULT_UTILITY_PACKAGES = setOf(
            "com.tencent.mm",               // 微信
            "com.tencent.mobileqq",         // QQ
            "com.tencent.weread",           // 微信读书
            "com.android.deskclock",        // 时钟
            "com.android.settings"          // 设置
        )
    }
}

data class NightHavenState(
    val settings: GuardSettings = GuardSettings(),
    val flame: FlameState = FlameState(),
    val recentEvents: List<NightEvent> = emptyList(),
    val readCardIds: Set<String> = emptySet(),
    val collectedPostcardIds: Set<String> = emptySet(),
    val pendingPostcardId: String? = "pc_01",
    val lastEmotion: EmotionTag? = null
)
