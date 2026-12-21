package com.fixakathefix.towerpixeldungeon.actors.mobs.towers;

import com.fixakathefix.towerpixeldungeon.actors.buffs.Burning;
import com.fixakathefix.towerpixeldungeon.sprites.CharSprite;
import com.fixakathefix.towerpixeldungeon.sprites.walls.TowerWallObsidianSprite;

/** A massive wall of dark volcanic glass, built to withstand heavy assaults. */
public class ObsidianWall extends TowerCWall {

    {
        spriteClass = TowerWallObsidianSprite.class;
        HP = HT = 1500;
        cost = 2200;
        damageMin = 0;
        damageMax = 0;
        defMin = 4;
        defMax = 10;
        upgCount = 0;
        immunities.add(Burning.class);
        state = PASSIVE;
    }

    @Override
    public CharSprite sprite() {
        TowerWallObsidianSprite sprite = (TowerWallObsidianSprite) super.sprite();
        if (HP < HT * 0.3f) {
            sprite.broken();
        } else if (HP < HT * 0.6f) {
            sprite.cracked();
        } else {
            sprite.idle();
        }
        return sprite;
    }
}
