// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.util.*;

public final class VampireWeapons {
    private VampireWeapons(){}
    public abstract static class RewardWeapon extends MeleeWeapon {
        protected RewardWeapon(int t,int slot){tier=t;image=ItemSpriteSheet.VAMPIRE_GEAR_BASE+slot;}
        protected void finish(Hero h){float delay=h.isAlive()?h.attackDelay():1f;afterAbilityUsed(h);if(h.isAlive())h.spendAndNext(delay);}
        protected void invalid(){GLog.w(Messages.get(VampireWeapons.class,"invalid_target"));}
    }
    public static class TwilightSword extends RewardWeapon {
        public TwilightSword(){super(6,0);}
        @Override public int proc(Char a,Char d,int damage){if(d.isAlive()&&d.alignment!=a.alignment)Buff.prolong(d,Twilight.class,VampireGearRules.TWILIGHT_DURATION);return super.proc(a,d,damage);}
        @Override public String targetingPrompt(){return Messages.get(this,"prompt");}
        @Override protected void duelistAbility(Hero h,Integer p){
            Char c=VampireGearAPI.enemy(h,p);
            if(c==null||GiantHeroAPI.reach(h,c)>1){invalid();return;}
            beforeAbilityUsed(h,c);h.busy();
            h.sprite.attack(c.pos,()->{
                int old=c.HP;
                if(c.isAlive()&&h.isAlive())h.attack(c,VampireGearRules.VAMPIRISM_DAMAGE,0,Char.INFINITE_ACCURACY);
                int healed=Math.round(Math.max(0,old-Math.max(0,c.HP))*VampireGearRules.VAMPIRISM_HEAL);
                if(h.isAlive()){
                    h.HP=Math.min(h.HT,h.HP+healed);
                    if(!c.isAlive())onAbilityKill(h,c);
                    Invisibility.dispel(h);
                }
                finish(h);
            });
        }
    }
    public static class InfernalDagger extends RewardWeapon {
        public static final String AC_INFERNO="INFERNO";
        private float energy;
        public InfernalDagger(){super(5,1);}
        public void addEnergy(float amount){energy=VampireGearRules.charge(energy,amount);updateQuickslot();}
        @Override public String status(){return (int)energy+"%";}
        @Override public ArrayList<String> actions(Hero h){ArrayList<String> a=super.actions(h);if(isEquipped(h)&&energy>=100)a.add(AC_INFERNO);return a;}
        @Override public String actionName(String a,Hero h){return AC_INFERNO.equals(a)?Messages.get(this,"inferno_action"):super.actionName(a,h);}
        @Override public void execute(Hero h,String a){if(!AC_INFERNO.equals(a)){super.execute(h,a);return;}if(!isEquipped(h)||energy<100)return;GameScene.selectCell(new CellSelector.Listener(){public void onSelect(Integer p){if(p==null)return;Level l=Dungeon.level;if(!isEquipped(h)||energy<100||!VampireGearAPI.visibleCell(h,p)||l.solid[p]||p%l.width()<2||p%l.width()>=l.width()-2||p/l.width()<2||p/l.width()>=l.height()-2){invalid();return;}energy=0;for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){int c=p+dx+dy*l.width();if(!l.solid[c])GameScene.add(Blob.seed(c,18,Inferno.class));}updateQuickslot();h.spendAndNext(1f);}public String prompt(){return Messages.get(InfernalDagger.class,"inferno_prompt");}});}
        @Override protected void duelistAbility(Hero h,Integer p){if(energy>=100)return;beforeAbilityUsed(h,null);addEnergy(VampireGearRules.INFERNAL_ABILITY_CHARGE);finish(h);}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("infernal_energy",energy);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);energy=VampireGearRules.charge(0,b.getFloat("infernal_energy"));}
    }
    public static class DeadHands extends RewardWeapon {
        public DeadHands(){super(4,2);}
        @Override public int proc(Char a,Char d,int damage){if(a instanceof Hero&&d.alignment==Char.Alignment.ENEMY&&Random.Float()<VampireGearRules.HAND_CHANCE){Hero h=(Hero)a;int p=VampireGearAPI.adjacentFree(h,d.pos);if(p>=0)VampireGearAPI.summon(h,p);}return super.proc(a,d,damage);}
        @Override public String targetingPrompt(){return Messages.get(this,"prompt");}
        @Override public boolean useTargeting(){return false;}
        @Override protected void duelistAbility(Hero h,Integer p){
            if(!VampireGearAPI.freeCell(h,p)||VampireGearAPI.hands()>=VampireGearRules.HAND_LIMIT){invalid();return;}
            beforeAbilityUsed(h,null);h.busy();h.sprite.zap(p);
            Item visual=new Item();visual.image=ItemSpriteSheet.VAMPIRE_HAND_PROJECTILE;
            ((MissileSprite)h.sprite.parent.recycle(MissileSprite.class)).reset(h.sprite,p,visual,()->{
                if(h.isAlive())VampireGearAPI.summon(h,p);
                finish(h);
            });
        }
    }
    public static class GoldenCredo extends RewardWeapon {
        public GoldenCredo(){super(3,3);}
        @Override protected void duelistAbility(Hero h,Integer p){beforeAbilityUsed(h,null);Buff.prolong(h,VampireGearAPI.CredoBoost.class,VampireGearRules.WEALTH_DURATION);finish(h);}
    }
    public static class DonkeyJaw extends RewardWeapon {
        public DonkeyJaw(){super(2,4);}
        @Override public int min(int lvl){return super.min(lvl)+VampireGearRules.jawBonus(com.shatteredpixel.shatteredpixeldungeon.routes.RagnarokRoutes.base(Dungeon.depth))/2;}
        @Override public int max(int lvl){return super.max(lvl)+VampireGearRules.jawBonus(com.shatteredpixel.shatteredpixeldungeon.routes.RagnarokRoutes.base(Dungeon.depth));}
        @Override public String targetingPrompt(){return Messages.get(this,"prompt");}
        @Override protected int baseChargeUse(Hero h,Char target){return 2;}
        @Override protected void duelistAbility(Hero h,Integer p){Char last=VampireGearAPI.enemy(h,p);if(last==null||VampireGearAPI.landing(h,last)<0){invalid();return;}List<Char> targets=VampireGearAPI.roomTargets(h,last);beforeAbilityUsed(h,last);h.busy();nextJump(h,targets,0,Dungeon.level);}
        private void nextJump(Hero h,List<Char> targets,int start,Level level){
            if(!h.isAlive()||Dungeon.level!=level){afterAbilityUsed(h);return;}
            for(int i=start;i<targets.size();i++){
                Char c=targets.get(i);if(!c.isAlive()||c.alignment!=Char.Alignment.ENEMY)continue;
                int dest=VampireGearAPI.landing(h,c);if(dest<0)continue;
                final int next=i+1;
                if(dest==h.pos){animateStrike(h,c,targets,next,level);return;}
                h.sprite.jump(h.pos,dest,()->{
                    if(h.isAlive()&&Dungeon.level==level&&VampireGearAPI.freeCell(h,dest)){
                        h.move(dest,false);h.sprite.place(h.pos);Dungeon.observe();GameScene.updateFog();
                        animateStrike(h,c,targets,next,level);
                    }else nextJump(h,targets,next,level);
                });return;
            }
            finish(h);
        }
        private void animateStrike(Hero h,Char c,List<Char> targets,int next,Level level){
            if(!h.isAlive()||Dungeon.level!=level||!c.isAlive()||!h.canAttack(c)){nextJump(h,targets,next,level);return;}
            h.sprite.attack(c.pos,()->{
                if(h.isAlive()&&c.isAlive()&&Dungeon.level==level){h.attack(c,1f,0,Char.INFINITE_ACCURACY);if(!c.isAlive())onAbilityKill(h,c);Invisibility.dispel(h);}
                nextJump(h,targets,next,level);
            });
        }
    }
    public static class BattleStone extends RewardWeapon {
        public BattleStone(){super(1,5);}
        @Override public int min(int lvl){return previewMin(lvl,trueLevel());}
        @Override public int max(int lvl){return previewMax(lvl,trueLevel());}
        public int previewMin(int lvl,int actual){return super.min(lvl)*VampireGearRules.stoneMultiplier(actual);}
        public int previewMax(int lvl,int actual){return super.max(lvl)*VampireGearRules.stoneMultiplier(actual);}
        @Override protected int baseChargeUse(Hero h,Char target){return 3;}
        @Override protected void duelistAbility(Hero h,Integer p){beforeAbilityUsed(h,null);upgrade();finish(h);}
    }
}
