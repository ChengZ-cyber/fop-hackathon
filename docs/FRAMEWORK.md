# StudyPal — 系统设计 v2

> FOP Hackathon / WIX1002 · Track 6 Creative Content & Media · SDG 4 Quality Education
> 截止：**10 Dec 2026, 11:00 pm**
> 这份文件是全组的"合约"：class 名、method 签名、文件格式都以这里为准。要改请先在群里说，再更新这份文件。

---

## 1. 产品概念

学生养一只 AI 学习伙伴（猫或龙）。每次记录学习，伙伴获得 XP、升级、进化；每升一级，AI 根据伙伴的性格写出**伙伴故事的下一章**，学生在学习中逐章解锁一本只属于自己的故事书。

**为什么属于 Creative Content & Media**：AI 生成的个性化内容（故事章节、伙伴对话）是产品核心，学习数据是"驱动故事的燃料"。
**SDG 4**：用游戏化和叙事激励学生养成持续学习的习惯；周报给出学习建议。

---

## 2. 用户角色和功能

### Student
| # | 功能 | 规则 |
|---|---|---|
| S1 | 注册 / 登录 | username 3–15 位，只能字母和数字，不能重复；password ≥ 4 位 |
| S2 | 创建伙伴 | 每个学生只能创建 1 次；选 CAT 或 DRAGON；名字 1–12 字符 |
| S3 | 记录学习（AI 解析） | 自由输入一句话 → AI 解析成 `科目\|分钟\|心情`；AI 失败或格式错 → 改用手动表单 |
| S4 | 记录学习（手动） | 分钟 1–240；当天累计不能超过 240；心情只能是 HAPPY / NORMAL / TIRED |
| S5 | 伙伴反应 | 记录后伙伴按自己的性格说一句话（AI；失败用预设句子） |
| S6 | 下一天 | 结算连续天数，进入下一天 |
| S7 | 商店购买 | 金币不足 → 报错；背包满（5 格）→ 报错 |
| S8 | 使用道具 | Food 马上加 XP；Toy 作用在下一次学习 |
| S9 | 故事书 | 按章节阅读已解锁的故事 |
| S10 | 周报 | 最近 7 天统计 + AI 建议，存成 `.txt` |

### Admin
| # | 功能 | 规则 |
|---|---|---|
| A1 | 登录 | 预设账号 `admin / admin123`（写在 seed 文件里） |
| A2 | 新增商店道具 | 选 FOOD / TOY；名字不能空、不能有 `\|`；价格 > 0；ID 自动生成（F001、T001…） |
| A3 | 删除商店道具 | ID 不存在 → 报错；已经在学生背包里的不受影响 |
| A4 | 查看所有学生 | username、伙伴、等级、金币、连续天数 |

---

## 3. 游戏规则（数值）

### XP
```
base     = minutes / 5                      (整数除法)
mood     = HAPPY 1.2 | NORMAL 1.0 | TIRED 0.8
species  = companion.getSpeciesMultiplier(minutes, mood)   ← 多态
             Cat:    mood == HAPPY  → 1.2，否则 1.0
             Dragon: minutes >= 60  → 1.2，否则 1.0
streak   = streak >= 7 → 1.2 | streak >= 3 → 1.1 | 否则 1.0
buff     = 有 XP_BOOST → 1.5，否则 1.0

xpEarned = (int) Math.round(base × mood × species × streak × buff)
```
**验算**
- 猫，60 分钟，HAPPY，streak 3：12 × 1.2 × 1.2 × 1.1 = 19.008 → **19 XP**
- 龙，60 分钟，HAPPY，streak 0：12 × 1.2 × 1.2 × 1.0 = 17.28 → **17 XP**
- 龙，45 分钟，NORMAL，streak 0：9 × 1.0 × 1.0 × 1.0 = **9 XP**

### 金币
- 每次记录：`minutes / 10`（有 COIN_BOOST 就 ×2）
- 每升 1 级：+20（不受 COIN_BOOST 影响）
- `StudyResult.getCoinsEarned()` = 这次**全部**拿到的金币（学习金币 + 升级奖励），`getMessage()` 也显示这个总数
- **验算**：猫，60 分钟，HAPPY，streak 6，有 COIN_BOOST，390 → 409 XP（Lv4 → Lv5）：学习金币 6 × 2 = 12，升 1 级 +20 → **32 coins**，message `"+19 XP, +32 coins"`

### 等级和进化
- `level = totalXp / 100 + 1`；距离下一级 `100 - totalXp % 100`
- 一次可能连升好几级（比如吃星星糖），每升一级都生成一章故事
- 进化阶段：Lv1–4 → 0，Lv5–9 → 1，Lv10+ → 2

