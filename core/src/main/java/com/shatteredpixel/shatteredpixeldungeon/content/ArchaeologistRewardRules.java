// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

/**
 * Balance and registration constants for the Archaeologist's Ancient Branch
 * rewards. Keeping these values in one place makes later tuning explicit.
 */
public final class ArchaeologistRewardRules {

    private ArchaeologistRewardRules() {
    }

    public static final String[] EVENTS = {
            "boss.sleeping_vampire",
            "boss.ancient_chimera",
            "boss.great_autominer",
            "boss.betrayer"
    };

    public static final int HOLY_PUNISHER_TIER = 6;
    public static final float HOLY_PUNISHER_IGNITE_CHANCE = 0.20f;
    public static final float HOLY_PUNISHER_BURN_TURNS = 8f;
    public static final float HOLY_PUNISHER_BLESS_REFRESH = 2f;

    public static final int THROAT_SPRAY_HEALING = 5;
    public static final int THROAT_SPRAY_BUFF_ROLLS = 12;

    public static final int SALT_DAMAGE = 5;
    public static final float SALT_HUNGER_LOSS = 100f;
    public static final int SALT_HORN_LEVEL = 10;

    /** Duration of each buff applied by the spray or the crown. */
    public static final float WALTZ_BUFF_TURNS = 20f;

    public static final String WALTZ_LOG =
            "спасибо, что играете в untyworld piksil dangiun";
}
