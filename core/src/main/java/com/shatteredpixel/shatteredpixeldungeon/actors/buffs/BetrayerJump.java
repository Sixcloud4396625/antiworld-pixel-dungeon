// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.content.BetrayerEffects;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

/** Temporary two-cell movement mode. FlavourBuff handles duration and saving. */
public class BetrayerJump extends FlavourBuff {
    { type = buffType.POSITIVE; announced = true; }
    @Override public int icon() { return BuffIndicator.LEVITATION; }
    @Override public float iconFadePercent() { return Math.max(0,1-visualcooldown()/BetrayerEffects.JUMP_DURATION); }
}
