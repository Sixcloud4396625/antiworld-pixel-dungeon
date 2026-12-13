// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfInformation;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.jpm.game.BytecodeLogs;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.util.*;
import java.util.concurrent.*;
/** Shared actual JPM2 registry plus source-verified J$ examples and partial historical readings. */
public final class InformationRegistry {
 private InformationRegistry(){}
 private static final String[] SYNTAX={"[create]::obj!by(int), x\n[set]::x => 7\n[io]::println!(x)","[create]::obj!by(IntArray), arr\n[set]::length.arr => 3\n[set]::arr`0 => 10\n[io]::println!(arr`0)","[io]::println!([math]::mul (6, 7))","[io]::println!([world]::Depth)","[io]::println.(\"**literal**\")","% comment\n[io]::println!(42)"};
 public static void maintain(Hero hero){if(RingOfInformation.bonus(hero)>0)Buff.affect(hero,Tracker.class);}
 public static class Tracker extends Buff {
  private int elapsed,serial;private transient Future<String> pending;
  private String[] readings;
  {revivePersists=true;}
  private void deliver(String text){serial++;String title=Messages.get(this,"title")+" "+serial;Notes.add(new Notes.CustomRecord(title,text));GLog.i(Messages.get(this,"received"),title);}
  @Override public boolean act(){int bonus=RingOfInformation.bonus(target);if(target!=Dungeon.hero||!target.isAlive()){detach();return true;}
   if(bonus<=0){if(pending!=null){BytecodeLogs.cancel(pending);pending=null;}spend(TICK);return true;}
   if(pending!=null&&pending.isDone()){try{deliver(pending.get());}catch(Exception ignored){}pending=null;}
   if(++elapsed>=V7Rules.infoInterval(bonus)&&pending==null){elapsed=0;int choice=Random.Int(3);if(choice==0){if(readings==null)readings=Gdx.files.internal("apd/v7_information.tsv").readString("UTF-8").split("\n");if(readings.length>0)deliver(readings[Random.Int(readings.length)].replace('\t',' '));}else if(choice==1){try{pending=BytecodeLogs.submitAddress(Random.Long());}catch(RejectedExecutionException ignored){elapsed=V7Rules.infoInterval(bonus)-1;}}else deliver(SYNTAX[Random.Int(SYNTAX.length)]);}
   spend(TICK);return true;
  }
  @Override public void detach(){BytecodeLogs.cancel(pending);pending=null;super.detach();}
  @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("elapsed",elapsed);b.put("serial",serial);}
  @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);elapsed=b.getInt("elapsed");serial=b.getInt("serial");}
 }
}
