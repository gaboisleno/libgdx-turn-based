package com.gabo.tbdemo.entities.actions;

import com.gabo.tbdemo.entities.Unit;

public class MoveAction extends BaseAction {

    public MoveAction(Unit unit) {
        super("Move", unit);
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
        unit.move();
        return true;
    }
}
