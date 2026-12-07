package com.nighthaven.app.domain.engine

import com.nighthaven.app.domain.model.EmotionTag
import com.nighthaven.app.domain.model.NightPostcard
import kotlin.random.Random

/**
 * Offline Finch-inspired Companion & Night-Patrol Postcard Engine.
 * Creates genuine Perceived Presence & Contingent Responsiveness with ZERO server or API cost.
 */
object CompanionDialogueEngine {

    val allPostcards: List<NightPostcard> = listOf(
        NightPostcard(
            id = "pc_01",
            title = "第一次见面 · 宿舍里的守夜纸条",
            message = "你好呀，从今晚起我就在这台手机里替你守夜了。不用说话、不用伪装坚强，宿舍关灯后如果觉得有点孤单或累了，长按抱抱我，我会用掌心的震动回应你。",
            signOff = "—— 你的栖夜小火苗"
        ),
        NightPostcard(
            id = "pc_02",
            title = "夜巡带回的小发现 · 窗台上的风",
            message = "你刚才稳稳拉回自己，没有顺着大拇指滑进直播流。我趁着安静去窗台转了一圈，晚风很凉，但房间里很暖。明早醒来头脑清醒的感觉，比任何屏幕刺激都踏实。",
            signOff = "—— 守夜回来的小火苗"
        ),
        NightPostcard(
            id = "pc_03",
            title = "写给全力准备求职/考试的你",
            message = "我知道你白天坐在桌前盯了一整天屏幕，心里其实扛着很大压力。大脑深夜想找点轻松的刺激太正常了——你已经很努力了，今晚允许自己什么都不卷，安心睡一觉。",
            signOff = "—— 一直在桌角亮着的微光"
        ),
        NightPostcard(
            id = "pc_04",
            title = "关于“不完美也没关系”",
            message = "哪怕哪天晚上还是没忍住点开了，也千万别狠狠骂自己。我不会清零你的记录，也不会对你失望。你只要回到这里抱抱我，我们就把那一页轻轻翻过去。",
            signOff = "—— 永远不评判你的小火苗"
        ),
        NightPostcard(
            id = "pc_05",
            title = "夜巡小纸条 · 真实世界正在等你",
            message = "你每次省下原本耗在擦边直播里的半小时，都是在把自己的专注力和感受力一点点攒回来。慢慢来，不着急，未来的真实连接会比屏幕里的滤镜温暖一百倍。",
            signOff = "—— 陪你慢慢走的小火苗"
        ),
        NightPostcard(
            id = "pc_06",
            title = "凌晨的安静其实是一种保护",
            message = "整个宿舍都睡着的时候，世界突然安静下来，孤独感最容易被放大。其实安静并不可怕，把手机贴在掌心感受三下心跳，你会发现自己此刻非常安全。",
            signOff = "—— 掌心里的守夜火苗"
        ),
        NightPostcard(
            id = "pc_07",
            title = "你正在从消费者变成创造者",
            message = "很少有人在 20 岁时愿意亲手给自己造一套工具、拆解自己的底层代码。你已经比昨天强了一点点，我都在看着呢。",
            signOff = "—— 你的深夜搭档"
        ),
        NightPostcard(
            id = "pc_08",
            title = "给明天早上的预约",
            message = "今晚的夜巡结束了！我已经把你的暖意存好啦。明天白天遇到任何烦心事，记得你随时可以回来歇一口气。",
            signOff = "—— 准备陪你入睡的小火苗"
        )
    )

    private val tapBubblesNight = listOf(
        "我在呢，宿舍关灯了吗？",
        "别着急，先深呼吸一口气。",
        "长按抱抱我，我给你传三下心跳。",
        "今晚不用硬扛，慢慢来就好。",
        "你的手指有点凉吗？多握我一会儿。"
    )

    private val tapBubblesDay = listOf(
        "白天专心忙求职和学习，晚上交给我！",
        "我一直在角落里安静待着呢。",
        "累了就点我歇 10 秒，别太紧绷啦。"
    )

    private val hugBubbles = listOf(
        "抱住啦！感受到了吗，此刻你是安全的。",
        "暖意 +2% ～ 不管今天多累，现在可以放下防备了。",
        "我就静静陪你待着，不需要说话，也不需要讨好谁。",
        "被你稳稳握在手里，我也变得更亮了呢。",
        "很好，就这样把肩膀放下来，今晚早点睡吧。"
    )

    fun nextTapBubble(isNight: Boolean, emotion: EmotionTag?, random: Random = Random.Default): String {
        if (emotion == EmotionTag.POST_SLIP_EMPTY) {
            return "没关系的，我一直都在，不准骂自己哦。"
        }
        if (emotion == EmotionTag.JOB_STRESS) {
            return "今天求职/复习已经够拼了，先歇会儿吧。"
        }
        val pool = if (isNight) tapBubblesNight else tapBubblesDay
        return pool[random.nextInt(pool.size)]
    }

    fun nextHugBubble(random: Random = Random.Default): String {
        return hugBubbles[random.nextInt(hugBubbles.size)]
    }

    fun nextUnreadPostcard(collectedIds: Set<String>): NightPostcard? {
        return allPostcards.firstOrNull { it.id !in collectedIds }
    }

    fun findPostcard(id: String?): NightPostcard? {
        if (id.isNullOrBlank()) return null
        return allPostcards.firstOrNull { it.id == id }
    }
}
