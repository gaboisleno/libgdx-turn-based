package com.gabo.tbdemo.entities.units;

public enum UnitStates {
    IDLE, // Default state
    SELECTED, // Show the posible cells to move
    AIMING, // Show the posible cells to attack
    MOVING, // Is actually moving
    ATTACKING, // Is actually attacking
    DISABLED // End turn or attack is done
}