| 阶段 | Cat | Dragon |
|---|---|---|
| 0 | Kitten | Dragon Egg |
| 1 | Cat | Baby Dragon |
| 2 | Cat King | Great Dragon |

### 下一天（nextDay）
```
if todayMinutes > 0        → streak++
else if streakShield       → streakShield = false（streak 不变）
else                       → streak = 0
day++ ; todayMinutes = 0
```
游戏内的日期用整数 `day`（Day 1, Day 2…），不用真实日期。

### Buff
- XP_BOOST、COIN_BOOST：在**下一次记录学习**后消失
- STREAK_SHIELD：在 nextDay 用掉后消失
- 同一种 buff 已经生效时不能再使用 → `InvalidInputException`

---

## 4. 商店道具（seed 初始数据）

| ID | 类型 | 名字 | 价格 | 效果 |
|---|---|---|---|---|
| F001 | FOOD | Dried Fish | 15 | +20 XP |
| F002 | FOOD | Energy Drink | 40 | +50 XP |
| F003 | FOOD | Star Candy | 80 | +100 XP |
| T001 | TOY | Yarn Ball | 30 | XP_BOOST（下一次 XP ×1.5） |
| T002 | TOY | Magic Book | 30 | COIN_BOOST（下一次金币 ×2） |
| T003 | TOY | Streak Charm | 60 | STREAK_SHIELD（断一天不断 streak） |

> 界面和数据一律用英文：评审看得懂，也避免中文编码问题。

---

## 5. Class 设计

### 5.1 继承（3 组）

```
User (abstract)                Companion (abstract)               ShopItem (abstract)
 ├─ Student                     ├─ Cat                              ├─ Food
 └─ Admin                       └─ Dragon                           └─ Toy
```

| Abstract method | 子类不同的行为 |
|---|---|
| `User.getRole()` / `toFileLine()` | Student 存游戏进度；Admin 只存账号 |
| `Companion.getSpeciesMultiplier(int, String)` | 猫看心情，龙看时长 |
| `Companion.getStageName()` | 两种不同的进化名称 |
| `Companion.getPersonality()` | AI prompt 用的性格描述（猫：慵懒傲娇；龙：热血爱挑战） |
| `Companion.getFallbackLine()` | AI 失败时的预设台词 |
| `ShopItem.use(Student)` | Food 加 XP；Toy 加 buff |
| `ShopItem.toFileLine()` | 不同的存档格式 |

### 5.2 全部 class（package 名在括号里）

| # | Class | 类型 | 负责人 | 作用 |
|---|---|---|---|---|
| 1 | `User` (model) | abstract | Yunxian | username、password |
| 2 | `Student` (model) | User 子类 | Yunxian | coins、day、todayMinutes、streak、3 个 buff、Companion、Inventory |
| 3 | `Admin` (model) | User 子类 | Yunxian | 管理员 |
| 4 | `UserManager` (service) | class | Yunxian | `User[] users` + `userCount`；注册、登录、查找、读写 users.txt / companions.txt |
| 5 | `FileManager` (service) | class | Yunxian | 读写 txt 的工具方法、escape、seed 复制 |
| 6 | `AIHelper` (ai) | class | Yunxian | `ask(feature, prompt)`、读 config.txt、HttpURLConnection、手动 JSON、写 ai_log.txt |
| 7 | `Companion` (model) | abstract | Jianbao | name、totalXp；getLevel()、getStage()、addXp() |
| 8 | `Cat` (model) | Companion 子类 | Jianbao | |
| 9 | `Dragon` (model) | Companion 子类 | Jianbao | |
| 10 | `ShopItem` (model) | abstract | Jianbao | id、name、price |
| 11 | `Food` (model) | ShopItem 子类 | Jianbao | xpValue |
| 12 | `Toy` (model) | ShopItem 子类 | Jianbao | effect：XP_BOOST / COIN_BOOST / STREAK_SHIELD |
| 13 | `Inventory` (model) | class | Jianbao | `ShopItem[] items = new ShopItem[5]` + `count` |
| 14 | `ShopManager` (service) | class | Jianbao | `ShopItem[]` + count；购买、admin 增删、读写 shop.txt / inventory.txt |
| 15 | `StudyLog` (model) | class | Jiahao | 一次学习记录 |
| 16 | `StudyResult` (model) | class | Jiahao | logStudy 的返回结果（XP、金币、有没有升级/进化、反应台词、新章节） |
| 17 | `GameEngine` (service) | class | Jiahao | XP 规则、logStudy、nextDay、useItem、AI 解析学习记录 |
| 18 | `StoryChapter` (model) | class | Jiahao | chapterNo、level、text |
| 19 | `StoryManager` (service) | class | Jiahao | 生成章节（AI + fallback）、读写 stories.txt |
| 20 | `ReportGenerator` (service) | class | Jiahao | 周报统计 + AI 建议，写到 reports/ |
| 21 | `ApiServer` (web) | class | Cheng | HttpServer、静态网页、所有 /api 路由 |
| 22 | `JsonUtil` (web) | class | Cheng | 拼接 JSON 回应、escape；AIHelper 也可以用 |
| 23 | `Main` | class | Cheng | 读取所有数据、启动 server、打印网址 |

