# PlayerCull

A client-side Fabric mod for Minecraft 1.21.11 that skips rendering distant player entities to reduce client rendering workload in crowded multiplayer areas.

## Features
- Configurable player render distance (in blocks).
- Client-side only: does not affect server tracking, networking, hitboxes, or world state.
- Toggle the culling feature with a configurable keybind.
- Settings are stored in the config file.

## Requirements
- Minecraft 1.21.11
- Fabric Loader
- Java 21

## Build
Run:

```bash
./gradlew build
```

The mod JAR will be in `build/libs/`.

## Configuration
The configuration file is created at `config/playercull.json`. The default render distance is 64 blocks.

## Important
PlayerCull only skips client rendering for players beyond the configured distance. It does not hide player entities from the server and does not change server-side visibility or synchronization.
