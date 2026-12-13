import com.shatteredpixel.shatteredpixeldungeon.content.BetrayerRules;
import java.util.Arrays;

public final class BetrayerRulesTest {
    private static int checks;
    private static void check(boolean condition) { checks++; if(!condition) throw new AssertionError("Check "+checks); }
    public static void main(String[] args) {
        float[] base={0,75,20,4,1};
        for(int floor=0;floor<5;floor++) for(int mask=0;mask<4;mask++) {
            boolean pear=(mask&1)!=0,aurelia=(mask&2)!=0;
            float[] weights=BetrayerRules.missileTierWeights(base,floor,pear,aurelia);
            check(weights.length==6);
            check((weights[0]>0)==pear);
            check((weights[5]>0)==(aurelia&&floor>0));
            for(int i=1;i<5;i++)check(weights[i]==base[i]);
            check(Arrays.equals(base,new float[]{0,75,20,4,1}));
        }
        for(int dx=-8;dx<=8;dx++)for(int dy=-8;dy<=8;dy++) {
            boolean expected=(Math.abs(dx)==2&&(dy==0||Math.abs(dy)==2))||(Math.abs(dy)==2&&dx==0);
            check(BetrayerRules.twoCellJump(dx,dy)==expected);
        }
        for(int mask=0;mask<64;mask++)for(int oldLength=0;oldLength<=6;oldLength++) {
            float[] saved=new float[oldLength];Arrays.fill(saved,1);
            for(int i=0;i<6;i++) {
                float allowed=(mask&(1<<i))!=0?3:0;
                check(BetrayerRules.restoreTicket(allowed,saved,i)==(allowed==0?0:i<oldLength?1:3));
            }
        }
        check(BetrayerRules.EXTRACT_ENERGY==14);
        System.out.println("PASS: "+checks+" Betrayer rule checks");
    }
}