### 5.3 Custom exceptions（package `exception`）

| Exception | 什么时候 throw | 在哪里 catch | 负责人 |
|---|---|---|---|
| `AIServiceException` | 没有 key、断网、HTTP 错误、回应解析失败 | 每个用到 AI 的 service（改用 fallback） | Yunxian |
| `AuthException` | 登录失败、username 重复 | ApiServer | Yunxian |
| `InvalidInputException` | 空值、含 `\|`、数字格式错、分钟不在 1–240、心情不对、ID 不存在、buff 已经生效 | ApiServer | Yunxian |
| `DailyLimitExceededException` | 当天累计超过 240 分钟 | ApiServer | Jiahao |
| `InsufficientCoinsException` | 金币不够 | ApiServer | Jianbao |
| `InventoryFullException` | 背包已满 5 格 | ApiServer | Jianbao |

> 6 个 exception 的 class 文件已经由 Cheng 在 Phase 0 建好（`src/exception/`，都 `extends Exception`，有一个收 `String message` 的 constructor），**不用再写一次**。表里的"负责人"= 在自己的 method 里 throw 它、并且在 video 里讲解它的人。

ApiServer 统一 catch，回传 `{"ok":false,"error":"InsufficientCoinsException","message":"..."}`。前端把 exception 名字和 message 显示出来，**录 video 时正好可以展示每个 exception 被 catch**。

---

## 6. Method 签名（大家照这个写，前后端就能接上）

### 6.1 存档规则（重要）
- **service method 只改内存里的数据，不用自己存档。** `ApiServer` 每次处理完一个成功的修改请求（POST），就会依次调用 `userManager.saveAll()`、`shopManager.saveAll(userManager)`、`gameEngine.saveLogs()`、`storyManager.saveAll()`
- 例外：`AIHelper` 自己 append `ai_log.txt`；`ReportGenerator` 自己写周报文件
- 程序启动时 `Main` 按这个顺序读取：`FileManager.ensureDataFiles()` → `userManager.loadAll()` → `shopManager.loadAll(userManager)` → `gameEngine.loadLogs()` → `storyManager.loadAll()`

### 6.2 签名

> **全部加 `public`**：下面为了简洁没写 `public`，但 class 分在不同 package（model / service / ai / exception / web），所以每个 class、constructor、method 都要写成 `public`，不然别的 package 用不到，编译会失败。（private 的 field 和只在 class 内部用的 helper method 除外。）

