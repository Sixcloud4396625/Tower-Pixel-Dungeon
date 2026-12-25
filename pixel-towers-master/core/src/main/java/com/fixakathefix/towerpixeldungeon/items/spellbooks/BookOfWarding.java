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
import com.fixakathefix.towerpixeldungeon.messages.Messages;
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
            GLog.i(Messages.get(this, "copies", created));
        } else {
            GLog.w(Messages.get(this, "no_copies"));
        }
    }

    @Override
    protected int readCooldown() {
        return 150;
    }
}
