# Xray Lab — standalone Minecraft research project

This is an independent project. It is **not part of Chaos Client**, does not depend on Chaos Client source code, and will be built and versioned separately.

The existing screenshot-search website and its 53-image archive remain untouched.

## Target environment

- Minecraft server: **1.21.11** (confirmed by the owner).
- Server plugin list screenshot includes **AntiXray** and **CheatCheck**.
- Exact AntiXray implementation and version: **not yet identified**. The display name alone is insufficient to identify the plugin.
- Client platform: Minecraft Java Edition (the server uses Bukkit/Paper plugins).
- Compatibility goal: a versioned family of builds across Minecraft Java versions and relevant client loaders, not one universal JAR. Exact version/loader coverage will be published as a tested matrix; unsupported combinations will be marked explicitly.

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

## Multi-version compatibility strategy

The goal is broad Minecraft Java Edition coverage, rather than claiming that one binary works on every release.

- Maintain a shared feature specification and common configuration format.
- Isolate Minecraft-version-specific rendering, block registry, input, and lifecycle adapters.
- Separate loader integration (Fabric / NeoForge / Forge where technically supported) from the shared feature logic.
- Build each supported version/loader combination independently.
- Keep a compatibility table with one of: planned, building, build-verified, in-game-verified.
- Do not label a target supported until its own build and in-game checks pass.
- Prioritize version families in stages: modern releases first, then older release families based on API feasibility and demand.

The server-side AntiXray test target remains 1.21.11. Client compatibility breadth does not imply that the server plugin behaves identically across server versions.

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