```java
// ===== Yunxian =====
// User (abstract)
User(String username, String password)
String getUsername()
String getPassword()
abstract String getRole()            // "STUDENT" / "ADMIN"
abstract String toFileLine()

// Student extends User
Student(String username, String password)          // 新学生：coins 0、day 1、其余 0 / false
Companion getCompanion()            void setCompanion(Companion c)     // 还没创建时是 null
Inventory getInventory()
int  getCoins()         void addCoins(int amount)   void spendCoins(int amount)
int  getDay()           void setDay(int day)
int  getTodayMinutes()  void setTodayMinutes(int m)
int  getStreak()        void setStreak(int s)
boolean hasXpBoost()      void setXpBoost(boolean b)
boolean hasCoinBoost()    void setCoinBoost(boolean b)
boolean hasStreakShield() void setStreakShield(boolean b)

// Admin extends User
Admin(String username, String password)

// UserManager
UserManager()
Student   register(String username, String password) throws AuthException, InvalidInputException
User      login(String username, String password)    throws AuthException
Student   findStudent(String username)               // 找不到回传 null
Student[] getAllStudents()                           // 回传刚好长度的新 array
void      createCompanion(Student s, String species, String name) throws InvalidInputException
                                                     // 开头先检查：s.getCompanion() != null（已经有伙伴）→ InvalidInputException
void      loadAll()       // users.txt + companions.txt
void      saveAll()

// AIHelper
AIHelper(String configPath)                          // 例如 new AIHelper("config.txt")
String ask(String feature, String prompt) throws AIServiceException
       // feature = "PARSE" / "REACTION" / "STORY" / "REPORT"（写进 ai_log.txt 的第 2 栏）
       // 成功时自动 append 一行 timestamp|feature|reply 到 data/ai_log.txt

// FileManager（全部 static）
void     ensureDataFiles()                 // data/ 缺少的文件从 seed/ 复制
String[] readLines(String path)            // 不能用 Files.readAllLines（它回传 List）
void     writeLines(String path, String[] lines, int count)
void     appendLine(String path, String line)
String   escape(String text)               // 存进 txt 前用。顺序很重要：先 \ → \\，再换行 → \n，最后 | → /
                                           // （先处理 \ 本身，不然原文里的 \ 加 n 会被 unescape 误认成换行）
String   unescape(String text)             // 从左到右读：\\ → \，\n → 换行（| 换成 / 是单向的，不用还原）
                                           // 注意：\uXXXX 不归这里管，那是 AIHelper 解析 AI 回传的 JSON 时就要还原的（见坑 #4）

// ===== Jianbao =====
// Companion (abstract)
Companion(String name, int totalXp)
String getName()
int    getTotalXp()
int    getLevel()                    // totalXp / 100 + 1
int    getStage()                    // 0 / 1 / 2
int    getXpIntoLevel()              // totalXp % 100
int    getXpToNextLevel()            // 100 - totalXp % 100
void   addXp(int amount)
abstract String getSpecies()          // "CAT" / "DRAGON"
abstract double getSpeciesMultiplier(int minutes, String mood)
abstract String getStageName()
abstract String getPersonality()
abstract String getFallbackLine()
// Cat(String name, int totalXp)、Dragon(String name, int totalXp)

// ShopItem (abstract)
ShopItem(String id, String name, int price)
String getId()   String getName()   int getPrice()
abstract String getType()                       // "FOOD" / "TOY"
abstract String getEffectText()                 // 给画面显示，例如 "+20 XP"、"Next study XP x1.5"
abstract String use(Student s) throws InvalidInputException   // 回传给用户看的讯息
abstract String toFileLine()
// Food(String id, String name, int price, int xpValue)
// Toy(String id, String name, int price, String effect)    effect = XP_BOOST / COIN_BOOST / STREAK_SHIELD

// Inventory
public static final int CAPACITY = 5           // ApiServer 的 /api/inventory 用它回传 capacity
Inventory()                                    // 容量 CAPACITY
void       add(ShopItem item) throws InventoryFullException
ShopItem   remove(int slot)   throws InvalidInputException   // slot 从 0 开始（0–4），超出范围或空格子 → InvalidInputException
                                               // 删除后把后面的道具往前移，保持连续、没有空洞
ShopItem[] getItems()                          // 回传刚好长度的新 array；getItems()[i] 就是 slot i
int        getCount()
boolean    isFull()

// ShopManager
ShopManager()
ShopItem[] getItems()
String  buy(Student s, String itemId) throws InsufficientCoinsException, InventoryFullException, InvalidInputException
void    addItem(String type, String name, int price, String valueOrEffect) throws InvalidInputException
void    removeItem(String itemId) throws InvalidInputException
void    loadAll(UserManager um)       // shop.txt + inventory.txt（把道具放进每个学生的 Inventory）
void    saveAll(UserManager um)

// ===== Jiahao =====
// StudyLog
StudyLog(String username, int day, String subject, int minutes, String mood, int xp, int coins)
// 每个字段都有 getter；String toFileLine()

// StoryChapter
StoryChapter(String username, int chapterNo, int level, String text, boolean fromAI)
// 每个字段都有 getter；fromAI = false 代表是 fallback 预设章节

// StudyResult（logStudy / useItem 的回传结果）
StudyResult()                 // 空的 constructor：数字 0、boolean false、String ""、newChapters 是长度 0 的 array
                              // logStudy / useItem 算到哪里就用 setter 填到哪里
// 每个 getter 都有对应的 setter：setMessage(String)、setXpEarned(int)、setCoinsEarned(int)、setLeveledUp(boolean)、
// setNewLevel(int)、setEvolved(boolean)、setNewStageName(String)、setReaction(String)、setAiAvailable(boolean)、
// setNewChapters(StoryChapter[])
String  getMessage()          // 给用户看的总结，例如 "+19 XP, +32 coins"
int     getXpEarned()
int     getCoinsEarned()      // 学习金币 + 升级奖励的总数（见第 3 节）
boolean isLeveledUp()
int     getNewLevel()
boolean isEvolved()
String  getNewStageName()
String  getReaction()         // 伙伴的话；useItem 时可以是 ""
boolean isAiAvailable()       // 有任何 AI 调用失败就是 false → 画面要显示 fallback 提示
StoryChapter[] getNewChapters()

// GameEngine
public static final int DAILY_LIMIT = 240       // ApiServer 的 /api/status 用它回传 dailyLimit
GameEngine(StoryManager storyManager, AIHelper ai)
String[]    parseStudyText(String text) throws AIServiceException, InvalidInputException  // {subject, minutes, mood}
StudyResult logStudy(Student s, String subject, int minutes, String mood)
                    throws InvalidInputException, DailyLimitExceededException
                    // 开头先检查：s.getCompanion() == null（还没创建伙伴）→ InvalidInputException
String      nextDay(Student s)                    // 回传给用户看的讯息
StudyResult useItem(Student s, int slot) throws InvalidInputException   // slot 从 0 开始；Food 可能导致升级 → 也要生成故事
                    // 开头先检查：s.getCompanion() == null → InvalidInputException（不然 Food 加 XP 会 NullPointerException）
                    // 先 item.use(s) 再 inventory.remove(slot)：use 失败（buff 已经生效）时道具不会被用掉
StudyLog[]  getAllLogs()                          // 回传刚好长度的新 array
void        loadLogs()
void        saveLogs()

// StoryManager
StoryManager(AIHelper ai)
StoryChapter[] generateChapters(Student s, int fromLevel, int toLevel, String recentSubjects)  // 内部 catch AIServiceException → fallback
StoryChapter[] getChapters(String username)
void           loadAll()
void           saveAll()

// ReportGenerator
ReportGenerator(AIHelper ai)
String generateWeekly(Student s, StudyLog[] allLogs)   // 回传报告内容，同时写到 reports/weekly_<username>_day<N>.txt
```

