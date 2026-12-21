package com.fixakathefix.towerpixeldungeon.items.towerspawners;

import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.Tower;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.TowerWand1;
import com.fixakathefix.towerpixeldungeon.sprites.ItemSpriteSheet;

public class SpawnerWand extends TowerSpawner {

    {
        image = ItemSpriteSheet.TOWERSPAWNER_WAND;
        stackable = true;
        defaultAction = AC_THROW;
        instanceOfTower = new TowerWand1();
    }

    public SpawnerWand() {
        super();
    }

    public SpawnerWand(Tower tower) {
        this();
        instanceOfTower = tower;
    }

    @Override
    public int value() {
        return instanceOfTower.getClass() == TowerWand1.class ? 40 : 100;
    }
}
