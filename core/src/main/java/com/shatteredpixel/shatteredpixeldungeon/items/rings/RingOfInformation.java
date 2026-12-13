// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.rings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
/** Extension ring; shares normal ring identification and equipment lifecycle. */
public class RingOfInformation extends Ring {
    { buffClass = Information.class; }
    public static int bonus(Char c) { return c == null ? 0 : getBuffedBonus(c, Information.class); }
    public static double factor(Char c) { return Math.pow(1, bonus(c)); }
    @Override protected RingBuff buff() { return new Information(); }
    public class Information extends RingBuff {}
}
