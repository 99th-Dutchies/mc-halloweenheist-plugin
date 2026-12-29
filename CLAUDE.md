# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

Spigot plugin (Minecraft **1.16.5**, `api-version: 1.16`) for a Brooklyn Nine-Nine "Halloween Heist" minigame: a Heist Object spawns in a chest somewhere in the world; whoever holds it at `gameEnd` (real-world time) wins. See README.md for gameplay and all config options.

## Commands

- Build: `./gradlew build` → jar in `build/libs/` (Gradle 7.1 wrapper; `gradlew` isn't executable in git, so use `sh ./gradlew` if needed)
- Tests: `./gradlew test` (JUnit 5, `src/test/java`). Single test: `./gradlew test --tests '*TimeHelperTest'`. Tests only cover pure logic; spigot-api is on the test classpath, but there's no server mock.
- No local server setup in the repo; test by dropping the jar into a Spigot 1.16.5 server's `plugins/`.

## Releasing

Version lives in **two places** and must be bumped together: `build.gradle` (`version`) and `src/main/resources/plugin.yml` (`version`).

## Architecture

- **`HalloweenHeistPlugin`** is the hub: loads config, picks the season, creates managers, registers listeners/commands, and starts repeating scheduler tasks (scoreboard update every tick; highlight players in the last hour; world border shrink in the last 5 hours; `WinnerAnnouncer`; `RealTimeCycle`). It also handles team chat (`!` prefix) and friendly-fire cancellation. Other classes get state via public fields on the plugin (`config`, `heistState`, `heistObjectLocation`, `season`, `mainWorld`, `teamManager`).
- **Seasons** (`season/`): `ASeason` subclasses (`Season1`–`Season4`) define the Heist Object (material, name, spawn container) and `spawnHeistObject()`. Selected via `season` in config in `HalloweenHeistPlugin.setSeason()`. Adding a season = new subclass + switch case + (optionally) a resource pack under `resource-packs/season-N/`.
- **Heist Object identity**: an item is the Heist Object only if its material matches the season and its PersistentDataContainer has `isHeistObject = 1` (`ASeason.isHeistObject`). Always use that check, never material alone.
- **Tracking & persistence**: `HeistObjectTrackingListener` follows the object across pickups/drops/inventory moves and updates `HeistObjectLocation` (container type = `HeistObjectContainer`: `PLAYER`, `STORAGE_BLOCK`, `STORAGE_ENTITY`, `DROPPED`). Every update is written immediately to `heistState.yml` via `HeistState.set()` so state survives restarts. `HeistObjectSavingListener` keeps the object from being destroyed/lost (respawning it if needed).
- **Season hooks** (`ASeason`): `createHeistItem`, `spawnInContainer`, `getStartLocation` (optional `startLocation` in config), `sendTeamWinnerMessage`/`getWinnerTitle`, `isProtectedItem` (items guarded by `HeistObjectSavingListener`; defaults to the Heist Object), `start()` (own timers), `handleLocationCommand` (take over `/location`) and `formatWinnerText`. A season that implements `Listener` is registered automatically.
- **Winner**: `WinnerAnnouncer` asks `season.determineWinner(lastHolder)` (Season 7 requires all gems; null = no winner).
- **Handcuffs**: `util/HandcuffManager` (generic, config `handcuffs.*`) pulls partners in 2-player teams back together.
- **Commands** (`command/`): extend `ACommand` (holds the plugin ref); register in `plugin.yml` **and** in `onEnable()`.
- **Time**: all game timing uses real-world time in the configured `timezone` (`getLocalNow()`, `getGameStart()`, `getGameEnd()`).
- **Scoreboard**: `de.beproud.scoreboard` is a vendored third-party sidebar library; plugin-specific content is in `scoreboard/`.
- **Teams**: `TeamManager` loads from `teams.yml`, only when `teams.enabled` is true; teams are managed via console `/team`. Members are stored by UUID (offline members are kept); `Team.getPlayers()` returns only online players.

## Gotchas

- Config key is `allowEnderchest` (README says `allowEnderChest`).
- Heist Object holder is stored as a UUID (`HeistObjectLocation.getLastPlayer()` / `getLastPlayerOffline()`), never as a `Player` reference, so it survives restarts.
- Debug output uses `System.out.println` throughout; follow existing style unless refactoring logging.
