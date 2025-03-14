package com.gabo.tbdemo.entities;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.gabo.tbdemo.interfaces.PhaseListener;

public abstract class Unit extends Actor implements PhaseListener {
    public boolean active = true;
    public UnitStates state = UnitStates.WAITING;

}
