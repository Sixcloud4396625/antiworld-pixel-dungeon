// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.journal;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.journal.AncientDocuments;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;
/** A physical page of an L2 book. */
public class AncientBookPage extends DocumentPage {
    private Document book=Document.LANG_PRIMER;
    {image=ItemSpriteSheet.PRISON_PAGE;}
    public AncientBookPage(){}
    public AncientBookPage(Document book,String key){this.book=book;page(key);}
    @Override public Document document(){return book;}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("ancient_book",book.name());}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);try{Document d=Document.valueOf(b.getString("ancient_book"));if(AncientDocuments.book(d)||d==Document.ANCIENT_MARGINALIA)book=d;}catch(IllegalArgumentException|NullPointerException ignored){}}
}
