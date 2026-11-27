# MT+ 1.0.0

MT+ 1.0.0 is the first release of this clean-room MouseTweaks-style inventory controls rewrite. It provides one version-specific mod JAR for every target in the requested matrix. Install only the JAR for your Minecraft version; do not put multiple MT+ variants in the same `mods` folder.

## Downloads and compatibility

| Minecraft | Loader | Artifact |
|---|---|---|
| 26.3 | Fabric | `mtplus-fabric-mc26.3-1.0.0.jar` |
| 26.2 | Fabric | `mtplus-fabric-mc26.2-1.0.0.jar` |
| 26.1.2 | Fabric | `mtplus-fabric-mc26.1.2-1.0.0.jar` |
| 26.1.1 | Fabric | `mtplus-fabric-mc26.1.1-1.0.0.jar` |
| 26.1 | Fabric | `mtplus-fabric-mc26.1-1.0.0.jar` |
| 1.21.11 | Fabric | `mtplus-fabric-mc1.21.11-1.0.0.jar` |
| 1.21.10 | Fabric | `mtplus-fabric-mc1.21.10-1.0.0.jar` |
| 1.8.9 | Forge 11.15.1.2318 | `mtplus-forge-mc1.8.9-1.0.0.jar` |

The Fabric artifacts require Fabric Loader and the matching Fabric API for that Minecraft version. The Forge artifact requires Forge 11.15.1.2318. There are no builds here for plain 1.21.0 or other 1.21.x releases.

## Features

- **Left-drag merge:** pick up a stack from an inventory slot, then drag across compatible non-empty stacks to merge them while keeping the carried stack available for additional slots.
- **Right-drag placement:** while carrying an item stack, drag across eligible slots to place one item per slot.
- **Shift-left drag:** quick-move eligible stacks through vanilla container click handling.
- **Safe menu operations:** the integrations use the normal game container/screen click paths; MT+ does not directly mutate inventory stacks.
- **Per-loader settings:** Fabric builds create `config/mtplus.json`; Forge 1.8.9 uses `config/mtplus.cfg`. Left drag, right drag, and Shift-drag default to enabled. Restart the client after changing configuration.

## Installation

1. Select the single JAR matching your Minecraft version from the release assets.
2. Install the matching loader and dependencies (Fabric Loader plus Fabric API, or Forge 11.15.1.2318 for 1.8.9).
3. Copy that JAR into the instance's `mods` folder and launch the game.
4. Remove any other MT+ variant from the same instance.

## Verification and limitations

All seven Fabric builds compile/package successfully. Development-client startup was verified on 26.3, 26.2, 1.21.11, and 1.21.10; 26.1.1 and 26.1.2 received additional light checks. The Forge 1.8.9 artifact builds with its isolated Java 8 / ForgeGradle 2.1 toolchain and loaded in a Forge development client; an in-game test was also reported by the user. Inventory interaction has not received a comprehensive manual test across every version, so please report version-specific issues.

Wheel quick-transfer and an in-game settings UI are not included. Fabric hooks target vanilla container screens; unusual modded custom screens may be unsupported.

## Licensing and attribution

MT+ is an original implementation inspired by MouseTweaks behavior; no original source files or assets are included. The project retains the required BSD-3-Clause license and attribution. See `LICENSE` in the source repository and the Forge JAR's `META-INF/LICENSE`.
