package com.gabo.tbdemo.actions;

import com.gabo.tbdemo.entities.units.Unit;

public class EndTurnAction extends BaseAction {

    public EndTurnAction(Unit unit) {
        super("End Turn", unit);
    }

    @Override
    public boolean requiresTarget() {
        return false;
    }

    @Override
    public boolean start() {
        if (!isEnabled()) {
            return false;
        }
        unit.endTurn();
        return true;
    }
}
