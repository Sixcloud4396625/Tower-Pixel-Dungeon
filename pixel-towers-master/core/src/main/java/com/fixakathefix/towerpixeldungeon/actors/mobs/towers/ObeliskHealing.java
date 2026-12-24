package com.fixakathefix.towerpixeldungeon.actors.mobs.towers;

import com.fixakathefix.towerpixeldungeon.Dungeon;
import com.fixakathefix.towerpixeldungeon.actors.Char;
import com.fixakathefix.towerpixeldungeon.effects.CellEmitter;
import com.fixakathefix.towerpixeldungeon.effects.particles.custom.CPHeal;
import com.fixakathefix.towerpixeldungeon.levels.Arena;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

/** A stationary obelisk that periodically restores nearby allies. */
public class ObeliskHealing extends Obelisk {

    private int healCooldown = 0;
    private static final String HEAL_COOLDOWN = "heal_cooldown";

    {
        HP = HT = 15;
        spriteClass = ObeliskHealingSprite.class;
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
        if (++healCooldown >= 1) {
            healCooldown = 0;
            for (int offset : PathFinder.NEIGHBOURS25) {
                Char ally = Char.findChar(pos + offset);
                if (ally != null && ally != this && ally.alignment == alignment
                        && ally.HP < ally.HT && !(ally instanceof Arena.AmuletTower)) {
                    ally.HP = Math.min(ally.HT, ally.HP + 1);
                    CellEmitter.floor(ally.pos).start(CPHeal.UP, 0.005f, 10);
                }
            }
        }
        return true;
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(HEAL_COOLDOWN, healCooldown);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        healCooldown = bundle.getInt(HEAL_COOLDOWN);
    }
}
