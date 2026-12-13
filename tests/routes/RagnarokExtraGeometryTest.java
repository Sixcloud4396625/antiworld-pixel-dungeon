package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.watabou.utils.Random;
import java.util.ArrayList;
import java.util.Arrays;

/** Engine-independent harness: real geometry, real terrain flags, fake level storage. */
public final class RagnarokExtraGeometryTest {
    private static int checks;
    private static void require(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    public static void main(String[] args){
        Level[] themes={new AncientSewerLevel(),new AncientExpansionLevel(),new WalkingCityLevel(),new ParadiseCityLevel(),new FinalDesertLevel(),new CatacombLevel(),new RatCityLevel(),new ForgeLevel(),new JasgLevel(),new AlienLevel(),new SaucerLevel(),new ReactorLevel(),new CityOfTearsLevel(),new GardenersTowerLevel(),new Level()};
        for(Level theme:themes){
            int[] previous=null;
            for(int seed=0;seed<4;seed++){
                Random.seed(325L+seed);Dungeon.depth=seed%2==0?136:138;
                Level l=new Level();int[] endpoints=RagnarokExtraGeometry.paint(l,theme);
                String label=theme.getClass().getSimpleName()+" seed="+seed;
                require(endpoints[0]!=endpoints[1],label+" different stairs");
                require(RagnarokExtraGeometry.reachable(l,endpoints[0])[endpoints[1]],label+" route");
                ArrayList<Integer> vaults=new ArrayList<>();
                require(RagnarokExtraGeometry.treasuries(l,endpoints[0],endpoints[1],vaults),label+" vault placement");
                boolean[] publicCells=RagnarokExtraGeometry.reachable(l,endpoints[0]);
                require(publicCells[endpoints[1]],label+" route after vaults");
                require(vaults.size()==3,label+" three vaults");
                for(int c:vaults)require(!publicCells[c]&&l.map[c]==Terrain.EMPTY,label+" locked vault");
                int doors=0,free=0;for(int p=0;p<l.length();p++){if(l.map[p]==Terrain.LOCKED_DOOR)doors++;if(publicCells[p]&&(Terrain.flags[l.map[p]]&Terrain.PASSABLE)!=0)free++;}
                require(doors==3&&free>50,label+" locks and key positions");
                require(previous==null||!Arrays.equals(previous,l.map),label+" varied seed");previous=l.map.clone();
            }
        }
        for(int seed=0;seed<40;seed++){
            RoomGraphAPI g=RoomGraphAPI.makeSized(seed,1,16+seed%29,18+seed%21);
            require(g.reachable(g.entry,g.exit,false),"wing path "+seed);
            require(g.w==16+seed%29&&g.h==18+seed%21,"wing dimensions");
        }
        System.out.println("Ragnarok extra geometry: "+checks+" checks passed (isolated level storage)");
    }
}
