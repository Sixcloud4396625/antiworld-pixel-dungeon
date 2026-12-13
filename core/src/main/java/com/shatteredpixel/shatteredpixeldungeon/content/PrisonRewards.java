// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.PrisonRewardMobs;
import com.shatteredpixel.shatteredpixeldungeon.journal.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.*;
import com.shatteredpixel.shatteredpixeldungeon.meta.*;

/** Run-snapshot gates; no reward is granted by a dev preview. */
public final class PrisonRewards {
    private PrisonRewards() {}
    public static final String MARK="ancient_chimera";
    public static final Class<? extends SpecialRoom>[] ROOMS=new Class[]{PrisonRooms.Dump.class,PrisonRooms.LongCorridor.class,PrisonRooms.CheesePit.class,PrisonRooms.SpikedPit.class,PrisonRooms.Forge.class,PrisonRooms.Pyrotechnic.class};
    public static final String[] ROOM_IDS={"dump","long_corridor","cheese_pit","spiked_pit","forge","pyrotechnic"};
    public static final String[] MOB_IDS={"crab_gnoll","mad_copy","steel_eagle","happy_clown","eternal_sleeper","prison_zombie"};
    public static String roomId(int i){return "feature.prison_room."+ROOM_IDS[i];}
    public static String mobId(int i){return "feature.prison_mob."+MOB_IDS[i];}
    public static boolean mob(int i){return ContentGame.enabled()&&ContentGame.unlockedForRun(mobId(i));}
    public static boolean room(int i){return ContentGame.enabled()&&ContentGame.unlockedForRun(roomId(i));}
    public static com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob replace(com.shatteredpixel.shatteredpixeldungeon.levels.Level l,com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob original){
        if(original==null||!ContentGame.enabled()||com.shatteredpixel.shatteredpixeldungeon.Dungeon.bossLevel())return original;
        if(mob(5)&&original.getClass()==com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Ghoul.class)return new PrisonRewardMobs.PrisonZombie();
        if(mob(0)&&original.getClass()==com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll.class&&ContentGame.modReplacementRoll("prison.crab")<.15f)return new PrisonRewardMobs.CrabGnoll();
        if(mob(2)&&(l instanceof com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel||l instanceof com.shatteredpixel.shatteredpixeldungeon.levels.GnomeRegularLevel||l instanceof com.shatteredpixel.shatteredpixeldungeon.levels.GnomeMinesLevel||l instanceof com.shatteredpixel.shatteredpixeldungeon.levels.GreatMinesLevel)&&ContentGame.modReplacementRoll("prison.eagle")<.10f)return new PrisonRewardMobs.SteelEagle();
        if(mob(3)&&l instanceof com.shatteredpixel.shatteredpixeldungeon.levels.PrisonLevel&&ContentGame.modReplacementRoll("prison.clown")<.035f)return new PrisonRewardMobs.HappyClown();
        if(mob(4)&&l instanceof com.shatteredpixel.shatteredpixeldungeon.levels.PrisonLevel&&ContentGame.modReplacementRoll("prison.sleeper")<.025f)return new PrisonRewardMobs.EternalSleeper();
        return original;
    }
    public static void register(){
        MetaGame.registerMark(MARK,"boss."+MARK);
        for(int i=0;i<6;i++){
            HeroClass normal=HeroClass.valueOf(VampireGearRules.rewardHero(i,false));
            HeroClass tainted=HeroClass.valueOf(VampireGearRules.rewardHero(i,true));
            MetaGame.registerUnlock(MetaProgress.Unlock.forHeroEvent(roomId(i),"boss."+MARK,normal.name()));
            MetaGame.registerHeroMarkUnlock(roomId(i),MARK,normal);
            MetaGame.registerUnlock(MetaProgress.Unlock.forHeroEvent(mobId(i),"boss."+MARK,tainted.name()));
            MetaGame.registerHeroMarkUnlock(mobId(i),MARK,tainted);
        }
        for(Class<?> c: new Class[]{PrisonRewardMobs.CrabGnoll.class,PrisonRewardMobs.HappyClown.class,PrisonRewardMobs.EternalSleeper.class,PrisonRewardMobs.PrisonZombie.class}) Bestiary.registerFork(Bestiary.REGIONAL,c);
        Bestiary.registerFork(Bestiary.UNIVERSAL,PrisonRewardMobs.SteelEagle.class);
        Bestiary.registerFork(Bestiary.UNIVERSAL,PrisonRewardMobs.MadCopy.class);
        Bestiary.registerFork(Bestiary.UNIVERSAL,PrisonRewardMobs.HostileHand.class);
        Catalog.registerFork(Catalog.KEYS,com.shatteredpixel.shatteredpixeldungeon.items.keys.CheeseKey.class);
    }
}
