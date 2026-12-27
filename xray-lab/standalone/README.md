# Xray Lab Core — 0.1.0

Loader-independent core for a standalone Minecraft Java Xray visualization research project. This is **not** a Minecraft mod JAR yet: it establishes the shared settings/filter logic and automated tests before loader/version adapters are added.

## Current implementation

- Java 17 library core.
- Exact namespaced block-ID allowlist.
- Per-block ARGB color and enable flag.
- Global enable switch, render-distance and opacity validation.
- JSON config persistence with temporary-file replacement.
- Unit tests for defaults, matching, validation, and persistence.

The core only classifies block IDs supplied by a Minecraft client adapter. It does not retrieve hidden server state or defeat server-side obfuscation.

## Build

Requires JDK 17+ and Gradle 8.x.

```sh
gradle test
gradle build
```

## Next layers

1. Fabric adapter for a pinned Minecraft version.
2. Forge / NeoForge adapters where their rendering APIs permit equivalent behavior.
3. Version-specific adapters and independent build jobs.
4. In-game visual overlay, configuration screen, and lifecycle cleanup.
5. Controlled server validation with documented evidence.

A version/loader pair is supported only after a successful build and an in-game smoke test. There is no single universal Minecraft mod binary.
