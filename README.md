# OreHunter

A Fabric client-side Minecraft mod for Java Edition 1.21.4.

## Current status

The first milestone adds an in-game ore scanner for nearby, already-loaded blocks. It reports the nearest iron and diamond ore coordinates. It does not use x-ray rendering, access unloaded chunks, or bypass server rules.

## Build

- Minecraft: 1.21.4
- Java: 21
- Loader: Fabric

Run `./gradlew build` (Windows: `gradlew.bat build`). The built mod jar will be in `build/libs/`.

## Commands

- `/orehunter scan` — scan nearby loaded blocks for iron and diamond ore.
- `/orehunter stop` — stop a scan.

Use automation only in single-player or on servers where the server rules explicitly allow it.
