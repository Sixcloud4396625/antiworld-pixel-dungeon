# APD ALPHA 8.1 — Hard rewards

Apply the patch over ALPHA 8 (`SPD_Fork_DEV3_1`), or unpack the full source. Back up saves and launch `./RUN.ps1`. Existing ALPHA 8 Hard victories are migrated on profile load. Rewards are global; ordinary runs use the existing snapshot at run start. Debug/daily/custom seed runs cannot grant rewards.

## Implemented
- Seven Hard unlocks: Goo (Great cauldron), Ice Golem (Ice imp), Tengu (Mask shards), Harikoto (Blackest bandit), DM-300 (Cape of thorns), Dwarf King (Lloyd's beacon), Yog (three returned traps). Multirat's reward was not specified and is not registered.
- Great cauldron on Halls depth 23: uses an existing alchemy cell or places one in a suitable standard room. Six input slots, three result slots, original recipes remain available. Great recipes are preferred on an exact ingredient match. Super brewer uses the same six-slot scene with the native kit's energy and upgrade system; conversion preserves levels, stored charge and experience. Requires identified, uncursed, unequipped kit.
- Amulet of Indor: six different shards, 50 energy, crafts native Amulet (ordinary END action; no fabricated Yog kill/mark). Super brewer: kit + catalyst; Super food: meat pie + 33 Astronomers + rat cheese + small ration; Cape: 2 metal shards after Hard DM-300. Costs not specified: the last three cost 0 energy provisionally. Cape is craft-only.
- Super food: 600 turns of Well Fed, 5 different positive effects from the existing snack pool (20 turns after eating). Native food challenge/other modifiers apply to hunger and time.
- Journal Notes tab: scrollable APD-only recipe reference with the two existing custom recipes (33 Astronomers, Superfrost) and four new Great Alchemy recipes. No native recipe duplication.
- Ice imp: 5% replacement of Frozen Slime; 55 HP, 5–9 icicle damage with warning, 3-turn recharge, guaranteed ice shard. Blackest bandit: 5% replacement of Angry Thief, native Bandit theft debuffs plus Angry Thief acceleration. Mask shards: 8% per regular floor, usable for one third of current level XP requirement. Native Lloyd's beacon added to the unique artifact extension pool at relative weight 8 vs native draw 100.
- Returned traps: 25% chance of one additional trap per eligible regular floor, randomly selected among blizzard, rat gas and rain cloud; radius 2, initial cloud volume 20. Existing native cloud logic, approved reserved trap art and manual 16x16 item/mob artwork used. Ordinary and Rat City regular floors supported; boss arenas not modified.

## Verification and caveats
- All six independent test suites passed on Linux, including 36 new checks of actual pure reward-migration and exact ingredient-matching helpers. Javac parse of 1368 core Java files: zero syntax errors. These checks are not a full build or a playtest.
- Gradle 9.9.1 wrapper distribution unavailable (UnknownHostException services.gradle.org); desktop compile could not start. Windows and in-game layout/generation/saves require testing. New numeric balance values above are provisional. If no suitable free tile can be found, extra cauldron/trap placement is skipped to preserve level validity.
- Original copyrights and GPL unchanged. Source archives, not compiled executables.
