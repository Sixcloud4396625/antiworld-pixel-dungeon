// SPDX-License-Identifier: GPL-3.0-or-later
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress;
import com.shatteredpixel.shatteredpixeldungeon.meta.HardRewardRules;

/** The book reads registration metadata, not a second set of gameplay rules. */
public class UnlockBookMetadataTest {
    private static int checks;
    private static void check(boolean result) {
        checks++;
        if (!result) throw new AssertionError("Unlock metadata check " + checks);
    }
    public static void main(String[] args) {
        MetaProgress p=new MetaProgress();
        MetaProgress.Unlock normal=MetaProgress.Unlock.forHeroEvent("item.book_test","boss.test","WARRIOR");
        MetaProgress.Unlock tainted=MetaProgress.Unlock.forHeroEvent("item.book_test_tainted","boss.test","TAINTED_WARRIOR");
        MetaProgress.Unlock hard=HardRewardRules.unlock("hard.book_test","test");
        MetaProgress.Unlock legacy=new MetaProgress.Unlock("item.old_test",e->false);
        for(MetaProgress.Unlock u:new MetaProgress.Unlock[]{normal,tainted,hard,legacy})p.registerUnlock(u);
        check(p.unlockDefinition(normal.id)==normal);
        check(p.unlockDefinition(tainted.id)==tainted);
        check(p.unlockDefinition(hard.id)==hard);
        check(p.unlockDefinition("unknown")==null);
        check(normal.eventId.equals("boss.test")&&normal.heroId.equals("WARRIOR")&&!normal.hardOnly);
        check(tainted.eventId.equals("boss.test")&&tainted.heroId.equals("TAINTED_WARRIOR"));
        check(hard.eventId.equals("boss.test")&&hard.heroId==null&&hard.hardOnly);
        check(legacy.eventId==null&&legacy.heroId==null&&!legacy.hardOnly);
        p.record(new MetaProgress.Event("boss.test","WARRIOR",MetaProgress.Difficulty.BABY,true));
        check(p.exportUnlocks().length==0);
        p.record(new MetaProgress.Event("boss.test","WARRIOR",MetaProgress.Difficulty.NORMAL,true));
        check(p.isUnlocked(normal.id)&&!p.isUnlocked(tainted.id)&&!p.isUnlocked(hard.id));
        p.record(new MetaProgress.Event("boss.test","TAINTED_WARRIOR",MetaProgress.Difficulty.RAGNAROK,true));
        check(p.isUnlocked(tainted.id)&&p.isUnlocked(hard.id)&&!p.isUnlocked(legacy.id));
        check(p.unlockIds().size()==4&&p.exportUnlocks().length==3);
        System.out.println("PASS UnlockBookMetadata: "+checks+" checks");
    }
}
