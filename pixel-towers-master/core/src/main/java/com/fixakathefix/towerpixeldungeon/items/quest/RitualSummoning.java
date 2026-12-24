package com.fixakathefix.towerpixeldungeon.items.quest;

import com.fixakathefix.towerpixeldungeon.Dungeon;
import com.fixakathefix.towerpixeldungeon.actors.Char;
import com.fixakathefix.towerpixeldungeon.actors.buffs.Animated;
import com.fixakathefix.towerpixeldungeon.actors.buffs.Buff;
import com.fixakathefix.towerpixeldungeon.actors.mobs.Bee;
import com.fixakathefix.towerpixeldungeon.actors.mobs.DM201;
import com.fixakathefix.towerpixeldungeon.actors.mobs.Elemental;
import com.fixakathefix.towerpixeldungeon.actors.mobs.Golem;
import com.fixakathefix.towerpixeldungeon.actors.mobs.GnollTrickster;
import com.fixakathefix.towerpixeldungeon.actors.mobs.Mob;
import com.fixakathefix.towerpixeldungeon.actors.mobs.Wisp;
import com.fixakathefix.towerpixeldungeon.actors.mobs.npcs.MirrorImage;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.*;
import com.fixakathefix.towerpixeldungeon.effects.CellEmitter;
import com.fixakathefix.towerpixeldungeon.effects.particles.FlameParticle;
import com.fixakathefix.towerpixeldungeon.items.potions.PotionOfFrost;
import com.fixakathefix.towerpixeldungeon.items.scrolls.Scroll;
import com.fixakathefix.towerpixeldungeon.items.scrolls.ScrollOfAnimation;
import com.fixakathefix.towerpixeldungeon.items.scrolls.ScrollOfMirrorImage;
import com.fixakathefix.towerpixeldungeon.items.scrolls.ScrollOfPhisonicBlast;
import com.fixakathefix.towerpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.fixakathefix.towerpixeldungeon.items.scrolls.ScrollOfSkulls;
import com.fixakathefix.towerpixeldungeon.items.scrolls.exotic.ScrollOfDemonicSkull;
import com.fixakathefix.towerpixeldungeon.items.scrolls.exotic.ScrollOfGolems;
import com.fixakathefix.towerpixeldungeon.scenes.GameScene;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** Shared spawning logic for items offered to the ceremonial candle ritual. */
public final class RitualSummoning {

    private RitualSummoning() {}

    private static ArrayList<Integer> candidates(int cell) {
        ArrayList<Integer> result = new ArrayList<>();
        if (Dungeon.level == null) return result;
        for (int offset : PathFinder.NEIGHBOURS25) {
            int candidate = cell + offset;
            if (Dungeon.level.insideMap(candidate)
                    && Dungeon.level.passable[candidate]
                    && Char.findChar(candidate) == null) {
                result.add(candidate);
            }
        }
        return result;
    }

