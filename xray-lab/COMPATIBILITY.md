# Minecraft Java compatibility matrix

This matrix is intentionally conservative. A target is not supported merely because its version is listed.

| Minecraft family | Fabric | Forge | NeoForge | Status |
|---|---|---|---|---|
| 1.21.11 | Build-verified | Planned | Planned | Fabric 1.21.11 adapter compiles in CI and produces an artifact; in-game test and block visualization are still pending |
| Other 1.21.x | Planned | Planned | Planned | Not started |
| 1.20.x | Planned | Planned | Planned | Not started |
| 1.19.x | Planned | Planned | N/A / assess per release | Not started |
| 1.18.x and older | Assess | Assess | N/A / assess per release | Not started |

## Status definitions

- **Planned** — target is on the roadmap only.
- **Building** — adapter work exists, but build is not yet verified.
- **Build-verified** — CI produces the target artifact successfully.
- **In-game-verified** — artifact launches in the exact Minecraft/loader combination and passes the smoke test.

## Why this is a matrix

Minecraft rendering, registries, mappings, and loader APIs change over time. Fabric, Forge, and NeoForge are separate integration targets. We will share configuration and filtering logic where possible, while isolating version-specific code. A single JAR will not be advertised as universal.

## Minimum smoke test for each target

1. Launch the exact game and loader version.
2. Open and close the configuration UI.
3. Enable and disable the overlay.
4. Verify only client-observed block states are considered.
5. Change dimension and disconnect; ensure overlay state is cleared.
6. Reload settings and verify persistence.
7. Record game version, loader version, Java version, artifact checksum, and result.
