// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.VampireGearRules;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** Missile rewards share native targeting, stacks, durability and upgrade mechanics. */
public final class BetrayerMissiles {
    private BetrayerMissiles() {}
    public abstract static class Reward extends MissileWeapon {
        protected Reward(int tier, int icon) {
            this.tier = tier;
            image = ItemSpriteSheet.BETRAYER_REWARD_BASE + icon;
            baseUses = 5;
        }
    }
    public static class Aurelia extends Reward {
        public Aurelia() { super(6, 0); }
        @Override public int max(int lvl) { return 42 + 6 * lvl; }
        @Override protected void onThrow(int cell) {
            super.onThrow(cell);
            for (Char ch : Actor.chars()) {
                if (ch.isAlive() && ch.alignment == Char.Alignment.ENEMY
                        && Dungeon.level.distance(cell, ch.pos) <= 2) {
                    Buff.prolong(ch, Twilight.class, VampireGearRules.TWILIGHT_DURATION);
                }
            }
        }
    }
    public static class SleepyChakram extends Reward {
        public SleepyChakram() { super(5, 1); sticky = false; }
        private void returnToHero() {
            if (durability > 0 && !spawnedForEffect && !collect()) {
                Dungeon.level.drop(this, Dungeon.hero.pos).sprite.drop();
            }
        }
        @Override protected void rangedHit(Char enemy, int cell) {
            decrementDurability();
            parent = null;
            returnToHero();
        }
        @Override protected void rangedMiss(int cell) {
            parent = null;
            returnToHero();
        }
        @Override protected void onThrow(int cell) {
            Char target = Actor.findChar(cell);
            if (target == null || target == curUser) rangedMiss(cell);
            else super.onThrow(cell);
        }
    }
    public static class TenguShuriken extends Reward {
        public TenguShuriken() { super(4, 2); sticky = false; }
        @Override protected void rangedHit(Char enemy, int cell) {
            // Explode before dropping the used projectile, so it is not destroyed by its own blast.
            new Bomb().explode(cell);
            super.rangedHit(enemy, cell);
        }
    }
    public abstract static class NonDamaging extends Reward {
        protected NonDamaging(int tier, int icon) { super(tier, icon); }
        @Override public int min(int lvl) { return 0; }
        @Override public int max(int lvl) { return 0; }
        @Override public int damageRoll(Char owner) { return 0; }
    }
    public static class CriminalKnives extends NonDamaging {
        public CriminalKnives() { super(3, 3); }
        @Override protected void rangedHit(Char enemy, int cell) {
            if (enemy.isAlive()) {
                float duration = 4 + Math.max(0, level());
                if (!enemy.isImmune(Bleeding.class)) Buff.affect(enemy, Bleeding.class).set(3 + Math.max(0, level()));
                if (!enemy.isImmune(Poison.class)) Buff.affect(enemy, Poison.class).set(duration);
                Buff.prolong(enemy, Weakness.class, duration);
                Buff.prolong(enemy, Blindness.class, duration);
                Buff.prolong(enemy, Vulnerable.class, duration);
                Buff.prolong(enemy, Cripple.class, duration);
            }
            super.rangedHit(enemy, cell);
        }
    }
    public static class CupidArrow extends NonDamaging {
        public CupidArrow() { super(2, 4); }
        @Override protected void rangedHit(Char enemy, int cell) {
            if (enemy.isAlive() && !enemy.isImmune(Charm.class)) {
                Buff.prolong(enemy, Charm.class, 2f).object = curUser.id();
            }
            super.rangedHit(enemy, cell);
        }
    }
    public static class ThrowingPear extends Reward {
        public ThrowingPear() { super(1, 5); sticky = false; }
        @Override protected void onThrow(int cell) {
            if (curUser != null && !spawnedForEffect) Buff.affect(curUser, Hunger.class).satisfy(5f + Math.max(0, level()));
            Char target = Actor.findChar(cell);
            if (target == null || target == curUser) rangedMiss(cell);
            else super.onThrow(cell);
        }
        @Override protected void rangedMiss(int cell) {
            // The food effect is granted even on a miss, so wear also applies on a miss.
            decrementDurability();
            if (durability > 0) super.rangedMiss(cell);
        }
    }
}
