package com.fixakathefix.towerpixeldungeon.sprites;

import com.fixakathefix.towerpixeldungeon.Assets;
import com.fixakathefix.towerpixeldungeon.effects.Beam;
import com.fixakathefix.towerpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.MovieClip;

public class TowerWandWardingSprite extends MobSprite {

	private final MovieClip.Animation ward;

	public TowerWandWardingSprite() {
		super();
		texture(Assets.Sprites.WARDS);

		ward = new MovieClip.Animation(1, true);
		ward.frames(texture.uvRect(22, 0, 37, 16));
		idle = ward;
		run = ward.clone();
		attack = ward.clone();
		die = new MovieClip.Animation(1, false);
		die.frames(texture.uvRect(22, 0, 37, 16));
		play(idle);
	}

	@Override
	public void attack(int cell) {
		super.zap(cell);
		parent.add(new Beam.DeathRay(center(), DungeonTilemap.raisedTileCenterToWorld(cell)));
		ch.onAttackComplete();
	}
}
