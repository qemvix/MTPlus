# Forge 1.8.9 integration

This isolated legacy build targets Minecraft 1.8.9 with Forge `11.15.1.2318`, stable_22 MCP mappings, ForgeGradle 2.1, Gradle 2.14.1, and Java 8. It includes the shared Java 8 gesture core and handles left-drag merge, right-drag one-item placement, and Shift-left drag quick-move using the normal Forge container click path. Configuration is written to `config/mtplus.cfg`.

Build from this directory with a Java 8 JDK:

```sh
./gradlew clean build
```

The distributable is `build/libs/mtplus-forge-mc1.8.9-1.0.0.jar`. ForgeGradle 2.1 emits compatibility warnings on current repositories; a successful compile/package does not replace in-game testing. Verify in a Forge 1.8.9 client with player inventory and chest screens, including Shift-drag and result slots.
