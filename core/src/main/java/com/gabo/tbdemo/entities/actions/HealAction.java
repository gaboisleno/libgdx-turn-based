package com.gabo.tbdemo.entities.actions;

import com.gabo.tbdemo.entities.Unit;

public class HealAction extends BaseAction {

    public HealAction(String name, Unit unit) {
        super("Heal", unit);
    }

    @Override
    public void execute() {

    }

}
