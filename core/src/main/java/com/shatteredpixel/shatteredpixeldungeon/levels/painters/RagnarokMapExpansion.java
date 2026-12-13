// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.painters;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RagnarokExtraLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.RoomGraphAPI;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.EmptyRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import java.util.ArrayList;
import java.util.Arrays;

/** Expands the usable map without moving quest rooms, stairs, or scripted cells.
 * The new wing attaches only to an ordinary room, never bypassing a puzzle lock. */
public final class RagnarokMapExpansion {
    private RagnarokMapExpansion() {}
    private static int cell(int x,int y,int w){return x+y*w;}
    private static void line(Level l,int x,int y,int xx,int yy){
        while(x!=xx){l.map[cell(x,y,l.width())]=Terrain.EMPTY;x+=Integer.signum(xx-x);}
        while(y!=yy){l.map[cell(x,y,l.width())]=Terrain.EMPTY;y+=Integer.signum(yy-y);}
        l.map[cell(x,y,l.width())]=Terrain.EMPTY;
    }
    public static boolean append(Level l,ArrayList<Room> rooms,int oldW,int oldH){
        int w=l.width(),h=l.height();
        boolean[] occupied=new boolean[l.length()];
        for(Room r:rooms) for(int y=r.top;y<=r.bottom;y++)for(int x=r.left;x<=r.right;x++)occupied[cell(x,y,w)]=true;
        // Search backwards from the new wing through the unoccupied perimeter.
        int root=cell(oldW+1,oldH+1,w);int[] parent=new int[l.length()];Arrays.fill(parent,-1);
        int[] queue=new int[l.length()];int head=0,tail=0;queue[tail++]=root;parent[root]=root;
        while(head<tail){int at=queue[head++],x=at%w,y=at/w;
            for(int d:new int[]{-1,1,-w,w}){int n=at+d,nx=n%w,ny=n/w;
                if(nx<=0||nx>=w-1||ny<=0||ny>=h-1||Math.abs(nx-x)+Math.abs(ny-y)!=1||occupied[n]||parent[n]!=-1)continue;
                parent[n]=at;queue[tail++]=n;
            }
        }
        int door=-1,approach=-1;
        search: for(Room r:rooms)if(r instanceof StandardRoom&&!((StandardRoom)r).isEntrance()&&!r.isExit()){
            for(int y=r.top;y<=r.bottom;y++)for(int x=r.left;x<=r.right;x++){
                boolean side=x==r.left||x==r.right,top=y==r.top||y==r.bottom;if(side==top)continue;
                int dx=x==r.left?-1:x==r.right?1:0,dy=y==r.top?-1:y==r.bottom?1:0;
                int ax=x+dx,ay=y+dy;if(ax<=0||ay<=0||ax>=w-1||ay>=h-1)continue;
                int a=cell(ax,ay,w),inside=cell(x-dx,y-dy,w),p=cell(x,y,w);
                if(parent[a]==-1||l.map[p]!=Terrain.WALL||(Terrain.flags[l.map[inside]]&Terrain.PASSABLE)==0)continue;
                // Shared walls may belong to a second room even if the outside is blank.
                int owners=0;for(Room q:rooms)if(x>=q.left&&x<=q.right&&y>=q.top&&y<=q.bottom)owners++;
                if(owners!=1)continue;door=p;approach=a;break search;
            }
        }
        if(door<0)return false;
        // Do not leave chasm or random decoration in the new wing.
        for(int y=0;y<h;y++)for(int x=0;x<w;x++)if(x>=oldW||y>=oldH)l.map[cell(x,y,w)]=Terrain.WALL;
        if(l instanceof RagnarokExtraLevel){
            // The inserted floor must not use the old identical-room grid. Fill
            // the three remaining quadrants with independent procedural room graphs.
            for(int i=1;i<4;i++){
                int ox=(i%2)*oldW,oy=(i/2)*oldH;
                RoomGraphAPI graph=RoomGraphAPI.makeSized(Random.Long(),1,oldW,oldH);
                for(int y=1;y<oldH-1;y++)for(int x=1;x<oldW-1;x++){
                    int t=graph.cells[x+y*oldW];
                    if(t!=RoomGraphAPI.WALL)l.map[cell(ox+x,oy+y,w)]=t==RoomGraphAPI.DOOR?Terrain.DOOR:t==RoomGraphAPI.WATER||t==RoomGraphAPI.WILD_WATER?Terrain.WATER:t==RoomGraphAPI.GRASS?Terrain.GRASS:Terrain.EMPTY;
                }
                int ex=ox+graph.entry%oldW,ey=oy+graph.entry/oldW;
                // Approach through the empty quadrant borders, never cross the original rooms.
                if(i==2){line(l,oldW+1,oldH+1,ex,oldH+1);line(l,ex,oldH+1,ex,ey);}
                else{line(l,oldW+1,oldH+1,oldW+1,ey);line(l,oldW+1,ey,ex,ey);}
            }
            l.map[door]=Terrain.DOOR;for(int c=approach;;c=parent[c]){l.map[c]=Terrain.EMPTY;if(c==root)break;}
            return true;
        }
        l.map[door]=Terrain.DOOR;for(int c=approach;;c=parent[c]){l.map[c]=Terrain.EMPTY;if(c==root)break;}
        // L-shaped public spine, with a grid of connected rooms on each side.
        line(l,oldW+1,1,oldW+1,h-2);line(l,1,oldH+1,w-2,oldH+1);
        for(int cy=4;cy<h-3;cy+=7)for(int cx=4;cx<w-3;cx+=7){
            if(cx-3<oldW&&cy-3<oldH)continue;
            EmptyRoom room=new EmptyRoom();room.set(cx-3,cy-3,cx+3,cy+3);
            for(int y=cy-2;y<=cy+2;y++)for(int x=cx-2;x<=cx+2;x++)l.map[cell(x,y,w)]=Terrain.EMPTY;
            if(cx-3>=oldW)line(l,cx,cy,oldW+1,cy);else line(l,cx,cy,cx,oldH+1);
            rooms.add(room);
        }
        return true;
    }
}
