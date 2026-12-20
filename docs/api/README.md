# APD internal API

This is the entry point for internal extension contracts, not a stable external mod SDK. Read the existing DEV documents for the original contracts, and the actual Java declarations for overloads.

| API | Source / contract |
| --- | --- |
| RouteGame / RouteRegistry / RouteRun | `routes/`; floor factories, branch addresses, anchor binding, boss and ending events; see `../fork/DEV2.md` |
| ContentGame / ContentRegistry | `content/`; weighted content and run-local unlock snapshot; see `../fork/DEV3.md` |
| MetaGame / MetaProgress | `meta/`; global unlocks and per-class marks; see `../fork/DEV1.md` |
| DifficultyAPI | `difficulty/`; common difficulty factors, placement and spawn helpers; see `../../ALPHA8_README.md` |
| GreatAlchemy | extended recipe registry and matching; see `../../ALPHA8_1_README.md` |
| MirrorContent / MirrorRules | see [MIRROR.md](MIRROR.md) |

Register extensions before a run is initialized; avoid mutating global progression for debug runs. Persist gameplay state in native bundles. Use branch-aware keys and route addresses. Update this index and relevant contracts whenever adding APIs.

## ALPHA 9.1

- [DEVTOOLS.md](DEVTOOLS.md): build-isolated DEV tools and temporary unlock overlay.
- [TAINTED_HEROES.md](TAINTED_HEROES.md): alternate hero integration and numeric rules.
- [MIRROR.md](MIRROR.md): loot changes and YouBoss phase state.

- [Tainted heroes / mage](TAINTED_HEROES.md) — typed equipment, alchemy, talents and class unlocks.
- [ArtifactAPI](ARTIFACTS.md) — Jeweler hooks and provisional balance.

- [Tainted Rogue and ghost form (ALPHA 9.3)](TAINTED_ROGUE.md)
- `AlchemyGuideAPI`: dynamic APD recipe notes shared by alchemy panel and journal.

- [Alchemist gun and Jeweler descriptions (ALPHA 9.3.1)](ALCHEMIST_GUN.md)
