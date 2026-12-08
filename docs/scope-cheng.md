# Cheng 的工作范围（Job Scope）— GUI + 前后端连接

> 给 Claude Code：请先完整阅读 `docs/FRAMEWORK.md`，再读这份文件。
> 这份文件只包括 **Cheng 负责的部分**。其他组员的 class（Yunxian / Jianbao / Jiahao）**只能建空壳（stub），不能替他们写真正的逻辑**。

---

## 0. 背景

- 项目：StudyPal，一个 AI 学习伙伴养成游戏（FOP Hackathon + WIX1002 group assignment）
- 架构：网页前端（HTML/CSS/JS）→ `ApiServer`（Java，JDK 自带的 `com.sun.net.httpserver.HttpServer`）→ 组员写的 Java backend → `data/*.txt`
- 环境：全组统一 **JDK 25**、VS Code、Windows
- 截止：10 Dec 2026, 11:00 pm

### Cheng 负责的东西
| 部分 | 内容 |
|---|---|
| Phase 0 | 项目骨架：所有 class 的 stub、seed 数据、`.gitignore`、`config.example.txt`、`README.md`、`CLAUDE.md` |
| Java | `ApiServer`、`JsonUtil`、`Main` |
| 前端 | 7 个页面 + 共用的 CSS/JS |
| 图片 | 伙伴图片：猫、龙各 3 个阶段，共 6 张 SVG |
| Report | 3.5 Frontend and Connection to the Backend、4 Screenshots |
| Video | 开场介绍、live demo、讲解前后端怎么连接 |

---

## 1. 必须遵守的规则（违反会被扣分）

### Java（包括 Cheng 自己写的 `ApiServer`、`JsonUtil`、`Main`）
1. **不能用 Java Collections 存任何对象**：`ArrayList`、`List`、`Map`、`HashMap`、`Set` 等全部不能用，`Files.readAllLines`、stream 的 `toList()` 也不能用。只能用普通 array + 一个 `int` counter
   - 读取 `HttpExchange` 的 header（`getRequestHeaders().getFirst(...)`）可以，因为那是 library 自己的东西，我们没有用它存数据
   - 解析请求参数**不能**放进 Map，要用 `String[][]`（例如 `params[i][0]` 是 key，`params[i][1]` 是 value）
2. **JSON 不能用任何 library**（Gson、Jackson、org.json 都不行），一律用 String 方法手动组装
3. **所有游戏规则和计算都在 Java backend**。`ApiServer` 只负责：读参数 → 调用组员的 method → 把结果转成 JSON。它不能自己算 XP、判断规则
4. 每个 class 和重要的 method 都要写 comment，命名清楚、缩进一致
5. 尽量只用课程教过的 Java（变量、if/switch、loop、array、method、file I/O、class）。必须用到课外的东西（`HttpServer`、lambda、`URLDecoder`）时，在 comment 里用简单的英文解释它在做什么，因为 Cheng 要在 video 里讲解

### 前端
1. **只用纯 HTML / CSS / JavaScript**：不能用 React、Vue、Tailwind、npm、任何 build 工具。Evaluator 只会照 README 在 repo 根目录编译（`javac ...`）、运行 `java -cp out Main`，然后打开浏览器（一定要在根目录运行，不然找不到 `web/`、`data/`、`config.txt`）
2. **不能用外部 CDN、Google Fonts 或任何网络资源**（现场评审可能没网）。字体用系统字体，或者把字体文件放进 `web/`
3. **JS 不能有游戏逻辑**：XP、金币、等级、规则检查全部来自 API 的回传，JS 只负责显示
4. 界面一律用**英文**
5. 每个 API 请求都要：
   - 显示 loading，并且先停用按钮（AI 请求可能要 5–20 秒）
   - 失败时显示 **exception 名字 + message**，例如 `InsufficientCoinsException: You need 15 more coins.`（录 video 时要展示每个 custom exception 被 catch）
   - 回传里有 AI fallback 时，**要明显地显示提示**，例如 "AI is unavailable right now — showing offline content."（guideline 规定 fallback 时要有清楚的提示）

