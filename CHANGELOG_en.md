# Changelog

## [1.1.3] - 2026-12-06

### Fixed

- Corrected the FTB Quests, FTB Library, and FTB Teams dependency declarations for Minecraft 1.21.1 Fabric. The original minimum versions are retained, with no upper limits. This patch ships only a Fabric build.

## [1.1.2] - 2026-08-10

### Added

- Added NeoForge / Fabric 1.21.1 support
- Made mixins loader-agnostic: removed all explicit `remap = false`

### Fixed

- Adapted to 1.21.1 upstream API changes

### Known issues

- The mod's features only work on dedicated servers; they are completely non-functional on LAN worlds (integrated server) (fix pending)
- FTB Quests 2101.1.30 upstream bug: a one-off NPE can be thrown client-side right when connecting to a server (`ClientQuestFile.INSTANCE` not yet initialized; upstream `syncTeamData` lacks a null check; more likely on Fabric, no functional impact)

## [1.1.1] - 2026-08-09

### Fixed

- Fixed the mod version showing as 0.0NONE in the mod list when using the production jar (added `Implementation-Version` to the jar manifest so the `${file.jarVersion}` placeholder in `mods.toml` is resolved correctly)
- Fixed the sync button tooltip still showing after the button icon is hidden once the task is completed (tooltip now hides under the same conditions as the button)

## [1.1.0] - 2026-08-08

### Added

- Added a sync button to the task details panel for syncing the completion state of an individual task; its icon indicates whether any teammate has completed the task
- Added a "Sync All Tasks" button to the task book sidebar for syncing all incomplete tasks at once (using server-side iterative topological processing so no tasks in a dependency chain are missed)
- Added the `/soloquests migrate` and `/soloquests status` administration commands
- Added the `teamSyncEnabled` server configuration option under `world/serverconfig/`, which also controls whether client-side sync buttons are shown

### Fixed

- Fixed task progress becoming permanently stuck at 100% when syncing a task whose dependencies were incomplete (dependencies are now validated before syncing, and previously affected tasks can recover)
- Fixed "Sync All Tasks" completing only some tasks when prerequisite tasks were created late by switching to server-side iterative topological synchronization
- Fixed language resources not loading by adding `pack.mcmeta`; tooltips now use localization (`en_us` and `zh_cn`)
- Fixed team creation producing unused empty party files by skipping `PartyTeam` in `teamCreated`
- Fixed client synchronization caches persisting between servers by clearing them when disconnecting
- Fixed mixins not being registered correctly in production environments

### Changed

- Explicitly set `remap = false` on all mixins because every injection targets FTB Quests classes and does not require obfuscation mappings
- Changed task completion updates from full recalculation packets to small incremental packets
- Improved migration robustness with on-demand backups, per-file exception isolation, and standardized logging
- Replaced `@Overwrite` with `Inject` where applicable, standardized network registration, centralized version management, and extracted merge rules into a separate class

## [1.0.0] - 2026-08-07

### Added

- Added the core feature: FTB Quests task progress is stored independently for each player instead of per team
- Added automatic migration of legacy party progress to individual player data
