package com.gabo.tbdemo.stages.core;

import java.util.HashMap;
import java.util.Map;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;

public class CellManager {
    private Map<Vector2, Actor> occupiedCells;

    public CellManager() {
        this.occupiedCells = new HashMap<>();
        this.clear();
    }

    public void occupyCell(Vector2 cell, Actor element) {
        occupiedCells.put(cell, element);
    }

    public void unoccupyCell(Vector2 cell) {
        occupiedCells.remove(cell);
    }

    public boolean isCellOccupied(Vector2 cell) {
        return occupiedCells.containsKey(cell);
    }

    public Actor getElementAtCell(Vector2 cell) {
        return occupiedCells.get(cell);
    }

    public void clear() {
        this.occupiedCells.clear();
    }
}
