# Fabric adapter — Minecraft 1.21.11

Targeted client adapter for Minecraft Java 1.21.11.

## Build requirements
- JDK 21
- Gradle 8.14+
- Access to Fabric Maven and Mojang libraries

Build from this directory with `gradle build`.

## Current milestone
- Client-only Fabric entrypoint and **X** keybind.
- ON/OFF status message in the action bar.
- Toggle preference is loaded at startup and saved to `.minecraft/config/xraylab.properties`.
- Config read/write failures fall back safely and are reported to stderr.

This is still an integration smoke milestone, not a complete block overlay or finished Xray feature. It does not retrieve server-hidden block states.

## Next
- Verify this pinned target in CI.
- Add a block-visualization renderer that consumes only block states already present on the client.
- Connect the renderer to the shared block-rule/config model.
- Add configuration UI and lifecycle tests.
