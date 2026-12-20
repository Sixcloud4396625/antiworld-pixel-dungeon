// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.potions;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.content.ArchaeologistRewardRules;
import com.shatteredpixel.shatteredpixeldungeon.content.ArchaeologistRewards;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** Consumable Archaeologist reward: heals five HP and rolls twelve buffs immediately. */
public class ThroatSpray extends Potion {

    {
        image = ItemSpriteSheet.ARCHAEOLOGIST_REWARD_BASE + 1;
    }

    @Override
    public void reset() {
        super.reset();
        image = ItemSpriteSheet.ARCHAEOLOGIST_REWARD_BASE + 1;
    }

    @Override
    public boolean isKnown() {
        return true;
    }

    @Override
    public boolean isIdentified() {
        return true;
    }

    @Override
    public void apply(Hero hero) {
        hero.HP = Math.min(hero.HT, hero.HP + ArchaeologistRewardRules.THROAT_SPRAY_HEALING);
        ArchaeologistRewards.applyRandomBuffs(hero);
    }
}
