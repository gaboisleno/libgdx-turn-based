package com.gabo.tbdemo.entities.skills;

public interface Skill {
    public boolean isActive();

    public String getName();

    public void execute();

    public void setActive(boolean isActive);
}
