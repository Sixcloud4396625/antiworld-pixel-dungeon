// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.content.AncientContent;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.journal.AncientBookPage;
import com.shatteredpixel.shatteredpixeldungeon.journal.*;
import java.util.ArrayDeque;
/** Stable distribution over the 24 non-boss floors of the Ancient Expanses. */
public final class AncientDocumentPlacement {
    private AncientDocumentPlacement(){}
    public static void place(Level l){
        int depth=Dungeon.depth;
        if(Dungeon.branch!=AncientContent.BRANCH||depth<11||depth>39||depth%5==0||Dungeon.debugRun||Dungeon.daily||Dungeon.dailyReplay)return;
        int slot=(depth-11)-(depth-11)/5;
        for(int i=0;i<AncientDocuments.PAGES.length;i++){
            if(i*24/AncientDocuments.PAGES.length!=slot)continue;
            String[] p=AncientDocuments.PAGES[i];Document d=Document.valueOf(p[0]);String key=p[1];
            if(d.isPageFound(key)||present(l,d,key))continue;
            int cell=free(l);if(cell<0)continue;
            Heap heap=new Heap();heap.pos=cell;heap.items.add(new AncientBookPage(d,key));l.heaps.put(cell,heap);
        }
    }
    private static boolean present(Level l,Document d,String key){
        for(Heap heap:l.heaps.valueList())for(Item item:heap.items)if(item instanceof AncientBookPage){AncientBookPage p=(AncientBookPage)item;if(p.document()==d&&key.equals(p.page()))return true;}
        return false;
    }
    private static int free(Level l){
        int start=l.entrance();if(start<0||start>=l.length())return -1;
        boolean[] seen=new boolean[l.length()];ArrayDeque<Integer> q=new ArrayDeque<>();q.add(start);seen[start]=true;
        int[] dx={1,-1,0,0},dy={0,0,1,-1};
        while(!q.isEmpty()){
            int c=q.removeFirst();
            if(l.insideMap(c)&&l.passable[c]&&!l.solid[c]&&!l.pit[c]&&!l.avoid[c]&&l.getTransition(c)==null&&l.heaps.get(c)==null&&l.traps.get(c)==null&&l.plants.get(c)==null&&l.findMob(c)==null&&(Dungeon.hero==null||Dungeon.hero.pos!=c))return c;
            int x=c%l.width(),y=c/l.width();for(int k=0;k<4;k++){
                int xx=x+dx[k],yy=y+dy[k];if(xx<0||xx>=l.width()||yy<0||yy>=l.height())continue;int n=xx+yy*l.width();
                if(!seen[n]&&l.insideMap(n)&&l.passable[n]&&!l.solid[n]&&!l.pit[n]&&!l.avoid[n]){seen[n]=true;q.addLast(n);}
            }
        }return -1;
    }
}
