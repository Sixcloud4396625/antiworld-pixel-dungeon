// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.content.PrisonRewards;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.RegionalRooms;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.watabou.utils.Reflection;
import java.util.Arrays;
/** Actual production room painters, isolated on a developer-only registered map. */
public final class DevTestLevel extends Level {
    @Override public String tilesTex(){return Assets.Environment.TILES_CAVES;}
    @Override public String waterTex(){return Assets.Environment.WATER_CAVES;}
    @Override protected boolean build(){
        setSize(140,104);Arrays.fill(map,Terrain.WALL);
        for(int y=1;y<height()-1;y++)for(int x=1;x<=3;x++)map[x+y*width()]=Terrain.EMPTY;
        int row=2;
        for(int i=0;i<PrisonRewards.ROOMS.length;i++){
            if(i==1)continue;
            int slot=0;
            for(int w=9;w<=11;w++)for(int h=9;h<=11;h++){
                int x=4+slot++*13;
                place(i,x,row+1,w,h);
            }
            row+=14;
        }
        int y=76;
        for(int xx=3;xx<=6;xx++)map[xx+(y+4)*width()]=Terrain.EMPTY;
        place(1,6,y,111,9);
        // Mirrored corridor, entered from the far right through a separate hallway.
        int y2=90;
        for(int xx=3;xx<=120;xx++)map[xx+(y2-1)*width()]=Terrain.EMPTY;
        for(int yy=y2-1;yy<=y2+4;yy++)map[117+yy*width()]=Terrain.EMPTY;
        place(1,6,y2,111,9,true);
        int entry=2+width();map[entry]=Terrain.ENTRANCE;
        LevelTransition t=new LevelTransition(this,entry,LevelTransition.Type.REGULAR_ENTRANCE,1,0,LevelTransition.Type.REGULAR_ENTRANCE);
        transitions.add(t);RouteGame.anchor(RouteGame.bind(this,t,"dev.lab.return"),"entry");
        return true;
    }
    private void place(int index,int x,int y,int w,int h){place(index,x,y,w,h,false);}
    private void place(int index,int x,int y,int w,int h,boolean mirrored){
        SpecialRoom room=Reflection.newInstance(PrisonRewards.ROOMS[index]);
        room.set(x,y,x+w-1,y+h-1);
        int doorX=index==1?(mirrored?x+w-1:x):x+w/2, doorY=index==1?y+4:y;
        room.connected.put(null,new Room.Door(doorX,doorY));regionalSpecials.add(room);
        RegionalRooms.paint(this,room);
        if(index!=1)for(int xx=3;xx<=doorX;xx++)map[xx+(y-1)*width()]=Terrain.EMPTY;
    }
    @Override public Mob createMob(){return null;}
    @Override protected void createMobs(){}
    @Override protected void createItems(){}
    @Override public Actor addRespawner(){return null;}
}
