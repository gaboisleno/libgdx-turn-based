package com.gabo.tbdemo.entities;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.gabo.tbdemo.Core;

public abstract class Unit extends Actor implements PhaseListener {
    public UnitStates state;
    public boolean active = true;

    // This method is a callback fired when the game phase change
    public abstract void onPhaseChange(String phase);

    public abstract void onFocus();

    public abstract void onBlur();

    public Vector2 getGridPosition() {
        int myX = (int) getX() / Core.CELL_WIDTH;
        int myY = (int) getY() / Core.CELL_WIDTH;
        return new Vector2(myX, myY);
    }
}
