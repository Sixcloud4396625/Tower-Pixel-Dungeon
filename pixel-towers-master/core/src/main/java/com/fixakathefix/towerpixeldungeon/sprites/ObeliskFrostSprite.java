package com.fixakathefix.towerpixeldungeon.sprites;

import com.fixakathefix.towerpixeldungeon.Assets;
import com.watabou.noosa.TextureFilm;

/** Dedicated pixel-art sprite for the Frost Obelisk. */
public class ObeliskFrostSprite extends MobSprite {

    public ObeliskFrostSprite() {
        super();
        texture(Assets.Sprites.OBELISK_FROST);
        TextureFilm frames = new TextureFilm(texture, 24, 32);

        idle = new Animation(4, true);
        idle.frames(frames, 0);
        run = new Animation(4, true);
        run.frames(frames, 0);
        attack = new Animation(5, false);
        attack.frames(frames, 0);
        die = new Animation(7, false);
        die.frames(frames, 0);

        play(idle);
    }
}
