package com.gabo.tbdemo.entities.wall;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.gabo.tbdemo.utils.GameManager;

public class Wall extends Actor {
    public Wall(float x, float y) {
        setName("Wall");
        setBounds(x, y, 32, 32);

        GameManager.getInstance().occupiedCells.add(new Vector2(x, y));
    }
}
