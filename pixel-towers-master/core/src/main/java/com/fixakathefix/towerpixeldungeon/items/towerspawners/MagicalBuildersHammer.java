package com.fixakathefix.towerpixeldungeon.items.towerspawners;

import com.fixakathefix.towerpixeldungeon.Dungeon;
import com.fixakathefix.towerpixeldungeon.effects.CellEmitter;
import com.fixakathefix.towerpixeldungeon.effects.particles.FlameParticle;
import com.fixakathefix.towerpixeldungeon.Statistics;
import com.fixakathefix.towerpixeldungeon.actors.Actor;
import com.fixakathefix.towerpixeldungeon.actors.Char;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.IceWall;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.Tower;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.Obelisk;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.ObeliskBloodstone;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.ObeliskPermafrost;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.ObeliskNecrotic;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.ObeliskHealing;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.ObeliskGuardian;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.ObeliskStorm;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.ObeliskFrost;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.TowerCWall;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.TowerWall1;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.TowerWall2;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.TowerWall3;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.TowerWallRunic;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.TowerWallSpiked;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.ThornWall;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.ObsidianWall;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.DemonicWall;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.EnergyWall;
import com.fixakathefix.towerpixeldungeon.actors.hero.Hero;
import com.fixakathefix.towerpixeldungeon.items.Item;
import com.fixakathefix.towerpixeldungeon.journal.Bestiary;
import com.fixakathefix.towerpixeldungeon.levels.Level;
import com.fixakathefix.towerpixeldungeon.levels.Arena;
import com.fixakathefix.towerpixeldungeon.levels.Terrain;
import com.fixakathefix.towerpixeldungeon.messages.Messages;
import com.fixakathefix.towerpixeldungeon.scenes.CellSelector;
import com.fixakathefix.towerpixeldungeon.scenes.GameScene;
import com.fixakathefix.towerpixeldungeon.sprites.ItemSprite;
import com.fixakathefix.towerpixeldungeon.sprites.ItemSpriteSheet;
import com.fixakathefix.towerpixeldungeon.utils.GLog;
import com.fixakathefix.towerpixeldungeon.windows.WndOptions;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class MagicalBuildersHammer extends Item {

    private static final Class<? extends TowerCWall>[] WALL_TYPES = new Class[]{
            TowerWall1.class, TowerWall2.class, TowerWall3.class,
            TowerWallRunic.class, TowerWallSpiked.class, IceWall.class, ThornWall.class, ObsidianWall.class,
            DemonicWall.class, EnergyWall.class
    };

    private Class<? extends TowerCWall> selectedWall;
    private boolean selectedGate;
    private Class<? extends Obelisk> selectedObelisk;
    private Class<? extends Tower> selectedTower;
    private boolean rowPlacement;
    private int rowStart = -1;

    {
        image = ItemSpriteSheet.WAR_HAMMER;
        defaultAction = "build";
        unique = true;
    }

    private static String hammerText(String key) {
        switch (key) {
            case "name": return "Magical Builder's Hammer";
            case "desc": return "An enchanted construction tool that lets you choose and place defensive walls on empty floor tiles.";
            case "ac_build": return "BUILD WALL";
            case "ac_build_row": return "BUILD WALL IN ROW";
            case "title": return "Wall Construction";
            case "prompt": return "Choose a wall design to construct.";
            case "cancel": return "Cancel";
            case "gate": return "Fortress Gate";
            case "place_prompt": return "Choose an empty floor tile for the wall.";
            case "gate_prompt": return "Choose an empty floor tile for the gate.";
            case "row_start_prompt": return "Choose the first tile of the wall row.";
            case "row_end_prompt": return "Choose the last tile of the wall row.";
            case "row_straight": return "The wall row must be horizontal or vertical.";
            case "row_blocked": return "The row contains a blocked or occupied tile; nothing was built.";
            case "row_built": return "Wall row constructed.";
            case "gate_built": return "Fortress gate constructed.";
            case "invalid_tile": return "Choose an empty floor tile.";
            case "failed": return "The wall could not be constructed.";
            case "built": return "Wall constructed.";
            case "continue": return "Continue";
            case "map_wall": return "Build Map Wall";
            case "barricade": return "Build Barricade";
            case "remove_barricade": return "Destroy Barricade";
            case "remove_map_wall": return "Destroy Map Wall";
            case "waves": return "Toggle Waves";
            case "barricade_prompt": return "Choose an empty floor tile for a destructible barricade.";
            case "remove_barricade_prompt": return "Choose a barricade to remove.";
            case "map_wall_prompt": return "Choose an empty floor tile for a permanent map wall.";
            case "remove_map_wall_prompt": return "Choose a wall tile to remove.";
            case "map_wall_built": return "Map wall placed. It is part of the level, not a tower.";
            case "map_wall_removed": return "Map wall removed.";
            case "not_map_wall": return "Choose a normal wall tile inside the map.";
            case "waves_arena_only": return "Wave control is available only in Arena maps.";
            case "waves_disabled": return "Automatic waves are now disabled on this map.";
            case "waves_enabled": return "Automatic waves are now enabled on this map.";
            case "obelisk_bloodstone": return "Summon Bloodstone Obelisk";
            case "obelisk_permafrost": return "Summon Permafrost Obelisk";
            case "obelisk_necrotic": return "Summon Necrotic Obelisk";
            case "obelisk_healing": return "Summon Healing Obelisk";
            case "obelisk_guardian": return "Summon Guardian Obelisk";
            case "obelisk_storm": return "Summon Storm Obelisk";
            case "obelisk_frost": return "Summon Frost Obelisk";
            case "obelisk_prompt": return "Choose an empty floor tile for the obelisk.";
            case "obelisk_built": return "Obelisk summoned.";
            default: return key;
        }
    }

    @Override
    public String name() {
        return hammerText("name");
    }

    @Override
    public String desc() {
        return hammerText("desc");
    }

    @Override
    public boolean isUpgradable() {
        return false;
    }

    @Override
    public boolean isIdentified() {
        return true;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.add("build");
        return actions;
    }

    @Override
    public String actionName(String action, Hero hero) {
        if (action.equals("build")) return "OPEN BUILDER";
        if (action.equals("build_row")) return hammerText("ac_build_row");
        return super.actionName(action, hero);
    }

    @Override
    public void execute(Hero hero) {
        GameScene.cancel();
        showMainMenu(hero);
    }

    private void showMainMenu(Hero hero) {
        String[] choices = new String[]{"Towers", "Walls", "Obelisks", "Other Tools"};
        GameScene.show(new WndOptions(new ItemSprite(this), hammerText("title"),
                "Choose a construction category.", choices) {
            @Override
            protected void onSelect(int index) {
                if (index == 0) showTowerChoices();
                else if (index == 1) showWallMenu(hero);
                else if (index == 2) showObeliskChoices();
                else if (index == 3) showOtherTools();
            }
        });
    }

    private void showTowerChoices() {
        showTowerChoices(0);
    }

    private void showTowerChoices(final int page) {
        final ArrayList<Class<? extends Tower>> towerTypes = new ArrayList<>();
        for (Class<?> type : Bestiary.TOWERS.entities()) {
            if (Tower.class.isAssignableFrom(type) && !TowerCWall.class.isAssignableFrom(type)) {
                @SuppressWarnings("unchecked")
                Class<? extends Tower> towerType = (Class<? extends Tower>) type;
                towerTypes.add(towerType);
            }
        }

        final int pageSize = 7;
        final int startIndex = page * pageSize;
        final int endIndex = Math.min(startIndex + pageSize, towerTypes.size());
        final boolean hasPrevious = page > 0;
        final boolean hasNext = endIndex < towerTypes.size();
        String[] choices = new String[(endIndex - startIndex)
                + (hasPrevious ? 1 : 0) + (hasNext ? 1 : 0) + 1];
        int choiceIndex = 0;
        if (hasPrevious) choices[choiceIndex++] = "Previous Page";
        for (int i = startIndex; i < endIndex; i++) {
            choices[choiceIndex++] = Messages.get(towerTypes.get(i), "name");
        }
        if (hasNext) choices[choiceIndex++] = "Next Page";
        choices[choiceIndex] = hammerText("cancel");

        final int previousIndex = hasPrevious ? 0 : -1;
        final int nextIndex = hasNext ? choices.length - 2 : -1;
        final int towerOffset = hasPrevious ? 1 : 0;
        GameScene.show(new WndOptions(new ItemSprite(this),
                "Tower Construction (" + (page + 1) + "/" + ((towerTypes.size() + pageSize - 1) / pageSize) + ")",
                "Choose a tower to place.", choices) {
            @Override
            protected void onSelect(int index) {
                if (hasPrevious && index == previousIndex) {
                    showTowerChoices(page - 1);
                } else if (hasNext && index == nextIndex) {
                    showTowerChoices(page + 1);
                } else if (index >= towerOffset && index < towerOffset + endIndex - startIndex) {
                    selectedTower = towerTypes.get(startIndex + index - towerOffset);
                    GameScene.selectCell(towerSelector);
                }
            }
        });
    }

    private void showWallMenu(Hero hero) {
        String[] choices = new String[]{
                hammerText("ac_build"), hammerText("ac_build_row"), hammerText("gate"),
                hammerText("map_wall"), hammerText("remove_map_wall"),
                hammerText("barricade"), hammerText("remove_barricade"), hammerText("cancel")
        };
        GameScene.show(new WndOptions(new ItemSprite(this), "Walls",
                "Choose a wall or barrier action.", choices) {
            @Override
            protected void onSelect(int index) {
                if (index == 0) {
                    rowPlacement = false;
                    rowStart = -1;
                    showWallChoices();
                } else if (index == 1) {
                    rowPlacement = true;
                    rowStart = -1;
                    showWallChoices();
                }
                else if (index == 2) {
                    rowPlacement = false;
                    rowStart = -1;
                    selectedWall = null;
                    selectedGate = true;
                    GameScene.selectCell(placeSelector);
                } else if (index == 3) GameScene.selectCell(mapWallSelector);
                else if (index == 4) GameScene.selectCell(removeMapWallSelector);
                else if (index == 5) GameScene.selectCell(barricadeSelector);
                else if (index == 6) GameScene.selectCell(removeBarricadeSelector);
            }
        });
    }

    private void showObeliskChoices() {
        String[] choices = new String[]{
                hammerText("obelisk_bloodstone"), hammerText("obelisk_permafrost"),
                hammerText("obelisk_necrotic"), hammerText("obelisk_healing"),
                hammerText("obelisk_guardian"), hammerText("obelisk_storm"),
                hammerText("obelisk_frost"), hammerText("cancel")
        };
        GameScene.show(new WndOptions(new ItemSprite(this), "Obelisks",
                "Choose an obelisk to summon.", choices) {
            @Override
            protected void onSelect(int index) {
                switch (index) {
                    case 0: selectedObelisk = ObeliskBloodstone.class; break;
                    case 1: selectedObelisk = ObeliskPermafrost.class; break;
                    case 2: selectedObelisk = ObeliskNecrotic.class; break;
                    case 3: selectedObelisk = ObeliskHealing.class; break;
                    case 4: selectedObelisk = ObeliskGuardian.class; break;
                    case 5: selectedObelisk = ObeliskStorm.class; break;
                    case 6: selectedObelisk = ObeliskFrost.class; break;
                    default: return;
                }
                GameScene.selectCell(obeliskSelector);
            }
        });
    }

    private void showOtherTools() {
        String[] choices = new String[]{hammerText("waves"), hammerText("cancel")};
        GameScene.show(new WndOptions(new ItemSprite(this), "Other Tools",
                "Choose a utility action.", choices) {
            @Override
            protected void onSelect(int index) {
                if (index == 0) toggleWaves();
            }
        });
    }

    @Override
    public void execute(Hero hero, String action) {
        if (action.equals("build")) {
            GameScene.cancel();
            showMainMenu(hero);
        } else if (action.equals("build_row")) {
            GameScene.cancel();
            rowPlacement = true;
            rowStart = -1;
            showWallChoices();
        } else {
            super.execute(hero, action);
        }
    }

    private void showWallChoices() {
        String[] choices = new String[WALL_TYPES.length + 2];
        for (int i = 0; i < WALL_TYPES.length; i++) {
            choices[i] = Messages.get(WALL_TYPES[i], "name");
        }
        choices[WALL_TYPES.length] = hammerText("gate");
        choices[WALL_TYPES.length + 1] = hammerText("cancel");
        GameScene.show(new WndOptions(new ItemSprite(this), hammerText("title"),
                hammerText("prompt"), choices) {
            @Override
            protected void onSelect(int index) {
                if (index >= 0 && index < WALL_TYPES.length) {
                    selectedWall = WALL_TYPES[index];
                    selectedGate = false;
                    GameScene.selectCell(rowPlacement ? rowStartSelector : placeSelector);
                } else if (index == WALL_TYPES.length) {
                    selectedWall = null;
                    selectedGate = true;
                    GameScene.selectCell(placeSelector);
                }
            }
        });
    }


    private boolean isTransitionCell(int cell) {
        for (com.fixakathefix.towerpixeldungeon.levels.features.LevelTransition transition : Dungeon.level.transitions) {
            if (transition.cell() == cell) return true;
        }
        return false;
    }

    private boolean validMapWallTile(int cell) {
        if (!Dungeon.level.insideMap(cell) || !Dungeon.level.passable[cell]
                || Actor.findChar(cell) != null || isTransitionCell(cell)
                || Dungeon.level.heaps.get(cell) != null
                || Dungeon.level.plants.get(cell) != null
                || Dungeon.level.traps.get(cell) != null) return false;
        int terrain = Dungeon.level.map[cell];
        return terrain == Terrain.EMPTY || terrain == Terrain.EMPTY_DECO
                || terrain == Terrain.EMPTY_SP || terrain == Terrain.GRASS
                || terrain == Terrain.WATER;
    }

    private void toggleWaves() {
        if (!(Dungeon.level instanceof Arena)) {
            GLog.w(hammerText("waves_arena_only"));
            return;
        }
        Arena arena = (Arena) Dungeon.level;
        arena.setWavesDisabled(!arena.wavesDisabled);
        GLog.p(hammerText(arena.wavesDisabled ? "waves_disabled" : "waves_enabled"));
    }

    private final CellSelector.Listener mapWallSelector = new CellSelector.Listener() {
        @Override
        public void onSelect(Integer cell) {
            if (cell == null) return;
            if (!validMapWallTile(cell)) {
                GLog.w(hammerText("invalid_tile"));
                return;
            }
            Level.set(cell, Terrain.WALL);
            Dungeon.level.cleanWalls();
            GameScene.updateMap(cell);
            GLog.p(hammerText("map_wall_built"));
        }

        @Override
        public String prompt() {
            return hammerText("map_wall_prompt");
        }
    };

    private final CellSelector.Listener removeMapWallSelector = new CellSelector.Listener() {
        @Override
        public void onSelect(Integer cell) {
            if (cell == null) return;
            if (!Dungeon.level.insideMap(cell) || Actor.findChar(cell) != null
                    || isTransitionCell(cell)
                    || (Dungeon.level.map[cell] != Terrain.WALL
                    && Dungeon.level.map[cell] != Terrain.WALL_DECO)) {
                GLog.w(hammerText("not_map_wall"));
                return;
            }
            Level.set(cell, Terrain.EMPTY);
            Dungeon.level.cleanWalls();
            GameScene.updateMap(cell);
            GLog.p(hammerText("map_wall_removed"));
        }

        @Override
        public String prompt() {
            return hammerText("remove_map_wall_prompt");
        }
    };


    private final CellSelector.Listener barricadeSelector = new CellSelector.Listener() {
        @Override
        public void onSelect(Integer cell) {
            if (cell == null) return;
            if (!validMapWallTile(cell)) {
                GLog.w(hammerText("invalid_tile"));
                return;
            }
            Level.set(cell, Terrain.BARRICADE);
            GameScene.updateMap(cell);
            GLog.p("Destructible barricade built.");
        }
        @Override
        public String prompt() { return hammerText("barricade_prompt"); }
    };

    private final CellSelector.Listener removeBarricadeSelector = new CellSelector.Listener() {
        @Override
        public void onSelect(Integer cell) {
            if (cell == null) return;
            if (!Dungeon.level.insideMap(cell) || Actor.findChar(cell) != null
                    || Dungeon.level.map[cell] != Terrain.BARRICADE) {
                GLog.w("Choose an unoccupied barricade.");
                return;
            }
            Level.set(cell, Terrain.EMPTY);
            GameScene.updateMap(cell);
            GLog.p("Barricade removed.");
        }
        @Override
        public String prompt() { return hammerText("remove_barricade_prompt"); }
    };

    private boolean validBuildTile(int cell) {
        return Dungeon.level.insideMap(cell) && Dungeon.level.passable[cell]
                && Actor.findChar(cell) == null;
    }

    private boolean buildWallAt(int cell) {
        if (!validBuildTile(cell)) return false;
        TowerCWall wall = Reflection.newInstance(selectedWall);
        if (wall == null) return false;
        wall.pos = cell;
        wall.alignment = Char.Alignment.ALLY;
        GameScene.add(wall);
        Dungeon.level.occupyCell(wall);
        Statistics.towersbuilt++;
        return true;
    }

    private final CellSelector.Listener placeSelector = new CellSelector.Listener() {
        @Override
        public void onSelect(Integer cell) {
            if (cell == null) return;
            if (!validBuildTile(cell)) {
                GLog.w(hammerText("invalid_tile"));
                return;
            }
            if (selectedGate) {
                Level.set(cell, Terrain.FORTRESS_GATE);
                GameScene.updateMap(cell);
                GLog.p(hammerText("gate_built"));
                return;
            }
            if (!buildWallAt(cell)) {
                GLog.w(hammerText("failed"));
                return;
            }
            GLog.p(hammerText("built"));
        }

        @Override
        public String prompt() {
            return hammerText(selectedGate ? "gate_prompt" : "place_prompt");
        }
    };

    private final CellSelector.Listener rowStartSelector = new CellSelector.Listener() {
        @Override
        public void onSelect(Integer cell) {
            if (cell == null) return;
            if (!validBuildTile(cell)) {
                GLog.w(hammerText("invalid_tile"));
                return;
            }
            rowStart = cell;
            // CellSelector.select() calls GameScene.ready() after this callback,
            // which resets the active selector. Use a confirmation window to
            // install the endpoint selector after that reset has completed.
            GameScene.show(new WndOptions(new ItemSprite(MagicalBuildersHammer.this),
                    hammerText("title"),
                    hammerText("row_end_prompt"),
                    hammerText("continue")) {
                @Override
                protected void onSelect(int index) {
                    if (index == 0) {
                        // Keep the endpoint instruction visible in the message log as well
                        // as in the cell-selector prompt, which can be easy to miss on mobile.
                        GLog.p(hammerText("row_end_prompt"));
                        GameScene.selectCell(rowEndSelector);
                    }
                }
            });
        }

        @Override
        public String prompt() {
            return hammerText("row_start_prompt");
        }
    };

    private final CellSelector.Listener rowEndSelector = new CellSelector.Listener() {
        @Override
        public void onSelect(Integer cell) {
            if (cell == null) return;
            if (!validBuildTile(cell)) {
                GLog.w(hammerText("invalid_tile"));
                return;
            }
            int width = Dungeon.level.width();
            int dx = cell % width - rowStart % width;
            int dy = cell / width - rowStart / width;
            if (dx != 0 && dy != 0) {
                GLog.w(hammerText("row_straight"));
                return;
            }
            int step = dx == 0 ? (dy >= 0 ? width : -width) : (dx >= 0 ? 1 : -1);
            int distance = dx == 0 ? Math.abs(dy) : Math.abs(dx);
            for (int i = 0; i <= distance; i++) {
                int target = rowStart + i * step;
                if (!validBuildTile(target)) {
                    GLog.w(hammerText("row_blocked"));
                    return;
                }
            }
            int built = 0;
            for (int i = 0; i <= distance; i++) {
                if (buildWallAt(rowStart + i * step)) built++;
            }
            GLog.p(hammerText("row_built"));
        }

        @Override
        public String prompt() {
            return hammerText("row_end_prompt");
        }
    };

    @Override
    public int value() {
        return 200;
    }

    private final CellSelector.Listener towerSelector = new CellSelector.Listener() {
        @Override
        public void onSelect(Integer cell) {
            if (cell == null) return;
            if (!validBuildTile(cell)) {
                GLog.w(hammerText("invalid_tile"));
                return;
            }
            Tower tower = Reflection.newInstance(selectedTower);
            if (tower == null) {
                GLog.w(hammerText("failed"));
                return;
            }
            tower.pos = cell;
            tower.alignment = Char.Alignment.ALLY;
            GameScene.add(tower);
            Dungeon.level.occupyCell(tower);
            Statistics.towersbuilt++;
            GLog.p("Tower placed.");
        }

        @Override
        public String prompt() {
            return "Choose an empty floor tile for the tower.";
        }
    };

    private final CellSelector.Listener obeliskSelector = new CellSelector.Listener() {
        @Override
        public void onSelect(Integer cell) {
            if (cell == null) return;
            if (!validMapWallTile(cell)) {
                GLog.w(hammerText("invalid_tile"));
                return;
            }
            Obelisk obelisk = Reflection.newInstance(selectedObelisk);
            if (obelisk == null) {
                GLog.w(hammerText("failed"));
                return;
            }
            obelisk.pos = cell;
            obelisk.alignment = Char.Alignment.ALLY;
            GameScene.add(obelisk);
            Dungeon.level.occupyCell(obelisk);
            CellEmitter.get(cell).burst(FlameParticle.FACTORY, 10);
            GLog.p(hammerText("obelisk_built"));
        }

        @Override
        public String prompt() {
            return hammerText("obelisk_prompt");
        }
    };


}
