package com.shatteredpixel.shatteredpixeldungeon.actors.hero;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.content.GiantHeroAPI;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.*;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.HereticCross;
import com.shatteredpixel.shatteredpixeldungeon.items.heretic.*;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.meta.*;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.*;
import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.LinkedHashSet;
import java.util.Arrays;
import java.util.LinkedHashMap;
/** Shared entry points for the Heretic. Item enchantments are saved with their owner. */
public final class HereticAPI {
    private HereticAPI(){}
    public static final String CROSS="tainted.cleric.cross", KNIFE="tainted.cleric.knife", LIGHT="tainted.cleric.light", SHARD="tainted.cleric.darkness";
    public static boolean isHeretic(Char c){return c instanceof Hero&&((Hero)c).heroClass==HeroClass.TAINTED_CLERIC;}
    public static boolean beggar(Char c){return isHeretic(c)&&((Hero)c).subClass==HeroSubClass.BEGGAR;}
    public static boolean doomed(Hero h){return isHeretic(h)&&h.subClass==HeroSubClass.DOOMED;}
    public static boolean noFood(Item i){return beggar(Dungeon.hero)&&i instanceof Food && !(i instanceof com.shatteredpixel.shatteredpixeldungeon.items.robot.RobotReward);}
    public static void init(Hero h){h.belongings.weapon=new Cudgel();h.belongings.weapon.identify();h.belongings.weapon.activate(h);ClothArmor armor=new ClothArmor();armor.identify();if(!Challenges.isItemBlocked(armor))h.belongings.armor=armor;Food food=new Food();if(!Challenges.isItemBlocked(food))food.collect();new VelvetPouch().collect();Dungeon.LimitedDrops.VELVET_POUCH.drop();new Waterskin().collect();AnarchistCookbook b=new AnarchistCookbook();b.collect();Dungeon.quickslot.setSlot(0,b);}
    public static void talents(ArrayList<LinkedHashMap<Talent,Integer>> tiers){for(Talent t:new Talent[]{Talent.CURSED_CHARMS,Talent.BLIGHT,Talent.BLOOD_FOR_BLOOD})tiers.get(0).put(t,0);for(Talent t:new Talent[]{Talent.BLOODY_LIGHT,Talent.CURSED_PAIN,Talent.EXSANGUINATION})tiers.get(1).put(t,0);}
    public static void spend(Hero h,float time){if(!isHeretic(h))return;AnarchistCookbook b=h.belongings.getItem(AnarchistCookbook.class);if(b!=null)b.recharge(h,time);}
    public static boolean preserve(Item i){return isHeretic(Dungeon.hero)&&Dungeon.hero.hasTalent(Talent.CURSED_PAIN)&&i.cursed;}
    public static boolean cursedEffect(Bundlable e){return e instanceof Weapon.Enchantment&&((Weapon.Enchantment)e).curse()||e instanceof Armor.Glyph&&((Armor.Glyph)e).curse();}
    public static int curses(Item i){int n=0;for(Bundlable e:i.hereticEffects)if(cursedEffect(e))n++;if(i instanceof Weapon&&cursedEffect(((Weapon)i).enchantment))n++;if(i instanceof Armor&&cursedEffect(((Armor)i).glyph))n++;return Math.max(n,i.cursed?1:0);}
    public static int levelBonus(Item i){
        Hero h=Dungeon.hero;
        if(!isHeretic(h)||!i.isEquipped(h))return 0;
        int base=HereticRules.charm(doomed(h)?curses(i):(curses(i)>0?1:0),h.pointsInTalent(Talent.CURSED_CHARMS));
        int rank=doomed(h)?h.pointsInTalent(Talent.PERMANENT_CHARMS):0;
        return HereticRules.charms(base,rank,h.buff(Charms.class)!=null);
    }
    public static float stomachFactor(Char c){return beggar(c)?HereticRules.stomachFactor(((Hero)c).pointsInTalent(Talent.FOREVER_BIG)):1f;}
    /** The original hunger-powered spell keeps the same thresholds, including an enlarged stomach. */
    public static int hungerDamage(Hero h){
        Hunger hunger=h.buff(Hunger.class);
        return hunger!=null&&hunger.isStarving()?Random.NormalIntRange(10,20):hunger!=null&&hunger.isHungry()?Random.NormalIntRange(5,10):Random.NormalIntRange(2,5);
    }
    private static Bundlable unique(Item i,Class<?>[] pool,Object nativeEffect){ArrayList<Class<?>> list=new ArrayList<>(Arrays.asList(pool));for(Bundlable e:i.hereticEffects)list.remove(e.getClass());if(nativeEffect!=null)list.remove(nativeEffect.getClass());if(list.isEmpty())return null;return (Bundlable)Reflection.newInstance(Random.element(list));}
    private static Class<?>[] join(Class<?>[] a,Class<?>[] b,Class<?>[] c){ArrayList<Class<?>> out=new ArrayList<>(Arrays.asList(a));out.addAll(Arrays.asList(b));out.addAll(Arrays.asList(c));return out.toArray(new Class<?>[0]);}
    public static String effectInfo(Item i){if(i.hereticEffects.isEmpty()||!i.cursedKnown)return "";StringBuilder s=new StringBuilder("\n\n");s.append(com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(HereticAPI.class,"effects",curses(i)));for(Bundlable e:i.hereticEffects){s.append("\n");if(e instanceof Weapon.Enchantment)s.append(((Weapon.Enchantment)e).name());else if(e instanceof Armor.Glyph)s.append(((Armor.Glyph)e).name());}return s.toString();}
    public static boolean canCurse(Hero h,Item i){
        if(i==null||i.sanctified()||!(i instanceof EquipableItem||i instanceof com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand))return false;
        if(!doomed(h)||!(i instanceof Weapon||i instanceof Armor))return !i.cursed;
        return true; // duplicates are allowed once the unique pool is exhausted
    }
    private static void addBlessing(Item i,Class<?>[] pool,Object nativeEffect){
        Bundlable e=unique(i,pool,nativeEffect);
        if(e!=null)i.hereticEffects.add(e);
    }
    public static boolean curse(Hero h,Item i){
        if(!canCurse(h,i)||!h.belongings.contains(i))return false;
        if(doomed(h)&&(i instanceof Weapon||i instanceof Armor)){
            Object nativeEffect=i instanceof Weapon?((Weapon)i).enchantment:((Armor)i).glyph;
            Class<?>[] cursePool=i instanceof Weapon?Weapon.Enchantment.curses:Armor.Glyph.curses;
            Class<?>[] goodPool=i instanceof Weapon?join(Weapon.Enchantment.common,Weapon.Enchantment.uncommon,Weapon.Enchantment.rare):join(Armor.Glyph.common,Armor.Glyph.uncommon,Armor.Glyph.rare);
            ArrayList<Class<?>> existing=new ArrayList<>();
            for(Bundlable e:i.hereticEffects)if(cursedEffect(e))existing.add(e.getClass());
            if(nativeEffect instanceof Bundlable&&cursedEffect((Bundlable)nativeEffect))existing.add(nativeEffect.getClass());
            Bundlable c=(Bundlable)Reflection.newInstance(Random.element(HereticRules.curseCandidates(cursePool,existing)));
            if(c==null)return false;
            i.hereticEffects.add(c);
            addBlessing(i,goodPool,nativeEffect); // original guaranteed bonus, while a distinct blessing exists
            if(Random.Float()<HereticRules.enchantChance(h.pointsInTalent(Talent.ENCHANTED)))addBlessing(i,goodPool,nativeEffect);
        }else if(i instanceof Weapon)((Weapon)i).enchant(Weapon.Enchantment.randomCurse());
        else if(i instanceof Armor)((Armor)i).inscribe(Armor.Glyph.randomCurse());
        i.setCursed(i.cursedKnown=true);Item.updateQuickslot();return true;
    }
    private static Bundlable nativeCurse(Item i){
        Bundlable e=i instanceof Weapon?((Weapon)i).enchantment:i instanceof Armor?((Armor)i).glyph:null;
        return cursedEffect(e)?e:null;
    }
    /** A null type denotes an ordinary curse flag without a glyph/enchantment. */
    public static ArrayList<Class<?>> removableCurses(Hero h,Item i){
        ArrayList<Class<?>> types=new ArrayList<>();
        if(!doomed(h)||!h.hasTalent(Talent.LIBERATION)||i==null||i.corrupted()||!h.belongings.contains(i))return types;
        LinkedHashSet<Class<?>> unique=new LinkedHashSet<>();
        Bundlable nativeEffect=nativeCurse(i);if(nativeEffect!=null)unique.add(nativeEffect.getClass());
        for(Bundlable e:i.hereticEffects)if(cursedEffect(e))unique.add(e.getClass());
        types.addAll(unique);if(types.isEmpty()&&i.cursed)types.add(null);
        return types;
    }
    public static String curseName(Item i,Class<?> type){
        if(type==null)return Messages.get(HereticAPI.class,"ordinary_curse");
        Bundlable e=nativeCurse(i);
        if(e==null||e.getClass()!=type){e=null;for(Bundlable x:i.hereticEffects)if(x.getClass()==type&&cursedEffect(x)){e=x;break;}}
        if(e instanceof Weapon.Enchantment)return ((Weapon.Enchantment)e).name();
        if(e instanceof Armor.Glyph)return ((Armor.Glyph)e).name();
        return type.getSimpleName();
    }
    public static boolean liberate(Hero h,Item i,Class<?> type){
        if(!removableCurses(h,i).contains(type))return false;
        if(type!=null){
            Bundlable e=nativeCurse(i);
            if(e!=null&&e.getClass()==type){if(i instanceof Weapon)((Weapon)i).enchant(null);else ((Armor)i).inscribe(null);}
            i.hereticEffects.removeIf(x->x.getClass()==type&&cursedEffect(x));
        }
        boolean remaining=nativeCurse(i)!=null;
        for(Bundlable e:i.hereticEffects)remaining|=cursedEffect(e);
        i.setCursed(remaining);i.cursedKnown=true;Item.updateQuickslot();return true;
    }
    /** Devour is a direct kill (with ordinary death/loot/XP hooks), not an attack roll. */
    public static boolean canDevour(Hero h,Char enemy){
        return beggar(h)&&h.hasTalent(Talent.BEGGAR_DEVOUR)&&enemy instanceof Mob&&enemy.isAlive()&&enemy.alignment==Char.Alignment.ENEMY
                &&!Char.hasProp(enemy,Char.Property.BOSS)&&!Char.hasProp(enemy,Char.Property.MINIBOSS)
                &&!Char.hasProp(enemy,Char.Property.OBJECT)&&GiantHeroAPI.reach(h,enemy)<=1;
    }
    public static boolean devour(Hero h,Char enemy){
        if(!canDevour(h,enemy))return false;
        enemy.HP=0;enemy.die(h);
        // Some ordinary linked mobs intercept die() to remain at 1 HP.
        // Devouring is a removal, not a damage roll: finish those survivors once.
        if(Dungeon.level.mobs.contains(enemy)){enemy.destroy();if(enemy.sprite!=null)enemy.sprite.die();}
        if(h.isAlive())Buff.affect(h,Poison.class).setExactDuration(HereticRules.devourPoison(h.pointsInTalent(Talent.BEGGAR_DEVOUR)));
        return true;
    }
    /** A real RegularLevel room takes precedence. Procedural layouts without room
     * objects use the connected open area, bounded by doors and solid terrain. */
    public static void meatPain(Hero h){
        int rank=h.pointsInTalent(Talent.MEAT_PAIN);Level l=Dungeon.level;
        if(!beggar(h)||rank<=0||l==null||!l.insideMap(h.pos))return;
        Room room=l instanceof RegularLevel?((RegularLevel)l).room(h.pos):null;
        boolean[] area=room==null?roomArea(l,h.pos):null;
        for(Mob m:new ArrayList<>(l.mobs)){
            if(!m.isAlive()||m.alignment!=Char.Alignment.ENEMY||!l.insideMap(m.pos))continue;
            if(room!=null?((RegularLevel)l).room(m.pos)!=room:!area[m.pos])continue;
            // Distinct debuffs per victim and damage event; existing immunities still apply.
            ArrayList<Integer> ids=new ArrayList<>();for(int n=0;n<13;n++)ids.add(n);Random.shuffle(ids);
            for(int n=0;n<Math.min(rank,3)&&m.isAlive();n++)debuff(m,ids.get(n));
        }
    }
    private static boolean door(int t){return t==Terrain.DOOR||t==Terrain.OPEN_DOOR||t==Terrain.LOCKED_DOOR||t==Terrain.CRYSTAL_DOOR||t==Terrain.SECRET_DOOR||t==Terrain.STASIS_DOOR||t==Terrain.RED_DOOR;}
    private static boolean[] roomArea(Level l,int origin){
        boolean[] visited=new boolean[l.length()];ArrayDeque<Integer> pending=new ArrayDeque<>();visited[origin]=true;pending.add(origin);
        int w=l.width();while(!pending.isEmpty()){
            int p=pending.removeFirst();for(int q:new int[]{p-1,p+1,p-w,p+w}){
                if(!l.insideMap(q)||visited[q]||l.solid[q]||l.pit[q]||door(l.map[q]))continue;
                visited[q]=true;pending.addLast(q);
            }
        }return visited;
    }
    public static float duration(Buff b){return beggar(Dungeon.hero)&&b.type==Buff.buffType.NEGATIVE?1.2f:1;}
    public static int bonusDamage(Hero h){return isHeretic(h)&&h.buff(BloodyLight.class)!=null?2:0;}
    public static float loot(Char c){Hero h=Dungeon.hero;if(!isHeretic(h)||h.buff(CursedLuck.class)==null)return 1;int cursed = 0, negative = 0;for(Item i:h.belongings)if(curses(i)>0)cursed++;for(Buff b:c.buffs())if(b.type==Buff.buffType.NEGATIVE)negative++;return HereticRules.loot(cursed,negative,h.pointsInTalent(Talent.BLIGHT));}
    public static void hit(Hero h,Char enemy){if(enemy==null||!enemy.isAlive())return;if(beggar(h)){int n=Random.Int(13),m=(n+1+Random.Int(12))%13;debuff(enemy,n);debuff(enemy,m);}if(isHeretic(h)&&h.pointsInTalent(Talent.BLIGHT)>=3&&h.buff(CursedLuck.class)!=null&&Random.Float()<.25f)debuff(enemy,Random.Int(13));if((isHeretic(h)||h.heroClass==HeroClass.CLERIC)&&MetaGame.isUnlocked(LIGHT)&&Random.Float()<.04f)Buff.affect(enemy,Bleeding.class).set(3);}
    public static void debuff(Char c,int id){switch(id){case 0:Buff.prolong(c,Weakness.class,8);break;case 1:Buff.prolong(c,Vulnerable.class,8);break;case 2:Buff.prolong(c,Blindness.class,5);break;case 3:Buff.prolong(c,Slow.class,5);break;case 4:Buff.prolong(c,Paralysis.class,3);break;case 5:Buff.prolong(c,Hex.class,8);break;case 6:Buff.affect(c,Poison.class).set(5);break;case 7:Buff.affect(c,Bleeding.class).set(4);break;case 8:Buff.affect(c,Doom.class);break;case 9:Buff.prolong(c,AlchemistEffects.BurningCold.class,8);Buff.affect(c,AlchemistEffects.ColdTicker.class);break;case 10:Buff.prolong(c,AlchemistEffects.Dying.class,8);break;case 11:Buff.affect(c,Corrosion.class).set(4,2);break;default:Buff.prolong(c,Cripple.class,5);}}
    private static float durationFactor(){return beggar(Dungeon.hero)?1.2f:1;}
    public static void hurt(Hero h){if(!isHeretic(h)||!h.isAlive()||Random.Float()>=HereticRules.bloodChance(h.pointsInTalent(Talent.BLOOD_FOR_BLOOD)))return;switch(Random.Int(7)){case 0:Buff.prolong(h,Adrenaline.class,7);break;case 1:Buff.prolong(h,Bless.class,7);break;case 2:Buff.prolong(h,Haste.class,7);break;case 3:Buff.prolong(h,Invisibility.class,7);break;case 4:Buff.prolong(h,MindVision.class,7);break;case 5:Buff.affect(h,Barrier.class).incShield(5);break;default:Buff.prolong(h,Recharging.class,7);}}
    public static class Charms extends FlavourBuff{{type=buffType.POSITIVE;} @Override public int icon(){return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.UPGRADE;}}
    public static class BloodyLight extends FlavourBuff{{type=buffType.POSITIVE;} @Override public int icon(){return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.WEAPON;}}
    public static class CursedLuck extends Buff {private int left=20, ticks=0;{type=buffType.POSITIVE;}@Override public int icon(){return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.HEX;} public void reset(){left=20;ticks=0;}@Override public boolean act(){if(!target.isAlive()||left<=0){detach();return true;}left--;if(++ticks%3==0)target.damage(1,this);spend(TICK);if(left<=0)detach();return true;}@Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("left",left);b.put("ticks",ticks);}@Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);left=b.getInt("left");ticks=b.getInt("ticks");}}
    public static void register(){String[] ids={CROSS,KNIFE,LIGHT,SHARD},boss={"tengu","harikoto","yog","you"};int[] icons={ItemSpriteSheet.CROSS,ItemSpriteSheet.HERETIC_KNIFE,ItemSpriteSheet.POWERFUL_LIGHT,ItemSpriteSheet.DARKNESS_SHARD};for(int i=0;i<ids.length;i++){MetaGame.registerUnlock(MetaProgress.Unlock.forHeroEvent(ids[i],"boss."+boss[i],HeroClass.TAINTED_CLERIC.name()));Alpha71.ICONS.put(ids[i],icons[i]);}ContentGame.registerItem("item.heretic_cross",Generator.Category.MIS_T4,HereticCross.class,CROSS,3,c->true);ContentGame.registerItem("item.heretic_knife",Generator.Category.WEP_T3,HereticKnife.class,KNIFE,3,c->true);ContentGame.registerItem("item.darkness_shard",Generator.Category.FOOD,DarknessShard.class,SHARD,3,c->true);ContentGame.registerCraftedItem("item.anarchist_book",AnarchistCookbook.class);}
}
