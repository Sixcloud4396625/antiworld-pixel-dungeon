#!/usr/bin/env python3
"""Check required Ragnarok keys against the same fully qualified names Messages uses.

Explicit inventory covers dynamic keys, inherited item action names and implicit
name/description lookups that a regex for Messages.get alone cannot discover.
Extend REQUIRED when adding localized features. This is not a full UI test.
"""
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
MESSAGES = ROOT / 'core/src/main/assets/messages'
REQUIRED = {
    'windows.WndDifficulty': 'title desc rules indicator baby easy normal hard ragnarok',
    'items.weapon.enchantments.Light': 'name desc',
    'items.armor.glyphs.Ilgaar': 'name glyph desc',
    'items.KindOfWeapon': 'ac_coat',
    'actors.mobs.npcs.Grindstone': 'name desc',
    'bosses.RagnarokBossAPI$TenguCopy': 'name desc',
    'bosses.RagnarokBossAPI': 'goo tengu dm_warn sword yog',
    'difficulty.TimeEffectsAPI': 'rotten soggy raw_forbidden aged',
    'difficulty.RagnarokGearAPI': ('dull sharpness coated choose_weapon choose_potion sharpened '
                                    'strength experience healing fire poison frost paralysis corrosion '
                                    'roots haste invisibility levitation vision cleanse'),
    'Rankings$Record': 'shameful',
}

REQUIRED.update({
    'items.futhark.futharkrune': 'invoke unavailable',
    'items.futhark.futharkrune$fehu': 'name desc',
    'items.futhark.futharkrune$uruz': 'name desc',
    'items.futhark.futharkrune$thurisaz': 'name desc',
    'items.futhark.futharkrune$ansuz': 'name desc',
    'items.futhark.futharkrune$raidho': 'name desc',
    'items.futhark.futharkrune$kenaz': 'name desc',
    'items.futhark.futharkrune$gebo': 'name desc',
    'items.futhark.futharkrune$wunjo': 'name desc',
    'items.futhark.futharkrune$hagalaz': 'name desc',
    'items.futhark.futharkrune$nauthiz': 'name desc',
    'items.futhark.futharkrune$isa': 'name desc',
    'items.futhark.futharkrune$jera': 'name desc',
    'items.futhark.futharkrune$eiwaz': 'name desc',
    'items.futhark.futharkrune$perthro': 'name desc',
    'items.futhark.futharkrune$algiz': 'name desc',
    'items.futhark.futharkrune$sowilo': 'name desc',
    'items.futhark.futharkrune$tiwaz': 'name desc',
    'items.futhark.futharkrune$berkana': 'name desc',
    'items.futhark.futharkrune$ehwaz': 'name desc',
    'items.futhark.futharkrune$mannaz': 'name desc',
    'items.futhark.futharkrune$laguz': 'name desc',
    'items.futhark.futharkrune$ingwaz': 'name desc',
    'items.futhark.futharkrune$dagaz': 'name desc',
    'items.futhark.futharkrune$othala': 'name desc',
    'items.weapon.enchantments.spiders': 'name desc enchant',
    'items.weapon.enchantments.bloodrain': 'name desc enchant',
    'items.futhark.futharkstate$fury': 'name desc',
    'items.futhark.futharkstate$exposure': 'name desc',
    'items.futhark.futharkstate$giant': 'name desc',
    'journal.catalog.futhark': 'title',
    'routes.branchhintapi': 'rat tears terminal levitation mask passage unknown_passage mirror dream',
})


