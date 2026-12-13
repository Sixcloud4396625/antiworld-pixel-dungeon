// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.blobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

/** Physical cloud damage is reduced by armor, independently from bleeding immunity. */
public class PainCloud extends Blob implements Hero.Doom {
    @Override protected void evolve() {
        super.evolve();
        for (Char ch : Actor.chars()) {
            if (!ch.isAlive() || ch.pos<0 || ch.pos>=cur.length || cur[ch.pos] <= 0 || ch.isImmune(getClass())) continue;
            int damage = Math.max(0, 5 + Dungeon.scalingDepth()/2 - ch.drRoll());
            if (damage > 0) ch.damage(damage, this);
            if (ch.isAlive() && !ch.isImmune(Bleeding.class)) Buff.affect(ch, Bleeding.class).set(4 + Dungeon.scalingDepth()/5);
        }
    }
    @Override public void use(BlobEmitter emitter) {
        super.use(emitter);
        emitter.pour(Speck.factory(Speck.TOXIC), .4f);
    }
    @Override public void onDeath() { Dungeon.fail(this); GLog.n(Messages.get(this,"ondeath")); }
    @Override public String tileDesc() { return Messages.get(this, "desc"); }
}
