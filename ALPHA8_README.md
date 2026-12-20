# APD ALPHA 8 — Hard preview

Install over ALPHA 7.1, back up saves, run `./RUN.ps1` on Windows. Same save location and profile format; Normal is the default. Progress -> Difficulty -> Hard after five Dwarf King victories. Hard boss victories are persisted separately for a later unlock patch; no new rewards registered now. Debug/custom seed/daily runs remain ineligible for profile progression.

## Implemented in source
- DifficultyAPI and HardRules: +20% standard room budget, enemy count and ordinary random loot (rounded counts, not a strict tile-area target); +10% enemy health, common combat damage/accuracy/evasion/defense and action rate. Direct damage for common ranged enemies adjusted individually. Some special effects still use their own native formulas. Existing boss arenas preserved.
- 2–3 extra upgrades and 2–3 strength potions on deterministic, distinct non-boss depths per run per resource. Shop catalyst 35%, price 300 gold. Crafting consumes the selected catalyst, not the first in bag.
- Goo: splits into up to two 10-HP small slimes, max 5 raw damage per hit, Ooze, completion after last child. Uses existing sprite.
- Ice Golem: core 45 HP, 60% damage reduction (except native bypass), waves up to 2 cells, 3-turn cooldown, more frequent icicles.
- Tengu: more frequent HP-bracket jumps and timed jump every 4 turns; safe chasm line at 25% of total HP in second phase. Can cross the chasm. If no safe line exists, retries on damage.
- Harikoto: flight, more frequent and less predictable dashes, 14–22 damage, Inferno.
- Multirat: mage/archer summons, up to 12 rats after death (space permitting).
- DM-300: every 5 actions while hunting and not supercharged, lightning 12–20 or charge up to 5 cells, 15–24 damage, safe arena walls only.
- Dwarf King: short final spectacle, fire particles rather than damaging blobs, up to 16 neutral visual extras per burst, last line. No damage from spectacle.
- Yog: three random currently inactive challenges on battle start (or all remaining if fewer than three), stored in Dungeon challenge mask, retained on ascent.
- RUN.ps1: direct Java launch after Gradle prepares classpath; avoids Gradle decoding child UTF-8 output. Windows runtime not verified.

## Verification and limitations
All independent suites passed. Javac parse of 1360 Java files succeeded (syntax only). Full Gradle compilation blocked by UnknownHostException services.gradle.org while fetching Gradle 9.9.1. Not an executable or a runtime-tested release. Exact area/number of mobs can vary with generation, and some special monster damage formulas remain unscaled. No new artwork or unlock rewards yet. Existing sprites reused. Full gameplay, saved Hard boss state, shop and Windows console need testing.
