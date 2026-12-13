// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.SafePathing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.utils.Random;
import com.watabou.utils.PathFinder;
import com.watabou.utils.BArray;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;

/** Shared movement/teleport rules used by the new extracts. */
public final class BetrayerEffects {
    public static final float JUMP_DURATION = 30f;
    private BetrayerEffects() {}
    /** Select among the farthest free passable cells instead of ordinary random teleportation. */
    public static boolean teleportFar(Hero hero, Char target) {
        Level level = Dungeon.level;
        ArrayList<Integer> candidates = new ArrayList<>();
        int farthest = level.distance(hero.pos,target.pos);
        PathFinder.buildDistanceMap(target.pos, BArray.or(level.passable,level.avoid,null));
        for (int p=0; p<level.length(); p++) {
            if (PathFinder.distance[p]==Integer.MAX_VALUE || !level.insideMap(p) || !level.passable[p] || level.pit[p] || p==hero.pos || Actor.findChar(p)!=null || level.getTransition(p)!=null) continue;
            int distance = level.distance(hero.pos,p);
            if (distance < farthest) continue;
            if (distance > farthest) { candidates.clear(); farthest = distance; }
            candidates.add(p);
        }
        while (!candidates.isEmpty()) {
            int cell = candidates.remove(Random.Int(candidates.size()));
            if (ScrollOfTeleportation.teleportToLocation(target, cell) && target.pos==cell) return true;
        }
        return false;
    }
    /** A landing is two tiles in a cardinal/diagonal direction; solid walls cannot be crossed. */
    public static boolean validJump(Hero hero, int from, int to) {
        Level level = Dungeon.level;
        if (!level.insideMap(to) || !level.passable[to] || level.pit[to] || Actor.findCharExcept(to,hero)!=null) return false;
        int w = level.width(), dx=to%w-from%w, dy=to/w-from/w;
        if (!BetrayerRules.twoCellJump(dx,dy)) return false;
        int middle=from+dx/2+(dy/2)*w;
        return level.insideMap(middle) && !level.solid[middle];
    }
    /** Search the graph of legal jumps, not a walking path subsequently stretched to two tiles. */
    public static int nextJump(Hero hero, int goal, boolean approach) {
        Level l=Dungeon.level;
        int origin=hero.pos;
        if (goal==origin || (!approach && l.adjacent(origin,goal))) return -1;
        if (validJump(hero,origin,goal)) return goal;
        boolean[] danger=SafePathing.environmentalHazards(hero);
        int[] first=new int[l.length()]; Arrays.fill(first,-1); first[origin]=origin;
        ArrayDeque<Integer> queue=new ArrayDeque<>(); queue.add(origin);
        while (!queue.isEmpty()) {
            int p=queue.removeFirst();
            if (p!=origin && (p==goal || (approach && l.adjacent(p,goal)))) return first[p];
            for(int dy=-2;dy<=2;dy+=2) for(int dx=-2;dx<=2;dx+=2) {
                if(dx==0&&dy==0)continue;
                int x=p%l.width()+dx,y=p/l.width()+dy;
                if(x<0||x>=l.width()||y<0||y>=l.height())continue;
                int q=x+y*l.width();
                if(first[q]!=-1 || danger[q] || !validJump(hero,p,q))continue;
                if(!(l.visited[q]||l.mapped[q]||hero.fieldOfView[q]))continue;
                first[q]=p==origin?q:first[p]; queue.addLast(q);
            }
        }
        return -1;
    }
}