---

## 2. Phase 0 — 项目骨架（最优先，组员要靠它开工）

用 branch `skeleton`，完成后马上开 PR 合并进 `main`。

**目前进度**：6 个 exception、空的 `web/` / `reports/` 文件夹、新版 FRAMEWORK 已经合并（PR #5）；Yunxian 的 `FileManager` 也已经合并（PR #4）。还差：其余 class 的 stub、`seed/`、`CLAUDE.md`、检查 `README.md`。
**组员都在等 stub**（他们的 scope 写着"收到 Cheng 通知才开工"），stub 合并后一定要在群里通知。

### 2.1 文件夹结构
照 `FRAMEWORK.md` 第 10 节建立：
```
src/Main.java
src/model/  src/service/  src/ai/  src/exception/  src/web/
web/  web/css/  web/js/  web/images/
seed/  reports/  docs/
```

### 2.2 所有 class 的 stub
- 照 `FRAMEWORK.md` 第 5.2、5.3、6.2 节，建出**全部** class 和 exception，method 签名要**一字不差**，并且全部加 `public`（见 `FRAMEWORK.md` 第 6.2 节开头）
- **不要覆盖组员已经写好的 code**：建之前先 `git fetch` 看组员的 branch。stub 只放假数据，**不要把组员 branch 上的 code 复制过来替他们搬**
- **跳过 `FileManager`**：`src/service/FileManager.java` 已经是 Yunxian 的正式版本（PR #4），**不要建 stub、不要改它**。它目前还缺 `ensureDataFiles()`，而且 `readLines` / `writeLines` / `appendLine` 多了 `throws InvalidInputException`，这些由 Yunxian 修（见 `docs/scope-yunxian.md` 第 2.2 节）
  - 所以 stub 里**不要调用** `FileManager`（stub 只回传假数据，本来也用不到）
  - `Main` 的 stub 先不要调用 `FileManager.ensureDataFiles()`，写 `// TODO(Cheng): call FileManager.ensureDataFiles() after Yunxian adds it`，不然编译不过
- 每个 stub method 回传**假数据**（`GameEngine.DAILY_LIMIT`、`Inventory.CAPACITY` 两个常量也要在 stub 里建好；`StoryManager` 读写 stories.txt 要包括 fromAI 字段），让 `ApiServer` 和网页在组员完成之前就能跑。例如：
  - `UserManager.login()`：任何账号都回传一个假的 `Student`（username = 输入的名字、有一只 Lv3 的猫）；username 是 `admin` 时回传 `Admin`
  - `GameEngine.logStudy()`：用 `new StudyResult()` + setter 回传固定的结果（+12 XP、+6 coins、伙伴说一句假台词）
- 每个 stub 里写 `// TODO(<组员名字>): ...`，说明要实现什么，名字照 `FRAMEWORK.md` 第 5.2 节的负责人
- Exception：6 个都要真正写好（很短），全部 `extends Exception`，有一个收 `String message` 的 constructor（✅ 已完成）
- 用 `javac -encoding UTF-8 -d out src/Main.java src/*/*.java` 确认**能编译**

### 2.3 Seed 数据
照 `FRAMEWORK.md` 第 4 节和第 8 节的格式建立 `seed/*.txt`：
- `users.txt`：`ADMIN|admin|admin123`，以及 demo 学生 `STUDENT|demo|demo123|...`（Day 8、streak 6、有一些金币）
- `companions.txt`：demo 的伙伴（例如 `demo|CAT|Mochi|390`，Lv4，差 10 XP 升到 Lv5 进化）
- `shop.txt`：6 个道具
- `inventory.txt`：demo 背包里放 1–2 个道具
- `study_logs.txt`：demo 最近 7 天的学习记录（周报才有内容）
- `stories.txt`：demo 已解锁的 3 章故事
- `ai_log.txt`：空文件

