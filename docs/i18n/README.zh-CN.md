# CoatCraft — 微缩模型油漆追踪器与 ΔE2000 工作台 (简体中文)

**CoatCraft** (`com.northfield.coatcraft`) 是一款离线优先的微缩模型涂装库存管理、CIE ΔE2000 跨品牌油漆精确匹配、分层涂装配方堆栈构建以及军队积压（Backlog）追踪工具，基于 Kotlin、Jetpack Compose 和 Material 3 构建。

## 核心亮点
- **离线 CIE ΔE2000 跨品牌匹配器：** 在 **Citadel**、**Vallejo**、**Army Painter Fanatic/Speedpaint**、**AK 3rd Gen** 和 **Pro Acryl** 之间实现即时的感知色差匹配，支持手动十六进制色卡校准。
- **矩阵网格与配方工作台：** 追踪满瓶 / 快用完 / 空瓶 / 心愿单状态，构建带有视觉分层预览的底漆到高光堆栈，并导出可分享的购物清单与安全的 CSV 备份。
- **军队积压追踪器与桌面小部件：** 通过主屏幕 Glance 小部件和 *“我拥有吗？”* 应用快捷方式，按小队追踪已喷底漆、已上底色、已做阴影和已完成的模型数量。
- **CoatCraft Pro (Google Play Billing v8)：** 解锁 Gemini 2.5 Flash 漆架照片导入与配色顾问、可选的 Google + Firestore 云端同步、油漆调配比例、图解 PDF 军队涂装指南及完整的 CSV/JSON 备份 ZIP。

## 隐私与架构
- **100% 离线核心：** 零广告、无需强制登录、完整的本地 Room + DataStore 持久化。
- **隐私政策：** [PRIVACY_POLICY.zh-CN.md](PRIVACY_POLICY.zh-CN.md)
