// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.sprites.DeadHandSprite;
import com.watabou.utils.Random;

/** A normal allied mob, not a temporary visual; native actor persistence and AI apply. */
public class DeadHand extends Mob {
    {HP=HT=15;alignment=Alignment.ALLY;state=WANDERING;intelligentAlly=true;EXP=0;lootChance=0;defenseSkill=8;spriteClass=DeadHandSprite.class;}
    @Override public int damageRoll(){return Random.NormalIntRange(2,5);}
    @Override public int drRoll(){return Random.NormalIntRange(0,2);}
    @Override public int attackSkill(Char target){return 14;}
    @Override public boolean reset(){return true;}
}
