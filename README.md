# Skyziyou

[English](./README_EN.md) | 简体中文

> **新手先看：[快速配置教程](QUICKSTART.md)** — 用几个例子讲清轮盘、快捷键、聊天规则、音效、提醒和别名的配置。

> 本模组为 AI 辅助生成，如有介意请勿使用。

本模组为 Minecraft Fabric 端多功能辅助模组（主要用于 Hypixel SkyBlock）：按住自定义按键打开 8 方位指令轮盘，鼠标滑向方位后左键（或松开按键）快速执行预设指令或发送聊天消息；此外还包含自定义快捷键、命令别名、按频道匹配的自定义聊天规则、聊天音效、屏幕横幅提醒、实体高亮、矿井尸体播报与高亮、Slayer Boss 血量与目标指示器、Loadout 自动关闭、High Class Archfiend Helmet（赌狗头）掉落统计与价值提醒、私信自动邀请等独立功能。支持 **Minecraft 26.2 与 26.3**，两个版本由同一份源码构建、分别发布对应 jar。

## 界面预览

**游戏内轮盘：**

![游戏内轮盘](UI.png)

**设置界面 - 实体高亮：**

![实体高亮设置页](settingpage.png)

**设置界面 - 自定义聊天规则：**

![自定义聊天规则设置页](settingpage2.png)

## 功能特性

- **8 方位轮盘（Command Wheel）**：上、右上、右、右下、下、左下、左、左上，每个方位可独立配置内容
  - 以 `/` 开头的条目作为**指令**执行；其他内容作为**聊天消息**原样发送
  - 左键点击执行，或开启 "Execute On Release" 后松开触发键直接执行
  - 轮盘打开时自动**锁定视角**并**吞掉原版鼠标点击**，不会误攻击/误放方块；右键随时取消，超时自动关闭
- **内置分类设置界面**：游戏内输入 `/skyziyou` 或 `/sz` 打开，深色主题 + 左侧分类侧栏，开关为绿色 ✓ / 红色 ✕，各功能位于独立子页面，改动即时生效、Esc/完成时自动保存；侧栏底部可在 **English / 中文** 之间切换界面语言
- **General（综述页）**：显示当前版本号、GitHub 链接，以及手动"检查更新"——只查询最新 release，不自动下载安装
- **配置档案（Profiles）**：按场景切换**轮盘 8 个槽位**与**自定义快捷键**；支持复制、新建、重命名、删除（至少保留一个）；其余设置全局共享。切换档案时自动关闭已打开的轮盘，已按住的快捷键需重新按下
- **自定义快捷键（Custom Shortcuts）**：任意按键/鼠标键绑定一条指令或消息，按下立即执行，可单独启用/停用，按键冲突会标红提示
- **命令别名（Command Aliases）**：把你在聊天框手输的 `/` 命令改写成另一条命令或聊天消息；仅精确匹配（忽略大小写），支持总开关、逐条开关和日志提示；全新安装自带 `/pl` → `/p leave`
- **Screen Alerts（屏幕提醒）**：聊天中出现指定文字时，在屏幕上方弹出居中横幅 4 秒
  - 每行：触发文字（忽略大小写包含匹配）→ 显示内容（支持 § 颜色码、`[player]`、`[me]` 占位符，留空显示原文）→ 频道（ANY/PC/GC/AC/PM/SYS）
  - 页面右上角 **调整** 按钮打开"位置与外观"子页面：X / Y 位置（屏幕百分比）、字号（1.0–5.0x，步进 0.25）、文字颜色（12 种预设）、背景条开关（**默认关闭**），带实时预览与 **恢复默认**（50% / 16% / 2.5x / 琥珀金 / 无背景）
  - 相同内容只刷新计时不叠加，不同内容最多同时显示 5 条
- **Entity Highlights（实体高亮）**：按生物显示名（包含匹配，忽略大小写）给生物加原版发光轮廓，**隔墙可见**
  - 每行：开关 → 名字 → 轮廓颜色（15 种原版颜色循环）→ 删除；多条命中时列表最上方规则生效
  - 同时识别生物自带名字与头顶全息文字；匹配的是生物本体，自动跳过盔甲架和玩家自己
  - 生成时匹配 + 每 2 秒全量对账；页面提供 Debug 覆盖层查看附近目标与矿井尸体状态
