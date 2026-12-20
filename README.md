# Antiworld Pixel Dungeon (APD)

[Русская версия](README.ru.md) · [Development history](CHANGELOG_FORK.md) · [API documentation](docs/api/README.md)

**A traditional turn-based roguelike with a dungeon that extends far beyond its original routes.**

Antiworld Pixel Dungeon is an independent, open-source fork of [Shattered Pixel Dungeon](https://github.com/00-Evan/shattered-pixel-dungeon), itself based on [Pixel Dungeon](https://github.com/00-Evan/pixel-dungeon-gradle) by Watabou. APD retains the original grid-based combat, procedural exploration, item identification, resource management and permadeath, and builds on them with alternate worlds, radically different heroes, new combat systems, persistent progression and its own mythology.

The current source snapshot is **V7 — Castle Rewards TEST 01**. It is a development release, not a claim that every new feature is fully tested on every platform. The internal application version is still `4.0.3-ALPHA36.2` in this snapshot.

## What makes APD different?

| Feature | Base SPD 4.0.3 | APD V7 |
| --- | --- | --- |
| Playable hero identities | 6 | 12: six original and six tainted identities |
| Hero development | Talents, subclasses and armor abilities | Additional class-specific resources, restrictions, talents and abilities |
| Dungeon routes | Native dungeon and its branches | Alternate regions, independent story routes, bonus areas and additional endings |
| Challenges | 9 native challenges | 16 challenge flags, including the original nine |
| Bosses | Native encounters | Additional multi-phase bosses, multi-cell bodies and modular weapons |
| Generation | Native room-based generators | Regional layouts, city streets, islands, open deserts and large labyrinths |
| Progression | Native badges and unlocks | Expanded profile-wide unlocks, completion marks and content progression |
| Programming | — | J+- and J$ scripting systems, JPM2 registry and an experimental AutoPlayer |
| Fictional languages | — | Three simulated language branches, discoverable monolingual documents |

The comparison refers to APD's upstream baseline rather than every other version or fork of SPD.

## Twelve hero identities

The six original heroes remain available. Each has a tainted counterpart with its own gameplay rules rather than a simple change of appearance or statistics.

| Tainted identity | Distinctive mechanics |
| --- | --- |
| Tainted Warrior | Kettlebell training, permanent strength and equipment progression through combat. |
| Tainted Mage | Artifact-oriented equipment, special alchemy, energy and restricted conventional equipment. |
| Tainted Rogue | Ghost and material forms, charges of Pound of Flesh and unusual survival mechanics. |
| Tainted Huntress | A growing fungal colony, spore attacks, fungal allies and mycelium management. |
| Mechanical Hunter (Tainted Duelist) | Welding, resource-based maintenance, mechanical upgrades and alternative equipment rules. |
| Heretic (Tainted Cleric) | Curses, hunger and damage-based mechanics, with the Anarchist's Cookbook. |

Tainted identities have their own subclasses and unlock conditions. APD also includes class-specific talents, additional crown abilities, new items and rewards that encourage different builds. Some talent tiers and balance details remain under development.

## A larger, branching dungeon

A run can take the player through unfamiliar versions of established regions or into entirely separate locations. Examples include Frozen Sewers, Rat City, Gnome Mines, Dinosaur Caves, Dwarven Server, Shadow Zone, the Forge of Wishes, the Mirror, Tritonia and optional bonus regions. Not all destinations appear in every run; some are conditional branches or unlockable encounters.

### Ancient Expanses

A six-region route stretching from depth 11 to depth 40, with 30 additional registered floor addresses:

| Depth | Region | What to expect |
| --- | --- | --- |
| 11–15 | Preserved Sewers | Ancient surroundings and mechanics that react to events. |
| 16–20 | Ancient Prison | A distinct prison region, enemies and an encounter at its end. |
| 21–25 | Great Mines | Industrial architecture, magma and telegraphed hazards. |
| 26–30 | Walking City | Streets, buildings, sealed objects and mobile architecture. |
| 31–35 | Paradise City | Floating islands, fragile cloud bridges and unusual traversal. |
| 36–40 | Enchanted Desert | Vast, frozen landscapes, sand hazards, underground labyrinths and ancient inscriptions. |

Some exploration floors span **400 × 400 cells**. The route changes the way space, movement and survival work instead of merely extending the original dungeon with more rooms. Boss identities, story revelations, solutions and ending conditions are intentionally not explained here.

## Combat, exploration and items

APD adds multi-phase encounters, large enemies with multi-cell footprints, separate weapon modules, telegraphed attacks, projectiles, displacement effects and environmental hazards. Some encounters require positioning and interacting with the arena rather than only maximizing damage.

Regional generation includes streets and interiors, machinery, underground passages, island networks and large mazes. Additional puzzle rooms use traps, breakable barriers and teleportation. New weapons, artifacts, consumables, tarot cards, alchemy recipes, unlockable rewards and class-specific items extend the original item system.

The dungeon is also populated by more than hostile monsters. NPC quests, neutral groups, camps, travelers, gifts, collective reactions and migrating creatures add encounters outside conventional combat. Some events use run history, the local calendar or weather data; most of the game does not depend on these external events.

Six new rings and six Tarot forms can be unlocked through the Walking Castle encounter. The experimental gigantism ring changes the hero’s footprint and allows wall demolition. The JPM2 registry now contains 3,275 recoverable addresses; the Bytecode ability and information ring draw from this expanded registry. These additions require in-game testing.

**Gigantism hotfix:** The rare ring now uses weighted footprint routing, edge-based stairs and vision, automatic loot/chest collection, and +4 backpack slots per bonus (paginated). Hunger increases by 5% per bonus; automatic wall demolition has no separate hunger charge. Protected terrain is not demolished.


## Replayability and challenges

APD extends the native badge system with profile-wide unlocks, completion marks and conditional content. Hard mode adds regional enemies and encounters. Seven additional challenge flags complement the nine native ones:

- Flooded and Tangled Dungeon;
- Temporal Anomaly and Programming;
- Chest Madness, Crooked Shops and Color Chaos.

Challenges can change the environment, the selection of regions, loot containers, merchant behavior and item appearance. They are optional modifiers, not a single fixed difficulty preset.

## Ancient languages and archaeology

APD has its own writing system and three related constructed languages, L1, L2 and L3, developed in a simulation spanning 3,980 fictional years.

Players find physical pages of the L2 primer, grammar, phonetics, introductory monolingual dictionary, literature and research notes in the dungeon. Discovered pages are collected in the journal. Undiscovered text is not accessible. There is no in-game automatic translator, gloss lookup or sentence constructor.

Six historical lexicon snapshots (240,102 records) and analysis utilities are retained exclusively in `tools/languages`, outside game assets. See the [developer guide](docs/languages/README.md).

The journal separates lore from documents, records regional introductions, classifies items and creatures, and automatically registers newly discovered types.

## Programming inside the dungeon

- **J+-** and **J$**: in-game programming systems with their own interpreters/compiler, documented commands, restrictions and world interactions.
- **JPM2**: an address registry and reconstruction mechanism used by J+-. Its obfuscation is an intended game mechanic, not a security boundary.
- **AutoPlayer V7**: an experimental J$ program for exploration, loot, food, healing, puzzle recovery and tactical door ambushes. It operates with the information made available by the game APIs and can make mistakes.

Programming challenges and collectible engineering notes make these systems part of exploration. Development-only tools are separated from ordinary public runs. See [API documentation](docs/api/README.md) and the [AutoPlayer report](AUTOPLAYER_V7_REPORT.md) for technical details.

## Inspirations and influences

| Game | Influence on APD |
| --- | --- |
| [Pixel Dungeon](https://watabou.itch.io/pixel-dungeon) | The original turn-based dungeon-crawling foundation. |
| [Shattered Pixel Dungeon](https://github.com/00-Evan/shattered-pixel-dungeon) | The actual upstream source code and the starting point for the combat, items, heroes and UI. |
| The Binding of Isaac | The idea of tainted character counterparts that fundamentally change how an existing character is played. |
| Dead Cells | Inspiration for the project's additional languages. APD develops its own language systems, vocabulary and history. |

The last two entries describe creative inspirations, not imported code or official affiliations. APD is not a crossover or an official expansion of these games.

## Music and visual design

New regions, creatures and encounters include APD-specific pixel-art resources and musical themes. Many assets are accompanied by reproducible pixel or note matrices, generators and MIDI sources in the repository. APD uses English and Russian localization for much of its added game content.

## Installation

Use the files published in **Releases** for this repository, when available. Source patches are intended for developers updating the source tree, not for installation into an APK or JAR.

- **Windows:** extract the entire native application bundle and launch its executable; if using a JAR, install a compatible Java runtime and run `java -jar <file>.jar` (replace the placeholder with the actual filename).
- **Android:** install the signed APD APK. To update an existing installation, the package name and signing identity must match and the version code must not be lower. Do not uninstall just to update; back up important saves first.
- **Other desktop platforms:** the source supports Gradle desktop builds for Linux and macOS. Platform-specific packaging and runtime behavior need testing. iOS source modules are present, but this is not a promise of an available iOS release.

Save compatibility across major revisions is not guaranteed. Existing generated levels are not automatically rebuilt when generation changes; start a new run to experience revised layouts.

## Building from source

Install JDK 21 (recommended by the upstream setup guide). Use the included Gradle wrapper, pinned to 9.9.1 in this snapshot. The first build needs network access to obtain the distribution and dependencies. Android builds additionally require the configured Android SDK (compile SDK 37) and build tools.

From the project root on Windows:

```powershell
.\RUN.ps1            # launch from source
.\RUN.ps1 -Dev       # developer/test mode
.\BUILD.ps1 -Clean   # public desktop JAR
.\gradlew.bat :desktop:jpackageImage  # native desktop bundle
.\gradlew.bat :android:assembleRelease # Android release APK; sign before distribution
.\RELEASE_V1.ps1     # signed APK and Windows jpackage for V-1
```

From WSL Ubuntu, run the Linux release package script from the project root:

```bash
wsl -d ubuntu -- bash /mnt/d/SPD_Fork_DEV3_1/RELEASE_V1_WSL.sh
```

It creates `V-1-release-linux-jpackage.zip`. On Windows, `RELEASE_V1.ps1`
creates `V-1-release.apk`, `V-1-release-aligned.apk` and
`V-1-release-windows-jpackage.zip` in the project root. Neither release script
runs Gradle `clean`.

On Linux/macOS, run `./gradlew :desktop:debug` or `./gradlew :desktop:release` (make the wrapper executable if necessary). Output locations: `desktop/build/libs/`, `desktop/build/jpackage/`, `android/build/outputs/apk/release/`.

See the upstream [desktop](docs/compiling-for-desktop.md), [Android](docs/compiling-for-android.md) and [iOS](docs/compiling-for-ios.md) build guides. APD-specific scripts and version settings take precedence over upstream examples.

## Development status and documentation

This is an evolving fork. Large-map performance, animation timing, complex boss behavior, old-save migration and language tools require continued testing. The TEST 03 release report records passing independent rule/generation tests, but the full Gradle build could not be verified in the preparation environment because the required distribution was unavailable. Do not treat those tests as a complete runtime certification.

- [Fork changelog](CHANGELOG_FORK.md) — earlier development history.
- [API index](docs/api/README.md) — architecture and selected subsystem contracts.
- [Ancient Expanses IV TEST 03 report](docs/APD_V6_ANCIENT_EXPANSES_IV_TEST_03_REPORT.md) — current technical changes, limitations and tests (**gameplay spoilers**).
- [Ancient Expanses IV TEST 02 report](docs/APD_V6_ANCIENT_EXPANSES_IV_TEST_02_REPORT.md) — language library and music integration.

When reporting a bug, include the APD release, platform, seed, floor/branch, hero, active challenges, and a description or log of the failure. Note whether the save was started on an older release.

## Credits and license

- **Pixel Dungeon** — Oleg Dolya (Watabou).
- **Shattered Pixel Dungeon** — Evan Debenham and its contributors; the upstream foundation of this fork.
- **APD** — independent modifications, game design, content and tools. Development includes AI-assisted work; the fork does not represent the upstream developer or their development policy.
- **Open English WordNet 2025** — semantic source material, [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/); see [language data attribution](tools/languages/data/ATTRIBUTION.txt).

The game source retains the original copyright notices and GNU GPL v3-or-later terms. See [LICENSE.txt](LICENSE.txt) and the relevant third-party asset notices. The unmodified [upstream README](README_UPSTREAM.md) is preserved for attribution and context; its contribution, AI and support policies describe Shattered Pixel Dungeon, not APD. Please direct fork-specific reports to the APD project rather than to upstream developers.

### V7 additions: Heretic

The Beggar and Doomed have three tier-III talents each. The Doomed can stack weapon and armor curses without a count cap. Defeating the Chimera grants an alternative class-armor awakening reward.
