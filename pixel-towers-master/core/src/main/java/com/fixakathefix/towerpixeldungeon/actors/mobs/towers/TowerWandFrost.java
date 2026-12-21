package com.fixakathefix.towerpixeldungeon.actors.mobs.towers;

import com.fixakathefix.towerpixeldungeon.actors.Char;
import com.fixakathefix.towerpixeldungeon.actors.buffs.Buff;
import com.fixakathefix.towerpixeldungeon.actors.buffs.Chill;
import com.fixakathefix.towerpixeldungeon.actors.buffs.Frost;
import com.fixakathefix.towerpixeldungeon.sprites.TowerWandFrostSprite;
import com.watabou.utils.Random;

public class TowerWandFrost extends TowerWand3 {

    {
        HP = HT = 100;
        spriteClass = TowerWandFrostSprite.class;

        attackRange = 7;
        upgCount = 0;
        baseAttackDelay = 2.0f;

        cost = 2200;
        upgrade1Cost = 1200;
        damageMin = 12;
        damageMax = 18;
    }

    @Override
    public int attackSkill(Char target) {
        return 100;
    }

    @Override
    public int attackProc(Char enemy, int damage) {
        if (Random.Float() < 0.12f) {
            Buff.affect(enemy, Frost.class, 1f);
        } else {
            Buff.prolong(enemy, Chill.class, 3f);
        }
        return damage;
    }
}
