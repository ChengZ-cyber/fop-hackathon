# Jiahao — Phase 3 任务

> 给 Claude Code：先读 `docs/FRAMEWORK.md`，再读 `docs/phase3-plan.md`（共用合约），最后照这份文件做。
> 只改 Jiahao 的文件：`StudyLog`、`StudyResult`、`StoryChapter`、`GameEngine`、`StoryManager`、`ReportGenerator`。
> 新的 method 名字和签名**一字不差**照 `phase3-plan.md` 第 3 节，不能自己改名。
> 一个任务开一个 branch、一个 PR，从最新的 `main` 开。开 PR 前先 `git pull origin main`，并确认能编译。

---

## J0 修好 main 的编译错误（Must，最优先，今天做）

现在 `main` 编译不过，全组都卡在这里。`javac -encoding UTF-8 -d out src/Main.java src/*/*.java` 有 7 个错误，原因是用了和 FRAMEWORK 6.2 节不一样的名字：

| 文件 : 行 | 现在写的 | 改成（FRAMEWORK 6.2） |
|---|---|---|
| `GameEngine.java:114` | `s.isXpBoost()` | `s.hasXpBoost()` |
| `GameEngine.java:119` | `s.isCoinBoost()` | `s.hasCoinBoost()` |
| `GameEngine.java:196` | `s.isStreakShield()` | `s.hasStreakShield()` |
| `GameEngine.java:224`、`:251` | `c.getXp()` | `c.getTotalXp()` |
| `GameEngine.java:310` | `FileManager.writeLines(LOGS_FILE, lines)` | `FileManager.writeLines(LOGS_FILE, lines, logCount)` |
| `StoryManager.java:142` | `FileManager.writeLines(STORIES_FILE, lines)` | `FileManager.writeLines(STORIES_FILE, lines, count)` |

- 改完要**真的编译一次**，确认 0 个错误再开 PR
- PR 合并后在群里说一声，大家才能继续

---

## J1 XP 计算明细（Must）

**目的**：Log 之后网页显示 `60 min → 12 base × 1.2 happy × 1.2 cat × 1.1 streak = 19 XP`，评审一看就懂 XP 规则，也能顺便展示猫和龙的多态加成。

### 1. `StudyResult` 加 5 个 field + getter / setter
```java
private int baseXp;
private double moodMultiplier;
private double speciesMultiplier;
private double streakMultiplier;
private double buffMultiplier;

public int    getBaseXp()             public void setBaseXp(int b)
public double getMoodMultiplier()     public void setMoodMultiplier(double m)
public double getSpeciesMultiplier()  public void setSpeciesMultiplier(double m)
public double getStreakMultiplier()   public void setStreakMultiplier(double m)
public double getBuffMultiplier()     public void setBuffMultiplier(double m)
```
Constructor 里全部是 0（和其他数字一样）。

### 2. `GameEngine.logStudy()` 把每一项填进去
- 现在 `logStudy` 是把整条公式写在一行里。拆成 5 个变量（base、mood、species、streak、buff），用它们算 XP，同时用 setter 填进 `result`
- `useItem()` **不用**填（保持 0）

### 3. 顺便修 placeholder（`GameEngine.java` 最下面的 `TODO(Jiahao)`）
- FRAMEWORK 第 3 节：`base = minutes / 5`（**整数除法**）。现在的 `baseXp()` 写成 `minutes / 5.0`，47 分钟会算出 9.4，应该是 9。改成回传 `int`
- 用 FRAMEWORK 第 3 节的 3 个验算检查：猫 60 分 HAPPY streak 3 → **19**；龙 60 分 HAPPY streak 0 → **17**；龙 45 分 NORMAL streak 0 → **9**

### 测试
写一个临时的 `main`（**不要 commit**）跑 3 个验算，印出 XP 和 5 个数值，确认 XP 对、5 个数值相乘再 `Math.round` 等于 XP。

---

## J2 完成周报 `generateWeekly`（Must，原本就要做的）

`ReportGenerator.java` 现在还是 stub（`TODO(Jiahao)`）。照 FRAMEWORK：
- 统计这个学生**最近 7 天**的记录：`day` 在 `s.getDay() - 6` 到 `s.getDay()` 之间（包括两头），而且 username 相同
- 内容：总分钟、每个科目的分钟、平均心情或天数等等
- `ai.ask("REPORT", prompt)` 要 3 条具体建议；catch `AIServiceException` → 建议栏写 `AI advice unavailable`
- 写到 `reports/weekly_<username>_day<N>.txt`（FRAMEWORK 6.1：`ReportGenerator` 可以自己写文件）
- 回传报告文字

---

## J3 周报科目统计（Must）

**目的**：周报页用横条画每个科目的分钟（Cheng 负责画）。

在 `ReportGenerator` 加两个 method：
```java
/** Subjects studied in the last 7 days, no repeats, most minutes first. Length 0 if none. */
public String[] getWeekSubjects(Student s, StudyLog[] allLogs)

/** Total minutes of each subject, same order as getWeekSubjects. */
public int[] getWeekMinutes(Student s, StudyLog[] allLogs)
```
- "最近 7 天"和 J2 **完全一样**（建议写一个 private helper `isInLastWeek(StudyLog log, Student s)`，两边共用）
- 科目名字比较用 `equalsIgnoreCase`（`java` 和 `Java` 算同一个），显示第一次出现时的写法
- **不能用 Collection**：先开 `new String[allLogs.length]` + `new int[allLogs.length]` + count，最后复制成刚好长度的新 array
- 排序用 bubble sort 或 selection sort（Ch5），两个 array 要**一起换位置**
- 两个 method 回传的长度和顺序一定要一样

### 测试
demo 账号（`demo / demo123`）有 7 天的记录。临时 `main` 印出两个 array，和 `generateWeekly` 文字里的科目分钟对一下。

---

## J4 AI 反应提醒休息（Optional，等 Yunxian 的 Y1 合并后才能做）

`logStudy()` 里伙伴反应的 prompt：如果 `s.needsRest()` 是 true，在 prompt 后面加一句
`" The student has studied a lot today, so also remind them to take a short break."`
（`needsRest()` 是 Yunxian 在 `Student` 加的，合并之前调用会编译失败。）

---

## 不用做的
- 故事 50 章上限：`StoryManager.generateChapters` 已经有 `existing >= MAX_PER_STUDENT` 的检查，OK
- 经验 / 等级上限：已决定不做，等级无限

## 做完之后
每个 PR 合并后在群里通知 Cheng。他会在 `ApiServer` 把 `breakdown` 和 `subjects` 接到网页上（`phase3-plan.md` 第 4 节）。
