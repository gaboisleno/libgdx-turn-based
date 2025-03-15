package com.gabo.tbdemo.entities;

import java.util.HashSet;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.interfaces.PhaseListener;

public abstract class Unit extends Actor implements PhaseListener {
    public int hp;
    public boolean active = true;
    public UnitStates state = UnitStates.WAITING;

    public HashSet<String> actionList = new HashSet<>();

    public abstract void receiveDamage(float damage);

    public abstract void endTurn();

    public abstract void executeAction(String actionName);

    public Vector2 getGridPosition() {
        int myX = (int) getX() / Core.CELL_WIDTH;
        int myY = (int) getY() / Core.CELL_WIDTH;
        return new Vector2(myX, myY);
    }

}
