package com.gabo.tbdemo.entities.actions;

import com.gabo.tbdemo.entities.Unit;

public class MoveAction extends BaseAction {

    public MoveAction(Unit unit) {
        super("Move", unit);
    }

    @Override
    public void execute() {
        if (!isEnabled()) {
            return;
        }
        if (!canExecuteAction()) {
            return;
        }
        unit.move();
    }
}
