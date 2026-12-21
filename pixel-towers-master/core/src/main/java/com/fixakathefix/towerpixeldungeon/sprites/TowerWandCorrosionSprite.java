package com.fixakathefix.towerpixeldungeon.sprites;

import com.fixakathefix.towerpixeldungeon.Assets;
import com.fixakathefix.towerpixeldungeon.effects.MagicMissile;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;

public class TowerWandCorrosionSprite extends MobSprite {

    public TowerWandCorrosionSprite() {
        super();

        texture(Assets.Sprites.TOWERWAND);

        TextureFilm frames = new TextureFilm(texture, 16, 16);

        idle = new MovieClip.Animation(4, true);
        idle.frames(frames, 88, 89, 90, 91);

        run = idle.clone();

        attack = new MovieClip.Animation(12, false);
        attack.frames(frames, 92, 93, 94, 95);

        die = new MovieClip.Animation(1, false);
        die.frames(frames, 88);

        play(idle);
    }

    @Override
    public void attack(int cell) {
        super.zap(cell);

        MagicMissile.boltFromChar(parent,
                MagicMissile.CORROSION,
                this,
                cell,
                new Callback() {
                    @Override
                    public void call() {
                        ch.onAttackComplete();
                    }
                });
    }
}
