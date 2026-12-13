import com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyProfile;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress.Difficulty;
public class DifficultyProfileTest {
    static int checks;
    static void check(boolean ok){checks++;if(!ok)throw new AssertionError("Check "+checks);}
    public static void main(String[] args){
        check(Difficulty.values().length==5);
        check(DifficultyProfile.health(Difficulty.BABY)==.1f);
        check(DifficultyProfile.damage(Difficulty.BABY)==.05f);
        check(DifficultyProfile.heroAttack(Difficulty.BABY)==2f);
        check(DifficultyProfile.heroSpeed(Difficulty.EASY)==.99f);
        check(DifficultyProfile.score(Difficulty.BABY,0)==1);
        check(DifficultyProfile.score(Difficulty.BABY,10000)==1);
        check(DifficultyProfile.score(Difficulty.EASY,10000)==9500);
        check(DifficultyProfile.score(Difficulty.NORMAL,10000)==10000);
        check(DifficultyProfile.score(Difficulty.HARD,10000)==13000);
        check(DifficultyProfile.score(Difficulty.RAGNAROK,10000)==22200);
        check(DifficultyProfile.score(Difficulty.RAGNAROK,Integer.MAX_VALUE)==Integer.MAX_VALUE);
        for(Difficulty d:Difficulty.values())check(MetaProgress.readDifficulty(d.name())==d);
        check(MetaProgress.readDifficulty("unknown")==Difficulty.NORMAL);
        check(Difficulty.RAGNAROK.hardRules()&&!Difficulty.EASY.hardRules());
        int[] masks={1,2,4,8,16,32,64,128,256};
        for(int mask=0;mask<512;mask++)for(int seed=0;seed<20;seed++){
            int result=DifficultyProfile.minimumChallenges(mask,masks,seed);
            check((result&mask)==mask);
            check(Integer.bitCount(result)==Math.max(3,Integer.bitCount(mask)));
            check(result==DifficultyProfile.minimumChallenges(mask,masks,seed));
        }
        System.out.println("DifficultyProfileTest passed: "+checks+" checks");
    }
}
