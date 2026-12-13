import com.shatteredpixel.shatteredpixeldungeon.difficulty.RagnarokUpgradeRules;

/** Runs on a plain JDK, without libGDX. Tests only shared numerical rules. */
public class RagnarokUpgradeRulesTest {
    static int checks;
    static void check(boolean condition) {
        checks++;
        if (!condition) throw new AssertionError("Check " + checks);
    }
    public static void main(String[] args) {
        for (int cap : new int[]{3,4,5,10}) {
            for (int level=0;level<=10000;level++) {
                check(RagnarokUpgradeRules.canAdvance(level,cap,false)==(level<cap));
                check(RagnarokUpgradeRules.canAdvance(level,cap,true));
                check(RagnarokUpgradeRules.remaining(level,cap,false)==Math.max(0,cap-level));
                check(RagnarokUpgradeRules.remaining(level,cap,true)==Integer.MAX_VALUE-level);
            }
            check(!RagnarokUpgradeRules.canAdvance(Integer.MAX_VALUE,cap,true));
        }
        for (int level=0;level<=10000;level++) {
            check(RagnarokUpgradeRules.energy(6,2,level)==6+2*level);
            check(RagnarokUpgradeRules.energy(10,5,level)==10+5*level);
            check(RagnarokUpgradeRules.progressCost(50,50,level)==50+50*level);
            check(RagnarokUpgradeRules.cloakCapacity(level)==Math.min(10,3+level)+Math.max(0,level-10));
            check(RagnarokUpgradeRules.delay(45-level)>=1);
            check(RagnarokUpgradeRules.chance(level*.125f)>=0 && RagnarokUpgradeRules.chance(level*.125f)<=1);
        }
        check(RagnarokUpgradeRules.energy(6,2,Integer.MAX_VALUE)==Integer.MAX_VALUE);
        check(RagnarokUpgradeRules.progressCost(50,50,Integer.MAX_VALUE)==Integer.MAX_VALUE);
        check(RagnarokUpgradeRules.cloakCapacity(Integer.MAX_VALUE)==Integer.MAX_VALUE);
        check(RagnarokUpgradeRules.chance(-.5f)==0);
        System.out.println("PASS: "+checks+" Ragnarok upgrade arithmetic checks");
    }
}
