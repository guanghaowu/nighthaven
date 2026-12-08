# 栖夜 · NightHaven

<p align="left">
  <a href="https://github.com/guanghaowu/nighthaven/actions/workflows/android-ci.yml"><img src="https://github.com/guanghaowu/nighthaven/actions/workflows/android-ci.yml/badge.svg" alt="Android CI"></a>
  <img src="https://img.shields.io/badge/APK-1.16%20MB-F4B860" alt="APK Size">
  <img src="https://img.shields.io/badge/联网权限-无-7FB69E" alt="Zero Internet Permission">
  <img src="https://img.shields.io/badge/License-MIT-blue" alt="MIT License">
</p>

[English](README.md) | **简体中文**

> **1.16 MB · 零联网物理隐私 · 宿舍完全静音 · 100% 保留全面屏手势的深夜极简防沉迷与触觉伴侣**

**栖夜（NightHaven）** 是一款用原生 **Kotlin + Jetpack Compose** 打造的离线优先 Android 工具，专为深夜躺床时习惯性滑入 B 站 / 抖音 / TikTok 直播与短视频、事后陷入空虚和疲惫的大学生与职场人设计。

它不贩卖焦虑、不做羞耻打卡清零惩罚，而是用**“硬核递增阻力 + 情感触觉温暖感”**把你从深夜算法泥潭里稳稳拉回现实生活。

---

## 核心特性

* **物理级隐私安全屋**：未申请 `INTERNET` 联网权限（系统底层彻底断网），无障碍服务明确关闭屏幕文字读取（`canRetrieveWindowContent="false"`），支持 **JSON 一键导出/恢复本地备份**。
* **零黑屏极限极简桌面（100% 保留全面屏手势）**：不劫持系统 `CATEGORY_HOME`（解决小米澎湃 OS 第三方桌面必丢全面屏手势痛点），通过 `TYPE_APPLICATION_OVERLAY` + `fitInsetsTypes = 0` + 全品牌默认桌面动态识别实现全屏无缝覆盖与 `<5ms` 零黑屏切换，内置 1.5 秒长按安全退出。
* **深夜 3 阶自适应递增阻力**：白天 8 秒轻提醒不打扰学习；进入深夜高危时段后按尝试次数阶梯升级（15 秒触觉呼吸 → 2 道前额叶心算题 → 45 秒清醒手打确认）。
* **全机应用自由扩展**：支持扫描手机内全部已安装应用，自由管理「受守护的娱乐/直播应用」与「极简桌面白名单工具」（音频、阅读、学习软件任意添加）。
* **宿舍静音「掌心触觉呼吸」（Affective Haptics）**：调动线性马达 `VibrationEffect` 合成 4 秒渐强吸气 / 6 秒渐弱吐气波形（轻柔 / 适中 / 沉稳 3 档），配合纯黑宿舍模式与前 10 秒长按火苗触觉点燃开场仪式。
* **零惩罚记忆型活火苗**：自然眨眼、长按月牙眼抱抱同步心跳、26 颗物理上升火星粒子烧烦恼仪式、读取近 7 天本地行为归因动态回应，以及 22 张科学去羞耻暗光微卡片。
* **极致轻量与低功耗**：R8 全量瘦身后仅 **1.16 MB**，离屏/切后台自动冻结动画至 `0%` GPU 占用，无障碍仅监听 `typeWindowStateChanged`。

---

## 下载体验

直接前往 [GitHub Releases](https://github.com/guanghaowu/nighthaven/releases) 下载最新正式签名 APK（约 1.16 MB）。

## 本地构建与测试

```bash
# 运行全部 7 组纯领域层 JVM 单元测试
./gradlew testDebugUnitTest

# 构建 R8 瘦身 Release APK（无 keystore.properties 时自动回退 Debug 签名，开箱即编）
./gradlew assembleRelease
```

架构说明见 [ARCHITECTURE.md](ARCHITECTURE.md)，隐私与安全自证见 [SECURITY.md](SECURITY.md)。

## 开源协议

基于 [MIT License](LICENSE) 开源。欢迎提交 Issue、PR 或分享给同样被深夜算法困扰的朋友。