---

## 7. AI 功能

全部经过 `AIHelper.ask(feature, prompt)`。每一个都要有 fallback。feature 用这 4 个：解析 `PARSE`、故事 `STORY`、周报 `REPORT`、伙伴反应 `REACTION`。

| 优先级 | 功能 | Prompt 重点 | Fallback |
|---|---|---|---|
| Must | 解析学习记录 | 规定只回传 `subject\|minutes\|mood` 一行；回来后检查格式和范围 | 格式错 → `InvalidInputException`；AI 失败 → 前端显示手动表单 |
| Must | 故事章节 | 伙伴名字 + `getPersonality()` + 等级 + 上一章摘要 + **最近学习的科目**（让故事和学生的学习内容有关）；限制 120 字以内 | 每个物种各有 10 章预设故事，并提示 "AI unavailable – offline chapter" |
| Must | 周报建议 | 7 天统计数据 → 3 条具体建议 | 报告照样生成，建议栏写 "AI advice unavailable" |
| Should | 伙伴反应 | 性格 + 这次学了什么、多久、心情；1–2 句 | `getFallbackLine()`，并提示 AI 暂时不可用 |
| Could | 伙伴日记 | 每次 nextDay 写一篇 | 不写 |

**Fallback 的硬性规定**（guideline 要求）：AI 失败时，画面上一定要显示清楚的提示（例如 "AI service unavailable, showing offline content"），不能悄悄换成预设内容；其他功能照常运作。

**AIHelper 一定要设 timeout**：`setConnectTimeout(10000)`、`setReadTimeout(30000)`。超时就 throw `AIServiceException`，不然断网时网页会一直卡住。
⚠️ **待查 guideline**：如果 guideline 硬性规定 timeout 秒数，就照 guideline；没有规定就保持 30 秒（AI 写故事常常超过 10 秒，太短会一直走 fallback）。
**URL 写法**：JDK 20 以后 `new URL(String)` 已经 deprecated，用 `URI.create(url).toURL()`。

**`config.txt` 格式**（不能 commit，repo 里放 `config.example.txt`）
**API key**：全组共用一个就够。用私讯传给组员，每个人在自己电脑的 repo 根目录建 `config.txt`。不能 commit、不能截图到群里、不能写进 `.java`。测试 fallback 时把 key 改错或断网就好，省 credits。

```
API_KEY=your_key_here
API_URL=https://...        ← 等 ILMUCode 文档确认
MODEL=...                  ← 等 ILMUCode 文档确认
```

---

## 8. 数据文件

全部放 `data/`，分隔符用 `|`，**一律用 UTF-8 读写**。每次数据改动后立刻存档。

