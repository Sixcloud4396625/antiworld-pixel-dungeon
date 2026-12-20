// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Awareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Foresight;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Stamina;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Salt;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.ThroatSpray;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.WaltzCrown;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.HolyPunisherSword;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaGame;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

/**
 * Registration and reusable effects for the four Archaeologist rewards from
 * the Ancient Branch. The item classes call this API instead of duplicating
 * the shared buff or unlock logic.
 */
public final class ArchaeologistRewards {

    public static final String HOLY_PUNISHER_SWORD =
            "item.archaeologist_holy_punisher_sword";
    public static final String THROAT_SPRAY =
            "item.archaeologist_throat_spray";
    public static final String SALT =
            "item.archaeologist_salt";
    public static final String WALTZ_CROWN =
            "item.archaeologist_waltz_crown";

    /** The twelve positive effects used by both Archaeologist consumables. */
    @SuppressWarnings("unchecked")
    private static final Class<? extends FlavourBuff>[] WALTZ_BUFFS = new Class[]{
            Bless.class,
            Haste.class,
            Invisibility.class,
            Levitation.class,
            MindVision.class,
            Recharging.class,
            Stamina.class,
            BlobImmunity.class,
            Adrenaline.class,
            MagicImmune.class,
            Foresight.class,
            Awareness.class
    };

    private ArchaeologistRewards() {
    }

    public static void register() {
        registerReward(
                HOLY_PUNISHER_SWORD,
                ArchaeologistRewardRules.EVENTS[0],
                HolyPunisherSword.class,
                // T6 weapons use the highest existing melee deck; their own
                // item tier remains six, exactly like the existing T6 reward.
                Generator.Category.WEP_T5,
                ItemSpriteSheet.ARCHAEOLOGIST_REWARD_BASE,
                4
        );
        registerReward(
                THROAT_SPRAY,
                ArchaeologistRewardRules.EVENTS[1],
                ThroatSpray.class,
                Generator.Category.POTION,
                ItemSpriteSheet.ARCHAEOLOGIST_REWARD_BASE + 1,
                8
        );
        registerReward(
                SALT,
                ArchaeologistRewardRules.EVENTS[2],
                Salt.class,
                Generator.Category.FOOD,
                ItemSpriteSheet.ARCHAEOLOGIST_REWARD_BASE + 2,
                8
        );
        registerReward(
                WALTZ_CROWN,
                ArchaeologistRewardRules.EVENTS[3],
                WaltzCrown.class,
                Generator.Category.POTION,
                ItemSpriteSheet.ARCHAEOLOGIST_REWARD_BASE + 3,
                8
        );
    }

    private static void registerReward(
            String id,
            String event,
            Class<? extends Item> type,
            Generator.Category pool,
            int icon,
            int weight
    ) {
        MetaGame.registerUnlock(MetaProgress.Unlock.forHeroEvent(
                id,
                event,
                HeroClass.ARCHAEOLOGIST.name()
        ));
        // The Ancient Branch already registers these boss marks through its
        // ordinary reward registries. Link this class-specific reward to the
        // same mark so existing victories migrate correctly and the unlock is
        // shown in the normal Archaeologist progress flow.
        MetaGame.registerHeroMarkUnlock(
                id,
                event.substring("boss.".length()),
                HeroClass.ARCHAEOLOGIST
        );
        ContentGame.registerItem(id, pool, type, id, weight, RouteRegistry.always());
        Alpha71.ICONS.put(id, icon);
    }

    /** Refreshes the sword's permanent Bless effect while it is carried. */
    public static void onHeroTurn(Hero hero) {
        if (hero == null || !hero.isAlive()) return;
        if (hero.belongings.getItem(HolyPunisherSword.class) != null) {
            com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.prolong(
                    hero,
                    Bless.class,
                    ArchaeologistRewardRules.HOLY_PUNISHER_BLESS_REFRESH
            );
        }
    }

    /** Applies twelve independent random rolls at the same moment. */
    public static void applyRandomBuffs(Hero hero) {
        for (int i = 0; i < ArchaeologistRewardRules.THROAT_SPRAY_BUFF_ROLLS; i++) {
            prolong(hero, WALTZ_BUFFS[Random.Int(WALTZ_BUFFS.length)]);
        }
    }

    /** Applies the complete twelve-effect pool to one living character. */
    public static void applyAllBuffs(Char target) {
        if (target == null || !target.isAlive()) return;
        for (Class<? extends FlavourBuff> buff : WALTZ_BUFFS) {
            prolong(target, buff);
        }
    }

    /** Applies the complete pool to every living actor currently on the level. */
    public static void applyAllBuffsToEveryone() {
        for (Char target : Actor.chars()) {
            applyAllBuffs(target);
        }
    }

    private static void prolong(Char target, Class<? extends FlavourBuff> buff) {
        com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.prolong(
                target,
                buff,
                ArchaeologistRewardRules.WALTZ_BUFF_TURNS
        );
    }
}
