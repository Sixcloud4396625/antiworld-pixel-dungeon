// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedRogueAPI;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world.CommunityAPI;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfGigantism;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SkeletonKey;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;
import java.util.*;

/** One actor/HP pool. All voluntary movement and growth use the same footprint rules. */
public final class GiantHeroAPI {
    private GiantHeroAPI() {}
    public static int bonus(Hero h){return RingOfGigantism.bonus(h);}
    public static int desiredSize(Hero h,Level l){return V7Rules.size(bonus(h),l.width(),l.height());}
    public static int size(Hero h,Level l){return h.giantFootprintLevel==l ? Math.min(desiredSize(h,l),Math.max(1,h.giantFootprintSize)) : 1;}
    public static int[] body(Hero h,Level l,int at){return V7Rules.body(l.width(),l.height(),at,size(h,l));}
    public static int distanceTo(Hero h,int cell){Level l=Dungeon.level;return V7Rules.rectangleDistance(l.width(),l.height(),h.pos,size(h,l),cell);}
    public static boolean touches(Hero h,LevelTransition t){if(t==null)return false;for(int c:body(h,Dungeon.level,h.pos))if(t.inside(c))return true;return false;}
    public static int reach(Char a,Char b){Level l=Dungeon.level;if(l==null)return Integer.MAX_VALUE;if(a instanceof Hero||b instanceof Hero){Hero hero=(Hero)(a instanceof Hero?a:b);Char other=hero==a?b:a;int d=Integer.MAX_VALUE;int n=size(hero,l);for(int cell:other instanceof MultiCellBody?((MultiCellBody)other).occupied(l):new int[]{other.pos})d=Math.min(d,V7Rules.rectangleDistance(l.width(),l.height(),hero.pos,n,cell));return d;}int[] aa=a instanceof MultiCellBody?((MultiCellBody)a).occupied(l):new int[]{a.pos};int[] bb=b instanceof MultiCellBody?((MultiCellBody)b).occupied(l):new int[]{b.pos};int d=Integer.MAX_VALUE;for(int x:aa)for(int y:bb)d=Math.min(d,V7Rules.distance(l.width(),x,y));return d;}

