# Phase 3 — 新功能总表（12/8 决定）

> 给 Claude Code：这份是 Phase 3 新功能的**共用合约**。先读 `docs/FRAMEWORK.md`，再读这份，最后读自己的 `docs/phase3-<名字>.md`。
> 这里列的新 method、新 API 字段、新文件是对 FRAMEWORK 的**补充**（不是修改）。群里确认后会补进 FRAMEWORK（见第 6 节）；在那之前，这几个新东西以这份文件为准，其他一切照旧以 FRAMEWORK 为准。

---

## 1. 五个新功能

| # | 功能 | 一句话 | 谁做 |
|---|---|---|---|
| F1 | 学习计时器 | Home 上 Start / Stop 真的计时，停下后把分钟数填进现有的确认表单 | Jianbao（前端） |
| F2 | 学习后的反馈 | Log 之后 XP 条动起来、飘出 "+18 XP"、金币数字跳动，再显示一行 XP 计算明细 | Yunxian（前端）+ Jiahao（明细数据） |
| F3 | 休息提醒 | 今天学了 200 分钟以上，伙伴按自己的性格提醒休息，今日进度条变色 | Yunxian（规则 + 显示）+ Jianbao（台词） |
| F4 | 周报科目横条 | 周报页用 CSS 横条显示这 7 天每个科目的分钟 | Jiahao（数据）+ Cheng（画） |
| F5 | Home 刻度分段 | 等级没有上限，Home 的刻度太多时只显示最近几条 | Cheng |

已决定、**不做**的：经验 / 等级上限（等级无限，商店永远不变灰）。

每个人负责的部分：
- `docs/phase3-jiahao.md`
- `docs/phase3-yunxian.md`
- `docs/phase3-jianbao.md`
- Cheng：`docs/scope-cheng.md` 第 9 节

---

## 2. 先后顺序（很重要）

```
① Jiahao J0：修好 main 的编译错误          ← 最先，现在 main 编译不过，大家都卡在这里
② Cheng C0：在 Home 加好 hook 和空白文件    ← 前端组员要等这个合并进 main 才开工
③ 各自开工（可以同时做）
   Jiahao J1–J3 │ Yunxian Y1–Y2 │ Jianbao B1–B2 │ Cheng C2–C3
④ 后端 PR 合并后，Cheng C1 在 ApiServer 加新字段
⑤ 全部合并后：全功能测试（见第 7 节）
```

- 每个人从**最新的 `main`** 开自己的 branch，一个功能开一个 PR
- 前端组员（Yunxian 的 `feedback.js`、Jianbao 的 `timer.js`）可以在 ④ 之前写好：新字段还没有的时候，用 `if (r.breakdown)` 之类的判断跳过，不能报错
- **截止 12/10 11pm，12/9 要录 video**。每个任务都标了 Must / Optional：时间不够就按顺序放弃 Optional，不要拖住别人

---

## 3. 新的 Java 签名（全部 `public`）

```java
// ===== Jiahao =====
// StudyResult：XP 公式每一项的数值（logStudy 填；useItem 不填，保持 0）
int    getBaseXp()             void setBaseXp(int b)               // minutes / 5（整数除法）
double getMoodMultiplier()     void setMoodMultiplier(double m)    // 1.2 / 1.0 / 0.8
double getSpeciesMultiplier()  void setSpeciesMultiplier(double m) // companion.getSpeciesMultiplier(...)
double getStreakMultiplier()   void setStreakMultiplier(double m)  // 1.2 / 1.1 / 1.0
double getBuffMultiplier()     void setBuffMultiplier(double m)    // 有 XP_BOOST → 1.5，否则 1.0

// ReportGenerator：周报的科目统计（"最近 7 天"的定义和 generateWeekly 一样）
String[] getWeekSubjects(Student s, StudyLog[] allLogs)  // 不重复的科目，按总分钟由多到少；没有记录就回传长度 0 的 array
int[]    getWeekMinutes(Student s, StudyLog[] allLogs)   // 和 getWeekSubjects 同一个顺序，每个科目的总分钟

// ===== Yunxian =====
// Student
public static final int REST_MINUTES = 200
boolean needsRest()                     // todayMinutes >= REST_MINUTES

// ===== Jianbao =====
// Companion
abstract String getRestLine()           // 提醒休息的一句话，Cat / Dragon 各自 override（多态）
```

---

## 4. API 新字段（Cheng 在 `ApiServer` 加）

**`GET /api/status`** 多 3 个字段：
```json
"needsRest": true, "restMinutes": 200, "restLine": "Even a Cat King naps. Go stretch, human."
```
`needsRest` 是 false 时，`restLine` 是 `""`。

**StudyResult（`/api/study/log`、`/api/inventory/use`）** 多 1 个字段：
```json
"breakdown": {"baseXp": 12, "mood": 1.2, "species": 1.2, "streak": 1.1, "buff": 1.0}
```
`/api/inventory/use` 的 breakdown 全部是 0，前端不显示它。

