// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.difficulty;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.food.*;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
/** Saved game-time clock. Off-floor food still ages; soaking requires an active wet tile. */
public final class TimeEffectsAPI {
    public static final float ROT_TIME=300, SOAK_TIME=3;
    private static float clock;
    private TimeEffectsAPI(){}
    public static float now(){return clock;}
    public static void reset(){clock=0;}
    public static void store(com.watabou.utils.Bundle b){b.put("apd_food_clock",clock);}
    public static void restore(com.watabou.utils.Bundle b){clock=b.getFloat("apd_food_clock");}
    public static boolean perishable(Item i){return i.getClass()==MysteryMeat.class||i instanceof Potion;}
    public static boolean soakable(Item i){return i.getClass()==Food.class||i instanceof SmallRation||i instanceof SupplyRation||i instanceof MeatPie;}
    public static boolean rotten(Item i){return i.getClass()==MysteryMeat.class&&DifficultyAPI.aging()&&clock-i.timeBirth>=ROT_TIME;}
    public static boolean canMerge(Item a,Item b){return (!soakable(a)||a.timeWet==b.timeWet)&&(!DifficultyAPI.aging()||!perishable(a)||a.timeBirth==b.timeBirth);}
    public static float foodFactor(Item i){return (rotten(i)?.5f:i.timeWet>=SOAK_TIME?.6f:1f)*com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MinerTrinkets.foodFactor(i);}
    public static boolean rawForbidden(Item i){return DifficultyAPI.ragnarok()&&i.getClass()==MysteryMeat.class;}
    public static int potionStage(Item i){return DifficultyAPI.aging()?Math.max(0,Math.min(2,(int)((clock-i.timeBirth)/500))):0;}
    public static float duration(Item i,float base,boolean harmful){return harmful?base*(1f+.1f*potionStage(i)):Math.max(1f,base-2f*potionStage(i));}
    public static String foodName(Item i,String name){return rotten(i)?Messages.get(TimeEffectsAPI.class,"rotten",name):i.timeWet>=SOAK_TIME?Messages.get(TimeEffectsAPI.class,"soggy",name):name;}
    public static void advance(Hero hero,float time){
        if(time<=0||Dungeon.level==null)return;
        clock+=time;
        for(Item i:hero.belongings)if(i.timeWet<SOAK_TIME)i.timeWet=0;
        for(Heap heap:Dungeon.level.heaps.valueList()){
            boolean wet=heap.type==Heap.Type.HEAP&&Dungeon.level.water[heap.pos];
            for(Item i:heap.items)if(soakable(i)&&i.timeWet<SOAK_TIME)i.timeWet=wet?Math.min(SOAK_TIME,i.timeWet+time):0;
        }
        GameScene.updateItemDisplays=true;
    }
}
