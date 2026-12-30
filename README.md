# PlayerCull

A client-side Fabric mod for Minecraft 1.21.4 that skips rendering distant player entities to reduce client rendering workload in crowded multiplayer areas.

## Features
- Adjustable player render distance: 8–512 whole blocks (64 by default), measured from the active render camera. This behaves consistently in first- and third-person view.
- In-game settings screen, opened with **F7** by default.
- Quick enable/disable toggle with **F8** by default.
- Both keybinds can be changed in Minecraft's Controls menu.
- Client-side only: no changes to server tracking, networking, hitboxes, or world state.
- Russian and English translations.

## Requirements
- Minecraft 1.21.4
- Fabric Loader 0.16.10 or newer
- Fabric API 0.119.4+1.21.4
- Java 21
- Gradle 8.12 or newer compatible with Fabric Loom 1.9.2

## Build
From the project directory, run:

```bash
gradle build
```

The distributable mod JAR will be in `build/libs/`.

## Configuration
The configuration file is created at `config/playercull.json`. It stores whether culling is enabled and the maximum render distance.

## Important
PlayerCull only skips client rendering for remote players beyond the configured distance. It does not remove entities, disable server synchronization, or alter server-side visibility. Other client mods may still render their own player indicators or nametags independently.


Build validation is performed by the `Build PlayerCull` GitHub Actions workflow on pushes to this branch.
