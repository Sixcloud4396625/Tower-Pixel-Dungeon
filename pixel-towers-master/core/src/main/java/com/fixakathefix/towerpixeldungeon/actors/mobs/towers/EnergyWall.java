package com.fixakathefix.towerpixeldungeon.actors.mobs.towers;

import com.fixakathefix.towerpixeldungeon.actors.buffs.Barrier;
import com.fixakathefix.towerpixeldungeon.actors.buffs.Buff;
import com.fixakathefix.towerpixeldungeon.sprites.walls.EnergyWallSprite;

/** An energy barrier that converts part of incoming damage into a regenerating shield. */
public class EnergyWall extends TowerCWall {

    private static final int MAX_ENERGY_SHIELD = 300;

    {
        spriteClass = EnergyWallSprite.class;
        HP = HT = 900;
        cost = 1900;
        damageMin = damageMax = 0;
        defMin = 2;
        defMax = 8;
        upgCount = 0;
        state = PASSIVE;
    }

    @Override
    public void damage(int dmg, Object src) {
        if (dmg > 0) {
            // The wall stores half of each hit as barrier energy for the next attack.
            int stored = Math.max(1, dmg / 2);
        }
        super.damage(dmg, src);
        if (dmg > 0 && isAlive()) {
            Barrier shield = buff(Barrier.class);
            if (shield == null) shield = Buff.affect(this, Barrier.class);
            shield.incShield(Math.min(Math.max(1, dmg / 2),
                    Math.max(0, MAX_ENERGY_SHIELD - shield.shielding())));
        }
    }
}
