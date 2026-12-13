// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.RagnarokGearAPI;
import com.shatteredpixel.shatteredpixeldungeon.sprites.StatueSprite;
/** Stationary interactive world object; existing statue artwork is a test placeholder. */
public class Grindstone extends NPC {
    {spriteClass=StatueSprite.class;properties.add(Property.IMMOVABLE);properties.add(Property.OBJECT);}
    @Override public boolean interact(Char ch){if(ch instanceof Hero)RagnarokGearAPI.sharpen((Hero)ch);return true;}
    @Override public boolean isInvulnerable(Class effect){return true;}
    @Override public boolean reset(){return true;}
    @Override protected boolean act(){spend(TICK);return true;}
}
