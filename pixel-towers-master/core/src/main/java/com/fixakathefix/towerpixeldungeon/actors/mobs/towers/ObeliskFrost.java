package com.fixakathefix.towerpixeldungeon.actors.mobs.towers;

import com.fixakathefix.towerpixeldungeon.Dungeon;
import com.fixakathefix.towerpixeldungeon.actors.Actor;
import com.fixakathefix.towerpixeldungeon.actors.Char;
import com.fixakathefix.towerpixeldungeon.actors.buffs.Barrier;
import com.fixakathefix.towerpixeldungeon.actors.buffs.Buff;
import com.fixakathefix.towerpixeldungeon.effects.CellEmitter;
import com.fixakathefix.towerpixeldungeon.effects.particles.custom.CPHeal;
import com.fixakathefix.towerpixeldungeon.scenes.GameScene;
import com.fixakathefix.towerpixeldungeon.sprites.ObeliskFrostSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

/** A support obelisk that creates and maintains its own small ring of ice walls. */
public class ObeliskFrost extends Obelisk {

    private int supportCooldown = 0;
    private static final String SUPPORT_COOLDOWN = "support_cooldown";
    private static final int MAX_ICE_WALLS = 4;
    private static final int WALL_HEAL = 2;
    private static final int WALL_SHIELD = 5;

    {
        HP = HT = 15;
        spriteClass = ObeliskFrostSprite.class;
        attackRange = 0;
        baseAttackDelay = 1f;
        cost = 0;
        upgrade1Cost = 0;
        damageMin = 0;
        damageMax = 0;
        upgCount = 0;
        sellable = false;
        if (Dungeon.hero != null) HP = HT = Dungeon.hero.lvl * 5 + 15;
    }

    @Override
    protected boolean canAttack(Char enemy) {
        return false;
    }

    @Override
    protected boolean act() {
        super.act();
        if (++supportCooldown >= 4) {
            supportCooldown = 0;
            supportOwnedWalls();
            if (ownedWallCount() < MAX_ICE_WALLS) summonIceWall();
        }
        return true;
    }

    private boolean belongsToThisObelisk(IceWall wall) {
        FrostWallBond bond = wall.buff(FrostWallBond.class);
        return bond != null && bond.ownerId == id();
    }

    private int ownedWallCount() {
        int count = 0;
        for (Char ch : Actor.chars()) {
            if (ch instanceof IceWall && belongsToThisObelisk((IceWall) ch)) count++;
        }
        return count;
    }

    private void supportOwnedWalls() {
        for (Char ch : Actor.chars()) {
            if (!(ch instanceof IceWall)) continue;
            IceWall wall = (IceWall) ch;
            if (!belongsToThisObelisk(wall)) continue;

            if (wall.isAlive() && wall.HP < wall.HT) {
                wall.heal(WALL_HEAL);
                CellEmitter.get(wall.pos).start(CPHeal.UP, 0.01f, 6);
            }
            Buff.affect(wall, Barrier.class).setShield(WALL_SHIELD);
        }
    }

    private void summonIceWall() {
        // Priority 1: vertical cells (above/below on the map), up to distance 2.
        // Priority 2: diagonal cells. Priority 3: horizontal cells (left/right).
        int width = Dungeon.level.width();
        int originX = pos % width;
        int originY = pos / width;

        for (int priority = 0; priority < 3; priority++) {
            for (int offset : PathFinder.NEIGHBOURS25) {
                int cell = pos + offset;
                if (cell == pos || !Dungeon.level.insideMap(cell)
                        || Dungeon.level.distance(pos, cell) > 2) continue;

                int dx = Math.abs((cell % width) - originX);
                int dy = Math.abs((cell / width) - originY);

                boolean matches = priority == 0 ? dx == 0 && dy > 0
                        : priority == 1 ? dx == dy && dx > 0
                        : dy == 0 && dx > 0;

                if (matches && isValidWallCell(cell)) {
                    createOwnedWall(cell);
                    return;
                }
            }
        }
    }

    private boolean isValidWallCell(int cell) {
        return Dungeon.level.insideMap(cell) && Dungeon.level.passable[cell]
                && Actor.findChar(cell) == null
                && Dungeon.level.heaps.get(cell) == null
                && Dungeon.level.plants.get(cell) == null
                && Dungeon.level.traps.get(cell) == null;
    }

    private void createOwnedWall(int cell) {
        IceWall wall = new IceWall();
        wall.pos = cell;
        wall.alignment = Char.Alignment.ALLY;
        GameScene.add(wall);
        Dungeon.level.occupyCell(wall);
        Buff.affect(wall, FrostWallBond.class).ownerId = id();
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(SUPPORT_COOLDOWN, supportCooldown);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        supportCooldown = bundle.getInt(SUPPORT_COOLDOWN);
    }

    /** Persistent ownership marker: only this obelisk can repair and shield these walls. */
    public static class FrostWallBond extends Buff {
        private static final String OWNER_ID = "owner_id";
        private int ownerId;

        @Override
        public void storeInBundle(Bundle bundle) {
            super.storeInBundle(bundle);
            bundle.put(OWNER_ID, ownerId);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);
            ownerId = bundle.getInt(OWNER_ID);
        }
    }
}