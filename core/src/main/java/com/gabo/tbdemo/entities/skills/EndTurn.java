package com.gabo.tbdemo.entities.skills;

import com.gabo.tbdemo.entities.Unit;

public class EndTurn implements Skill {

    public String name;
    private final Unit unit;

    public EndTurn(Unit unit) {
        name = "End turn";
        this.unit = unit;
    }

    @Override
    public void execute() {
        unit.endTurn();
    }

    @Override
    public String getName() {
        return name;
    }

}
