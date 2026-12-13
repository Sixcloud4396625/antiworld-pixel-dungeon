// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.potions.brews;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.content.BetrayerRewards;
import com.shatteredpixel.shatteredpixeldungeon.content.BetrayerEffects;
import com.shatteredpixel.shatteredpixeldungeon.content.BetrayerRules;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.*;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.*;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.*;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.CursedWand;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import java.util.ArrayList;

/** Six unlockable extracts. Drinkable effects use Elixir, aimed effects use Brew. */
public final class BetrayerExtracts {
    private BetrayerExtracts() {}
    public abstract static class Drinkable extends Elixir {
        private final int rewardIcon;
        protected Drinkable(int icon) { rewardIcon = icon; image = ItemSpriteSheet.BETRAYER_REWARD_BASE + icon; }
        @Override public void reset() { super.reset(); image = ItemSpriteSheet.BETRAYER_REWARD_BASE + rewardIcon; }
        @Override public int energyVal() { return quantity * 14; }
    }
    public abstract static class Throwable extends Brew {
        private final int rewardIcon;
        protected Throwable(int icon) { rewardIcon = icon; image = ItemSpriteSheet.BETRAYER_REWARD_BASE + icon; }
        @Override public void reset() { super.reset(); image = ItemSpriteSheet.BETRAYER_REWARD_BASE + rewardIcon; }
        @Override public int energyVal() { return quantity * 14; }
    }
    public static class Darkness extends Throwable {
        public Darkness() { super(6); }
        @Override public void shatter(int cell) {
            SmokeScreen fog = null;
            for (int p = 0; p < Dungeon.level.length(); p++) {
                if (Dungeon.level.insideMap(p) && !Dungeon.level.solid[p]) fog = Blob.seed(p, 180, SmokeScreen.class);
            }
            if (fog != null) GameScene.add(fog);
        }
    }
    public static class ExtractOfExtract extends Drinkable {
        public ExtractOfExtract() { super(7); }
        @Override public void apply(Hero hero) {
            new CursedWand.SuperNova().effect(this, hero, new Ballistica(hero.pos, hero.pos, Ballistica.STOP_TARGET), false);
        }
    }
    public static class Nightmare extends Drinkable {
        public Nightmare() { super(8); }
        @Override public void apply(Hero hero) {
            for (Mob mob : new ArrayList<>(Dungeon.level.mobs)) {
                if (!mob.isAlive() || mob.alignment != Char.Alignment.ENEMY) continue;
                if (!mob.isImmune(Terror.class)) Buff.prolong(mob, Terror.class, Terror.DURATION).object = hero.id();
                BetrayerEffects.teleportFar(hero, mob);
            }
        }
    }
    public static class Dreams extends Drinkable {
        public Dreams() { super(9); }
        @Override public void apply(Hero hero) {
            for (Buff buff : hero.buffs()) {
                if (buff.type == Buff.buffType.NEGATIVE && !(buff instanceof LostInventory) && !(buff instanceof AllyBuff)) buff.detach();
            }
            hero.HP = hero.HT;
        }
    }
    public static class Jumping extends Drinkable {
        public Jumping() { super(10); }
        @Override public void apply(Hero hero) { Buff.prolong(hero, BetrayerJump.class, BetrayerEffects.JUMP_DURATION); }
    }
    public static class Pain extends Throwable {
        public Pain() { super(11); }
        @Override public void shatter(int cell) {
            Char ch = Actor.findChar(cell);
            if (ch != null) ch.damage(Math.max(0, 60 + Dungeon.scalingDepth()*4 - ch.drRoll()), this);
            PainCloud cloud = null;
            for (int p = 0; p < Dungeon.level.length(); p++) {
                if (Dungeon.level.insideMap(p) && !Dungeon.level.solid[p] && Dungeon.level.distance(cell,p) <= 1) cloud = Blob.seed(p, 80, PainCloud.class);
            }
            if (cloud != null) GameScene.add(cloud);
        }
    }
    /** Strict ingredient matching, including a stacked input of three infernal brews. */
    public static class ExtractRecipe extends Recipe.SimpleRecipe {
        @SafeVarargs public ExtractRecipe(Class<? extends Item> result, int[] amounts, Class<? extends Item>... types) {
            output = result; outQuantity = 1; cost = BetrayerRules.EXTRACT_ENERGY; inputs = types; inQuantity = amounts;
        }
        public boolean unlocked() { return BetrayerRewards.available(output); }
        @Override public boolean testIngredients(ArrayList<Item> ingredients) {
            if (!BetrayerRewards.available(output)) return false;
            for (Item item : ingredients) {
                boolean matches = false;
                for (Class<?> type : inputs) if (item.getClass() == type) matches = true;
                if (!matches) return false;
            }
            return super.testIngredients(ingredients);
        }
    }
    public static ExtractRecipe[] recipes() {
        return new ExtractRecipe[]{
            new ExtractRecipe(Darkness.class, new int[]{1}, PotionOfShroudingFog.class),
            new ExtractRecipe(ExtractOfExtract.class, new int[]{3}, InfernalBrew.class),
            new ExtractRecipe(Nightmare.class, new int[]{1,1}, ScrollOfTerror.class, ScrollOfPsionicBlast.class),
            new ExtractRecipe(Dreams.class, new int[]{1,1}, PotionOfHealing.class, ScrollOfLullaby.class),
            new ExtractRecipe(Jumping.class, new int[]{1}, ElixirOfFeatherFall.class),
            new ExtractRecipe(Pain.class, new int[]{1,1,1}, PotionOfToxicGas.class, PotionOfParalyticGas.class, PotionOfCorrosiveGas.class)
        };
    }
    public static void addRecipes(ArrayList<Recipe> result, ArrayList<Item> ingredients) {
        for (ExtractRecipe recipe : recipes()) if (recipe.testIngredients(ingredients)) result.add(recipe);
    }
}
