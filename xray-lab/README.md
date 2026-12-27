# Chaos Client — Xray Lab

This directory is an isolated workspace for the Xray feature and authorized server-side anti-Xray validation. It does not modify the existing screenshot-search application or its 53-image archive.

## Current status

- [x] Confirmed that the existing `test` repository is the screenshot-search project.
- [x] Recorded the server target as Minecraft **1.21.11** (user-confirmed).
- [ ] Identify the exact AntiXray plugin build: the screenshot only shows the display name, not its author/version/JAR filename.
- [x] Checked the published Chaos Client feature list: Xray is not currently listed as an implemented module.
- [ ] Inspect the active Chaos Client source branch and the exact Minecraft target before implementation.
- [ ] Implement a configurable visual Xray module in the appropriate Chaos Client version project.
- [ ] Build and test the module in a local single-player world.
- [ ] Run the controlled anti-Xray test matrix below on the owner's server.
- [ ] Record server configuration, expected result, observed result, and logs for each test.

## Confirmed test environment

- Minecraft server: **1.21.11** (user-confirmed).
- Plugin list screenshot shows **AntiXray** and **CheatCheck**.
- The screenshot does not reveal the AntiXray plugin's author, version, or JAR filename. Several unrelated Bukkit/Paper plugins use similar names, so do not assume which implementation is installed.
- Before tuning the test matrix, record the exact JAR filename from the server's `plugins/` directory and the plugin version from `/plugins`, `/version`, startup log, or plugin info command.

## Feature scope

The planned client module is a configurable block-visibility overlay for legitimate local testing. Initial settings:

- Enable/disable Xray.
- Select block categories (ores, storage blocks, custom block list).
- Per-block color and opacity.
- Render distance / maximum display distance.
- Reload block selections without restarting the game.
- Restore normal rendering immediately when disabled or disconnected.
- Persist settings locally.

The module must not claim to reveal data the server never sends to the client. A client-side renderer cannot recover hidden block states from information it has not received.

## Anti-Xray validation

Use a private test world/server owned or administered by the tester. Keep the server configuration fixed during each test run and record the exact server software, version, anti-Xray settings, client version, and resource packs.

For each test, record:
1. Test ID and date.
2. Server software/version and anti-Xray configuration.
3. Client version and module build.
4. Test area and block arrangement.
5. Expected visibility.
6. Actual visibility.
7. Server-side log or diagnostic evidence.
8. Pass/fail and notes.

### Test matrix

| ID | Scenario | Expected defensive behavior |
|---|---|---|
| AX-01 | Ordinary exposed ore | Visible normally; no false concealment |
| AX-02 | Ore fully surrounded by stone | Hidden or replaced according to server policy |
| AX-03 | Ore adjacent to air / cave opening | Behavior matches configured exposure rules |
| AX-04 | Ore behind different host blocks | Consistent with configured replacement/obfuscation rules |
| AX-05 | Chunk first load, then revisit | No unintended disclosure after chunk updates |
| AX-06 | Mine/break nearby blocks | Updates do not expose protected block states unexpectedly |
| AX-07 | Change dimension and return | Protection remains consistent |
| AX-08 | Reconnect and revisit same chunks | No state leakage across sessions |
| AX-09 | Compare client view with server-authoritative world state | Any discrepancy is explainable by configured anti-Xray behavior |
| AX-10 | High-latency / rapid chunk loading | No transient disclosure beyond the server's intended policy |

## Boundaries

This lab is for validating a server you own or are authorized to test. It does not include stealth, anti-cheat evasion, packet manipulation to defeat server obfuscation, or methods for extracting block states that the server intentionally withholds.

## Project placement

The actual Minecraft implementation belongs in the matching Chaos Client source set (for example, the isolated Minecraft 1.19.0 project), then its source/build artifact and test notes can be mirrored or documented here. This repository remains the central test notebook without changing the existing screenshot-search page.
