// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.futhark;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.*;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.watabou.utils.Random;
import java.util.*;
/** Live conversion of the six standard classes. Tainted classes need individual migration adapters. */
public final class FutharkClassChange {
    private FutharkClassChange(){}
    private static final HeroClass[] NORMAL={HeroClass.WARRIOR,HeroClass.MAGE,HeroClass.ROGUE,HeroClass.HUNTRESS,HeroClass.DUELIST,HeroClass.CLERIC};
    public static boolean changed(Hero h){FutharkState s=h.buff(FutharkState.class);return s!=null&&s.classChanged;}
    public static boolean supported(Hero h){return Arrays.asList(NORMAL).contains(h.heroClass)&&!h.belongings.lostInventory()&&!(h.belongings.armor instanceof ClassArmor)&&h.belongings.secondWep==null;}
    private static boolean exclusive(Item i,HeroClass c){switch(c){case MAGE:return i instanceof MagesStaff;case ROGUE:return i instanceof CloakOfShadows;case HUNTRESS:return i instanceof SpiritBow;case CLERIC:return i instanceof HolyTome;case WARRIOR:return i instanceof BrokenSeal;default:return false;}}
    private static void grant(Item i,Hero h){i.identify();if(!i.collect())Dungeon.level.drop(i,h.pos).sprite.drop();}
    public static void change(Hero h){
        com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect(h,FutharkState.class).classChanged=true;
        HeroClass previous=h.heroClass;ArrayList<HeroClass> options=new ArrayList<>(Arrays.asList(NORMAL));options.remove(previous);
        ArrayList<Item> old=new ArrayList<>();for(Item i:h.belongings)if(exclusive(i,previous))old.add(i);
        for(Item i:old){if(i.isEquipped(h)&&i instanceof EquipableItem){i.cursed=false;((EquipableItem)i).doUnequip(h,false,false);}else i.detachAll(h.belongings.backpack);Dungeon.quickslot.clearItem(i);}
        if(previous==HeroClass.WARRIOR&&h.belongings.armor!=null&&h.belongings.armor.checkSeal()!=null)h.belongings.armor.detachSeal();
        ArrayList<LinkedHashMap<Talent,Integer>> learned=new ArrayList<>();for(Map<Talent,Integer> tier:h.talents)learned.add(new LinkedHashMap<>(tier));
        h.heroClass=Random.element(options);h.subClass=HeroSubClass.NONE;h.armorAbility=null;h.metamorphedTalents.clear();h.talents.clear();Talent.initClassTalents(h);
        for(int i=0;i<learned.size()&&i<h.talents.size();i++)for(Map.Entry<Talent,Integer> e:learned.get(i).entrySet())if(e.getValue()>0)h.talents.get(i).put(e.getKey(),e.getValue());
        // Only class-exclusive equipment is replaced; ordinary upgraded gear is retained.
        switch(h.heroClass){case WARRIOR:if(h.belongings.armor!=null&&h.belongings.armor.checkSeal()==null)h.belongings.armor.affixSeal(new BrokenSeal());else grant(new BrokenSeal(),h);break;
            case MAGE:grant(new MagesStaff(new WandOfMagicMissile()),h);break;case ROGUE:grant(new CloakOfShadows(),h);break;case HUNTRESS:grant(new SpiritBow(),h);break;case CLERIC:grant(new HolyTome(),h);break;default:break;}
        h.updateHT(false);if(h.sprite instanceof HeroSprite)((HeroSprite)h.sprite).disguise(h.heroClass);Item.updateQuickslot();
    }
}
