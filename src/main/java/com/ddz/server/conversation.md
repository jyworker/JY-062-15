# 游戏规则参数化配置

> **Workspace:** /home/jiangyong/ws/bytedance/solo0601/JY-062/JY-062-15

---

**User**

将游戏规则参数化为配置文件：支持经典/癞子/不洗牌三种玩法切换，炸弹倍数、春天倍数、叫分范围、底牌数量等参数通过YAML配置文件动态加载，修改配置后下一局自动生效无需重启。

**Assistant**

让我搜索与斗地主游戏规则参数相关的代码，特别是关于炸弹倍数、春天倍数、叫分范围和底牌数量的信息。



### Relevant Code Snippets
1. /home/jiangyong/ws/bytedance/solo0601/JY-062/JY-062-15/src/main/java/com/ddz/server/GameRoom.java:L22-L23
  — 游戏中炸弹倍数和基础叫分的初始化定义

2. /home/jiangyong/ws/bytedance/solo0601/JY-062/JY-062-15/src/main/java/com/ddz/server/GameRoom.java:L157-L158
  — 叫分范围限制在1-3分之间

3. /home/jiangyong/ws/bytedance/solo0601/JY-062/JY-062-15/src/main/java/com/ddz/server/GameRoom.java:L235-L237
  — 炸弹出现时倍数翻倍的逻辑

4. /home/jiangyong/ws/bytedance/solo0601/JY-062/JY-062-15/src/main/java/com/ddz/server/GameRoom.java:L301-L315
  — 春天判定逻辑及相应的倍数翻倍

5. /home/jiangyong/ws/bytedance/solo0601/JY-062/JY-062-15/src/main/java/com/ddz/server/GameRoom.java:L118
  — 底牌数量为3张的定义

6. /home/jiangyong/ws/bytedance/solo0601/JY-062/JY-062-15/src/main/java/com/ddz/server/GameRoom.java:L92
  — 初始化基础叫分为1分

现在我对代码库有了全面的了解。接下来，我将制定实施计划并开始执行。

现在我来创建三个 YAML 配置文件：

现在我来创建 `ConfigManager`，支持 `YAML` 加载、文件监控和模式切换：

现在，主要的修改是：重写 `GameRoom`，使其使用 `ConfigManager`，而不是硬编码的值：

现在我将修改 `GameRoom`，使其使用 `ConfigManager`。我需要进行多处修改，因此我将编写整个更新后的文件：

构建成功！让我再检查一下配置文件是否正确地复制到了输出：

所有任务已完成，编译通过。下面是完整的改造总结：

---

## 改造概述

将斗地主游戏的所有硬编码规则参数抽取为 YAML 配置文件，支持经典/癞子/不洗牌三种玩法切换，修改配置后下一局自动生效。

### 新增文件

**1. 三套 YAML 配置文件**（[config](file:///home/jiangyong/ws/bytedance/solo0601/JY-062/JY-062-15/src/main/resources/config) 目录）

| 文件 | 模式 | 关键差异 |
|------|------|---------|
| [classic.yaml](file:///home/jiangyong/ws/bytedance/solo0601/JY-062/JY-062-15/src/main/resources/config/classic.yaml) | 经典模式 | 标准规则，洗牌，炸弹×2，春天×2 |
| [laizi.yaml](file:///home/jiangyong/ws/bytedance/solo0601/JY-062/JY-062-15/src/main/resources/config/laizi.yaml) | 癞子模式 | 洗牌 + 癞子牌（随机底牌中的一张作为癞子） |
| [noshuffle.yaml](file:///home/jiangyong/ws/bytedance/solo0601/JY-062/JY-062-15/src/main/resources/config/noshuffle.yaml) | 不洗牌模式 | 不洗牌，炸弹×4，春天×3 |

每套配置包含的可调参数：

```yaml
mode: classic              # 模式标识
modeName: 经典模式          # 模式显示名
numPlayers: 3              # 玩家数
landlordCardCount: 3       # 底牌数量
cardsPerPlayer: 17         # 每人手牌数
baseBid: 1                 # 基础叫分
maxBid: 3                  # 最大叫分
bombMultiplier: 2          # 炸弹倍数
springMultiplier: 2        # 春天倍数
shuffleDeck: true          # 是否洗牌
laiziEnabled: false        # 是否启用癞子
laiziCardCount: 1          # 癞子牌数量
```

**2. [GameConfig.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-062/JY-062-15/src/main/java/com/ddz/server/GameConfig.java)** — 配置 POJO 类，包含所有参数的 getter/setter 及默认值

**3. [ConfigManager.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-062/JY-062-15/src/main/java/com/ddz/server/ConfigManager.java)** — 配置管理器，核心能力：
- **YAML 加载**：优先从外部文件系统 `config/` 目录读取，其次从 classpath 读取
- **文件监视**：通过 `WatchService` 守护线程监听配置文件变更，自动热加载
- **模式切换**：`switchMode("laizi")` 即时切换，下一局生效

### 修改文件

**4. [GameRoom.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-062/JY-062-15/src/main/java/com/ddz/server/GameRoom.java)** — 消除所有硬编码，改为从 `ConfigManager` 动态读取：
- `NUM_PLAYERS=3` → `config.getNumPlayers()`
- `baseBid=1` → `config.getBaseBid()`
- `bid<=3` → `bid<=config.getMaxBid()`
- `scoreMultiplier*=2`（炸弹）→ `scoreMultiplier*=config.getBombMultiplier()`
- `scoreMultiplier*=2`（春天）→ `scoreMultiplier*=config.getSpringMultiplier()`
- `deck.subList(51,54)` → `config.getLandlordCardCount()` 动态底牌数
- `deck.subList(i*17,(i+1)*17)` → `config.getCardsPerPlayer()` 动态分牌
- `Collections.shuffle(deck)` → 根据 `config.isShuffleDeck()` 条件洗牌
- 新增癞子模式支持：`config.isLaiziEnabled()` 时从底牌中随机选取癞子牌

**5. [GameServer.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-062/JY-062-15/src/main/java/com/ddz/server/GameServer.java)** — 初始化 `ConfigManager` 并注入 `GameRoom`，新增服务器控制台命令：
- `mode classic/laizi/noshuffle` — 切换游戏模式
- `modes` — 查看所有可用模式
- `config` — 查看当前配置
- `quit` — 关闭服务器

**6. [pom.xml](file:///home/jiangyong/ws/bytedance/solo0601/JY-062/JY-062-15/pom.xml)** — 新增 SnakeYAML 1.29 依赖

### 热加载机制

配置的生效时机设计为"**下一局自动生效**"：`GameRoom.startGame()` 每次开局时从 `ConfigManager.getConfig()` 读取最新配置，无需重启服务器。两种触发方式：

1. **修改 YAML 文件**：`WatchService` 检测到当前模式的 YAML 文件被修改后自动重新加载
2. **服务器控制台**：输入 `mode laizi` 等命令即时切换模式

---

