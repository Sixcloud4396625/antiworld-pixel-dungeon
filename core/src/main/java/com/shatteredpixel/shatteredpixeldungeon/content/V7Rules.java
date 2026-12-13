// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
/** Pure geometry and balance for CLI testing. Coordinates never wrap at map edges. */
public final class V7Rules {
 private V7Rules(){}
 public static int size(int bonus,int w,int h){return (int)Math.min(Math.max(1L,1L+bonus),Math.max(1,Math.min(w,h)-2));}
 public static int[] body(int w,int h,int at,int n){if(w<3||h<3||at<0||at>=w*h)return new int[0];n=Math.max(1,Math.min(n,Math.min(w,h)-2));if(n==1)return new int[]{at};int x=Math.max(1,Math.min(w-1-n,at%w-(n-1)/2));int y=Math.max(1,Math.min(h-1-n,at/w-(n-1)/2));int[] a=new int[n*n];for(int i=0;i<a.length;i++)a[i]=(y+i/n)*w+x+i%n;return a;}
 public static int left(int w,int at,int n){return Math.max(1,Math.min(w-1-n,at%w-(n-1)/2));}
 public static int top(int w,int h,int at,int n){return Math.max(1,Math.min(h-1-n,at/w-(n-1)/2));}
 public static boolean contains(int w,int h,int at,int n,int c){if(n==1)return at==c;if(c<0||c>=w*h)return false;int x=left(w,at,n),y=top(w,h,at,n);return c%w>=x&&c%w<x+n&&c/w>=y&&c/w<y+n;}
 /** Rectangle test for all potential movement anchors in O(width*height). */
 public static boolean[] footprintMask(int w,int h,int n,boolean[] allowed){if(n<=1)return allowed;int stride=w+1;int[] bad=new int[stride*(h+1)];for(int y=0;y<h;y++)for(int x=0;x<w;x++){int i=(y+1)*stride+x+1;bad[i]=(allowed[y*w+x]?0:1)+bad[i-1]+bad[i-stride]-bad[i-stride-1];}boolean[] result=new boolean[w*h];for(int at=0;at<result.length;at++){if(at%w==0||at%w==w-1||at/w==0||at/w==h-1)continue;int x=left(w,at,n),y=top(w,h,at,n);result[at]=bad[(y+n)*stride+x+n]-bad[y*stride+x+n]-bad[(y+n)*stride+x]+bad[y*stride+x]==0;}return result;}
 public static int rectangleDistance(int w,int h,int at,int n,int cell){if(n==1)return distance(w,at,cell);int x=left(w,at,n),y=top(w,h,at,n);return Math.max(Math.max(x-cell%w,cell%w-x-n+1),Math.max(y-cell/w,cell/w-y-n+1))>0?Math.max(Math.max(x-cell%w,cell%w-x-n+1),Math.max(y-cell/w,cell/w-y-n+1)):0;}
 public static int distance(int w,int a,int b){return Math.max(Math.abs(a%w-b%w),Math.abs(a/w-b/w));}
 /** Cells newly covered by a move, without double-counting the old footprint. */
 public static int[] leadingEdge(int w,int h,int from,int to,int n){return java.util.Arrays.stream(body(w,h,to,n)).filter(c->!contains(w,h,from,n,c)).toArray();}
 public static float hungerMultiplier(int bonus){return 1f+.05f*Math.max(0,bonus);}
 public static int extraCapacity(int bonus){return (int)Math.min(Integer.MAX_VALUE-100L,4L*Math.max(0,bonus));}
 public static int stepDamage(int bonus){return Math.max(1,bonus*2);}
 public static int infoInterval(int bonus){return Math.max(1,(int)Math.round(150/(1+.2*Math.max(0,bonus-1))));}
 public static double weightedChance(double p,double factor){if(p<=0)return 0;if(p>=1||Double.isInfinite(factor))return 1;return p*factor/(1-p+p*factor);}
 public static int halfCurrent(int hp){return Math.max(0,hp/2);}
 /** Standard ring deck: disabled rewards get no tickets; fractional weights preserve rare items. */
 public static float ringWeight(float weight,boolean enabled,boolean deck,double roll){
  if(!enabled)return 0;
  return deck&&weight<1?(roll<weight?1:0):weight;
 }
 /** Preserve saved native ticket counts; new entries keep their fresh values. */
 public static void restoreRingDeck(float[] current,float[] saved,float[] allowed,int legacySize){
  if(saved.length!=legacySize&&saved.length!=current.length)return;
  for(int i=0;i<saved.length;i++)current[i]=allowed[i]>0?Math.max(0,saved[i]):0;
 }
}
