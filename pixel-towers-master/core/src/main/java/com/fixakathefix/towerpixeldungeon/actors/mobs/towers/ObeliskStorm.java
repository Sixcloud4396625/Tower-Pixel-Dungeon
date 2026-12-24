package com.fixakathefix.towerpixeldungeon.actors.mobs.towers;

import com.fixakathefix.towerpixeldungeon.Dungeon;
import com.fixakathefix.towerpixeldungeon.actors.Char;
import com.fixakathefix.towerpixeldungeon.sprites.ObeliskStormSprite;

/** A stationary offensive obelisk that attacks enemies with chain lightning. */
public class ObeliskStorm extends TowerLightning1 {

    {
        HP = HT = 15;
        spriteClass = ObeliskStormSprite.class;
        attackRange = 8;
        baseAttackDelay = 3f;
        cost = 0;
        upgrade1Cost = 0;
        damageMin = 7;
        damageMax = 12;
        upgCount = 0;
        sellable = false;
        maxChainLength = 2;
        if (Dungeon.hero != null) HP = HT = Dungeon.hero.lvl * 5 + 15;
    }

    @Override
    public int attackSkill(Char target) {
        return 1000000;
    }
}