    /** Never infer destructibility from SOLID. Preserve special terrain, locks and quest objects. */
    public static boolean breakable(Level l,int c){
        if(!l.insideMap(c)||l.getTransition(c)!=null||CommunityAPI.sealed(l,c)||CommunityAPI.lockedDoor(l,c))return false;
        switch(l.map[c]){
            case Terrain.WALL: case Terrain.WALL_DECO: case Terrain.DOOR: return true;
            default: return false;
        }
    }
    private static int clear(Level l,int[] cells){int n=0;for(int c:cells)if(breakable(l,c)){Level.set(c,Terrain.EMPTY,l);if(!l.solid[c]){for(int y=Math.max(0,c/l.width()-1);y<=Math.min(l.height()-1,c/l.width()+1);y++)for(int x=Math.max(0,c%l.width()-1);x<=Math.min(l.width()-1,c%l.width()+1);x++)l.discoverable[y*l.width()+x]=true;GameScene.updateMap(c);n++;}}return n;}
    private static boolean terrainAllowed(Hero h,Level l,int c,boolean walls){
        if(!l.insideMap(c)||CommunityAPI.sealed(l,c)||(!h.flying&&l.pit[c]))return false;
        if(l.solid[c])return walls&&breakable(l,c);
        return l.passable[c]||l.avoid[c];
    }
    /** Exclude our own occupied cells, but never another actor obscured by our body. */
    private static boolean[] occupiedByOthers(Hero h,Level l){
        boolean[] blocked=new boolean[l.length()];
        for(Char c:Actor.chars())if(c!=h&&c.isAlive()){
            int[] cells=c instanceof MultiCellBody?((MultiCellBody)c).occupied(l):new int[]{c.pos};
            for(int p:cells)if(p>=0&&p<blocked.length)blocked[p]=true;
        }
        return blocked;
    }
    private static boolean valid(Hero h,Level l,int at,int n,boolean walls,boolean[] blocked){
        if(!l.insideMap(at))return false;
        for(int c:V7Rules.body(l.width(),l.height(),at,n))if(!terrainAllowed(h,l,c,walls)||blocked[c])return false;
        return true;
    }
    public static boolean valid(Hero h,int at,boolean auto){Level l=Dungeon.level;return valid(h,l,at,size(h,l),auto,occupiedByOthers(h,l));}
    public static boolean[] routeCells(Hero h,Level l){
        boolean[] blocked=occupiedByOthers(h,l),out=new boolean[l.length()];
        for(int c=0;c<out.length;c++)out[c]=!blocked[c]&&terrainAllowed(h,l,c,true);
        return out;
    }
    /** A low-level giant spends one action breaking the next strip, not the full body every step. */
    public static boolean smash(Hero h,int at){
        Level l=Dungeon.level;if(bonus(h)<=0||bonus(h)>=4||!l.adjacent(h.pos,at)||!valid(h,at,true))return false;
        int n=clear(l,V7Rules.leadingEdge(l.width(),l.height(),h.pos,at,size(h,l)));
        if(n==0)return false;
        Hunger b=h.buff(Hunger.class);if(b!=null)b.affectHunger(-Math.min(3,n));
        Dungeon.observe();return true;
    }
    /** Called exactly once, after native movement vetoes and vertigo choose the actual step. */
    public static boolean beforeMove(Hero h,int at,boolean travelling){
        if(bonus(h)<=0)return true;
        Level l=Dungeon.level;
        if(!travelling){ // teleports/forced moves: contract to a valid landing footprint first
            int n=fit(h,l,at,occupiedByOthers(h,l));
            if(n<1)return false;
            setSize(h,l,n);clear(l,body(h,l,at));return true;
        }
        if(!valid(h,at,bonus(h)>=4))return false;
        if(bonus(h)>=4)clear(l,V7Rules.leadingEdge(l.width(),l.height(),h.pos,at,size(h,l)));
        return true;
    }
    private static void setSize(Hero h,Level l,int n){h.giantFootprintLevel=l;h.giantFootprintSize=n;}
    private static int fit(Hero h,Level l,int at,boolean[] blocked){
        // The footprint at an anchor is nested even near an edge; binary search avoids quadratic retries.
        int lo=1,hi=desiredSize(h,l),best=0;
        while(lo<=hi){int n=lo+(hi-lo)/2;if(valid(h,l,at,n,true,blocked)){best=n;lo=n+1;}else hi=n-1;}
        return best;
    }
    /** On arrival/equip: grow for free, but temporarily fit around protected terrain and living actors. */
    public static void grow(Hero h){
        Level l=Dungeon.level;if(l==null)return;
        if(bonus(h)<=0){setSize(h,l,1);return;}
        int n=fit(h,l,h.pos,occupiedByOthers(h,l));
        setSize(h,l,Math.max(1,n));if(n>1)clear(l,body(h,l,h.pos));
    }
    public static void revealMimics(Hero h,int at){
        Level l=Dungeon.level;for(int c:body(h,l,at)){Char other=Actor.findCharExcept(c,h);if(other instanceof Mimic&&other.alignment==Char.Alignment.NEUTRAL){((Mimic)other).stopHiding();other.alignment=Char.Alignment.ENEMY;}}
    }
    public static void stepped(Hero h,int oldPos){
        int b=bonus(h);if(b<=0)return;Level l=Dungeon.level;
        int oldSize=size(h,l);int[] old=V7Rules.body(l.width(),l.height(),oldPos,oldSize);
        if(oldSize<desiredSize(h,l))grow(h);
        // Native occupyCell already pressed the anchor. Only press newly entered cells once.
        HashSet<Integer> previous=new HashSet<>();for(int c:old)previous.add(c);
        if(!h.flying&&!TaintedRogueAPI.ghost(h))for(int c:body(h,l,h.pos))if(c!=h.pos&&!previous.contains(c)){
            int anchor=h.pos;if(l.traps.get(c)!=null&&l.traps.get(c).active)h.interrupt();l.pressCell(c);if(!h.isAlive()||Dungeon.level!=l||h.pos!=anchor)return;
        }
        if(b>=4)for(Char c:Actor.chars())if(c!=h&&c.isAlive()&&c.alignment==Char.Alignment.ENEMY&&reach(h,c)<=1)c.damage(V7Rules.stepDamage(b),h);
        collect(h);
    }
    public static boolean expandedInventory(Hero h){
        if(h==null||h.belongings==null)return false;
        int bags=0;for(Item i:h.belongings.backpack.items)if(i instanceof com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag)bags++;
        return h.belongings.backpack.capacity()-bags>20||h.belongings.backpack.items.size()-bags>20;
    }
    /** Use native pickup/open hooks (gold, keys, quest items, wealth, etc.), without extra turns. */
    public static void collect(Hero h){
        if(Dungeon.level==null||h.sprite==null||size(h,Dungeon.level)<=1||!h.isAlive()||!TaintedRogueAPI.canInteract(h))return;
        Level l=Dungeon.level;int anchor=h.pos;
        h.giantAutoPickup=true;
        try{
            for(int c:body(h,l,anchor)){
                if(!h.isAlive()||Dungeon.level!=l||h.pos!=anchor)return;
                Heap heap=l.heaps.get(c);if(heap==null||heap.hidden)continue;
                switch(heap.type){
                    case CHEST: heap.open(h);break;
                    case LOCKED_CHEST: case CRYSTAL_CHEST:
                        // Preserve cursed skeleton-key failure and the exact challenge lock ID.
                        SkeletonKey.keyRecharge key=h.buff(SkeletonKey.keyRecharge.class);
                        if(key!=null&&key.isCursed()&&Random.Int(6)!=0)continue;
                        if(!Notes.remove(heap.requiredKey()))continue;
                        SkeletonKey.KeyReplacementTracker tracker=h.buff(SkeletonKey.KeyReplacementTracker.class);
                        if(tracker!=null&&heap.challengeLockId==0){if(heap.type==Heap.Type.LOCKED_CHEST)tracker.processGoldLockOpened();else tracker.processCrystalLockOpened();}
                        GameScene.updateKeyDisplay();heap.open(h);break;
                    case HEAP: break;
                    default: continue; // shops, sealed/red chests and special interactive remains stay manual
                }
                if(!h.isAlive()||l.heaps.get(c)!=heap||heap.type!=Heap.Type.HEAP)continue;
                while(heap.size()>0&&l.heaps.get(c)==heap&&h.isAlive()){
                    Item item=heap.peek();
                    // Leave explicit document/dialogue pickups to the player; never open a stack of modal windows.
                    if(item instanceof ProphecyRecord||item instanceof Amulet||item instanceof TrinketCatalyst||item instanceof Bomb&&((Bomb)item).fuse!=null)break;
                    if(!item.doPickUp(h,c))break;
                    heap.pickUp();
                }
            }
        }finally{h.giantAutoPickup=false;}
    }
    public static void blast(Hero h,int cell,int radius){if(h==null||bonus(h)<=0)return;Level l=Dungeon.level;ArrayList<Integer> a=new ArrayList<>();for(int y=Math.max(1,cell/l.width()-radius);y<=Math.min(l.height()-2,cell/l.width()+radius);y++)for(int x=Math.max(1,cell%l.width()-radius);x<=Math.min(l.width()-2,cell%l.width()+radius);x++)a.add(y*l.width()+x);clear(l,a.stream().mapToInt(Integer::intValue).toArray());}
}
