// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.rings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
/** Extension ring; shares normal ring identification and equipment lifecycle. */
public class RingOfMagic extends Ring {
    { buffClass = Magic.class; }
    public static int bonus(Char c) { return c == null ? 0 : getBuffedBonus(c, Magic.class); }
    public static double factor(Char c) { return Math.pow(1.16, bonus(c)); }
    @Override protected RingBuff buff() { return new Magic(); }
    public class Magic extends RingBuff {}
}
