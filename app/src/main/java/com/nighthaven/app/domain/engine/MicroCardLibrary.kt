package com.nighthaven.app.domain.engine

import com.nighthaven.app.domain.model.CardCategory
import com.nighthaven.app.domain.model.EmotionTag
import com.nighthaven.app.domain.model.MicroCard

/**
 * Curated, evidence-based, non-preachy dark-mode micro-cards (20+ cards)
 * tailored specifically for 20-year-old single men facing late-night softcore livestreams,
 * job/exam stress, loneliness, and limited real-world intimacy experience.
 */
object MicroCardLibrary {

    val allCards: List<MicroCard> = listOf(
        // === 1. 拆穿擦边钩子 ===
        MicroCard(
            id = "hook_01",
            category = CardCategory.ALGORITHM_HOOK,
            title = "你不是“喜欢”看，而是大脑被“想要”劫持了",
            summary = "神经科学家 Kent Berridge 发现：多巴胺不产生快乐，只产生焦虑的渴望。",
            body = "大脑里的「想要（Wanting）」和「喜欢（Liking）」是两套完全独立的回路。高频刷擦边直播会让多巴胺渴望回路高度敏化，而真正的满足感却持续钝化。这就是为什么你明知道看完只会空虚，手指却还是忍不住点开——你在追逐一个根本不会兑现的预期。",
            microAction = "默念一句：我现在感受到的不是快乐，只是多巴胺在拉警报。",
            targetEmotions = setOf(EmotionTag.BORED_DRIFT, EmotionTag.POST_SLIP_EMPTY)
        ),
        MicroCard(
            id = "hook_02",
            category = CardCategory.ALGORITHM_HOOK,
            title = "擦边直播的秘密武器：一点五向拟社会关系",
            summary = "它同时劫持了你的两个底层需求：性驱力 + 对真实女性陪伴的渴望。",
            body = "和静态色情片不同，舞蹈/娱乐直播创造了「一点五向关系」：直视镜头的眼神、卧室背景、实时回应弹幕。对深夜独处、缺乏异性朋友的年轻人来说，它提供了一种「零拒绝风险的模拟陪伴」。但屏幕一关，那种虚假的亲密感瞬间蒸发，留下的空洞比看之前更深。",
            microAction = "诚实承认：我刚才点开它，有一半其实只是想有人陪我说说话。",
            targetEmotions = setOf(EmotionTag.LONELY, EmotionTag.POST_SLIP_EMPTY)
        ),
        MicroCard(
            id = "hook_03",
            category = CardCategory.ALGORITHM_HOOK,
            title = "为什么“再滑一个就睡”永远停不下来？",
            summary = "可变比率强化——短视频与直播流本质上是装在口袋里的老虎机。",
            body = "行为心理学证实：不确定的奖赏比确定的奖赏成瘾性强得多。每次上滑，你可能看到无聊内容，也可能突然刷到强刺激画面。正是这种不确定性把你死死锁在「下一个说不定更好看」的循环里，而且无限信息流刻意抹掉了所有自然停止点。",
            microAction = "不要等“看够了再关”，现在就锁屏，把手机放到够不到的位置。",
            targetEmotions = setOf(EmotionTag.BORED_DRIFT, EmotionTag.EXHAUSTED)
        ),
        MicroCard(
            id = "hook_04",
            category = CardCategory.ALGORITHM_HOOK,
            title = "警惕“羞耻感闭环”：自我厌恶才是复发的燃料",
            summary = "心理学家 Joshua Grubbs 十年研究：越自责，越容易再次滑回去。",
            body = "很多人以为狠狠骂自己“真没用、真恶心”能长记性。但大脑的真实运作恰恰相反：自我厌恶是一种剧烈的负面情绪，而你大脑最熟练的“负面情绪止痛药”正好就是刷擦边直播。于是陷入死循环：破功 → 自我厌恶 → 痛苦想逃避 → 再次点开。",
            microAction = "今晚就这一条铁律：哪怕破功了，也绝对不骂自己，只记录触发情绪。",
            targetEmotions = setOf(EmotionTag.POST_SLIP_EMPTY)
        ),
        MicroCard(
            id = "hook_05",
            category = CardCategory.ALGORITHM_HOOK,
            title = "混合型 App 是最隐蔽的特洛伊木马",
            summary = "你本来只是去 B 站查一道算法题，怎么半小时后进了舞蹈直播间？",
            body = "专门的成人网站有清晰的心理边界，但 B 站、抖音把学习内容和擦边直播装在同一个 App 里。当你深夜疲惫、前额叶自控力见底时，侧边栏和推荐流的一个缩略图就能瞬间完成劫持。这不是你人品问题，是环境摩擦太低。",
            microAction = "白天用 B 站学习，22:30 后默认把 B 站视为高危区域，交给栖夜护栏。",
            targetEmotions = setOf(EmotionTag.BORED_DRIFT, EmotionTag.JOB_STRESS)
        ),
        MicroCard(
            id = "hook_06",
            category = CardCategory.ALGORITHM_HOOK,
            title = "冲动是一阵海浪，不喂给它点击就会自己退潮",
            summary = "ACT 接纳承诺疗法核心技术：冲动冲浪（Urge Surfing）。",
            body = "试图用意志力和冲动硬刚（“我绝对不能看”），反而会触发心理学上的反弹效应。神经学观察显示，绝大多数强烈冲动如果不被喂食，会在 90 秒到 5 分钟内自然达峰并回落。你不需要打败它，只需要像冲浪一样稳稳踩在浪头上等它过去。",
            microAction = "打开栖夜「掌心触觉呼吸」，闭眼跟着线性马达震动撑过 90 秒。",
            targetEmotions = setOf(EmotionTag.BORED_DRIFT, EmotionTag.LONELY, EmotionTag.EXHAUSTED)
        ),

        // === 2. 科学性认知与亲密 ===
        MicroCard(
            id = "sex_01",
            category = CardCategory.INTIMACY_SCIENCE,
            title = "20 岁旺盛的性欲不是罪，把它和“刷擦边”分开",
            summary = "你需要戒掉的是廉价算法劫持，而不是消灭自己正常的生理本能。",
            body = "20 岁男性拥有旺盛的性驱力和好奇心，是完全健康的生理现象。把性本身当成肮脏或可耻的事，只会制造强烈的心理内耗。健康的目标不是当清教徒，而是拿回主动权——让性回归自然、真实和自尊，而不是被商业算法廉价收割注意力。",
            microAction = "告诉自己：有欲望很正常，但我值得比擦边直播更有尊严的夜晚。",
            targetEmotions = setOf(EmotionTag.POST_SLIP_EMPTY, EmotionTag.LONELY)
        ),
        MicroCard(
            id = "sex_02",
            category = CardCategory.INTIMACY_SCIENCE,
            title = "屏幕里的“性表演” vs 现实里的“亲密关系”",
            summary = "商业色情去除了沟通、笨拙与情绪，只留下夸张的视觉刺激。",
            body = "擦边直播和成人视频是经过滤镜、打光和剧本高度加工的商业产品，它的唯一 KPI 是留住你的停留时长。而真实的亲密关系是两个普通人之间的好奇、尊重、一点点笨拙、彼此协商和情绪回应。它没有屏幕里那么高饱和度，但结束后带来的是踏实与温暖，而不是空虚。",
            microAction = "记住这个区别：屏幕卖的是刺激，现实给的是连接。",
            targetEmotions = setOf(EmotionTag.LONELY, EmotionTag.POST_SLIP_EMPTY)
        ),
        MicroCard(
            id = "sex_03",
            category = CardCategory.INTIMACY_SCIENCE,
            title = "20 岁没谈过恋爱，远远没有你想的那么罕见",
            summary = "这不是你的个人缺陷，而是当代高压学业与数字时代的结构性现象。",
            body = "过去十年，全球（尤其是东亚与欧美）20 岁左右大学生的首次恋爱年龄都在显著推迟。高强度学业、线上娱乐替代线下聚会，让很多真诚的男生根本没机会练习和异性相处。你不是“没人要”或“有毛病”，你只是这块社交肌肉还没开始系统锻炼而已。",
            microAction = "把“我怎么还没谈恋爱”换成“我目前正处于积蓄实力和练习沟通的阶段”。",
            targetEmotions = setOf(EmotionTag.LONELY, EmotionTag.JOB_STRESS)
        ),
        MicroCard(
            id = "sex_04",
            category = CardCategory.INTIMACY_SCIENCE,
            title = "给异性“祛魅”：她不是神坛上的考官，也是个普通人",
            summary = "没有女性朋友时，大脑容易把异性过度神秘化或焦虑化。",
            body = "长期只从屏幕里看美颜滤镜下的女主播，会悄悄扭曲你对同龄女生的认知——要么觉得她们遥不可及，要么见面时紧张得说不出话。其实身边的同龄女生同样在为挂科、求职、容貌焦虑和宿舍关系发愁。用平视普通朋友的眼光看她，紧张感会立刻掉一半。",
            microAction = "下次在校园或学习场景遇到同龄女生，把她当作“同战壕的普通同学”看待。",
            targetEmotions = setOf(EmotionTag.LONELY)
        ),
        MicroCard(
            id = "sex_05",
            category = CardCategory.INTIMACY_SCIENCE,
            title = "真正的吸引力来自“自我安定”，而不是讨好",
            summary = "你已经学会了拒绝讨好，这恰恰是未来健康亲密关系的基石。",
            body = "在亲密关系里，最容易让人疲惫的是小心翼翼的讨好和自我贬低；最让人感到安心的，是一个有自己节奏、有边界、情绪稳定、愿意真诚交流的人。你现在专注求职、重写自己的生活秩序，其实已经在为未来的健康关系打最硬的地基。",
            microAction = "今晚早睡 30 分钟，照顾好明天的自己，这就是最有魅力的事。",
            targetEmotions = setOf(EmotionTag.LONELY, EmotionTag.POST_SLIP_EMPTY)
        ),
        MicroCard(
            id = "sex_06",
            category = CardCategory.INTIMACY_SCIENCE,
            title = "过度依赖屏幕刺激，会悄悄拉高现实亲密的阈值",
            summary = "保护好你的多巴胺基线，也是在保护你未来感受真实心动的能力。",
            body = "如果大脑每晚都习惯了秒切十几个高刺激擦边直播间，现实中一次平淡的散步、一场真诚的聊天，就会显得“太慢、不够刺激”。减少深夜垃圾多巴胺，不是苦行，而是把你感知真实世界美好事物的灵敏度重新养回来。",
            microAction = "把每一次忍住不点开，都看作在为未来的真实心动保留敏锐度。",
            targetEmotions = setOf(EmotionTag.BORED_DRIFT, EmotionTag.LONELY)
        ),

        // === 3. 高压求职/备考减压 ===
        MicroCard(
            id = "stress_01",
            category = CardCategory.STRESS_RECOVERY,
            title = "求职/备考最怕的不是累，是“报复性熬夜刷屏”",
            summary = "白天觉得时间不属于自己，晚上就想用刷手机夺回控制感。",
            body = "心理学把这叫「报复性睡前拖延」：一整天被简历、算法题、考试压着走，到了深夜 11 点，大脑抗议“今天一点都没属于我自己”，于是抓起手机狂刷。但擦边直播并没有给你自由，只是透支了你明天的注意力，让你明天更焦虑。",
            microAction = "每天睡前留出 15 分钟真正属于自己的低刺激放松（看闲书/拉伸/触觉呼吸），合法满足大脑。",
            targetEmotions = setOf(EmotionTag.JOB_STRESS, EmotionTag.EXHAUSTED)
        ),
        MicroCard(
            id = "stress_02",
            category = CardCategory.STRESS_RECOVERY,
            title = "前额叶在 23 点后会自动掉线，别拿它硬扛算法",
            summary = "理性自控靠前额叶，但前额叶是最耗能、最早下班的脑区。",
            body = "你在白天能冷静刷题写代码，不代表你在深夜 0:30 也能靠意志力抵挡顶尖推荐算法。深夜靠的从来不是“我再坚持一下”，而是物理和系统边界：手机离手、开启栖夜护栏、用触觉呼吸让副交感神经接管身体。",
            microAction = "承认今晚前额叶已经下班了，停止做任何复杂决定，闭眼休息。",
            targetEmotions = setOf(EmotionTag.EXHAUSTED, EmotionTag.JOB_STRESS)
        ),
        MicroCard(
            id = "stress_03",
            category = CardCategory.STRESS_RECOVERY,
            title = "生理性叹息：30 秒把紧绷的神经拉回副交感模式",
            summary = "斯坦福神经生物学家 Andrew Huberman 团队 2023 年临床实证最快减压法。",
            body = "方法极其简单且完全静音：用鼻子吸气至八分满，再紧接着用鼻子短促补吸一口（把肺泡彻底撑开），然后用嘴极慢、极轻地把气完全吐空。只需重复 3 次，心率就会出现可测量的下降。",
            microAction = "现在就静音做 3 次“双吸一长呼”，感受肩膀往下沉。",
            targetEmotions = setOf(EmotionTag.JOB_STRESS, EmotionTag.EXHAUSTED)
        ),
        MicroCard(
            id = "stress_04",
            category = CardCategory.STRESS_RECOVERY,
            title = "HALT 四字急救：先排查生理漏洞，再谈情绪",
            summary = "Hungry / Angry / Lonely / Tired——80% 的冲动藏在这四个状态里。",
            body = "在临床戒瘾治疗中，HALT 是最经典的触发扫描表。每当你觉得“莫名其妙就想看点刺激的”，八成不是你意志崩溃，而是你太累了（Tired）、压力憋太久（Angry/Stressed）或者太孤单（Lonely）。把源头认出来，冲动就失去了一半威力。",
            microAction = "问自己一句：我现在最缺的其实是睡眠、放松，还是有人理解？",
            targetEmotions = setOf(EmotionTag.JOB_STRESS, EmotionTag.EXHAUSTED, EmotionTag.LONELY)
        ),
        MicroCard(
            id = "stress_05",
            category = CardCategory.STRESS_RECOVERY,
            title = "把“消费多巴胺”换成“创造多巴胺”",
            summary = "做一个能帮到自己和同龄人的产品，本身就是最强的心理代偿。",
            body = "被动刷直播给你的是廉价、短暂、事后空虚的多巴胺；而写出一行能跑的代码、打磨出一个解决真实痛点的功能，给你的是高尊严、可持续的内源性掌控感。你今晚省下来的这 1 小时睡眠，明天就能变成你作品里的一块砖。",
            microAction = "在脑海里定一个明天白天 15 分钟就能完成的极小推进，然后安心睡。",
            targetEmotions = setOf(EmotionTag.JOB_STRESS, EmotionTag.BORED_DRIFT)
        ),
        MicroCard(
            id = "stress_06",
            category = CardCategory.STRESS_RECOVERY,
            title = "闭眼握住手机：为什么触觉比看屏幕更能安抚失眠？",
            summary = "黑暗中的蓝光会抑制褪黑素，但缓慢的线性马达微震能唤醒安全感。",
            body = "情感触觉学（Affective Haptics）研究发现，模拟呼吸频率或低频心跳的温和触觉节律，能够绕过胡思乱想的大脑皮层，直接向神经系统发送「此刻环境安全」的信号。这也是为什么在安静的宿舍里，闭眼跟着掌心微震呼吸，比刷手机更容易睡着。",
            microAction = "切换到栖夜「纯黑屏触觉呼吸」，把手机贴在掌心闭眼 1 分钟。",
            targetEmotions = setOf(EmotionTag.EXHAUSTED, EmotionTag.LONELY)
        ),

        // === 4. 现实社交无痛微步 ===
        MicroCard(
            id = "social_01",
            category = CardCategory.SOCIAL_MICRO_STEP,
            title = "没时间参加社团？用“零额外耗时”的微社交破冰",
            summary = "高压求职期不需要硬挤时间社交，只需要把日常接触变成微连接。",
            body = "全力备考求职时，强迫自己去参加耗时的社团确实不现实。你可以用「顺路微社交」：和室友多聊一句今天的趣事、向食堂阿姨/快递员微笑说声谢谢、在技术或求职群里真诚回复别人一个问题。每天 2 分钟的真实人类善意交换，就能显著缓解底层孤独感。",
            microAction = "明天白天，挑一个你本来就要遇到的人，多说一句真诚的日常寒暄。",
            targetEmotions = setOf(EmotionTag.LONELY, EmotionTag.JOB_STRESS)
        ),
        MicroCard(
            id = "social_02",
            category = CardCategory.SOCIAL_MICRO_STEP,
            title = "社交不是“表演优秀”，而是“展现真实的好奇”",
            summary = "不知道和女生聊什么？把注意力从“我表现得好不好”移到对方身上。",
            body = "社交焦虑的本质是聚光灯全部打在自己身上（“我这样说是不是很尬？”）。真正让人如沐春风的聊天者，往往只需要做好一件事：对对方刚说的话保持真诚好奇，顺着细节追问一句。你不需要当段子手，做个认真的倾听者就已经超过 80% 的人。",
            microAction = "下次和同学聊天，试着把“我该怎么接话”换成“她为什么会这么觉得？”",
            targetEmotions = setOf(EmotionTag.LONELY)
        ),
        MicroCard(
            id = "social_03",
            category = CardCategory.SOCIAL_MICRO_STEP,
            title = "用“共同任务”绕过尴尬，而不是硬找话题尬聊",
            summary = "对内向或零经验的男生来说，最好的破冰永远发生在“一起做事”里。",
            body = "凭空搭讪对绝大多数人都压力巨大。真正低门槛的异性友谊，往往诞生在共同任务里：比如一起讨论一道面试题、拼单/小组作业协作、公开分享你做的小工具收集反馈。当你和对方围绕一件具体的事交流时，关系建立得最自然、零压力。",
            microAction = "等你的项目或笔记准备好，试着邀请 1 位同学（不限性别）提提使用建议。",
            targetEmotions = setOf(EmotionTag.LONELY, EmotionTag.JOB_STRESS)
        ),
        MicroCard(
            id = "social_04",
            category = CardCategory.SOCIAL_MICRO_STEP,
            title = "被冷淡或拒绝一次，不代表你不好，只代表频道不同",
            summary = "把“课题分离”带进人际交往，彻底卸下社交恐惧。",
            body = "你在讨好型人格里已经学会了“别人怎么看我是他的课题”。和异性或新朋友交往也是一样：你发出友善的信号是你的课题，对方当天心情不好、没空或者性格慢热是她的课题。能平静承受一次小小的冷场，你离真正的社交自由就近了一大步。",
            microAction = "默念：我只是自然地打个招呼，不需要确保每个人都立刻喜欢我。",
            targetEmotions = setOf(EmotionTag.LONELY, EmotionTag.POST_SLIP_EMPTY)
        )
    )

    fun recommendForEmotion(emotion: EmotionTag?, readIds: Set<String>): MicroCard {
        val pool = if (emotion != null) {
            allCards.filter { emotion in it.targetEmotions }.ifEmpty { allCards }
        } else {
            allCards
        }
        val unread = pool.filter { it.id !in readIds }
        return (unread.ifEmpty { pool }).first()
    }

    fun filterByCategory(category: CardCategory?): List<MicroCard> {
        return if (category == null) allCards else allCards.filter { it.category == category }
    }
}
