// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.potions;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.content.ArchaeologistRewardRules;
import com.shatteredpixel.shatteredpixeldungeon.content.ArchaeologistRewards;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

/** Consumable crown that gives the complete reward buff set to everyone. */
public class WaltzCrown extends Potion {

    {
        image = ItemSpriteSheet.ARCHAEOLOGIST_REWARD_BASE + 3;
    }

    @Override
    public void reset() {
        super.reset();
        image = ItemSpriteSheet.ARCHAEOLOGIST_REWARD_BASE + 3;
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
        ArchaeologistRewards.applyAllBuffsToEveryone();
        GLog.i(ArchaeologistRewardRules.WALTZ_LOG);
    }
}
