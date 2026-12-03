# Yunxian 的工作范围（Job Scope）— 用户系统 + 文件读写 + AI 连接

> 给 Claude Code：请先完整阅读 `docs/FRAMEWORK.md`（全组的合约：class 名、method 签名、数值、文件格式都以它为准），再读这份文件。
> 这份文件只包括 **Yunxian 负责的部分**。其他组员的 class **只能调用，不能修改**。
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

### Yunxian 负责的东西
| 部分 | 内容 |
|---|---|
| model | `User`（abstract）、`Student`、`Admin` |
| service | `UserManager`、`FileManager` |
| ai | `AIHelper` |
| exception | `AIServiceException`、`AuthException`、`InvalidInputException`：class 文件已经建好，你负责在自己的 method 里 throw，并在 video 里讲解 |
| Video | 讲解自己的 class；配合讲 Login、Admin 页面 |
| Report | 章节等群里分配 |

**优先顺序**：`FileManager`（收尾，见 2.2）→ `AIHelper` → `User` / `Student` / `Admin` → `UserManager`。
`FileManager` 和 `AIHelper` 全组都要用，`AIHelper` 的手动 JSON 风险最高，要尽早完成。

---

## 1. 必须遵守的规则（违反会被扣分）

1. **不能用 Java Collections 存任何对象**：`ArrayList`、`List`、`Map`、`HashMap`、`Set` 都不能用，`Files.readAllLines`、stream 的 `toList()` 也不能用。只能用普通 array + 一个 `int` counter（`String.split()` 回传的是 array，可以用）
2. **JSON 不能用任何 library**（Gson、Jackson、org.json 都不行），一律用 String 方法手动组装和解析
3. **所有 class、constructor、method 都要写 `public`**（见 `FRAMEWORK.md` 第 6.2 节开头），private 的 field 和内部 helper 除外
4. **签名一字不差照 `FRAMEWORK.md` 第 6.2 节**。可以多加 private / public 的 helper method，但不能改已经定好的签名
5. **service method 只改内存里的数据，不自己存档**（`FRAMEWORK.md` 第 6.1 节）。例外：`AIHelper` 自己 append `ai_log.txt`
6. **不要重新建 exception**：6 个都已经在 `src/exception/`，直接 `import exception.XxxException;` 来 throw
7. Exception 的 message 用**英文**，写给用户看的（会直接显示在网页上），例如 `"Username must be 3-15 letters or digits."`
8. 文件一律用 **UTF-8** 读写；存进 txt 前用 `FileManager.escape()`
9. 每个 class 和重要的 method 都要写 comment，命名清楚。用到课外的东西（`HttpURLConnection`、`URI`、日期格式）时，在 comment 里用简单的英文解释，因为 video 要讲
10. **不能改别人的文件**：`ApiServer`、`JsonUtil`、`Main`、`web/`、`seed/` 是 Cheng 的；model / service 里不是你负责的 class 是 Jianbao、Jiahao 的。需要改 → 在群里说

---

## 2. 现在的状态（开工前必看）

### 2.1 其他 class：等 Cheng 通知再开工
- Cheng 正在建**所有 class 的空壳（stub）**：签名正确、回传假数据、里面写 `// TODO(Yunxian): ...`
- stub 合并进 `main` 后，Cheng 会**在群里通知**（流程见 `FRAMEWORK.md` 第 11 节"开工流程"）。**收到通知之前，不要开始写 `User` / `Student` / `Admin` / `UserManager` / `AIHelper`**，不然你自己建的文件会和 stub 冲突
- 收到通知后 `git pull origin main`，**直接在 stub 文件里**把假数据换成真正的 code，不要另外建新文件

### 2.2 `FileManager`：已经合并（PR #4），现在就可以收尾
`src/service/FileManager.java` 是正式版本，**不会有 stub**，直接在上面改。路径和 package 已经正确。还剩 3 件事，**请优先做**，因为 Jianbao 和 Jiahao 都要调用它：

| # | 现在 | 要改成 |
|---|---|---|
| 1 | `readLines` / `writeLines` / `appendLine` 有 `throws InvalidInputException` | `FRAMEWORK.md` 第 6.2 节的签名**没有 throws**。method 里面 catch `IOException`：`readLines` 读不到就回传长度 0 的 array，写入失败就 `System.out.println` 错误讯息。（不改的话，每个调用的人都要多写 try-catch，编译才会过。）如果你认为一定要 throw，先在群里提出改 FRAMEWORK，大家同意后再改 |
| 2 | 还没有 `ensureDataFiles()` | 要补上（见 3.1） |
| 3 | 文件里有一个测试用的 `public static void main` | 删掉。测试 code 放在一个临时文件里，**不要 commit** |

