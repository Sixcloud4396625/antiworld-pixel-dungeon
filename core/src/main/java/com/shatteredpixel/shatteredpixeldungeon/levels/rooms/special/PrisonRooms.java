// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.*;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingStone;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.*;
import java.util.*;
import com.watabou.utils.Random;

/** All room geometry lives here, shared by the normal builder and the dev laboratory. */
public final class PrisonRooms {
    private PrisonRooms() {}
    public abstract static class RewardRoom extends SpecialRoom {
        @Override public int minWidth(){return 9;} @Override public int maxWidth(){return 11;}
        @Override public int minHeight(){return 9;} @Override public int maxHeight(){return 11;}
        @Override public boolean canPlaceWater(Point p){return false;}
        @Override public boolean canPlaceGrass(Point p){return false;}
        @Override public boolean canPlaceTrap(Point p){return false;}
        @Override public boolean canPlaceCharacter(Point p,Level l){return false;}
        @Override public boolean canPlaceItem(Point p,Level l){return false;}
        /** Only the cheese pit uses a key. A closed normal door still triggers the pyrotechnic room. */
        public final Door.Type rewardDoorType(){return this instanceof CheesePit?Door.Type.LOCKED:Door.Type.UNLOCKED;}
        protected final void configureDoor(){Door door=entrance();door.type=rewardDoorType();door.lockTypeChanges(true);}
        protected void empty(Level l){Painter.fill(l,this,Terrain.WALL);Painter.fill(l,this,1,Terrain.EMPTY_SP);configureDoor();}
        protected ArrayList<Integer> cells(Level l){ArrayList<Integer> a=new ArrayList<>();for(int y=top+1;y<bottom;y++)for(int x=left+1;x<right;x++)a.add(x+y*l.width());return a;}
    }
    public static class Dump extends RewardRoom {
        @Override public void paint(Level l){empty(l);for(int c:cells(l)){
            if(Random.Int(5)==0){l.map[c]=Terrain.CATACOMB_CRACKED;continue;}
            if(Random.Int(3)==0)continue;
            Item i=Random.Int(3)==0?new ThrowingStone().quantity(1):new Gold().quantity(1);
            if(Random.Int(32)==0){i=Random.Int(2)==0?Generator.randomWeapon(4):Generator.randomArmor(4);i.upgrade(2);}
            l.drop(i,c);
        }
        // Ensure at least one clear interior cell next to the door.
        Point e=entrance();int x=Math.max(left+1,Math.min(right-1,e.x)),y=Math.max(top+1,Math.min(bottom-1,e.y));l.map[x+y*l.width()]=Terrain.EMPTY_SP;
        }
    }
    public static class LongCorridor extends RewardRoom {
        @Override public int minWidth(){return 111;} @Override public int maxWidth(){return 111;}
        @Override public int minHeight(){return 9;} @Override public int maxHeight(){return 9;}
        @Override public int maxConnections(int dir){return dir==TOP||dir==BOTTOM?0:super.maxConnections(dir);}
        @Override public boolean canConnect(Point p){return super.canConnect(p)&&(p.x==left||p.x==right);}
        @Override public void paint(Level l){
            Painter.fill(l,this,Terrain.WALL);Door door=entrance();configureDoor();
            int sign=door.x==left?1:-1, y=door.y;
            for(int i=1;i<=100;i++)Painter.set(l,door.x+sign*i,y,Terrain.EMPTY);
            Food a=food(null),b=food(a.getClass());
            for(int yy=top+1;yy<bottom;yy++)for(int i=101;i<=109;i++){
                int x=door.x+sign*i;Painter.set(l,x,yy,Terrain.EMPTY_SP);
                Item f=((i+yy)%2==0?a:b).duplicate();if(f!=null)l.drop(f.quantity(1),x+yy*l.width());
            }
        }
        private Food food(Class<?> exclude){
            ArrayList<Class<? extends Food>> types=new ArrayList<>();
            for(Class<?> c:Generator.Category.FOOD.classes)if(c!=exclude&&Food.class.isAssignableFrom(c))types.add(c.asSubclass(Food.class));
            Food f=types.isEmpty()?null:Reflection.newInstance(Random.element(types));
            return f==null?new Food():f;
        }
    }
    public static class CheesePit extends RewardRoom {
        @Override public void paint(Level l){empty(l);for(int c:cells(l))l.drop(new RatCheese().quantity(8),c);}
    }
    public static class SpikedPit extends RewardRoom {
        @Override public void paint(Level l){empty(l);for(int c:cells(l)){
            Trap trap=Random.Int(3)==0?new PoisonDartTrap():Random.Int(2)==0?new GrippingTrap():new ExplosiveTrap();
            Painter.set(l,c,Terrain.TRAP);l.setTrap(trap.reveal(),c);
        }}
    }
    public static class Forge extends RewardRoom {
        public boolean taken;
        @Override public void paint(Level l){empty(l);ArrayList<Integer> cells=cells(l);Random.shuffle(cells);Set<Class<?>> used=new HashSet<>();
            for(int j=0;j<36&&used.size()<6;j++){
                Item i=Generator.randomWeapon(j%5);if(i!=null&&used.add(i.getClass())){i.prisonForgeOffer=l.pointToCell(entrance())+1;l.drop(i,cells.remove(0));}
            }
        }
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("prison_forge_taken",taken);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);taken=b.getBoolean("prison_forge_taken");}
    }
    public static class Pyrotechnic extends RewardRoom {
        public boolean lit;
        @Override public void paint(Level l){empty(l);for(int c:cells(l))l.drop(new Bomb(),c);}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("prison_pyro_lit",lit);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);lit=b.getBoolean("prison_pyro_lit");}
    }
    private static ArrayList<Room> rooms(Level l){ArrayList<Room> out=new ArrayList<>();if(l instanceof RegularLevel)out.addAll(((RegularLevel)l).rooms());out.addAll(l.regionalSpecials);return out;}
    private static boolean doorAt(Level l,Room r,int c){return r instanceof SpecialRoom&&((SpecialRoom)r).entrance()!=null&&l.pointToCell(((SpecialRoom)r).entrance())==c;}
    public static boolean cheeseDoor(Level l,int c){for(Room r:rooms(l))if(r instanceof CheesePit&&doorAt(l,r,c))return true;return false;}
    /** Called only after a successful pickup, not while previewing the heap. */
    public static void picked(Level l,int cell,Item item){
        int offer=item.prisonForgeOffer;if(offer==0)return;
        for(Room r:rooms(l))if(r instanceof Forge&&doorAt(l,r,offer-1)){
            Forge f=(Forge)r;item.prisonForgeOffer=0;if(f.taken)return;f.taken=true;
            for(Heap h:new ArrayList<>(l.heaps.valueList()))for(Item other:new ArrayList<>(h.items))
                if(other!=item&&other.prisonForgeOffer==offer)h.remove(other);
            return;
        }
    }
    public static void opened(Level l,int cell){
        for(Room r:rooms(l))if(r instanceof Pyrotechnic&&doorAt(l,r,cell)){
            Pyrotechnic p=(Pyrotechnic)r;if(p.lit)return;p.lit=true;
            for(Heap h:new ArrayList<>(l.heaps.valueList()))if(p.inside(l.cellToPoint(h.pos)))for(Item item:new ArrayList<>(h.items))if(item instanceof Bomb){
                Bomb bomb=(Bomb)item;if(bomb.fuse==null)Actor.addDelayed(bomb.fuse=new Bomb.Fuse().ignite(bomb),2f);
            }
        }
    }
}