- **Custom Chat Rules（自定义聊天规则）**：按聊天频道匹配收到的消息正文，自动发送回复或执行指令
  - 匹配方式：包含或正则；每条规则可用 **Aa** 切换大小写（默认忽略）、**延时**按钮设置 0–10 秒后执行
  - 占位符：`[player]` = 发送者昵称、`[me]` = 自己昵称；正则模式额外支持 `$1`–`$9`
  - 频道前缀按服务器下发的 § 颜色码识别，玩家无法伪造；每条规则 3 秒冷却，动作经全局队列 1 秒一条限速，可限定仅 Hypixel 生效
  - 支持**匹配自己的消息**（默认关闭）、**一键临时开关热键**与本地 Log 日志
  - 全新安装首次启动自带三条公会频道示例规则：`@[me] !i` → `/p [player]`、`@[me] boop` → `/boop [player]`、`@[me] p` → `/p [player]`（正则匹配，可自由修改或删除，仅生成一次）
- **Chat Sounds（聊天音效）**：按聊天内容匹配，命中后只在本地播放音效（不发包、不发消息）
  - 内置 23 种原版音效；支持导入自定义 **.ogg / .mp3**（≤ 10 MB、≤ 60 秒），保存在 `config/skyziyou/sounds/`，可重命名/删除、即时试听
  - 每行：开关 → 匹配文本 → 音效选择面板 → ▶ 试听 → 连播次数（×1–×5）→ 频道 → Aa → 包含/正则；每条规则 2 秒冷却
  - 第一行是固定的**角色死亡**触发：原版死亡屏幕或 SkyBlock `☠ You …` 消息，默认关闭
- **Mineshaft Corpse Report（矿井尸体播报）**：进入 Glacial Tunnels 后读取 Tab 中 "Frozen Corpses" 区块，向 `/pc` 发送一次各类尸体数量
  - 详细格式（默认）：`/pc Frozen Corpses (4): 2x Lapis, 1x Umber, 1x Vanguard`；简略格式：`/pc Corpses (4): 2l 1u 1vg`
  - **尸体高亮**：按头部物品 ID 识别四类尸体并加发光轮廓（隔墙可见），距离默认 24 格可调（8–48），带 6 格滞回防闪烁
  - 数据直接来自 Tab 文本，不扫描实体、不受视距影响；每个矿井只播报一次
- **Slayer Boss 血量（Slayer）**：把自己 Slayer boss 的血量用大字显示在其脚下
  - 从 boss 头顶全息文字解析血量（如 `28.4M/40M❤`），只显示带自己 ID 的 boss，最多 48 格距离
  - **文字外观**：大小 50%–300%（默认 100%，100% 时一行约 0.9 格高）、位置（Boss 脚下方 -1 ~ +3 格，默认 0.2 格）、颜色（14 种预设）；**调整外观** 子页面提供三个滑块、僵尸脚下实时预览以及恢复默认
  - **目标指示器（Target Pointer）**：屏幕准星到 Boss 的连线；Boss 在屏幕外或身后时在屏幕边缘显示菱形标记；可分别开关、调整颜色
  - **Blaze 护盾附魔（Blaze Shield Attunement）**：Blaze Slayer 时在血量下方显示 Hellion Shield 附魔与层数（`ASHEN` / `AURIC` / `SPIRIT` / `CRYSTAL`），整行血量颜色也会跟随该附魔
  - **Enderman Slayer 破盾次数**：Hit Shield 阶段血量行被 `… 94 Hits` 取代时，同样会显示剩余 Hits 数
  - 支持自动识别 Wolf Slayer T5 附身狼的真身
- **Inventory — Loadout 自动关闭**：在 SkyBlock 的 Loadouts 菜单里装备一套后自动关闭该界面
  - 以服务器返回的 `You equipped …` 确认为准，并检查当前菜单标题包含 `Loadouts`，没有实际换装时界面保持打开
  - 固定延迟 100–1000 ms（步进 50 ms，默认 250 ms），或开启**随机关闭延迟**在 1–20 tick 之间按范围随机（默认 2–4 tick）
  - 功能默认**关闭**，页面带风险提示（无法保证完全 legit，使用需自行承担风险）
