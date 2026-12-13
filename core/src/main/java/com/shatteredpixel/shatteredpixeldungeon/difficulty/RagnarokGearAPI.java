// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.difficulty;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.*;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.*;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
/** A weapon has its own wear and coating. Only successful hits spend either resource. */
public final class RagnarokGearAPI {
    public static final int FRESH=125, COATING_HITS=30;
    private RagnarokGearAPI(){}
    private static String msg(String k,Object... a){return Messages.get(RagnarokGearAPI.class,k,a);}
    public static Weapon weapon(Hero h,KindOfWeapon w){
        if(w instanceof SpiritBow.SpiritArrow)return h.belongings.getItem(SpiritBow.class);
        return w instanceof Weapon?(Weapon)w:null;
    }
    public static boolean unusable(Hero h){if(!DifficultyAPI.ragnarok()||h.belongings==null)return false;Weapon w=weapon(h,h.belongings.attackingWeapon());return DifficultyAPI.ragnarok()&&w!=null&&w.ragSharpness<=0;}
    public static void warnDull(){GLog.w(msg("dull"));}
    public static int strength(Hero h){if(!DifficultyAPI.ragnarok()||h.belongings==null)return 0;Weapon w=weapon(h,h.belongings.weapon());return DifficultyAPI.ragnarok()&&w!=null&&w.ragCoatHits>0&&"strength".equals(w.ragCoat)?1:0;}
    public static String describe(Weapon w){return msg("sharpness",w.ragSharpness)+ (w.ragCoatHits>0?"\n"+msg("coated",msg(w.ragCoat),w.ragCoatHits):"");}
    public static void sharpen(Hero h){
        GameScene.selectItem(new WndBag.ItemSelector(){
            @Override public String textPrompt(){return msg("choose_weapon");}
            @Override public boolean itemSelectable(Item i){return i instanceof Weapon;}
            @Override public void onSelect(Item i){if(i instanceof Weapon&&h.isAlive()&&h.belongings.contains(i)){i.ragSharpness=FRESH;Buff.affect(h,Hunger.class).affectHunger(-30);h.spendAndNext(3f);GameScene.updateItemDisplays=true;GLog.i(msg("sharpened"));}}
        });
    }
    private static String kind(Item p){
        if(p instanceof PotionOfStrength)return "strength";
        if(p instanceof PotionOfExperience)return "experience";
        if(p instanceof PotionOfHealing)return "healing";
        if(p instanceof PotionOfLiquidFlame)return "fire";
        if(p instanceof PotionOfToxicGas)return "poison";
        if(p instanceof PotionOfFrost)return "frost";
        if(p instanceof PotionOfParalyticGas)return "paralysis";
        if(p instanceof PotionOfCorrosiveGas)return "corrosion";
        if(p instanceof PotionOfHaste)return "haste";
        if(p instanceof PotionOfInvisibility)return "invisibility";
        if(p instanceof PotionOfLevitation)return "levitation";
        if(p instanceof PotionOfMindVision||p instanceof PotionOfMagicalSight)return "vision";
        if(p instanceof PotionOfPurity||p instanceof PotionOfCleansing)return "cleanse";
        if(p instanceof PotionOfImmobilization)return "roots";
        return null;
    }
    public static void coat(Hero h,Weapon w){
        GameScene.selectItem(new WndBag.ItemSelector(){
            @Override public String textPrompt(){return msg("choose_potion");}
            @Override public boolean itemSelectable(Item i){return i instanceof Potion&&((Potion)i).isKnown()&&kind(i)!=null;}
            @Override public void onSelect(Item i){if(i==null||!itemSelectable(i)||!h.belongings.contains(i)||!h.belongings.contains(w))return;w.ragCoat=kind(i);w.ragCoatHits=COATING_HITS;i.detach(h.belongings.backpack);h.spendAndNext(1f);GameScene.updateItemDisplays=true;}}
        );
    }
    public static int hit(Hero h,KindOfWeapon used,Char target,int damage){
        if(!DifficultyAPI.ragnarok())return damage;
        Weapon w=weapon(h,used);if(w==null)return damage;if(w.ragSharpness<=0)return 0;
        float factor=w.ragSharpness>100?1.25f:w.ragSharpness>75?1f:w.ragSharpness>50?.75f:w.ragSharpness>25?.5f:.25f;
        w.ragSharpness--;
        if(w.ragCoatHits>0){switch(w.ragCoat){
            case "experience":h.earnExp(1,PotionOfExperience.class);break;
            case "healing":h.HP=Math.min(h.HT,h.HP+2);break;
            case "fire":Buff.affect(target,Burning.class).reignite(target,3f);break;
            case "poison":Buff.affect(target,Poison.class).set(3f);break;
            case "frost":Buff.prolong(target,Frost.class,2f);break;
            case "paralysis":Buff.prolong(target,Paralysis.class,1f);break;
            case "corrosion":Buff.affect(target,Corrosion.class).set(3f,1);break;
            case "roots":Buff.prolong(target,Roots.class,3f);break;
            case "haste":Buff.prolong(h,Haste.class,3f);break;
            case "invisibility":Buff.prolong(h,Invisibility.class,3f);break;
            case "levitation":Buff.prolong(h,Levitation.class,3f);break;
            case "vision":Buff.prolong(h,MagicalSight.class,3f);break;
            case "cleanse":Buff.prolong(h,PotionOfCleansing.Cleanse.class,3f);break;
        }if(--w.ragCoatHits==0)w.ragCoat="";}
        GameScene.updateItemDisplays=true;return Math.round(damage*factor);
    }
}
