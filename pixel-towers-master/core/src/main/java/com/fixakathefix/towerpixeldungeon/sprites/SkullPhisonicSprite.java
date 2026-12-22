package com.fixakathefix.towerpixeldungeon.sprites;

/**
 * Crimson Phisonic variant of the Demonic Skull.
 * It deliberately reuses the Demonic Skull's horned silhouette and
 * animation frames so it keeps the same demonic identity, with a darker
 * blood-red palette for the Phisonic version.
 */
public class SkullPhisonicSprite extends SkullDemonicSprite {

    public SkullPhisonicSprite() {
        super();
        applyCrimsonPalette();
    }

    private void applyCrimsonPalette() {
        // Preserve the Demonic Skull's shading while shifting its green
        // palette to a deeper, more aggressive crimson.
        ra = 1.0f;
        ga = 0.12f;
        ba = 0.10f;
    }

    @Override
    public void resetColor() {
        super.resetColor();
        applyCrimsonPalette();
    }
}
