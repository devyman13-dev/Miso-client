# Spear Lunge

A client-side Fabric mod for **Minecraft Java 1.21.11** that does the spear lunge swap with one key.
It works in **singleplayer only** and turns off if the world is opened to LAN.

## Features

| Category | Options |
|---|---|
| Combat | Spear Lunge, repeat while held, require Lunge, hunger check, timing, slots |
| Movement | Auto Sprint |
| Render | Menu colour |
| Settings | Lunge key, menu key |

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) for 1.21.11.
2. Get the jar from this repo's **Releases** page, or from the latest run under **Actions**
   (download `spearlunge-jar` and unzip it).
3. Put the jar in `.minecraft/mods`. Fabric API is not needed.

## Controls

- **Right Shift**: open or close the menu
- **V**: lunge

Settings are saved to `.minecraft/config/spearlunge.json`.

## Build

- **GitHub:** every push to `main` builds the jar. Pushing a tag such as `v1.0.0` also creates a release.
- **Windows:** install JDK 21 and run `build.bat`.

The jar is written to `build/libs/`.
