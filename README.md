# FTB Solo Quests

让 FTB Quests 的任务进度按玩家独立存储，并提供队伍内同步能力。

## 功能

- 任务进度按玩家独立（不再是队伍共享，各成员进度互不影响）
- 任务详情面板同步按钮：把队伍中某成员已完成的任务进度同步到本人
- 任务书右侧栏“同步所有任务”按钮：一次同步全部未完成任务
- /soloquests 管理命令：migrate（手动迁移旧存档队伍数据）、status（查看迁移状态）
- teamSyncEnabled 服务端配置：总开关，同时控制客户端按钮显示
- 界面文本支持中英文

## 兼容性

- Minecraft 1.20.1 / Forge 47.3.0
- 依赖：FTB Quests、FTB Teams、FTB Library、Architectury API

## 安装

将 ftb-solo-quests-1.1.0.jar 放入 mods 目录，与上述依赖一起使用。

## 配置

- 配置文件：world/serverconfig/ftb_solo_quests-server.toml
- teamSyncEnabled（默认 true）：设为false后玩家不可同步队伍任务进度。

## 命令

- /soloquests migrate：手动执行旧存档迁移（权限等级 2）
- /soloquests status：查看存档迁移状态

## 旧存档迁移

从 1.0.0 升级时，会自动将旧版按队伍存储的任务进度迁移到各玩家个人档（迁移前自动备份）。

## 构建

- JDK 17
- .\\gradlew.bat build
- 产物：build/libs/ftb-solo-quests-<version>.jar

## 许可证

MIT License

