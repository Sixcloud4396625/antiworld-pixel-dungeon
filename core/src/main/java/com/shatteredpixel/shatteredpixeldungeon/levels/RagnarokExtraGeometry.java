// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.DungeonStructureBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.RegionalBuilder;
import com.shatteredpixel.shatteredpixeldungeon.routes.RagnarokRoutes;
import com.watabou.utils.Random;
import java.util.ArrayList;
import java.util.Arrays;

/** Reuses the regional geometry generators, without instantiating scripted rooms,
 * bosses or canonical route anchors on an inserted floor. */
final class RagnarokExtraGeometry {
    private RagnarokExtraGeometry() {}

    static int[] paint(Level l, Level theme) {
        long seed=Random.Long();
        if(theme instanceof FinalDesertLevel){
            int depth=RagnarokRoutes.base(Dungeon.depth);
            boolean crypt=depth==38||depth==39;
            FinalRegionLayout g=new FinalRegionLayout(seed,crypt,true);
            l.viewDistance=crypt?3:12;
            return translate(l,g.w,g.h,g.cells,g.entry,g.exit,new int[]{Terrain.WALL,Terrain.DESERT_SAND,Terrain.FROZEN_DUNE,Terrain.FROZEN_MIRAGE,Terrain.CRYPT_FLOOR,Terrain.CRYPT_SAND});
        }
        if(theme instanceof ParadiseCityLevel){
            SkyIslandGraphAPI g=new SkyIslandGraphAPI(seed,true);
            // The expedition wrapper has no collapsing-cloud state. Stable bridges
            // retain the island geometry without introducing an unimplemented hazard.
            return translate(l,g.w,g.h,g.cells,g.entry,g.exit,new int[]{Terrain.CHASM,Terrain.EMPTY,Terrain.EMPTY,Terrain.EMPTY,Terrain.EMPTY,Terrain.EMPTY});
        }
        if(theme instanceof WalkingCityLevel){
            WalkingCityLayout g=WalkingCityLayout.make(seed,true);
            return translate(l,g.w,g.h,g.cells,g.entry,g.exit,new int[]{Terrain.WALL,Terrain.CITY_STREET,Terrain.CITY_PLAZA,Terrain.CITY_COURT,Terrain.EMPTY,Terrain.DOOR,Terrain.WALL,Terrain.STASIS_WATER,Terrain.STASIS_GRASS,Terrain.WALL_DECO});
        }
        if(theme instanceof AncientExpansionLevel){
            int kind=((AncientExpansionLevel)theme).kind();
            RoomGraphAPI g=RoomGraphAPI.make(seed,kind,true);
            return translate(l,g.w,g.h,g.cells,g.entry,g.exit,new int[]{Terrain.WALL,Terrain.EMPTY,Terrain.EMPTY,Terrain.STASIS_MAGMA,Terrain.STASIS_WATER,Terrain.STASIS_WATER_WILD,Terrain.STASIS_GRASS,Terrain.STASIS_SLUDGE,Terrain.STASIS_SLUDGE_WILD,Terrain.DOOR});
        }
        if(theme instanceof AncientSewerLevel){
            AncientSewerLayout g=AncientSewerLayout.make(seed,false,true);
            return translate(l,g.width,g.height,g.cells,g.entry,g.exit,new int[]{Terrain.WALL,Terrain.EMPTY,Terrain.ANCIENT_BANK_H,Terrain.ANCIENT_BANK_V,Terrain.ANCIENT_WALKWAY,Terrain.STASIS_WATER,Terrain.STASIS_WATER_WILD,Terrain.STASIS_SLUDGE,Terrain.STASIS_SLUDGE_WILD});
        }
        if(theme instanceof CatacombLevel){
            // Four independently generated catacomb sectors, not a repeated map.
            Sector[] sections=new Sector[4];
            for(int i=0;i<4;i++){
                CatacombLayout g=new CatacombLayout(Random.Long());
                sections[i]=new Sector(CatacombLayout.SIZE,CatacombLayout.SIZE,g.entry,g.exit,convert(g.tiles,new int[]{Terrain.WALL,Terrain.EMPTY,Terrain.BARRICADE,Terrain.CATACOMB_CRACKED,Terrain.EMPTY_DECO}));
            }
            return combine(l,sections,Terrain.EMPTY);
        }
        if(theme instanceof ForgeLevel){
            // The native forge is a ring around a circular chasm. Preserve that
            // topology on a doubled map; each workshop has independent dimensions.
            int w=2*ForgeRules.W;l.setSize(w,w);Arrays.fill(l.map,Terrain.WALL);
            for(int y=13;y<w-13;y++)for(int x=13;x<w-13;x++)
                l.map[x+y*w]=ForgeRules.hole(x/2,y/2)?Terrain.CHASM:Terrain.EMPTY;
            for(int at=16;at<w-19;at+=10){
                int span=6+Random.Int(3),depth=8+Random.Int(3);
                for(int i=0;i<span;i++)for(int j=0;j<depth;j++){
                    l.map[at+i+(13-j)*w]=Terrain.EMPTY;l.map[at+i+(w-14+j)*w]=Terrain.EMPTY;
                    l.map[13-j+(at+i)*w]=Terrain.EMPTY;l.map[w-14+j+(at+i)*w]=Terrain.EMPTY;
                }
                int mid=at+span/2;
                l.map[mid+13*w]=Terrain.DOOR;l.map[mid+(w-14)*w]=Terrain.DOOR;
                l.map[13+mid*w]=Terrain.DOOR;l.map[w-14+mid*w]=Terrain.DOOR;
            }
            return new int[]{w/2+(w-16)*w,w/2+16*w};
        }
        if(theme instanceof JasgLevel){
            // Native open snowfield and staggered banks, with the same clear lanes.
            int w=70,h=70;l.setSize(w,h);Arrays.fill(l.map,Terrain.WALL);
            for(int y=2;y<h-2;y++)for(int x=2;x<w-2;x++)l.map[x+y*w]=Random.Int(4)==0?Terrain.EMPTY_DECO:Terrain.EMPTY;
            for(int y=9;y<h-8;y+=8){int offset=Random.Int(3);for(int x=5;x<w-5;x++)
                if((x+offset)%9<3&&Math.abs(x-w/2)>1)l.map[x+y*w]=Terrain.WALL;}
            return new int[]{4+4*w,(w-5)+(h-5)*w};
        }
        if(theme instanceof RatCityLevel){
            Sector[] sections=new Sector[4];
            for(int i=0;i<4;i++){
                RatCityLayout g=RatCityLayout.normal(Random.Long());
                sections[i]=new Sector(g.width,g.height,g.entry,g.exit,convert(g.tiles,new int[]{Terrain.WALL,Terrain.CHASM,Terrain.EMPTY_SP,Terrain.EMPTY,Terrain.BOOKSHELF}));
            }
            return combine(l,sections,Terrain.EMPTY_SP);
        }
        // These are the same shared geometry profiles used by the canonical
        // Alien, Saucer, Reactor, Tears, Garden and Resin generators.
        RegionalBuilder.Profile profile=theme instanceof AlienLevel?RegionalBuilder.Profile.ALIEN:
                theme instanceof SaucerLevel?RegionalBuilder.Profile.SAUCER:
                theme instanceof CityOfTearsLevel?RegionalBuilder.Profile.TEARS:
                theme instanceof GardenersTowerLevel?RegionalBuilder.Profile.GARDEN:
                RegionalBuilder.Profile.RESIN;
        Sector[] sections=new Sector[4];
        for(int i=0;i<4;i++){
            RegionalBuilder.Layout g=theme instanceof ReactorLevel?DungeonStructureBuilder.reactor(Random::Int):DungeonStructureBuilder.build(profile,Random::Int);
            int[] map=new int[g.open.length]; Arrays.fill(map,Terrain.WALL);
            for(int p=0;p<map.length;p++)if(g.open[p])map[p]=Terrain.EMPTY;
            for(int p:g.doors)map[p]=Terrain.DOOR;
            for(int p:g.gardenPools)if(g.open[p])map[p]=Terrain.WATER;
            for(int p:g.gardenHedges)if(g.open[p])map[p]=Terrain.HIGH_GRASS;
            if(theme instanceof AlienLevel)for(int p:g.cover)if(!g.open[p])map[p]=Terrain.ALIEN_SHELF;
            if(theme instanceof SaucerLevel)for(int p:g.cover)if(!g.open[p])map[p]=Terrain.SAUCER_PANEL;
            sections[i]=new Sector(g.width,g.height,g.entry,g.exit,map);
        }
        return combine(l,sections,Terrain.EMPTY);
    }

