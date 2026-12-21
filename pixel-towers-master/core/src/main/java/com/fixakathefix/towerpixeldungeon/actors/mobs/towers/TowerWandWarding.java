package com.fixakathefix.towerpixeldungeon.actors.mobs.towers;

import com.fixakathefix.towerpixeldungeon.sprites.TowerWandWardingSprite;

public class TowerWandWarding extends TowerWand1 {
	{
		HP = HT = 70;
		spriteClass = TowerWandWardingSprite.class;
		attackRange = 7;
		baseAttackDelay = 2.5f;
		cost = 650;
		upgradeLevel = 5;
		upgCount = 0;
		damageMin = 8;
		damageMax = 12;
	}
}