**`POST /api/report/weekly`** 多 1 个字段：
```json
"subjects": [{"name": "Java", "minutes": 180}, {"name": "Math", "minutes": 60}]
```

---

## 5. Home 页的前端 hook（Cheng 的 C0 会建好）

前端组员**只改自己的新文件**，不改 `home.html`、`home.js`、`style.css`、`home.css`。需要的东西都通过下面这些 hook 拿。

### 5.1 新文件（C0 会先建好空白版，写着负责人）
| 文件 | 负责人 |
|---|---|
| `web/js/timer.js`、`web/css/timer.css` | Jianbao |
| `web/js/feedback.js`、`web/css/feedback.css` | Yunxian |

`home.html` 已经引用这 4 个文件，script 的顺序是 `api.js` → `home.js` → `timer.js` → `feedback.js`。

### 5.2 两个空的容器（在 `home.html` 里）
| id | 位置 | 给谁用 |
|---|---|---|
| `#timer-slot` | Today's log 里，"Log it" 输入框的正上方 | Jianbao 把计时器画在这里 |
| `#rest-slot` | 今日进度条（`#tape`）和记录列表的下面 | Yunxian 把休息提醒画在这里 |

### 5.3 `window.homeHooks`（`home.js` 提供）
```js
homeHooks.username            // 现在登录的 username（String）
homeHooks.getStatus()         // 最新一次的 /api/status 回传（object），还没载入时是 null
homeHooks.openConfirm(prefill)
  // 打开现有的"确认表单"并预先填好：prefill = { minutes: 25, subject: "", mood: "NORMAL" }
  // subject、mood 可以省略。之后的 Confirm & log、loading、错误显示全部由 home.js 处理
```

### 5.4 两个事件（`home.js` 在 `document` 上发出）
```js
// 每次画完 status 都会发（页面载入、log 之后、Next Day 之后）
document.addEventListener("studypal:status", function (ev) {
  ev.detail.status            // 这次的 /api/status 回传
});

// 学习记录成功、#result 的内容已经写好之后才发（只有 /api/study/log，使用道具不会发）
document.addEventListener("studypal:logged", function (ev) {
  ev.detail.result            // /api/study/log 的回传（StudyResult JSON）
  ev.detail.entry             // 这次送出的 { subject, minutes, mood }（minutes 是 number）
  ev.detail.status            // log 之后的 /api/status
  ev.detail.before            // log 之前的 /api/status（用来做数字从旧值跳到新值的动画）
});
```

### 5.5 前端规则（`CLAUDE.md` 的"前端规则"，新文件也要遵守）
- 纯 HTML / CSS / JS，不能用 library、CDN、npm；界面一律英文
- **JS 不能有游戏规则**：所有数字都来自 API（XP、金币、200 分钟、240 分钟都不能写死在 JS 里）
- 样式照 `DESIGN.md`：只用 `style.css` 里已有的颜色变量（`--frame`、`--pencil`、`--ink`、`--brick`…）和字体（`--sans`、`--hand`），按钮用现有的 `.btn` / `.btn.secondary` / `.btn.quiet`，提示用 `.notice`。**不要加新颜色**。Cheng 合并前会统一调整细节
- 动画要支持 `@media (prefers-reduced-motion: reduce)`：用户关掉动画时直接显示结果

---

## 6. 群里确认后要补进 FRAMEWORK 的内容

1. 第 5.2 节的表多 4 行：`web/js/timer.js` + `web/css/timer.css` → Jianbao；`web/js/feedback.js` + `web/css/feedback.css` → Yunxian
2. 第 6.2 节：加上本文件第 3 节的签名
3. 第 9 节 API 表：`/api/status`、StudyResult、`/api/report/weekly` 加上本文件第 4 节的字段
4. 第 3 节游戏规则：加一行"休息提醒：todayMinutes ≥ 200 → needsRest"

---

## 7. 全部合并后的测试（大家一起）

- [ ] `javac -encoding UTF-8 -d out src/Main.java src/*/*.java` 没有错误
- [ ] 计时器：Start → 等 1 分钟多 → Stop → 表单出现、分钟已经填好 → Confirm & log 成功
- [ ] 计时器：开始后刷新页面，时间还在继续；不到 1 分钟按 Stop → 显示提示，不送出
- [ ] Log 之后：XP 条有动画、金币跳动、明细那一行的数字和 FRAMEWORK 第 3 节的验算一致
- [ ] 当天累计到 200 分钟以上：出现休息提醒，猫和龙的台词不同；Next Day 之后提醒消失
- [ ] 周报：横条的科目和分钟数，和周报文字里的统计一致
- [ ] 一直升级到 Lv 15 以上（可以多买 Star Candy），Home 的刻度不会挤成一团
- [ ] AI 断掉（把 `config.txt` 的 key 改错）：以上功能照常，fallback 提示照样显示
