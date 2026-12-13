import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HereticRules;
import java.util.*;
public class HereticTest {
    static int count;
    static void check(boolean ok){count++;if(!ok)throw new AssertionError("check "+count);}
    public static void main(String[] args){
        for(int n=0;n<=3;n++){check(HereticRules.stomachFactor(n)==n+1);check(Math.abs(HereticRules.enchantChance(n)-n*.1f)<.00001f);}
        check(HereticRules.devourPoison(1)==30);check(HereticRules.devourPoison(2)==20);check(HereticRules.devourPoison(3)==15);
        int[] passive={0,4,5,6,8},active={4,6,8,10,12};
        for(int n=0;n<=4;n++){check(HereticRules.charms(4,n,false)==passive[n]);check(HereticRules.charms(4,n,true)==active[n]);}
        for(int size:new int[]{8,10}){
            Integer[] pool=new Integer[size];for(int n=0;n<size;n++)pool[n]=n;
            ArrayList<Integer> existing=new ArrayList<>();
            for(int n=0;n<1000;n++){
                List<Integer> options=HereticRules.curseCandidates(pool,existing);
                check(options.size()==(n<size?size-n:size));
                if(n<size)for(Integer type:options)check(!existing.contains(type));
                existing.add(options.get(0));
            }
            check(existing.size()==1000);check(new HashSet<>(existing).size()==size);
        }
        System.out.println("V7 Heretic: "+count+" assertions passed");
    }
}
