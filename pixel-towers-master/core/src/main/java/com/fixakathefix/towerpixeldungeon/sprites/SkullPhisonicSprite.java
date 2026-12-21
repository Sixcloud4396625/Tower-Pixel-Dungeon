package com.fixakathefix.towerpixeldungeon.sprites;

/**
 * Red palette variant of the Demonic Skull sprite.
 * Reuses the existing Demonic Skull animation frames.
 */
public class SkullPhisonicSprite extends SkullDemonicSprite {

    public SkullPhisonicSprite() {
        super();
        applyRedPalette();
    }

    private void applyRedPalette() {
        // Keep the original frame shading while shifting the palette to red.
        ra = 1.0f;
        ga = 0.28f;
        ba = 0.28f;
    }

    @Override
    public void resetColor() {
        super.resetColor();
        applyRedPalette();
    }
}
