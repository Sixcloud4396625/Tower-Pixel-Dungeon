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

import com.fixakathefix.towerpixeldungeon.actors.buffs.AbilityCooldown;
import com.fixakathefix.towerpixeldungeon.actors.buffs.MagicImmune;
import com.fixakathefix.towerpixeldungeon.actors.buffs.Buff;
import com.fixakathefix.towerpixeldungeon.actors.hero.Hero;
import com.fixakathefix.towerpixeldungeon.items.Item;
import com.fixakathefix.towerpixeldungeon.messages.Messages;
import com.fixakathefix.towerpixeldungeon.utils.GLog;

import java.util.ArrayList;

/**
 * Reusable spellbook foundation. Individual books define their own effect,
 * while sharing the game's existing ability cooldown and magic-immunity rules.
 */
public abstract class SpellBook extends Item {

    public static final String AC_READ = "READ";

    {
        defaultAction = AC_READ;
        unique = true;
        keptThoughLostInvent = true;
    }

    protected int readCooldown() {
        return 100;
    }

    protected abstract void onRead(Hero hero);

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.add(AC_READ);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);

        if (!action.equals(AC_READ)) return;

        if (hero.buff(MagicImmune.class) != null) {
            GLog.w(Messages.get(this, "no_magic"));
            return;
        }

        if (hero.buff(AbilityCooldown.class) != null) {
            GLog.w(Messages.get(AbilityCooldown.class, "cooldown"));
            return;
        }

        onRead(hero);
        Buff.affect(hero, AbilityCooldown.class, readCooldown());
        hero.spendAndNext(1f);
    }

    @Override
    public boolean isIdentified() {
        return true;
    }

    @Override
    public boolean isUpgradable() {
        return false;
    }

    @Override
    public int value() {
        return 80;
    }
}