REQUIRED.update({'items.artifacts.minerartifacts$handcannon': 'name desc discover_hint ac_fire', 'items.artifacts.minerartifacts$stalngornsling': 'name desc discover_hint ac_repair ac_create', 'items.artifacts.minerartifacts$charmingrattle': 'name desc discover_hint ac_rattle', 'items.artifacts.minerartifacts$pedometer': 'name desc discover_hint', 'items.artifacts.minerartifacts$seedlauncher': 'name desc discover_hint ac_load ac_shoot seed', 'items.artifacts.minerartifacts$weddingdove': 'name desc discover_hint ac_fly', 'items.trinkets.minertrinkets$vlcfa': 'name desc discover_hint stats_desc', 'items.trinkets.minertrinkets$advertisingposter': 'name desc discover_hint stats_desc ac_eat', 'items.trinkets.minertrinkets$syrniki': 'name desc discover_hint stats_desc', 'items.trinkets.minertrinkets$bichpacket': 'name desc discover_hint stats_desc', 'items.trinkets.minertrinkets$categoryymeat': 'name desc discover_hint stats_desc', 'items.trinkets.minertrinkets$ossification': 'name desc discover_hint stats_desc', 'items.artifacts.minerartifacts$charged': 'prompt', 'items.artifacts.minerartifacts$weddingblessing': 'name desc', 'items.trinkets.minertrinkets$state': 'name desc', 'items.bags.ragnarokbag': 'name desc', 'windows.wndmetaprogress': 'mark_great_autominer unlock_item.handcannon unlock_item.stalngornsling unlock_item.charmingrattle unlock_item.pedometer unlock_item.seedlauncher unlock_item.weddingdove unlock_item.vlcfa unlock_item.advertisingposter unlock_item.syrniki unlock_item.bichpacket unlock_item.categoryymeat unlock_item.ossification'})

# Betrayer reward items and their state.
REQUIRED.update({'items.weapon.missiles.betrayermissiles$aurelia': 'name desc discover_hint', 'items.weapon.missiles.betrayermissiles$sleepychakram': 'name desc discover_hint', 'items.weapon.missiles.betrayermissiles$tengushuriken': 'name desc discover_hint', 'items.weapon.missiles.betrayermissiles$criminalknives': 'name desc discover_hint', 'items.weapon.missiles.betrayermissiles$cupidarrow': 'name desc discover_hint', 'items.weapon.missiles.betrayermissiles$throwingpear': 'name desc discover_hint', 'items.potions.brews.betrayerextracts$darkness': 'name desc discover_hint', 'items.potions.brews.betrayerextracts$extractofextract': 'name desc discover_hint', 'items.potions.brews.betrayerextracts$nightmare': 'name desc discover_hint', 'items.potions.brews.betrayerextracts$dreams': 'name desc discover_hint', 'items.potions.brews.betrayerextracts$jumping': 'name desc discover_hint', 'items.potions.brews.betrayerextracts$pain': 'name desc discover_hint', 'actors.blobs.paincloud': 'desc ondeath', 'actors.buffs.betrayerjump': 'name desc'})
REQUIRED["windows.wndmetaprogress"] += ' mark_betrayer unlock_item.betrayer_aurelia unlock_item.betrayer_sleepychakram unlock_item.betrayer_tengushuriken unlock_item.betrayer_criminalknives unlock_item.betrayer_cupidarrow unlock_item.betrayer_throwingpear unlock_item.betrayer_darkness unlock_item.betrayer_extractofextract unlock_item.betrayer_nightmare unlock_item.betrayer_dreams unlock_item.betrayer_jumping unlock_item.betrayer_pain'

REQUIRED["bosses.RagnarokBossAPI"] += " frost fire_ring rat_split eggs cage turrets backup invert betray"
REQUIRED["bosses.ragnarokbossapi$ratecho"] = "name desc"
REQUIRED["bosses.ragnarokbossapi$hatchingegg"] = "name desc"
REQUIRED["bosses.ragnarokbossapi$cagebar"] = "name desc"
REQUIRED["bosses.ragnarokbossapi$siegeturret"] = "name desc"
REQUIRED["bosses.ragnarokbossapi$backupnode"] = "name desc"
REQUIRED["bosses.ragnarokbossapi$betrayed"] = "name desc"
REQUIRED["windows.wndmetaprogress"] += " mark_ancient_djinn nothing"
REQUIRED["windows.wndunlocknotice"] = "nothing"
REQUIRED["actors.mobs.paradisebetrayer"] = "last_1 last_2 last_3 last_4 last_5 last_6"

