import com.shatteredpixel.shatteredpixeldungeon.content.ArchaeologistRewardRules;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress;

/** Independent Java 11 checks for the four Archaeologist Ancient Branch unlocks. */
public final class ArchaeologistRewardsTest {
    private static int checks;

    private static void check(boolean condition, String name) {
        checks++;
        if (!condition) throw new AssertionError(name);
    }

    public static void main(String[] args) {
        String[] ids = {
                "item.archaeologist_holy_punisher_sword",
                "item.archaeologist_throat_spray",
                "item.archaeologist_salt",
                "item.archaeologist_waltz_crown"
        };

        check(ArchaeologistRewardRules.EVENTS.length == 4, "four Ancient Branch reward events");
        check(ArchaeologistRewardRules.THROAT_SPRAY_BUFF_ROLLS == 12, "spray rolls twelve buffs");
        check(ArchaeologistRewardRules.THROAT_SPRAY_HEALING == 5, "spray heals five HP");
        check(ArchaeologistRewardRules.HOLY_PUNISHER_TIER == 6, "holy sword is tier six");
        check(ArchaeologistRewardRules.SALT_HORN_LEVEL == 10, "salt sets Horn to level ten");
        check(ArchaeologistRewardRules.WALTZ_LOG.equals(
                "спасибо, что играете в untyworld piksil dangiun"), "crown log is exact");

        MetaProgress profile = new MetaProgress();
        for (int i = 0; i < ids.length; i++) {
            profile.registerUnlock(MetaProgress.Unlock.forHeroEvent(
                    ids[i], ArchaeologistRewardRules.EVENTS[i], "ARCHAEOLOGIST"));
        }

        for (String event : ArchaeologistRewardRules.EVENTS) {
            check(!profile.record(new MetaProgress.Event(
                    event, "WARRIOR", MetaProgress.Difficulty.NORMAL, true)),
                    "ordinary hero cannot unlock Archaeologist reward: " + event);
        }

        for (int i = 0; i < ids.length; i++) {
            check(profile.record(new MetaProgress.Event(
                    ArchaeologistRewardRules.EVENTS[i], "ARCHAEOLOGIST",
                    MetaProgress.Difficulty.NORMAL, true)),
                    "Archaeologist unlocks reward " + i);
            check(profile.isUnlocked(ids[i]), "reward opened " + ids[i]);
        }

        check(!profile.record(new MetaProgress.Event(
                "boss.walking_castle", "ARCHAEOLOGIST",
                MetaProgress.Difficulty.NORMAL, true)),
                "walking castle does not open a fifth reward");
        check(!profile.record(new MetaProgress.Event(
                "boss.ancient_djinn", "ARCHAEOLOGIST",
                MetaProgress.Difficulty.NORMAL, true)),
                "ancient djinn remains the no-reward encounter");

        System.out.println("PASS " + checks + " Archaeologist reward checks");
    }
}
