# Xray Lab — standalone Minecraft research project

This is an independent project. It is **not part of Chaos Client**, does not depend on Chaos Client source code, and will be built and versioned separately.

The existing screenshot-search website and its 53-image archive remain untouched.

## Target environment

- Minecraft server: **1.21.11** (confirmed by the owner).
- Server plugin list screenshot includes **AntiXray** and **CheatCheck**.
- Exact AntiXray implementation and version: **not yet identified**. The display name alone is insufficient to identify the plugin.
- Client loader/build target: to be selected after confirming the intended client profile and current 1.21.11 mod-loader availability.

## Project goals

1. Build a standalone client-side Xray visualization tool for a controlled test environment.
2. Make block filters, colors, opacity, distance and render behavior configurable.
3. Ensure safe lifecycle handling: disable rendering cleanly, restore normal view, and clear transient state on disconnect or dimension change.
4. Build a repeatable validation workflow for the server's AntiXray configuration.
5. Record reproducible evidence for each test and use it to improve server-side protection.

## Functional scope

- Enable/disable overlay.
- Configurable block allowlist (initially ores and storage blocks).
- Per-block color and opacity.
- Render-distance limit and performance safeguards.
- In-game configuration screen.
- Persistent local settings.
- Debug mode that reports only client-visible block states and rendering decisions.
- No dependency on Chaos Client.

The tool can visualize block information available to the client. It cannot truthfully recover a server-side block state that the server never transmitted.

## Security research boundary

This project supports authorized testing of the owner's server. It can investigate server configuration, client-visible data, chunk lifecycle behavior, and server-side detection telemetry. It does not implement stealth, anti-cheat evasion, packet manipulation to defeat obfuscation, or extraction of block states withheld by the server.

This boundary does not prevent rigorous testing: the test plan deliberately compares the server's authoritative world state, the client's received state, and the server's own detection/logging.

## Anti-Xray test matrix

| ID | Scenario | Evidence to collect |
|---|---|---|
| AX-01 | Exposed ore | Client view and server world state |
| AX-02 | Ore fully surrounded by stone | Whether the client receives an obfuscated state |
| AX-03 | Ore beside air/cave opening | Result under configured exposure rules |
| AX-04 | Ore behind different host blocks | Result for each configured replacement/obfuscation rule |
| AX-05 | Initial chunk load and revisit | Client-visible state before and after revisit |
| AX-06 | Nearby block break/update | Block-state updates and server logs |
| AX-07 | Dimension change and return | State consistency after transition |
| AX-08 | Disconnect/reconnect | State consistency across sessions |
| AX-09 | Compare client view to server-authoritative state | False positives, false negatives, unexplained differences |
| AX-10 | Rapid chunk loading / latency | Any unintended transient disclosure and relevant server logs |

For every run, record server software/build, plugin JAR filename and version, plugin configuration, client build, test coordinates/seed in the private test world, and relevant logs. Do not publish sensitive production server credentials or player data.

## Next implementation milestones

- [ ] Identify the exact AntiXray plugin (JAR filename, version, author/project link).
- [ ] Confirm the client's intended mod loader/profile for Minecraft 1.21.11.
- [ ] Create a standalone Gradle project under this directory.
- [ ] Implement the visual overlay and configuration.
- [ ] Build and run in a local test world.
- [ ] Execute the anti-Xray matrix on the owner's server.
- [ ] Publish build artifacts and test notes in this repository.

## Repository layout

```
xray-lab/
  README.md
  TEST_RESULTS.md
  standalone/       # independent mod source and build files (planned)
```
