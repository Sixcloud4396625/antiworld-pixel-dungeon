import com.shatteredpixel.shatteredpixeldungeon.content.V7Rules;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.GiantPathing;
import com.watabou.utils.PathFinder;
import java.util.*;

/** Geometry and actual pure routing code: no rendering or mocked game actors. */
public class GiantHotfixTest {
    static int checks;
    static void check(boolean ok,String text){checks++;if(!ok)throw new AssertionError(text);}
    static int cell(int w,int x,int y){return y*w+x;}
    static boolean[] open(int w,int h){boolean[] b=new boolean[w*h];for(int y=1;y<h-1;y++)for(int x=1;x<w-1;x++)b[cell(w,x,y)]=true;return b;}
    static void verify(int w,int h,int n,int start,int goal,boolean[] allowed,boolean[] danger,boolean force,int contact,PathFinder.Path p){
        if(p==null)return;int prev=start;
        for(int at:p){
            check(V7Rules.distance(w,at,prev)==1,"adjacent steps");
            for(int c:V7Rules.body(w,h,at,n))check(allowed[c],"protected tile collision");
            if(!force){int old=0,now=0,entered=0;for(int c:V7Rules.body(w,h,prev,n))if(danger[c])old++;for(int c:V7Rules.body(w,h,at,n))if(danger[c]){now++;if(!V7Rules.contains(w,h,prev,n,c))entered++;}check(entered==0||(old>0&&now<old),"new hazard");}
            prev=at;
        }
        check(contact<0?prev==goal:V7Rules.rectangleDistance(w,h,prev,n,goal)<=contact,"route goal");
    }
    public static void main(String[] args){
        int w=30,h=30,n=10,start=cell(w,7,7),goal=cell(w,22,22);boolean[] allowed=open(w,h),walls=new boolean[w*h],danger=new boolean[w*h],unknown=new boolean[w*h];
        Arrays.fill(unknown,true);for(int c:V7Rules.body(w,h,start,n))unknown[c]=false;
        PathFinder.Path path=GiantPathing.find(w,h,n,start,goal,allowed,walls,danger,unknown,false,-1);
        check(path!=null,"10x10 route through unknown terrain");verify(w,h,n,start,goal,allowed,danger,false,-1,path);
        // Same body does not block itself; contact can stop before the anchor reaches stairs.
        path=GiantPathing.find(w,h,n,start,goal,allowed,walls,danger,unknown,false,0);
        check(path!=null&&path.getLast()!=goal,"stairs contacted at body edge");verify(w,h,n,start,goal,allowed,danger,false,0,path);
        int protectedCell=cell(w,22,22);allowed[protectedCell]=false;
        path=GiantPathing.find(w,h,n,start,protectedCell,allowed,walls,danger,unknown,true,1);
        check(path!=null,"approach protected object");verify(w,h,n,start,protectedCell,allowed,danger,true,1,path);
        check(GiantPathing.find(w,h,n,start,protectedCell,allowed,walls,danger,unknown,true,-1)==null,"force never permits protected terrain");
        // Vertical hazard barrier: force can cross, automatic route cannot.
        allowed=open(w,h);for(int y=1;y<h-1;y++)danger[cell(w,15,y)]=true;
        check(GiantPathing.find(w,h,n,start,goal,allowed,walls,danger,unknown,false,-1)==null,"whole body hazard barrier");
        path=GiantPathing.find(w,h,n,start,goal,allowed,walls,danger,unknown,true,-1);check(path!=null,"explicit hazard override");verify(w,h,n,start,goal,allowed,danger,true,-1,path);
        // Prefer a clear detour to a wall-heavy short route.
        w=22;h=18;n=3;start=cell(w,4,8);goal=cell(w,17,8);allowed=open(w,h);walls=new boolean[w*h];danger=new boolean[w*h];unknown=new boolean[w*h];
        for(int y=5;y<=11;y++)for(int x=7;x<=14;x++)walls[cell(w,x,y)]=true;
        path=GiantPathing.find(w,h,n,start,goal,allowed,walls,danger,unknown,false,-1);check(path!=null,"wall detour");int wallCount=0;int from=start;for(int at:path){for(int c:V7Rules.leadingEdge(w,h,from,at,n))if(walls[c])wallCount++;from=at;}check(wallCount<10,"prefers open terrain");
        // Compare strip calculation against brute force, including clamped edges.
        Random random=new Random(1701);
        for(int t=0;t<10000;t++){w=7+random.nextInt(30);h=7+random.nextInt(30);n=V7Rules.size(random.nextInt(30),w,h);int x=1+random.nextInt(w-2),y=1+random.nextInt(h-2),at=cell(w,x,y),next=cell(w,Math.max(1,Math.min(w-2,x+random.nextInt(3)-1)),Math.max(1,Math.min(h-2,y+random.nextInt(3)-1)));Set<Integer> expected=new HashSet<>();for(int c:V7Rules.body(w,h,next,n))expected.add(c);for(int c:V7Rules.body(w,h,at,n))expected.remove(c);Set<Integer> actual=new HashSet<>();for(int c:V7Rules.leadingEdge(w,h,at,next,n))actual.add(c);check(expected.equals(actual),"leading edge");}
        for(int b=-10;b<=200;b++){check(Math.abs(V7Rules.hungerMultiplier(b)-(1f+.05f*Math.max(0,b)))<1e-6,"hunger");check(V7Rules.extraCapacity(b)==4*Math.max(0,b),"capacity");}
        System.out.println("Gigantism hotfix: "+checks+" assertions passed");
    }
}
