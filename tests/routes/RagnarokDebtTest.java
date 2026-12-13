import com.shatteredpixel.shatteredpixeldungeon.routes.RagnarokDepthRules;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import java.util.ArrayDeque;
public final class RagnarokDebtTest {
    private static int checks;
    private static void require(boolean ok,String what){checks++;if(!ok)throw new AssertionError(what);}
    private static boolean connected(AncientSewerLayout l){boolean[] seen=new boolean[l.cells.length];ArrayDeque<Integer> q=new ArrayDeque<>();q.add(l.entry);seen[l.entry]=true;while(!q.isEmpty()){int p=q.remove();if(p==l.exit)return true;for(int n:new int[]{p-1,p+1,p-l.width,p+l.width})if(n>=0&&n<seen.length&&!seen[n]&&l.cells[n]!=AncientSewerLayout.WALL){seen[n]=true;q.add(n);}}return false;}
    public static void main(String[] args){
        for(int i=1;i<=40;i++){int e=RagnarokDepthRules.before(i);require(RagnarokDepthRules.extra(e)&&RagnarokDepthRules.base(e)==i,"unique extra address");require(RagnarokDepthRules.visible(i,1)==2*i&&RagnarokDepthRules.visible(e,1)==2*i-1,"visible depth");}
        for(int seed=0;seed<12;seed++){
            for(int kind=0;kind<3;kind++){RoomGraphAPI a=RoomGraphAPI.make(seed,kind),b=RoomGraphAPI.make(seed,kind,true);require(b.w==a.w*2&&b.h==a.h*2,"room dimensions");require(b.reachable(b.entry,b.exit,false),"room route");}
            for(boolean arena:new boolean[]{false,true}){AncientSewerLayout a=AncientSewerLayout.make(seed,arena),b=AncientSewerLayout.make(seed,arena,true);require(b.width==a.width*2&&b.height==a.height*2,"sewer dimensions");require(connected(b),"sewer route");}
            WalkingCityLayout a=WalkingCityLayout.make(seed),b=WalkingCityLayout.make(seed,true);require(b.w==a.w*2&&b.h==a.h*2,"city dimensions");require(b.reachable()[b.exit],"city route");
            SkyIslandGraphAPI sky=new SkyIslandGraphAPI(seed,true);boolean[] walk=new boolean[sky.cells.length];for(int i=0;i<walk.length;i++)walk[i]=sky.cells[i]!=SkyIslandGraphAPI.VOID;require(sky.w==130&&sky.h==130,"sky dimensions");require(SkyIslandGraphAPI.reachable(sky.w,sky.h,sky.entry,sky.exit,walk),"sky route");
        }
        for(int seed=0;seed<3;seed++)for(boolean crypt:new boolean[]{false,true}){FinalRegionLayout l=new FinalRegionLayout(seed,crypt,true);require(l.w==800&&l.h==800,"final dimensions");require(l.distance()>=0,"final route");}
        System.out.println("Ragnarok depth / layout: "+checks+" checks passed");
    }
}
