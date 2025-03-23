package com.gabo.tbdemo.entities.skills;

import com.gabo.tbdemo.entities.Unit;

public class EndTurn implements Skill {
    public boolean isActive;
    public String name;
    private final Unit unit;

    public EndTurn(Unit unit) {
        name = "End turn";
        this.unit = unit;
        isActive = true;
    }

    @Override
    public void execute() {
        unit.endTurn();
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
