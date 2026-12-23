# Color Clutch

A server-authoritative Fabric challenge mod for Minecraft Java Edition **26.3**.

## Features

- Automatic rounds with configurable interval and countdown.
- `/colorclutch start`, `/colorclutch stop`, `/colorclutch force <color>`, and `/colorclutch reload`.
- Configurable color names, RGB values, and accepted block IDs.
- Removes non-matching blocks in a square around each player, from minimum to maximum build height. Bedrock is not exempt.
- Records removed block states and block-entity data for rollback.
- Countdown action-bar messages, warning sounds, color dust particles, and round/restore sounds.
- Server-side logic for singleplayer, LAN hosts, and dedicated servers.

## Requirements

- Minecraft Java Edition 26.3
- Fabric Loader 0.20.1 or newer
- Fabric API 0.170.0+26.3
- Java 25

## Build

Use Java 25 and Gradle 9.2.1 or newer:

    gradle build

The distributable mod is generated in build/libs/. The sources JAR is not the file to install. GitHub Actions is configured to build on pushes and pull requests and upload the JAR as a workflow artifact. If no run appears automatically, open the Actions tab and use the Build Color Clutch workflow's Run workflow control.

## Install

1. Install Fabric Loader for Minecraft 26.3.
2. Put the Color Clutch JAR and Fabric API JAR in the mods folder.
3. Start a world or server.
4. Run /colorclutch reload once. The mod creates config/colorclutch.json in the server directory.

For multiplayer, install Fabric Loader, Fabric API, and this mod on the server. The challenge state, BossBar, action-bar messages, sounds, and particles are sent through vanilla server features; clients do not need the mod installed.

## Commands

All commands require permission level 2 (operator):

- /colorclutch start — starts the automatic cycle.
- /colorclutch stop — stops the cycle and restores removed blocks immediately.
- /colorclutch force <color> — starts a countdown for a chosen configured color.
- /colorclutch reload — reloads config/colorclutch.json.

Color identifiers are single words in commands, such as Verde, Azul, or Roxo.

## Configuration

The mod creates config/colorclutch.json on the first reload. The example is src/main/resources/colorclutch.example.json.

- intervalSeconds: delay between rounds after map restoration.
- countdownSeconds: time players have to find the selected color.
- restoreDelaySeconds: how long the map remains cleared.
- radius: horizontal half-width around each player. A value of 20 means a 41×41 area.
- particles: enables or disables colored dust particles.
- rouletteSound, alertSound, clearSound, restoreSound: sound-event registry IDs. Use an empty string to disable an individual effect.
- colors: custom color names, RGB components from 0.0 to 1.0, and accepted registry IDs.

The loader accepts lenient JSON with // comments, so you can annotate the live config. Keep commas and braces valid; malformed configuration falls back to defaults.

## Safety and performance notes

- Back up important worlds before testing terrain modifications.
- The scan covers the full build height in the configured square around every player. Large radii and many players can cause significant server load.
- Use a dedicated arena with a known boundary. The configured area is centered on each player, not a fixed arena.
- Rollback snapshots are held in memory. A server crash or forced process termination during the cleared phase can prevent rollback. Do not use this first version on valuable worlds.
- Blocks are restored with block-entity data where available. Mods with custom block entities should be tested individually.
- This is an initial implementation; test in a disposable world before hosting an event.

## License

MIT.
