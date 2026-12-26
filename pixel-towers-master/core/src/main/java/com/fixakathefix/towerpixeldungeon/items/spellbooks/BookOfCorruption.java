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

import com.fixakathefix.towerpixeldungeon.actors.buffs.Buff;
import com.fixakathefix.towerpixeldungeon.actors.buffs.MagicImmune;
import com.fixakathefix.towerpixeldungeon.actors.hero.Hero;
import com.fixakathefix.towerpixeldungeon.sprites.ItemSpriteSheet;

/** A dark ward briefly protects the reader from hostile magic. */
public class BookOfCorruption extends SpellBook {
    { image = ItemSpriteSheet.MASTERY; }
    @Override protected void onRead(Hero hero) {
        Buff.prolong(hero, MagicImmune.class, MagicImmune.DURATION);
    }
    @Override protected int readCooldown() { return 160; }
}
