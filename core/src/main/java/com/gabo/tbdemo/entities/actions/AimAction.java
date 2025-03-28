package com.gabo.tbdemo.entities.actions;

import com.gabo.tbdemo.entities.Unit;

public class AimAction extends BaseAction {

    public AimAction(Unit unit) {
        super("Aim", unit);
    }

    @Override
    public void execute() {
        unit.aim();
    }
}
