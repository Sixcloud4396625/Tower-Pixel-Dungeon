package com.fixakathefix.towerpixeldungeon.actors.mobs.towers;

import com.fixakathefix.towerpixeldungeon.actors.DamageSource;
import com.fixakathefix.towerpixeldungeon.actors.buffs.Buff;
import com.fixakathefix.towerpixeldungeon.actors.buffs.Poison;
import com.fixakathefix.towerpixeldungeon.actors.mobs.Mob;
import com.fixakathefix.towerpixeldungeon.sprites.CharSprite;
import com.fixakathefix.towerpixeldungeon.sprites.walls.TowerWallSpikeSprite;
import com.watabou.utils.Random;

/** A defensive wall covered in poisonous thorny growth. */
public class ThornWall extends TowerCWall {

    {
        spriteClass = TowerWallSpikeSprite.class;
        HP = HT = 700;
        cost = 1200;
        damageMin = 0;
        damageMax = 0;
        defMin = 2;
        defMax = 8;
        upgCount = 0;
        state = PASSIVE;
    }

    @Override
    public CharSprite sprite() {
        CharSprite sprite = super.sprite();
        sprite.hardlight(0.25f, 1f, 0.25f);
        return sprite;
    }

    @Override
    public void damage(int dmg, Object src) {
        if (src instanceof Mob && distance((Mob) src) <= 1
                && !DamageSource.MAGICAL.contains(src)) {
            Mob attacker = (Mob) src;
            attacker.damage(Math.max(1, dmg / 4), this);
            if (attacker.isAlive() && Random.Int(3) == 0) {
                Buff.affect(attacker, Poison.class).set(4f);
            }
        }
        super.damage(dmg, src);
    }
}
