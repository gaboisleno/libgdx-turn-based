package com.gabo.tbdemo.entities.actions;

public interface Action {

    public abstract void execute();

    public String getName();

    public boolean isEnabled();

    public void setEnabled(boolean enabled);

    public boolean canExecuteAction();

}