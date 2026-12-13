// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.difficulty;

/** Pure level arithmetic. Level limits and physical limits (probabilities, delays) are distinct. */
public final class RagnarokUpgradeRules {
    private RagnarokUpgradeRules() {}

    public static boolean canAdvance(int level, int nativeCap, boolean ragnarok) {
        return level < Integer.MAX_VALUE && (ragnarok || level < nativeCap);
    }
    public static int remaining(int level, int nativeCap, boolean ragnarok) {
        return nonNegative((long)(ragnarok ? Integer.MAX_VALUE : nativeCap) - level);
    }
    public static int nonNegative(long value) {
        return (int)Math.max(0L, Math.min(Integer.MAX_VALUE, value));
    }
    public static int energy(int base, int perLevel, int level) {
        return nonNegative((long)base + (long)perLevel * level);
    }
    public static int progressCost(int base, int perLevel, int level) {
        return Math.max(1, nonNegative((long)base + (long)perLevel * level));
    }
    public static float chance(float value) { return Math.max(0f, Math.min(1f, value)); }
    public static float delay(float value) { return Math.max(1f, value); }
    public static int cloakCapacity(int level) {
        return nonNegative(Math.min(10L, 3L + level) + Math.max(0L, (long)level - 10));
    }
}
