# Jiahao 的工作范围（Job Scope）— 游戏规则 + 故事 + 周报

> 给 Claude Code：请先完整阅读 `docs/FRAMEWORK.md`（全组的合约：class 名、method 签名、数值、文件格式都以它为准），再读这份文件。
> 这份文件只包括 **Jiahao 负责的部分**。其他组员的 class **只能调用，不能修改**。
> 这份文件和 `FRAMEWORK.md` 有不一致的地方 → 以 `FRAMEWORK.md` 为准，并在群里提出。FRAMEWORK 没写清楚的地方，不要自己决定接口，先在群里问。

---

## 0. 背景

- 项目：StudyPal，一个 AI 学习伙伴养成游戏（FOP Hackathon + WIX1002 group assignment）
- 架构：网页前端 → `ApiServer`（Cheng）→ 各组员的 Java backend → `data/*.txt`
- 环境：全组统一 **JDK 25**、VS Code、Windows
- 编译和运行（在 repo 根目录）：
  ```
  javac -encoding UTF-8 -d out src/Main.java src/*/*.java
  java -cp out Main
  ```

### Jiahao 负责的东西
| 部分 | 内容 |
|---|---|
| model | `StudyLog`、`StudyResult`、`StoryChapter` |
| service | `GameEngine`、`StoryManager`、`ReportGenerator` |
| exception | `DailyLimitExceededException`：class 文件已经建好，你负责在 `logStudy` 里 throw，并在 video 里讲解 |
| 内容 | 每个物种 10 章 **fallback 预设故事**（猫 10、龙 10，英文、原创） |
| Video | 讲解自己的 class；配合讲 Home、Story、Report 页面 |
| Report | 章节等群里分配 |

**优先顺序**：`StudyLog` / `StoryChapter` / `StudyResult` → `GameEngine.logStudy` + `nextDay` → `StoryManager` → `GameEngine.useItem` / `parseStudyText` → `ReportGenerator`。
游戏的核心（记录学习 → 升级 → 解锁故事）都在你这里，是 demo 的主线。

---

## 1. 必须遵守的规则（违反会被扣分）

1. **不能用 Java Collections 存任何对象**：`ArrayList`、`List`、`Map`、`HashMap`、`Set` 都不能用，`Files.readAllLines`、stream 的 `toList()` 也不能用。只能用普通 array + 一个 `int` counter（`String.split()` 回传的是 array，可以用）。周报按科目统计时也不能用 Map，用两个平行的 array（`String[] subjects` + `int[] minutes`）
2. **所有 class、constructor、method 都要写 `public`**（见 `FRAMEWORK.md` 第 6.2 节开头），private 的 field 和内部 helper 除外
3. **签名一字不差照 `FRAMEWORK.md` 第 6.2 节**。可以多加 helper method，但不能改已经定好的签名
4. **所有游戏规则和计算都在你的 Java 里**，数值照 `FRAMEWORK.md` 第 3 节，网页和 `ApiServer` 不会帮你算
5. **service method 只改内存里的数据，不自己存档**（`FRAMEWORK.md` 第 6.1 节）。例外：`ReportGenerator` 自己写周报文件
6. **每个 AI 功能都要有 fallback**：catch `AIServiceException` 后改用预设内容，并且让结果标记出"AI 不可用"（`StudyResult.setAiAvailable(false)`、`StoryChapter` 的 `fromAI = false`）。不能悄悄换成预设内容
7. **不要重新建 exception**：6 个都已经在 `src/exception/`，直接 `import exception.XxxException;` 来 throw
8. Exception 的 message 和所有显示给用户的文字都用**英文**
9. 读写文件用 Yunxian 的 `FileManager`（`readLines`、`writeLines`、`escape`、`unescape`）；调用 AI 用 Yunxian 的 `AIHelper.ask(feature, prompt)`
10. 每个 class 和重要的 method 都要写 comment，命名清楚。用到课外的东西时，在 comment 里用简单的英文解释
11. **不能改别人的文件**：`ApiServer`、`JsonUtil`、`Main`、`web/`、`seed/` 是 Cheng 的；Companion / 商店 / 背包是 Jianbao 的；User / FileManager / AIHelper 是 Yunxian 的。需要改 → 在群里说

---

