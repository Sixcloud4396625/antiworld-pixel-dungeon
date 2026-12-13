import com.shatteredpixel.shatteredpixeldungeon.content.V7Rules;
import java.util.Random;
public class V7RulesTest {
 public static void main(String[] args){int checks=0; Random r=new Random(1701);
  for(int t=0;t<100;t++){int w=7+r.nextInt(30),h=7+r.nextInt(30),n=V7Rules.size(1+r.nextInt(30),w,h);boolean[] allowed=new boolean[w*h];for(int i=0;i<allowed.length;i++)allowed[i]=r.nextInt(9)>0;boolean[] mask=V7Rules.footprintMask(w,h,n,allowed);
   for(int y=1;y<h-1;y++)for(int x=1;x<w-1;x++){int at=y*w+x;int[] cells=V7Rules.body(w,h,at,n);boolean valid=true;int target=r.nextInt(w*h),d=Integer.MAX_VALUE;for(int c:cells){if(c%w<1||c%w>=w-1||c/w<1||c/w>=h-1)throw new AssertionError("border");valid&=allowed[c];d=Math.min(d,V7Rules.distance(w,c,target));if(!V7Rules.contains(w,h,at,n,c))throw new AssertionError("contains");}if(mask[at]!=valid||d!=V7Rules.rectangleDistance(w,h,at,n,target))throw new AssertionError("geometry");checks++;}}
  for(int i=0;i<1000;i++){if(V7Rules.halfCurrent(i)!=i/2)throw new AssertionError("half");checks++;}if(V7Rules.infoInterval(1)!=150||V7Rules.infoInterval(11)!=50||V7Rules.size(1,51,51)!=2||V7Rules.size(4,51,51)!=5||Math.abs(V7Rules.weightedChance(.2,1.16)-.232/1.032)>1e-10)throw new AssertionError("balance");
  // All combinations of the six unlocks: locked entries never enter either draw path.
  for(int mask=0;mask<64;mask++){
   float[] fresh=new float[18], allowed=new float[18];
   for(int i=0;i<18;i++){
    boolean enabled=i<12||(mask&(1<<(i-12)))!=0;
    float weight=i==16?.03f:3f;
    allowed[i]=V7Rules.ringWeight(weight,enabled,false,0);
    fresh[i]=V7Rules.ringWeight(weight,enabled,true,.01);
    if(allowed[i]!=(enabled?weight:0)||fresh[i]!=(enabled?(i==16?1:3):0))throw new AssertionError("ring mask");checks++;
   }
   float[] old=new float[12];java.util.Arrays.fill(old,2);V7Rules.restoreRingDeck(fresh,old,allowed,12);
   for(int i=0;i<18;i++){float expected=i<12?2:allowed[i]>0?(i==16?1:3):0;if(fresh[i]!=expected)throw new AssertionError("legacy migration");checks++;}
   float[] saved=new float[18];java.util.Arrays.fill(saved,1);V7Rules.restoreRingDeck(fresh,saved,allowed,12);
   for(int i=0;i<18;i++){if(fresh[i]!=(allowed[i]>0?1:0))throw new AssertionError("save gating");checks++;}
  }
  if(V7Rules.ringWeight(.03f,true,true,.5)!=0||V7Rules.ringWeight(.03f,true,true,.01)!=1)throw new AssertionError("rare ticket");checks+=2;
  System.out.println("V7Rules: "+checks+" geometry/HP checks; balance checks passed");}
}
