// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

/** Shared balance formulas, independent of the UI and game engine. */
public final class MinerRewardRules {
    private MinerRewardRules(){}
    public static int meatCost(int level){return (int)Math.min(Integer.MAX_VALUE,1L+Math.max(0,level));}
    public static float meatNutrition(int level){return Math.max(.1f,1-.1f*Math.max(0,level));}
    public static float meatDrop(int level){return level<1?1f:1.15f+.12f*(level-1);}
    public static int posterInterval(int level){return (int)Math.max(5,100L-25L*Math.max(0,level));}
    public static int packetChance(int level){return (int)Math.min(100,10L+10L*Math.max(0,level));}
    /** Returns 4 for recipe multiplication, otherwise the number of replacement packets. */
    public static int packetOutcome(int level,int roll){int chance=packetChance(level);return roll<chance?4:roll<Math.min(100,chance+30)?2:1;}
    public static int newChallenges(int level,int alreadyGranted,int available){return (int)Math.max(0,Math.min((long)level-alreadyGranted,available));}
    public static float ossificationSpeed(int level){return level<0?1f:level<3?1f-.05f*(level+1):Math.max(.15f,.75f-.04f*(level-3));}
    public static float loot(int level){return 1f+.1f*Math.max(0,level);}
}
