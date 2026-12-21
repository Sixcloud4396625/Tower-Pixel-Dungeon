package com.fixakathefix.towerpixeldungeon.sprites.walls;

import com.fixakathefix.towerpixeldungeon.Assets;
import com.fixakathefix.towerpixeldungeon.actors.Char;
import com.fixakathefix.towerpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

public class TowerWallObsidianSprite extends MobSprite {

    private Animation cracked;
    private Animation broken;

    private static final float TINT_R = 0.28f;
    private static final float TINT_G = 0.32f;
    private static final float TINT_B = 0.42f;

    public TowerWallObsidianSprite() {
        super();
        texture(Assets.Sprites.TOWERWALL);
        TextureFilm frames = new TextureFilm(texture, 16, 16);

        idle = new Animation(1, true);
        idle.frames(frames, 32);
        attack = idle.clone();
        run = idle.clone();

        cracked = new Animation(1, true);
        cracked.frames(frames, 33);
        broken = new Animation(1, true);
        broken.frames(frames, 34);
        die = broken.clone();

        play(idle);
        applyObsidianTint();
    }

    private void applyObsidianTint() {
        hardlight(TINT_R, TINT_G, TINT_B);
    }

    @Override
    public void resetColor() {
        super.resetColor();
        applyObsidianTint();
    }

    public void cracked() {
        play(cracked);
    }

    public void broken() {
        play(broken);
    }

    @Override
    public void idle() {
        if (ch == null) play(idle); else linkVisuals(ch);
    }

    @Override public void showAlert() {}
    @Override public void showLost() {}
    @Override public void showSleep() {}

    @Override
    public void linkVisuals(Char ch) {
        super.linkVisuals(ch);
        applyObsidianTint();
        if (ch.HP < 0.3f * ch.HT) {
            broken();
        } else if (ch.HP < 0.6f * ch.HT) {
            cracked();
        } else {
            play(idle);
        }
    }

    @Override
    public void move(int from, int to) {
        linkVisuals(ch);
        super.move(from, to);
        linkVisuals(ch);
    }
}
