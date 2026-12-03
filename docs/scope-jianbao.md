# Jianbao 的工作范围（Job Scope）— 伙伴 + 商店 + 背包 + Report 汇整

> 给 Claude Code：请先完整阅读 `docs/FRAMEWORK.md`（全组的合约：class 名、method 签名、数值、文件格式都以它为准），再读这份文件。
> 这份文件只包括 **Jianbao 负责的部分**。其他组员的 class **只能调用，不能修改**。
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

### Jianbao 负责的东西
| 部分 | 内容 |
|---|---|
| model | `Companion`（abstract）、`Cat`、`Dragon`、`ShopItem`（abstract）、`Food`、`Toy`、`Inventory` |
| service | `ShopManager` |
| exception | `InsufficientCoinsException`、`InventoryFullException`：class 文件已经建好，你负责在自己的 method 里 throw，并在 video 里讲解 |
| Report | **7 Conclusion + 封面 + 汇整排版**（收齐每个人的章节，统一格式） |
| Video | 讲解自己的 class；配合讲 Create Companion、Shop 页面 |

**优先顺序**：`Companion` / `Cat` / `Dragon` → `ShopItem` / `Food` / `Toy` → `Inventory` → `ShopManager`。
Jiahao 的 `GameEngine` 和 Yunxian 的 `UserManager` 都要用到 `Companion`，所以它最先做。

---

## 1. 必须遵守的规则（违反会被扣分）

1. **不能用 Java Collections 存任何对象**：`ArrayList`、`List`、`Map`、`HashMap`、`Set` 都不能用，`Files.readAllLines`、stream 的 `toList()` 也不能用。只能用普通 array + 一个 `int` counter（`String.split()` 回传的是 array，可以用）
2. **所有 class、constructor、method 都要写 `public`**（见 `FRAMEWORK.md` 第 6.2 节开头），private 的 field 和内部 helper 除外
3. **签名一字不差照 `FRAMEWORK.md` 第 6.2 节**。可以多加 helper method，但不能改已经定好的签名
4. **service method 只改内存里的数据，不自己存档**（`FRAMEWORK.md` 第 6.1 节）。`ApiServer` 每次成功的 POST 之后会调用你的 `saveAll(um)`
5. **不要重新建 exception**：6 个都已经在 `src/exception/`，直接 `import exception.XxxException;` 来 throw
6. Exception 的 message 和所有显示给用户的文字都用**英文**，例如 `"You need 15 more coins."`
7. 读写文件用 Yunxian 的 `FileManager`（`readLines`、`writeLines`、`escape`），不要自己再写一套
8. 每个 class 和重要的 method 都要写 comment，命名清楚。用到课外的东西时，在 comment 里用简单的英文解释
9. **不能改别人的文件**：`ApiServer`、`JsonUtil`、`Main`、`web/`、`seed/` 是 Cheng 的；`User` / `Student` / `UserManager` / `FileManager` / `AIHelper` 是 Yunxian 的；`GameEngine` 等是 Jiahao 的。需要改 → 在群里说

---

## 2. 现在的状态（开工前必看）

- 6 个 exception 已经在 `src/exception/`，不用再写
- Cheng 正在建**所有 class 的空壳（stub）**：签名正确、回传假数据、里面写 `// TODO(Jianbao): ...`；`Inventory.CAPACITY` 常量也会建好
- stub 合并进 `main` 后，Cheng 会**在群里通知**（流程见 `FRAMEWORK.md` 第 11 节"开工流程"）。**收到通知之前，不要开始写 code**，不然你自己建的文件会和 stub 冲突（现在可以先读 FRAMEWORK 和这份文件，想好怎么写）
- 收到通知后 `git pull origin main`，**直接在 stub 文件里**把假数据换成真正的 code，不要另外建新文件
- `FileManager` 已经在 `main` 里（`src/service/FileManager.java`）。它的 `readLines` / `writeLines` / `appendLine` 目前还有 `throws InvalidInputException`，Yunxian 会照 FRAMEWORK 拿掉。如果你用到时他还没改完，先等他合并再 `git pull`，**不要自己改 `FileManager`**

---

## 3. 每个 class 要做什么

### 3.1 `Companion` / `Cat` / `Dragon`（`src/model/`）
数值：`FRAMEWORK.md` 第 3 节；签名：第 6.2 节

- `Companion`（abstract）：
  - `getLevel()` = `totalXp / 100 + 1`
  - `getStage()`：Lv1–4 → 0，Lv5–9 → 1，Lv10+ → 2
  - `getXpIntoLevel()` = `totalXp % 100`；`getXpToNextLevel()` = `100 - totalXp % 100`
  - `addXp(amount)`：只加 XP。**升级、进化、生成故事是 Jiahao 的 `GameEngine` 判断的**（它会比较 addXp 前后的 `getLevel()` / `getStage()`），这里不用管
