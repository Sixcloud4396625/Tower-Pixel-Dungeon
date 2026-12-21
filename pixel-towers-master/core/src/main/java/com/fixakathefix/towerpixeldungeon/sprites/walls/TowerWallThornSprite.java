package com.fixakathefix.towerpixeldungeon.sprites.walls;

import com.fixakathefix.towerpixeldungeon.sprites.walls.TowerWallSpikeSprite;

/** Thorn Wall keeps its green tint through damage flashes and color resets. */
public class TowerWallThornSprite extends TowerWallSpikeSprite {

    private static final float GREEN_R = 0.25f;
    private static final float GREEN_G = 1f;
    private static final float GREEN_B = 0.25f;

    public TowerWallThornSprite() {
        super();
        applyThornTint();
    }

    private void applyThornTint() {
        hardlight(GREEN_R, GREEN_G, GREEN_B);
    }

    @Override
    public void flash() {
        // Keep the wall green instead of using CharSprite's white damage flash.
        applyThornTint();
    }

    @Override
    public void resetColor() {
        super.resetColor();
        applyThornTint();
    }
}
