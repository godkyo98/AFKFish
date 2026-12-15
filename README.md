# AFKFish

AFKFish is a universal client-side mod (single JAR for **Fabric** and **NeoForge**) that automatically reels in and recasts your fishing rod when a fish bites.

## Features

- Automatic reel and recast loop
- MultiRod hotbar cycling
- Rod break protection
- Persistent mode to keep fishing active
- Multiplayer sound detection
- ClearLag chat pattern support
- Native vanilla config screen with keybind (`V`), Fabric Mod Menu integration, and NeoForge built-in Config button

## Compatibility

- Minecraft `26.4` (`>= 26.3`)
- Java `25`
- Fabric Loader `>= 0.19.5` + Fabric API
- NeoForge `>= 26.4`

## Installation

1. Install **Fabric Loader** (+ Fabric API) or **NeoForge** for Minecraft `26.4`.
2. (Optional on Fabric) Install Mod Menu if you want settings integration from the mod list.
3. Put the universal `AFKFish` jar into your `mods` folder.

## Controls

- Press `V` in-game to open the AFKFish settings screen (or open it from NeoForge Mods -> Config / Fabric Mod Menu).

## Building

```bash
./gradlew build
```

The unified universal jar is generated in `build/libs/` (`AFKFish-<version>.jar`).

For loader-specific client testing:

```bash
./gradlew :fabric:runClient
./gradlew :neoforge:runClient
```