## 2. 现在的状态（开工前必看）

- `DailyLimitExceededException` 已经在 `src/exception/`，不用再写
- Cheng 正在建**所有 class 的空壳（stub）**：签名正确、回传假数据、里面写 `// TODO(Jiahao): ...`；`GameEngine.DAILY_LIMIT` 常量和 `StudyResult` 的空 constructor + setter 也会建好
- stub 合并进 `main` 后，Cheng 会**在群里通知**（流程见 `FRAMEWORK.md` 第 11 节"开工流程"）。**收到通知之前，不要开始写 code**，不然你自己建的文件会和 stub 冲突（现在可以先读 FRAMEWORK 和这份文件，想好怎么写，也可以先写 fallback 故事的内容）
- 收到通知后 `git pull origin main`，**直接在 stub 文件里**把假数据换成真正的 code，不要另外建新文件
- `FileManager` 已经在 `main` 里（`src/service/FileManager.java`）。它的 `readLines` / `writeLines` / `appendLine` 目前还有 `throws InvalidInputException`，Yunxian 会照 FRAMEWORK 拿掉。如果你用到时他还没改完，先等他合并再 `git pull`，**不要自己改 `FileManager`**

---

## 3. 每个 class 要做什么

### 3.1 `StudyLog` / `StoryChapter` / `StudyResult`（`src/model/`）
- `StudyLog`：每个字段都有 getter；`toFileLine()` → `username|day|subject|minutes|mood|xp|coins`（`FRAMEWORK.md` 第 8 节）。`coins` 存这次拿到的全部金币（和 `coinsEarned` 一样）
- `StoryChapter`：每个字段都有 getter；`fromAI = false` 代表 fallback 预设章节
- `StudyResult`：`StudyResult()` 空 constructor（数字 0、boolean false、String `""`、`newChapters` 是长度 0 的 array）+ 每个字段的 getter / setter（`FRAMEWORK.md` 第 6.2 节）

### 3.2 `GameEngine`（`src/service/`）
- `StudyLog[] logs` 容量 2000 + `logCount`（`FRAMEWORK.md` 第 12 节）
- `public static final int DAILY_LIMIT = 240`

**`parseStudyText(text)`**
1. text 是空的 → `InvalidInputException`
2. prompt 规定 AI 只回传一行 `subject|minutes|mood`，mood 只能是 HAPPY / NORMAL / TIRED
3. `ai.ask("PARSE", prompt)`。`AIServiceException` **不要 catch**，直接往外丢（`ApiServer` 会回传 `fallback:true`，网页改显示手动表单）
4. 检查回答（`FRAMEWORK.md` 坑 #5）：split 后刚好 3 段、去掉空白、分钟是 1–240 的数字、mood 转成大写后是 3 个之一 → 否则 `InvalidInputException("AI reply was not in the expected format.")`
5. 回传 `{subject, minutes, mood}`（mood 已经是大写）。这里**不检查**每日上限，那是 `logStudy` 的事

**`logStudy(s, subject, minutes, mood)`**，顺序：
1. `s.getCompanion() == null` → `InvalidInputException`
2. subject 不能空、不能有 `|`；minutes 1–240；mood 只能是 HAPPY / NORMAL / TIRED → 否则 `InvalidInputException`
3. `todayMinutes + minutes > DAILY_LIMIT` → `DailyLimitExceededException`（例如 `"You can only study 30 more minutes today."`）
4. XP：照 `FRAMEWORK.md` 第 3 节的公式，`(int) Math.round(base × mood × species × streak × buff)`，species 倍数用 `companion.getSpeciesMultiplier(minutes, mood)`
5. 金币：`minutes / 10`，有 COIN_BOOST 就 ×2
6. 记下 `oldLevel`、`oldStage` → `companion.addXp(xp)` → 每升 1 级金币 +20（不受 COIN_BOOST 影响）→ `coinsEarned` = 学习金币 + 升级奖励（`FRAMEWORK.md` 第 3 节的验算：**+19 XP, +32 coins**）
7. 用掉 XP_BOOST 和 COIN_BOOST（设回 false）；STREAK_SHIELD 不动
8. `todayMinutes += minutes`；`s.addCoins(coinsEarned)`；新增一笔 `StudyLog`（array 满了 → `InvalidInputException`）
9. 伙伴反应：prompt = `getPersonality()` + 这次的科目、分钟、心情，1–2 句，`ai.ask("REACTION", ...)`。失败 → `companion.getFallbackLine()` + `aiAvailable = false`
10. 有升级 → `storyManager.generateChapters(s, oldLevel + 1, newLevel, 最近学习的科目)`，**每升一级一章**（连升 2 级就 2 章）。任何一章 `fromAI == false` → `aiAvailable = false`
11. 用 setter 填好 `StudyResult`：message 例如 `"+19 XP, +32 coins"`、`leveledUp`、`newLevel`、`evolved`（stage 有变）、`newStageName`、`reaction`、`newChapters`

