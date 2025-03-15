package com.gabo.tbdemo.entities;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.gabo.tbdemo.interfaces.PhaseListener;

public abstract class Unit extends Actor implements PhaseListener {
    public int hp;
    public boolean active = true;
    public UnitStates state = UnitStates.WAITING;

    public abstract void receiveDamage(float damage);

    public abstract void endTurn();

}
