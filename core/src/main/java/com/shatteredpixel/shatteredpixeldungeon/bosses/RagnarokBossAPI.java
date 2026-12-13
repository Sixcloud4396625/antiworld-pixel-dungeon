// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.bosses;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
import com.watabou.utils.Bundle;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.sprites.TenguSprite;
import com.watabou.utils.Random;
import java.util.ArrayList;
/** Shared boss ability primitives. Existing arena phase machines remain authoritative. */
public final class RagnarokBossAPI {
    private RagnarokBossAPI(){}
    public static boolean ready(Mob boss,int interval){return DifficultyAPI.ragnarok()&&boss.isAlive()&&Dungeon.hero!=null&&Dungeon.hero.isAlive()&&boss.alignment==Char.Alignment.ENEMY&&boss.state==boss.HUNTING&&boss.paralysed==0&&++boss.ragnarokTurns%interval==0;}
    public static void announce(String key){GLog.w(Messages.get(RagnarokBossAPI.class,key));}
    public static int count(Mob boss,Class<?> type){int n=0;for(Mob m:Dungeon.level.mobs)if(m.isAlive()&&type.isInstance(m)&&m.ragnarokOwner==boss.id())n++;return n;}
    public static void summon(Mob boss,Mob m,int cell){m.ragnarokOwner=boss.id();m.EXP=0;m.maxLvl=-1;DifficultyAPI.spawn(m,cell);}
    /** Special encounter state machines may use PASSIVE even during a fight. Call only after their own activation check. */
    public static boolean specialReady(Mob boss,int interval){
        return DifficultyAPI.ragnarok() && boss.isAlive() && Dungeon.hero!=null && Dungeon.hero.isAlive()
                && boss.paralysed==0 && ++boss.ragnarokTurns%interval==0;
    }
    public static boolean frost(Mob boss){
        if(!ready(boss,7))return false;
        Level l=Dungeon.level;int radius=Math.min(12,3+boss.ragnarokTurns/7);
        for(int p=0;p<l.length();p++)if(l.insideMap(p)&&l.passable[p]&&!l.solid[p]&&l.distance(boss.pos,p)<=radius&&p!=boss.pos&&l.getTransition(p)==null)
            GameScene.add(Blob.seed(p,4,Freezing.class));
        announce("frost");return true;
    }
    public static boolean fireRing(Mob boss){
        if(!ready(boss,6))return false;
        Level l=Dungeon.level;int radius=2+boss.ragnarokTurns/6%4;
        for(int p=0;p<l.length();p++)if(l.insideMap(p)&&l.passable[p]&&!l.solid[p]&&l.distance(boss.pos,p)==radius&&l.getTransition(p)==null)
            GameScene.add(Blob.seed(p,5,Fire.class));
        announce("fire_ring");return true;
    }
    public static boolean ratSplit(Mob boss){
        if(!DifficultyAPI.ragnarok()||boss.ragnarokSpecial||boss.HP>boss.HT/2)return false;
        ArrayList<Integer> cells=DifficultyAPI.freeCells(boss.pos,3);if(cells.size()<2)return false;
        boss.ragnarokSpecial=true;
        for(int i=0;i<2;i++)summon(boss,new RatEcho(),cells.get(i));
        announce("rat_split");return true;
    }
    public static class RatEcho extends Rat {
        {HP=HT=30;EXP=0;maxLvl=-1;properties.add(Property.BOSS_MINION);}
        @Override public int damageRoll(){return Random.NormalIntRange(4,8);}
        @Override public void rollToDropLoot(){}
    }
    public static boolean eggs(Mob boss){
        if(!specialReady(boss,6)||count(boss,HatchingEgg.class)+count(boss,DinosaurMob.Hatchling.class)>=6)return false;
        ArrayList<Integer> cells=DifficultyAPI.freeCells(boss.pos,4);if(cells.isEmpty())return false;
        HatchingEgg egg=new HatchingEgg();summon(boss,egg,cells.get(0));egg.state=egg.PASSIVE;
        announce("eggs");return true;
    }
    /** Destroying the egg before the timer expires prevents a hatch. */
    public static class HatchingEgg extends Mob {
        private int remaining=4;
        {spriteClass=DinosaurSprite.DinosaurEgg.class;HP=HT=12;EXP=0;maxLvl=-1;state=PASSIVE;properties.add(Property.IMMOVABLE);properties.add(Property.BOSS_MINION);}
        @Override protected boolean act(){
            if(--remaining<=0){int cell=pos;Actor a=Actor.findById(ragnarokOwner);destroy();if(sprite!=null)sprite.killAndErase();
                if(a instanceof Mob&&((Mob)a).isAlive()&&Actor.findChar(cell)==null)summon((Mob)a,new DinosaurMob.Hatchling(),cell);return true;}
            spend(TICK);return true;
        }
        @Override public void rollToDropLoot(){}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("hatch_remaining",remaining);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);remaining=b.getInt("hatch_remaining");}
    }
    public static boolean cage(Mob boss){
        if(!specialReady(boss,9)||count(boss,CageBar.class)>0)return false;
        ArrayList<Integer> cells=DifficultyAPI.freeCells(Dungeon.hero.pos,1);if(cells.isEmpty())return false;
        for(int cell:cells){CageBar bar=new CageBar();summon(boss,bar,cell);bar.state=bar.PASSIVE;}
        announce("cage");return true;
    }
    public static class CageBar extends Mob {
        {spriteClass=DM100Sprite.class;HP=HT=15;EXP=0;maxLvl=-1;state=PASSIVE;properties.add(Property.IMMOVABLE);properties.add(Property.INORGANIC);properties.add(Property.BOSS_MINION);}
        @Override protected boolean act(){Actor a=Actor.findById(ragnarokOwner);if(!(a instanceof Mob)||!((Mob)a).isAlive()){destroy();if(sprite!=null)sprite.killAndErase();return true;}spend(TICK);return true;}
        @Override public void rollToDropLoot(){}
    }
    public static boolean turrets(Mob boss){
        if(!specialReady(boss,10)||count(boss,SiegeTurret.class)>=3)return false;
        ArrayList<Integer> cells=DifficultyAPI.freeCells(boss.pos,7);if(cells.isEmpty())return false;
        summon(boss,new SiegeTurret(),cells.get(0));announce("turrets");return true;
    }
    public static class SiegeTurret extends DM100 {
        {EXP=0;maxLvl=-1;properties.add(Property.IMMOVABLE);properties.add(Property.BOSS_MINION);}
        @Override protected boolean getCloser(int target){return false;}
        @Override protected boolean getFurther(int target){return false;}
        @Override protected boolean act(){Actor a=Actor.findById(ragnarokOwner);if(!(a instanceof Mob)||!((Mob)a).isAlive()){destroy();if(sprite!=null)sprite.killAndErase();return true;}return super.act();}
        @Override public void rollToDropLoot(){}
    }
    public static boolean backup(Mob boss){
        if(!specialReady(boss,8)||count(boss,BackupNode.class)>=2)return false;
        ArrayList<Integer> cells=DifficultyAPI.freeCells(boss.pos,4);if(cells.isEmpty())return false;
        BackupNode node=new BackupNode();summon(boss,node,cells.get(0));node.state=node.PASSIVE;announce("backup");return true;
    }
    public static class BackupNode extends CageBar {
        {HP=HT=24;}
        @Override protected boolean act(){Actor a=Actor.findById(ragnarokOwner);if(a instanceof Mob&&((Mob)a).isAlive()){Mob owner=(Mob)a;owner.HP=Math.min(owner.HT,owner.HP+3);}return super.act();}
    }
    public static boolean invert(Mob boss){
        if(!specialReady(boss,8))return false;
        Char h=Dungeon.hero;
        if(h.buff(Haste.class)!=null){Buff.detach(h,Haste.class);Buff.affect(h,Slow.class,5f);}
        else if(h.buff(Bless.class)!=null){Buff.detach(h,Bless.class);Buff.affect(h,Hex.class,5f);}
        else if(h.buff(Invisibility.class)!=null){Buff.detach(h,Invisibility.class);Buff.affect(h,Blindness.class,5f);}
        else if(h.buff(Adrenaline.class)!=null){Buff.detach(h,Adrenaline.class);Buff.affect(h,Cripple.class,5f);}
        else if(h.buff(Levitation.class)!=null){Buff.detach(h,Levitation.class);Buff.affect(h,Roots.class,5f);}
        else return false;
        announce("invert");return true;
    }
    public static boolean betray(Mob boss){
        if(!specialReady(boss,8))return false;boolean changed=false;
        for(Mob m:new ArrayList<>(Dungeon.level.mobs))if(m.alignment==Char.Alignment.ALLY&&m.isAlive()){
            Buff.affect(m,Betrayed.class,6f);changed=true;
        }
        if(changed)announce("betray");return changed;
    }
    public static class Betrayed extends FlavourBuff {
        @Override public boolean attachTo(Char ch){if(!super.attachTo(ch))return false;if(ch instanceof Mob){ch.alignment=Char.Alignment.ENEMY;((Mob)ch).aggro(Dungeon.hero);}return true;}
        @Override public void detach(){if(target instanceof Mob){target.alignment=Char.Alignment.ALLY;((Mob)target).clearEnemy();}super.detach();}
    }
    public static boolean goo(Goo boss){
        if(boss.getClass()!=Goo.class||!ready(boss,5)||count(boss,Slime.class)>=6)return false;
        ArrayList<Integer> cells=DifficultyAPI.freeCells(boss.pos,4);if(cells.size()<2)return false;
        summon(boss,new Slime(),cells.get(0));summon(boss,new CausticSlime(),cells.get(1));announce("goo");return true;
    }
    public static boolean tengu(Tengu boss){
        if(!DifficultyAPI.ragnarok()||boss.getClass()!=Tengu.class||boss.ragnarokSpecial||boss.HP>boss.HT/2||boss.state!=boss.HUNTING||boss.paralysed>0)return false;
        ArrayList<Integer> cells=DifficultyAPI.freeCells(boss.pos,8);if(cells.size()<2)return false;
        boss.ragnarokSpecial=true;for(int i=0;i<2;i++)summon(boss,new TenguCopy(),cells.get(i));announce("tengu");return true;
    }
    public static boolean tenguProtected(Tengu boss){return DifficultyAPI.ragnarok()&&boss.getClass()==Tengu.class&&Dungeon.level!=null&&Dungeon.level.mobs!=null&&count(boss,TenguCopy.class)>0;}
    public static class TenguCopy extends Mob {
        {spriteClass=TenguSprite.class;HP=HT=40;defenseSkill=15;EXP=0;maxLvl=-1;viewDistance=12;properties.add(Property.BOSS_MINION);}
        @Override public int damageRoll(){return Random.NormalIntRange(6,12);}
        @Override public int attackSkill(Char target){return Dungeon.level.adjacent(pos,target.pos)?10:20;}
        @Override protected boolean canAttack(Char target){return new Ballistica(pos,target.pos,Ballistica.PROJECTILE).collisionPos==target.pos;}
        @Override public void rollToDropLoot(){}
    }
    public static boolean dm(DM300 boss){
        if(boss.getClass()!=DM300.class||!ready(boss,boss.ragnarokSpecial?1:6))return false;
        if(!boss.ragnarokSpecial){boss.ragnarokSpecial=true;announce("dm_warn");return true;}
        boss.ragnarokSpecial=false;Level l=Dungeon.level;
        // Preserve the gate, perimeter, stairs and other special terrain.
        for(int p=0;p<l.length();p++){int x=p%l.width(),y=p/l.width();if(l.distance(boss.pos,p)>2||x<3||x>=l.width()-3||y>=l.height()-3||y<=CavesBossLevel.gate.bottom||l.getTransition(p)!=null)continue;
            if(l.map[p]==Terrain.WALL||l.map[p]==Terrain.WALL_DECO||l.map[p]==Terrain.HIGH_GRASS||l.map[p]==Terrain.FURROWED_GRASS){Level.set(p,Terrain.EMPTY_DECO);GameScene.updateMap(p);}
            Char c=Actor.findChar(p);if(c!=null&&c!=boss&&c.alignment!=boss.alignment)c.damage(Random.NormalIntRange(12,20),boss);
        }
        boss.sprite.burst(0xFF9933,20);Dungeon.observe();return true;
    }
    public static boolean sword(DwarfKing boss){
        if(boss.getClass()!=DwarfKing.class||!ready(boss,5)||new Ballistica(boss.pos,Dungeon.hero.pos,Ballistica.PROJECTILE).collisionPos!=Dungeon.hero.pos)return false;
        announce("sword");boss.attack(Dungeon.hero);boss.ragnarokUntil=boss.ragnarokTurns+3;return true;
    }
    public static boolean activeFist(YogFist fist){
        if(!DifficultyAPI.ragnarok()||fist.ragnarokOwner<0||Dungeon.level==null)return true;
        int first=Integer.MAX_VALUE;for(Mob m:Dungeon.level.mobs)if(m instanceof YogFist&&m.isAlive()&&m.ragnarokOwner==fist.ragnarokOwner)first=Math.min(first,m.id());return fist.id()==first;
    }
    public static boolean allFists(YogDzewa boss){
        ArrayList<Integer> cells=DifficultyAPI.freeCells(boss.pos,10);if(cells.size()<6)return false;
        YogFist[] fists={new YogFist.BurningFist(),new YogFist.SoiledFist(),new YogFist.RottingFist(),new YogFist.RustedFist(),new YogFist.BrightFist(),new YogFist.DarkFist()};
        // The first fist must start outside Yog's immunity radius.
        cells.sort((a,b)->Integer.compare(Dungeon.level.distance(boss.pos,b),Dungeon.level.distance(boss.pos,a)));
        for(int i=0;i<fists.length;i++){YogFist f=fists[i];f.pos=cells.get(i);f.ragnarokOwner=boss.id();GameScene.add(f,4);Dungeon.level.occupyCell(f);}announce("yog");return true;
    }
}
