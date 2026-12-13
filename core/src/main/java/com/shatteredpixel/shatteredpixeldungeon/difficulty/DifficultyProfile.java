// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.difficulty;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress.Difficulty;
/** All numeric run modifiers live here. Hard inherits its established regular-enemy rules. */
public final class DifficultyProfile {
    private DifficultyProfile() {}
    public static float health(Difficulty d) { switch(d){case BABY:return .10f;case EASY:return .90f;case RAGNAROK:return 2f;default:return 1f;} }
    public static float damage(Difficulty d) { switch(d){case BABY:return .05f;case EASY:return .90f;case RAGNAROK:return 2f;default:return 1f;} }
    public static float heroAttack(Difficulty d) { return d==Difficulty.BABY?2f:d==Difficulty.EASY?.99f:1f; }
    public static float heroSpeed(Difficulty d) { return d==Difficulty.EASY?.99f:1f; }
    public static int score(Difficulty d,int base) { if(d==Difficulty.BABY)return 1; int percent=d==Difficulty.EASY?95:d==Difficulty.HARD?130:d==Difficulty.RAGNAROK?222:100; return (int)Math.min(Integer.MAX_VALUE,Math.max(0L,((long)base*percent+50)/100)); }
    public static int minimumChallenges(int current,int[] masks,long seed) { java.util.ArrayList<Integer> choices=new java.util.ArrayList<>(); int count=0; for(int bit:masks){if((current&bit)==0)choices.add(bit);else count++;} java.util.Collections.shuffle(choices,new java.util.Random(seed));for(int bit:choices){if(count>=3)break; current|=bit;count++;}return current; }
}
