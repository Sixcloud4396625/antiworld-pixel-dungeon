import com.shatteredpixel.shatteredpixeldungeon.content.MinerRewardRules;
public class MinerRewardRulesTest {
    private static int checks;
    private static void check(boolean condition){checks++;if(!condition)throw new AssertionError("check "+checks);}
    public static void main(String[] args){
        for(int level=-1;level<=10000;level++){
            int[] count=new int[5];for(int roll=0;roll<100;roll++)count[MinerRewardRules.packetOutcome(level,roll)]++;
            check(count[4]==MinerRewardRules.packetChance(level));check(count[1]+count[2]+count[4]==100);
            check(MinerRewardRules.meatCost(level)>=1);check(MinerRewardRules.meatNutrition(level)>=.1f);check(MinerRewardRules.ossificationSpeed(level)>=.15f);check(MinerRewardRules.posterInterval(level)>=5);
            check(MinerRewardRules.newChallenges(level,Math.max(0,level),20)==0);
            check(MinerRewardRules.newChallenges(level,0,3)<=3);
        }
        check(MinerRewardRules.meatCost(1)==2);check(MinerRewardRules.meatCost(3)==4);check(MinerRewardRules.meatCost(Integer.MAX_VALUE)==Integer.MAX_VALUE);
        check(Math.abs(MinerRewardRules.meatDrop(1)-1.15f)<.0001f);check(Math.abs(MinerRewardRules.meatDrop(2)-1.27f)<.0001f);check(Math.abs(MinerRewardRules.meatDrop(3)-1.39f)<.0001f);
        check(MinerRewardRules.packetChance(Integer.MAX_VALUE)==100);check(MinerRewardRules.posterInterval(Integer.MAX_VALUE)==5);
        System.out.println("PASS: "+checks+" Great Autominer balance checks");
    }
}
