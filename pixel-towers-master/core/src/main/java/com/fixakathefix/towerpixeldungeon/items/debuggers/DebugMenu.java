package com.fixakathefix.towerpixeldungeon.items.debuggers;

import com.fixakathefix.towerpixeldungeon.Dungeon;
import com.fixakathefix.towerpixeldungeon.actors.Actor;
import com.fixakathefix.towerpixeldungeon.actors.Char;
import com.fixakathefix.towerpixeldungeon.actors.hero.Hero;
import com.fixakathefix.towerpixeldungeon.actors.mobs.Mob;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.Tower;
import com.fixakathefix.towerpixeldungeon.items.Generator;
import com.fixakathefix.towerpixeldungeon.items.Item;
import com.fixakathefix.towerpixeldungeon.items.towerspawners.MagicalBuildersHammer;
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

	private static final int PAGE_SIZE = 10;

	{
		image = ItemSpriteSheet.STAFF_BEAST;
		defaultAction = "open";
	}

	private boolean spawnAsAlly;
	private Class<? extends Mob> selectedMob;
	private Class<? extends Item> selectedItem;

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add("open");
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if ("open".equals(action)) showMainMenu();
	}

	private void showMainMenu() {
		GameScene.show(new WndOptions(new ItemSprite(this), "Debug Menu",
				"Choose what to spawn or add.",
				"Items",
				"Builder's Hammer",
				"Regular mobs",
				"Bosses",
				"Allies and NPCs",
				"Towers",
				"Spawn mobs as allies: " + (spawnAsAlly ? "On" : "Off"),
				"Close") {
			@Override
			protected void onSelect(int index) {
				switch (index) {
					case 0: showItemCategories(); break;
					case 1:
						Item hammer = new MagicalBuildersHammer();
						if (hammer.collect()) GLog.p("Added: " + Messages.get(hammer, "name"));
						else GLog.w("Not enough inventory space.");
						showMainMenu();
						break;
					case 2: showMobList("Mobs", categories(Bestiary.NORMAL, Bestiary.ELITE, Bestiary.UNIVERSAL), 0); break;
					case 3: showMobList("Bosses", categories(Bestiary.BOSSES), 0); break;
					case 4: showMobList("Allies and NPCs", categories(Bestiary.ALLY), 0); break;
					case 5: showMobList("Towers", categories(Bestiary.TOWERS), 0); break;
					case 6:
						spawnAsAlly = !spawnAsAlly;
						showMainMenu();
						break;
					default: break;
				}
			}
		});
	}

	private void showItemCategories() {
		ArrayList<Generator.Category> available = new ArrayList<>();
		ArrayList<String> choices = new ArrayList<>();
		for (Generator.Category category : Generator.Category.values()) {
			if (category.classes == null || category.classes.length == 0) continue;
			ArrayList<Class<? extends Item>> valid = itemClasses(category);
			if (valid.isEmpty()) continue;
			available.add(category);
			choices.add(category.name().replace('_', ' '));
		}
		choices.add("Back");
		GameScene.show(new WndOptions(new ItemSprite(this), "Items",
				"Choose an item category.", choices.toArray(new String[0])) {
			@Override
			protected void onSelect(int index) {
				if (index < available.size()) {
					Generator.Category category = available.get(index);
					showItemList(category, itemClasses(category), 0);
				} else {
					showMainMenu();
				}
			}
		});
	}

	private ArrayList<Class<? extends Item>> itemClasses(Generator.Category category) {
		ArrayList<Class<? extends Item>> items = new ArrayList<>();
		for (Class<?> candidate : category.classes) {
			if (candidate != null && Item.class.isAssignableFrom(candidate)
					&& !Modifier.isAbstract(candidate.getModifiers())) {
				items.add(candidate.asSubclass(Item.class));
			}
		}
		return items;
	}

	private void showItemList(Generator.Category category, List<Class<? extends Item>> items, int page) {
		int start = page * PAGE_SIZE;
		int end = Math.min(start + PAGE_SIZE, items.size());
		ArrayList<String> choices = new ArrayList<>();
		for (int i = start; i < end; i++) {
			choices.add(Messages.get(items.get(i), "name"));
		}
		if (page > 0) choices.add("Previous page");
		if (end < items.size()) choices.add("Next page");
		choices.add("Back");
		GameScene.show(new WndOptions(new ItemSprite(this), category.name().replace('_', ' '),
				"Choose an item to add to your inventory.", choices.toArray(new String[0])) {
			@Override
			protected void onSelect(int index) {
				if (index < end - start) {
					selectedItem = items.get(start + index);
					Item item = Reflection.newInstance(selectedItem);
					if (item != null) {
						item.random();
						if (item.collect()) GLog.p("Added: " + Messages.get(item, "name"));
						else GLog.w("Not enough inventory space.");
					}
					showItemList(category, items, page);
					return;
				}
				int navigation = index - (end - start);
				if (page > 0) {
					if (navigation == 0) {
						showItemList(category, items, page - 1);
						return;
					}
					navigation--;
				}
				if (end < items.size() && navigation == 0) {
					showItemList(category, items, page + 1);
				} else {
					showItemCategories();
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
		for (int i = start; i < end; i++) choices.add(Messages.get(mobs.get(i), "name"));
		if (page > 0) choices.add("Previous page");
		if (end < mobs.size()) choices.add("Next page");
		choices.add("Back");
		GameScene.show(new WndOptions(new ItemSprite(this), title,
				"Choose a creature to place on an empty tile.", choices.toArray(new String[0])) {
			@Override
			protected void onSelect(int index) {
				if (index < end - start) {
					selectedMob = mobs.get(start + index);
					GameScene.selectCell(spawnSelector);
					return;
				}
				int navigation = index - (end - start);
				if (page > 0) {
					if (navigation == 0) { showMobList(title, mobs, page - 1); return; }
					navigation--;
				}
				if (end < mobs.size() && navigation == 0) showMobList(title, mobs, page + 1);
				else showMainMenu();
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
		public String prompt() { return "Choose an empty floor tile."; }
	};
}
