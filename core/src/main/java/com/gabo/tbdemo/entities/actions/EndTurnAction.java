package com.gabo.tbdemo.entities.actions;

import com.gabo.tbdemo.entities.Unit;

public class EndTurnAction extends BaseAction {

    public EndTurnAction(Unit unit) {
        super("Wait", unit);
    }

    @Override
    public void execute() {
        if (!isEnabled()) {
            return;
        }
        if (!canExecuteAction()) {
            return;
        }
        unit.endTurn();
    }

}
