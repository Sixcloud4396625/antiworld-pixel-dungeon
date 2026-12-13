// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.content.V7Rules;
import com.watabou.utils.PathFinder;
import java.util.Arrays;
import java.util.PriorityQueue;

/** Weighted anchor routing for a square footprint. No live game state: CLI-testable. */
public final class GiantPathing {
    private GiantPathing() {}
    private static final int[] DX={-1,1,0,0,-1,1,-1,1}, DY={0,0,-1,1,-1,-1,1,1};
    private static final class Node implements Comparable<Node>{
        final int cell;final long cost;
        Node(int cell,long cost){this.cell=cell;this.cost=cost;}
        public int compareTo(Node other){int c=Long.compare(cost,other.cost);return c!=0?c:Integer.compare(cell,other.cell);}
    }
    /** Integral-image sums provide O(1) footprint and newly covered strip costs. */
    private static final class Sums{
        final int w;final int[] sums;
        Sums(int w,int h,boolean[] cells){this.w=w+1;sums=new int[this.w*(h+1)];for(int y=0;y<h;y++)for(int x=0;x<w;x++){int p=(y+1)*this.w+x+1;sums[p]=(cells[y*w+x]?1:0)+sums[p-1]+sums[p-this.w]-sums[p-this.w-1];}}
        int count(int x,int y,int right,int bottom){if(right<=x||bottom<=y)return 0;return sums[bottom*w+right]-sums[y*w+right]-sums[bottom*w+x]+sums[y*w+x];}
        int entered(int x,int y,int nx,int ny,int n){return count(nx,ny,nx+n,ny+n)-count(Math.max(x,nx),Math.max(y,ny),Math.min(x+n,nx+n),Math.min(y+n,ny+n));}
    }
    /** contact: -1 = anchor goal, 0 = cover goal, 1 = reach goal from edge. */
    public static PathFinder.Path find(int w,int h,int n,int start,int goal,boolean[] allowed,boolean[] walls,boolean[] danger,boolean[] unknown,boolean forced,int contact){
        int len=w*h;if(start<0||start>=len||goal<0||goal>=len||start==goal)return null;
        boolean[] anchors=V7Rules.footprintMask(w,h,n,allowed);
        Sums wallSum=new Sums(w,h,walls),riskSum=new Sums(w,h,danger),unknownSum=new Sums(w,h,unknown);
        long[] cost=new long[len];int[] prev=new int[len];Arrays.fill(cost,Long.MAX_VALUE);Arrays.fill(prev,-1);
        PriorityQueue<Node> queue=new PriorityQueue<>();cost[start]=0;queue.add(new Node(start,0));
        while(!queue.isEmpty()){
            Node node=queue.remove();int at=node.cell;if(node.cost!=cost[at])continue;
            if(contact<0?at==goal:V7Rules.rectangleDistance(w,h,at,n,goal)<=contact){
                PathFinder.Path path=new PathFinder.Path();for(int p=at;p!=start;p=prev[p])path.addFirst(p);return path;
            }
            int x=at%w,y=at/w,ox=V7Rules.left(w,at,n),oy=V7Rules.top(w,h,at,n);
            int oldRisk=riskSum.count(ox,oy,ox+n,oy+n);
            for(int i=0;i<8;i++){
                int xx=x+DX[i],yy=y+DY[i];if(xx<=0||yy<=0||xx>=w-1||yy>=h-1)continue;
                int to=yy*w+xx;if(!anchors[to])continue;
                int nx=V7Rules.left(w,to,n),ny=V7Rules.top(w,h,to,n);
                int risky=riskSum.entered(ox,oy,nx,ny,n);
                // Escape existing hazards, but don't step into additional danger without consent.
                if(!forced&&risky>0&&(oldRisk==0||riskSum.count(nx,ny,nx+n,ny+n)>=oldRisk))continue;
                long next=node.cost+10L+12L*wallSum.entered(ox,oy,nx,ny,n)+unknownSum.entered(ox,oy,nx,ny,n);
                if(!forced)next+=100L*risky;
                if(next<cost[to]){cost[to]=next;prev[to]=at;queue.add(new Node(to,next));}
            }
        }
        return null;
    }
}