- **Archfiend Helmet（赌狗头）**：统计 High Class Archfiend Helmet的 "Double or Nothing" 掉落结果
  - **佩戴判定**：仅当自己头戴 High Class Archfiend Helmet（优先读取物品 `custom_data` 中的 `HIGH_CLASS_ARCHFIEND_HELMET`，兜底按显示名匹配）且收到以 `JACKPOT! You just DOUBLED a …` 或 `WOMP WOMP! You just DELETED a …` 开头的系统消息时记录；玩家自己聊天带频道/发送者前缀，不会误触发
  - **数量口径**：翻倍记录消息里显示的**翻倍前原始数量**（如 `x3` 记 3），删除记录删除数量；`JACKPOT!` / `WOMP WOMP!` 前面的无 `xN` 时数量为 1
  - **双表与双范围**：分别统计被删除与被翻倍的物品；范围按钮在 **本次（Session）** 与 **总计（Total）** 之间切换，默认显示本次；每次启动游戏清空 session 表，total 表保存到配置
  - **数量 / 次数切换**：总数与次数同时记录，按钮在"显示：总数 / 显示：次数"间切换
  - **分析（Analyze）**：同物品翻倍、删除、净数量并排显示，并按当前范围数量与 SkyCofl 中位价估算收益
    - **收益算法**：`收益：实际`（默认）按 `(翻倍数量 × 2 - 删除数量) × 中位价`；`收益：相对平均` 按 `(翻倍数量 - 删除数量) × 中位价`；底部总收益统计**整张表**，并提示部分物品无价格
    - **排序**：按钮循环 `排序：默认`（活跃度）→ `排序：收益最大`（收益从高到低）→ `排序：亏损最大`（亏损最大在前，无价格物品排最后）
  - **价格来源与缓存**：通过免费的 SkyCofl 接口获取物品表与 median 中位价，磁盘缓存过期天数可调（1–30 天，默认 7 天）；"刷新价格"按钮常驻第二行，点击后清空价格缓存并重新查询所有已记录物品；离线或接口异常时统计不受影响
  - **掉落提醒**：检测到翻倍/删除时查询价格，按消息中的翻倍前/删除数量 × 中位价计算价值，只有 **大于阈值** 才在屏幕显示；阈值滑块范围 **500k–10M**（步进 250k，默认 **1M**）
    - 翻倍用金色、删除用红色；位置、字号、背景开关沿用 Screen Alerts 的配置
    - 同一时间多个提醒按顺序逐条显示（每条 3 秒），队列上限 8 条；查不到价格的事件会被忽略
    - 顶部"掉落提醒"开关默认开启，关闭后立即清空待显示队列与当前横幅
  - **重置统计**：需要二级确认——第一次点击变为"确认重置?"，3 秒内再次点击才会清空全部总计与本次数据；超时或界面重建自动取消确认
- **Auto Party Invite**：收到正文恰好为 `!invite` 的 Hypixel 私信时自动执行 `/p <玩家>`（同玩家 60 秒冷却、命令 1 秒队列）

## 环境要求

| 项目 | 版本 |
|---|---|
| Minecraft | **26.2 或 26.3**（请下载与游戏版本对应的 jar） |
| Fabric Loader | >= 0.19.0 |
| Fabric API | 与游戏版本对应的最新版 |
| Fabric Language Kotlin | >= 1.13.0 |
| Java | >= 25 |

仅客户端模组，服务端无需安装。

## 安装