- `Cat`：
  - `getSpecies()` → `"CAT"`
  - `getSpeciesMultiplier(minutes, mood)`：mood 是 `HAPPY` → 1.2，否则 1.0
  - `getStageName()`：0 Kitten / 1 Cat / 2 Cat King
  - `getPersonality()`：给 AI prompt 用的英文描述，**慵懒、傲娇**（例如 "lazy, proud, secretly caring; speaks with a cool, slightly teasing tone"）
  - `getFallbackLine()`：AI 失败时用的台词，准备 **至少 5 句**，用 `Random` 随机挑一句（Ch2）
- `Dragon`：
  - `getSpecies()` → `"DRAGON"`
  - `getSpeciesMultiplier(minutes, mood)`：minutes ≥ 60 → 1.2，否则 1.0
  - `getStageName()`：0 Dragon Egg / 1 Baby Dragon / 2 Great Dragon
  - `getPersonality()`：**热血、爱挑战**
  - `getFallbackLine()`：同上，至少 5 句
- 台词和性格都要**原创**，不能用任何现有角色

### 3.2 `ShopItem` / `Food` / `Toy`（`src/model/`）
- `Food(id, name, price, xpValue)`：
  - `getType()` → `"FOOD"`
  - `getEffectText()` → `"+20 XP"`
  - `use(s)`：`s.getCompanion().addXp(xpValue)`，回传 `"Mochi ate Dried Fish! +20 XP"` 这种讯息（GameEngine 调用前已经检查过伙伴不是 `null`）
  - `toFileLine()` → `FOOD|id|name|price|xpValue`
- `Toy(id, name, price, effect)`：
  - `getType()` → `"TOY"`
  - `getEffectText()`：`XP_BOOST` → `"Next study XP x1.5"`、`COIN_BOOST` → `"Next study coins x2"`、`STREAK_SHIELD` → `"Protects your streak for one missed day"`
  - `use(s)`：用 `switch` 看 effect。**同一种 buff 已经生效 → `InvalidInputException`**（例如 `"Yarn Ball is already active."`）；否则 `s.setXpBoost(true)` / `setCoinBoost(true)` / `setStreakShield(true)`，回传讯息
  - `toFileLine()` → `TOY|id|name|price|effect`

### 3.3 `Inventory`（`src/model/`）
- `public static final int CAPACITY = 5`；`ShopItem[] items = new ShopItem[CAPACITY]` + `count`
- `add(item)`：满了 → `InventoryFullException`（例如 `"Your bag is full (5/5)."`）
- `remove(slot)`：slot 从 0 开始；`slot < 0` 或 `slot >= count` → `InvalidInputException`；回传被拿掉的道具
- **重要（和 Jiahao 的约定，写在 `FRAMEWORK.md` 第 6.2 节）**：`remove` 之后要把后面的道具**往前移**（Ch5），保持 `items[0..count-1]` 连续，没有空洞。这样 `getItems()[i]` 就是 slot `i`，网页显示的 slot 和 `GameEngine.useItem(s, slot)` 用的是同一个号码
- `getItems()`：回传刚好 `count` 长度的新 array，顺序和 slot 一样
- `isFull()`、`getCount()`

### 3.4 `ShopManager`（`src/service/`）
- `ShopItem[] items` 容量 50 + `itemCount`（`FRAMEWORK.md` 第 12 节）
- `getItems()`：回传刚好长度的新 array
- `buy(s, itemId)`，**检查的顺序很重要，全部检查通过才扣钱**：
  1. 找不到 itemId → `InvalidInputException`
  2. 金币不够 → `InsufficientCoinsException`，message 写差多少，例如 `"You need 15 more coins."`
  3. 背包满 → `InventoryFullException`
  4. `s.spendCoins(price)`，`s.getInventory().add(item)`，回传 `"You bought Dried Fish!"` 这种讯息
- `addItem(type, name, price, valueOrEffect)`（admin 用，规则：`FRAMEWORK.md` 第 2 节 A2）：
  - type 只能 `FOOD` / `TOY`；name 不能空、不能有 `|`；price > 0
  - FOOD：`valueOrEffect` 是 XP 数值，要 > 0；不是数字（`NumberFormatException`）→ `InvalidInputException`
  - TOY：`valueOrEffect` 只能是 `XP_BOOST` / `COIN_BOOST` / `STREAK_SHIELD`
  - 任何不对 → `InvalidInputException`
  - ID 自动生成：FOOD 是 `F001`、`F002`…，TOY 是 `T001`…。**`loadAll` 之后编号要从现有最大的号码继续**，不然重启后会生成重复的 ID
  - 商店满了（50）→ `InvalidInputException`
