// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.meta.MetaGame;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress.Difficulty;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.noosa.Image;

import java.util.Locale;

/** The only run difficulty selector; options are fixed once the run begins. */
public final class WndDifficulty extends WndOptions {
    private static String label(Difficulty difficulty) {
        return Messages.get(WndDifficulty.class, difficulty.name().toLowerCase(Locale.ROOT));
    }

    public static String current() {
        return label(MetaGame.selectedDifficulty());
    }

    public static String indicator() {
        return Messages.get(WndDifficulty.class, "indicator", current());
    }

    public WndDifficulty() {
        super(Messages.get(WndDifficulty.class, "title"),
                Messages.get(WndDifficulty.class, "desc", current()) + "\n\n"
                        + Messages.get(WndDifficulty.class, "rules"),
                label(Difficulty.BABY), label(Difficulty.EASY), label(Difficulty.NORMAL),
                label(Difficulty.HARD), label(Difficulty.RAGNAROK));
    }

    @Override protected boolean hasIcon(int index) {
        return true;
    }

    @Override protected Image getIcon(int index) {
        // WndOptions calls this during construction, so read the selection directly.
        return Icons.get(Difficulty.values()[index] == MetaGame.selectedDifficulty()
                ? Icons.CHECKED : Icons.UNCHECKED);
    }

    @Override protected void onSelect(int index) {
        MetaGame.selectDifficulty(Difficulty.values()[index]);
    }
}
