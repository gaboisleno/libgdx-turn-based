package com.gabo.tbdemo.entities.actions;

import com.gabo.tbdemo.entities.Unit;

public class AimAction extends BaseAction {

    public AimAction(Unit unit) {
        super("Attack", unit);
    }

    @Override
    public void execute() {
        if (!isEnabled()) {
            return;
        }
        if (!canExecuteAction()) {
            return;
        }
        unit.aim();
    }
}
