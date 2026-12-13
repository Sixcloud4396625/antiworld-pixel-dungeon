// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.debug.DevToolsAPI;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.jpm.AddressReconstructor;
import com.shatteredpixel.shatteredpixeldungeon.jpm.JpmFragmentBook;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.*;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.Reflection;
import java.util.*;

/** Dev-only visual registry browser. Addresses are recovered, never read from a plaintext table. */
public final class DevCatalog extends Window {
    private static String msg(String key){return Messages.get(DevCatalog.class,key);}
    private static String label(Class<?> type){
        String name=Messages.get(type,"name");
        return Messages.NO_TEXT_FOUND.equals(name)?type.getSimpleName():name;
    }
    public static void open(boolean mobs,String query){if(DevToolsAPI.canUse()) GameScene.show(new DevCatalog(mobs,query));}
    private DevCatalog(boolean mobs,String query){
        int w=PixelScene.landscape()?216:126, h=PixelScene.landscape()?130:180;
        resize(w,h);
        RedButton search=new RedButton(msg(mobs?"search_mobs":"search_items")){
            @Override protected void onClick(){hide();GameScene.show(new WndTextInput(msg("title"),msg("filter"),query,80,false,msg("ok"),msg("cancel")){
                @Override public void onSelect(boolean yes,String text){open(mobs,yes?text:query);}
            });}
        }; search.setRect(0,0,w,18);add(search);
        ScrollingGridPane grid=new ScrollingGridPane();add(grid);
        List<Class<?>> types=new ArrayList<>();
        if(mobs)types.addAll(DevToolsAPI.mobs());else types.addAll(DevToolsAPI.items());
        String q=query.toLowerCase(Locale.ROOT);
        for(Class<?> type:types){
            if(!(label(type)+" "+type.getName()).toLowerCase(Locale.ROOT).contains(q))continue;
            Image picture;
            try {
                if(mobs){Mob mob=Reflection.newInstance(type.asSubclass(Mob.class));picture=mob!=null&&mob.spriteClass!=null?mob.sprite():Icons.get(Icons.INFO);}
                else {Item item=DevToolsAPI.make(type.asSubclass(Item.class));picture=item==null?Icons.get(Icons.INFO):new ItemSprite(item.image(),null);}
            }catch(RuntimeException e){picture=Icons.get(Icons.INFO);}
            if(picture==null)picture=Icons.get(Icons.INFO);
            grid.addItem(new ScrollingGridPane.GridItem(picture){
                @Override public boolean onClick(float x,float y){if(!inside(x,y))return false;actions(type,mobs);return true;}
            });
        }
        grid.setRect(0,20,w,h-20);
    }
    private static void actions(Class<?> type,boolean mobs){
        GameScene.show(new WndOptions(label(type),type.getSimpleName(),msg(mobs?"spawn":"give"),msg("calculate")){
            @Override protected void onSelect(int i){if(!DevToolsAPI.canUse())return;
                if(i==1){calculate(type);return;}
                if(mobs){if(!DevToolsAPI.spawn(type.asSubclass(Mob.class)))GameScene.show(new WndMessage(msg("no_spawn")));}
                else GameScene.show(new WndTextInput(label(type),msg("give_desc"),"0 1",24,false,msg("ok"),msg("cancel")){
                    @Override public void onSelect(boolean yes,String text){if(!yes||!DevToolsAPI.canUse())return;
                        try{String[] a=text.trim().split("\\s+");if(a.length!=2)throw new IllegalArgumentException();DevToolsAPI.give(type.asSubclass(Item.class),Integer.parseInt(a[0]),Integer.parseInt(a[1]));}
                        catch(RuntimeException ex){GameScene.show(new WndMessage(msg("invalid")));}
                    }
                });
            }
        });
    }
    private static void calculate(Class<?> type){
        String key="class:"+type.getName();
        if(JpmFragmentBook.hash(key)==null){GameScene.show(new WndMessage(msg("no_fragments")));return;}
        GameScene.show(new RecoveryWindow(key));
    }
    /** Worker reports only counters; the result is displayed after full hash verification. */
    private static final class RecoveryWindow extends Window {
        private final long max;
        private volatile long attempts;
        private volatile String result;
        private final Thread worker;
        private final RenderedTextBlock label;
        RecoveryWindow(String key){
            max=AddressReconstructor.maximum(key);resize(126,74);
            label=PixelScene.renderTextBlock("JPM2",7);label.maxWidth(122);label.setPos(2,2);add(label);
            RedButton close=new RedButton(msg("close")){@Override protected void onClick(){hide();}};close.setRect(0,56,126,18);add(close);
            worker=new Thread(()->{
                try{var r=AddressReconstructor.recover(key,n->attempts=n);result=r.formatted()+"\n"+r.attempts+" / "+r.maximum;}
                catch(RuntimeException ex){result=msg("recovery_failed");}
            },"DEV-JPM2");worker.setDaemon(true);worker.start();
        }
        @Override public void update(){super.update();String text=result==null?"JPM2\n"+attempts+" / "+max:result;if(!text.equals(label.text()))label.text(text,122);}
        @Override public void destroy(){worker.interrupt();super.destroy();}
    }
}
