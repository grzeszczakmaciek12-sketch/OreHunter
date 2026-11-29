# OreHunter

A client-side **Fabric** mod for Minecraft Java Edition **1.21.4**.

## Features
- Press **O** to open the OreHunter interface.
- Dark custom GUI with a mint accent, scan button, status and result list.
- Finds nearby iron ore and diamond ore (including deepslate variants) in already-loaded chunks.
- Shows coordinates for the nearest results.

## Build
- Java 21
- Minecraft 1.21.4
- Fabric Loader and Fabric API

Run `./gradlew build` (Windows: `gradlew.bat build`). The mod JAR is created in `build/libs/`.

## Notes
The scanner reads blocks already loaded by the client. It does not reveal hidden/unloaded chunks or bypass server protections. Use mods and automation only where the server rules permit them.
