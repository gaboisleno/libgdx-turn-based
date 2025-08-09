package com.gabo.tbdemo.entities.actions;

public interface Action {
    public String getName();

    public boolean isEnabled();

    public void setEnabled(boolean enabled);

    boolean requiresTarget();

    boolean start();

    boolean onTargetSelected(Object target);
}