`splitByPipe` 是多出来的 public helper，可以保留。

---

## 3. 每个 class 要做什么

### 3.1 `FileManager`（`src/service/`，全部 static）
签名：`FRAMEWORK.md` 第 6.2 节

- `ensureDataFiles()`：
  - `data/` 文件夹不存在就建立
  - 对这 7 个文件逐一检查：`users.txt`、`companions.txt`、`shop.txt`、`inventory.txt`、`study_logs.txt`、`stories.txt`、`ai_log.txt`。`data/` 里没有就从 `seed/` 复制过去（用 `File.exists()`）
  - 已经存在的**绝对不能覆盖**（那是用户的存档）
- `readLines(path)`：`BufferedReader` 一行一行读进 `String[]`；空行跳过；array 不够大就自己建一个更大的 array 把旧的复制过去（不能用 List）
- `writeLines(path, lines, count)`：只写前 `count` 行，覆盖整个文件
- `appendLine(path, line)`：`FileOutputStream(path, true)`，加在文件最后
- `escape` / `unescape`：顺序照 `FRAMEWORK.md` 第 6.2 节的 comment（先处理 `\`），`|` → `/` 是单向的

### 3.2 `User` / `Student` / `Admin`（`src/model/`）
- `User`：abstract，`username`、`password`，`getRole()`、`toFileLine()` 是 abstract
- `Student`：
  - `new Student(username, password)`：coins 0、day 1、todayMinutes 0、streak 0、3 个 buff 都是 false、companion 是 `null`、**inventory 是 `new Inventory()`**（`Inventory` 是 Jianbao 的 class）
  - `getRole()` 回传 `"STUDENT"`
  - `toFileLine()`：`STUDENT|username|password|coins|day|todayMinutes|streak|xpBoost|coinBoost|shield`（`FRAMEWORK.md` 第 8 节）。伙伴和背包**不在**这一行，分别存在 `companions.txt` 和 `inventory.txt`
  - `spendCoins` 只负责扣钱，"金币够不够"由 Jianbao 的 `ShopManager.buy` 检查
- `Admin`：`getRole()` 回传 `"ADMIN"`；`toFileLine()`：`ADMIN|username|password`

### 3.3 `UserManager`（`src/service/`）
- `User[] users` 容量 100 + `userCount`（`FRAMEWORK.md` 第 12 节）
- `register(username, password)`：
  - username 3–15 位，只能字母和数字 → 否则 `InvalidInputException`
  - password 至少 4 位、不能有 `|` → 否则 `InvalidInputException`
  - username 已经存在 → `AuthException`
  - users 满了 → `InvalidInputException`
  - 成功：建 `Student`，放进 array，回传它
- `login(username, password)`：找不到或密码错 → `AuthException("Wrong username or password.")`（不要分开说是哪个错）；admin 账号回传 `Admin` 对象
- `findStudent(username)`：linear search，找不到回传 `null`；Admin 不算
- `getAllStudents()`：只有 Student（不含 Admin），回传刚好长度的新 array
- `createCompanion(s, species, name)`：
  1. `s.getCompanion() != null` → `InvalidInputException`（每人只能有 1 只）
  2. species 只能是 `CAT` / `DRAGON` → 否则 `InvalidInputException`
  3. name 1–12 字符、不能有 `|` → 否则 `InvalidInputException`
  4. `new Cat(name, 0)` 或 `new Dragon(name, 0)`（Jianbao 的 class），`s.setCompanion(...)`
- `loadAll()`：
  1. 读 `data/users.txt`：第 1 栏是 `STUDENT` → 用全部栏位还原 `Student`（boolean 用 `Boolean.parseBoolean`）；`ADMIN` → `Admin`
  2. 读 `data/companions.txt`：`username|species|name|totalXp` → `findStudent` → `setCompanion(new Cat(...) / new Dragon(...))`
  3. 格式坏掉的行：跳过并 print 一句警告，**不能 crash**
  4. 背包不是你读的，是 `ShopManager.loadAll(um)` 读的（它会用你的 `findStudent`）
- `saveAll()`：写 `users.txt`（每个 user 的 `toFileLine()`）和 `companions.txt`（有伙伴的学生才写）

### 3.4 `AIHelper`（`src/ai/`）
签名：`FRAMEWORK.md` 第 6.2 节；规则：`FRAMEWORK.md` 第 7 节

- **Constructor** `AIHelper(String configPath)`：读 `config.txt` 的 `API_KEY=`、`API_URL=`、`MODEL=` 三行（跳过 `#` 开头的行和空行）。文件不存在**不能 crash**，只是之后每次 `ask` 都 throw `AIServiceException`
- **`ask(feature, prompt)`**：
  1. key / url / model 是空的 → `AIServiceException("AI is not configured.")`
  2. 用 `URI.create(url).toURL()` 建 URL（`new URL(String)` 已 deprecated），`HttpURLConnection` POST
  3. `setConnectTimeout(10000)`、`setReadTimeout(30000)`
  4. Request body 手动组 JSON：prompt 里的 `\`、`"`、换行都要 escape（可以用 Cheng 的 `JsonUtil.escape`，或者自己写一个 private 的）
  5. HTTP code 不是 200、断网、超时 → `AIServiceException`（message 要清楚，例如 `"AI request timed out."`）
  6. 从回应里取出 AI 的回答：
     - 找结尾的 `"` 时要跳过前面有 `\` 的引号（`FRAMEWORK.md` 坑 #4）
     - 还原 `\n`、`\"`、`\\`，**还有 `\uXXXX`**
     - 找不到回答 → `AIServiceException`
  7. 成功后 append 一行 `timestamp|feature|escape(reply)` 到 `data/ai_log.txt`，timestamp 格式 `2026-12-05 14:22`
  8. 回传 AI 的回答（已经还原好的普通字符串）
