package com.gabo.tbdemo.entities.actions;

import com.gabo.tbdemo.entities.Unit;
import com.gabo.tbdemo.entities.UnitStates;

public abstract class BaseAction implements Action {
    private final String name;
    protected final Unit unit;
    protected boolean enabled = true;

    public BaseAction(String name, Unit unit) {
        this.name = name;
        this.unit = unit;
    }

    public String getName() {
        return name;
    }

    @Override
    public abstract void execute();

    @Override
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public boolean canExecuteAction() {
        return unit.state == UnitStates.IDLE || unit.state == UnitStates.SELECTED || unit.state == UnitStates.AIMING;
    }
}
