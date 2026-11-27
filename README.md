# MT+

MT+ is an independent rewrite of MouseTweaks-style inventory mouse controls. The release includes Fabric builds for Minecraft 26.3, 26.2, 26.1.2, 26.1.1, 26.1, 1.21.11, and 1.21.10, plus a Forge build for 1.8.9. Development-client startup has been verified for 26.3, 26.2, 1.21.11, and 1.21.10; the 1.8.9 Forge client was also launched successfully. Interactive gesture testing is user-reported for 1.8.9; full inventory behavior testing remains pending for the other targets.

## Fabric 26.x features

- Left-button drag of an item picked up from a slot: merge into compatible non-empty stacks, or hold Shift to vanilla quick-move matching stacks.
- Right-button drag while holding an item: place one item in each eligible slot.
- Uses vanilla container-screen click handling so Minecraft and the server remain authoritative for container mutation.
- Startup-loaded JSON config in `config/mtplus.json` (all options default to `true`).

The current integration only hooks `AbstractContainerScreen`-based screens. It skips crafting result slots for drag operations. It does not yet implement scrolling quick-transfer, an in-game config screen, or interactive game tests.

## Current target matrix

The requested targets are Minecraft Java `26.3`, `26.2`, `26.1.2`, `26.1.1`, `26.1`, `1.21.11`, and `1.21.10`, plus Forge `1.8.9`. Plain `1.21.0` and the other 1.21.x releases are out of scope. All targets now have isolated loader modules.

Fabric loader modules compile for all five 26.x targets and both 1.21.11 and 1.21.10 targets. Forge 1.8.9 builds independently under Java 8 with its legacy ForgeGradle 2.1 toolchain. Each JAR is version-specific; install only the matching artifact for your Minecraft version.

## Supported build targets

| Minecraft | Loader | Loader/API baseline | Build task / module |
|---|---|---|---|
| 26.3 | Fabric | Loader 0.20.1, API 0.167.0+26.3 | `:fabric:build` |
| 26.2 | Fabric | Loader 0.19.3, API 0.161.0+26.2 | `:fabric26_2:build` |
| 26.1 | Fabric | Loader 0.18.4, API 0.145.1+26.1 | `:fabric26_1:build` |
| 26.1.1 | Fabric | Loader 0.18.4, API 0.145.4+26.1.1 | `:fabric26_1_1:build` |
| 26.1.2 | Fabric | Loader 0.18.4, API 0.155.3+26.1.2 | `:fabric26_1_2:build` |
| 1.21.11 | Fabric | Loader 0.18.4, API 0.141.6+1.21.11 | `fabric1211/` |
| 1.21.10 | Fabric | Loader 0.18.4, API 0.138.4+1.21.10 | `fabric1210/` |
| 1.8.9 | Forge | Forge 11.15.1.2318 | `legacy/` (Java 8) |

The 26.x modules use Java 25 and the Gradle 9.6 wrapper. The 26.3 and 26.2 modules passed development-client startup; 26.1 and patch builds are compile/package verified (patch builds received light checks only). The 1.21.11 and 1.21.10 development clients loaded MT+. Forge 1.8.9 compiles/packages with Java 8, and the Forge development client loaded MT+.

## Install

Install only the JAR matching your Minecraft version. For Fabric, install Fabric Loader and the matching Fabric API in that game instance, then copy the version-specific JAR from the GitHub release into its `mods` folder. For Forge 1.8.9, use Forge 11.15.1.2318 and the matching Forge JAR. Do not install more than one MT+ version JAR in the same instance.

The root Gradle wrapper verifies the shared core and builds all seven Fabric targets:

```sh
./gradlew clean check build
```

Forge 1.8.9 has a separate legacy toolchain and must be built from `legacy/` with a Java 8 JDK:

```sh
cd legacy
./gradlew clean build
```

Artifacts are under each module's `build/libs/` directory.

## Configuration

The file is created in the game config directory at first client startup:

```json
{
  "leftDrag": true,
  "rightDrag": true,
  "shiftDrag": true
}
```

- `leftDrag`: enable left-drag actions after picking up a stack from a slot.
- `rightDrag`: enable right-drag one-item placement while holding a stack.
- `shiftDrag`: enable Shift-left-drag quick-move actions.

For Fabric versions, changes are loaded at startup; restart the client after editing. Forge 1.8.9 uses `config/mtplus.cfg` with equivalent left-drag, right-drag, and Shift-drag options. No in-game settings screen is provided.

## Build and tests

```sh
./gradlew clean check build
```

This verifies the shared core regression suite and compiles/packages all five 26.x Fabric modules. The separate 1.21.x and legacy Forge builds live in `fabric121*` and `legacy/` respectively.

## Performance notes

The common gesture logic uses fixed primitive state and avoids per-frame list creation or reflection. Fabric screen state is associated with each open screen, repeated movement within the current slot is ignored, and the mouse hit-test only runs while an input gesture is active. Slot safety checks are performed at event time rather than cached across inventory changes. No game profiling has been performed yet.

## Known limitations

- All seven Fabric modules compile. Development-client startup was verified for 26.3, 26.2, 1.21.11, and 1.21.10; the other 26.x artifacts were compile/package checked (the 26.1.1/26.1.2 builds received light checks). Forge 1.8.9 compiles/packages and loaded in the Forge development client.
- Wheel quick-transfer and in-game configuration UI are not present.
- Fabric input integration is designed for vanilla container-screen subclasses. Nonstandard custom screens are left alone.
- Forge 1.8.9 was tested by the user in-game; gesture correctness for the other Minecraft versions has not been manually validated. Compile success does not prove live interaction behavior.

## Credits and license

MT+ is a fresh implementation inspired by the user-facing inventory behavior of the original [Mouse Tweaks](https://github.com/YaLTeR/MouseTweaks) project by Ivan Molodetskikh and contributors. The inspected original source is BSD 3-Clause licensed. Required attribution and terms are retained in [`LICENSE`](LICENSE); original source files and assets are not copied into this project.
