# Architecture and compatibility plan

## Core boundary

`common` contains a Java 8-only state machine and `InventoryPort`, the minimal contract a Minecraft integration must implement. It deliberately has no Minecraft imports. Adapter operations should be dispatched through vanilla's menu/container click APIs; adapters must never perform client-only stack edits. Begin/end/cancel should correspond to the host version's real quick-craft lifecycle and honor event cancellation semantics.

## Planned module responsibilities

- `fabric`: Fabric client entrypoint, version-specific screen/input hooks, config registration, and Fabric metadata.
- `forge`: Forge client entrypoint and version-specific event/mixin integration.
- `neoforge`: NeoForge client entrypoint and event/mixin integration.
- `legacy`: isolated 1.8.9 integration, compiled with a compatible legacy Gradle/Forge toolchain and Java target, without modern loader APIs.
- `common`: shared gesture semantics and tests.

These integration modules are currently scaffolding. No version has a complete integration. `QuickTransfer` exposes a guarded single-slot request to the same vanilla quick-move path used by ordinary shift-click; it does not emulate slot routing.

## Compatibility matrix policy

The matrix at the repository root is an exact requested support list, not evidence of verified support. Each future loader artifact must explicitly set its Minecraft version, loader version, Java toolchain, metadata constraints, and adapter source set. Never compile a single modern loader module against every version merely to produce similarly named files. The 1.8.9 build must be independently configured and tested; releases for other versions must only be published after a successful target-specific build and client test.

## Hot-path tradeoffs

The core stores only a mode, button, last slot index, and active flag. A drag update that remains within the same slot does no menu work. There is intentionally no screen reflection, stream traversal, per-event allocation, or local item-stack algorithm. The host adapter still needs a cheap hovered-slot lookup, and should avoid doing it unless the relevant input gesture is active. Correct acceptance is delegated to the game's slot and server validation, rather than cached across inventory changes.

## Validation

`CoreSelfTest` exercises left/right quick-craft setup, duplicate slot suppression, quick-move routing, unsupported/invalid slots, and cancellation. These tests validate only common logic. Loader integration requires per-version build tests and interactive client tests for player inventory, crafting, chests, creative screens, modded screens, focus loss, and server rejection.
