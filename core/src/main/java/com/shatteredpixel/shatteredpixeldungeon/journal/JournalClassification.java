// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.journal;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.food.*;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.*;
import com.shatteredpixel.shatteredpixeldungeon.items.robot.*;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;
import com.shatteredpixel.shatteredpixeldungeon.items.shards.IndorShard;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import java.util.Arrays;
/** Explicit exceptions take precedence over inheritance, which is often only implementation reuse. */
public final class JournalClassification {
    private JournalClassification(){}
    public static Bestiary difficulty(Class<?> c){
        if(c==BonusMobs.Snail.class)return Bestiary.NORMAL_ONLY;
        if(c==BonusMobs.SlimySnail.class||c.getEnclosingClass()==HardMobs.class||c.getEnclosingClass()==Alpha25Mobs.class)return Bestiary.HARD_ONLY;
        return null;
    }
    public static Catalog item(Class<?> c){
        if(c==null)return null;
        if(com.shatteredpixel.shatteredpixeldungeon.items.futhark.FutharkRune.class.isAssignableFrom(c))return Catalog.FUTHARK;
        if(Arrays.asList(Weapon.Enchantment.curses).contains(c))return Catalog.CURSED_ENCHANTMENTS;
        if(Arrays.asList(Armor.Glyph.curses).contains(c))return Catalog.CURSED_GLYPHS;
        if(KingsCrown.class.isAssignableFrom(c)||TengusMask.class.isAssignableFrom(c)||c==DemonMask.class)return Catalog.BOSS_REWARDS;
        if(RemainsItem.class.isAssignableFrom(c))return Catalog.REMAINS;
        if(c==Wine.class||c==Sake.class||c==Kombucha.class||c==SleepyAle.class||c==SpoiledAle.class||c==MushroomMoonshine.class||c==CorruptedLiqueur.class)return Catalog.DRINKS;
        if(RobotPart.class.isAssignableFrom(c)||RobotReward.class.isAssignableFrom(c)||c==WeldingBadge.class||c==SolderingIron.class||c==Cannon.class)return Catalog.COMPONENTS;
        if(IndorShard.class.isAssignableFrom(c)||c==IceShards.class||c==MaskShards.class||c==GlassShard.class||c==ImmortalityShard.class||c==CursedFreedomShard.class||c==com.shatteredpixel.shatteredpixeldungeon.items.heretic.DarknessShard.class)return Catalog.SHARDS;
        if(c==GooBlob.class||c==MetalShard.class||c==LiquidMetal.class||c==ArcaneResin.class||c==com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst.class||c==Honeypot.ShatteredPot.class)return Catalog.INGREDIENTS;
        if(c==Gold.class||c==EnergyCrystal.class)return Catalog.CURRENCY;
        if(Key.class.isAssignableFrom(c))return Catalog.KEYS;
        if(Bag.class.isAssignableFrom(c))return Catalog.CONTAINERS;
        if(com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor.class.isAssignableFrom(c)||c==BrokenSeal.class||c==com.shatteredpixel.shatteredpixeldungeon.items.heretic.AnarchistCookbook.class||c==com.shatteredpixel.shatteredpixeldungeon.items.heretic.PhantomCookbook.class||c==com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow.class||c==com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff.class)return Catalog.CLASS_EQUIPMENT;
        if(c.getPackage()!=null&&c.getPackage().getName().endsWith(".items.quest"))return Catalog.QUEST_ITEMS;
        return null;
    }
    /** Group names use existing region intro keys; empty means no verified regional attribution. */
    public static String region(Class<?> c){
        Class<?> parent=c.getEnclosingClass();
        if(c==PrisonRewardMobs.CrabGnoll.class)return "Sewers";
        if(c==PrisonRewardMobs.HappyClown.class||c==PrisonRewardMobs.EternalSleeper.class)return "Prison";
        if(c==PrisonRewardMobs.PrisonZombie.class)return "City";
        if(c==AncientMobs.InvertedFly.class)return ""; // occurs in two regions
        if(parent==AncientMobs.class)return "ancient_sewers";
        if(c==AncientExpansionMobs.Chimera.class||c==AncientExpansionMobs.Guardian.class||c==AncientExpansionMobs.Necromancer.class||c==AncientExpansionMobs.Statue.class||c==AncientExpansionMobs.Runner.class)return "ancient_prison";
        if(parent==AncientExpansionMobs.class)return "great_mines";
        if(parent==WalkingCityMobs.class||c==WalkingCastleBoss.class)return "walking_city";
        if(parent==ParadiseCityMobs.class||c==ParadiseBetrayer.class)return "paradise_city";
        if(c==AncientDjinn.class)return "enchanted_desert";
        if(parent==DinosaurMob.class||c==BreedingMachine.class||c==HardMobs.RottenEgg.class||c==HardMobs.EggWithinEgg.class)return "dinosaur_caves";
        if(parent==GnomeMobs.class||c==Alpha25Mobs.GnomeMiner.class||c==Alpha25Mobs.FrogRider.class)return "gnome_mines";
        if(parent==ForgeMobs.class||c==IndorBoss.class||c==Alpha25Mobs.SleepingGuardian.class||c==Alpha25Mobs.Polisher.class)return "wish_forge";
        if(parent==ServerMobs.class||c==HardMobs.BackedUpAutomaton.class||c==HardMobs.SqlSpecialist.class)return "server_room";
        if(parent==ShadowMobs.class||c==HardMobs.SleepingDead.class||c==HardMobs.Vampire.class)return "shadow_zone";
        if(parent==TearsMobs.class||c==TearsBosses.King.class||c==Alpha25Mobs.GreaterTriton.class||c==Alpha25Mobs.BubbleMimic.class)return "city_of_tears";
        if(c==TearsBosses.Gardener.class)return "gardeners_tower";
        if(parent==MirrorMobs.class||c==YouBoss.class)return "mirror";
        if(parent==JasgMobs.class)return "jasg";
        if(parent==ReactorMobs.class)return "reactor";
        if(parent==AlienMobs.class||parent==SaucerMobs.class)return "alien";
        if(c==BonusMobs.Snail.class||c==BonusMobs.SlimySnail.class||c==BonusMobs.DrownedRat.class||c==BonusMobs.GnollSkeleton.class||c==BonusMobs.SewageSlime.class)return "settling_tanks";
        if(c==HardMobs.Snowball.class||c==HardMobs.GauntAlbinoRat.class||c==IceGolem.class)return "frozen_sewers";
        if(c==HardMobs.Imp.class||c==HardMobs.Torturer.class||c==Harikoto.class)return "gehenna";
        if(c==Alpha25Mobs.RatGuardsman.class||c==Alpha25Mobs.PaintedRat.class||c==Multirat.class)return "rat_city";
        if(c==HardMobs.Snail.class||c==HardMobs.NightmareAnt.class||c==Goo.class||c==Rat.class||c==Snake.class||c==Gnoll.class||c==Swarm.class||c==Crab.class||c==Slime.class||c==FrozenSlime.class||c==StiffGnoll.class)return "Sewers";
        if(c==HardMobs.GnollConvict.class||c==HardMobs.SleepingGuard.class||c==Tengu.class||c==Skeleton.class||c==Thief.class||c==DM100.class||c==Guard.class||c==Necromancer.class)return "Prison";
        if(c==HardMobs.Piper.class||c==HardMobs.Trumpeter.class||c==DM300.class||c==Bat.class||c==Brute.class||parent==Shaman.class||c==Spinner.class||c==DM200.class)return "Caves";
        if(c==HardMobs.FlamingAssassin.class||c==HardMobs.BeardedElder.class||c==DwarfKing.class||c==Ghoul.class||parent==Elemental.class||c==Warlock.class||c==Monk.class||c==Golem.class)return "City";
        if(c==HardMobs.OrdinaryDemon.class||c==HardMobs.JackInTheBox.class||c==YogDzewa.class||c==RipperDemon.class||c==DemonSpawner.class||c==Succubus.class||c==Eye.class||c==Scorpio.class)return "Halls";
        if(parent==BonusMobs.class)return "pulsating_place";
        if(c==Vanishing.class)return "void";if(c==BarberBoss.class)return "barber_catacombs";
        return "";
    }
    public static String regionTitle(String id){return id.isEmpty()?"":Document.INTROS.pageTitle(Character.isUpperCase(id.charAt(0))?id:"fork_"+id);}

    public static String branch(Class<?> c){
        String region = region(c);
        if (region == null || region.isEmpty()) return "";
        switch (region){
            case "Sewers":
            case "Prison":
            case "Caves":
            case "City":
            case "Halls":
                return "base_dungeon";

            case "frozen_sewers":
            case "gehenna":
                return "alt_branch";

            case "rat_city":
            case "dinosaur_caves":
            case "gnome_mines":
            case "wish_forge":
            case "server_room":
            case "shadow_zone":
            case "city_of_tears":
            case "gardeners_tower":
                return "rat_branch";

            case "mirror":
                return "mirror";

            case "settling_tanks":
            case "pulsating_place":
            case "void":
            case "barber_catacombs":
                return "extra_locations";

            case "alien":
            case "reactor":
                return "alien_branch";

            case "ancient_sewers":
            case "ancient_prison":
            case "great_mines":
            case "walking_city":
            case "paradise_city":
            case "enchanted_desert":
            case "jasg":
                return "forgotten_expanse";
            default:
                return region;
        }
    }
    public static String branchTitle(String id){
        if (id == null || id.isEmpty()) return "";
        return Messages.get(JournalClassification.class, "branch_" + id);
    }
}
