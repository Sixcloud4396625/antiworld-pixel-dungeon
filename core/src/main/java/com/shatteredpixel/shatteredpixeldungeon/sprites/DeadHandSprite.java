// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
public class DeadHandSprite extends MobSprite {
    public DeadHandSprite(){
        texture("sprites/dead_hand.png");TextureFilm f=new TextureFilm(texture,16,16);
        idle=new Animation(3,true);idle.frames(f,0,1);
        run=new Animation(10,true);run.frames(f,0,1,2,1);
        attack=new Animation(12,false);attack.frames(f,0,3,0);
        die=new Animation(8,false);die.frames(f,0,4,5);
        play(idle);
    }
}
