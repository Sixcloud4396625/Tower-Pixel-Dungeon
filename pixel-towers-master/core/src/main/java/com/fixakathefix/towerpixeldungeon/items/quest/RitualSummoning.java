package com.fixakathefix.towerpixeldungeon.items.quest;

import com.fixakathefix.towerpixeldungeon.Dungeon;
import com.fixakathefix.towerpixeldungeon.actors.Char;
import com.fixakathefix.towerpixeldungeon.actors.mobs.Bee;
import com.fixakathefix.towerpixeldungeon.actors.mobs.Elemental;
import com.fixakathefix.towerpixeldungeon.actors.mobs.Mob;
import com.fixakathefix.towerpixeldungeon.effects.CellEmitter;
import com.fixakathefix.towerpixeldungeon.effects.particles.FlameParticle;
import com.fixakathefix.towerpixeldungeon.scenes.GameScene;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Shared spawning logic for items offered to the ceremonial candle ritual. */
public final class RitualSummoning {

    private RitualSummoning() {}

    public static boolean summon(int cell, Mob mob) {
        if (!CeremonialCandle.checkCellForSurroundingLitCandles(cell)) return false;

        ArrayList<Integer> candidates = new ArrayList<>();
        for (int offset : PathFinder.NEIGHBOURS25) {
            int candidate = cell + offset;
            if (Dungeon.level.passable[candidate] && Char.findChar(candidate) == null) {
                candidates.add(candidate);
            }
        }
        if (candidates.isEmpty()) return false;

        mob.pos = Random.element(candidates);
        mob.alignment = Char.Alignment.ALLY;
        mob.state = mob.HUNTING;

        if (mob instanceof Elemental) {
            ((Elemental) mob).setSummonedALly();
            mob.HP = mob.HT;
        } else if (mob instanceof Bee) {
            ((Bee) mob).spawn(Dungeon.depth);
            ((Bee) mob).setPotInfo(-1, null);
            mob.HP = mob.HT;
        }

        CellEmitter.get(mob.pos).burst(FlameParticle.FACTORY, 7);
        GameScene.add(mob);
        CellEmitter.get(cell).start(FlameParticle.FACTORY, 0.02f, 50);
        return true;
    }

    public static boolean summonBee(int cell) {
        return summon(cell, new Bee());
    }
}
