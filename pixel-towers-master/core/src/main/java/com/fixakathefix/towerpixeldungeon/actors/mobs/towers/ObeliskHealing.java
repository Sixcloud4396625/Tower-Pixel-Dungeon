package com.fixakathefix.towerpixeldungeon.actors.mobs.towers;

import com.fixakathefix.towerpixeldungeon.Dungeon;
import com.fixakathefix.towerpixeldungeon.actors.Char;
import com.fixakathefix.towerpixeldungeon.actors.buffs.Barrier;
import com.fixakathefix.towerpixeldungeon.actors.buffs.Buff;
import com.fixakathefix.towerpixeldungeon.effects.CellEmitter;
import com.fixakathefix.towerpixeldungeon.effects.particles.custom.CPHeal;
import com.fixakathefix.towerpixeldungeon.sprites.ObeliskHealingSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

/** A stationary support obelisk that periodically heals and shields nearby allies. */
public class ObeliskHealing extends Obelisk {

    private int supportCooldown = 0;
    private static final String SUPPORT_COOLDOWN = "support_cooldown";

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
        if (++supportCooldown >= 5) {
            supportCooldown = 0;
            for (int offset : PathFinder.NEIGHBOURS25) {
                Char ally = Char.findChar(pos + offset);
                if (ally == null || ally == this) continue;

                boolean friendly = ally == Dungeon.hero || ally.alignment == alignment;
                if (!friendly) continue;

                if (ally.HP < ally.HT) {
                    ally.HP = Math.min(ally.HT, ally.HP + 1);
                    CellEmitter.get(ally.pos).start(CPHeal.UP, 0.01f, 8);
                }

                // A small refreshable barrier; it cannot grow without limit.
                Buff.affect(ally, Barrier.class).setShield(3);
            }
        }
        return true;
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
}
