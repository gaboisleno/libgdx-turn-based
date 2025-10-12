package com.gabo.tbdemo.entities.objects;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.stages.core.GameManager;

public class Wall extends Actor {
    public Wall(float x, float y) {
        setName("Wall");
        setBounds(x, y, Core.CELL_WIDTH, Core.CELL_WIDTH);

        int cellX = (int) x / Core.CELL_WIDTH;
        int cellY = (int) y / Core.CELL_WIDTH;

        GameManager
                .getInstance().cellManager
                .occupyCell(new Vector2(cellX, cellY), this);
    }
}