    private static int[] convert(int[] cells,int[] types){int[] map=new int[cells.length];for(int i=0;i<map.length;i++)map[i]=types[cells[i]];return map;}
    private static int[] translate(Level l,int w,int h,int[] cells,int entry,int exit,int[] types){
        l.setSize(w,h);l.map=convert(cells,types);boundary(l);return new int[]{entry,exit};
    }
    private static final class Sector {
        final int w,h,entry,exit;final int[] map;
        Sector(int w,int h,int entry,int exit,int[] map){this.w=w;this.h=h;this.entry=entry;this.exit=exit;this.map=map;}
    }
    private static int[] combine(Level l,Sector[] parts,int bridge){
        int w=0,h=0;for(Sector s:parts){w=Math.max(w,s.w);h=Math.max(h,s.h);}
        l.setSize(w*2,h*2);Arrays.fill(l.map,Terrain.WALL);
        int[] order={0,1,3,2},entries=new int[4],exits=new int[4];
        for(int i=0;i<4;i++){
            Sector s=parts[i];int ox=i%2*w,oy=i/2*h;
            for(int y=0;y<s.h;y++)System.arraycopy(s.map,y*s.w,l.map,ox+(oy+y)*l.width(),s.w);
            entries[i]=ox+s.entry%s.w+(oy+s.entry/s.w)*l.width();
            exits[i]=ox+s.exit%s.w+(oy+s.exit/s.w)*l.width();
        }
        for(int i=1;i<order.length;i++)connect(l,exits[order[i-1]],entries[order[i]],bridge);
        boundary(l);return new int[]{entries[0],exits[2]};
    }
    private static void connect(Level l,int a,int b,int terrain){
        int x=a%l.width(),y=a/l.width(),tx=b%l.width(),ty=b/l.width();
        while(x!=tx){l.map[x+y*l.width()]=terrain;x+=Integer.signum(tx-x);}
        while(y!=ty){l.map[x+y*l.width()]=terrain;y+=Integer.signum(ty-y);}
        l.map[b]=terrain;
    }
    private static void boundary(Level l){for(int i=0;i<l.length();i++)if(i%l.width()==0||i%l.width()==l.width()-1||i/l.width()==0||i/l.width()==l.height()-1)l.map[i]=Terrain.WALL;}

