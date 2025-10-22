package com.gabo.tbdemo.stages.worlds.events;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Event;

public class LevelCompleteEvent extends Event {
    public final Actor actor;

    public LevelCompleteEvent(Actor actor) {
        this.actor = actor;
    }
}
