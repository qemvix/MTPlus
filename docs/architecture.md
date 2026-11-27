# Architecture and compatibility

## Core boundary

`common` contains the shared gesture recognizer and a small `InventoryPort` interface. It has no Minecraft imports. The Fabric integration implements the port using the normal vanilla container-screen slot-click path, leaving inventory changes to Minecraft and the authoritative server.

## Fabric 26.3

The `fabric` module is pinned to Minecraft 26.3, Fabric Loader 0.20.1, Fabric API 0.167.0+26.3, Loom 1.17, Java 25, and Gradle 9.6. Fabric's per-screen mouse callbacks are registered only for `AbstractContainerScreen` instances. A narrow Mixin accessor exposes the screen's hovered-slot lookup and standard click method. A screen-local gesture state is released when that screen closes.

The adapter implements left drag merge/shift-move and right drag one-item placement. It tests slot activity, stack compatibility, item/slot stack limits, and rejects result slots before issuing actions. More unusual custom menus can still have behavior beyond vanilla menu clicks; this integration has not yet been manually tested in game.

## Other modules

`forge`, `neoforge`, and `legacy` remain scaffolding. No other Minecraft version is implemented. The 1.8.9 build must use its own compatible legacy toolchain rather than inherit modern Java 25/Fabric APIs.

## Hot-path design

The common recognizer stores only the active mode, button, last slot index, and modifier. It does no reflection, stream traversal, or event-time allocations. The Fabric adapter performs a hovered-slot lookup only in an active screen mouse callback, and skips repeated slots. It validates live slot state on entry instead of caching mutable item/slot predicates across inventory updates.

No frame-time profiling or interactive game tests have been run yet. Build and pure-core tests verify compilation/state-machine logic, not in-game behavior.
