package com.gabo.tbdemo.stages.worlds;

import com.badlogic.gdx.utils.Array;

public class LevelManager {
    private Array<String> levels;
    private int currentLevelIndex = 1;

    public LevelManager() {
        levels = new Array<>();
        levels.add("maps/project/tutorial.tmx");
        levels.add("maps/project/playground.tmx");
    }

    public Level getCurrentLevel() {
        return new Level(levels.get(currentLevelIndex));
    }

    public boolean nextLevel() {
        if (currentLevelIndex + 1 < levels.size) {
            currentLevelIndex++;
            return true;
        }
        return false;
    }
}
