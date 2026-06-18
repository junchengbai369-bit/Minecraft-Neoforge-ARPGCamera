# ARPG Camera

ARPG Camera Core for Minecraft 1.21.1 NeoForge.

This first version focuses on client-side camera, projection, input mode foundations,
mouse-to-world queries, config, and debug overlay. It intentionally does not include
skills, combat, animation, YACL, Cloth Config, or Player Animator integration.

## Client API

The API is client-only:

```java
ArpgCameraApi.getCameraSnapshot();
ArpgCameraApi.getMouseRay();
ArpgCameraApi.getMouseGroundHit();
ArpgCameraApi.getMouseBlockHit();
```

All world-dependent methods return `Optional.empty()` when the client has no level,
player, active ARPG camera snapshot, or valid hit.

## Known limits

- Orthographic projection replaces a core `GameRenderer` matrix and may conflict with shaders or rendering mods.
- FULL_ARPG movement is a client-side prototype and is not a server-authoritative movement system.
- Mouse ground hit uses the local player's current Y level as the ground plane.

## Build notes

- Minecraft: 1.21.1
- Loader: NeoForge 21.1.x
- Java: 21
- The project expects Gradle or a Gradle wrapper. This checkout currently does not include `gradlew.bat`.
