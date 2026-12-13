// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.rings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
/** Extension ring; shares normal ring identification and equipment lifecycle. */
public class RingOfGigantism extends Ring {
    { buffClass = Gigantism.class; }
    public static int bonus(Char c) { return c == null ? 0 : getBuffedBonus(c, Gigantism.class)+(c.buff(com.shatteredpixel.shatteredpixeldungeon.items.futhark.FutharkState.Giant.class)!=null?1:0); }
    public static double factor(Char c) { return Math.pow(1, bonus(c)); }
    @Override public int soloBonus(){return cursed&&!com.shatteredpixel.shatteredpixeldungeon.actors.hero.HereticAPI.isHeretic(Dungeon.hero)?Math.min(-1,super.soloBonus()):super.soloBonus();}
    @Override public int soloBuffedBonus(){return cursed&&!com.shatteredpixel.shatteredpixeldungeon.actors.hero.HereticAPI.isHeretic(Dungeon.hero)?Math.min(-1,super.soloBuffedBonus()):super.soloBuffedBonus();}
    @Override protected RingBuff buff() { return new Gigantism(); }
    public class Gigantism extends RingBuff {}
}
