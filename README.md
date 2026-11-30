# 小毛蛋背英语

> 一款用 Kotlin 与 Jetpack Compose 编写的 CET-6 英语学习 Android 应用：本地词库、背诵、拼写、学习记录、单词本、待复习，加上可选的 AI 助手（查词库里没有的单词、把学过的词写成一篇文章、把查到的生词收进 AI 生词本）。除 AI 助手外不联网。

A CET-6 vocabulary practice Android app built with Kotlin and Jetpack Compose. Offline by default; the optional AI assistant is the only feature that uses the network, with a model key the learner supplies.

![Release](https://img.shields.io/badge/release-v1.3.0-2c6fdb?style=flat-square)
![CI](https://github.com/lee688033-lgtm/LittleMaoDan-English/actions/workflows/android.yml/badge.svg)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7f52ff?style=flat-square)
![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20%C2%B7%20Material%203-4285f4?style=flat-square)
![Room](https://img.shields.io/badge/storage-Room%202.6.1-3ddc84?style=flat-square)
![SDK](https://img.shields.io/badge/minSdk%2024%20%C2%B7%20targetSdk%2035-Android-green?style=flat-square)
![Permissions](https://img.shields.io/badge/Android%20permissions-INTERNET%20only-lightgrey?style=flat-square)

**下载**：[Releases](https://github.com/lee688033-lgtm/LittleMaoDan-English/releases) ｜ [v1.3.0 APK](https://github.com/lee688033-lgtm/LittleMaoDan-English/releases/download/v1.3.0/LittleMaoDan-English-v1.3.0.apk)

## 目录

- [项目简介](#项目简介)
- [30 秒了解](#30-秒了解)
- [核心功能](#核心功能)
- [UI 与交互](#ui-与交互)
- [技术栈](#技术栈)
- [技术亮点](#技术亮点)
- [项目架构](#项目架构)
- [数据组织](#数据组织)
- [真题数据说明](#真题数据说明)
- [本地运行](#本地运行)
- [构建 APK](#构建-apk)
- [测试与 CI](#测试与-ci)
- [版本与更新](#版本与更新)
- [界面截图](#界面截图)
- [已知限制](#已知限制)
- [后续规划](#后续规划)
- [开发记录](#开发记录)
- [第三方素材与许可](#第三方素材与许可)
- [License](#license)

## 项目简介

小毛蛋背英语是一个个人 CET-6 备考项目，把「记单词」和「练真题」放进同一个离线应用里：

- 词汇数据是仓库内的 JSON，运行时由 `WordRepository` 一次性加载，背诵、拼写、单词本、学习统计都围绕这同一份词库运转。
- 学习行为（拼写对错、掌握度、背诵进度、随机序列、单词本收藏、AI 生词）写入本地 Room 数据库，进程重启后仍然一致。
- 真题模块保留了完整的题目数据结构、解析逻辑与阅读作答、判分、答题卡流程；真题原始数据受版权限制不分发，详见[真题数据说明](#真题数据说明)。

应用没有账号体系，`AndroidManifest.xml` 只声明了 `INTERNET` 一项权限，且只被 AI 助手使用：不打开 AI 时，全部功能与数据都在本机。

## 30 秒了解

| 项目 | 说明 |
| --- | --- |
| 当前版本 | `v1.3.0`（`versionCode = 4`，`versionName = "1.3.0"`） |
| 安装包 | [Releases](https://github.com/lee688033-lgtm/LittleMaoDan-English/releases) 提供 R8 压缩后的签名 APK，约 1.8 MB |
| 词库 | 1495 个 CET-6 高频词汇，位于 `app/src/main/assets/cet6/` 的 10 个 JSON |
| 运行环境 | Android 7.0（API 24）及以上，target SDK 35 |
| 技术 | Kotlin 2.0.21 · Jetpack Compose · Material 3 · Room 2.6.1（KAPT） |
| 数据 | 学习数据全部本地；只有 AI 助手会联网，且需要自备 API Key |

## 核心功能

### 词汇学习

- 首页展示学习进度（已学 / 总数）、背诵与拼写入口、单词本与 AI 助手入口、学习统计摘要。
- 单词页支持词库列表浏览，按英文单词或中文释义搜索。
- 单词详情展示音标、词性、释义，以及该词在已加载词库中的位置；点击单词右侧的喇叭按钮可用系统 TTS 朗读。
- 详情页可直接加入 / 移出单词本，并展示该词的学习记录（拼写次数、答对、答错、掌握度、最近学习时间）；未练习过的词会显式说明。
- 详情页与搜索词都随旋转和进程回收保留，返回后仍停在原来的词。

### 背诵

- 顺序背诵与随机背诵两种模式。
- 可以显示或隐藏释义，上一个 / 下一个切换。
- 展开释义后可自评「记住了 / 还没记住」：记住会写入一次答对记录并按间隔排期，没记住立即进入待复习；自评后自动切到下一个词，释义重新隐藏。
- 背诵进度与随机序列本身都会被持久化：退出重进后，同一模式继续原来的序列，而不是重新洗牌。
- 单词卡上的喇叭按钮可随时朗读当前单词，不影响释义显示或背诵进度。
- 遇到不会的词可以直接加入我的单词本。

### 拼写训练

- 给出中文释义与音标，输入对应英文单词。
- 判定正确与错误，错误时展示标准答案并可重试；支持上一题 / 下一题，顺序与随机两种推进方式。
- 可选「听音拼写」：题目卡隐藏音标与释义，进入题目自动朗读一遍；每题最多听 3 次（含自动播放），次数用完后按钮置灰并提示。
- 提交后揭晓单词、音标与释义；判分、学习记录与复习排期与普通拼写完全一致。
- 设备没有可用英文语音时开关置灰并说明原因；播放中合成失败会自动退出听写模式，不会卡在无声题目上。
- 判定后标准答案旁提供发音按钮，可以立刻听一遍正确读法。
- 拼写结果写入学习记录，与掌握度、正确率统计共用同一份数据。

### 学习记录与掌握度

- 每个单词一条记录：练习次数（拼写或背诵自评）、正确次数、错误次数、掌握度等级、最近学习时间。
- 「我的」页汇总学习概览、学习统计（已学习 / 待学习 / 正确率 / 错误次数）、掌握情况分级，并给出待复习与单词本入口。
- 统计的分母来自实际加载的词库，不是写死的常量。

### 每日目标与打卡

- 设置页可调每日目标（5-100 词，按 5 递增），默认 20 词；目标写入本地偏好，重启后保留。
- 今日学习量按「当天碰过的不同单词数」计：背诵翻到的词和拼写 / 待复习判定的词都算，同一个词反复练不会虚增进度。
- 首页进度卡下方展示「今日学习 N / 目标」进度条与连续打卡天数，完成目标后文案切换为「今日目标已完成」。
- 「我的」页新增打卡卡片：连续天数、最近 7 天柱状图（今天高亮）、今日进度。
- 可选每日提醒：设置里打开后按选定时间（默认 20:00）每天发一条通知；当天目标已完成则不打扰。Android 13+ 首次打开会申请通知权限，拒绝时不启用并给出说明。
- 打卡数据写入新的 `daily_activity` 表（主键 `dayIndex + wordId`），不改变原有学习记录与掌握度口径；导出 JSON 升到 v2 并携带打卡数据，v1 文件仍可导入。

### 学习周报

- 「我的」页展示最近 7 个自然日的学习词汇、练习词汇、练习次数与正确率，并和此前 7 天逐项比较增减。
- 学习 / 练习词汇在整个周期内按 `wordId` 去重；练习词按 `spellCount > 0` 统计，练习次数保留累计值，正确率按 `correctCount / spellCount` 计算。
- 7 天双系列柱状图分别显示“看过”和“练过”的词数，标出日期、星期与每天的学习 / 练习数量；今天高亮。
- 当前周期没有学习记录时显示学习引导，不渲染全零趋势；周报读取失败只隐藏该卡片，不影响其他统计。
- 周报直接聚合现有 `daily_activity`，不新增数据表，也不需要数据库迁移。

### 我的单词本

- 分两个标签页：**词库单词**与 **AI 生词**，标题下方同时给出两边的数量。
- 词库单词：收藏的单词列表、移出单词本、从单词本直接进入背诵，作为独立的复习入口。词库单词为空而 AI 生词不为空时，打开页面默认落在 AI 生词页。
- AI 生词：AI 查词时收下的、词库里没有的单词，显示音标、词性、释义与一条例句，可直接朗读或移除。
- AI 生词只保存在单词本里，**不进入背诵、拼写与复习排期**：这些流程按词库的数字 id 行走，AI 生词没有对应 id，页面也写明了这一点。

### 待复习

- 「我的」页提供待复习入口，只列出**今天到期**的单词：练习过，且 `nextReviewTime` 已到。
- 答对一次，间隔沿 1 / 3 / 7 / 15 / 30 / 60 / 120 天逐级拉长；答错立即到期并留在列表里。到期前不会重复打扰。
- 加排期之前的旧记录 `nextReviewTime` 为 null，按掌握度 ≤1 兜底，升级后不会凭空消失；再答一次就写入真正的排期。
- 排期规则是纯函数 `ReviewSchedule`，选词与计数是 `selectReviewWords` / `isDueForReview`；复用已有列，不新增数据表、不需要迁移。
- 空态区分「还没有练习过的单词」与「今天没有到期」，后者显示下次复习日期。

### AI 助手

- 独立入口：`我的 → AI 助手`；单词页搜不到词时，空态里的「用 AI 查「xxx」」也会带着关键词跳到同一页。
- **AI 查词**：查询词库里没有的单词，返回音标、词性、1-3 条中文释义、2 条双语例句与常见搭配，结果卡片可直接朗读该词。查的词如果词库里已有，会先显示「词库中已有：…」并把这条释义一起交给模型，避免 AI 与内置释义打架。
- **复习短文**：自己从「练过的单词」里勾选 3-12 个——列表按掌握度低、错误多、最久没复习排序并显示掌握度与错误次数，默认预选排在前面的单词，可逐个改、全选或清空；少于 3 个时生成按钮禁用并提示。标题栏标出用到的单词与实际词数，英文段落下方直接给出该段中文翻译（`translations` 与 `paragraphs` 一一对应，避免模型只翻一半），正文里的目标词按词形变化一起高亮（`fingers` 也算 `finger`）。
- **收藏**：查词结果底部有收藏按钮。词库里没有的词收进 **AI 生词本**，词库里已有的词直接加入普通单词本（之后可在背诵与待复习里练到）；已经收藏过的词再次查到会显示「已在单词本中 / 已在 AI 生词本中」，不会重复写入。
- AI 结果只用于参考，默认不写数据库、不计入学习统计；只有点了收藏才会写入。学习记录本身不会上传，只有查询的单词或选中的单词会发送给所选服务商。
- 服务商预设为两家提供免费额度的 OpenAI 兼容接口（智谱 GLM-4-Flash、硅基流动 Qwen2.5-7B），也可以填自定义地址与模型名。API Key 保存在本机应用私有存储，不进入导出文件；设置页提供「测试连接」直接验证地址、密钥与模型是否可用。

### 设置与数据

- 「我的 → 设置」提供外观、学习目标、AI 助手、数据与关于几部分。
- 主题支持跟随系统 / 浅色 / 深色，选择写入本地偏好，重启后保持；只影响本应用，不改系统设置。
- 学习目标：每日目标步进调整，可开启每日提醒并选择时间；提醒用 `AlarmManager` 的 10 分钟窗口闹钟，每次响后重挂第二天，不引入 WorkManager。
- AI 助手设置：选择服务商（或自定义），填 API Key、接口地址与模型名，保存后可一键测试连接。
- 学习数据可导出为带版本号的 JSON（学习记录、单词本、AI 生词、背诵与拼写进度、每日打卡），通过系统文件选择器由用户决定保存位置，应用不申请存储权限。
- 导入是覆盖式：先解析并校验格式与版本，确认后清空五张表再写入，避免同一 `wordId` 的旧记录与新数据混在一起。
- 清除学习数据会删除全部学习记录、单词本、AI 生词本、进度与打卡，词库与外观设置不受影响，操作前有二次确认。

### CET-6 真题

- 历年真题列表与真题详情，详情按写作 / 听力 / 阅读 / 翻译四个部分组织。
- 阅读专项提供作答、单题判分、答题卡与整卷逐题回顾。
- 提交单题后立即判对错并显示参考答案；可重做本题，重新选择后再次提交。
- 完成阅读后显示得分、正确率、正确 / 错误 / 未作答数量，并按 Section 回顾每题的你的答案与正确答案。
- **写作、听力、翻译以及整套练习目前仍是占位页**，进入后显示「该功能将在下一阶段实现」。
- 答案与判分只存在于内存，不写入数据库；错题尚未落库。

### 阅读答题卡

- 按 Section 分组显示题号，区分已答 / 未答 / 当前三态，实时给出已答与未答数量。
- 提交前不暴露对错，答题卡只反映作答状态。
- 题目分组与题号范围由 JSON 结构推导，不在代码里硬编码题数；点击题号可直接跳到对应题目。
- 答题卡状态是纯内存计算（`buildReadingSheet`），不写入数据库，避免中途退出留下半成品记录。

## UI 与交互

- **Liquid Glass 底部导航**：五项导航的选中态是一颗滑动的胶囊，由连续索引动画驱动（`spring(dampingRatio = 0.82f, stiffness = 380f)`，320ms token，带轻微横向拉伸）。这段动画只作用于底部导航的选中状态，不是全局页面转场。
- **环境光背景**：Aurora 渐变背景叠加低密度粒子层作为全局背景，深色主题自动降低强度。
- **首页动效卡片**：聚光灯高光（跟随触点）、3D 倾斜、磁吸跟随、流光文字已在首页卡片上接入；其余页面保持克制，避免视觉噪声。
- **全局 Reduce Motion**：读取 `Settings.Global.ANIMATOR_DURATION_SCALE` 与 `TRANSITION_ANIMATION_SCALE`，并在 TalkBack 触摸浏览开启时一并降级；系统关闭动画时页面直接进入终态并停止持续重绘，而不是「播一个更快的动画」。

## 技术栈

| 分类 | 技术 | 版本 |
| --- | --- | --- |
| 语言 | Kotlin | 2.0.21 |
| UI | Jetpack Compose（BOM） | 2024.12.01 |
| 设计系统 | Material 3 | 由 BOM 提供 |
| Activity 集成 | androidx.activity:activity-compose | 1.10.0 |
| 核心扩展 | androidx.core:core-ktx | 1.15.0 |
| 数据库 | Room（runtime / ktx / compiler，KAPT） | 2.6.1 |
| 异步 | Kotlin Coroutines（DAO 与 Repository 挂起函数） | 随 Kotlin |
| 构建 | Android Gradle Plugin | 8.5.2 |
| 构建 | Gradle（仓库自带 Wrapper） | 8.10.2 |
| SDK | compileSdk / targetSdk / minSdk | 35 / 35 / 24 |
| JDK | 17 | |

页面路由由 `MainActivity` 内的状态与枚举管理，**没有使用 Jetpack Navigation**；图标依赖只有 `material-icons-extended`，底部导航与主要页面的图标是自建 Lucide 转换结果，设置页与 AI 入口使用该库里的少量图标。

## 技术亮点

- **离线优先的架构**：词汇与学习数据全部落在 APK 资源与应用私有数据库里；唯一联网的是可选的 AI 助手，且必须由用户自己填 Key，不填时整页只显示配置引导。
- **可单测的 AI 层**：`AiClient` 只用 `java.net` 与 `org.json`，不依赖 Android 类型，因此请求构造、鉴权头、状态码映射与响应解析都能在 JVM 里对着一台本地 socket 服务断言；提示词与 JSON 解析（含 markdown 代码块、夹带解释文字、字段缺失）也是纯函数。
- **单一数据源驱动 UI**：词库由 `WordRepository` 一次加载并按 ID 排序，首页进度、统计分母、背诵与拼写的边界都取实际加载结果，因此扩充词库不需要改动任何页面。`app/src/main/java` 里唯一出现过的固定词数是两处 IDE Preview 的示例数据，不参与运行时。
- **严格的数据校验**：词汇 JSON 逐条校验 `id` / `word` / `phonetic` / `partOfSpeech` / `meaning`，字段缺失即抛错而不是静默跳过；真题 JSON 额外校验 `examId` 与 `questionId` 唯一性，重复直接报错。
- **可持久化的学习状态**：`learning_records` 记录拼写与对错并推导出 0-3 级掌握度，`study_progress` 用 `progressKey` 分别保存顺序与随机模式下的 `currentIndex` 和整条随机序列，`word_book` 独立保存收藏，三者互不耦合。
- **AI 生词与词库分离**：AI 查到的词写入独立表 `ai_word`，主键是规范化（去空白、转小写）后的拼写，重复收藏只更新释义、不产生副本；`AiWordCodec` 负责结构化字段与文本列之间的转换，两边都是纯函数，可在 JVM 里直接断言。
- **Room 手写迁移**：数据库 `version = 4`，`MIGRATION_1_2`、`MIGRATION_2_3`、`MIGRATION_3_4` 显式迁移，不使用 `fallbackToDestructiveMigration`，老用户的学习数据在升级后仍然保留。
- **不依赖 java.time 的日期口径**：打卡按用户时区的自然日统计，但 minSdk 24 没有 `java.time`。日期换算改用 Howard Hinnant 的 `days_from_civil` / `civil_from_days` 整数算法（`DayIndex.kt`），正反变换互为逆运算，可以在 JVM 单测里直接断言，也不需要开启 core library desugaring。
- **打卡数据与学习记录解耦**：`daily_activity` 以 `(dayIndex, wordId)` 为主键，一行代表“这一天碰过这个词”；拼写判定在 `LearningRecordRepository` 的同一把锁里顺带写入，背诵翻页只增加曝光次数，掌握度口径不变。
- **背诵即练习**：背诵页在释义展开后提供「记住了 / 还没记住」自评，复用 `LearningRecordRepository.record()`，一次点击同时更新掌握度、复习排期与当天练习量；只看卡片、从不拼写的人也会进入待复习，不再是死角。
- **不新增列的间隔复习**：`ReviewSchedule` 用上一对 `(lastStudyTime, nextReviewTime)` 反推上次排的间隔，答对沿 1/3/7/15/30/60/120 天升档、答错回到立即到期；两列本来就在表里，导出文件也带着，因此加排期不需要 Room 迁移。旧记录没有排期时按掌握度 ≤1 兜底，升级当天行为与之前完全一致。
- **可单测的滚动周报**：`WeeklyStudy` 用固定 14 天窗口一次算出本周、前周与每日双系列数据；周期内单词去重、跨日累计、空周期与正确率除零都由 JVM 用例锁定，UI 只负责渲染结果。
- **答题卡与数据解耦**：`buildReadingSheet` 从 JSON 的 section / subsection 与题号范围推导出分组、总数与当前态，不硬编码题数；答题过程只存在于内存，不写数据库。
- **自绘 Design Token 与动效体系**：间距尺寸（`Dimens.kt`）、时长与曲线（`Motion.kt`）、圆角（`Shape.kt`）、颜色语义（`Color.kt`）统一收口，组件一律从 `MaterialTheme` 取值，深浅色跟随系统。
- **零依赖图标体系**：底部导航与五个页面的图标由 Lucide 官方 24×24 SVG 逐命令转换为 `ImageVector`（`M/m`、`L/l`、`H/h`、`V/v`、`A/a`、`Z` 一对一映射，含弧线的 large-arc / sweep flag），统一 viewport 24、stroke 2、圆头圆角、只描边不填充，不引入任何图标库依赖。
- **按需启动的系统发音**：单词详情、背诵、拼写反馈、听写与 AI 查词共用同一个 `WordSpeaker`，第一次点击才创建 TextToSpeech 引擎，应用退出时释放；优先选择已安装的离线英文语音，兼容系统预装引擎与用户自行安装的第三方引擎；设备缺英文语音或合成失败时按钮变灰并给出提示，不会出现「点了没反应」。
- **Android 15（API 35）适配**：`enableEdgeToEdge` + `WindowInsets.safeDrawing` 统一处理状态栏与手势区；底部导航自己消费 `navigationBars` inset，页面内容底边与卡片顶边对齐，实测无遮挡、切换无 Layout Jump；`values-night/styles.xml` 覆写窗口背景，避免深色冷启动时长时间白屏。

## 项目架构

```text
.
├── app/src/main/java/com/example/cet6vocabulary/
│   ├── MainActivity.kt                    应用入口、底部导航、页面路由状态、全局背景
│   ├── data/
│   │   ├── model/                         Word / LearningRecord / Exam / DailyActivity / DayIndex
│   │   ├── ai/                            AiClient（HTTP）、AiPrompts（提示词与解析）、
│   │   │                                  AiSettings（服务商与密钥）、AiAssistant
│   │   ├── settings/AppSettings.kt        主题、每日目标与提醒时间
│   │   ├── local/database/AppDatabase.kt  Room 数据库（version = 4）与手写迁移
│   │   ├── local/dao/                     LearningRecord / StudyProgress / WordBook / DailyActivity
│   │   ├── local/entity/                  四张表对应的 Entity
│   │   └── repository/                    WordRepository、LearningRecordRepository、
│   │                                      DailyActivityRepository、StudyProgressRepository、
│   │                                      WordBookRepository、ExamRepository、ExamJsonParser、
│   │                                      LearningDataTransfer
│   ├── notification/                      StudyReminder、到点广播与开机重挂闹钟
│   ├── presentation/
│   │   ├── model/                         LearningStatistics、DailyStudy、ReadingAnswerSheet、
│   │   │                                  ReviewWords、ArticleWords（纯函数，不依赖 Compose）
│   │   └── screens/                       首页 / 单词 / 背诵 / 拼写 / 我的 / 单词本 / 待复习 /
│   │                                      真题 / 作答判分 / 答题卡 / 设置 / AI 助手
│   └── ui/
│       ├── components/                    底部导航、动效组件、Lucide 图标、基础组件
│       └── theme/                         Color / Dimens / Motion / Shape / Type / Theme
├── app/src/main/assets/cet6/              10 个 CET-6 词汇 JSON（运行时资源）
├── app/src/main/res/                      应用图标、主题样式、values-night
├── app/src/test/                          JVM 单元测试（纯函数 + AI 客户端）
├── app/src/debug/                         Debug 专属：明文 HTTP 开关与学习记录播种广播
├── app/src/androidTest/                   自定义 Instrumentation 校验程序
├── docs/                                  开发记录
├── build.gradle.kts / settings.gradle.kts / gradle.properties
└── gradle/wrapper/                        Gradle 8.10.2 Wrapper
```

数据流向：词汇 JSON → `WordRepository` → 页面；用户行为 → Repository → Room；页面读取 Room 与词库计算 `LearningStatistics`。项目按 UI、展示模型、Repository、本地数据层分层组织，**没有实现 ViewModel、依赖注入或 Clean Architecture**，本文不做这类包装。

## 数据组织

- 词库共 **1495** 个 CET-6 高频词汇，分布在 `app/src/main/assets/cet6/` 的 **10** 个 JSON 文件中。
- 词汇 ID 范围是 **1-1500**，其中 **1251-1255 是词库自身的断档**（所以是 1495 而不是 1500），不是加载丢失。因此单词详情页显示的「词库进度」取该词在已加载列表中的位置，而不是它的 ID。
- 每条记录字段为 `id` / `word` / `phonetic` / `partOfSpeech` / `meaning`。
- 学习记录、背诵进度、单词本、每日打卡与 AI 生词存在本地 Room（`learning_records`、`study_progress`、`word_book`、`daily_activity`、`ai_word`），数据库文件位于应用私有目录，不会上传。
- 每日打卡的 `dayIndex` 是「1970-01-01 起的天数」，按用户时区换算，不存字符串日期，排序与连续天数计算都是整数比较。
- 根目录 `词汇json文件/` 是词库的原始来源副本，不属于运行时资源，已被 `.gitignore` 排除，不进入仓库。

## 真题数据说明

真题原始资料受版权与再分发限制，不在本项目的公开范围内：

- 公开仓库不包含 `真题json文件/` 目录，也没有任何真题 JSON、试卷 PDF 或听力音频。
- 公开 Release 提供的 APK 同样不含真题数据：`app/build.gradle.kts` 默认不把该目录挂进 assets，只有本地显式开启开关时才会打进安装包。
- 真题模块的源码（`ExamRepository`、`ExamJsonParser`、真题页面、阅读判分与答题卡）完整保留，题目数据结构与解析逻辑可以直接参考。
- **从本仓库克隆后直接构建，真题列表会进入「真题数据加载失败」错误态并提供「重新加载」按钮**（安装包内没有题库数据，`ExamRepository` 抛出 `ExamDataException`），返回即可正常使用其余功能；词汇、背诵、拼写、单词本不受影响。
- 本项目不提供绕过该限制获取真题数据的方式。

本地持有真题资料、需要继续调试真题模块时，把资料放在根目录 `真题json文件/`（该目录已被 Git 忽略），再执行：

```powershell
.\gradlew.bat assembleDebug "-Pcet6.localExamAssets=true"
```

不带这个开关的每一次构建，产物里都不含真题数据。该开关只能通过 Gradle 命令行属性传入，写进 `local.properties` 不生效。

## 本地运行

环境要求：

- JDK 17
- Android SDK Platform 35（`ANDROID_HOME` 指向 SDK，或用 Android Studio 打开项目由它提供）
- Gradle 8.10.2（仓库自带 Wrapper，无需本机安装 Gradle）

用 Android Studio 打开仓库根目录，等待 Gradle Sync 完成，选择 `app` 直接 Run 即可。仓库不包含 `local.properties`，也不要提交它（已被 Git 忽略）。

## 构建 APK

Windows PowerShell，在项目根目录执行：

```powershell
.\gradlew.bat clean
.\gradlew.bat assembleDebug --no-daemon --max-workers=1 --console=plain
```

Debug 产物：

```text
app/build/outputs/apk/debug/app-debug.apk
```

Release 变体默认开启 R8 混淆与资源压缩。签名材料不提交进仓库，按下面两种方式之一提供：

- 仓库根目录的 `keystore.properties`（已被 Git 忽略）：

```properties
storeFile=E:/path/to/release.jks
storePassword=...
keyAlias=...
keyPassword=...
```

- 环境变量 `CET6_KEYSTORE_FILE` / `CET6_KEYSTORE_PASSWORD` / `CET6_KEY_ALIAS` / `CET6_KEY_PASSWORD`（CI 用这种方式）。

两者都没有时，`assembleRelease` 仍然可以构建，只是产物为未签名的 `app-release-unsigned.apk`，不能直接安装：

```powershell
.\gradlew.bat assembleRelease --no-daemon --max-workers=1 --console=plain
# app/build/outputs/apk/release/app-release.apk        已签名（提供了签名材料时）
# app/build/outputs/mapping/release/mapping.txt        混淆映射，按版本存档
```

开启 R8 后 release 包约 1.8 MB；同版本 debug 包在 18-22 MB 之间浮动（是否带真题资源、是否增量构建都会影响体积）。

安装到已连接的设备：

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

说明：中文路径在部分环境下会触发 Android Gradle Plugin 的路径检查，`gradle.properties` 已包含 `android.overridePathCheck=true`；项目放在英文路径时该开关不影响构建。

## 测试与 CI

### JVM 单元测试

`app/src/test/` 下有 102 个 JUnit 用例，覆盖纯函数模块与 AI 层：

- `LearningStatistics`（5）：学习概览、正确率、掌握度分级。
- `ReadingScoring`（13）：单题与整卷判分、答案回退、无答案题不计满分。
- `ReviewWords`（9）：到期口径、旧数据兜底、排序与计数。
- `ReviewSchedule`（5）：1→120 天的间隔阶梯、由时间戳反推上次间隔、答对升档、答错立即到期、连续答对走完整条阶梯。
- `ArticleWords`（11）：候选词筛选与排序、勾选顺序不影响提示词、3-12 个的上下限。
- `DayIndex`（7）：纪元零点、闰年、跨年连续、时区换算、星期与日期标签。
- `DailyStudy`（8）：连续打卡的今天 / 昨天 / 断档口径、今日去重计数、最近 7 天窗口、目标完成度。
- `WeeklyStudy`（5）：14 天边界、跨日单词去重、学习 / 练习拆分、空周期与正确率除零。
- `LearningDataJson`（4）：v1 文件兼容、v2 打卡往返、未来版本与非法 `dayIndex` 拒绝。
- `StudyReminder`（4）：提醒时间在今天 / 已过 / 正好当前分钟 / 跨月的下一天计算。
- `AiClient`（10）：对着本地 `ServerSocket` 起一个假服务，断言请求行、Bearer 头、模型名、响应解析，以及 401 / 429 / 非 JSON / 连接失败的错误文案；另有 URL 拼接与状态码文案。
- `AiPrompts`（21）：markdown 代码块与夹带解释的 JSON 提取、字段缺失回退、短文段落与逐段翻译解析、单词高亮范围（大小写、词形变化、整词、重叠、正则元字符）与词数统计。

```powershell
.\gradlew.bat testDebugUnitTest --no-daemon --console=plain
# 报告：app/build/reports/tests/testDebugUnitTest/index.html
```

AI 客户端的测试需要真实的 `org.json` 实现，因此 `testImplementation` 里额外加了 `org.json:json`（单元测试拿到的 `android.jar` 只有抛异常的桩）。

### Instrumentation

`app/src/androidTest/.../LearningRecordPersistenceTest.kt` 中的 `PersistenceInstrumentation` 继承 `Instrumentation` 而不是 JUnit `@Test` 类，`app/build.gradle.kts` 已把 `testInstrumentationRunner` 指向它。它用一串 `check(...)` 断言跑完整条链路，任一断言失败即返回 `RESULT_CANCELED` 并打印堆栈。

覆盖内容：词汇加载（1495 条、ID 序列与 1251-1255 断档、字段非空、英文与中文释义搜索）、Room 学习记录重启后一致、掌握度推导、每日打卡随练习写入且背诵重复查看不重复计数、单词本迁移、背诵进度持久化、真题 JSON 解析、阅读答题卡推导、阅读判分（全对 / 错一题 / 未作答、正确答案回退到 `answerKey`、正确率与满分计算）、待复习选词（到期时间、旧数据兜底、排序与计数），以及学习数据导出 / 导入（JSON 往返一致、v1 兼容、格式与版本校验、覆盖式导入、清除后四表为空）。

```powershell
.\gradlew.bat assembleDebugAndroidTest --no-daemon --max-workers=1 --console=plain
.\gradlew.bat connectedDebugAndroidTest --no-daemon --max-workers=1 --console=plain
```

三个必须知道的口径：
1. 因为 runner 被替换成自定义 `Instrumentation`，`connectedDebugAndroidTest` 生成的 XML 永远是 `tests="0"`，结论来自 instrumentation 自身输出的 `result` 字段，不能表述成「N 个测试通过」。
2. 校验程序包含真题断言，因此**只在带 `-Pcet6.localExamAssets=true` 构建的包上才会通过**；公开仓库默认构建没有真题数据，直接运行会在真题解析这一步失败。另外 `connectedDebugAndroidTest` 结束后会卸载被测应用并清掉学习数据，回归期间可用 `adb install -r` 配合 `adb shell am instrument -w`（runner 为 `com.example.cet6vocabulary.data.PersistenceInstrumentation`）手动运行以避免清数据。
3. `gradle.properties` 里的 `org.gradle.jvmargs` 不要加 `-Dfile.encoding=UTF-8`：中文项目路径下，Gradle 用守护进程默认字符集写 worker 的 classpath `@argfile`，而 Windows 的 java 启动器按系统 ANSI 代码页读取，两者不一致会让 JVM 单测全部报 `ClassNotFoundException`。Java 源码编码已在 `app/build.gradle.kts` 里单独指定为 UTF-8。

### AI 助手的端到端验证

`app/src/debug/` 里有三样只在 debug 构建存在的东西：`usesCleartextTraffic="true"`、一个把前 N 个词标成已练习的广播接收器、以及明文 HTTP 能力。它们用于在没有真实密钥的情况下验证整条链路：

```powershell
adb shell am broadcast -a com.example.cet6vocabulary.SEED_RECORDS `
    -n com.example.cet6vocabulary/.debug.SeedLearningRecordsReceiver --ei count 3
```

配合仓库外的一个本地假服务（监听 `127.0.0.1:8787`，模拟 OpenAI Chat Completions），把设置里的服务商选「自定义」、接口地址填 `http://10.0.2.2:8787/v1`，就能在模拟器里走完「测试连接 → 查词 → 生成短文 → 断网错误提示」全流程。release 构建没有这些开关，只接受 https 地址。

### CI

[`.github/workflows/android.yml`](.github/workflows/android.yml) 在推送到 `main` 与 Pull Request 时运行 `testDebugUnitTest`、`lintDebug`、`assembleDebug`，并上传测试报告、lint 报告与 debug APK。CI 不运行 Instrumentation（没有模拟器），也不构建 release（仓库里没有签名材料）。v1.2.0 推送后首次真实运行，三步全部通过（run `45113412790`，4m11s）。

## 版本与更新

当前版本 `v1.3.0`（`versionCode = 4`），Tag `v1.3.0` 指向本版的发布提交。

### v1.3.0

- 系统 TTS 单词发音：单词详情、背诵卡、拼写反馈与 AI 查词共用同一个懒加载 `WordSpeaker`，兼容系统预装与用户自装的第三方引擎；缺英文语音或合成失败时按钮置灰并提示。
- 每日目标与打卡：设置页可调 5-100 词的目标，首页显示今日进度与连续天数，「我的」页显示最近 7 天柱状图；打卡写入新表 `daily_activity`（数据库升到 v4）。
- 可选每日提醒：`AlarmManager` 按日闹钟 + 通知渠道，支持修改时间、开机后自动重挂；当天目标完成则不发通知。
- 待复习按 1 / 3 / 7 / 15 / 30 / 60 / 120 天间隔排期，答错立即到期，旧记录按掌握度兜底。
- 拼写页支持「听音拼写」，进入题目自动朗读，每题最多播放 3 次，判分与复习排期保持不变。
- 背诵页释义展开后可自评「记住了 / 还没记住」，同时更新掌握度、复习排期与当天练习量。
- 学习周报：最近 7 天与此前 7 天环比，学习 / 练习双系列柱状图，以及空周期学习引导。
- AI 生词本：AI 查词结果可一键收藏；词库里没有的词写入新表 `ai_word`（数据库升到 v5），在「我的单词本」的 AI 生词页查看、朗读与移除；词库里已有的词直接加入普通单词本。AI 生词不进入背诵、拼写与复习排期。
- 学习数据导出格式升到 `cet6-learning` v3，包含打卡与 AI 生词；v1 / v2 文件仍可导入。
- 自定义 Instrumentation 补齐到数据库 v5，并连同导出导入、AI 生词读写一起在模拟器上跑通。
- JVM 单测从 68 个增加到 113 个。

### v1.2.0

- 新增 AI 助手（首页与「我的」两个入口）：查词库里没有的单词；从练过的单词里自己勾选 3-12 个，生成高亮目标词、带逐段中文翻译的复习短文。支持智谱 GLM-4-Flash、硅基流动等免费 OpenAI 兼容接口，自备 API Key。
- 新增「待复习」：练习过但掌握度≤1 级的单词，答对一次即离开列表。
- 单词详情页可直接加入 / 移出单词本，并显示该词的学习记录。
- 新增设置页：跟随系统 / 浅色 / 深色主题、学习数据导出与覆盖式导入（带格式与版本校验）、清除学习数据。
- 阅读专项支持单题判分、答题卡与整卷逐题回顾。
- 词库改为异步加载，消除首帧阻塞与启动崩溃风险；「词库学习进度」按已加载列表中的位置计算，不再受 ID 断档影响。
- 页面、阅读作答、AI 查词结果与选词在旋转和进程回收后不再丢失；单词本返回落在来源页。
- 工程化：68 个 JVM 单测、GitHub Actions CI、release 签名与 R8（安装包从 17.5 MB 降到 1.8 MB）。
- 真题模块自本版起从首页移除入口（代码保留，暂不继续开发）。

### v1.1.0

- CET-6 词库由 781 扩充至 1495 词（10 个 JSON）。
- 新增 CET-6 真题模块：真题列表、写作 / 听力 / 阅读 / 翻译四个部分的详情组织、阅读专项作答流程。
- 新增阅读答题卡，分组与题号范围由 JSON 结构推导。
- 底部导航重构为 Liquid Glass 选中态动画，图标替换为自建 Lucide 体系。
- 新增 Aurora 与粒子背景、首页动效卡片（聚光灯 / 倾斜 / 磁吸 / 流光文字）。
- 新增全局 Reduce Motion（含 TalkBack 触摸浏览降级）。
- 统一 Design Token：`Dimens` / `Motion` / `Shape` / `Color`。
- 深色模式适配，修复深色冷启动长时间白屏。
- 修复词库 ID 断档导致的进度显示问题：进度改按已加载列表中的位置计算。
- 把真题原始数据从公开仓库与公开安装包中隔离出去。

### v1.0.0

首个完整版本：词汇浏览与搜索、顺序 / 随机背诵、拼写练习、学习记录与掌握度、我的单词本、自定义五项底部导航、Room 本地持久化，共 781 词。

**APK 下载**：前往 [GitHub Releases](https://github.com/lee688033-lgtm/LittleMaoDan-English/releases)。v1.3.0 提供的是 R8 混淆 + 资源压缩后的**签名 release APK**（约 1.8 MB），由项目自己的发布密钥签名；该密钥保存在开发机本地、不进仓库，后续版本必须继续使用同一密钥才能覆盖安装。APK 不提交进 Git 仓库。

## 界面截图

> 截图取自 v1.3.0 签名 release 包（前 8 张摄于 v1.2.0，后 3 张摄于 v1.3.0），设备为 1080×2400 / 420dpi 的 API 35 模拟器。原图在 [`docs/screenshots/`](docs/screenshots/)。

| 首页 | 单词列表 | 单词详情 | 背诵 |
| --- | --- | --- | --- |
| <img src="docs/screenshots/01-首页.png" width="220"> | <img src="docs/screenshots/02-单词列表.png" width="220"> | <img src="docs/screenshots/03-单词详情.png" width="220"> | <img src="docs/screenshots/04-背诵.png" width="220"> |

| 拼写反馈 | AI 查词 | AI 选词 | AI 复习短文 |
| --- | --- | --- | --- |
| <img src="docs/screenshots/05-拼写反馈.png" width="220"> | <img src="docs/screenshots/06-AI查词.png" width="220"> | <img src="docs/screenshots/07-AI选词.png" width="220"> | <img src="docs/screenshots/08-AI复习短文.png" width="220"> |

| 今日学习 | 学习周报 | AI 生词本 |
| --- | --- | --- |
| <img src="docs/screenshots/09-今日学习.png" width="220"> | <img src="docs/screenshots/10-学习周报.png" width="220"> | <img src="docs/screenshots/11-AI生词本.png" width="220"> |

## 已知限制

- 真题的写作、听力、翻译与整套练习是占位页；阅读已有判分与正确率，但错题尚未落库，也没有逐题解析（真题 JSON 未提供 `explanation`）。
- 真题模块自 1.2.0 起没有界面入口：首页的「真题训练」卡片已换成 AI 助手，相关代码与页面仍在仓库里，但没有可达路径。
- 克隆仓库后默认构建没有真题数据；真题模块自 1.2.0 起也没有界面入口，列表页的错误态只会在 `-Pcet6.localExamAssets=true` 的本地调试包里通过代码路径访问到。
- 仓库不包含签名密钥；未提供 `keystore.properties` 或 `CET6_*` 环境变量时，release 产物是未签名包，不能直接安装。已发布的 v1.2.0 APK 是用开发机本地密钥签名的，仓库里没有这份密钥。
- 两处 IDE Preview 的示例数据仍沿用旧词库范围（`(1..781)`、`(1..936)`），只影响 Android Studio 里的预览画面，不影响运行时数据。
- 词库 ID 存在 1251-1255 断档，任何依赖连续 ID 的逻辑都需要特别处理。
- 打卡的「学习量」是当天碰过的不同单词数，不衡量学习时长；同一天在背诵与拼写里各看一次同一个词只算一个。
- 打卡按设备当前时区的自然日切分，跨时区旅行或手动改系统日期会让“今天”跟着变。
- 每日提醒用 `AlarmManager.setWindow` 只挂“下一次”，每次响过再由接收器重挂第二天；窗口 10 分钟，不申请精确闹钟权限，所以系统省电策略下仍可能延迟几分钟到十几分钟，也不保证国内厂商 ROM 的后台清理策略下一定送达。用户在系统里关掉本应用通知后，设置页的开关不会自动同步为关闭。
- 导出的 JSON 是本应用专用格式，不兼容其他应用或旧版本；导入只做格式与版本校验，不校验 `wordId` 是否存在于当前词库。
- 强制浅色 / 深色时，系统窗口背景仍跟随系统资源，冷启动第一帧可能出现系统主题色，随后由 Compose 覆盖。
- 动效的像素级观感未经主观验收。
- AI 助手需要自备 API Key，仓库里没有任何内置密钥；免费额度、速率限制与模型可用性由服务商决定，「智谱 / 硅基流动」两个预设只是把地址与模型名填好，能否调用取决于账号额度。
- 真实服务商只用智谱 GLM-4-Flash 免费档验收过（2026-11-23，release 包）：测试连接、查词、生成短文、404 错误文案、断网超时都通过；硅基流动预设与自定义接口没有实测。
- 免费模型对长度的遵守不稳定：实测要求 180-220 词，模型给出 108 词；界面会标出实际词数，不做自动重试。
- AI 查词结果默认不落库、不留历史，只有点收藏才写入；AI 生词不参与学习统计、掌握度与复习排期，也不会出现在「练过的单词」选词列表里。AI 生词只有单条释义文本，没有词形变化处理。
- 导出格式是 `cet6-learning` v3（v2 增加打卡、v3 增加 AI 生词），旧版本应用只认 v1，导入新文件会被拒绝；新版本仍能读入 v1 / v2 文件，缺的数组按空处理。
- 一篇短文一次最多选 12 个单词：再多会让模型把单词硬塞进句子，反而看不出复习效果；选词列表只包含练过的词，未练习的词不会出现。
- AI 助手没有流式输出，模型慢时只能等整段返回（读超时 90 秒）。
- API Key 以明文保存在应用私有 `SharedPreferences`，只保证不进入导出文件、不写入日志；没有使用 `EncryptedSharedPreferences`。
- AI 生成内容可能有事实或语法错误，页面已注明「仅用于复习」。
- debug 构建允许明文 HTTP（为了本地假服务），release 构建只允许 https 且没有 debug 的播种广播。
- 发音使用系统 TextToSpeech，不内置音频：设备没有安装英文语音包、TTS 引擎不可用或合成失败时无法发声，按钮会置灰并提示检查系统「文字转语音」设置。精简模拟器镜像的 Google TTS 常见这种失败；本次已在 AVD 上安装 eSpeak 并导入语音数据完成发声验收。
- 项目尚未选择开源许可证，默认法律状态是「保留所有权利」。

## 后续规划

1. 阅读错题本（真题模块暂缓）：把判分结果写入 Room，并与词汇待复习合并成同一个复习入口。
2. AI 助手：流式输出、按 Section 精读短文，以及把 AI 生词接入自建的练习流程（需要给生词一套独立的 id 与判分记录）。
3. 听力、写作、翻译专项，或者收掉这几个占位页。
4. 补齐词库 1251-1255 空档并继续扩充。
5. 把自定义 Instrumentation 校验拆成可枚举的 JUnit 用例。
6. 补充版本发布说明与更新日志模板。

## 开发记录

- [`CHANGELOG.md`](CHANGELOG.md)：各版本的新增、变更、修复与测试结论。
- [`docs/踩坑日志.md`](docs/踩坑日志.md)：按时间顺序记录的开发问题、根因与验证方式，涵盖 Compose 动效、Edge-to-edge 与 Insets、Room 迁移、Gradle 参数、APK 资源隔离、发布流程等。
- [`docs/开发阶段项目检查报告.md`](docs/开发阶段项目检查报告.md)：v1.1.0 发布前的仓库与构建检查快照，属历史文档，结论以 README 与 Release Notes 为准。

## 第三方素材与许可

- 底部导航与五个页面的图标几何取自 [Lucide](https://lucide.dev)（ISC 许可），按官方 24×24 SVG 逐命令转换为 `ImageVector`，未引入运行时依赖。
- AndroidX、Compose、Room、Material 3 依各自的 Apache License 2.0 使用。
- Gradle Wrapper 脚本依 Apache License 2.0 分发。
- 词汇 JSON 由项目自行整理维护，字段与范围见[数据组织](#数据组织)。
- CET-6 真题原始资料不随本仓库与安装包分发。

## License

License 待确定。本项目当前未附带许可证文件，默认「保留所有权利」。
