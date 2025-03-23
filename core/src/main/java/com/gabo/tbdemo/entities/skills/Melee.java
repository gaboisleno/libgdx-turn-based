package com.gabo.tbdemo.entities.skills;

import com.gabo.tbdemo.entities.Unit;
import com.gabo.tbdemo.entities.UnitStates;

public class Melee implements Skill {
    public boolean isActive;
    public String name;
    private final Unit unit;

    public Melee(Unit unit) {
        name = "Melee";
        this.unit = unit;
        isActive = true;
    }

    @Override
    public void execute() {
        unit.state = UnitStates.AIMING;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        this.isActive = isActive;
    }
}
