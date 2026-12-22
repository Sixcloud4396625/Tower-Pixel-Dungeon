package com.fixakathefix.towerpixeldungeon.items.towerspawners;

import com.fixakathefix.towerpixeldungeon.Dungeon;
import com.fixakathefix.towerpixeldungeon.Statistics;
import com.fixakathefix.towerpixeldungeon.actors.Actor;
import com.fixakathefix.towerpixeldungeon.actors.Char;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.IceWall;
import com.fixakathefix.towerpixeldungeon.actors.mobs.towers.Tower;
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
import com.fixakathefix.towerpixeldungeon.levels.Level;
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
    private boolean rowPlacement;
    private int rowStart = -1;

    {
        image = ItemSpriteSheet.WAR_HAMMER;
        defaultAction = "build";
        unique = true;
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
        actions.add("build_row");
        return actions;
    }

    @Override
    public String actionName(String action, Hero hero) {
        if (action.equals("build")) return Messages.get(this, "ac_build");
        if (action.equals("build_row")) return Messages.get(this, "ac_build_row");
        return super.actionName(action, hero);
    }

    @Override
    public void execute(Hero hero) {
        GameScene.cancel();
        String[] choices = new String[]{
                Messages.get(this, "ac_build"),
                Messages.get(this, "ac_build_row"),
                Messages.get(this, "gate")
        };
        GameScene.show(new WndOptions(new ItemSprite(this), Messages.get(this, "title"),
                Messages.get(this, "prompt"), choices) {
            @Override
            protected void onSelect(int index) {
                if (index == 0) {
                    execute(hero, "build");
                } else if (index == 1) {
                    execute(hero, "build_row");
                } else if (index == 2) {
                    rowPlacement = false;
                    rowStart = -1;
                    selectedWall = null;
                    selectedGate = true;
                    GameScene.selectCell(placeSelector);
                }
            }
        });
    }

    @Override
    public void execute(Hero hero, String action) {
        if (action.equals("build") || action.equals("build_row")) {
            GameScene.cancel();
            rowPlacement = action.equals("build_row");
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
        choices[WALL_TYPES.length] = Messages.get(this, "gate");
        choices[WALL_TYPES.length + 1] = Messages.get(this, "cancel");
        GameScene.show(new WndOptions(new ItemSprite(this), Messages.get(this, "title"),
                Messages.get(this, "prompt"), choices) {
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
                GLog.w(Messages.get(MagicalBuildersHammer.class, "invalid_tile"));
                return;
            }
            if (selectedGate) {
                Level.set(cell, Terrain.DOOR);
                GameScene.updateMap(cell);
                GLog.p(Messages.get(MagicalBuildersHammer.class, "gate_built"));
                return;
            }
            if (!buildWallAt(cell)) {
                GLog.w(Messages.get(MagicalBuildersHammer.class, "failed"));
                return;
            }
            GLog.p(Messages.get(MagicalBuildersHammer.class, "built",
                    Messages.get(selectedWall, "name")));
        }

        @Override
        public String prompt() {
            return Messages.get(MagicalBuildersHammer.class,
                    selectedGate ? "gate_prompt" : "place_prompt");
        }
    };

    private final CellSelector.Listener rowStartSelector = new CellSelector.Listener() {
        @Override
        public void onSelect(Integer cell) {
            if (cell == null) return;
            if (!validBuildTile(cell)) {
                GLog.w(Messages.get(MagicalBuildersHammer.class, "invalid_tile"));
                return;
            }
            rowStart = cell;
            // CellSelector.select() calls GameScene.ready() after this callback,
            // which resets the active selector. Use a confirmation window to
            // install the endpoint selector after that reset has completed.
            GameScene.show(new WndOptions(new ItemSprite(MagicalBuildersHammer.this),
                    Messages.get(MagicalBuildersHammer.class, "title"),
                    Messages.get(MagicalBuildersHammer.class, "row_end_prompt"),
                    Messages.get(MagicalBuildersHammer.class, "continue")) {
                @Override
                protected void onSelect(int index) {
                    if (index == 0) {
                        // Keep the endpoint instruction visible in the message log as well
                        // as in the cell-selector prompt, which can be easy to miss on mobile.
                        GLog.p(Messages.get(MagicalBuildersHammer.class, "row_end_prompt"));
                        GameScene.selectCell(rowEndSelector);
                    }
                }
            });
        }

        @Override
        public String prompt() {
            return Messages.get(MagicalBuildersHammer.class, "row_start_prompt");
        }
    };

    private final CellSelector.Listener rowEndSelector = new CellSelector.Listener() {
        @Override
        public void onSelect(Integer cell) {
            if (cell == null) return;
            if (!validBuildTile(cell)) {
                GLog.w(Messages.get(MagicalBuildersHammer.class, "invalid_tile"));
                return;
            }
            int width = Dungeon.level.width();
            int dx = cell % width - rowStart % width;
            int dy = cell / width - rowStart / width;
            if (dx != 0 && dy != 0) {
                GLog.w(Messages.get(MagicalBuildersHammer.class, "row_straight"));
                return;
            }
            int step = dx == 0 ? (dy >= 0 ? width : -width) : (dx >= 0 ? 1 : -1);
            int distance = dx == 0 ? Math.abs(dy) : Math.abs(dx);
            for (int i = 0; i <= distance; i++) {
                int target = rowStart + i * step;
                if (!validBuildTile(target)) {
                    GLog.w(Messages.get(MagicalBuildersHammer.class, "row_blocked"));
                    return;
                }
            }
            int built = 0;
            for (int i = 0; i <= distance; i++) {
                if (buildWallAt(rowStart + i * step)) built++;
            }
            GLog.p(Messages.get(MagicalBuildersHammer.class, "row_built", built,
                    Messages.get(selectedWall, "name")));
        }

        @Override
        public String prompt() {
            return Messages.get(MagicalBuildersHammer.class, "row_end_prompt");
        }
    };

    @Override
    public int value() {
        return 200;
    }
}
