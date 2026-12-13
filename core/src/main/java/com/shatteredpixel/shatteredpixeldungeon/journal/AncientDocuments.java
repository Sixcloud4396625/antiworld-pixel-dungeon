// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.journal;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.shatteredpixel.shatteredpixeldungeon.windows.*;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

/** Read-only, individually discoverable documents. No lexical search or translation. */
public final class AncientDocuments {
    private AncientDocuments() {}
    public static final String[][] PAGES = {
        {"LANG_PRIMER", "primer_01"},
        {"LANG_GRAMMAR", "grammar_01"},
        {"LANG_PHONETICS", "phonetics_01"},
        {"LANG_DICTIONARY", "dictionary_01"},
        {"LANG_LITERATURE", "cherry_orchard_01"},
        {"LANG_LITERATURE", "sail_01"},
        {"LANG_GRAMMAR", "grammar_02"},
        {"LANG_DICTIONARY", "dictionary_02"},
        {"LANG_LITERATURE", "cherry_orchard_02"},
        {"LANG_LITERATURE", "sail_02"},
        {"LANG_DICTIONARY", "dictionary_03"},
        {"LANG_DICTIONARY", "dictionary_04"},
        {"LANG_DICTIONARY", "dictionary_05"},
        {"LANG_DICTIONARY", "dictionary_06"},
        {"LANG_DICTIONARY", "dictionary_07"},
        {"ANCIENT_MARGINALIA", "marginal_1"},
        {"ANCIENT_MARGINALIA", "marginal_2"},
        {"ANCIENT_MARGINALIA", "marginal_3"},
        {"ANCIENT_MARGINALIA", "marginal_4"},
        {"ANCIENT_MARGINALIA", "marginal_5"},
        {"ANCIENT_MARGINALIA", "marginal_6"},
    };
    public static boolean book(Document d) { return d.name().startsWith("LANG_"); }
    public static boolean record(Document d) { return d==Document.ANCIENT_INSCRIPTIONS || d==Document.ANCIENT_RESEARCH; }
    public static boolean glyphs(Document d) { return book(d)||d==Document.ANCIENT_INSCRIPTIONS; }
    public static boolean technical(Document d) { return book(d)||record(d)||d==Document.ANCIENT_MARGINALIA||d==Document.JPM_ENGINEER||d==Document.JDOLLAR_STANDARD; }
    public static Document recordDocument(int id) { return id<36?Document.ANCIENT_INSCRIPTIONS:Document.ANCIENT_RESEARCH; }
    public static String recordKey(int id) { return "record_"+id; }
    public static String recordTitle(int id) { return (id<36?"APD inscription ":"APD research ")+(100+Math.floorMod(id*37+19,101)); }
    private static JsonValue records;
    private static String recordBody(int id) {
        if(records==null)records=new JsonReader().parse(Gdx.files.internal("apd/prophecy_records.json"));
        JsonValue v=records.get(id);
        return id<36?v.getString("text"):v.getString(Messages.lang().code().equals("ru")?"ru":"en");
    }
    public static String body(Document d,String page) {
        // Never expose undiscovered pages, including to direct calls from journal readers.
        if(!d.isPageFound(page))return "";
        if(d==Document.ANCIENT_MARGINALIA)return Messages.get(d,d.name()+"."+page+".body");
        if(record(d))return recordBody(Integer.parseInt(page.substring(7)));
        if(book(d))return Gdx.files.internal("apd/ancient_documents/"+page+".txt").readString("UTF-8");
        throw new IllegalArgumentException("Not an ancient document");
    }
    public static Window reader(Document d,String page) {
        if(glyphs(d))return new WndAncientInscription(d.pageTitle(page),d.pageBody(page));
        if(d==Document.JPM_ENGINEER||d==Document.JDOLLAR_STANDARD)return new WndJpmNote(d,page);
        return new WndStory(d.pageSprite(page),d.pageTitle(page),d.pageBody(page));
    }
    /** Migrate only actually collected legacy notes; leave the original notes intact. */
    public static void migrateNotes() {
        for(Notes.CustomRecord note:Notes.getRecords(Notes.CustomRecord.class))
            for(int id=0;id<68;id++)if(recordTitle(id).equals(note.title()))
                recordDocument(id).findPage(recordKey(id));
    }
}
