# Changelog

## [1.1.3] - 2026-12-06

### 修复

- 修正 Minecraft 1.21.1 Fabric 版的 FTB Quests、FTB Library 和 FTB Teams 依赖声明。保留原最低版本要求，不设上限。此补丁仅发布 Fabric 构建。

## [1.1.2] - 2026-08-10

### 新增

- 新增 Neoforge / Fabric 1.21.1 支持
- mixin 公共化：移除全部显式 remap=false

### 修复

- 适配 1.21.1 上游 API 变更

### 已知问题

- mod 功能仅在专用服务器上生效；局域网联机（内置服务器 / LAN）下完全无效（待修复）
- FTB Quests 2101.1.30 官方 bug：客户端连接服务器瞬间偶发一次性 NPE（ClientQuestFile.INSTANCE 未初始化，官方 syncTeamData 无空值保护；Fabric 时序更易触发，无功能影响）

## [1.1.1] - 2026-08-09

### 修复

- 正式 jar 在 mod 列表中版本显示为 0.0NONE（jar manifest 补 Implementation-Version，mods.toml 的 ${file.jarVersion} 占位符正确替换）
- 任务完成后同步按钮图标隐藏，但鼠标悬浮提示仍显示（tooltip 与按钮同条件隐藏）

## [1.1.0] - 2026-08-08

### 新增

- 任务详情面板同步按钮：同步单任务完成状态，图标反映队伍中是否有人已完成
- 任务书右侧栏同步所有任务按钮：一次同步全部未完成任务（服务端迭代拓扑，任务链不漏同步）
- /soloquests [migrate / status] 管理命令
- teamSyncEnabled 服务端配置（world/serverconfig/），同时控制客户端按钮显示

### 修复

- 依赖任务未完成时同步导致任务进度 100% 永久卡死（同步前校验依赖，已损坏任务可恢复）
- 前置任务晚创建导致“同步所有”只完成部分任务（改为服务端迭代拓扑同步）
- lang 资源不加载（补 pack.mcmeta），tooltip 改为 i18n（en_us / zh_cn）
- 建队产生无用的 party 空档文件（teamCreated 跳过 PartyTeam）
- 客户端同步缓存跨服残留（退出服务器时清空）
- 生产环境 mixin 未正确注册

### 修改

- mixin 全部显式 remap = false（全部注入 ftbquests 类，无需混淆映射）
- 任务完成推送改为增量小包（原全量重算）
- 迁移模块健壮性：按需备份、逐文件异常隔离、日志规范化
- `@Overwrite` 收敛为 Inject、网络注册正规化、版本号集中管理、合并规则抽取为独立类

## [1.0.0] - 2026-08-07

### 新增

- 核心功能：FTB Quests 任务进度按玩家独立存储（原按队伍）
- 旧版 party 存档自动迁移到玩家个人档

