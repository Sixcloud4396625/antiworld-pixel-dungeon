// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.trinkets;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** A carried trinket; upgrades raise the relative chance of drawing mod items. */
public class FusedVessel extends Trinket {
    { image = ItemSpriteSheet.FUSED_VESSEL; }
    @Override protected int upgradeEnergyCost() { return com.shatteredpixel.shatteredpixeldungeon.difficulty.RagnarokUpgradeRules.energy(6, 2, level()); }
    private static int bonusAt(int level){return com.shatteredpixel.shatteredpixeldungeon.difficulty.RagnarokUpgradeRules.nonNegative(10L*(1L+(com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI.ragnarok()?level:Math.min(level,3))));}
    public static int bonusPercent() {
        int level = trinketLevel(FusedVessel.class);
        return level < 0 ? 0 : bonusAt(level);
    }
    @Override public String statsDesc() {
        return Messages.get(this, "stats_desc", bonusAt(Math.max(0, buffedLvl())));
    }
}