- request/response 的确切格式要等 ILMUCode 文档（`FRAMEWORK.md` 第 13 节），确认后告诉 Cheng 更新 `config.example.txt`
- `feature` 只会是 `PARSE` / `REACTION` / `STORY` / `REPORT`

---

## 4. 和别人的接口

| 谁 | 用你的什么 |
|---|---|
| 所有人 | `FileManager` 的全部 method |
| Jiahao（`GameEngine`、`StoryManager`、`ReportGenerator`） | `AIHelper.ask(...)`，并 catch `AIServiceException` 改用 fallback |
| Jianbao（`ShopManager.loadAll/saveAll`） | `UserManager.findStudent`、`getAllStudents`、`Student.getInventory()` |
| Cheng（`ApiServer`、`Main`） | `register`、`login`、`createCompanion`、`getAllStudents`、`loadAll`、`saveAll`、`FileManager.ensureDataFiles()` |

| 你用谁的 | 什么 |
|---|---|
| Jianbao | `Inventory`（`Student` constructor 里 new）、`Cat` / `Dragon`（`createCompanion`、`loadAll`） |

---

## 5. 验收清单（交 PR 前自己测）

测试可以写一个临时的 `main`，**测试用的文件不要 commit**；`ApiServer` 完成后也可以直接在网页上测。

- [ ] `escape` → `unescape` 来回一次，原文不变（包括 `\`、`\n`、原文里本来就有的 `\` + `n`）；`|` 变成 `/`
- [ ] `readLines` / `writeLines` / `appendLine` 没有 `throws`，读不存在的文件不会 crash
- [ ] 删掉整个 `data/` 再启动：7 个文件全部从 `seed/` 复制出来；已经存在的文件不会被覆盖
- [ ] 注册：`ab`（太短）、`ali!`（有符号）、密码 `123`、重复的 username 都报对应的 exception
- [ ] `admin / admin123` 登录回传 `Admin`；`demo / demo123` 回传 `Student`，并且读回 Day 8、streak 6、伙伴 Mochi
- [ ] 同一个学生 `createCompanion` 两次 → 第二次 `InvalidInputException`
- [ ] `saveAll` → 重启 → `loadAll`，所有数据都一样
- [ ] `config.txt` 不存在 / key 写错 / 断网：`ask` throw `AIServiceException`，**不会卡超过 30 秒、不会 crash**
- [ ] AI 回答里有引号、换行、emoji（`\uXXXX`）都能正确还原
- [ ] 每次 AI 成功，`data/ai_log.txt` 多一行，而且只有一行（回答里的换行已 escape）
- [ ] 全程没用任何 Collection
- [ ] `javac -encoding UTF-8 -d out src/Main.java src/*/*.java` 编译通过

---

## 6. Git 流程
- 从最新的 `main` 开新的 branch（例如 `yunxian-filemanager-fix`、`yunxian-ai`），一个 class 或一组相关 class 一个 PR。`b-file-ai` 已经合并，不要再用
- 开 PR 前 `git pull origin main`，处理 conflict，确认能编译
- commit 小一点、message 写清楚
- `config.txt` **永远不能 commit**，API key 不能写进 `.java`、不能截图到群里

## 7. 自己要能讲清楚（video）
- 为什么 escape 要先处理 `\`
- `AIHelper` 怎么组 request、怎么从 JSON 回应里取出回答（不用 library）
- AI 失败时 `AIServiceException` 在哪里 throw，被谁 catch，最后用户看到什么
- 继承：`User` → `Student` / `Admin`，`getRole()` 和 `toFileLine()` 的多态
