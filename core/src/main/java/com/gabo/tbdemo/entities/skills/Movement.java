package com.gabo.tbdemo.entities.skills;

import com.gabo.tbdemo.entities.Unit;
import com.gabo.tbdemo.entities.UnitStates;

public class Movement implements Skill {
    public boolean isActive;
    public String name;
    private final Unit unit;

    public Movement(Unit unit) {
        name = "Movement";
        this.unit = unit;
        isActive = true;
    }

    @Override
    public void execute() {
        unit.state = UnitStates.IDLE;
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
