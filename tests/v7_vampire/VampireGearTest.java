import com.shatteredpixel.shatteredpixeldungeon.content.VampireGearRules;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress;
import static com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress.Difficulty.*;
public class VampireGearTest {
    static int count;
    static void check(boolean ok){if(!ok)throw new AssertionError("check "+count);count++;}
    static MetaProgress profile(){
        MetaProgress p=new MetaProgress();p.registerMark("sleeping_vampire","boss.sleeping_vampire");
        for(int i=0;i<12;i++)p.registerUnlock(MetaProgress.Unlock.forHeroEvent("item."+i,"boss.sleeping_vampire",VampireGearRules.rewardHero(i%6,i>=6)));
        return p;
    }
    public static void main(String[] args){
        MetaProgress p=profile();
        for(int i=0;i<12;i++){
            String hero=VampireGearRules.rewardHero(i%6,i>=6);
            check(!p.isUnlocked("item."+i));
            check(!p.record(new MetaProgress.Event("boss.sleeping_vampire",hero,NORMAL,false)));
            check(!p.record(new MetaProgress.Event("boss.other",hero,NORMAL,true)));
            check(p.record(new MetaProgress.Event("boss.sleeping_vampire",hero,i%2==0?NORMAL:HARD,true)));
            check(p.isUnlocked("item."+i));check(p.exportUnlocks().length==i+1);
            check(!p.record(new MetaProgress.Event("boss.sleeping_vampire",hero,NORMAL,true)));
        }
        MetaProgress restored=profile();restored.restore(p.exportMarks(),p.exportUnlocks());
        check(restored.exportUnlocks().length==12);check(restored.exportMarks().length==12);
        for(int n=-10;n<=110;n++)check(VampireGearRules.charge(n,31)==Math.max(0,Math.min(100,n+31)));
        for(int i=-5;i<=100;i++){check(VampireGearRules.stoneMultiplier(i)==(i<15?1:2));check(VampireGearRules.extraScrollLevel(i)==(i>=15));}
        for(int i=1;i<=40;i++)check(VampireGearRules.jawBonus(i)==i-1);
        for(int i=0;i<=100;i++)check(VampireGearRules.plateGrowth(i)==i/5);
        check(VampireGearRules.wealthBonus(false)==1);check(VampireGearRules.wealthBonus(true)==3);
        System.out.println("PASS Vampire Gear: "+count+" checks");
    }
}
