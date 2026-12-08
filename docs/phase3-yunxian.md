# Yunxian — Phase 3 任务

> 给 Claude Code：先读 `docs/FRAMEWORK.md`，再读 `docs/phase3-plan.md`（共用合约，**第 5 节是前端 hook，一定要读**），最后照这份文件做。
> 只改这些文件：`src/model/Student.java`，以及这次新分给 Yunxian 的 `web/js/feedback.js`、`web/css/feedback.css`（组内已决定，FRAMEWORK 5.2 会补上）。
> **不要改** `home.html`、`home.js`、`style.css`、`home.css`（Cheng 的），需要的东西都通过 `phase3-plan.md` 第 5 节的 hook 拿。
> 新的 method 名字和 API 字段**一字不差**照 `phase3-plan.md` 第 3、4 节。
> 一个任务开一个 branch、一个 PR，从最新的 `main` 开。开 PR 前先 `git pull origin main`，并确认能编译。

---

## Y1 休息规则（Must，很小，先做）

`Student.java` 加：
```java
/** Minutes in one day after which the companion reminds the student to rest. */
public static final int REST_MINUTES = 200;

/** True when the student has studied REST_MINUTES or more today. */
public boolean needsRest() {
    return todayMinutes >= REST_MINUTES;
}
```
- 规则放在 backend，网页不能自己写 200（`/api/status` 会回传 `restMinutes`，见 `phase3-plan.md` 第 4 节）
- PR 合并后在群里通知：Cheng 要在 `ApiServer` 接上，Jiahao 的 J4 也要用它

---

## Y2 学习后的反馈 `feedback.js` + `feedback.css`（Must）

**开工条件**：Cheng 的 C0 合并进 `main`（空白的 `feedback.js` / `feedback.css`、`#rest-slot`、`homeHooks`、两个事件都准备好之后）。

`feedback.js` 用 IIFE 包起来（和其他 js 文件一样：`(function () { ... })();`），只听 `phase3-plan.md` 第 5.4 节的两个事件。

### 1. Log 之后的动画（听 `studypal:logged`）
`ev.detail` 有 `result`、`entry`、`status`（log 之后）、`before`（log 之前）。

**a. XP 条动起来**（`#xpfill`，它的 width 是百分比）
- `home.js` 已经把 `#xpfill` 设成新的宽度。先把它瞬间设回 `before` 的宽度（`before.companion.xpIntoLevel / (xpIntoLevel + xpToNext) × 100%`），强制 reflow（`void el.offsetWidth`），再用 transition 动到新的宽度
- `result.leveledUp` 是 true：先动到 100%，再瞬间归 0，最后动到新的宽度

**b. 飘出 "+18 XP"**
- 在 XP 条旁边加一个绝对定位的元素，文字用 `result.xpEarned`，往上飘、淡出，动画结束后从 DOM 删掉
- `result.xpEarned` 是 0 时不飘

**c. 金币数字跳动**
- 顶栏的 `#coins`：用 `requestAnimationFrame` 从 `before.coins` 数到 `status.coins`，大约 600ms
- 跳完之后一定要等于 `status.coins`

**d. XP 计算明细**（`result.breakdown` 有的时候才显示：Jiahao 的 J1 和 Cheng 的 C1 都合并之前，这个字段不存在，要跳过、不能报错）
- 在 `#result` 的**最后面**加一行 `<p class="breakdown">`（`home.js` 已经写好 `#result` 的内容，你只 append，不要覆盖）
- 格式（数字全部来自 API，JS 不做任何计算）：
  `60 min → 12 base × 1.2 happy × 1.2 dragon bonus × 1.1 streak × 1.5 boost = 19 XP`
  - `60` = `entry.minutes`；`12` = `breakdown.baseXp`；`= 19 XP` = `result.xpEarned`
  - 倍数是 1.0 的那一项**不显示**；全部都是 1.0 就只显示 `60 min → 12 base = 12 XP`
  - 名字：mood 用 `entry.mood` 转小写；species 用 `status.companion.species`（CAT → "cat bonus"、DRAGON → "dragon bonus"）；streak 写 "streak"；buff 写 "boost"

### 2. 休息提醒（听 `studypal:status`）
`ev.detail.status` 里有 `needsRest`、`restMinutes`、`restLine`（Cheng 的 C1 合并之前不存在 → 当作 false）。
- `needsRest` 是 true：
  - 在 `#rest-slot` 里显示一张小纸条：伙伴名字（`status.companion.name`）+ `restLine`，下面一行小字 `You've studied {restMinutes}+ minutes today. A short break helps it stick.`
  - 给 `#tape` 加 class `rest`，在 `feedback.css` 里把今日进度条换成提醒的颜色（用 `--brick` 或 `--brick-wash`）
- `needsRest` 是 false：清空 `#rest-slot`，拿掉 `#tape` 的 `rest`（Next Day 之后会自动变回 false）

### 3. 样式和规则
- 照 `phase3-plan.md` 第 5.5 节：只用现有的颜色变量和字体，不加新颜色；纸条可以用 `--hand` 字体，配合 Home 的"门框和铅笔刻度"风格（看 `DESIGN.md`）
- `@media (prefers-reduced-motion: reduce)`：不做动画，直接显示最后的结果
- 每个 function 写一行英文 comment

### 测试
1. `javac ...` 编译，`java -cp out Main`，打开 `http://localhost:8080`，用 `demo / demo123` 登录
2. 记录一次学习：XP 条有动画、飘字、金币跳动、明细那一行出现，数字和 FRAMEWORK 第 3 节的验算一致
3. 记录到让它升级：XP 条先满再从 0 开始
4. 当天记录到 200 分钟以上：出现休息纸条、进度条变色；按 Next Day 后消失
5. 打开浏览器的 Console，没有任何红色错误