### 2.4 其他文件
- `.gitignore`：`config.txt`、`out/`、`data/`、`reports/*.txt`、`.vscode/`、`*.class`、`.claude/`（只有 Cheng 用 Impeccable 做 GUI，组员不需要）
- `.gitattributes`：目前是空文件，写入 `* text=auto`（避免 Windows / Mac 换行不同造成 conflict）
- `config.example.txt`：`API_KEY=` / `API_URL=` / `MODEL=` 三行，附 comment 说明
- `README.md`（英文，给 evaluator 看）：需要 JDK 25；怎么建 `config.txt`；编译和运行指令；打开 `http://localhost:8080`；demo 账号 `demo/demo123`、admin 账号 `admin/admin123`；没有 key 时程序会走 fallback，照样能用
- `CLAUDE.md`：把第 1 节的规则 + `FRAMEWORK.md` 第 12 节的常见坑写进去，让每个组员用 Claude Code 时都会遵守

---

## 3. Phase 1 — `JsonUtil`、`ApiServer`、`Main`

### 3.1 `JsonUtil`（`src/web/JsonUtil.java`）
- 全部写成 `public static`（`AIHelper` 在 `ai` package，也可能会用到）
- `public static String escape(String s)`：处理 `\`、`"`、换行、tab、`\r`
- 用 method overloading 组装字段（正好用到 Ch6 的 overloading）：
  ```java
  public static String field(String name, String value)
  public static String field(String name, int value)
  public static String field(String name, boolean value)
  public static String field(String name, double value)
  ```
- `public static String error(Exception e)`：回传 `{"ok":false,"error":"<e.getClass().getSimpleName()>","message":"<e.getMessage()>"}`

### 3.2 `ApiServer`（`src/web/ApiServer.java`）
- Constructor 收所有 manager：`ApiServer(UserManager um, ShopManager sm, GameEngine ge, StoryManager st, ReportGenerator rg)`
- `void start(int port)`：port 8080；如果 port 被占用，catch `BindException` 并显示清楚的讯息
- **多线程**：`server.setExecutor(Executors.newFixedThreadPool(8))`，不然等 AI 的 10–20 秒里连 CSS、图片都载不出来。处理 `/api` 的 method 加 `synchronized`，一次只处理一个 API 请求（`currentUser` 和组员的 array 都不是为多线程设计的，同时改会把数据或存档写坏）；静态文件不用 synchronized。两样都要在 comment 里用简单英文解释（video 要讲）
- **静态文件**：`/` → `web/index.html`；其他路径对应 `web/` 里的文件；按扩展名设置 Content-Type（html / css / js / svg / png）；路径里有 `..` 就拒绝；找不到回传 404
- **API 路由**：照第 4 节
- **参数解析**：POST body 是 `application/x-www-form-urlencoded`。读成 String → `split("&")` → `split("=", 2)` → `URLDecoder.decode(x, StandardCharsets.UTF_8)` → 存进 `String[][]`。写一个 `getParam(String[][] params, String name)` 用 loop 找
- **数字参数**：用 `Integer.parseInt`，`NumberFormatException` 要转成 `InvalidInputException`（"Minutes must be a number."）
- **登录状态**：用一个 field `User currentUser`。登录时设定，登出时设为 `null`。需要登录的路由，没登录就回传 `AuthException("Please log in first.")`；admin 路由检查 `currentUser instanceof Admin`
- **存档**：每个**成功**的 POST 请求处理完后，调用一个 `saveEverything()`，按顺序执行 `FRAMEWORK.md` 第 6.1 节的 4 个 `saveAll`
- **Exception 处理**：每个 handler 都用 try-catch，6 个 custom exception 一律用 `JsonUtil.error(e)` 回传。其他没预料到的 `Exception` 也要 catch，回传 `{"ok":false,"error":"ServerError","message":"..."}`，**程序绝对不能 crash**
- 所有回应：HTTP 200，`Content-Type: application/json; charset=utf-8`，用 UTF-8 bytes 写出

