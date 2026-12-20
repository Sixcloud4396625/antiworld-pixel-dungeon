// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.content.ArchaeologistRewardRules;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

/** Tier VI holy blade awarded for defeating the Sleeping Vampire as an Archaeologist. */
public class HolyPunisherSword extends MeleeWeapon {

    {
        tier = ArchaeologistRewardRules.HOLY_PUNISHER_TIER;
        image = ItemSpriteSheet.ARCHAEOLOGIST_REWARD_BASE;
        hitSound = Assets.Sounds.HIT_SLASH;
        hitSoundPitch = 0.80f;
    }

    @Override
    public int proc(Char attacker, Char defender, int damage) {
        int result = super.proc(attacker, defender, damage);
        if (defender.isAlive()
                && Random.Float() < ArchaeologistRewardRules.HOLY_PUNISHER_IGNITE_CHANCE
                && !defender.isImmune(Burning.class)) {
            Buff.affect(defender, Burning.class).reignite(
                    defender,
                    ArchaeologistRewardRules.HOLY_PUNISHER_BURN_TURNS
            );
        }
        return result;
    }
}
