// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.trinkets;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.food.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.*;
import java.util.ArrayList;

/** Persistent metabolic and challenge effects plus recipe adapters. */
public final class MinerTrinkets {
    private MinerTrinkets(){}
    public static abstract class Reward extends Trinket {
        protected Reward(int icon){image=ItemSpriteSheet.MINER_REWARD_BASE+6+icon;}
        @Override protected int upgradeEnergyCost(){return RagnarokUpgradeRules.energy(6,2,level());}
        @Override public String statsDesc(){return Messages.get(this,"stats_desc",Math.max(0,buffedLvl()));}
    }
    public static class VLCFA extends Reward {public VLCFA(){super(0);}}
    public static class AdvertisingPoster extends Reward {
        public AdvertisingPoster(){super(1);stackable=true;defaultAction="EAT";}
        @Override public boolean isSimilar(Item i){return super.isSimilar(i)&&level()==i.level();}
        @Override public ArrayList<String> actions(Hero h){ArrayList<String> a=super.actions(h);a.add("EAT");return a;}
        @Override public void execute(Hero h,String a){super.execute(h,a);if("EAT".equals(a)&&h.belongings.contains(this)&&com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedRogueAPI.canEat(h)){detach(h.belongings.backpack);Buff.affect(h,Hunger.class).satisfy(5);h.spendAndNext(1f);}}
    }
    public static class Syrniki extends Reward {public Syrniki(){super(2);}}
    public static class BichPacket extends Reward {
        public BichPacket(){super(3);stackable=true;}
        @Override public boolean isSimilar(Item i){return super.isSimilar(i)&&level()==i.level();}
    }
    public static class CategoryYMeat extends Reward {public CategoryYMeat(){super(4);}}
    public static class Ossification extends Reward {public Ossification(){super(5);}}
    public static class State extends Buff {
        {revivePersists=true;}
        public float concentration,posterTime;
        public int challengeLevels,ossification=-1;
        @Override public boolean act(){spend(TICK);return true;}
        @Override public int icon(){return concentration>0?com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.FURY:com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.NONE;}
        @Override public String iconTextDisplay(){return Math.round(concentration)+"%";}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("concentration",concentration);b.put("poster_time",posterTime);b.put("challenge_levels",challengeLevels);b.put("ossification",ossification);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);concentration=b.getFloat("concentration");posterTime=b.getFloat("poster_time");challengeLevels=b.getInt("challenge_levels");ossification=b.getInt("ossification");}
    }
    public static int rank(Class<? extends Trinket> c){return Trinket.trinketLevel(c);}
    private static int nonnegative(Class<? extends Trinket> c){return Math.max(0,rank(c));}
    public static float damage(Hero h){State s=h.buff(State.class);int l=rank(VLCFA.class);return s==null||l<0?1f:1f+(s.concentration/100f)*(.2f+.2f*l);}
    public static void cleanse(Hero h){State s=h.buff(State.class);if(s!=null)s.concentration=0;}
    public static int health(int value){int l=rank(Ossification.class);return l<0?value:Math.max(1,Math.round(value*(1f+(l>=3?.5f+.1f*(l-3):.1f+.1f*l))));}
    public static int defense(int value){int l=rank(Ossification.class);return l<0?value:Math.round(Math.max(1,value)*(1f+(l>=3?.6f+.15f*(l-3):.1f+.15f*l)));}
    public static float speed(){int l=rank(Ossification.class);return com.shatteredpixel.shatteredpixeldungeon.content.MinerRewardRules.ossificationSpeed(l);}
    public static boolean skeleton(){return rank(Ossification.class)>=3;}
    public static float loot(){return com.shatteredpixel.shatteredpixeldungeon.content.MinerRewardRules.loot(rank(Syrniki.class));}
    public static int score(int value){return Math.round(value*loot());}
    public static boolean meat(Item i){return i instanceof MysteryMeat||i instanceof ChargrilledMeat||i instanceof FrozenCarpaccio||i instanceof StewedMeat;}
    public static float foodFactor(Item i){return meat(i)?com.shatteredpixel.shatteredpixeldungeon.content.MinerRewardRules.meatNutrition(rank(CategoryYMeat.class)):1f;}
    public static float meatDrop(){int l=rank(CategoryYMeat.class);return com.shatteredpixel.shatteredpixeldungeon.content.MinerRewardRules.meatDrop(l);}
    public static int meatCost(){return com.shatteredpixel.shatteredpixeldungeon.content.MinerRewardRules.meatCost(rank(CategoryYMeat.class));}
    public static void turn(Hero h,float time){
        if(h!=Dungeon.hero||Dungeon.level==null||!h.isAlive()||h.belongings==null)return;
        int l=rank(VLCFA.class),p=rank(AdvertisingPoster.class),c=rank(Syrniki.class),o=rank(Ossification.class);
        State s=h.buff(State.class);if(s==null&&l<0&&p<0&&c<0&&o<0)return;
        if(s==null)s=Buff.affect(h,State.class);
        if(l>=0){s.concentration+=time;if(s.concentration>=100){s.concentration=0;h.damage(Math.max(1,Math.round(h.HT*Math.min(1f,.1f+.05f*l))),s);if(h.isAlive())Buff.prolong(h,Blindness.class,5f);}}
        if(!h.isAlive())return;
        if(p>=0){s.posterTime+=time;if(s.posterTime>=com.shatteredpixel.shatteredpixeldungeon.content.MinerRewardRules.posterInterval(p)){s.posterTime=0;ArrayList<Integer> cells=DifficultyAPI.freeCells(h.pos,Math.max(Dungeon.level.width(),Dungeon.level.height()));if(!cells.isEmpty()){AdvertisingPoster copy=new AdvertisingPoster();copy.level(p);Dungeon.level.drop(copy,Random.element(cells)).sprite.drop();}}}
        if(c>s.challengeLevels){ArrayList<Integer> available=new ArrayList<>();for(int mask:Challenges.MASKS)if(!Dungeon.isChallenged(mask))available.add(mask);Random.shuffle(available);int count=com.shatteredpixel.shatteredpixeldungeon.content.MinerRewardRules.newChallenges(c,s.challengeLevels,available.size());for(int i=0;i<count;i++)Dungeon.challenges|=available.get(i);s.challengeLevels=c;}
        if(o!=s.ossification){boolean old=s.ossification>=3;s.ossification=o;h.updateHT(o>=0);if(o>=3){Buff.detach(h,Bleeding.class);Buff.detach(h,Poison.class);}if(old!=(o>=3)&&h.sprite instanceof com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite){((com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite)h.sprite).refreshMinerForm();GameSceneBridge.avatar();}}
    }
    private static final class GameSceneBridge {static void avatar(){com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.updateAvatar();}}
    /** Uses one group of raw meat per finished piece. */
    public static class MeatRecipe extends Recipe {
        @Override public boolean testIngredients(ArrayList<Item> items){if(items.isEmpty())return false;long amount=0;for(Item i:items){if(!(i instanceof MysteryMeat)||TimeEffectsAPI.rotten(i))return false;amount+=i.quantity();}return amount>=meatCost();}
        @Override public int cost(ArrayList<Item> items){return 1;}
        @Override public Item brew(ArrayList<Item> items){if(!testIngredients(items))return null;int needed=meatCost();for(Item i:items){int n=Math.min(needed,i.quantity());i.quantity(i.quantity()-n);needed-=n;}return new StewedMeat();}
        @Override public Item sampleOutput(ArrayList<Item> items){return new StewedMeat();}
    }
    /** Wrapper for a selected normal recipe, with one extra catalyst. No rolls during preview. */
    public static class PacketRecipe extends Recipe {
        private final Recipe recipe;
        public PacketRecipe(Recipe recipe){this.recipe=recipe;}
        public static ArrayList<Item> base(ArrayList<Item> all){ArrayList<Item> result=new ArrayList<>();for(Item i:all)if(!(i instanceof BichPacket))result.add(i);return result;}
        private BichPacket packet(ArrayList<Item> items){for(Item i:items)if(i instanceof BichPacket&&i.quantity()>0)return (BichPacket)i;return null;}
        @Override public boolean testIngredients(ArrayList<Item> items){return packet(items)!=null&&recipe.testIngredients(base(items));}
        @Override public int cost(ArrayList<Item> items){return recipe.cost(base(items));}
        @Override public Item sampleOutput(ArrayList<Item> items){return recipe.sampleOutput(base(items));}
        @Override public Item brew(ArrayList<Item> items){BichPacket p=packet(items);if(p==null||!testIngredients(items))return null;Item output=recipe.brew(base(items));if(output==null)return null;p.quantity(p.quantity()-1);int outcome=com.shatteredpixel.shatteredpixeldungeon.content.MinerRewardRules.packetOutcome(p.level(),Random.Int(100));if(outcome==4){if(output.stackable){output.quantity((int)Math.min(Integer.MAX_VALUE,4L*output.quantity()));}else if(Dungeon.hero!=null){for(int i=0;i<3;i++){Item copy=output.duplicate();if(copy!=null&&!copy.collect())Dungeon.level.drop(copy,Dungeon.hero.pos);}}return output;}BichPacket back=new BichPacket();back.level(p.level());back.quantity(outcome);return back;}
    }
}
