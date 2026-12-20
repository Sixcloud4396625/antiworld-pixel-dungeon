// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.food;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.content.ArchaeologistRewardRules;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HornOfPlenty;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** Food reward with the deliberately harmful salt effect and a maxed Horn bonus. */
public class Salt extends Food {

    {
        image = ItemSpriteSheet.ARCHAEOLOGIST_REWARD_BASE + 2;
        energy = 0;
    }

    @Override
    protected void satisfy(Hero hero) {
        HornOfPlenty horn = hero.belongings.getItem(HornOfPlenty.class);
        if (horn != null) {
            horn.level(ArchaeologistRewardRules.SALT_HORN_LEVEL);
        }

        Buff.affect(hero, Hunger.class).affectHunger(
                -ArchaeologistRewardRules.SALT_HUNGER_LOSS
        );
        hero.damage(ArchaeologistRewardRules.SALT_DAMAGE, this);
    }
}