**`nextDay(s)`**：照 `FRAMEWORK.md` 第 3 节的伪代码。回传给用户看的英文讯息，**shield 有没有被用掉要写在讯息里**（`ApiServer` 没有 `shieldUsed` 字段），例如：
- `"Day 9 begins. Streak: 7 days!"`
- `"You missed a day, but your Streak Charm protected your 6-day streak."`
- `"You missed a day. Your streak was reset."`

**`useItem(s, slot)`**，顺序（`FRAMEWORK.md` 第 6.2 节）：
1. `s.getCompanion() == null` → `InvalidInputException`（不然 Food 加 XP 会 NullPointerException）
2. `ShopItem[] items = s.getInventory().getItems()`；slot 不在 `0..items.length-1` → `InvalidInputException`
3. 记下 `oldLevel`、`oldStage`、`oldXp`
4. `String msg = items[slot].use(s)`：**先 use 再 remove**。Toy 的 buff 已经生效时 `use` 会 throw，这样道具不会被白白用掉
5. `s.getInventory().remove(slot)`（和 Jianbao 的约定：`getItems()[i]` 就是 slot `i`）
6. 有升级 → 每级 +20 金币、`generateChapters`，和 `logStudy` 一样
7. `StudyResult`：message = `msg`（升级的话加上金币），`xpEarned` = XP 增加了多少（Toy 是 0），`reaction` = `""`，没有调用 AI 时 `aiAvailable = true`

**`getAllLogs()` / `loadLogs()` / `saveLogs()`**：`data/study_logs.txt`，回传刚好长度的新 array；格式坏掉的行跳过，**不能 crash**

### 3.3 `StoryManager`（`src/service/`）
规则：`FRAMEWORK.md` 第 7 节
- 容量：每个学生最多 50 章（`FRAMEWORK.md` 第 12 节），array 怎么开由你决定
- `generateChapters(s, fromLevel, toLevel, recentSubjects)`：
  - 对 `fromLevel..toLevel` 的每一级生成一章；`chapterNo` = 这个学生现有章数 + 1（demo 学生已经有 3 章：Lv2、Lv3、Lv4，所以升到 Lv5 是第 4 章）
  - prompt：伙伴名字 + `getPersonality()` + 等级 + 上一章的摘要 + `recentSubjects`（让故事和学生学的东西有关），英文，**120 字以内**
  - `ai.ask("STORY", prompt)`，内部 catch `AIServiceException` → 用 fallback 预设故事，`fromAI = false`
  - 新章节加进内存，并回传这次新生成的章节
- **Fallback 故事**：猫、龙各 10 章（英文、原创、每章几句），按 `chapterNo` 挑（超过 10 章就循环）。可以用伙伴名字代入
- `getChapters(username)`：按章节顺序，回传刚好长度的新 array
- `loadAll()` / `saveAll()`：`data/stories.txt`，格式 `username|chapterNo|level|fromAI|text`，text 存档前 `FileManager.escape`，读回来 `unescape`

### 3.4 `ReportGenerator`（`src/service/`）
- `generateWeekly(s, allLogs)`：
  - 最近 7 个**游戏日**：`s.getDay() - 6` 到 `s.getDay()`，只算这个学生的记录
  - 统计：总分钟、记录次数、有学习的天数、每个科目的分钟（平行 array）、心情分布、总 XP、目前 streak
  - AI 建议：把统计数据给 `ai.ask("REPORT", ...)`，要 3 条具体建议。失败 → 建议栏写 `"AI advice unavailable"`，报告照样生成
  - 写到 `reports/weekly_<username>_day<N>.txt`（`reports/` 不存在就先建立），回传报告的全部文字
