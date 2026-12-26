package com.fixakathefix.towerpixeldungeon.items.debuggers;

import com.fixakathefix.towerpixeldungeon.Dungeon;
import com.fixakathefix.towerpixeldungeon.actors.Actor;
import com.fixakathefix.towerpixeldungeon.actors.Char;
import com.fixakathefix.towerpixeldungeon.actors.hero.Hero;
import com.fixakathefix.towerpixeldungeon.actors.mobs.Mob;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.Tower;
import com.fixakathefix.towerpixeldungeon.items.Generator;
import com.fixakathefix.towerpixeldungeon.items.Item;
import com.fixakathefix.towerpixeldungeon.items.quest.CeremonialCandle;
import com.fixakathefix.towerpixeldungeon.items.towerspawners.MagicalBuildersHammer;
import com.fixakathefix.towerpixeldungeon.items.scrolls.ScrollOfPhisonicBlast;
import com.fixakathefix.towerpixeldungeon.journal.Bestiary;
import com.fixakathefix.towerpixeldungeon.messages.Messages;
import com.fixakathefix.towerpixeldungeon.scenes.CellSelector;
import com.fixakathefix.towerpixeldungeon.scenes.GameScene;
import com.fixakathefix.towerpixeldungeon.sprites.ItemSprite;
import com.fixakathefix.towerpixeldungeon.sprites.ItemSpriteSheet;
import com.fixakathefix.towerpixeldungeon.utils.GLog;
import com.fixakathefix.towerpixeldungeon.windows.WndOptions;
import com.watabou.utils.Reflection;
import com.watabou.noosa.Image;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

public class DebugMenu extends Item {

