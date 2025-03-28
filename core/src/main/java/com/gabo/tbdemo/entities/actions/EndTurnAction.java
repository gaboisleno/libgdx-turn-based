package com.gabo.tbdemo.entities.actions;

import com.gabo.tbdemo.entities.Unit;

public class EndTurnAction extends BaseAction {

    public EndTurnAction(Unit unit) {
        super("End", unit);
    }

    @Override
    public void execute() {
        unit.endTurn();
    }

}