- **待讨论**（`FRAMEWORK.md` 第 13 节）：网页要显示文件路径和"AI 建议失败"的提示，但目前的签名只回传 String。**先照现在的签名做**，群里讨论决定后再一起改

---

## 4. 和别人的接口

| 谁 | 用你的什么 |
|---|---|
| Cheng（`ApiServer`、`Main`） | `GameEngine` 的全部 public method、`DAILY_LIMIT`、`StudyResult` 的 getter、`StoryManager.getChapters` / `loadAll` / `saveAll`、`ReportGenerator.generateWeekly` |

| 你用谁的 | 什么 |
|---|---|
| Yunxian | `Student` 的 getter / setter、`AIHelper.ask`、`FileManager` |
| Jianbao | `Companion`（`getLevel`、`getStage`、`getStageName`、`addXp`、`getSpeciesMultiplier`、`getPersonality`、`getFallbackLine`）、`ShopItem.use`、`Inventory.getItems` / `remove` |

---

## 5. 验收清单（交 PR 前自己测）

测试可以写一个临时的 `main`，**测试用的文件不要 commit**；`ApiServer` 完成后也可以直接在网页上测。

- [ ] `FRAMEWORK.md` 第 3 节的 3 个 XP 验算都对（19 / 17 / 9）
- [ ] 金币验算：猫 60 分钟 HAPPY、streak 6、有 COIN_BOOST、390 XP → +19 XP、+32 coins、升到 Lv5、进化成 Cat、生成第 4 章
- [ ] 一次连升 2 级（例如吃 Star Candy）→ 生成 2 章、金币 +40
- [ ] 当天累计 200 分钟后再记录 60 分钟 → `DailyLimitExceededException`；分钟 0 / 241、mood 写错、还没有伙伴 → `InvalidInputException`
- [ ] XP_BOOST、COIN_BOOST 在下一次记录后消失；STREAK_SHIELD 在 nextDay 用掉后消失
- [ ] nextDay 3 种情况：有学习 → streak +1；没学习但有 shield → streak 不变、shield 用掉；没学习也没 shield → streak 归 0；三种讯息都正确
- [ ] useItem：Toy 的 buff 已经生效时 → 报错，**道具还在背包里**；slot 超出范围 → `InvalidInputException`
- [ ] AI 断网 / key 错：解析丢出 `AIServiceException`；伙伴反应、故事、周报都改用 fallback，`aiAvailable` / `fromAI` 是 false，**不会 crash**
- [ ] AI 解析回答格式不对（少一段、分钟是 `abc`、mood 是 `SAD`）→ `InvalidInputException`
- [ ] 故事内容有换行和 `|`，存档 → 重启 → 读回来一样（`|` 会变成 `/`）
- [ ] 用 demo 学生（Day 8）生成周报，`reports/` 里有文件，内容只包含 Day 2–8 的记录
- [ ] 全程没用任何 Collection（包括周报统计）
- [ ] `javac -encoding UTF-8 -d out src/Main.java src/*/*.java` 编译通过

---

## 6. Demo 数据
- Cheng 的 `seed/` 里会有 demo 学生（Day 8、streak 6、Mochi 390 XP、3 章故事、最近 7 天的学习记录）。上线前和 Cheng 一起确认：seed 的故事和记录格式能被你的 `loadAll` / `loadLogs` 正确读进来
- 要改 seed 的内容 → 告诉 Cheng，不要自己改

## 7. Git 流程
- 从最新的 `main` 开自己的 branch（例如 `jiahao-engine`、`jiahao-story`），一个 class 或一组相关 class 一个 PR
- 开 PR 前 `git pull origin main`，处理 conflict，确认能编译
- commit 小一点、message 写清楚
- `config.txt` **永远不能 commit**

## 8. 自己要能讲清楚（video）
- XP 公式每一个倍数从哪里来，为什么 species 倍数是多态（`getSpeciesMultiplier`）
- 记录一次学习时，从检查输入到升级、进化、生成故事的完整流程
- AI 失败时怎么 fallback，用户在画面上怎么知道
- `DailyLimitExceededException` 在哪里 throw，最后怎么显示在网页上
