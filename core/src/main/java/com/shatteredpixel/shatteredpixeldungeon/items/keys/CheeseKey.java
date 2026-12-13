// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.keys;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
/** No natural source on the cheese-pit floor. The skeleton key is an alternative. */
public class CheeseKey extends Item {
    {image=ItemSpriteSheet.GOLDEN_KEY;unique=true;stackable=true;}
    @Override public boolean isIdentified(){return true;}
    @Override public boolean isUpgradable(){return false;}
}
