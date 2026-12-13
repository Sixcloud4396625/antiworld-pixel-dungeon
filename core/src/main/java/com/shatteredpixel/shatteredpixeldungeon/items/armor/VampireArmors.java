// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.armor;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.content.VampireGearRules;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;

/** Each armor has its own stable class ID and sprite; all use native equipment handling. */
public final class VampireArmors {
    private VampireArmors() {}
    public static class StalngornPlate extends Armor {
        private int hits;
        public StalngornPlate(){super(6);image=ItemSpriteSheet.VAMPIRE_GEAR_BASE+6;}
        public void receivedDamage(){if(hits<Integer.MAX_VALUE)hits++;updateQuickslot();}
        @Override public boolean isUpgradable(){return false;}
        @Override public int level(){return 0;}
        @Override public Item upgrade(boolean inscribe){return this;}
        @Override public Item level(int value){return super.level(0);}
        @Override public int DRMin(int lvl){return VampireGearRules.plateGrowth(hits);}
        @Override public int DRMax(int lvl){return super.DRMax(0)+hits;}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("vampire_plate_hits",hits);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);hits=Math.max(0,b.getInt("vampire_plate_hits"));level(0);}
    }
    public static class LionSkin extends Armor {
        public LionSkin(){super(5);image=ItemSpriteSheet.VAMPIRE_GEAR_BASE+7;}
        @Override public int DRMin(int lvl){return Math.max(0,lvl/2);}
        @Override public int DRMax(int lvl){return Math.max(DRMin(lvl),3+2*lvl);}
    }
    public static class EmperorCloak extends Armor {
        public EmperorCloak(){super(4);image=ItemSpriteSheet.VAMPIRE_GEAR_BASE+8;}
    }
    public abstract static class NoProtection extends Armor {
        protected NoProtection(int tier){super(tier);}
        @Override public int DRMin(int lvl){return 0;}
        @Override public int DRMax(int lvl){return 0;}
    }
    public static class BoarSkin extends NoProtection {
        public BoarSkin(){super(3);image=ItemSpriteSheet.VAMPIRE_GEAR_BASE+9;}
    }
    public static class GasMask extends NoProtection {
        public GasMask(){super(2);image=ItemSpriteSheet.VAMPIRE_GEAR_BASE+10;}
    }
    public static class Candibober extends Armor {
        public Candibober(){super(1);image=ItemSpriteSheet.VAMPIRE_GEAR_BASE+11;}
        @Override public int DRMin(int lvl){return Math.max(0,lvl+1);}
        @Override public int DRMax(int lvl){return Math.max(Math.max(0,lvl+1),super.DRMax(lvl)+2);}
        @Override public float speedFactor(Char owner,float speed){return super.speedFactor(owner,speed)*VampireGearRules.CANDIBOBER_SPEED;}
    }
}
