// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.futhark;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.utils.Bundle;

/** Persistent run bonuses and temporary combat modifiers. */
public class FutharkState extends Buff {
    {revivePersists=true;}
    public int power, health, stones, stoneDepth, stoneBranch;
    public boolean classChanged;
    public int[] skipped=new int[4];
    @Override public boolean act(){spend(TICK);return true;}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("power",power);b.put("health",health);b.put("stones",stones);b.put("stoneDepth",stoneDepth);b.put("stoneBranch",stoneBranch);b.put("classChanged",classChanged);b.put("skipped",skipped);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);power=b.getInt("power");health=b.getInt("health");stones=b.getInt("stones");stoneDepth=b.getInt("stoneDepth");stoneBranch=b.getInt("stoneBranch");classChanged=b.getBoolean("classChanged");if(b.contains("skipped")){int[] a=b.getIntArray("skipped");if(a.length==4)skipped=a;}}
    public static int health(Hero h,int base){FutharkState s=h.buff(FutharkState.class);return s==null?base:Math.max(1,(int)Math.min(Integer.MAX_VALUE,Math.round(base*Math.pow(1.2,s.health))));}
    public static int skipped(Hero h,int tier){FutharkState s=h.buff(FutharkState.class);return s==null?0:s.skipped[tier-1];}
    public static int damage(Char target,int damage,Object source){
        if(damage<=0)return damage;
        Hero h=com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;
        if(h==null)return damage;
        double factor=1;
        if(target==h&&h.buff(Exposure.class)!=null)factor*=1.15;
        // Direct and rune-induced damage are attributed to the hero. Environmental damage to the hero counts too.
        if(target==h||source==h||source instanceof com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand||source instanceof FutharkRune||source instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.BloodRain){
            if(h.buff(Fury.class)!=null)factor*=7;
            FutharkState s=h.buff(FutharkState.class);if(target!=h&&s!=null)factor*=Math.pow(1.1,s.power);
        }
        return (int)Math.min(Integer.MAX_VALUE,Math.round(damage*factor));
    }
    public static class Fury extends FlavourBuff {{type=buffType.POSITIVE;} @Override public int icon(){return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.FURY;}}
    public static class Exposure extends FlavourBuff {{type=buffType.NEGATIVE;} @Override public int icon(){return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.VULNERABLE;}}
    public static class Giant extends FlavourBuff {
        {type=buffType.POSITIVE;}
        @Override public int icon(){return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.BLESS;}
        @Override public void detach(){Char c=target;super.detach();if(c instanceof Hero&&com.shatteredpixel.shatteredpixeldungeon.Dungeon.level!=null){((Hero)c).updateHT(false);com.shatteredpixel.shatteredpixeldungeon.content.GiantHeroAPI.grow((Hero)c);}}
    }
}
