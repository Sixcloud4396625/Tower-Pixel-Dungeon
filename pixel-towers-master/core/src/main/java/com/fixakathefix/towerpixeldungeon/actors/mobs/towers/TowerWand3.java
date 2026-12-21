package com.fixakathefix.towerpixeldungeon.actors.mobs.towers;

import com.fixakathefix.towerpixeldungeon.sprites.TowerWand3Sprite;

public class TowerWand3 extends TowerWand2 {
    {
        HP = HT = 120;
        spriteClass = TowerWand3Sprite.class;//dpt/c = 0.007333

        upgCount = 1;

        upgradeLevel = 15;
        upgrade1Cost = 1200;

        cost = 1000;
        damageMin = 21;
        damageMax = 23;
    }
}
