# Aetherium 3D Equipment

Client-side Fabric mod for AETHERIUM (Minecraft 1.21.4, Java 21).

## Goals
- Custom 3D worn armor geometry for AETHERIUM armor sets.
- Custom 3D held-item renderers for weapons, shields, fans, talismans and accessories.
- Preserve vanilla item IDs and server-side Paper compatibility; the mod is optional on the client.
- Load equipment definitions and geometry assets from resource-pack-compatible namespaces.

## Current status
Project bootstrap only. No wearable armor renderer or weapon renderer is declared complete until implemented and verified in-game.

## Build
Requires JDK 21 and Gradle 8.12+.

```bash
gradle build
```

The distributable JAR is generated in `build/libs/`.
