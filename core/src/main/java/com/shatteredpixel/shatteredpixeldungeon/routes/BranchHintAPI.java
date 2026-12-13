// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.routes;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.AlienMobs;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
/** Contextual hints use stable route IDs and are persisted as run events. */
public final class BranchHintAPI {
    private BranchHintAPI(){}
    private static void once(String id,String key,Object... args){if(!DifficultyAPI.hard()||RouteGame.context().event("hint."+id))return;RouteGame.recordEvent("hint."+id);GLog.i(Messages.get(BranchHintAPI.class,key,args));}
    private static boolean present(String id){for(LevelTransition t:Dungeon.level.transitions)if(id.equals(t.forkRoute))return true;return false;}
    public static void defeated(String boss){
        if(!DifficultyAPI.hard())return;
        switch(boss){case "goo":if(present(RatCityContent.ENTRY))once("rat","rat");break;
            case "dm300":if(present(TearsContent.ENTER))once("tears","tears");break;
            case "tengu":case "harikoto":once("mask","mask");break;default:break;}
        passages(Dungeon.hero,true);
    }
    public static void turn(Hero h){
        if(!DifficultyAPI.hard()||Dungeon.level==null)return;Level l=Dungeon.level;RouteRegistry.Floor<Level> here=RouteGame.currentFloor();if(here==null)return;
        // The prison and its alternative share this registered boss floor.
        RouteRegistry.Floor<Level> next=RouteGame.floor(Dungeon.depth+1,Dungeon.branch);
        if(next!=null&&"prison.10".equals(next.id))once("levitation","levitation");
        for(Mob m:l.mobs)if(m instanceof AlienMobs.Terminal&&l.distance(h.pos,m.pos)<=3)once("terminal","terminal");
        if(l instanceof com.shatteredpixel.shatteredpixeldungeon.levels.ForgeBossLevel&&((com.shatteredpixel.shatteredpixeldungeon.levels.ForgeBossLevel)l).canOpenDream())once("dream","dream");
        passages(h,false);
    }
    // Advertise real, available entrances, not hypothetical doors.
    private static void passages(Hero h,boolean afterBoss){
        if(h==null||Dungeon.level==null)return;Level l=Dungeon.level;RouteRegistry.Floor<Level> here=RouteGame.currentFloor();if(here==null)return;
        for(LevelTransition t:l.transitions){if(t.forkRoute==null||(!afterBoss&&l.distance(h.pos,t.cell())>3)||!RouteGame.canUse(t.forkRoute))continue;
            if(RatCityContent.ENTRY.equals(t.forkRoute)){once("rat","rat");continue;}
            if(TearsContent.ENTER.equals(t.forkRoute)){once("tears","tears");continue;}
            if(MirrorContent.ENTRY.equals(t.forkRoute)){once("mirror","mirror");continue;}
            for(RouteRegistry.Route r:RouteGame.routesFrom(here.id))if(r.id.equals(t.forkRoute)&&r.direction==RouteRegistry.Direction.DESCEND){
                RouteRegistry.Floor<Level> to=RouteGame.floor(r.to);if(to==null||here.region.equals(to.region)||to.address.branch==here.address.branch&&!r.id.endsWith(".enter"))continue;
                String name=com.shatteredpixel.shatteredpixeldungeon.journal.JournalClassification.regionTitle(to.region);
                if(name==null||name.isEmpty()||Messages.NO_TEXT_FOUND.equals(name))once("route."+r.id,"unknown_passage");
                else once("route."+r.id,"passage",name);
            }
        }
    }
}
