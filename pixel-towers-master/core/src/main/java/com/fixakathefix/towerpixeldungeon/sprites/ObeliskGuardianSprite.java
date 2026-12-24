package com.fixakathefix.towerpixeldungeon.sprites;

import com.fixakathefix.towerpixeldungeon.Assets;
import com.watabou.noosa.TextureFilm;

/** Custom single-frame pixel-art sprite for the Guardian Obelisk. */
public class ObeliskGuardianSprite extends MobSprite {

    public ObeliskGuardianSprite() {
        super();
        texture( Assets.Sprites.OBELISK_GUARDIAN );
        TextureFilm frames = new TextureFilm( texture, 24, 32 );

        idle = new Animation( 4, true );
        idle.frames( frames, 0 );
        run = new Animation( 4, true );
        run.frames( frames, 0 );
        attack = new Animation( 5, false );
        attack.frames( frames, 0 );
        die = new Animation( 7, false );
        die.frames( frames, 0 );

        play( idle );
    }
}
