// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
public class Ilgaar extends Armor.Glyph {
    @Override public int proc(Armor armor,Char attacker,Char defender,int damage){
        if(defender instanceof Hero&&((Hero)defender).ilgaarWait>=6&&damage>0){((Hero)defender).ilgaarWait=0;return 0;}return damage;
    }
    @Override public ItemSprite.Glowing glowing(){return new ItemSprite.Glowing(0x8DB5E8);}
}
