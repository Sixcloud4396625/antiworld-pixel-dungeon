// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.*;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.VampireWeapons;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;
import java.util.*;

/** Central equipment hooks. Effects are derived from actual equipped gear, not permanent hero mutations. */
public final class VampireGearAPI {
    private VampireGearAPI(){}
    private static boolean wears(Hero h,Class<?> type){return h!=null&&h.belongings!=null&&type.isInstance(h.belongings.armor());}
    private static boolean boostedAlly(Char c){return c instanceof Mob&&c!=Dungeon.hero&&c.alignment==Char.Alignment.ALLY&&wears(Dungeon.hero,VampireArmors.EmperorCloak.class);}
    public static float attackFactor(Char c){
        float f=c.buff(Twilight.class)!=null?VampireGearRules.TWILIGHT_DAMAGE:1f;
        if(c instanceof Hero&&wears((Hero)c,VampireArmors.LionSkin.class))f*=VampireGearRules.LION_DAMAGE;
        if(boostedAlly(c))f*=VampireGearRules.ALLY_DAMAGE;
        return f;
    }
    public static float defenseFactor(Char c){return boostedAlly(c)?VampireGearRules.ALLY_DR:1f;}
    public static float speedFactor(Char c){return c.buff(Twilight.class)!=null?VampireGearRules.TWILIGHT_SPEED:1f;}
    public static void hurt(Hero h){if(wears(h,VampireArmors.StalngornPlate.class))((VampireArmors.StalngornPlate)h.belongings.armor()).receivedDamage();}
    public static boolean gasImmune(Hero h,Class<?> effect){
        if(!wears(h,VampireArmors.GasMask.class)||effect==null)return false;
        return ToxicGas.class.isAssignableFrom(effect)||CorrosiveGas.class.isAssignableFrom(effect)||ConfusionGas.class.isAssignableFrom(effect)||ParalyticGas.class.isAssignableFrom(effect)||StenchGas.class.isAssignableFrom(effect)||IndorGas.class.isAssignableFrom(effect)
                ||HydrogenSulfide.class.isAssignableFrom(effect)||GuardianSmog.class.isAssignableFrom(effect)||BonusBlobs.WhiteCloud.class.isAssignableFrom(effect);
    }
    private static boolean credo(Char c){if(!(c instanceof Hero))return false;Hero h=(Hero)c;return h.belongings!=null&&(h.belongings.weapon() instanceof VampireWeapons.GoldenCredo||h.belongings.secondWep() instanceof VampireWeapons.GoldenCredo);}
    public static int wealth(Char c){return !credo(c)||c.buff(MagicImmune.class)!=null?0:VampireGearRules.wealthBonus(c.buff(CredoBoost.class)!=null);}
    public static class CredoBoost extends FlavourBuff {
        {type=buffType.POSITIVE;}
        @Override public int icon(){return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.TIME;}
    }
    public static void charge(Hero h,float turns){
        if(turns<=0||h.belongings==null)return;
        if(h.belongings.weapon() instanceof VampireWeapons.InfernalDagger)((VampireWeapons.InfernalDagger)h.belongings.weapon()).addEnergy(turns*VampireGearRules.INFERNAL_CHARGE_PER_TURN);
        if(h.belongings.secondWep() instanceof VampireWeapons.InfernalDagger&&h.belongings.secondWep()!=h.belongings.weapon())((VampireWeapons.InfernalDagger)h.belongings.secondWep()).addEnergy(turns*VampireGearRules.INFERNAL_CHARGE_PER_TURN);
    }
    public static void scrollBonus(Hero h,Item item,boolean extraStone,boolean preserve){
        if(extraStone)item.level(item.trueLevel()+1);
        if(!preserve&&wears(h,VampireArmors.BoarSkin.class)&&hasCurse(item)&&Random.Float()<VampireGearRules.BOAR_CURSE_CHANCE)ScrollOfRemoveCurse.uncurse(h,item);
    }
    private static boolean hasCurse(Item item){return item.cursed || (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon && ((com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon)item).hasCurseEnchant()) || (item instanceof Armor && ((Armor)item).hasCurseGlyph());}
    public static boolean visibleCell(Hero h,int p){Level l=Dungeon.level;return l!=null&&p>=0&&p<l.length()&&l.heroFOV[p];}
    public static boolean freeCell(Hero h,int p){Level l=Dungeon.level;return visibleCell(h,p)&&l.passable[p]&&!l.solid[p]&&!l.pit[p]&&Actor.findChar(p)==null;}
    public static Char enemy(Hero h,int p){Char c=visibleCell(h,p)?Actor.findChar(p):null;return c!=null&&c!=h&&c.isAlive()&&c.invisible==0&&c.alignment==Char.Alignment.ENEMY&&!h.isCharmedBy(c)?c:null;}
    public static int hands(){int count=0;for(Mob m:Dungeon.level.mobs)if(m instanceof DeadHand&&m.isAlive()&&m.alignment==Char.Alignment.ALLY)count++;return count;}
    public static boolean summon(Hero h,int p){if(!freeCell(h,p)||hands()>=VampireGearRules.HAND_LIMIT)return false;DeadHand m=new DeadHand();m.pos=p;GameScene.add(m);Dungeon.level.occupyCell(m);Bestiary.setSeen(DeadHand.class);return true;}
    public static int adjacentFree(Hero h,int center){Level l=Dungeon.level;for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){int x=center%l.width()+dx,y=center/l.width()+dy;if((dx==0&&dy==0)||x<0||y<0||x>=l.width()||y>=l.height())continue;int p=x+y*l.width();if(freeCell(h,p))return p;}return -1;}
    public static int landing(Hero h,Char target){if(GiantHeroAPI.reach(h,target)<=1)return h.pos;Level l=Dungeon.level;int best=-1,dist=Integer.MAX_VALUE;for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){int x=target.pos%l.width()+dx,y=target.pos/l.width()+dy;if((dx==0&&dy==0)||x<0||y<0||x>=l.width()||y>=l.height())continue;int p=x+y*l.width();if(freeCell(h,p)&&GiantHeroAPI.valid(h,p,false)&&new com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica(h.pos,p,com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica.STOP_SOLID|com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica.STOP_TARGET).collisionPos==p&&l.distance(h.pos,p)<dist){best=p;dist=l.distance(h.pos,p);}}return best;}
    /** Native rectangular rooms take precedence; special levels have no shared Room model. */
    public static List<Char> roomTargets(Hero h,Char last){
        Level l=Dungeon.level;Room room=l instanceof RegularLevel?((RegularLevel)l).room(last.pos):null;
        ArrayList<Char> result=new ArrayList<>();
        for(Char c:Actor.chars())if(c!=last&&c!=h&&c.alignment==Char.Alignment.ENEMY&&c.isAlive()&&c.invisible==0&&!h.isCharmedBy(c)&&visibleCell(h,c.pos)&&(room==null||room.inside(l.cellToPoint(c.pos))))result.add(c);
        result.sort(Comparator.comparingInt(c->l.distance(h.pos,c.pos)));result.add(last);return result;
    }
}
