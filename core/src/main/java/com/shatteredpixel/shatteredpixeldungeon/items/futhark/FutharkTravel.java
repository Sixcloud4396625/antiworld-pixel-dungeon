// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.futhark;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.watabou.utils.Random;
import java.util.ArrayList;
/** Use the existing save-and-load transition; random arrival is chosen on the destination map. */
public final class FutharkTravel {
    private FutharkTravel(){}
    public static boolean go(Hero h,RouteRegistry.Floor<Level> dest,boolean random){
        if(dest==null)return false;
        if(Dungeon.depth==dest.address.depth&&Dungeon.branch==dest.address.branch){if(random){int p=arrival(Dungeon.level);if(p>=0){ScrollOfTeleportation.appear(h,p);Dungeon.observe();}}return false;}
        Level.beforeTransition();
        InterlevelScene.returnDepth=dest.address.depth;InterlevelScene.returnBranch=dest.address.branch;
        InterlevelScene.returnPos=-1;InterlevelScene.futharkRandomArrival=random;
        InterlevelScene.mode=InterlevelScene.Mode.RETURN;ShatteredPixelDungeon.switchNoFade(InterlevelScene.class);return true;
    }
    public static int arrival(Level l){ArrayList<Integer> cells=new ArrayList<>();for(int p=0;p<l.length();p++)if(l.insideMap(p)&&!l.invalidHeroPos(p)&&l.passable[p]&&!l.pit[p]&&l.findMob(p)==null&&l.getTransition(p)==null)cells.add(p);return cells.isEmpty()?-1:Random.element(cells);}
}
