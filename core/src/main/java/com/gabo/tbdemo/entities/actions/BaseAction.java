package com.gabo.tbdemo.entities.actions;

import com.gabo.tbdemo.entities.Unit;

public class BaseAction implements Action {
    private final String name;
    protected final Unit unit;

    public BaseAction(String name, Unit unit) {
        this.name = name;
        this.unit = unit;
    }

    public String getName() {
        return name;
    }

    @Override
    public void execute() {
        // Implement on class
    }
}