- `removeItem(itemId)`：找不到 → `InvalidInputException`；删除后把后面的往前移。**学生背包里已经有的同一个道具不受影响**（背包存的是整个道具，见 `FRAMEWORK.md` 第 8 节）
- `loadAll(um)`：
  1. 读 `data/shop.txt`，按第 1 栏建 `Food` 或 `Toy`
  2. 读 `data/inventory.txt`：`username|` + 整个道具的 fileLine → `um.findStudent(username)` → `s.getInventory().add(...)`；找不到学生或背包满就跳过并 print 警告
  3. 格式坏掉的行：跳过，**不能 crash**
- `saveAll(um)`：写 `shop.txt`；`inventory.txt` 用 `um.getAllStudents()`，每个学生背包里的每个道具写一行 `username|` + `item.toFileLine()`

---

## 4. 和别人的接口

| 谁 | 用你的什么 |
|---|---|
| Yunxian（`Student`、`UserManager`） | `new Inventory()`、`new Cat(...)` / `new Dragon(...)` |
| Jiahao（`GameEngine`、`StoryManager`） | `getLevel`、`getStage`、`getStageName`、`addXp`、`getSpeciesMultiplier`、`getPersonality`、`getFallbackLine`、`ShopItem.use`、`Inventory.getItems` / `remove` |
| Cheng（`ApiServer`） | `ShopManager` 的全部 public method、`Inventory.CAPACITY`、`getEffectText`、Companion 的 getter（`/api/status`） |

| 你用谁的 | 什么 |
|---|---|
| Yunxian | `Student`（getter / setter）、`UserManager.findStudent` / `getAllStudents`、`FileManager` |

---

## 5. 验收清单（交 PR 前自己测）

测试可以写一个临时的 `main`，**测试用的文件不要 commit**；`ApiServer` 完成后也可以直接在网页上测。

- [ ] `totalXp` 0 / 99 / 100 / 390 / 400 / 900 的 level、stage、stageName、xpIntoLevel、xpToNext 都对（390 → Lv4、stage 0、差 10）
- [ ] Cat HAPPY → 1.2、NORMAL → 1.0；Dragon 59 分钟 → 1.0、60 分钟 → 1.2
- [ ] `getFallbackLine()` 多叫几次会出现不同的台词
- [ ] 买东西：金币不够、背包满、ID 不存在，各报对应的 exception，而且**失败时金币没有被扣**
- [ ] 背包放 3 个，remove slot 1 → 剩下的 2 个往前移，`getItems()` 的顺序正确；remove slot 5 / -1 / 空格子 → `InvalidInputException`
- [ ] Toy：XP_BOOST 已经生效时再用一次 → `InvalidInputException`
- [ ] Admin 新增 FOOD（XP 数值写 `abc`）、TOY（effect 写错）、名字有 `|`、价格 0 → 都是 `InvalidInputException`
- [ ] 新增道具 → 重启 → 再新增，ID 不会重复
- [ ] 删除商店道具后，已经买了它的学生背包里还在、还能用
- [ ] `saveAll(um)` → 重启 → `loadAll(um)`，商店和每个人的背包都一样
- [ ] 全程没用任何 Collection
- [ ] `javac -encoding UTF-8 -d out src/Main.java src/*/*.java` 编译通过

---

## 6. Report 汇整
- 负责 **7 Conclusion**、**封面**，以及把每个人的章节收齐、统一格式和排版
- Cheng 负责 3.5 Frontend and Connection to the Backend、4 Screenshots；其他人的章节等群里分配
- 截止前预留时间检查：章节编号、截图清楚、名字和学号正确

## 7. Git 流程
- 从最新的 `main` 开自己的 branch（例如 `jianbao-companion`、`jianbao-shop`），一个 class 或一组相关 class 一个 PR
- 开 PR 前 `git pull origin main`，处理 conflict，确认能编译
- commit 小一点、message 写清楚
- `config.txt` **永远不能 commit**

## 8. 自己要能讲清楚（video）
- 继承和多态：`Companion` → `Cat` / `Dragon`（倍数、阶段名、性格不同），`ShopItem` → `Food` / `Toy`（`use()` 不同）
- `buy` 为什么要先全部检查完才扣钱
- `Inventory` 删除时为什么要把后面的往前移
- `InsufficientCoinsException`、`InventoryFullException` 在哪里 throw，最后怎么显示在网页上
