# Requested release targets

| Minecraft | Loader plan | Status |
|---|---|---|
| 26.3 | Fabric | Launch-tested; interactive inventory gesture test pending |
| 26.2 | Fabric | Compiled against target dependencies; client launch/gesture test pending |
| 26.1.2 | Fabric | Compiled and packaged; light checks only |
| 26.1.1 | Fabric | Compiled and packaged; light checks only |
| 26.1 | Fabric | Compiled against target dependencies; client launch/gesture test pending |
| 1.21.11 | Fabric | Built; development client loaded MT+ |
| 1.21.10 | Fabric | Built; development client loaded MT+ |
| 1.8.9 | Forge | Built with ForgeGradle 2.1 / Java 8; Forge client startup verified and user-reported in-game test |

The requested matrix excludes 1.9 through 1.20.6, plain 1.21.0, and other 1.21.x releases. Fabric 26.3 and 26.2 development-client startups have been verified; 26.1, 26.1.1, and 26.1.2 are compile/package checked, with the patch builds receiving light checks only. The 1.21.11 and 1.21.10 development clients loaded MT+. The 1.8.9 Forge module compiles/packages under Java 8 and loaded in its development client; the user reports an in-game test. All 26.x modules use Java 25 and the Gradle 9.6 wrapper; the 1.21 modules use Java 21; the Forge 1.8.9 build is isolated under `legacy/` with Gradle 2.14.1.
