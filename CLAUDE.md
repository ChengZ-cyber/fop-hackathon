# StudyPal — Claude Code 必读

FOP Hackathon / WIX1002 小组项目。Java backend（只用 JDK 25 自带的东西）+ 纯 HTML/CSS/JS 前端。

## 动手之前
> `docs/` 不在 repo 里（`.gitignore`）：这些文件由 Cheng 在群里发，每个人放进自己电脑 repo 根目录的 `docs/` 资料夹。找不到的话，先请用户去群里拿，不要自己猜内容。

1. **先读 `docs/FRAMEWORK.md`**：全组的合约，class 名、method 签名、数值、文件格式都以它为准
2. **再读自己的 scope**：`docs/scope-<名字>.md`（cheng / yunxian / jianbao / jiahao）
3. **Phase 3 新功能**：读 `docs/phase3-plan.md`（共用合约）和自己的 `docs/phase3-<名字>.md`（Cheng 的在 `scope-cheng.md` 第 9 节）。`phase3-plan.md` 里的新 method、新 API 字段、新文件是对 FRAMEWORK 的**补充**，群里确认后会补进 FRAMEWORK；在那之前这些新东西以 `phase3-plan.md` 为准
4. scope 和 FRAMEWORK 不一致 → **以 FRAMEWORK 为准**，并提醒用户在群里提出。FRAMEWORK 和 `phase3-plan.md` 都没写清楚的接口，不要自己决定，先问用户

## 只改自己负责的文件
负责人见 `FRAMEWORK.md` 第 5.2 节（Phase 3 的新文件见 `phase3-plan.md` 第 5.1 节）。简表：

| 负责人 | 文件 |
|---|---|
| Cheng | `src/Main.java`、`src/web/*`、`web/`（下面分给组员的 4 个文件除外）、`seed/`、`CLAUDE.md`、`README.md`、`config.example.txt`、`.gitignore` |
| Yunxian | `model/User`、`Student`、`Admin`；`service/UserManager`、`FileManager`；`ai/AIHelper`；Phase 3：`web/js/feedback.js`、`web/css/feedback.css` |
| Jianbao | `model/Companion`、`Cat`、`Dragon`、`ShopItem`、`Food`、`Toy`、`Inventory`；`service/ShopManager`；Phase 3：`web/js/timer.js`、`web/css/timer.css` |
| Jiahao | `model/StudyLog`、`StudyResult`、`StoryChapter`；`service/GameEngine`、`StoryManager`、`ReportGenerator` |

- 每个 class 都已经有 stub（假数据 + `// TODO(名字)`）。**直接在 stub 文件里改**，不要另外建同名的新文件
- 需要改别人的文件或 `FRAMEWORK.md` → **不要改**，告诉用户去群里说
- `src/exception/` 的 6 个 exception 已经写好，直接 `import exception.XxxException;` 来 throw，不要重新建

## Java 规则（违反会被扣分）
1. **不能用任何 Java Collection 存对象**：`ArrayList`、`List`、`Map`、`HashMap`、`Set`、`Files.readAllLines`、stream 的 `toList()` 都不行。只能用普通 array + 一个 `int` counter（`String.split()` 回传 array，可以用）
2. **Array 有固定容量**：users 100、shop items 50、logs 2000、chapters 每人 50。add 前先检查满了没有
3. **JSON 不能用任何 library**（Gson、Jackson、org.json），一律用 String 方法手动组装和解析
4. **签名一字不差照 `FRAMEWORK.md` 第 6.2 节**，所有 class、constructor、method 都写 `public`（private field 和内部 helper 除外）。可以多加 helper，不能改已经定好的签名
5. **service method 只改内存里的数据，不自己存档**（`FRAMEWORK.md` 第 6.1 节）。例外：`AIHelper` append `ai_log.txt`、`ReportGenerator` 写周报
6. **所有游戏规则和计算都在 backend**，`ApiServer` 只负责转换参数和结果
7. 文件一律 UTF-8；存进 txt 前用 `FileManager.escape()`
8. Exception 的 message 用英文，写给用户看（会直接显示在网页上）
9. 尽量只用课程 Ch2–8 教过的 Java。必须用课外的东西（`HttpServer`、`HttpURLConnection`、lambda、`URLDecoder`）时，在 comment 里用简单英文解释，video 要讲
10. 每个 class 和重要的 method 都写 comment，命名清楚

## 前端规则（`web/` 里所有文件，包括组员 Phase 3 的新文件）
- 组员的 `timer.js` / `feedback.js` **不改** `home.html`、`home.js`、`style.css`、`home.css`：需要的东西都通过 `window.homeHooks` 和 `studypal:status` / `studypal:logged` 两个事件拿（`phase3-plan.md` 第 5 节）
- 样式照 `DESIGN.md`：只用 `style.css` 里已有的颜色变量、字体和 `.btn` / `.notice` 类别，不加新颜色
- 只用纯 HTML / CSS / JavaScript：不能用 React、Vue、Tailwind、npm 或任何 build 工具
- 不能用外部 CDN、Google Fonts 或任何网络资源（现场评审可能没网）
- JS 不能有游戏逻辑，所有数字和规则判断都来自 API
- 界面一律英文
- 每个 API 请求：显示 loading 并停用按钮；失败时显示 exception 名字 + message；AI fallback 时明显提示

## 常见坑（`FRAMEWORK.md` 第 12 节）
- 读文件用 `BufferedReader` 一行一行读进 `String[]`，不能用 `Files.readAllLines`
- 手动解析 JSON：找结尾的 `"` 要跳过前面有 `\` 的引号；要还原 `\n`、`\"`、`\\`，**还有 `\uXXXX`**
- AI 回答格式不可靠：解析后检查是不是刚好 3 段、分钟是数字、心情是 HAPPY / NORMAL / TIRED 之一
- 每个 AI 功能都要有 fallback，而且画面上要清楚提示 AI 不可用

## 编译和运行（一定在 repo 根目录）
```
javac -encoding UTF-8 -d out src/Main.java src/*/*.java
java -cp out Main
```
交 PR 前确认能编译。

## Git
- 从最新的 `main` 开自己的 branch，一个 class 或一组相关 class 开一个 PR；开 PR 前先 `git pull origin main`
- commit 小一点、message 写清楚
- **`config.txt` 永远不能 commit**，API key 不能写进 `.java`
- 测试用的临时 `main` / 文件不要 commit
