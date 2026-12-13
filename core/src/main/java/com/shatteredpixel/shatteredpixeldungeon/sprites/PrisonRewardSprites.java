// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.SpiritHawk;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
/** Reuse the native frame layout with distinct pixel-art sheets. */
public final class PrisonRewardSprites {
    private PrisonRewardSprites() {}
    public static class CrabGnollArt extends GnollSprite {public CrabGnollArt(){var original=frame();texture("sprites/prison_crab_gnoll.png");frame(original);}}
    public static class MadCopyArt extends MirrorSprite {
        public MadCopyArt(){hardlight(1f,.4f,.5f);}
        @Override public void updateArmor(){updateArmor(Dungeon.hero==null?0:Dungeon.hero.tier());}
    }
    public static class SteelEagleArt extends SpiritHawk.HawkSprite {public SteelEagleArt(){var original=frame();texture("sprites/prison_steel_eagle.png");frame(original);}}
    public static class ClownArt extends ThiefSprite {public ClownArt(){var original=frame();texture("sprites/prison_clown.png");frame(original);}}
    public static class SleeperArt extends ZombieSprite {public SleeperArt(){var original=frame();texture("sprites/prison_sleeper.png");frame(original);}}
    public static class ZombieArt extends ZombieSprite {public ZombieArt(){var original=frame();texture("sprites/prison_zombie.png");frame(original);}}
    public static class HostileHandArt extends DeadHandSprite {public HostileHandArt(){var original=frame();texture("sprites/prison_hand.png");frame(original);}}
}
