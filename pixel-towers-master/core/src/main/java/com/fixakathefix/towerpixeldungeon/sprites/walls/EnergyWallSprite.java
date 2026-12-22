package com.fixakathefix.towerpixeldungeon.sprites.walls;

import com.fixakathefix.towerpixeldungeon.Assets;
import com.fixakathefix.towerpixeldungeon.actors.Char;
import com.fixakathefix.towerpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;

/** Energy wall: blue crystalline ice-like panels instead of ordinary masonry. */
public class EnergyWallSprite extends MobSprite {

    private Animation cracked;
    private Animation broken;

    public EnergyWallSprite() {
        super();
        texture(Assets.Sprites.ICE_WALL);
        TextureFilm frames = new TextureFilm(texture, 16, 16);

        idle = new Animation(1, true);
        idle.frames(frames, 0);
        attack = idle.clone();
        run = idle.clone();

        cracked = new Animation(1, true);
        cracked.frames(frames, 1);
        broken = new Animation(1, true);
        broken.frames(frames, 2);
        die = broken.clone();

        play(idle);
        applyTint();
    }

    private void applyTint() { hardlight(0.20f, 0.62f, 1.0f); }

    @Override public void resetColor() { super.resetColor(); applyTint(); }
    public void cracked() { play(cracked); }
    public void broken() { play(broken); }

    @Override public void idle() {
        if (ch == null) play(idle); else linkVisuals(ch);
    }
    @Override public void showAlert() {}
    @Override public void showLost() {}
    @Override public void showSleep() {}

    @Override public void linkVisuals(Char ch) {
        super.linkVisuals(ch);
        applyTint();
        if (ch.HP < 0.3f * ch.HT) broken();
        else if (ch.HP < 0.6f * ch.HT) cracked();
        else play(idle);
    }
}
