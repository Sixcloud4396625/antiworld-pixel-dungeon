package com.shatteredpixel.shatteredpixeldungeon.items.bags;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
/** Additional general-purpose inventory, without recursive bag nesting. */
public class RagnarokBag extends Bag {
    { image=ItemSpriteSheet.MINER_REWARD_BASE+12; }
    @Override public void grabItems(Bag container){}
    @Override public boolean canHold(Item item){return !(item instanceof Bag)&&super.canHold(item);}
}
