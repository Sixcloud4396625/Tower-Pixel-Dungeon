/*
 * Pixel Towers / Towers Pixel Dungeon
 * Copyright (C) 2024-2025 FixAkaTheFix
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */
package com.fixakathefix.towerpixeldungeon.items.spellbooks;

import com.fixakathefix.towerpixeldungeon.actors.hero.Hero;
import com.fixakathefix.towerpixeldungeon.items.scrolls.ScrollOfMirrorImage;
import com.fixakathefix.towerpixeldungeon.sprites.ItemSpriteSheet;
import com.fixakathefix.towerpixeldungeon.utils.GLog;

/** Creates two temporary allied mirror copies of the reader. */
public class BookOfWarding extends SpellBook {

    {
        image = ItemSpriteSheet.MASTERY;
    }

    @Override
    protected void onRead(Hero hero) {
        int created = ScrollOfMirrorImage.spawnImages(hero, 2);
        if (created > 0) {
            GLog.i("Two mirror guardians answer your call.".replace("Two", created == 2 ? "Two" : "A"));
        } else {
            GLog.w("There is no room for a mirror guardian.");
        }
    }

    @Override
    protected int readCooldown() {
        return 150;
    }
}
