package com.gabo.tbdemo.entities.actions;

import com.gabo.tbdemo.entities.Unit;

public class PushAction extends BaseAction {

    public PushAction(String name, Unit unit) {
        super("Push", unit);
    }

    @Override
    public void execute() {
        if (!isEnabled()) {
            return;
        }
        if (!canExecuteAction()) {
            return;
        }
    }

}