| 文件 | 格式 | 例子 |
|---|---|---|
| `users.txt` | `STUDENT\|username\|password\|coins\|day\|todayMinutes\|streak\|xpBoost\|coinBoost\|shield` | `STUDENT\|ali\|1234\|56\|4\|60\|2\|false\|true\|false` |
| | `ADMIN\|username\|password` | `ADMIN\|admin\|admin123` |
| `companions.txt` | `username\|species\|name\|totalXp` | `ali\|CAT\|Mochi\|340` |
| `shop.txt` | `FOOD\|id\|name\|price\|xpValue` | `FOOD\|F001\|Dried Fish\|15\|20` |
| | `TOY\|id\|name\|price\|effect` | `TOY\|T001\|Yarn Ball\|30\|XP_BOOST` |
| `inventory.txt` | `username\|` + 整个道具的 fileLine | `ali\|FOOD\|F002\|Energy Drink\|40\|50` |
| `study_logs.txt` | `username\|day\|subject\|minutes\|mood\|xp\|coins` | `ali\|3\|Java\|60\|HAPPY\|19\|6` |
| `stories.txt` | `username\|chapterNo\|level\|fromAI\|text`（text 已 escape；fromAI = true/false，重启后才分得出哪章是 offline） | `ali\|2\|3\|true\|Mochi yawned...\nShe found...` |
| `ai_log.txt` | `timestamp\|feature\|reply`（reply 已 escape） | `2026-12-05 14:22\|STORY\|Mochi yawned...` |
| `reports/weekly_<user>_day<N>.txt` | 普通文字报告 | |

- **inventory 存整个道具**：admin 删掉商店里的道具后，学生背包里的照样能用
- **escape**：故事和 AI 回答里有换行和 `|`，存档前要先 escape，不然一行会被拆坏

### ⚠️ 避免 Git conflict：seed 文件夹
- `seed/` 放初始数据（admin 账号 + 6 个道具 + 1 个 demo 学生），**commit 进 repo**
- **demo 学生**：`demo / demo123`，Day 8、streak 6、Lv4 差一点进化、有一些金币和学习记录。录 video 和 Stage 2 现场评审时用它，一下子就能展示进化、连续 7 天加成、周报，不用现场从零开始玩
- `data/` 写进 `.gitignore`，每个人测试时产生的数据不会上传
- 程序启动时，如果 `data/` 里缺少某个文件，就从 `seed/` 复制过去
- 最后打包 zip 时**要记得把 `data/` 一起放进去**

---

## 9. 前后端连接

```
浏览器 (web/*.html, *.css, *.js)
   │  fetch("/api/...")   body 用 form-urlencoded（Java 用 URLDecoder 解码，比 JSON 简单）
   ▼
ApiServer  (com.sun.net.httpserver.HttpServer，JDK 自带，port 8080)
   │  记住 currentUser（本地单人使用，登录时设定，登出时清空）
   │  多线程：setExecutor(线程池)，CSS / 图片不会被慢的 AI 请求卡住；
   │          处理 /api 的 method 加 synchronized，一次只处理一个 API 请求，数据和存档才安全
   ▼
UserManager / ShopManager / GameEngine / StoryManager / ReportGenerator
   ▼
data/*.txt
```
**规则：JS 只负责显示和发请求，所有计算和规则判断都在 Java。**

### API 列表
回应一律是 JSON：成功 `{"ok":true, ...}`，失败 `{"ok":false,"error":"ExceptionName","message":"..."}`

| Method | Path | 参数 | 回传重点 | 后端调用 |
|---|---|---|---|---|
| POST | `/api/register` | username, password | ok | UserManager.register |
| POST | `/api/login` | username, password | role, hasCompanion | UserManager.login |
| POST | `/api/logout` | | | |
| GET | `/api/me` | | loggedIn、role、username、hasCompanion（每个页面载入时用来判断要不要跳转） | |
| POST | `/api/companion/create` | species, name | | UserManager.createCompanion |
| GET | `/api/status` | | 伙伴名、物种、等级、阶段名、XP、距下一级、金币、day、todayMinutes、streak、buffs | |
| POST | `/api/study/parse` | text | subject, minutes, mood（AIServiceException 或 InvalidInputException 时都多回传 `fallback:true`） | GameEngine.parseStudyText |
| POST | `/api/study/log` | subject, minutes, mood | xp、coins、leveledUp、evolved、reaction、newChapters | GameEngine.logStudy |
| POST | `/api/day/next` | | message、day、streak（shield 有没有被用掉写在 message 里） | GameEngine.nextDay |
| GET | `/api/shop` | | coins、items（含 effectText） | ShopManager.getItems |
| POST | `/api/shop/buy` | itemId | message、coins | ShopManager.buy |
| GET | `/api/inventory` | | items | Inventory.getItems |
| POST | `/api/inventory/use` | slot（从 0 开始） | 完整 StudyResult | GameEngine.useItem |
| GET | `/api/story` | | chapters | StoryManager.getChapters |
| POST | `/api/report/weekly` | | reportText、filePath | ReportGenerator.generateWeekly(s, gameEngine.getAllLogs()) |
| GET | `/api/admin/items` | | items | ShopManager.getItems |
| POST | `/api/admin/items/add` | type, name, price, valueOrEffect | | ShopManager.addItem |
| POST | `/api/admin/items/delete` | itemId | | ShopManager.removeItem |
| GET | `/api/admin/students` | | students | UserManager.getAllStudents |

