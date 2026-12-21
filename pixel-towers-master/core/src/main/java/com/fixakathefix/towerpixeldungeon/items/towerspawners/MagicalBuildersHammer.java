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
        return actions;
    }

    @Override
    public String actionName(String action, Hero hero) {
        if (action.equals("build")) return Messages.get(this, "ac_build");
        return super.actionName(action, hero);
    }

    @Override
    public void execute(Hero hero, String action) {
        if (action.equals("build")) {
            GameScene.cancel();
            showWallChoices();
        } else {
            super.execute(hero, action);
        }
    }

    private void showWallChoices() {
        String[] choices = new String[WALL_TYPES.length + 1];
        for (int i = 0; i < WALL_TYPES.length; i++) {
            choices[i] = Messages.get(WALL_TYPES[i], "name");
        }
        choices[WALL_TYPES.length] = Messages.get(this, "cancel");
        GameScene.show(new WndOptions(new ItemSprite(this), Messages.get(this, "title"),
                Messages.get(this, "prompt"), choices) {
            @Override
            protected void onSelect(int index) {
                if (index >= 0 && index < WALL_TYPES.length) {
                    selectedWall = WALL_TYPES[index];
                    GameScene.selectCell(placeSelector);
                }
            }
        });
    }

    private final CellSelector.Listener placeSelector = new CellSelector.Listener() {
        @Override
        public void onSelect(Integer cell) {
            if (cell == null) return;
            if (!Dungeon.level.insideMap(cell) || !Dungeon.level.passable[cell]
                    || Actor.findChar(cell) != null) {
                GLog.w(Messages.get(MagicalBuildersHammer.class, "invalid_tile"));
                return;
            }
            TowerCWall wall = Reflection.newInstance(selectedWall);
            if (wall == null) {
                GLog.w(Messages.get(MagicalBuildersHammer.class, "failed"));
                return;
            }
            wall.pos = cell;
            wall.alignment = Char.Alignment.ALLY;
            GameScene.add(wall);
            Dungeon.level.occupyCell(wall);
            Statistics.towersbuilt++;
            GLog.p(Messages.get(MagicalBuildersHammer.class, "built",
                    Messages.get(wall, "name")));
        }

        @Override
        public String prompt() {
            return Messages.get(MagicalBuildersHammer.class, "place_prompt");
        }
    };

    @Override
    public int value() {
        return 200;
    }
}