    /** Accessible without using a key, breaking a wall or falling into a pit. */
    static boolean[] reachable(Level l,int start){
        boolean[] seen=new boolean[l.length()];int[] queue=new int[l.length()];int head=0,tail=0,w=l.width();
        if(start<0||start>=seen.length)return seen;
        seen[start]=true;queue[tail++]=start;
        while(head<tail){int p=queue[head++],x=p%w,y=p/w;
            for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){
                int xx=x+dx,yy=y+dy;if(xx<=0||yy<=0||xx>=w-1||yy>=l.height()-1)continue;
                int n=xx+yy*w,t=l.map[n],f=Terrain.flags[t];
                if(!seen[n]&&((f&Terrain.PASSABLE)!=0||t==Terrain.TRAP||t==Terrain.SECRET_DOOR)&&(f&Terrain.PIT)==0){seen[n]=true;queue[tail++]=n;}
            }
        }
        return seen;
    }

    /** Three independent 5x5 vaults. Reject any placement that blocks the public
     * route or the approach to an earlier vault. Rewards and keys are placed later. */
    static boolean treasuries(Level l,int entry,int exit,ArrayList<Integer> rewards){
        int w=l.width(),h=l.height();boolean[] reserved=new boolean[l.length()];ArrayList<Integer> approaches=new ArrayList<>();
        boolean[] seen=reachable(l,entry);if(!seen[exit])return false;
        for(int count=0;count<3;count++){
            boolean placed=false;
            for(int tries=0;tries<4000&&!placed;tries++){
                int x=3+Random.Int(w-6),y=3+Random.Int(h-6),c=x+y*w,dir=Random.Int(4);
                int dx=dir==0?1:dir==1?-1:0,dy=dir==2?1:dir==3?-1:0;
                int door=c+2*dx+2*dy*w,approach=c+3*dx+3*dy*w;
                if(!seen[approach]||reserved[approach])continue;
                boolean ok=true;int[] old=new int[25];int n=0;
                for(int yy=-2;yy<=2;yy++)for(int xx=-2;xx<=2;xx++){
                    int p=c+xx+yy*w;old[n++]=l.map[p];
                    if(p==entry||p==exit||reserved[p]||approaches.contains(p))ok=false;
                }
                if(!ok)continue;
                for(int yy=-2;yy<=2;yy++)for(int xx=-2;xx<=2;xx++)l.map[c+xx+yy*w]=Math.abs(xx)==2||Math.abs(yy)==2?Terrain.WALL:Terrain.EMPTY;
                l.map[door]=Terrain.LOCKED_DOOR;
                boolean[] after=reachable(l,entry);ok=after[exit]&&after[approach]&&!after[c];
                for(int p:approaches)if(!after[p])ok=false;
                // Do not sever an existing branch outside the new vault footprint.
                if(ok)for(int p=0;p<seen.length;p++)if(seen[p]&&!after[p]
                        &&(Math.abs(p%w-x)>2||Math.abs(p/w-y)>2)){ok=false;break;}
                if(ok){
                    for(int yy=-2;yy<=2;yy++)for(int xx=-2;xx<=2;xx++)reserved[c+xx+yy*w]=true;
                    approaches.add(approach);rewards.add(c);seen=after;placed=true;
                }else{n=0;for(int yy=-2;yy<=2;yy++)for(int xx=-2;xx<=2;xx++)l.map[c+xx+yy*w]=old[n++];}
            }
            if(!placed)return false;
        }
        return true;
    }
}