    // Smaller pages leave room for clear navigation controls on shorter screens.
    private static final int PAGE_SIZE = 7;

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
                "Phisonic Blast Scroll",
                "Regular mobs",
                "Bosses",
                "Allies and NPCs",
                "Towers",
                "Quest and special items",
                "Spawn mobs as allies: " + (spawnAsAlly ? "On" : "Off"),
                "Close") {
            @Override
            protected void onSelect(int index) {
                switch (index) {
                    case 0: showItemCategories(0); break;
                    case 1:
                        Item hammer = new MagicalBuildersHammer();
                        if (hammer.collect()) GLog.p("Added: " + Messages.get(hammer, "name"));
                        else GLog.w("Not enough inventory space.");
                        showMainMenu();
                        break;
                    case 2:
                        Item phisonic = new ScrollOfPhisonicBlast();
                        if (phisonic.collect()) GLog.p("Added: " + Messages.get(phisonic, "name"));
                        else GLog.w("Not enough inventory space.");
                        showMainMenu();
                        break;
                    case 3: showMobList("Mobs", categories(Bestiary.NORMAL, Bestiary.ELITE, Bestiary.UNIVERSAL), 0); break;
                    case 4: showMobList("Bosses", categories(Bestiary.BOSSES), 0); break;
                    case 5: showMobList("Allies and NPCs", categories(Bestiary.ALLY), 0); break;
                    case 6: showMobList("Towers", categories(Bestiary.TOWERS), 0); break;
                    case 7: showSpecialItems(); break;
                    case 8:
                        spawnAsAlly = !spawnAsAlly;
                        showMainMenu();
                        break;
                    default: break;
                }
            }
        });
    }

    private ArrayList<Generator.Category> availableItemCategories() {
        ArrayList<Generator.Category> available = new ArrayList<>();
        for (Generator.Category category : Generator.Category.values()) {
            if (category.classes == null || category.classes.length == 0) continue;
            if (!itemClasses(category).isEmpty()) available.add(category);
        }
        return available;
    }

    private String categoryDisplayName(Generator.Category category) {
        if (category == Generator.Category.BOOK) return "Spellbooks";
        return category.name().replace('_', ' ');
    }

    private void showItemCategories(int page) {
        ArrayList<Generator.Category> available = availableItemCategories();
        int totalPages = Math.max(1, (available.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        page = Math.max(0, Math.min(page, totalPages - 1));
        int start = page * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, available.size());
        ArrayList<String> choices = new ArrayList<>();
        for (int i = start; i < end; i++) {
            choices.add(categoryDisplayName(available.get(i)));
        }
        addPageControls(choices, page, totalPages);
        choices.add("Back");
        final int itemCount = end - start;
        final int currentPage = page;
        GameScene.show(new WndOptions(new ItemSprite(this), "Item Categories - Page "
                + (page + 1) + "/" + totalPages,
                "Choose an item category.", choices.toArray(new String[0])) {
            @Override
            protected void onSelect(int index) {
                if (index < itemCount) {
                    Generator.Category category = available.get(start + index);
                    showItemList(category, itemClasses(category), 0);
                } else {
                    int targetPage = pageFromControl(index - itemCount, currentPage, totalPages);
                    if (targetPage >= 0) showItemCategories(targetPage);
                    else showMainMenu();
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
        int totalPages = Math.max(1, (items.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        page = Math.max(0, Math.min(page, totalPages - 1));
        int start = page * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, items.size());
        ArrayList<String> choices = new ArrayList<>();
        for (int i = start; i < end; i++) choices.add(Messages.get(items.get(i), "name"));
        addPageControls(choices, page, totalPages);
        choices.add("Back to categories");
        final int itemCount = end - start;
        final int currentPage = page;
        GameScene.show(new WndOptions(new ItemSprite(this),
                categoryDisplayName(category) + " - Page " + (page + 1) + "/" + totalPages,
                "Choose an item to add to your inventory.", choices.toArray(new String[0])) {
            @Override
            protected boolean hasIcon(int index) { return index < itemCount; }
            @Override
            protected Image getIcon(int index) {
                Item preview = Reflection.newInstance(items.get(start + index));
                return preview == null ? null : new ItemSprite(preview);
            }
            @Override
            protected void onSelect(int index) {
                if (index < itemCount) {
                    selectedItem = items.get(start + index);
                    Item item = Reflection.newInstance(selectedItem);
                    if (item != null) {
                        item.random();
                        if (item.collect()) GLog.p("Added: " + Messages.get(item, "name"));
                        else GLog.w("Not enough inventory space.");
                    }
                    showItemList(category, items, currentPage);
                } else {
                    int targetPage = pageFromControl(index - itemCount, currentPage, totalPages);
                    if (targetPage >= 0) showItemList(category, items, targetPage);
                    else showItemCategories(0);
                }
            }
        });
    }

    private ArrayList<Class<? extends Item>> specialItemClasses() {
        ArrayList<Class<? extends Item>> items = new ArrayList<>();
        Class<?>[] candidates = new Class<?>[]{
                com.fixakathefix.towerpixeldungeon.items.Amulet.class,
                com.fixakathefix.towerpixeldungeon.items.Ankh.class,
                com.fixakathefix.towerpixeldungeon.items.ArcaneResin.class,
                com.fixakathefix.towerpixeldungeon.items.BrokenSeal.class,
                com.fixakathefix.towerpixeldungeon.items.Dewdrop.class,
                com.fixakathefix.towerpixeldungeon.items.EnergyCrystal.class,
                com.fixakathefix.towerpixeldungeon.items.Honeypot.class,
                com.fixakathefix.towerpixeldungeon.items.KingsCrown.class,
                com.fixakathefix.towerpixeldungeon.items.LiquidMetal.class,
                com.fixakathefix.towerpixeldungeon.items.LostBackpack.class,
                com.fixakathefix.towerpixeldungeon.items.Stylus.class,
                com.fixakathefix.towerpixeldungeon.items.TengusMask.class,
                com.fixakathefix.towerpixeldungeon.items.Torch.class,
                com.fixakathefix.towerpixeldungeon.items.Waterskin.class,
                com.fixakathefix.towerpixeldungeon.items.quest.CeremonialCandle.class,
                com.fixakathefix.towerpixeldungeon.items.quest.CorpseDust.class,
                com.fixakathefix.towerpixeldungeon.items.quest.CorruptedOoze.class,
                com.fixakathefix.towerpixeldungeon.items.quest.DarkGold.class,
                com.fixakathefix.towerpixeldungeon.items.quest.DwarfToken.class,
                com.fixakathefix.towerpixeldungeon.items.quest.Embers.class,
                com.fixakathefix.towerpixeldungeon.items.quest.GooBlob.class,
                com.fixakathefix.towerpixeldungeon.items.quest.MetalShard.class,
                com.fixakathefix.towerpixeldungeon.items.quest.Pickaxe.class,
                com.fixakathefix.towerpixeldungeon.items.quest.RatSkull.class,
                com.fixakathefix.towerpixeldungeon.items.quest.Vilebloom.class,
                com.fixakathefix.towerpixeldungeon.items.food.Berry.class,
                com.fixakathefix.towerpixeldungeon.items.food.ChargrilledMeat.class,
                com.fixakathefix.towerpixeldungeon.items.food.MysteryMeat.class,
                com.fixakathefix.towerpixeldungeon.items.food.Pasty.class,
                com.fixakathefix.towerpixeldungeon.items.food.StewedMeat.class,
                com.fixakathefix.towerpixeldungeon.items.food.MeatPie.class,
                com.fixakathefix.towerpixeldungeon.items.food.SmallRation.class,
                com.fixakathefix.towerpixeldungeon.items.stuff.BloodCrystal.class,
                com.fixakathefix.towerpixeldungeon.items.stuff.ColorfulNull.class,
                com.fixakathefix.towerpixeldungeon.items.debuggers.StableTeleportScroll.class,
                com.fixakathefix.towerpixeldungeon.items.debuggers.StaffOfBeasts.class,
                com.fixakathefix.towerpixeldungeon.items.debuggers.WandOfDebug.class,
                com.fixakathefix.towerpixeldungeon.items.towerspawners.MagicalBuildersHammer.class,
                com.fixakathefix.towerpixeldungeon.items.towerspawners.SpawnerCamp.class,
                com.fixakathefix.towerpixeldungeon.items.towerspawners.SpawnerCannon.class,
                com.fixakathefix.towerpixeldungeon.items.towerspawners.SpawnerCrossbow.class,
                com.fixakathefix.towerpixeldungeon.items.towerspawners.SpawnerDartgun.class,
                com.fixakathefix.towerpixeldungeon.items.towerspawners.SpawnerDisintegration.class,
                com.fixakathefix.towerpixeldungeon.items.towerspawners.SpawnerGrave.class,
                com.fixakathefix.towerpixeldungeon.items.towerspawners.SpawnerGuard.class,
                com.fixakathefix.towerpixeldungeon.items.towerspawners.SpawnerLightning.class,
                com.fixakathefix.towerpixeldungeon.items.towerspawners.SpawnerTntlog.class,
                com.fixakathefix.towerpixeldungeon.items.towerspawners.SpawnerTotemAttack.class,
                com.fixakathefix.towerpixeldungeon.items.towerspawners.SpawnerTotemHealing.class,
                com.fixakathefix.towerpixeldungeon.items.towerspawners.SpawnerTotemNecrotic.class,
                com.fixakathefix.towerpixeldungeon.items.towerspawners.SpawnerTotemShield.class,
                com.fixakathefix.towerpixeldungeon.items.towerspawners.SpawnerWall.class,
                com.fixakathefix.towerpixeldungeon.items.towerspawners.SpawnerWand.class
        };
        for (Class<?> candidate : candidates) {
            if (candidate != null && Item.class.isAssignableFrom(candidate)
                    && !Modifier.isAbstract(candidate.getModifiers())) {
                items.add(candidate.asSubclass(Item.class));
            }
        }
        return items;
    }

    private void showSpecialItems() {
        ArrayList<Class<? extends Item>> items = specialItemClasses();
        int totalPages = Math.max(1, (items.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        showSpecialItemPage(items, 0, totalPages);
    }

    private void showSpecialItemPage(List<Class<? extends Item>> items, int page, int totalPages) {
        int start = page * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, items.size());
        ArrayList<String> choices = new ArrayList<>();
        for (int i = start; i < end; i++) choices.add(Messages.get(items.get(i), "name"));
        addPageControls(choices, page, totalPages);
        choices.add("Back");
        final int itemCount = end - start;
        final int currentPage = page;
        GameScene.show(new WndOptions(new ItemSprite(this),
                "Quest and Special Items - Page " + (page + 1) + "/" + totalPages,
                "Special, quest, debug and tower items.", choices.toArray(new String[0])) {
            @Override
            protected boolean hasIcon(int index) { return index < itemCount; }
            @Override
            protected Image getIcon(int index) {
                Item preview = Reflection.newInstance(items.get(start + index));
                return preview == null ? null : new ItemSprite(preview);
            }
            @Override
            protected void onSelect(int index) {
                if (index < itemCount) {
                    Item item = Reflection.newInstance(items.get(start + index));
                    if (item != null && item.collect()) GLog.p("Added: " + item.name());
                    else GLog.w("Not enough inventory space or item unavailable.");
                    showSpecialItemPage(items, currentPage, totalPages);
                } else {
                    int targetPage = pageFromControl(index - itemCount, currentPage, totalPages);
                    if (targetPage >= 0) showSpecialItemPage(items, targetPage, totalPages);
                    else showMainMenu();
                }
            }
        });
    }

    private void addPageControls(ArrayList<String> choices, int page, int totalPages) {
        if (page > 1) choices.add("First page");
        if (page > 0) choices.add("Previous page");
        if (page < totalPages - 1) choices.add("Next page");
        if (page < totalPages - 2) choices.add("Last page");
    }

    // Returns a destination page, or -1 when the final Back option was selected.
    private int pageFromControl(int controlIndex, int page, int totalPages) {
        int index = controlIndex;
        if (page > 1) {
            if (index-- == 0) return 0;
        }
        if (page > 0) {
            if (index-- == 0) return page - 1;
        }
        if (page < totalPages - 1) {
            if (index-- == 0) return page + 1;
        }
        if (page < totalPages - 2) {
            if (index-- == 0) return totalPages - 1;
        }
        return -1;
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
        int totalPages = Math.max(1, (mobs.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        page = Math.max(0, Math.min(page, totalPages - 1));
        int start = page * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, mobs.size());
        ArrayList<String> choices = new ArrayList<>();
        for (int i = start; i < end; i++) choices.add(Messages.get(mobs.get(i), "name"));
        addPageControls(choices, page, totalPages);
        choices.add("Back");
        final int mobCount = end - start;
        final int currentPage = page;
        GameScene.show(new WndOptions(new ItemSprite(this), title + " - Page "
                + (page + 1) + "/" + totalPages,
                "Choose a creature to place on an empty tile.", choices.toArray(new String[0])) {
            @Override
            protected void onSelect(int index) {
                if (index < mobCount) {
                    selectedMob = mobs.get(start + index);
                    GameScene.selectCell(spawnSelector);
                    return;
                }
                int targetPage = pageFromControl(index - mobCount, currentPage, totalPages);
                if (targetPage >= 0) showMobList(title, mobs, targetPage);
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
