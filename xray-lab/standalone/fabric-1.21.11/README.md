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
- Fabric adapter now compiles the shared loader-independent core directly.
- Settings use the shared validated JSON model at `.minecraft/config/xraylab.json`.
- Toggle state is persisted through `ConfigStore`; invalid or unreadable files fall back to safe defaults and are reported to stderr.
- Shared block rules and render-distance/opacity validation are now available to the Fabric integration.

This is still a configuration/integration milestone, not a complete block overlay. The adapter does not request, infer, or reconstruct block states that the server has not sent to the client.

## Next
- Add the client-side visualization pass using the 1.21.11 Fabric world-render API.
- Feed only client-observed block states through the shared block-rule model.
- Add a small in-game settings screen and lifecycle cleanup.
- Verify the artifact in an actual 1.21.11 Fabric client.
