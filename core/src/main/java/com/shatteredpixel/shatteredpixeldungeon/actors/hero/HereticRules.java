package com.shatteredpixel.shatteredpixeldungeon.actors.hero;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
/** Pure numerical rules, independent of the dungeon runtime. */
public final class HereticRules {
    private HereticRules(){}
    public static int charm(int curses,int talent){return talent*(curses>=10?5:curses>=8?4:curses>=4?3:curses>=2?2:curses>=1?1:0);}
    /** Favor unrepresented curse types, then reopen the full pool. No stack count cap. */
    public static <T> List<T> curseCandidates(T[] pool,Collection<T> existing){
        List<T> available=new ArrayList<>(Arrays.asList(pool));
        available.removeAll(existing);
        return available.isEmpty()?new ArrayList<>(Arrays.asList(pool)):available;
    }
    public static float stomachFactor(int rank){return 1+Math.max(0,Math.min(3,rank));}
    public static int devourPoison(int rank){return rank<=0?0:rank==1?30:rank==2?20:15;}
    public static float enchantChance(int rank){return Math.max(0,Math.min(3,rank))*.1f;}
    public static int charms(int base,int rank,boolean active){
        int p=Math.max(0,Math.min(4,rank));
        float[] passive={0,1,1.25f,1.5f,2};
        float[] cast={1,1.5f,2,2.5f,3};
        return Math.round(base*(active?cast[p]:passive[p]));
    }
    public static float bloodChance(int talent){return talent<=0?0: (1+2*talent)/100f;}
    public static int capacity(int level){return Math.min(10,4+Math.max(0,level-1)/5);}
    public static float loot(int cursed,int debuffs,int talent){return 1+.05f*cursed+(talent>=2?.10f*debuffs:0);}
}
