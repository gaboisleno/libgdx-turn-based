package com.gabo.tbdemo.entities.actions;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.Pixmap;
import com.gabo.tbdemo.entities.Unit;
import com.gabo.tbdemo.entities.UnitStates;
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
        setNormalPointer();
    }

    public void setHealPointer() {
        Pixmap pixmap = new Pixmap(Gdx.files.internal("ui/heal_pointer.png"));
        Cursor cursor = Gdx.graphics.newCursor(pixmap, 0, 0);
        Gdx.graphics.setCursor(cursor);
    }

    public void setNormalPointer() {
        Pixmap pixmap = new Pixmap(Gdx.files.internal("ui/pointer.png"));
        Cursor cursor = Gdx.graphics.newCursor(pixmap, 0, 0);
        Gdx.graphics.setCursor(cursor);
    }
}
