package com.fixakathefix.towerpixeldungeon.sprites.walls;

/** Green-tinted thorn wall sprite; restores its tint after the standard hit flash. */
public class ThornWallSprite extends TowerWallSpikeSprite {

    private static final float TINT_R = 0.25f;
    private static final float TINT_G = 1.0f;
    private static final float TINT_B = 0.25f;

    public ThornWallSprite() {
        super();
        applyThornTint();
    }

    private void applyThornTint() {
        hardlight(TINT_R, TINT_G, TINT_B);
    }

    @Override
    public void resetColor() {
        super.resetColor();
        applyThornTint();
    }
}
