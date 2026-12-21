package com.fixakathefix.towerpixeldungeon.actors.mobs.towers;

import com.fixakathefix.towerpixeldungeon.actors.Char;
import com.fixakathefix.towerpixeldungeon.actors.buffs.Buff;
import com.fixakathefix.towerpixeldungeon.actors.buffs.Corrosion;
import com.fixakathefix.towerpixeldungeon.sprites.TowerWandCorrosionSprite;

public class TowerWandCorrosion extends TowerWand3 {

    {
        HP = HT = 100;
        spriteClass = TowerWandCorrosionSprite.class;

        attackRange = 7;
        upgCount = 0;
        baseAttackDelay = 2.0f;

        cost = 2200;
        damageMin = 12;
        damageMax = 18;
    }

    @Override
    public int attackSkill(Char target) {
        return 100;
    }

    @Override
    public int attackProc(Char enemy, int damage) {
        Buff.affect(enemy, Corrosion.class).set(4f, 2, getClass());
        return damage;
    }
}