Admin 的路由要先检查 `currentUser` 是不是 Admin，不是就回传错误。
每个字段的完整 JSON 格式写在 `docs/scope-cheng.md`（前后端之间的合约，由 Cheng 维护）。

### 页面
| 页面 | 内容 | 对应的 backend 负责人（讲解时互相配合） |
|---|---|---|
| Login / Register | 登录、注册 | Yunxian |
| Create Companion | 选猫或龙、取名字 | Jianbao |
| Home | 伙伴形象（按阶段变化）、状态、AI 记录框 + 手动表单、伙伴反应、下一天按钮 | Jiahao |
| Shop & Inventory | 商店列表、背包 5 格、使用道具 | Jianbao |
| Story Book | 一页一章，上一页 / 下一页 | Jiahao |
| Weekly Report | 统计、AI 建议、文件存放位置 | Jiahao |
| Admin | 道具管理、学生列表 | Yunxian / Jianbao |

---

## 10. 项目结构

```
fop-hackathon/
├── src/
│   ├── Main.java
│   ├── model/       User, Student, Admin, Companion, Cat, Dragon, ShopItem, Food, Toy,
│   │                Inventory, StudyLog, StudyResult, StoryChapter
│   ├── service/     UserManager, ShopManager, GameEngine, StoryManager, ReportGenerator, FileManager
│   ├── ai/          AIHelper
│   ├── exception/   6 个 exception
│   └── web/         ApiServer, JsonUtil
├── web/             index.html … css/ js/ images/
├── seed/            初始数据（commit）
├── data/            运行时的数据（gitignore，交 zip 时要放进去）
├── reports/
├── config.example.txt
├── CLAUDE.md
├── docs/            FRAMEWORK.md（这份文件）+ 每个人的 scope 文件：scope-cheng.md、scope-yunxian.md、scope-jianbao.md、scope-jiahao.md
│                    先读这份 FRAMEWORK，再读自己的 scope；两者不一致时以 FRAMEWORK 为准
│                    ⚠️ 这份文件不要改名成 DESIGN.md：前端用的 Impeccable skill 会把任何地方的 DESIGN.md 当成它自己的视觉设计文件，可能会覆盖
├── DESIGN.md        视觉设计规范（颜色、字体、组件），由 Impeccable 在做完第一批页面后生成
└── README.md        运行说明
```
编译和运行（任何 IDE 都可以）：
```
javac -encoding UTF-8 -d out src/Main.java src/*/*.java
java -cp out Main
→ 打开 http://localhost:8080
```

---

## 11. 分工和时间

| 成员 | Backend | 前端讲解时配合的页面 |
|---|---|---|
| **Cheng** | ApiServer、JsonUtil、Main + **所有网页** + 伙伴图片（猫、龙各 3 个阶段，自己画或用 SVG，不能用有版权的图） | 全部（负责 GUI） |
| **Yunxian** | User、Student、Admin、UserManager、FileManager、AIHelper、AIServiceException、AuthException、InvalidInputException | Login、Admin |
| **Jianbao** | Companion、Cat、Dragon、ShopItem、Food、Toy、Inventory、ShopManager、InsufficientCoinsException、InventoryFullException；Report 的 7 Conclusion + 封面 + 汇整排版 | Create Companion、Shop |
| **Jiahao** | StudyLog、StudyResult、GameEngine、StoryChapter、StoryManager、ReportGenerator、DailyLimitExceededException | Home、Story、Report |

> Exception 那一栏 = 负责 throw 和讲解的人；6 个 class 文件已经由 Cheng 建好（见第 5.3 节）。

### 开工流程（避免互相覆盖）
1. Cheng 先建好所有 class 的空壳（stub）：签名照第 6.2 节、回传假数据、写 `// TODO(名字)`，合并进 `main` 后**在群里通知**
2. **收到通知之前不要自己建 class 文件**，不然会和 stub 冲突
3. 收到通知后 `git pull origin main`，从 `main` 开自己的 branch，**直接在 stub 文件里**把假数据换成真正的 code
4. 已经合并进 `main` 的正式 code（例如 Yunxian 的 `FileManager`）不会再建 stub，负责人直接在上面改
5. 只改自己负责的文件；需要改别人的 class 或这份 FRAMEWORK → 先在群里说

