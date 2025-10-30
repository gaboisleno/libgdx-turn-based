package com.gabo.tbdemo.stages.worlds;

import com.badlogic.gdx.utils.Array;

public class LevelManager {
    private Array<String> levels;
    private int currentLevelIndex = 1;

    public LevelManager() {
        levels = new Array<>();
        levels.add("maps/project/room_0.tmx");
        levels.add("maps/project/room_1.tmx");
    }

    public LevelStage getCurrentLevel() {
        return new LevelStage(levels.get(currentLevelIndex));
    }

    public boolean nextLevel() {
        if (currentLevelIndex + 1 < levels.size) {
            currentLevelIndex++;
            return true;
        }
        return false;
    }
}
