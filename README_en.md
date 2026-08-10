# FTB Solo Quests

Stores FTB Quests task progress per player instead of per team, and provides in-team synchronization.

## Features

- Task progress is stored per player (no longer shared across the team; members do not affect each other's progress)
- Sync button on the task details panel: sync a task completed by another team member to yourself
- "Sync All Tasks" button on the task book sidebar: sync all incomplete tasks at once
- `/soloquests` admin commands: migrate (manually migrate legacy team data) and status (view migration status)
- `teamSyncEnabled` config: master switch that also controls whether client-side sync buttons are shown

## Compatibility

- Minecraft 1.21.1
- NeoForge 21.1.213
- Fabric 0.15.11 + Fabric API 0.102.1
- Dependencies: FTB Quests, FTB Teams, FTB Library, Architectury API

## Configuration

- NeoForge: `world/serverconfig/ftb_solo_quests-server.toml`
- Fabric: `config/ftb-solo-quests.toml` (auto-generated on first launch)
- `teamSyncEnabled` (default true): set to false to disable syncing team task progress

## Commands

- `/soloquests migrate`: manually migrate legacy data (permission level 2)
- `/soloquests status`: view migration status

## Legacy Migration

Legacy team-stored task progress is automatically migrated to per-player data (backed up before migration).

## Development Build

- JDK 21 (adjust `org.gradle.java.home` in `gradle.properties` for your machine)
- Build all modules: `.\gradlew.bat build`
- Artifacts:
  - `neoforge/build/libs/ftb-solo-quests-neoforge-<version>.jar`
  - `fabric/build/libs/ftb-solo-quests-fabric-<version>.jar`

## Development Testing

- Server: `.\gradlew.bat :neoforge:runServer` / `:fabric:runServer`
- Client: `.\gradlew.bat :neoforge:runClient` / `:fabric:runClient`

## Known Issues

- FTB Quests 2101.1.30 upstream bug: a one-off NPE can be thrown client-side right when connecting to a server (no functional impact, see CHANGELOG)

## License

MIT License
