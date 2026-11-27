# Fabric Minecraft 26.3

This module targets Minecraft 26.3 using Fabric Loader 0.20.1, Fabric API 0.167.0+26.3, Loom 1.17.21, Java 25, and the included Gradle 9.6 wrapper.

Build with `./gradlew :fabric:build`. The mod jar is written under `fabric/build/libs/`.

The adapter registers per-screen Fabric mouse handlers for `AbstractContainerScreen`. It routes slot hit-tests and click actions through the vanilla screen/menu path. The client config is `config/mtplus.json`, generated on first load; the supported switches are left drag, right drag, and shift drag. The 26.3 development client has launched successfully, but inventory gesture behavior still needs in-game testing. See the root README for current limitations.
