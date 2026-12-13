// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

import java.util.Arrays;

/** Dependency-free rules shared by generation and movement, suitable for CLI tests. */
public final class BetrayerRules {
    public static final int EXTRACT_ENERGY=14;
    private static final float[] TIER_SIX={0,1,3,8,15};
    private BetrayerRules() {}
    public static float[] missileTierWeights(float[] nativeWeights, int floorSet, boolean pear, boolean aurelia) {
        float[] weights=Arrays.copyOf(nativeWeights,6);
        int region=Math.max(0,Math.min(TIER_SIX.length-1,floorSet));
        if(pear) weights[0]=Math.max(1,8-region*2);
        if(aurelia) weights[5]=TIER_SIX[region];
        return weights;
    }
    public static float restoreTicket(float allowed, float[] saved, int index) {
        return allowed<=0?0:index<saved.length?Math.max(0,saved[index]):allowed;
    }
    public static boolean twoCellJump(int dx,int dy) {
        return Math.max(Math.abs(dx),Math.abs(dy))==2 && dx%2==0 && dy%2==0;
    }
}
