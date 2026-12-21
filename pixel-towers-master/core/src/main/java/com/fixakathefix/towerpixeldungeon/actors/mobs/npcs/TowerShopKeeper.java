package com.fixakathefix.towerpixeldungeon.actors.mobs.npcs;

import com.fixakathefix.towerpixeldungeon.Dungeon;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.Tower;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.TowerWandCorrosion;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.TowerWandFireball;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.TowerWandFrost;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.TowerWandLightning;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.TowerWandPrismatic;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.TowerWandWarding;
import com.fixakathefix.towerpixeldungeon.items.Generator;
import com.fixakathefix.towerpixeldungeon.items.Item;
import com.fixakathefix.towerpixeldungeon.items.towerspawners.SpawnerWand;
import com.fixakathefix.towerpixeldungeon.sprites.GnollShopkeeperSprite;
import com.fixakathefix.towerpixeldungeon.ui.towerlist.TowerInfo;
import com.fixakathefix.towerpixeldungeon.windows.WndModes;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class TowerShopKeeper extends NewShopKeeper {

    {
        spriteClass = GnollShopkeeperSprite.class;
        properties.add(Property.IMMOVABLE);
    }

    private Tower randomSpecialWand() {
        switch (Random.Int(6)) {
            case 0: return new TowerWandFrost();
            case 1: return new TowerWandFireball();
            case 2: return new TowerWandLightning();
            case 3: return new TowerWandPrismatic();
            case 4: return new TowerWandCorrosion();
            default: return new TowerWandWarding();
        }
    }

    @Override
    public ArrayList<Item> generateItems() {
        ArrayList<Item> itemsToSpawn = new ArrayList<>();

        if (Dungeon.depth == 7 && Dungeon.level.mode == WndModes.Modes.CHALLENGE) {
            itemsToSpawn.add(Random.oneOf(
                    TowerInfo.getTowerSpawner(Dungeon.level.slot1),
                    TowerInfo.getTowerSpawner(Dungeon.level.slot2),
                    TowerInfo.getTowerSpawner(Dungeon.level.slot3),
                    TowerInfo.getTowerSpawner(Dungeon.level.slot4)
            ));
            itemsToSpawn.add(Random.oneOf(Generator.random(Generator.Category.SCROLL)));
            itemsToSpawn.add(Random.oneOf(Generator.random(Generator.Category.SCROLL)));
            itemsToSpawn.add(Random.oneOf(Generator.random(Generator.Category.SCROLL)));
        } else {
            itemsToSpawn.add(TowerInfo.getTowerSpawner(Dungeon.level.slot1));
            itemsToSpawn.add(TowerInfo.getTowerSpawner(Dungeon.level.slot2));
            itemsToSpawn.add(TowerInfo.getTowerSpawner(Dungeon.level.slot3));
            itemsToSpawn.add(TowerInfo.getTowerSpawner(Dungeon.level.slot4));
        }

        // Special wand variants occasionally appear as a surprise shop offer.
        if (Random.Int(3) == 0) {
            itemsToSpawn.add(new SpawnerWand(randomSpecialWand()));
        }

        return itemsToSpawn;
    }
}
