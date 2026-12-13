// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;
import com.shatteredpixel.shatteredpixeldungeon.content.VampireGearRules;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

public class Twilight extends FlavourBuff {
    {type=buffType.NEGATIVE;announced=true;}
    @Override public int icon(){return BuffIndicator.WEAKNESS;}
    @Override public void tintIcon(Image icon){icon.hardlight(.55f,.35f,.85f);}
    @Override public float iconFadePercent(){return Math.max(0,(VampireGearRules.TWILIGHT_DURATION-visualcooldown())/VampireGearRules.TWILIGHT_DURATION);}
}