    public static boolean summon(int cell, Mob mob) {
        if (!CeremonialCandle.checkCellForSurroundingLitCandles(cell)) return false;
        ArrayList<Integer> spots = candidates(cell);
        if (spots.isEmpty()) return false;

        mob.pos = Random.element(spots);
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

    public static boolean summonGnollTrickster(int cell) {
        if (!CeremonialCandle.checkCellForSurroundingLitCandles(cell)) return false;
        return summon(cell, new GnollTrickster());
    }

    public static boolean summonCorrosiveGas(int cell) {
        if (!CeremonialCandle.checkCellForSurroundingLitCandles(cell)) return false;
        return summon(cell, new DM201());
    }

    public static boolean summonScrollOffering(int cell, Scroll scroll) {
        if (!CeremonialCandle.checkCellForSurroundingLitCandles(cell)) return false;

        if (scroll instanceof ScrollOfRecharging) {
            return summon(cell, new Wisp());
        } else if (scroll instanceof ScrollOfGolems) {
            return summon(cell, new Golem());
        } else if (scroll instanceof ScrollOfMirrorImage) {
            ArrayList<Integer> spots = candidates(cell);
            if (spots.size() < 2) return true;
            for (int i = 0; i < 2; i++) {
                MirrorImage image = new MirrorImage();
                image.duplicate(Dungeon.hero);
                image.pos = Random.element(spots);
                spots.remove((Integer) image.pos);
                image.alignment = Char.Alignment.ALLY;
                image.state = image.HUNTING;
                GameScene.add(image);
                CellEmitter.get(image.pos).burst(FlameParticle.FACTORY, 7);
            }
            CellEmitter.get(cell).start(FlameParticle.FACTORY, 0.02f, 50);
            return true;
        } else if (scroll instanceof ScrollOfSkulls) {
            return summon(cell, new ScrollOfSkulls.ExplosiveSkull());
        } else if (scroll instanceof ScrollOfDemonicSkull) {
            return summon(cell, new ScrollOfDemonicSkull.ExplosiveDemonicSkull());
        } else if (scroll instanceof ScrollOfPhisonicBlast) {
            return summon(cell, new ScrollOfPhisonicBlast.RedSkull());
        } else if (scroll instanceof ScrollOfAnimation) {
            return summonRandomAnimatedTower(cell);
        }

        // Unlisted scrolls keep their normal drop behavior; only missile weapons
        // summon a Gnoll Trickster through MissileWeapon.onThrow().
        return false;
    }

    private static boolean summonRandomAnimatedTower(int cell) {
        if (!CeremonialCandle.checkCellForSurroundingLitCandles(cell)) return false;
        ArrayList<Integer> spots = candidates(cell);
        if (spots.isEmpty()) return false;

        // All standard tower families available from the tower-spawner items.
        Tower[] towers = new Tower[] {
                new TowerRatCamp(), new TowerCannon1(), new TowerCrossbow1(),
                new TowerDartgun1(), new TowerDisintegration1(), new TowerGrave1(),
                new TowerGuard1(), new TowerLightning1(), new TowerTntLog(),
                new TowerTotem.TotemAttack(), new TowerTotem.TotemHealing(),
                new TowerTotem.TotemNecrotic(), new TowerTotem.TotemShield(),
                new TowerWall1(), new TowerWall2(), new TowerWall3(),
                new TowerWallRunic(), new TowerWallSpiked(),
                new TowerWand1(), new TowerWand2(), new TowerWand3(), new TowerWandFrost(),
                new TowerCrossbow2(), new TowerCrossbow3(), new TowerCrossbowBallista(),
                new TowerCrossbowGatling(),
                new TowerCannon2(), new TowerCannon3(), new TowerCannonNuke(),
                new TowerCannonMissileLauncher(),
                new TowerDartgun2(), new TowerDartgun3(), new TowerDartgunSniper(),
                new TowerDartgunSpitter(),
                new TowerDisintegration2(), new TowerDisintegration3(),
                new TowerGrave2(), new TowerGrave3(), new TowerGraveCrypt(), new TowerGraveElite(),
                new TowerGuard2(), new TowerGuard3(), new TowerGuardPaladin(),
                new TowerGuardSpearman(), new TowerLightning2(), new TowerLightning3(),
                new ObeliskBloodstone(), new ObeliskPermafrost(), new ObeliskNecrotic(), new ObeliskHealing(), new ObeliskGuardian(), new ObeliskStorm()
        };
        Tower tower = Random.element(towers);
        tower.pos = Random.element(spots);
        tower.alignment = Char.Alignment.ALLY;
        tower.state = tower.HUNTING;
        tower.sellable = false;
        Buff.affect(tower, Animated.class);
        CellEmitter.get(tower.pos).burst(FlameParticle.FACTORY, 7);
        GameScene.add(tower);
        Dungeon.level.occupyCell(tower);
        CellEmitter.get(cell).start(FlameParticle.FACTORY, 0.02f, 50);
        return true;
    }

    /** Potion of Healing offered to four lit candles creates a Healing Obelisk. */
    public static boolean summonHealingObelisk(int cell) {
        if (!CeremonialCandle.checkCellForSurroundingLitCandles(cell)) return false;
        ArrayList<Integer> spots = candidates(cell);
        if (spots.isEmpty()) return false;

        ObeliskHealing obelisk = new ObeliskHealing();
        obelisk.pos = Random.element(spots);
        obelisk.alignment = Char.Alignment.ALLY;
        obelisk.state = obelisk.HUNTING;
        obelisk.sellable = false;
        CellEmitter.get(obelisk.pos).burst(FlameParticle.FACTORY, 7);
        GameScene.add(obelisk);
        Dungeon.level.occupyCell(obelisk);
        CellEmitter.get(cell).start(FlameParticle.FACTORY, 0.02f, 50);
        return true;
    }

    /** Potion of Shielding offered to four lit candles creates a Guardian Obelisk. */
    public static boolean summonGuardianObelisk(int cell) {
        if (!CeremonialCandle.checkCellForSurroundingLitCandles(cell)) return false;
        ArrayList<Integer> spots = candidates(cell);
        if (spots.isEmpty()) return false;

        ObeliskGuardian obelisk = new ObeliskGuardian();
        obelisk.pos = Random.element(spots);
        obelisk.alignment = Char.Alignment.ALLY;
        obelisk.state = obelisk.HUNTING;
        obelisk.sellable = false;
        CellEmitter.get(obelisk.pos).burst(FlameParticle.FACTORY, 7);
        GameScene.add(obelisk);
        Dungeon.level.occupyCell(obelisk);
        CellEmitter.get(cell).start(FlameParticle.FACTORY, 0.02f, 50);
        return true;
    }

    /** Wand of Lightning or Shocking Brew offered to four lit candles creates a Storm Obelisk. */
    public static boolean summonStormObelisk(int cell) {
        if (!CeremonialCandle.checkCellForSurroundingLitCandles(cell)) return false;
        ArrayList<Integer> spots = candidates(cell);
        if (spots.isEmpty()) return false;

        ObeliskStorm obelisk = new ObeliskStorm();
        obelisk.pos = Random.element(spots);
        obelisk.alignment = Char.Alignment.ALLY;
        obelisk.state = obelisk.HUNTING;
        obelisk.sellable = false;
        CellEmitter.get(obelisk.pos).burst(FlameParticle.FACTORY, 7);
        GameScene.add(obelisk);
        Dungeon.level.occupyCell(obelisk);
        CellEmitter.get(cell).start(FlameParticle.FACTORY, 0.02f, 50);
        return true;
    }

    /** Potion of Frost offered to four lit candles creates a Frost Obelisk. */
    public static boolean summonFrostObelisk(int cell) {
        if (!CeremonialCandle.checkCellForSurroundingLitCandles(cell)) return false;
        ArrayList<Integer> spots = candidates(cell);
        if (spots.isEmpty()) return false;

        ObeliskFrost obelisk = new ObeliskFrost();
        obelisk.pos = Random.element(spots);
        obelisk.alignment = Char.Alignment.ALLY;
        obelisk.state = obelisk.HUNTING;
        obelisk.sellable = false;
        CellEmitter.get(obelisk.pos).burst(FlameParticle.FACTORY, 7);
        GameScene.add(obelisk);
        Dungeon.level.occupyCell(obelisk);
        CellEmitter.get(cell).start(FlameParticle.FACTORY, 0.02f, 50);
        return true;
    }

    public static boolean summonBee(int cell) {
        return summon(cell, new Bee());
    }
}