# V7 unlock book, language settings and APD information.
REQUIRED.update({
    "windows.wndunlockbook": 'title total page_count normal_heroes tainted_heroes locked how_to nothing nothing_desc defeat defeat_as defeat_hard encounter victory condition_unknown description_unknown group_heroes group_features group_other group_ice_golem group_harikoto group_gnome_wizard group_vanishing group_alien_guardian group_old_commander group_last_survivor condition_item.svyatozar_glory condition_item.excalibur condition_feature.hard condition_mob.destroyer condition_item.gnome_knowledge condition_item.gnome_chaos condition_feature.paradise_editor condition_item.limerick desc_feature.prison_room.dump desc_feature.prison_room.long_corridor desc_feature.prison_room.cheese_pit desc_feature.prison_room.spiked_pit desc_feature.prison_room.forge desc_feature.prison_room.pyrotechnic desc_feature.challenges desc_feature.custom_seed desc_feature.daily desc_feature.hard desc_feature.void desc_feature.mirror_room desc_feature.settling_tanks desc_feature.pulsating_place desc_feature.city_of_tears desc_feature.paradise_editor desc_feature.commander_double desc_feature.commander_blood desc_mob.destroyer desc_hard.great_cauldron desc_hard.ice_imp desc_hard.mask_shards desc_hard.blackest_bandit desc_hard.cape desc_hard.returned_traps desc_barber.mage desc_barber.tainted_mage desc_barber.rogue desc_barber.tainted_rogue desc_barber.huntress desc_barber.duelist desc_barber.tainted_duelist desc_barber.cleric desc_tainted.warrior.power_eternal eligible_run',
    "windows.wndsettings$langstab": "apd_status apd_full apd_inherited apd_legend apd_credits",
    "scenes.titlescene": "apd_info apd_name apd_description",
})

def load(suffix):
    entries = {}
    duplicates = set()
    for folder in MESSAGES.iterdir():
        path = folder / (folder.name + suffix + '.properties')
        if not path.is_file():
            continue
        for line in path.read_text(encoding='utf-8-sig').splitlines():
            if not line.strip() or line.lstrip().startswith(('#', '!')):
                continue
            key, sep, value = line.partition('=')
            if not sep:
                continue
            key = key.strip()
            if key in entries:
                duplicates.add(key)
            entries[key] = value
    return entries, duplicates


keys = {f'{cls.lower()}.{key}' for cls, words in REQUIRED.items() for key in words.split()}
errors = []
for lang, suffix in [('EN', ''), ('RU', '_ru')]:
    entries, duplicates = load(suffix)
    for key in sorted(keys):
        if not entries.get(key, '').strip():
            similar = [k for k in entries if key.endswith('.' + k)]
            hint = f' (wrong prefix? {", ".join(similar)})' if similar else ''
            errors.append(f'{lang}: missing {key}{hint}')
        if key in duplicates:
            errors.append(f'{lang}: duplicate {key}')
    if "<T>" not in entries.get("actors.mobs.paradisebetrayer.last_5", ""):
        errors.append(f"{lang}: missing literal player name placeholder <T>")
    # Also verify any literal Messages.get(WndDifficulty.class, "...") added later.
    source = ROOT / 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/windows/WndDifficulty.java'
    for short in re.findall(r'Messages\.get\(WndDifficulty\.class,\s*"([\w.]+)"', source.read_text()):
        full = 'windows.wnddifficulty.' + short.lower()
        if full not in entries and full not in keys:
            errors.append(f'{lang}: missing {full}')
if errors:
    print('\n'.join(errors), file=sys.stderr)
    sys.exit(1)
print(f'PASS: {len(keys)} required Ragnarok localization keys in both EN and RU.')
