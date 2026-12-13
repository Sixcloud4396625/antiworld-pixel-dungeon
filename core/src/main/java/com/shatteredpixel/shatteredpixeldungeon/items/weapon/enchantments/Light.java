// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
public class Light extends Weapon.Enchantment {
    @Override public int proc(Weapon weapon,Char attacker,Char defender,int damage){return attacker instanceof Hero?damage+((Hero)attacker).lvl/3:damage;}
    @Override public ItemSprite.Glowing glowing(){return new ItemSprite.Glowing(0xFFF2AA);}
}