### 3.3 `Main`（`src/Main.java`）
1. `FileManager.ensureDataFiles()`
2. 建立 `AIHelper("config.txt")`、`UserManager`、`ShopManager`、`StoryManager`、`GameEngine`、`ReportGenerator`
3. 按 `FRAMEWORK.md` 第 6.1 节的顺序 load 数据
4. 启动 `ApiServer`
5. 印出 `StudyPal is running at http://localhost:8080`，然后用 `java.awt.Desktop.getDesktop().browse(...)` 自动打开浏览器（失败就只印网址，不能 crash）

---

## 4. API 合约（前后端唯一的约定）

**通用规则**
- GET 没有参数；POST 的 body 是 form-urlencoded（JS 用 `new URLSearchParams({...})`）
- 成功：`{"ok":true, ...}`
- 失败：`{"ok":false,"error":"ExceptionName","message":"..."}`
- 要登录的：除了 `/api/register`、`/api/login`、`/api/me` 以外全部都要
- 有 `aiAvailable:false` 时，前端要显示 fallback 提示

| # | Method + Path | 参数 | 成功时回传 | 调用 |
|---|---|---|---|---|
| 1 | `POST /api/register` | username, password | `message` | `um.register` |
| 2 | `POST /api/login` | username, password | `role`（STUDENT/ADMIN）、`username`、`hasCompanion` | `um.login` |
| 3 | `POST /api/logout` | | | |
| 4 | `GET /api/me` | | `loggedIn`；登录了的话再加 `role`、`username`、`hasCompanion` | |
| 5 | `POST /api/companion/create` | species（CAT/DRAGON）, name | | `um.createCompanion` |
| 6 | `GET /api/status` | | 见下面 | getters |
| 7 | `POST /api/study/parse` | text | `subject`、`minutes`、`mood` | `ge.parseStudyText` |
| 8 | `POST /api/study/log` | subject, minutes, mood | 见下面 StudyResult | `ge.logStudy` |
| 9 | `POST /api/day/next` | | `message`、`day`、`streak`（没有 shieldUsed，shield 的情况写在 message 里） | `ge.nextDay` |
| 10 | `GET /api/shop` | | `coins`、`items[]` | `sm.getItems` |
| 11 | `POST /api/shop/buy` | itemId | `message`、`coins` | `sm.buy` |
| 12 | `GET /api/inventory` | | `capacity`（用 `Inventory.CAPACITY`）、`items[]`（多一个 `slot`，从 0 开始） | `inventory.getItems` |
| 13 | `POST /api/inventory/use` | slot（从 0 开始） | 见下面 StudyResult | `ge.useItem` |
| 14 | `GET /api/story` | | `chapters[]` | `st.getChapters` |
| 15 | `POST /api/report/weekly` | | `reportText`、`filePath` | `rg.generateWeekly(s, ge.getAllLogs())` |
| 16 | `GET /api/admin/items` | | `items[]` | `sm.getItems` |
| 17 | `POST /api/admin/items/add` | type, name, price, valueOrEffect | `message` | `sm.addItem` |
| 18 | `POST /api/admin/items/delete` | itemId | `message` | `sm.removeItem` |
| 19 | `GET /api/admin/students` | | `students[]` | `um.getAllStudents` |

**`/api/status`**
```json
{"ok":true,
 "companion":{"name":"Mochi","species":"CAT","level":4,"stage":0,"stageName":"Kitten",
              "totalXp":390,"xpIntoLevel":90,"xpToNext":10},
 "coins":56,"day":8,"todayMinutes":30,"dailyLimit":240,"streak":6,
 "buffs":{"xpBoost":false,"coinBoost":true,"streakShield":false}}
```

