// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.*;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.*;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.*;
import java.util.ArrayList;
import java.util.HashSet;

/** Common charged artifact lifecycle. All native upgrades pass through Artifact.canGainLevel. */
public final class MinerArtifacts {
    private MinerArtifacts(){}
    public static abstract class Charged extends Artifact {
        protected Charged(int icon,String action){image=ItemSpriteSheet.MINER_REWARD_BASE+icon;unique=true;levelCap=10;chargeCap=3;charge=3;defaultAction=action;}
        protected int rank(){return Math.max(0,effectiveLevel());}
        protected int stat(long value){return (int)Math.min(Integer.MAX_VALUE,Math.max(0,value));}
        protected boolean ready(Hero h,int cost){return h!=null&&h.isAlive()&&isEquipped(h)&&!curseDisablesEffect()&&charge>=cost;}
        protected void progress(int amount){if(canGainLevel()){exp=(int)Math.min(Integer.MAX_VALUE,(long)exp+amount);if(exp>=Math.min(Integer.MAX_VALUE,8L+2L*rank())){exp=0;upgrade();}}}
        @Override protected void refreshRagnarokLevel(){chargeCap=(int)Math.min(Integer.MAX_VALUE,3L+rank()/2L);}
        @Override public Item upgrade(){if(canGainLevel()){super.upgrade();refreshRagnarokLevel();}return this;}
        @Override public Item level(int value){super.level(value);refreshRagnarokLevel();return this;}
        @Override public ArrayList<String> actions(Hero h){ArrayList<String> a=super.actions(h);if(isEquipped(h)&&defaultAction!=null)a.add(defaultAction);return a;}
        protected void finish(Hero h,int cost){charge-=cost;updateQuickslot();if(h.isAlive())h.spendAndNext(1f);}
        protected void select(Hero h,java.util.function.IntConsumer callback){GameScene.selectCell(new CellSelector.Listener(){public String prompt(){return Messages.get(Charged.class,"prompt");}public void onSelect(Integer cell){if(cell!=null&&Dungeon.level.insideMap(cell)&&Dungeon.level.heroFOV[cell]&&cell!=h.pos)callback.accept(cell);}});}
        @Override public void charge(Hero target,float amount){if(chargeCap>0&&!curseDisablesEffect()&&charge<chargeCap){partialCharge+=Math.max(0,amount);int add=(int)Math.min(chargeCap-(long)charge,Math.floor(partialCharge));charge+=add;partialCharge-=add;updateQuickslot();}}
        @Override protected ArtifactBuff passiveBuff(){return new Recharge();}
        public class Recharge extends ArtifactBuff {public boolean act(){if(!isCursed()&&charge<chargeCap){partialCharge+=rechargeSpeedMultiplier(target)/15f;if(partialCharge>=1){partialCharge-=1;gainNativeCharge();updateQuickslot();}}spend(TICK);return true;}}
    }
    /** Bounded grid ray with reflections, stopping at the first creature hit. */
    public static class HandCannon extends Charged {
        public HandCannon(){super(0,"FIRE");}
        @Override public void execute(Hero h,String action){super.execute(h,action);if(!"FIRE".equals(action)||!ready(h,1))return;select(h,c->{if(!ready(h,1))return;int w=Dungeon.level.width(),origin=h.pos;int dx=c%w-origin%w,dy=c/w-origin/w;double length=Math.hypot(dx,dy),vx=dx/length,vy=dy/length,x=origin%w+.5,y=origin/w+.5;int last=origin,bounces=0;
            if(Random.Float()<Math.max(.05f,.15f-.01f*rank())){for(Char ch:new ArrayList<>(Actor.chars()))if(Dungeon.level.distance(origin,ch.pos)<=2)ch.damage(stat(8L+rank()),this);}
            else for(int i=0;i<Math.min(250,30L+5L*rank());i++){double nx=x+vx*.5,ny=y+vy*.5;int ix=(int)Math.floor(nx),iy=(int)Math.floor(ny);int pos=ix+iy*w;
                if(ix<0||ix>=w||iy<0||iy>=Dungeon.level.height()||Dungeon.level.solid[pos]){boolean flipX=ix<0||ix>=w||Dungeon.level.solid[ix+(int)y*w];boolean flipY=iy<0||iy>=Dungeon.level.height()||Dungeon.level.solid[(int)x+iy*w];if(!flipX&&!flipY){flipX=true;flipY=true;}if(flipX)vx=-vx;if(flipY)vy=-vy;progress(1);if(++bounces>3L+rank()/2L)break;continue;}
                x=nx;y=ny;if(pos==last)continue;last=pos;Char hit=Actor.findChar(pos);if(hit!=null){hit.damage(Random.NormalIntRange(stat(8L+2L*rank()),stat(20L+4L*rank())),this);break;}}
            finish(h,1);});}
    }
    public static class StalngornSling extends Charged {
        public StalngornSling(){super(1,"REPAIR");}
        @Override public ArrayList<String> actions(Hero h){ArrayList<String>a=super.actions(h);if(isEquipped(h))a.add("CREATE");return a;}
        @Override public void execute(Hero h,String a){super.execute(h,a);if("REPAIR".equals(a)&&ready(h,1)){for(Item i:h.belongings)if(i instanceof MissileWeapon)((MissileWeapon)i).minerRepair();finish(h,1);}else if("CREATE".equals(a)&&ready(h,2)){Item i=Generator.random(Generator.Category.MISSILE);if(i!=null){i.level(rank()/4);give(h,i);finish(h,2);}}}
    }
    public static class CharmingRattle extends Charged {
        public CharmingRattle(){super(2,"RATTLE");}
        @Override public void execute(Hero h,String a){super.execute(h,a);if(!"RATTLE".equals(a)||!ready(h,1))return;ArrayList<Char> targets=new ArrayList<>();for(Char ch:Actor.chars())if(ch.alignment==Char.Alignment.ENEMY&&Dungeon.level.distance(h.pos,ch.pos)<=2+rank()/5)targets.add(ch);if(targets.isEmpty())return;Char ch=Random.element(targets);ch.damage(Random.NormalIntRange(stat(2L+rank()),stat(4L+2L*rank())),this);if(ch.isAlive())Buff.prolong(ch,Charm.class,5f+rank()).object=h.id();progress(1);finish(h,1);}
    }
    public static class Pedometer extends Charged {
        private boolean moved;
        private final HashSet<String> visited=new HashSet<>();
        public Pedometer(){super(3,null);chargeCap=10;charge=0;}
        @Override public void charge(Hero h,float amount){}
        @Override protected void refreshRagnarokLevel(){chargeCap=(int)Math.min(Integer.MAX_VALUE,10L+2L*rank());}
        @Override protected ArtifactBuff passiveBuff(){return new Walking();}
        public class Walking extends ArtifactBuff {public boolean act(){if(!isCursed()){if(!moved&&charge>0){charge--;target.HP=(int)Math.min(target.HT,(long)target.HP+1+rank()/5);}updateQuickslot();}moved=false;spend(TICK);return true;}}
        public void step(){
            moved=true;
            if(charge<chargeCap){partialCharge+=1f/Math.max(1,5-rank()/5);if(partialCharge>=1){partialCharge-=1;gainNativeCharge();}}
            else partialCharge=0;
            updateQuickslot();
        }
        public void floor(){if(visited.add(Dungeon.depth+":"+Dungeon.branch))progress(2);}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("moved",moved);b.put("visited",visited.toArray(new String[0]));}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);moved=b.getBoolean("moved");if(b.contains("visited"))java.util.Collections.addAll(visited,b.getStringArray("visited"));}
    }
    public static class SeedLauncher extends Charged {
        private Class<? extends Plant.Seed> seed;
        private int shots;
        private final HashSet<String> types=new HashSet<>();
        public SeedLauncher(){super(4,"SHOOT");}
        @Override public ArrayList<String> actions(Hero h){ArrayList<String>a=super.actions(h);if(isEquipped(h))a.add("LOAD");return a;}
        @Override public String status(){return shots+"/10";}
        @Override public void execute(Hero h,String a){super.execute(h,a);if(!ready(h,0))return;if("LOAD".equals(a)||("SHOOT".equals(a)&&shots<=0)){GameScene.selectItem(new WndBag.ItemSelector(){public String textPrompt(){return Messages.get(SeedLauncher.class,"seed");}public Class<? extends Bag> preferredBag(){return VelvetPouch.class;}public boolean itemSelectable(Item i){return i instanceof Plant.Seed;}public void onSelect(Item i){if(!(i instanceof Plant.Seed)||!ready(h,0))return;seed=i.getClass().asSubclass(Plant.Seed.class);i.detach(h.belongings.backpack);shots=10;updateQuickslot();h.spendAndNext(1f);}});}else if("SHOOT".equals(a)&&shots>0&&seed!=null)select(h,c->{if(!ready(h,0)||shots<=0||Dungeon.level.solid[c]||Dungeon.level.pit[c])return;Plant.Seed s=Reflection.newInstance(seed);if(s!=null&&Dungeon.level.plant(s,c)!=null){shots--;if(types.add(seed.getName())){progress(4);if(types.size()>=8)types.clear();}finish(h,0);}});}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);if(seed!=null)b.put("seed",seed);b.put("shots",shots);b.put("types",types.toArray(new String[0]));}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);if(b.contains("seed")){Class<?> c=b.getClass("seed");if(c!=null&&Plant.Seed.class.isAssignableFrom(c))seed=c.asSubclass(Plant.Seed.class);}shots=b.getInt("shots");if(b.contains("types"))java.util.Collections.addAll(types,b.getStringArray("types"));}
    }
    public static class WeddingDove extends Charged {
        public WeddingDove(){super(5,"FLY");chargeCap=2;charge=2;}
        @Override protected void refreshRagnarokLevel(){chargeCap=(int)Math.min(Integer.MAX_VALUE,2L+rank()/3L);}
        private void bless(Hero h){WeddingBlessing b=Buff.prolong(h,WeddingBlessing.class,10+2f*rank());b.bonus=.1f+.02f*rank();finish(h,1);}
        @Override public void execute(Hero h,String a){super.execute(h,a);if(!"FLY".equals(a)||!ready(h,1))return;if(rank()>=7)select(h,c->{if(ready(h,1)&&ScrollOfTeleportation.teleportToLocation(h,c))bless(h);});else if(ScrollOfTeleportation.teleportChar(h))bless(h);}
        @Override protected ArtifactBuff passiveBuff(){return new DoveRecharge();}
        public class DoveRecharge extends Recharge {public boolean act(){if(!isCursed()&&canGainLevel()&&Random.Int(25)==0)progress(1);return super.act();}}
    }
    public static class WeddingBlessing extends FlavourBuff {
        public float bonus;{type=buffType.POSITIVE;}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("bonus",bonus);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);bonus=b.getFloat("bonus");}
    }
    public static float blessing(Hero h){WeddingBlessing b=h.buff(WeddingBlessing.class);return b==null?1f:1+b.bonus;}
    private static void give(Hero h,Item i){if(!i.collect())Dungeon.level.drop(i,h.pos).sprite.drop();}
    public static void broken(Hero h){if(h==null)return;StalngornSling a=h.belongings.getItem(StalngornSling.class);if(a!=null&&a.ready(h,0))a.progress(3);}
    public static void moved(Hero h){Pedometer a=h.belongings.getItem(Pedometer.class);if(a!=null&&a.ready(h,0))a.step();}
    public static void descend(Hero h){Pedometer a=h.belongings.getItem(Pedometer.class);if(a!=null&&a.ready(h,0))a.floor();}
}
