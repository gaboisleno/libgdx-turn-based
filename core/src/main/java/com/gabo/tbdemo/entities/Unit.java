package com.gabo.tbdemo.entities;

import com.badlogic.gdx.scenes.scene2d.Actor;

public abstract class Unit extends Actor {
    public boolean active = true;

    // This method is a callback fired when the game phase change
    public abstract void onPhaseChange(String phase);

    public abstract void onFocus();

    public abstract void onBlur();
}