**StudyResult（`/api/study/log`、`/api/inventory/use`）**
```json
{"ok":true,"message":"+19 XP, +32 coins","xpEarned":19,"coinsEarned":32,
 "leveledUp":true,"newLevel":5,"evolved":true,"newStageName":"Cat",
 "reaction":"Hmph, not bad... for a human.","aiAvailable":true,
 "newChapters":[{"chapterNo":4,"level":5,"text":"...","fromAI":true}]}
```

（接着上面 `/api/status` 的 demo：猫 60 分钟 HAPPY，streak 6，有 COIN_BOOST → 学习金币 6 × 2 = 12，升到 Lv5 +20 → `coinsEarned` 32。`coinsEarned` 是总数，算法见 `FRAMEWORK.md` 第 3 节。）

**`/api/study/parse` 失败时**：`AIServiceException`（AI 挂了）或 `InvalidInputException`（AI 回答格式不对）都多回传 `"fallback":true`，例如
`{"ok":false,"error":"AIServiceException","message":"...","fallback":true}`。前端看到 `fallback:true` 就显示手动表单（subject、minutes、mood 下拉选单）和 fallback 提示。

**常量**：`/api/status` 的 `dailyLimit` 用 `GameEngine.DAILY_LIMIT`，`/api/inventory` 的 `capacity` 用 `Inventory.CAPACITY`。ApiServer 里**不能**写死 240 或 5。

**待讨论**：`/api/report/weekly` 的 `filePath` 和 AI fallback 提示，见 `docs/FRAMEWORK.md` 第 13 节。

**物品** `items[]`：`{"id":"F001","type":"FOOD","name":"Dried Fish","price":15,"effectText":"+20 XP"}`
**章节** `chapters[]`：`{"chapterNo":1,"level":2,"text":"...","fromAI":false}`
**学生** `students[]`：`{"username":"demo","companionName":"Mochi","species":"CAT","level":4,"coins":56,"streak":6,"day":8}`（还没有伙伴的话：companionName 和 species 是 `""`，level 是 `0`）

---

## 5. Phase 2 — 前端页面（用 Impeccable skill 设计）

### 5.1 设计方向（给 Impeccable 的 brief）
- **用户**：大学生，在笔电上用；video 和现场评审会投影，所以要在 1366×768 和 1920×1080 都好看
- **风格**：温暖、可爱、有"故事书"的感觉（这是 Creative Content & Media track，故事是卖点）。伙伴是主角，要放在最显眼的位置
- **Story Book 页面要特别用心**：像一本书，一页一章，有翻页的感觉
- 升级和进化时要有明显的动画或特效（demo 时的亮点）
- 遵守第 1 节的前端规则（纯 HTML/CSS/JS、不用 CDN、英文）

### 5.2 文件
```
web/index.html        Login / Register
web/companion.html    Create Companion
web/home.html         Home
web/shop.html         Shop & Inventory
web/story.html        Story Book
web/report.html       Weekly Report
web/admin.html        Admin
web/css/style.css     共用样式
web/js/api.js         共用：api(path, params) 发请求、处理 loading / 错误 / fallback 提示
web/js/<page>.js      每页各自的 JS
web/images/cat-0.svg, cat-1.svg, cat-2.svg, dragon-0.svg, dragon-1.svg, dragon-2.svg
```

### 5.3 每个页面
**共通**：载入时先 call `/api/me`。没登录 → 跳去 `index.html`；学生还没有伙伴 → 跳去 `companion.html`；admin 打开学生页面 → 跳去 `admin.html`。学生页面上方有导航：Home / Shop / Story / Report / Logout。

