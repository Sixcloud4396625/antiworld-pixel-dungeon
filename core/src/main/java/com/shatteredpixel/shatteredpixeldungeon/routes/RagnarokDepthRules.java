// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.routes;

/** Original floor IDs remain stable. An inserted floor has its own save/RNG/key address. */
public final class RagnarokDepthRules {
    private RagnarokDepthRules() {}
    public static final int EXTRA_OFFSET = 100;
    public static boolean extra(int depth) { return depth > EXTRA_OFFSET && depth <= EXTRA_OFFSET + 40; }
    public static int base(int depth) { return extra(depth) ? depth - EXTRA_OFFSET : depth; }
    public static int before(int depth) { return base(depth) + EXTRA_OFFSET; }
    public static int visible(int depth, int origin) {
        int local = base(depth) - origin + 1;
        return local * 2 - (extra(depth) ? 1 : 0);
    }
    public static boolean linear(int from, int fromBranch, int to, int toBranch, boolean ascending) {
        return fromBranch == toBranch && to == from + (ascending ? -1 : 1);
    }
}
