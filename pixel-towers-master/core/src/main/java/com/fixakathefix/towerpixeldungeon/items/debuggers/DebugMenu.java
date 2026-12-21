package com.fixakathefix.towerpixeldungeon.items.debuggers;

import com.fixakathefix.towerpixeldungeon.Dungeon;
import com.fixakathefix.towerpixeldungeon.actors.Actor;
import com.fixakathefix.towerpixeldungeon.actors.Char;
import com.fixakathefix.towerpixeldungeon.actors.hero.Hero;
import com.fixakathefix.towerpixeldungeon.actors.mobs.Mob;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.Tower;
import com.fixakathefix.towerpixeldungeon.items.Item;
import com.fixakathefix.towerpixeldungeon.journal.Bestiary;
import com.fixakathefix.towerpixeldungeon.messages.Messages;
import com.fixakathefix.towerpixeldungeon.scenes.CellSelector;
import com.fixakathefix.towerpixeldungeon.scenes.GameScene;
import com.fixakathefix.towerpixeldungeon.sprites.ItemSprite;
import com.fixakathefix.towerpixeldungeon.sprites.ItemSpriteSheet;
import com.fixakathefix.towerpixeldungeon.utils.GLog;
import com.fixakathefix.towerpixeldungeon.windows.WndOptions;
import com.watabou.utils.Reflection;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

public class DebugMenu extends Item {

	private static final int PAGE_SIZE = 5;

	{
		image = ItemSpriteSheet.STAFF_BEAST;
		defaultAction = "open";
	}

	private boolean spawnAsAlly;
	private Class<? extends Mob> selectedMob;

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add("open");
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if ("open".equals(action)) {
			showMainMenu();
		}
	}

	private void showMainMenu() {
		GameScene.show(new WndOptions(new ItemSprite(this), "Debug Menu",
				"Choose what to spawn.",
				"Regular mobs",
				"Bosses",
				"Allies and NPCs",
				"Towers",
				"Spawn as ally: " + (spawnAsAlly ? "On" : "Off"),
				"Close") {
			@Override
			protected void onSelect(int index) {
				switch (index) {
					case 0:
						showMobList("Mobs", categories(Bestiary.NORMAL, Bestiary.ELITE, Bestiary.UNIVERSAL), 0);
						break;
					case 1:
						showMobList("Bosses", categories(Bestiary.BOSSES), 0);
						break;
					case 2:
						showMobList("Allies and NPCs", categories(Bestiary.ALLY), 0);
						break;
					case 3:
						showMobList("Towers", categories(Bestiary.TOWERS), 0);
						break;
					case 4:
						spawnAsAlly = !spawnAsAlly;
						showMainMenu();
						break;
					default:
						break;
				}
			}
		});
	}

	@SafeVarargs
	private final List<Class<? extends Mob>> categories(Bestiary... categories) {
		ArrayList<Class<? extends Mob>> mobs = new ArrayList<>();
		for (Bestiary category : categories) {
			for (Class<?> entity : category.entities()) {
				if (Mob.class.isAssignableFrom(entity) && !Modifier.isAbstract(entity.getModifiers())) {
					mobs.add(entity.asSubclass(Mob.class));
				}
			}
		}
		return mobs;
	}

	private void showMobList(String title, List<Class<? extends Mob>> mobs, int page) {
		int start = page * PAGE_SIZE;
		int end = Math.min(start + PAGE_SIZE, mobs.size());
		ArrayList<String> choices = new ArrayList<>();
		for (int i = start; i < end; i++) {
			choices.add(Messages.get(mobs.get(i), "name"));
		}
		if (page > 0) choices.add("Previous page");
		if (end < mobs.size()) choices.add("Next page");
		choices.add("Back");

		GameScene.show(new WndOptions(new ItemSprite(this), title,
				"Choose a creature to place on an empty tile.",
				choices.toArray(new String[0])) {
			@Override
			protected void onSelect(int index) {
				if (index < end - start) {
					selectedMob = mobs.get(start + index);
					GameScene.selectCell(spawnSelector);
					return;
				}

				int navigation = index - (end - start);
				if (page > 0) {
					if (navigation == 0) {
						showMobList(title, mobs, page - 1);
						return;
					}
					navigation--;
				}
				if (end < mobs.size() && navigation == 0) {
					showMobList(title, mobs, page + 1);
				} else {
					showMainMenu();
				}
			}
		});
	}

	private final CellSelector.Listener spawnSelector = new CellSelector.Listener() {
		@Override
		public void onSelect(Integer cell) {
			if (cell == null || !Dungeon.level.insideMap(cell)
					|| !Dungeon.level.passable[cell] || Actor.findChar(cell) != null) {
				GLog.w("Choose an empty floor tile.");
				return;
			}

			Mob mob = Reflection.newInstance(selectedMob);
			if (mob == null) {
				GLog.w("Could not create that creature.");
				return;
			}
			mob.pos = cell;
			mob.alignment = mob instanceof Tower ? Char.Alignment.ALLY
					: spawnAsAlly ? Char.Alignment.ALLY : Char.Alignment.ENEMY;
			GameScene.add(mob);
			Dungeon.level.occupyCell(mob);
		}

		@Override
		public String prompt() {
			return "Choose an empty floor tile.";
		}
	};
}