| 页面 | 内容 | 用到的 API |
|---|---|---|
| **Login / Register** | 两个分页切换；显示错误（AuthException、InvalidInputException）；登录后按 role 和 hasCompanion 跳转 | 1, 2, 4 |
| **Create Companion** | 两张卡片选猫或龙（显示 stage 0 的图片和性格简介）、输入名字 | 5 |
| **Home** | 大大的伙伴图片（按 species 和 stage）、名字、等级、阶段名、XP 进度条、金币、Day、今天的分钟数（x / 240）、streak、生效中的 buff；**AI 记录框**：输入一句话 → parse → 显示解析结果让用户确认或修改 → log；parse 失败就显示手动表单；log 后显示伙伴反应、+XP、升级 / 进化特效、"New chapter unlocked!"（链接到 Story）；**Next Day** 按钮 | 6, 7, 8, 9 |
| **Shop & Inventory** | 左边商店（道具卡片、价格、效果、Buy）、右边背包 5 格（空的格子也显示、Use 按钮）、目前金币；买或用之后刷新 | 6, 10, 11, 12, 13 |
| **Story Book** | 一页一章、上一页 / 下一页；章节标题写 "Chapter N — reached Lv X"；fallback 章节加一个小标记 "offline chapter" | 14 |
| **Weekly Report** | 一个 Generate 按钮 → 显示报告内容（保留换行）和文件存放位置 | 15 |
| **Admin** | 道具表格 + 删除按钮；新增表单（type 选 FOOD 时输入 XP 数值，选 TOY 时用下拉选 effect）；学生表格 | 4, 16, 17, 18, 19 |

### 5.4 伙伴图片
- 6 张 SVG，原创绘制，**不能用任何现有角色或有版权的图片**
- 同一个物种的 3 个阶段要看得出是同一只在长大（体型变大、细节变多）
- 画风和网页统一

---

## 6. Phase 3 — 接上真正的 backend

- 组员每合并一个 PR，就 `git pull` 下来，用网页把相关功能测一遍
- stub 被换成真正的 code 后，如果 API 回传少了字段或格式不对，先检查是 `ApiServer` 的问题还是组员的 method 不符合 `FRAMEWORK.md`，再找对应的人
- **不要擅自改组员的 class**，有问题在群里说

### 最终测试清单（12/8）
- [ ] 注册 → 创建伙伴 → 记录学习 → 升级 → 进化 → 解锁故事
- [ ] 商店购买、背包满、金币不够、使用 Food / Toy
- [ ] Next Day：streak 增加、断掉、被 Streak Charm 保护
- [ ] 周报生成，`reports/` 里有文件
- [ ] Admin 新增 / 删除道具、查看学生
- [ ] **重启程序后所有数据都还在**
- [ ] **把 `config.txt` 的 key 改错 / 断网**：每个 AI 功能都显示 fallback 提示，其他功能照常
- [ ] 6 个 custom exception 都能在网页上触发并显示
- [ ] 全程没有任何 crash

---

## 7. Git 流程
- 每个 phase 开一个 branch：`skeleton` → `api-server` → `frontend` → `images`
- **`skeleton` 最优先合并**。stub 全部建好、能编译、合并进 `main` 之后，才在群里通知组员 `git pull` 开工（流程见 `FRAMEWORK.md` 第 11 节"开工流程"）
- commit 要小、message 写清楚；合并前先 `git pull origin main` 处理 conflict
- `config.txt` 永远不能 commit

## 8. Cheng 自己要做到的
Claude Code 写完每个部分后，Cheng 要能自己讲清楚：
- 浏览器按下按钮后，请求怎么到 `ApiServer`、怎么调用组员的 method、结果怎么变成 JSON 回到网页
- 参数为什么用 `String[][]` 而不是 Map
- Exception 是在哪里 throw、在哪里 catch、怎么显示在网页上

看不懂的地方先问清楚，不要直接交上去。

---

## 9. Phase 3 — 新功能（12/8 决定）

> 共用合约在 `docs/phase3-plan.md`（新签名、新 API 字段、Home 的 hook）。组员的任务在 `docs/phase3-jiahao.md`、`phase3-yunxian.md`、`phase3-jianbao.md`。
> 分工原则：功能尽量分给组员（commit 量平均），Cheng 只做 hook、`ApiServer` 接线和自己页面里的改动。

