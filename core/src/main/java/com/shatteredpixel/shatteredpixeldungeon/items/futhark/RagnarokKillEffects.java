// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.futhark;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world.RoomItemEvents;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.*;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.utils.Random;
/** Resolved kills only. Blood-rain chains use a queue rather than recursive damage callbacks. */
public final class RagnarokKillEffects {
    private RagnarokKillEffects(){}
    public static void killed(Char attacker,Char victim){
        if(!DifficultyAPI.ragnarok()||!(attacker instanceof Hero)||victim.alignment!=Char.Alignment.ENEMY||victim.isAlive()||Dungeon.level==null)return;
        Hero h=(Hero)attacker;Weapon w=RagnarokGearAPI.weapon(h,h.belongings.attackingWeapon());if(w==null||h.buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune.class)!=null)return;
        if(w.enchantment instanceof Spiders){
            int p=victim.pos;Level l=Dungeon.level;if(l.insideMap(p)&&l.passable[p]&&!l.pit[p]&&Actor.findChar(p)==null){Spinner spider=new Spinner();if(Random.Float()<.8f)spider.makeSummonedAlly();DifficultyAPI.spawn(spider,p);if(spider.alignment==Char.Alignment.ALLY)spider.state=spider.WANDERING;}
        }else if(w.enchantment instanceof BloodRain){
            java.util.ArrayDeque<Char> queue=new java.util.ArrayDeque<>();queue.add(victim);
            java.util.HashSet<Char> processed=new java.util.HashSet<>();
            Level arena=Dungeon.level;
            while(!queue.isEmpty()&&Dungeon.level==arena){
                Char dead=queue.remove();if(!processed.add(dead))continue;
                for(Mob m:new java.util.ArrayList<>(arena.mobs))if(m.isAlive()&&m.alignment==Char.Alignment.ENEMY&&(RoomItemEvents.sameRoom(arena,dead.pos,m.pos)||Dungeon.bossLevel()&&!(arena instanceof com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel))){
                    m.damage(Math.max(1,Math.round(dead.HT*.25f)),w.enchantment);if(!m.isAlive())queue.add(m);
                }
            }
        }
    }
}
