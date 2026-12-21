package com.fixakathefix.towerpixeldungeon.actors.mobs.towers;

import com.fixakathefix.towerpixeldungeon.actors.buffs.Buff;
import com.fixakathefix.towerpixeldungeon.actors.buffs.Cripple;
import com.fixakathefix.towerpixeldungeon.actors.mobs.Mob;
import com.fixakathefix.towerpixeldungeon.sprites.walls.DemonicWallSprite;

/** A cursed stone wall that slows nearby attackers. */
public class DemonicWall extends TowerCWall {

    {
        spriteClass = DemonicWallSprite.class;
        HP = HT = 1200;
        cost = 2000;
        damageMin = damageMax = 0;
        defMin = 3;
        defMax = 10;
        upgCount = 0;
        state = PASSIVE;
    }

    @Override
    public void damage(int dmg, Object src) {
        if (src instanceof Mob && distance((Mob) src) <= 1) {
            Buff.affect((Mob) src, Cripple.class, 3f);
        }
        super.damage(dmg, src);
    }
}
