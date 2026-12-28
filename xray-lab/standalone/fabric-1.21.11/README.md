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
- Shared loader-independent core is compiled into the adapter.
- Settings use the validated JSON model at `.minecraft/config/xraylab.json`.
- Toggle state is persisted through `ConfigStore`.
- A world-render event draws colored block-boundary highlights for matching block states already present in the client world.
- The scanner refreshes every 10 client ticks, uses a spherical scan, and caps the scan radius at 24 blocks and the highlight list at 4096 entries.
- Highlight colors and alpha are read from shared block rules and opacity settings.

## Important behavior
This is a client-observed block visualization tool, not a way to recover data hidden by server-side AntiXray. If the server sends an ore as stone/air or otherwise withholds its true state, this adapter has no true ore state to classify. No packet manipulation, server queries, or hidden-state reconstruction are used.

## Verification status
- CI compilation: tracked by the repository's Fabric 1.21.11 workflow.
- In-game render verification: pending.
- Performance and visual behavior with other render mods: pending.

## Next
- Add an in-game settings screen for rules, opacity, and scan distance.
- Add lifecycle and world-change tests.
- Verify visuals and performance in an actual 1.21.11 Fabric client.
