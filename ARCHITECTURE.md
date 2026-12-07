# 栖夜（NightHaven）软件架构与扩展说明

## 分层架构（Clean Architecture）
- **`domain/`（纯 Kotlin 领域层，零 Android 依赖，100% JVM 单元测试覆盖）**
  - `NightWindowPolicy`: 跨午夜时段策略（如 `22:30 - 02:30`），以及跨零点不割裂的深夜会话键。
  - `FrictionEngine`: 3 阶深夜自适应递增阻力引擎（白天 8s 轻提醒；深夜第 1 次 15s 触觉呼吸 → 第 2 次 20s + 2 道心算题 → 第 3 次 45s + 清醒确认手打）。
  - `FlameCompanionEngine`: 零惩罚守夜小火苗生命状态机（暖意保底 25%，绝不搞破功清零羞耻惩罚）。
  - `MicroCardLibrary`: 22 张循证暗光微卡片与情绪匹配推荐引擎。
- **`data/`（离线优先原子持久化层）**
  - `NightHavenRepository`: 单线程串行写 JSON 存储，自带损坏自动备份，零服务器、零账号、绝对本地隐私。
- **`platform/`（红米 K70E / 澎湃 OS 硬件与系统适配层）**
  - `AffectiveHapticsEngine`: 调动 X 轴线性马达 `VibrationEffect` 波形，实现 100% 静音的 4s 吸气渐强 / 6s 吐气渐弱与心跳微震。
  - `HyperOsSurvivalHelper`: 澎湃 OS 4 步防清后台体检与系统深链（悬浮窗、无障碍、电池无限制、小米自启动、默认桌面切换）。
  - `NightGuardAccessibilityService` & `NightKeepAliveService`: 零轮询窗口监听与静音常驻守护。
- **`ui/`（暗室友好 Jetpack Compose 表现层）**
  - `NightOverlayController` & `NightOverlayContent`: `<5ms` 即时遮罩防闪屏 + 键盘兼容的 3 阶拦截悬浮窗。
  - `NightLauncherActivity`: 可选「深夜极简桌面（HOME Launcher）」，一键清后台也绝不退出守护。
  - `HomeScreen` / `BreathingScreen`（含纯黑宿舍闭眼模式）/ `CardsScreen` / `GuardSetupScreen`。

## 后续 V2 扩展点
1. **新增阻力插件**：在 `FrictionEngine` 扩展新的 `FrictionTier`（如长按 15 秒、延时解锁、自定义契约语）。
2. **新增微卡片包**：在 `MicroCardLibrary` 或后续本地 JSON 卡片包中无侵入追加主题包。
3. **ADB Device Owner / Shizuku 终极锁定**：在 `platform/` 新增独立策略实现，不改动任何 `domain/` 与 `ui/` 代码。
