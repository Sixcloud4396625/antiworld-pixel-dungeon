// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.futhark;

import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.*;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.CursedWand;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PoisonDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.plants.*;
import com.shatteredpixel.shatteredpixeldungeon.routes.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/** Effect dispatcher. Runic items delegate all world mutations here. */
public final class FutharkAPI {
    private FutharkAPI(){}
    public static boolean available(Hero h,FutharkRune.Sign sign){
        if(!DifficultyAPI.ragnarok()||Dungeon.level==null||!h.isAlive())return false;
        if(sign==FutharkRune.Sign.DAGAZ)return bossFloor()!=null;
        if(sign==FutharkRune.Sign.RAIDHO)return !destinations().isEmpty();
        if(sign==FutharkRune.Sign.EIWAZ)return FutharkClassChange.supported(h);
        return true;
    }
    private static ArrayList<Item> inventory(Hero h){Set<Item> items=Collections.newSetFromMap(new IdentityHashMap<Item,Boolean>());for(Item i:h.belongings)items.add(i);return new ArrayList<>(items);}
    private static void give(Hero h,Item i){if(!i.collect())Dungeon.level.drop(i,h.pos).sprite.drop();}
    private static ArrayList<Mob> enemies(){ArrayList<Mob> result=new ArrayList<>();for(Mob m:Dungeon.level.mobs)if(m.isAlive()&&m.alignment==Char.Alignment.ENEMY&&!Char.hasProp(m,Char.Property.OBJECT))result.add(m);return result;}
    private static ArrayList<Integer> cells(Hero h,int radius){return DifficultyAPI.freeCells(h.pos,radius);}
    private static void summon(Hero h,int count,boolean ally,Class<? extends Mob> type){
        ArrayList<Integer> free=cells(h,4);if(free.size()<count)free=cells(h,8);
        for(int n=0;n<count&&!free.isEmpty();n++){
            Mob m=Reflection.newInstance(type);if(m==null)continue;
            if(ally)m.makeSummonedAlly();
            DifficultyAPI.spawn(m,free.remove(0));if(ally)m.state=m.WANDERING;
        }
    }
    private static Class<? extends Mob> randomEnemy(){ArrayList<Class<? extends Mob>> types=MobSpawner.getMobRotation(com.shatteredpixel.shatteredpixeldungeon.routes.RagnarokRoutes.base(Dungeon.depth));return types.isEmpty()?Rat.class:Random.element(types);}
    private static void spawnRandom(Hero h,int n,boolean npc){
        ArrayList<Integer> free=cells(h,5);if(free.size()<n)free=cells(h,10);
        for(int i=0;i<n&&!free.isEmpty();i++){
            Mob m;if(npc&&Random.Int(2)==0){switch(Random.Int(4)){case 0:m=new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world.Tourist();break;case 1:m=new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world.CactusNPC();break;case 2:m=new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world.SleepyGnome();break;default:Sheep sheep=new Sheep();sheep.initialize(30);m=sheep;break;}}else m=Reflection.newInstance(randomEnemy());
            if(m!=null){DifficultyAPI.spawn(m,free.remove(0));if(m instanceof NPC)m.state=m.WANDERING;}
        }
    }
    private static boolean floorCell(Level l,int p){return l.getTransition(p)==null&&(l.map[p]==Terrain.EMPTY||l.map[p]==Terrain.EMPTY_DECO||l.map[p]==Terrain.EMPTY_SP||l.map[p]==Terrain.GRASS||l.map[p]==Terrain.HIGH_GRASS||l.map[p]==Terrain.FURROWED_GRASS||l.map[p]==Terrain.WATER);}
    private static void refresh(){Dungeon.observe();GameScene.updateMap();GameScene.updateFog();GameScene.updateItemDisplays=true;}
    private static ArrayList<RouteRegistry.Floor<Level>> destinations(){ArrayList<RouteRegistry.Floor<Level>> result=new ArrayList<>();for(RouteRegistry.Floor<Level> f:com.shatteredpixel.shatteredpixeldungeon.routes.RagnarokRoutes.travelFloors())if(f.address.depth>0)result.add(f);return result;}
    private static RouteRegistry.Floor<Level> bossFloor(){RouteRegistry.Floor<Level> here=RouteGame.currentFloor();if(here==null)return null;for(RouteRegistry.Floor<Level> f:RouteGame.floors())if(f.region.equals(here.region)&&f.boss)return f;return null;}
    /** True if the effect initiates an interlevel scene instead of spending a normal turn. */
    public static boolean apply(Hero h,FutharkRune.Sign sign,Item source){
        Level l=Dungeon.level;
        switch(sign){
            case FEHU: summon(h,5,true,Swarm.class);summon(h,5,false,Swarm.class);break;
            case URUZ: Buff.prolong(h,FutharkState.Fury.class,20);break;
            case THURISAZ: Buff.prolong(h,FutharkState.Giant.class,30);h.updateHT(true);com.shatteredpixel.shatteredpixeldungeon.content.GiantHeroAPI.grow(h);break;
            case ANSUZ: {
                // Only upgradable equipment can have a meaningful +3 and binding curse.
                Item i=null;for(int n=0;n<40;n++){Item candidate=Generator.randomUsingDefaults();if(candidate!=null&&candidate.isUpgradable()&&!candidate.unique){i=candidate;break;}}
                if(i==null)i=Generator.random(Generator.Category.WEAPON);
                i.level(3);i.bindFutharkCurse();give(h,i);break;
            }
            case RAIDHO: give(h,new ScrollOfUpgrade().quantity(2));return FutharkTravel.go(h,Random.element(destinations()),true);
            case KENAZ: for(int p=0;p<l.length();p++)if(l.flamable[p])GameScene.add(Blob.seed(p,6,Fire.class));Buff.affect(h,Burning.class).reignite(h);break;
            case GEBO: for(int p:cells(h,1)){if(l.plants.get(p,null)!=null)continue;Plant.Seed seed=Random.Float()<.7f?new Sorrowmoss.Seed():(Plant.Seed)Generator.random(Generator.Category.SEED);l.plant(seed,p);}break;
            case WUNJO: for(Mob m:enemies()){
                Class<? extends Mob> alt=MobSpawner.RARE_ALTS.get(m.getClass());if(alt==null||Char.hasProp(m,Char.Property.BOSS)||Char.hasProp(m,Char.Property.MINIBOSS))continue;
                Mob replacement=Reflection.newInstance(alt);if(replacement==null)continue;int at=m.pos;float hp=m.HP/(float)Math.max(1,m.HT);
                m.sprite.killAndErase();Actor.remove(m);l.mobs.remove(m);DifficultyAPI.spawn(replacement,at);replacement.HP=Math.max(1,Math.round(replacement.HT*hp));
            }break;
            case HAGALAZ: h.STR+=2;Buff.affect(h,FutharkState.class).power++;spawnRandom(h,8,false);break;
            case NAUTHIZ: Buff.affect(h,Hunger.class).affectHunger(Hunger.STARVING,false);for(Item i:inventory(h)){if(i.getClass()==com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat.class)i.timeBirth=TimeEffectsAPI.now()-TimeEffectsAPI.ROT_TIME;if(TimeEffectsAPI.soakable(i))i.timeWet=TimeEffectsAPI.SOAK_TIME;}break;
            case ISA: for(int p=0;p<l.length();p++)if(l.insideMap(p)&&!l.solid[p])GameScene.add(Blob.seed(p,8,Blizzard.class));break;
            case JERA: Buff.affect(h,FutharkState.class).health++;h.updateHT(true);for(Mob m:enemies()){int old=m.HT;m.HT=Math.max(old,Math.round(old*1.2f));m.HP+=m.HT-old;}break;
            case EIWAZ: FutharkClassChange.change(h);break;
            case PERTHRO: Buff.prolong(h,Invisibility.class,30);for(Mob m:enemies())Buff.prolong(m,Invisibility.class,30);break;
            case ALGIZ: Buff.affect(h,Barrier.class).incShield(Math.round(h.HT*.5f));Buff.prolong(h,FutharkState.Exposure.class,30);break;
            case SOWILO: new CursedWand.SuperNova().effect(source,h,new Ballistica(h.pos,h.pos,Ballistica.STOP_TARGET),false);break;
            case TIWAZ: for(Item i:inventory(h))if(i instanceof Weapon)i.ragSharpness=RagnarokGearAPI.FRESH;FutharkState debt=Buff.affect(h,FutharkState.class);debt.stones+=2;debt.stoneDepth=Dungeon.depth;debt.stoneBranch=Dungeon.branch;break;
            case BERKANA: for(int y=-1;y<=1;y++)for(int x=-1;x<=1;x++){if(x==0&&y==0)continue;int p=h.pos+x+y*l.width();if(p>=0&&p<l.length()&&l.insideMap(p)&&l.getTransition(p)==null&&Actor.findChar(p)==null&&l.heaps.get(p,null)==null)Level.set(p,Terrain.WALL,l);}break;
            case EHWAZ: {ArrayList<Integer> doors=new ArrayList<>();for(int p=0;p<l.length();p++)if(l.getTransition(p)==null&&(l.map[p]==Terrain.DOOR||l.map[p]==Terrain.LOCKED_DOOR||l.map[p]==Terrain.SECRET_DOOR||l.map[p]==Terrain.CRYSTAL_DOOR))doors.add(p);if(!doors.isEmpty()){int p=Random.element(doors);Level.set(p,Terrain.TRAP,l);if(l.map[p]==Terrain.TRAP)l.setTrap(new PoisonDartTrap().reveal(),p);}break;}
            case MANNAZ: spawnRandom(h,3,true);break;
            case LAGUZ: {int terrain=Random.element(new Integer[]{Terrain.WATER,Terrain.STASIS_SLUDGE,Terrain.ANCIENT_SLUDGE});for(int p=0;p<l.length();p++)if(floorCell(l,p))Level.set(p,terrain,l);break;}
            case INGWAZ: for(Item i:inventory(h))if(i.isUpgradable() || i instanceof com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket || (i instanceof com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact && !(i instanceof com.shatteredpixel.shatteredpixeldungeon.items.artifacts.PhantomTome)))i.level(7);h.updateHT(false);break;
            case DAGAZ: return FutharkTravel.go(h,bossFloor(),false);
            case OTHALA: h.futharkLevel();break;
        }
        refresh();return false;
    }
    /** Tiwaz debt applies only when entering a different floor for the first time. */
    public static void stones(Hero h){FutharkState b=h.buff(FutharkState.class);if(b==null||b.stones<=0||(Dungeon.branch==b.stoneBranch&&com.shatteredpixel.shatteredpixeldungeon.routes.RagnarokRoutes.display(Dungeon.depth,Dungeon.branch)<=com.shatteredpixel.shatteredpixeldungeon.routes.RagnarokRoutes.display(b.stoneDepth,b.stoneBranch)))return;for(Mob m:new ArrayList<>(Dungeon.level.mobs))if(m instanceof Grindstone&&b.stones>0){m.destroy();if(m.sprite!=null)m.sprite.killAndErase();b.stones--;}}
}
