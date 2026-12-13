// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.*;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.content.HardBestiary;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.PrisonRewardSprites;
import com.watabou.utils.*;
import java.util.ArrayList;

/** Reward mobs use standard actor lifecycle and persistence. */
public final class PrisonRewardMobs {
    private PrisonRewardMobs() {}
    private static void drop(Mob m,Item i){if(Dungeon.level!=null&&m.alignment==Char.Alignment.ENEMY){Heap h=Dungeon.level.drop(i,m.pos);if(h.sprite!=null)h.sprite.drop();}}
    public static class CrabGnoll extends Gnoll {
        {spriteClass=PrisonRewardSprites.CrabGnollArt.class;lootChance=0;}
        @Override public float speed(){return 1.5f*super.speed();}
        @Override public void rollToDropLoot(){drop(this,new MysteryMeat().quantity(3));super.rollToDropLoot();}
    }
    public static class MadCopy extends Mob {
        {spriteClass=PrisonRewardSprites.MadCopyArt.class;HP=HT=1;EXP=0;maxLvl=100;state=HUNTING;defenseSkill=1;lootChance=0;}
        @Override public void applyInfinityScale(){} // This reward always has exactly one HP.
        @Override public int damageRoll(){return Dungeon.hero==null?1:Math.max(1,Dungeon.hero.damageRoll()/2);}
        @Override public int attackSkill(Char t){return 12;}
        @Override public void rollToDropLoot(){
            ArrayList<Item> options=new ArrayList<>();
            // Provisional: copy one non-unique backpack item, never steal or duplicate quest artifacts.
            for(Item i:Dungeon.hero.belongings)if(!(i instanceof Bag)&&!i.unique&&!i.isEquipped(Dungeon.hero))options.add(i);
            if(!options.isEmpty()){Item copy=Random.element(options).duplicate();if(copy!=null)drop(this,copy.quantity(1));}
        }
    }
    public static class SteelEagle extends Mob {
        {spriteClass=PrisonRewardSprites.SteelEagleArt.class;HP=HT=45;EXP=7;maxLvl=27;defenseSkill=12;flying=true;}
        @Override public int damageRoll(){return Random.NormalIntRange(5,12);}
        @Override public int attackSkill(Char t){return 18;}
        @Override public float speed(){return 1.5f*super.speed();}
        @Override public int attackProc(Char target,int damage){Buff.prolong(target,Blindness.class,3f);return super.attackProc(target,damage);}
        @Override protected boolean act(){
            Level l=Dungeon.level;Char h=Dungeon.hero;
            if(state==HUNTING&&h!=null&&h.isAlive()&&buff(Paralysis.class)==null&&buff(Roots.class)==null&&l.distance(pos,h.pos)>1&&l.distance(pos,h.pos)<=5){
                Ballistica ray=new Ballistica(pos,h.pos,Ballistica.PROJECTILE);
                if(ray.collisionPos==h.pos&&ray.path.size()>2){int landing=ray.path.get(ray.path.size()-2);
                    // Ballistica may extend beyond collision: choose the cell immediately before hero.
                    int index=ray.path.indexOf(h.pos);if(index>0)landing=ray.path.get(index-1);
                    if(HardBestiary.free(l,landing,true)){
                        moveForced(landing);if(sprite!=null)sprite.place(pos);
                        if(l.adjacent(pos,h.pos)){attack(h);spend(attackDelay());}else spend(TICK);return true;
                    }
                }
            }
            return super.act();
        }
    }
    public static class HappyClown extends Mob {
        {spriteClass=PrisonRewardSprites.ClownArt.class;HP=HT=34;EXP=5;maxLvl=25;defenseSkill=9;state=HUNTING;lootChance=0;}
        private int clock;
        @Override public int damageRoll(){return Random.NormalIntRange(4,9);}
        @Override public int attackSkill(Char t){return 15;}
        @Override protected boolean act(){if(state==HUNTING&&++clock>=3&&paralysed==0&&buff(Roots.class)==null){clock=0;if(ScrollOfTeleportation.teleportChar(this)){spend(TICK);return true;}}return super.act();}
        @Override public void rollToDropLoot(){drop(this,new ScrollOfTeleportation().quantity(99));super.rollToDropLoot();}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("clown_clock",clock);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);clock=b.getInt("clown_clock");}
    }
    public static class EternalSleeper extends Mob {
        {spriteClass=PrisonRewardSprites.SleeperArt.class;HP=HT=1;EXP=0;maxLvl=100;state=PASSIVE;lootChance=0;}
        @Override public boolean isInvulnerable(Class effect){return true;}
        @Override public void damage(int damage,Object source){} // No ordinary damage can kill it.
        @Override protected boolean act(){spend(TICK);return true;}
        @Override public void rollToDropLoot(){drop(this,new ScrollOfUpgrade().quantity(40));}
    }
    public static class PrisonZombie extends Zombie {
        {spriteClass=PrisonRewardSprites.ZombieArt.class;HP=HT=45;EXP=7;maxLvl=26;defenseSkill=10;}
        @Override public int damageRoll(){return Random.NormalIntRange(6,12);}
        @Override public int attackSkill(Char t){return 19;}
        @Override public int defenseProc(Char enemy,int damage){
            if(damage>0&&HP>damage&&Random.Int(4)==0)HardBestiary.spawnNear(Dungeon.level,new HostileHand(),pos,false);
            return super.defenseProc(enemy,damage);
        }
    }
    public static class HostileHand extends DeadHand {
        {spriteClass=PrisonRewardSprites.HostileHandArt.class;alignment=Alignment.ENEMY;intelligentAlly=false;state=HUNTING;EXP=0;}
    }
}
