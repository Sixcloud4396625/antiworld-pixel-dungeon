// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

/** Pure balance rules shared by the twelve vampire rewards and their CLI tests. */
public final class VampireGearRules {
    private VampireGearRules() {}
    public static final float TWILIGHT_DURATION=5f, TWILIGHT_SPEED=.7f, TWILIGHT_DAMAGE=.75f;
    public static final float VAMPIRISM_DAMAGE=2f, VAMPIRISM_HEAL=.5f;
    public static final float INFERNAL_CHARGE_PER_TURN=1f;
    public static final int INFERNAL_ABILITY_CHARGE=31, HAND_LIMIT=3;
    public static final float HAND_CHANCE=.15f, WEALTH_DURATION=20f;
    public static final float BOAR_CURSE_CHANCE=.67f, LION_DAMAGE=1.35f, ALLY_DAMAGE=1.25f, ALLY_DR=1.25f, CANDIBOBER_SPEED=1.25f;
    private static final String[] HEROES={"WARRIOR","MAGE","ROGUE","HUNTRESS","DUELIST","CLERIC"};
    /** Rewards follow the standard hero order, from tier six down to tier one. */
    public static String rewardHero(int index,boolean tainted){return (tainted?"TAINTED_":"")+HEROES[index];}
    public static float charge(float previous,float addition){return Math.max(0,Math.min(100,previous+addition));}
    public static int jawBonus(int depth){return Math.max(0,depth-1);}
    public static int stoneMultiplier(int trueLevel){return trueLevel>=15?2:1;}
    public static boolean extraScrollLevel(int trueLevel){return trueLevel>=15;}
    public static int plateGrowth(int hits){return hits/5;}
    public static int wealthBonus(boolean enhanced){return enhanced?3:1;}
}
