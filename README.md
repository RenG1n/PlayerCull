# PlayerCull

A client-side Fabric mod that limits the rendering of remote players to reduce client-side rendering workload in crowded multiplayer areas.

## Features

- Adjustable global player render distance (8–512 blocks).
- Global limit for the number of rendered remote players (1–200).
- Optional distance presets with an independent player limit for each distance.
- Preset management: add, remove, and switch between presets.
- Friend whitelist: whitelisted players are exempt from the regular player-count limit; an optional distance cap is stored per entry.
- F7 opens the settings screen by default.
- F8 toggles culling by default.
- GitHub shortcut in the settings screen.
- Russian and English translations.
- Mod icon and Mod Menu metadata.
- Settings are stored in `config/playercull.json`.

## Compatibility

This repository provides separate branches:

| Branch | Minecraft version |
| --- | --- |
| `main` | 1.21.11 |
| `minecraft-1.21.4` | 1.21.4 |

Both versions require Java 21, Fabric Loader, and the matching Fabric API.

## Build

Run the following command from the project directory:

```bash
gradle build
```

The distributable JAR files are generated in `build/libs/`.

## How culling works

PlayerCull is client-side only. It does not change server tracking, networking, hitboxes, entity existence, or world state. It only decides whether remote player entities should be rendered by the local client. Whitelisted players are handled separately from the normal visibility limits.

## License

This project is licensed under the GNU General Public License v3.0 only. See [LICENSE](LICENSE).
