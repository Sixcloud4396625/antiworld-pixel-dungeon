# ALPHA 7.1 — development build

## ALPHA 7.1 — global unlocks

- Preserves ALPHA 7 saves and global progress. Registers the 17 discussed rewards, including the six Harikoto flags already present in ALPHA 7. Final-boss marks remain Yog-only. Dwarf King milestones use 1/5/10 eligible wins and ignore duplicate boss events in one run. Old files did not contain repeat counts; retained legacy marks are migrated as a lower bound, not invented victories.
- Added approved 16x16 item sprites and icons; notification displays title, sprite and “Теперь в подземелье!” for 3 seconds.
- Harikoto: sake, permanently cursed wand, Hateful Hell, chili, Twix, devil pineapple. Hateful Hell adds 1–4 optional magma rooms on newly generated ordinary floors with keys, reward/enemy/trap variants. Quest side maps and bosses excluded.
- DM-300: Way to nowhere flag only. Portal/region deferred. DM-50 ranged fire 3–6 damage, 4 turns recovery.
- Dwarf King: Excalibur, Hard flag, Destroyer. Excalibur provisional +3/+8 base damage and +1/+2 extra per upgrade, 15% smith offer; Destroyer 5% piranha replacement and triple base damage, five meat, ignores invisibility. Hard gameplay deferred. Destroyer uses a static frame.
- Yog: mirror-room flag and six shards. Shards have a provisional 5% chance per ordinary newly generated floor, choose from unlocked variants. Mirror can summon fewer images if insufficient free visible cells. Sky uses self-applicable native effects (Bless/Inspiration, Light, Holy Weapon, Holy Ward, Divine Sense, Aura of Protection, Barrier, Smite and recharge); spells requiring selected allies/enemies or other special states are not simulated. Double damage applies to attack damage, not independent wand/environment damage.
- No full build or runtime test: Gradle distribution download blocked by DNS (services.gradle.org). Independent tests are not a substitute for compilation. Unspecified balance values are provisional.

Windows: extract source archive, open SPD_Fork_DEV3_1, run `powershell -ExecutionPolicy Bypass -File .\RUN.ps1`. For patch, extract over a clean ALPHA 7 source tree. Back up your saves before testing.
