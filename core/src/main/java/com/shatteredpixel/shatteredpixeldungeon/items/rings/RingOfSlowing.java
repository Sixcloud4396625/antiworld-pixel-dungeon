// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.rings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
/** Extension ring; shares normal ring identification and equipment lifecycle. */
public class RingOfSlowing extends Ring {
    { buffClass = Slowing.class; }
    public static int bonus(Char c) { return c == null ? 0 : getBuffedBonus(c, Slowing.class); }
    public static double factor(Char c) { return Math.pow(0.98, bonus(c)); }
    @Override protected RingBuff buff() { return new Slowing(); }
    public class Slowing extends RingBuff {}
}
