# Jianbao — Phase 3 任务

> 给 Claude Code：先读 `docs/FRAMEWORK.md`，再读 `docs/phase3-plan.md`（共用合约，**第 5 节是前端 hook，一定要读**），最后照这份文件做。
> 只改这些文件：`src/model/Companion.java`、`Cat.java`、`Dragon.java`，以及这次新分给 Jianbao 的 `web/js/timer.js`、`web/css/timer.css`（组内已决定，FRAMEWORK 5.2 会补上）。
> **不要改** `home.html`、`home.js`、`style.css`、`home.css`（Cheng 的），需要的东西都通过 `phase3-plan.md` 第 5 节的 hook 拿。
> 新的 method 名字**一字不差**照 `phase3-plan.md` 第 3 节。
> 一个任务开一个 branch、一个 PR，从最新的 `main` 开。开 PR 前先 `git pull origin main`，并确认能编译。

---

## B1 休息台词 `getRestLine()`（Must，很小，先做）

**目的**：今天学了 200 分钟以上时，伙伴按自己的性格提醒休息。这又是一个多态的例子（同一个 method，猫和龙说的话不一样），video 可以讲。

1. `Companion.java` 加：
   ```java
   /** A line the companion says when the student has studied a lot today and should rest. */
   public abstract String getRestLine();
   ```
2. `Cat.java`、`Dragon.java` 各自 override：
   - 和 `getFallbackLine()` 一样：一个 `private static final String[] REST_LINES`，放 3–4 句，用现有的 `RANDOM` 随机挑一句
   - 英文、1 句、符合性格：
     - 猫：慵懒、傲娇（例如 "Even a Cat King naps. Go stretch, human."）
     - 龙：热血（例如 "Even dragons land to rest their wings! Take five, partner!"）
   - 不能有 `|` 字符
3. 加了 abstract method 之后，Cat 和 Dragon **都要** override，不然编译失败。改完编译一次

PR 合并后在群里通知 Cheng，他会在 `/api/status` 回传 `restLine`。

---

## B2 学习计时器 `timer.js` + `timer.css`（Must）

**开工条件**：Cheng 的 C0 合并进 `main`（空白的 `timer.js` / `timer.css`、`#timer-slot`、`homeHooks` 都准备好之后）。

**目的**：Home 上真的计时，不用学生自己估算分钟。打字给 AI 解析和手动表单**照样保留**（AI 解析是 Must 功能，现场 demo 也不可能真的等一小时）。

`timer.js` 用 IIFE 包起来（`(function () { ... })();`），画在 `#timer-slot` 里。

### 画面
- **还没开始**：一个 `Start timer` 按钮（`.btn.secondary`）+ 一行小字 `{N} min left today`
- **计时中**：
  - 大大的时间 `mm:ss`，超过一小时显示 `h:mm:ss`，用 `--sans` 字体加 `font-variant-numeric: tabular-nums`，数字跳动时不会左右晃
  - `Stop & log` 按钮（`.btn`）+ `Cancel` 按钮（`.btn.quiet`）
  - 浏览器分页标题改成 `25:03 · StudyPal`，停止后改回原来的标题
- `{N}` = `status.dailyLimit - status.todayMinutes`，`status` 用 `homeHooks.getStatus()` 拿，并且听 `studypal:status` 事件更新（`home.js` 里的 "min left today" 也是这样算的）。**不能写死 240**

### 行为
- **Start**：把 `Date.now()` 存进 `localStorage`，key 用 `"studypal-timer-" + homeHooks.username`；之后每秒更新一次画面（`setInterval`）
- **刷新或重开页面**：载入时如果 localStorage 有这个 key，就直接回到"计时中"，时间接着走。经过的时间一律用 `Date.now() - 开始时间` 算，不要自己一秒一秒累加（分页在背景时 `setInterval` 会变慢）
- **Stop & log**：
  - `minutes = Math.floor(经过的毫秒 / 60000)`
  - 不到 1 分钟：在计时器下面显示 `Study for at least 1 minute before logging.`，**继续计时**
  - 1 分钟以上：删掉 localStorage 的 key、停止计时，然后调用 `homeHooks.openConfirm({ minutes: minutes })`。之后学生在现有的确认表单里填科目、选心情，按 Confirm & log 送出。送出、loading、错误显示（例如超过每日上限的 `DailyLimitExceededException`）全部由 `home.js` 处理，**`timer.js` 自己不调用任何 API**
- **Cancel**：删掉 key，回到"还没开始"
- **不要在 JS 里检查每日上限**：超过的话 backend 会 throw `DailyLimitExceededException`，网页会显示出来，学生可以在表单里改分钟数

### 样式和规则
- 照 `phase3-plan.md` 第 5.5 节：只用现有的颜色变量、字体、`.btn` 类别，不加新颜色；看 `DESIGN.md` 配合 Home 的风格
- 计时中可以有一点点提示正在跑的动画（例如冒号闪动），`prefers-reduced-motion` 时关掉
- 每个 function 写一行英文 comment；`localStorage`、`setInterval`、`Date.now()` 在 comment 里用简单英文解释（video 要讲）

### 测试
1. `javac ...` 编译，`java -cp out Main`，打开 `http://localhost:8080`，用 `demo / demo123` 登录
2. Start → 不到 1 分钟按 Stop & log → 出现提示，计时继续
3. 等到 1 分钟多 → Stop & log → 确认表单出现、分钟已经填好 → 填科目 → Confirm & log 成功，今日分钟数增加
4. Start → 刷新页面 → 时间还在继续；Cancel → 回到开始
5. 超过每日上限：先记录一次 200 分钟，剩下 40 分钟；然后 Start，在 Console 把开始时间改早 60 分钟（`localStorage.setItem(key, Date.now() - 60 * 60000)`）→ Stop & log → Confirm & log → 网页显示 `DailyLimitExceededException` 的讯息
6. Console 没有任何红色错误
