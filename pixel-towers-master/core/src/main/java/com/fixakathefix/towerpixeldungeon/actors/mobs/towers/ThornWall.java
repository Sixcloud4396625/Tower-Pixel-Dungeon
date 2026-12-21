package com.fixakathefix.towerpixeldungeon.actors.mobs.towers;

import com.fixakathefix.towerpixeldungeon.actors.DamageSource;
import com.fixakathefix.towerpixeldungeon.actors.mobs.Mob;
import com.fixakathefix.towerpixeldungeon.sprites.CharSprite;
import com.fixakathefix.towerpixeldungeon.sprites.walls.TowerWallSpikeSprite;

/**
 * A defensive wall covered in thorny growth. It returns a portion of nearby
 * physical attackers' damage to them.
 *
 * The current build reuses the spiked-wall animation until dedicated thorn
 * artwork is added.
 */
public class ThornWall extends TowerCWall {

    {
        spriteClass = TowerWallSpikeSprite.class;
        HP = HT = 700;
        cost = 1200;
        damageMin = 0;
        damageMax = 0;
        defMin = 2;
        defMax = 8;
        upgCount = 0;
        state = PASSIVE;
    }

    @Override
    public void damage(int dmg, Object src) {
        if (src instanceof Mob && distance((Mob) src) <= 1
                && !DamageSource.MAGICAL.contains(src)) {
            ((Mob) src).damage(Math.max(1, dmg / 4), this);
        }
        super.damage(dmg, src);
    }

    @Override
    public CharSprite sprite() {
        CharSprite sprite = super.sprite();
        return sprite;
    }
}