### 9.0 先做的协调
- [ ] 把 `phase3-plan.md` 发到群里确认；确认后把它第 6 节的内容补进 `FRAMEWORK.md`
- [ ] `CLAUDE.md` 的负责人表加上新文件：`web/js/timer.js` + `web/css/timer.css` → Jianbao；`web/js/feedback.js` + `web/css/feedback.css` → Yunxian（不然组员的 Claude Code 会以为 `web/` 全部是 Cheng 的而拒绝改）
- [ ] 提醒 Jiahao 先做 J0：现在 `main` 编译不过（7 个错误，名字和 FRAMEWORK 6.2 不一致）

### 9.1 C0 Home 的 hook（Must，最先做，组员的前端要等它）
一个小 PR，合并后在群里通知 Yunxian 和 Jianbao 开工。内容照 `phase3-plan.md` 第 5 节：
- 建 4 个空白文件，开头写负责人和对应的任务文件：`web/js/timer.js`、`web/css/timer.css`（Jianbao）、`web/js/feedback.js`、`web/css/feedback.css`（Yunxian）
- `home.html`：
  - 引用两个 CSS
  - script 顺序 `api.js` → `home.js` → `timer.js` → `feedback.js`
  - 加 `<div id="timer-slot"></div>`（"Log it" 表单正上方）
  - 加 `<div id="rest-slot"></div>`（`#entries` 下面）
- `home.js`：
  - `window.homeHooks = { username, getStatus(), openConfirm(prefill) }`
    - `username` 从 `guard()` 回传的 `/api/me` 拿
    - `openConfirm`：打开现有的确认表单、填好 minutes（以及 subject / mood，有的话）、隐藏 ask 表单，focus 到 subject；lead 文字改成 `Timer stopped at {N} min. What did you study?`
  - `renderStatus` 最后发 `studypal:status`（`detail.status`）
  - log 成功、`#result` 写好之后发 `studypal:logged`（`detail.result`、`detail.entry`、`detail.status`、`detail.before`）。`before` = 更新之前的那个 `status`
- 测试：页面照常运作，Console 没有错误（空白文件不能 404）

### 9.2 C1 `ApiServer` 新字段（Must，等对应的后端 PR 合并后各加各的）
照 `phase3-plan.md` 第 4 节：
- `/api/status`：`needsRest`（`s.needsRest()`，Yunxian Y1）、`restMinutes`（`Student.REST_MINUTES`，**不能写死 200**）、`restLine`（needsRest 时用 `c.getRestLine()`，Jianbao B1，否则 `""`）
- `studyResultJson`：`breakdown` 对象（5 个 getter，Jiahao J1）
- `/api/report/weekly`：`subjects[]`（`getWeekSubjects` + `getWeekMinutes`，Jiahao J3）；两个 array 长度不一样时只取较短的，不能 crash
- 同时更新本文件第 4 节的 JSON 例子

### 9.3 C2 周报科目横条（Must，等 C1 的 `subjects` 有了才能接）
- `report.html` / `report.js` / `report.css`：在报告纸条旁边，每个科目一条横条，宽度 = 这个科目的分钟 ÷ 最多的那个科目的分钟（纯显示比例，不是游戏规则），旁边写分钟数
- `subjects` 是空 array 时显示 `No study logged this week yet.`；字段不存在时整块不显示

### 9.4 C3 Home 刻度分段（Must，随时可以做）
- 等级无限后，`renderMarks` 每一级画一条刻度，Lv 30 时会挤在一起
- 照 Story 页的做法：刻度太多时只显示最近几级 + 最下面一条 `earlier` 标签（`Lv 1–N`），数量按墙的高度算

### 9.5 合并前检查组员的前端
- `timer.js` / `feedback.js` 合并前用网页看一遍：颜色、字体、间距要符合 `DESIGN.md`，不符合就在 PR 里留言，或者合并后再调（只改 CSS）
- 最后照 `phase3-plan.md` 第 7 节的清单全部测一次