1. 安装 [Fabric Loader](https://fabricmc.net/use/installer/)
2. 下载 [Fabric API](https://modrinth.com/mod/fabric-api) 与 [Fabric Language Kotlin](https://modrinth.com/mod/fabric-language-kotlin)，放入 `mods` 文件夹
3. 从 [Releases](../../releases) 页面下载**与你的 Minecraft 版本对应**的模组 jar（文件名含 `mc26.2` 或 `mc26.3`），放入 `mods` 文件夹
4. 启动游戏

## 使用方法

1. 游戏内输入 `/skyziyou`（简写 `/sz`）打开设置界面，从左侧侧栏切换各功能分类
2. 进入 **Command Wheel** 子页面，点击 **Wheel Keybind** 按钮后按下任意键（或鼠标键）绑定触发键
3. 在右侧 8 个输入框中填入各方位要执行的指令或消息（留空表示该方位不可用）
4. 按住触发键打开轮盘 → 鼠标滑向目标方位 → 左键点击（或松开按键）执行；右键或超时关闭
5. 额外的按键直达指令：进入 **Custom Shortcuts** 子页面，添加一行并绑定按键、填入指令
6. 命令别名：进入 **Command Aliases** 子页面，每行填 **你输入的命令 → 实际执行的内容**
7. 屏幕提醒：进入 **Screen Alerts** 子页面，每行填 **要检测的聊天文字 → 屏幕横幅显示的内容 → 监听频道**；右上角"调整"可设置位置、字号、颜色和背景条
8. 自动聊天规则：进入 **Custom Chat Rules** 子页面，每行依次填写 **匹配文本 → 动作（`/` 开头为指令）→ 频道 → Aa → 包含/正则**，还可在行内设置 0–10 秒延时
9. 聊天音效：进入 **Chat Sounds** 子页面，每行填 **匹配文本 → 音效 → 连播次数 → 频道 → Aa → 包含/正则**，可导入自定义 `.ogg` / `.mp3`
10. 矿井尸体播报与高亮：进入 **Mineshaft Corpses** 子页面调整开关、格式与高亮距离
11. Slayer 血量与指示器：进入 **Slayer** 子页面开关血量显示、颜色、大小、目标指示器、Blaze 附魔显示，并可用 **Adjust Appearance** 精调位置与外观
12. 私信 `!invite` 自动邀请：进入 **Auto Party Invite** 子页面调整
13. 实体高亮：进入 **Entity Highlights** 子页面，每行填 **生物名字 → 轮廓颜色**；可用 Debug 按钮查看附近匹配与尸体状态
14. Loadout 自动关闭：进入 **Inventory** 子页面开启并设置固定/随机关闭延迟（默认关闭）
15. 赌狗头统计：进入 **Archfiend Helmet**（中文侧栏为"赌狗头"）子页面，可开关统计与掉落提醒、切换本次/总计与总数/次数、进入 **Analyze** 查看对比、收益与排序、调整价格缓存天数与提醒阈值
16. 所有设置保存在 `.minecraft/config/skyziyou.json`，可手动编辑，删除该文件即可重置（旧版 `commandwheel.json` 会在首次启动时自动迁移）；价格缓存位于 `.minecraft/config/skyziyou/archfiend_prices.json`

## 配置指南与示例

各子页面的行式列表通用操作：行首 ✓/✕ 控制该行启用/停用，行尾红色 X 删除该行，底部按钮添加新行，行数超出时可上下滚动；所有改动即时生效，Esc 或 Done 时自动保存。

### Custom Chat Rules（自定义聊天规则）

页面顶部三个总开关：**Enabled**（总开关）、**Log**（命中后本地聊天栏输出 `[ChatRules] ...` 日志）、**Hypixel Only**（仅 Hypixel 生效，建议保持开启）。

每行从左到右的字段：

| 控件 | 含义 |
|---|---|
| ✓/✕ | 该行规则的开关 |
| Match（第一个框） | 要匹配的聊天内容 |
| Action（第二个框） | 命中后执行的动作：`/` 开头为指令，否则发送聊天消息 |
| 延时按钮（0s–10s） | 点击在 0→1→…→10 秒间循环，命中后等待相应秒数再执行；0s=立即执行。挂起时弹出一次性横幅提示（受 Screen Alerts 总开关控制，4 秒后消失）。倒计时期间关闭规则/总开关、删除该行、断线或离开 Hypixel 会自动取消 |
| 频道按钮（ANY/PC/GC/AC/PM/SYS） | 只在指定频道触发：ANY=任意、PC=队伍、GC=公会、AC=全局公共聊天、PM=私信、SYS=系统消息 |
| Aa | 绿色=忽略大小写，红色=区分大小写 |
| `.*`/Ab | 绿色 `.*`=正则模式，灰色 Ab=普通"包含文字"模式 |
| X | 删除该行 |

匹配对象是**聊天正文**（已去掉 `Party > 玩家名:` 前缀和颜色码）。频道靠服务器下发的 § 颜色码识别，玩家无法通过打字伪造。

占位符（匹配框和动作框都可用）：

- `[me]`：你自己的昵称（匹配框里用于"别人提到我"）
- `[player]`：消息发送者昵称（SYS 系统消息没有发送者，会替换为空）
- `$1`–`$9`：仅正则模式，替换为对应捕获组内容

示例：

| 频道 | 模式 | Match | Action | 效果 |
|---|---|---|---|---|
| PC | 包含 | `!warp` | `/p warp` | 队伍里有人发 `!warp`，自动执行 `/p warp` 拉人 |
| GC | 正则 | `@[me] !i` | `/p [player]` | 公会里有人发 `@你的名字 !i`，自动邀请进队（首启自带） |
| GC | 正则 | `@[me] boop` | `/boop [player]` | 有人在公会 @你 并说 boop，自动 boop 回去（首启自带） |
| GC | 正则 | `@[me] p` | `/p [player]` | 公会里有人发 `@你的名字 p`，自动邀请进队（首启自带） |
| PM | 正则 | `^!pay (\d+)$` | `/pay [player] $1` | 别人私信 `!pay 1000` → 自动执行 `/pay 对方 1000`（自动付款类规则请谨慎添加） |
| ANY | 包含 | `[me] afk?` | `/pc back soon` | 任意频道有人问你是不是挂机，自动在队伍频道回复 |

安全机制：自己发出的消息和回声不会触发规则；每条规则 **3 秒冷却**；所有动作进入全局队列按 **1 秒一条**发送（队列上限 32 条，断线自动清空）；正则写错时只提示一次并自动停用该行。

### Chat Sounds（聊天音效）

页面顶部两个开关：**Enabled**（总开关）、**Log**（命中后本地聊天栏输出日志，默认开启）。命中规则后只在本地播放音效，**不会向服务器发送任何内容**，因此没有"仅 Hypixel"限制。

每行从左到右：

| 控件 | 含义 |
|---|---|
| ✓/✕ | 该行规则的开关 |
| Match（输入框） | 要匹配的聊天内容（支持 `[me]` 占位符） |
| 音效按钮 | 点击打开**音效选择面板**：可滚动列出全部 23 种原版音效和已导入的自定义音效，点条目即选用，点条目右侧 ▶ 试听 |
| ▶ | 按当前连播次数立即试听该行选中的音效 |
| ×n 按钮 | 点击在 **×1～×5** 之间循环，控制音效连续播放次数（每次间隔约 0.25 秒） |
| 频道按钮（ANY/PC/GC/AC/PM/SYS） | 同聊天规则 |
| Aa | 绿色=忽略大小写，红色=区分大小写 |
| `.*`/Ab | 绿色 `.*`=正则模式，灰色 Ab=普通包含模式 |
| X | 删除该行 |

**自定义音效**：在音效选择面板底部点 **＋ 添加自定义音效…**，选择 **.ogg（Ogg Vorbis）或 .mp3** 文件（单个 ≤ 10 MB、时长 ≤ 60 秒），命名并导入；文件保存在 `.minecraft/config/skyziyou/sounds/`。删除自定义音效后，引用它的规则会显示"（自定义音效已删除）"。

### Command Aliases（命令别名）

每行：✓/✕ → 你输入的命令（带不带 `/` 均可）→ 实际执行的内容 → X。**只精确匹配整条命令**（忽略大小写），带额外参数时不触发，原命令照常发出。仅对以 `/` 开头的输入生效；想一键发送普通聊天文字请用 Custom Shortcuts。

| 你输入 | 实际执行 | 说明 |
|---|---|---|
| `/pl` | `/p leave` | 一键退队（首启自带） |
| `/dt` | `/warp dungeon_hub` | 快捷传送地下城大厅 |
| `/hi` | `hello everyone` | 第二框不带 `/` 时作为聊天消息发出 |

### Screen Alerts（屏幕提醒）

每行：✓/✕ → 触发文字（忽略大小写的包含匹配）→ 横幅显示文字（留空则显示触发原文）→ 频道（ANY/PC/GC/AC/PM/SYS）→ X。横幅文字支持 § 颜色码和 `[player]`、`[me]` 占位符。

| 频道 | 触发文字 | 横幅内容 | 效果 |
|---|---|---|---|
| PC | `warp` | `§a[player] §f发起了 warp` | 队伍有人说 warp 时绿色提示是谁发起的 |
| SYS | `You found` | `§6§l掉落提示！` | 出现"You found …"掉落信息时金色大字提醒 |
| PM | `!invite` | `§c[player] 请求邀请` | 收到邀请请求私信时红色提示 |

横幅显示 4 秒；相同内容只刷新计时不重复堆叠，不同内容最多同时显示 5 条。页面右上角 **调整** 打开"位置与外观"页：X / Y 位置（0–100%）、字号（1.0–5.0x）、文字颜色（12 种预设）、文字背景条开关（默认关闭），下方按屏幕比例实时预览，并提供恢复默认（50% / 16% / 2.5x / 琥珀金 / 无背景）。

### Slayer（Slayer Boss 血量与指示器）

只对**自己的 Slayer boss** 生效（根据全息文字里的 `玩家名's SLAYER BOSS` 判定），从 boss 全息文字解析当前/最大血量并在脚下用大字绘制。

| 控件 | 说明 |
|---|---|
| Enabled | 血量显示总开关（默认开启），右侧色块点击循环 14 种颜色（默认红） |
| − / + | 文字大小 50%–300%，步进 25%（默认 100%，100% 时一行约 0.9 格高） |
| Target Pointer | 目标指示器总开关（默认开启），右侧色块调整指示器颜色；指向当前显示血量的 boss |
| Line to Boss | 屏幕上从准星连到 boss 的线（默认开启） |
| Off-screen Marker | boss 在屏幕外或身后时贴屏幕边缘显示菱形标记（默认开启） |
| Blaze Shield Attunement | Blaze Slayer：在血量下方显示护盾附魔与层数（ASHEN / AURIC / SPIRIT / CRYSTAL），整行血量改用对应颜色（默认开启） |
| Adjust Appearance | 打开外观调整页：文字大小、位置（boss 脚下 -1 ~ +3 格，默认 0.2 格，0.1 步进）、颜色（14 种预设）三个滑块 + 僵尸脚下实时预览，底部可恢复默认或返回 |

Enderman Slayer 进入 Hit Shield 阶段时，boss 名字行会变成 `… 94 Hits`，血量位置会改为显示剩余 Hits 数；若血量与 Hits 同时存在则 Hits 画在血量的第二行。

### Mineshaft Corpse Report（矿井尸体播报）

进矿井后自动读取 Tab 列表的 "Frozen Corpses" 并 `/pc` 播报一次，格式可切换详细/简略；页面的 **Highlight Corpses** 开关与距离滑块（8–48 格，默认 24）控制尸体发光轮廓。纯客户端实现，不扫描实体、不发送除播报外的任何包。

### Inventory（Loadout 自动关闭）

| 控件 | 说明 |
|---|---|
| Close Loadouts after equipping | 总开关，**默认关闭** |
| Close delay: X ms | 固定延迟 100–1000 ms，步进 50 ms（默认 250 ms）；开启随机延迟时变灰 |
| Random close delay | 改为随机 tick 延迟，关闭固定延迟滑块 |
| Random delay: A - B ticks | 双滑块范围 1–20 tick（默认 2–4，1 tick = 50 ms） |

判定依据是服务器返回的 `You equipped …` 消息且当前界面标题包含 `Loadouts`；点击但没有实际换装时菜单保持打开。关闭界面在延迟到点且当前仍为该菜单时执行。

### Archfiend Helmet（赌狗头）

统计佩戴 High Class Archfiend Helmet 时，聊天里出现的 `JACKPOT! You just DOUBLED a <物品> xN!` 与 `WOMP WOMP! You just DELETED a <物品> x2!` 系统消息：

- 只接受以这两个前缀开头的系统消息，并确认自己头部装备的是该头盔；玩家自己发的聊天不会计入
- 翻倍数量记录消息中的**翻倍前原始数量**；无 `xN` 时按 1 计
- 两张主表分别显示被删除与被翻倍的物品，可切换 **显示：总数 / 显示：次数** 以及 **范围：本次 / 总计**（默认本次；每次启动游戏清空本次，总计持久保存）
- 顶部 **重置统计** 需点击两次：第一次变成"确认重置?"，3 秒内再次点击才清空全部总计与本次数据

**Analyze（分析）页面**

| 控件 | 说明 |
|---|---|
| 收益：实际 / 收益：相对平均 | 切换收益算法，详见下方公式 |
| 价格缓存：X 天 | 1–30 天（默认 7 天），控制物品表和价格的缓存有效期 |
| 刷新价格 | 任意模式下都可用，清空本地缓存并重新查询所有已记录物品 |
| 排序：默认 / 收益最大 / 亏损最大 | 默认按活跃度；收益最大按单项收益从高到低；亏损最大按单项收益从低到高；无价格物品排在最后 |
| 提醒阈值：X | 掉落提醒价值阈值，500k–10M，步进 250k，默认 1M |

表格列：物品、翻倍、删除、净、收益。收益始终按当前范围的数量表计算（即使表格切到次数模式）：

- **收益：实际**（默认）：`(翻倍数量 × 2 - 删除数量) × 中位价`
- **收益：相对平均**：`(翻倍数量 - 删除数量) × 中位价`

底部总收益汇总**整张表所有物品**（不是只算当前可见页），有物品无价格时提示"部分物品无价格"；无价格的行显示 `—`。价格来自 SkyCofl 免费接口（物品表 + median 中位价），只读缓存，离线或失败不影响统计。

**掉落提醒**：检测到翻倍或删除时查询价格，按消息里显示的数量 × 中位价计算价值（翻倍按翻倍前数量，不乘 2），价值**大于阈值**时在屏幕显示提醒：

- 翻倍为金色、删除为红色；位置、字号与背景开关复用 Screen Alerts 的配置
- 触发多个时按顺序逐条显示（每条 3 秒，队列最多 8 条）；查不到价格的无提醒
- 顶部"掉落提醒"开关默认开启，关闭后立即清空待显示队列与当前横幅

### Profiles（配置档案）

档案只打包两类内容：**轮盘 8 个槽位**与**自定义快捷键**。其余所有设置全局共享。

| 操作 | 位置 | 说明 |
|---|---|---|
| 切换 | 档案名按钮（左侧 180px） | 绿色 ● 标记当前档案；点击其它档案即切换并保存 |
| 复制 | 行内 `复制` | 以该档案为模板新建一份（槽位与快捷键一起复制），并切换到新档案 |
| 删除 | 行内 `X` | 至少保留一个档案；删除当前档案时自动切到列表第一个 |
| 重命名 | 底部输入框 + `重命名` | 输入框默认填当前档案名，改完点重命名 |
| 新建 | `+ 复制当前` / `+ 新建空白` | 前者复制当前档案，后者生成 8 个空槽位、无快捷键的新档案 |

配置文件 `config/skyziyou.json` 中为 `activeProfile` 与 `profiles` 字段；旧的顶层 `slots` / `shortcuts` 首次加载时自动并入 `Default` 档案。

### Custom Shortcuts（自定义快捷键）

每行：✓/✕ → 按键按钮 → 要执行的指令或消息 → X。按下立即执行。两个快捷键绑到同一个键时页面上方会出现红色 ⚠ 冲突警告。

### Entity Highlights（实体高亮）

每行：✓/✕ → 生物名字（忽略大小写的包含匹配）→ 颜色按钮（点击循环 15 种原版颜色）→ X。同时匹配生物自带名字和头顶全息名字；多条规则同时命中同一生物时，**列表最上方的规则生效**。示例：

| 名字 | 颜色 | 用途 |
|---|---|---|
| `Blacksmith` | 绿色 | Hub 铁匠 NPC |
| `Lapis Zombie` | 红色 | 矿井里的青金僵尸 |
| `Ice Walker` | 青色 | 矿井冰行者 |

### Auto Party Invite（私信自动邀请）

仅当收到的私信**正文恰好等于** `!invite`（忽略大小写）时自动执行 `/p <玩家>`；`!invite please` 之类不会触发。同一玩家 60 秒内只触发一次，指令同样走 1 秒一条的全局队列。

## 从源码构建

本仓库使用 [Stonecutter](https://github.com/kikugie-studio/stonecutter) 管理多版本，同一份源码可分别构建 26.2 与 26.3 的 jar。

**JDK 要求**：运行 Gradle 需要任意 JDK 17 或更高版本；编译与游戏运行所需的 **JDK 25** 由 Gradle 工具链自动探测，本机没有时会通过 foojay 自动下载。

```powershell
git clone https://github.com/orchidsziyou/Skyziyou.git
cd Skyziyou

# Windows (PowerShell) —— 注意任务名冒号两侧不能有空格
.\gradlew.bat :26.2:build :26.3:build                # 两个版本一起构建
.\gradlew.bat :26.3:build                           # 只构建 26.3

# Linux / macOS
./gradlew :26.2:build :26.3:build
```

构建产物（使用不带 `-sources` 后缀的 jar）：

- 26.2：`versions/26.2/build/libs/Skyziyou-Fabric+mc26.2-<版本号>.jar`
- 26.3：`versions/26.3/build/libs/Skyziyou-Fabric+mc26.3-<版本号>.jar`

直接运行 `./gradlew build`（不带版本前缀）只构建当前激活的版本。

## 项目结构

```
src/main/
├── java/com/skyziyou/mixin/
│   ├── MixinMouseHandler.java                  # Mixin：锁定视角、吞掉点击、采集鼠标位移
│   ├── EntityAccessor.java                     # Mixin Invoker：setSharedFlag(6) 点亮实体发光
│   └── ClientCommonPacketListenerAccessor.java # 读取服务器品牌（Hypixel 检测）
├── kotlin/com/skyziyou/
│   ├── SkyziyouMod.kt          # 模组入口：初始化配置/渲染器/事件注册
│   ├── ConfigScreen.kt         # 分类注册表 + BaseConfigScreen 侧栏外壳基类
│   ├── SkyWidgets.kt           # 深色主题控件：SkyButton / SkyToggle / SkySlider / SkyRangeSlider
│   ├── GeneralScreen.kt        # General 综述页：版本号 / GitHub 链接 / 检查更新入口
│   ├── UpdateChecker.kt        # 只读查询 GitHub 最新 release（后台线程，不自动下载）
│   ├── WheelState.kt           # 轮盘核心状态机：打开/选中/关闭/执行
│   ├── Keys.kt                 # 键码常量与按键轮询（26.3 移除 LWJGL 后集中在这里）
│   ├── WheelRenderer.kt        # HUD 渲染：扫描线圆盘 + 文字标签
│   ├── SkyziyouConfig.kt       # JSON 配置读写（原子写入、旧配置自动迁移）
│   ├── WheelConfigScreen.kt    # Command Wheel 子页面
│   ├── Shortcuts.kt / ShortcutsScreen.kt       # 自定义按键快捷键
│   ├── ProfilesScreen.kt                         # 配置档案页面
│   └── features/
│       ├── ActionQueue.kt      # 全局命令/聊天限速队列（1 秒一条，断线清空）
│       ├── chat/               # 聊天频道识别 + 自定义聊天规则
│       │   ├── ChatChannel.kt / ChatClassifier.kt
│       │   └── ChatRulesFeature.kt / ChatRulesScreen.kt / ChatRulesToggle.kt
│       ├── sound/              # 聊天匹配后播放音效（内置 + 自定义 .ogg/.mp3）
│       │   ├── SoundLibrary.kt / ChatSounds.kt / CustomSoundPlayer.kt
│       │   └── AudioDecoders.kt / CustomSoundStore.kt / ChatSoundsScreen.kt
│       ├── command/            # 自定义命令别名（手输命令改写）
│       │   └── CommandAliases.kt / CommandAliasesScreen.kt
│       ├── alert/              # 聊天关键词触发的横幅提醒及位置/外观调整
│       │   └── ScreenAlerts.kt / ScreenAlertsScreen.kt / ScreenAlertAdjustScreen.kt
│       ├── mineshaft/          # 矿井尸体 Tab 播报 + 尸体发光高亮
│       │   └── MineshaftCorpseReporter.kt / CorpseHighlights.kt / MineshaftCorpseScreen.kt
│       ├── slayer/             # Slayer Boss 血量、目标指示器、Blaze 附魔、外观调整
│       │   └── SlayerHealthDisplay.kt / SlayerTargetPointer.kt / SlayerHealthScreen.kt
│       │       SlayerHealthAdjustScreen.kt / SlayerColors.kt / NameTags.kt / WorldText.kt
│       ├── inventory/          # SkyBlock Loadouts 菜单自动关闭
│       │   └── LoadoutAutoClose.kt / LoadoutScreen.kt
│       ├── archfiend/          # 赌狗头掉落统计、价格缓存、收益分析与价值提醒
│       │   └── ArchfiendHelmetTracker.kt / ArchfiendPrices.kt / ArchfiendAlerts.kt
│       │       ArchfiendHelmetScreen.kt
│       ├── party/
│       │   ├── AutoInviteFeature.kt        # 私信 !invite 自动邀请
│       │   └── AutoInviteConfigScreen.kt   # 该功能的设置子页面
│       └── highlight/                      # 实体发光高亮（名字+全息融合匹配）
│           └── EntityHighlights.kt / EntityHighlightsScreen.kt
└── resources/
    └── skyziyou.mixins.json    # Mixin 配置（fabric.mod.json 按版本放在 versions/ 下）

versions/26.2/src/main/resources/fabric.mod.json   # 26.2 模组元数据（依赖 ~26.2）
versions/26.3/src/main/resources/fabric.mod.json   # 26.3 模组元数据（依赖 ~26.3）
settings.gradle.kts / stonecutter.gradle.kts       # Stonecutter 多版本构建配置
```

## 致谢

- 界面风格与部分功能设计参考了 [SkyHanni](https://github.com/SkyHanniStudios/SkyHanni)（LGPL-2.1）。本项目**未包含其任何源代码**，相关功能均为独立实现；共用内容仅为游戏事实（Boss / 怪物名称、聊天频道前缀、头顶全息格式），不涉及版权。
- 物品价格数据来自 [SkyCofl](https://sky.coflnet.com/) 的免费公开 API（只读查询，本地缓存）。
- 第三方组件的许可证与来源见 [THIRD-PARTY.md](THIRD-PARTY.md)。

## 许可证

[MIT](LICENSE)

自定义音效的 MP3 解码使用 [JLayer](http://www.javazoom.net/javalayer/javalayer.html)（JavaZOOM，LGPL-2.1），以**未修改的原始 jar** 通过 Jar-in-Jar 方式随附，你可以自行替换该库；OGG 解码使用 Minecraft 自带的 JOrbis。
