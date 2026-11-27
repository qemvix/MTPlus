# MT+

MT+ is a planned, clean rewrite of MouseTweaks-style inventory input behavior. This repository currently contains a tested, Java 8-compatible shared gesture engine and project/version matrix; it is **not yet a distributable Minecraft mod**. Loader entrypoints, version-specific Minecraft menu adapters, configuration UI, and game integration are not complete. No mod JARs are produced by the present build.

## Intended behavior

The common core recognizes drag gestures and delegates all inventory changes to the host game's normal menu transaction APIs. Its current primitives cover left/right quick-craft drags, shift-drag quick-moves, and a guarded single-slot quick-transfer request, with duplicate-slot suppression and defensive bounds/screen checks. Keeping mutation server-authoritative lets Minecraft enforce item stack limits, slot predicates, container semantics, and server restrictions.

## Requested target matrix

The release goal is exactly these 18 Java Edition versions (and explicitly excludes 1.9–1.20.6):

`26.3`, `26.2`, `26.1.2`, `26.1.1`, `26.1`, `1.21.11`, `1.21.10`, `1.21.9`, `1.21.8`, `1.21.7`, `1.21.6`, `1.21.5`, `1.21.4`, `1.21.3`, `1.21.2`, `1.21.1`, `1.21`, `1.8.9`.

This matrix is **declared, not yet implemented or verified as compatible**. Modern loader artifacts and APIs vary across game releases, and 1.8.9 needs its own legacy toolchain and game integration. Do not install this core-only source as a mod.

## Loaders

The planned module boundaries are Fabric, Forge, NeoForge, and a separate legacy integration. The directories are scaffolding only; no loader currently contains an entrypoint or a Minecraft dependency. Loader support and exact per-version assignments remain to be established by integration work and CI builds.

## Installation and configuration

There are no installable releases or in-game configuration screen yet. Configuration behavior has not been exposed. Sensible intended defaults are to enable supported drag and quick-move gestures and to leave unsupported/custom screens untouched.

## Known limitations

- No Minecraft client integration, hooks/mixins, metadata, or distributable JARs.
- No quick-transfer-on-wheel implementation, configurable key/button bindings, or GUI config screen.
- Custom containers must be opted in only by adapters that can safely use their native menu click handling.
- No compatibility claim for any of the listed Minecraft versions or loaders until the matching integration builds and runs game tests.

## Build and tests

Requires a JDK 8+ runtime and Gradle (the GitHub Actions workflow provisions Gradle 8.10.2). From this directory:

```sh
gradle check
```

The `common` module targets Java 8 bytecode, does not need a Minecraft download, and runs dependency-free executable regression checks. The root `build` task produces only the common library/source JAR, not a mod. `checkMatrix` validates that the declared release matrix remains exactly the requested set. These checks do not constitute Minecraft/loader builds.

## Performance design

The interaction core uses fixed primitive state (no per-frame collections, reflection, or slot searches). It ignores repeated movement events within the same slot and validates slot bounds before forwarding actions. Actual per-version profiling and frame-time/input-latency measurements require completed game adapters and have not been performed. Correctness takes precedence: slot legality and all item mutation remain owned by vanilla/server menu code.

## Credits and license

MT+ is an independent rewrite inspired by the user-visible functionality of the original [Mouse Tweaks](https://github.com/YaLTeR/MouseTweaks) project by Ivan Molodetskikh and its contributors. The inspected original project is licensed under the BSD 3-Clause License. This repository retains the required copyright attribution and BSD terms. The core implementation here was written afresh; it does not copy original source files or assets.
