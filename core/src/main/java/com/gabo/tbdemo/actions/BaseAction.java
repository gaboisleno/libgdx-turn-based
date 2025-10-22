package com.gabo.tbdemo.actions;

import com.gabo.tbdemo.entities.units.Unit;
import com.gabo.tbdemo.entities.units.UnitStates;
import com.gabo.tbdemo.stages.core.GameManager;

public abstract class BaseAction implements Action {
    private final String name;
    protected final Unit unit;
    protected boolean enabled = true;

    public BaseAction(String name, Unit unit) {
        this.name = name;
        this.unit = unit;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public boolean requiresTarget() {
        return false;
    }

    @Override
    public boolean onTargetSelected(Object target) {
        return true;
    }

    public void cancel() {
        GameManager.getInstance().clearPendingAction();
        unit.state = UnitStates.SELECTED;
    }
}
