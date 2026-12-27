# Fabric adapter — Minecraft 1.21.11

Targeted client adapter for Minecraft Java 1.21.11.

## Build requirements
- JDK 21
- Gradle 8.14+
- Access to Fabric Maven and Mojang libraries

Build from this directory with `gradle build`.

The first milestone registers a client-only keybind (**X**) and an on-screen status message. It verifies Fabric metadata, entrypoint and input integration. It is not yet a complete block overlay and is not a finished Xray feature.

## Next
- Verify this pinned target in CI.
- Add a block-visualization renderer using the 1.21.11 world-render API.
- Connect the renderer to the shared block-rule/config model.
- Add configuration UI and lifecycle tests.
