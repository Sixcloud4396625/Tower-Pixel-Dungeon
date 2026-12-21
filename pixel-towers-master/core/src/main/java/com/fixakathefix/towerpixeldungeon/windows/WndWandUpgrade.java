package com.fixakathefix.towerpixeldungeon.windows;

import static com.fixakathefix.towerpixeldungeon.Dungeon.gold;
import static com.fixakathefix.towerpixeldungeon.items.Item.updateQuickslot;

import com.fixakathefix.towerpixeldungeon.Dungeon;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.Tower;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.TowerWand1;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.TowerWand2;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.TowerWand3;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.TowerWandFrost;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.TowerWandFireball;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.TowerWandLightning;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.TowerWandPrismatic;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.TowerWandWarding;
import com.fixakathefix.towerpixeldungeon.messages.Messages;
import com.fixakathefix.towerpixeldungeon.ui.RedButton;
import com.fixakathefix.towerpixeldungeon.utils.GLog;

public class WndWandUpgrade extends WndOptions {

    private final Tower source;
    private final Tower[] choices;
    private final int[] costs;

    public WndWandUpgrade(Tower source) {
        super("Wand evolution", "Choose which wand tower to build:", optionLabels(source));
        this.source = source;
        this.choices = choicesFor(source);
        this.costs = costsFor(source, choices);
    }

    private static Tower[] choicesFor(Tower source) {
        if (source.getClass() == TowerWand1.class) {
            return new Tower[]{new TowerWand2(), new TowerWandWarding()};
        }
        if (source.getClass() == TowerWand3.class) {
            return new Tower[]{new TowerWandFrost(), new TowerWandFireball(),
                    new TowerWandLightning(), new TowerWandPrismatic()};
        }
        return new Tower[0];
    }

    private static int[] costsFor(Tower source, Tower[] choices) {
        int[] costs = new int[choices.length];
        for (int i = 0; i < choices.length; i++) {
            Tower choice = choices[i];
            if (choice instanceof TowerWandWarding) {
                // Preserve the difference between the base wand and the defensive variant.
                costs[i] = Math.max(0, choice.cost - source.cost);
            } else if (choice instanceof TowerWandFireball || choice instanceof TowerWandLightning) {
                costs[i] = choice.upgrade1Cost;
            } else {
                costs[i] = source.upgrade1Cost;
            }
        }
        return costs;
    }

    private static String[] optionLabels(Tower source) {
        Tower[] choices = choicesFor(source);
        int[] costs = costsFor(source, choices);
        String[] labels = new String[choices.length];
        for (int i = 0; i < choices.length; i++) {
            labels[i] = Messages.titleCase(choices[i].name()) + " (" + costs[i] + " gold)";
        }
        return labels;
    }

    @Override
    protected boolean enabled(int index) {
        return index >= 0 && index < costs.length && gold >= costs[index];
    }

    @Override
    protected void onSelect(int index) {
        if (index < 0 || index >= choices.length) return;
        if (gold < costs[index]) {
            GLog.w("Not enough money!");
            return;
        }
        Dungeon.spendGold(costs[index]);
        source.upgradeTo(choices[index]);
        updateQuickslot();
    }
}