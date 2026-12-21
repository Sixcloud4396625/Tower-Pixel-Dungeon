package com.fixakathefix.towerpixeldungeon.sprites.walls;

import com.fixakathefix.towerpixeldungeon.Assets;
import com.fixakathefix.towerpixeldungeon.actors.Char;
import com.fixakathefix.towerpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

/** Dark stone wall with a persistent crimson tint. */
public class DemonicWallSprite extends MobSprite {

    private Animation cracked;
    private Animation broken;

    public DemonicWallSprite() {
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
        applyTint();
    }

    private void applyTint() { hardlight(0.75f, 0.18f, 0.18f); }

    @Override public void resetColor() { super.resetColor(); applyTint(); }
    public void cracked() { play(cracked); }
    public void broken() { play(broken); }
    @Override public void idle() { if (ch == null) play(idle); else linkVisuals(ch); }
    @Override public void showAlert() {}
    @Override public void showLost() {}
    @Override public void showSleep() {}

    @Override
    public void linkVisuals(Char ch) {
        super.linkVisuals(ch);
        applyTint();
        if (ch.HP < 0.3f * ch.HT) broken();
        else if (ch.HP < 0.6f * ch.HT) cracked();
        else play(idle);
    }
}
