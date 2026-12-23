package com.fixakathefix.towerpixeldungeon.items.scrolls;

import static com.fixakathefix.towerpixeldungeon.Dungeon.hero;

import com.fixakathefix.towerpixeldungeon.Assets;
import com.fixakathefix.towerpixeldungeon.Dungeon;
import com.fixakathefix.towerpixeldungeon.actors.Actor;
import com.fixakathefix.towerpixeldungeon.effects.CellEmitter;
import com.fixakathefix.towerpixeldungeon.effects.particles.FlameParticle;
import com.fixakathefix.towerpixeldungeon.scenes.GameScene;
import com.fixakathefix.towerpixeldungeon.sprites.ItemSpriteSheet;
import com.fixakathefix.towerpixeldungeon.sprites.SkullPhisonicSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * A rare skull-summoning scroll. It summons the familiar explosive skulls
 * with the demonic skull appearance recolored in red.
 */
public class ScrollOfPhisonicBlast extends Scroll {

    {
        icon = ItemSpriteSheet.Icons.SCROLL_PHISONIC;
        image = ItemSpriteSheet.EXOTIC_DEMONICSKULLS;
    }

    /**
     * Keep the dedicated Phisonic icon and demonic scroll artwork when the
     * item is reset or restored, rather than allowing generic scroll art
     * to replace them.
     */
    @Override
    public void reset() {
        super.reset();
        icon = ItemSpriteSheet.Icons.SCROLL_PHISONIC;
        image = ItemSpriteSheet.EXOTIC_DEMONICSKULLS;
    }

    @Override
    public String name() {
        return "Scroll of Phisonic Blast";
    }

    @Override
    public String desc() {
        return "Reading this scroll summons up to three crimson explosive skulls around you, on nearby empty floor tiles. The skulls become your allies and hunt enemies. When a skull reaches a target, it explodes, damaging and knocking back nearby foes. The scroll is consumed when read.";
    }

    @Override
    protected void onThrow(int cell) {
        if (com.fixakathefix.towerpixeldungeon.items.quest.RitualSummoning.summon(cell, new RedSkull())) return;
        super.onThrow(cell);
    }

    @Override
    public void doRead() {
        for (int i = 0; i < 3; i++) {
            ArrayList<Integer> respawnPoints = new ArrayList<>();
            for (int offset : PathFinder.NEIGHBOURS8) {
                int cell = hero.pos + offset;
                if (Dungeon.level.insideMap(cell)
                        && Actor.findChar(cell) == null
                        && Dungeon.level.passable[cell]) {
                    respawnPoints.add(cell);
                }
            }

            if (!respawnPoints.isEmpty()) {
                RedSkull skull = new RedSkull();
                skull.pos = Random.element(respawnPoints);
                CellEmitter.get(skull.pos).start(FlameParticle.FACTORY, 0.1f, 10);
                skull.state = skull.HUNTING;
                GameScene.add(skull);
            }
        }

        Sample.INSTANCE.play(Assets.Sounds.BONES);
        readAnimation();
    }

    @Override
    public int value() {
        return 100 * quantity;
    }

    public static class RedSkull extends ScrollOfSkulls.ExplosiveSkull {
        {
            spriteClass = SkullPhisonicSprite.class;
        }
    }
}