| 日期 | 目标 |
|---|---|
| 12/1–12/2 | 全组看完这份设计并确认；Cheng 建项目骨架：每个 class 先写好空的 method（回传假数据），能编译、能跑 + CLAUDE.md + .gitignore + seed |
| 12/3 | **Yunxian 先完成 FileManager 和 AIHelper**（大家都要用，手动 JSON 风险最高）；Cheng 用假数据画页面 |
| 12/3–12/6 | 各自把空 method 换成真正的 code（每人自己的 branch，PR 合并）。**每合并一个就马上在网页上测**，不要等到最后才一次接起来 |
| 12/7 | 补齐还没接好的部分；准备 demo 学生数据和 fallback 故事 |
| 12/8 | 全功能测试：断网测 fallback、故意输入错误、重启测 reload |
| 12/9 | Report + 录 video（每人讲自己的部分） |
| 12/10 | 预留时间，11pm 前交 |

---

## 12. 常见坑

1. **不能用任何 Collection 存对象**，包括 `Files.readAllLines`（回传 List）。读文件用 BufferedReader 一行一行读进 `String[]`
2. **全组统一用 JDK 25**（和课程一样）。JDK 18 以后默认编码就是 UTF-8，所以照课本用 `PrintWriter` / `BufferedReader` 读写就不会有中文乱码问题；如果有人用旧版 JDK，要手动指定 `StandardCharsets.UTF_8`
3. **Array 满了**：每个 array 都有固定容量（users 100、shop items 50、logs 2000、chapters 每人 50），add 前先检查
4. **手动 JSON**：送出去前把 `\` `"` 换行 escape；收回来后要把 `\n` `\"` 还原，**还有 `\uXXXX`**（AI 回答里的特殊符号、emoji 常常是这种格式，不处理就会显示成 `\u2019` 这种乱码）
   - 找回答结尾的 `"` 时，不能直接用 `indexOf("\"")`，要跳过前面有 `\` 的引号，不然回答里一出现引号就会被截断
5. **AI 回答格式不可靠**：解析学习记录时，一定要检查 split 之后是不是刚好 3 段、分钟是不是数字、心情是不是 3 个之一
6. **AI 回应慢**：一次记录学习可能要等 AI 回应 2–3 次（反应 + 升级故事），网页要显示 loading，按钮要先停用，避免重复点击。
   HttpServer 默认只有一个线程，等 AI 时连 CSS、图片都会卡住 → ApiServer 用线程池，API 部分加 synchronized（见第 9 节）
7. **现场评审可能没网**：Stage 2 前确认 fallback 全部能用，并准备手机热点
8. **`config.txt` 永远不能 commit**：骨架的第一个 commit 就要把它写进 `.gitignore`
9. 每个 class 和重要的 method 都要写 comment；变量命名清楚

---

## 13. 还没确定
- **AI timeout 秒数**：查 guideline 有没有硬性规定（见第 7 节）
- **周报的 filePath 和 AI fallback 提示**：`generateWeekly()` 只回传报告内容。(a) 文件路径目前只能由 ApiServer 照 `reports/weekly_<user>_day<N>.txt` 自己拼；(b) 前端不知道 AI 建议有没有失败，没办法显示 fallback 提示。待讨论：要不要改签名（例如回传一个 WeeklyReport 对象，含 text、filePath、aiAvailable）
- ILMUCode API 的网址、model 名字、request/response 格式（Yunxian 开始写 AIHelper 时再确认；网址和 model 都放在 config.txt，之后改不用动 code）

---

## 14. 课程 topics 对照（自然用到就好，不硬塞）

| 章节 | 在项目里自然出现的地方 |
|---|---|
| Ch2 Fundamentals | XP 公式的 casting 和 `Math.round`；`Integer.parseInt`；`Random` 随机挑 fallback 台词 |
| Ch3 Selection | 心情倍数、Toy 效果用 `switch`；登录用 `equals` 比较字符串；所有输入检查 |
| Ch4 Repetition | 读文件的 while loop；在 array 里搜索、统计 |
| Ch5 Arrays | 所有对象都存在 array + counter；linear search 找用户 / 道具；删除时把后面的元素往前移；（可选）Admin 学生排行榜用 bubble/selection sort 按等级排序 |
| Ch6 Methods | 参数、返回值、array 当参数和返回值；（可选）method overloading |
| Ch7 File I/O | `PrintWriter` + `FileOutputStream`（`true` = append，用在 ai_log）；`BufferedReader.readLine()`；`File.exists()` 判断要不要从 seed 复制 |
| Ch8 Class | constructor、private + getter/setter、`static` 计数器生成道具 ID、`static final` 常量（MAX、倍数）、`toString`、package |

> 继承、多态、custom exception 不在 Ch2–8 的课件里，但 guideline 规定要做，按设计第 5 节做就好。
