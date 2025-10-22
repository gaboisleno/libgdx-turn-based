package com.gabo.tbdemo.stages.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.gabo.tbdemo.entities.objects.Wall;
import com.gabo.tbdemo.entities.units.Unit;

public class CellManager {
    private Map<Vector2, List<Actor>> occupiedCells;

    public CellManager() {
        this.occupiedCells = new HashMap<>();
        this.clear();
    }

    public void occupyCell(Vector2 cell, Actor element) {
        occupiedCells.computeIfAbsent(cell, nullk -> new ArrayList<>()).add(element);
    }

    public void unoccupyCell(Vector2 cell, Actor element) {
        List<Actor> list = occupiedCells.get(cell);
        if (list != null) {
            list.remove(element);
            if (list.isEmpty()) {
                occupiedCells.remove(cell);
            }
        }
    }

    public boolean isCellOccupied(Vector2 cell) {
        List<Actor> list = occupiedCells.get(cell);
        if (list == null || list.isEmpty())
            return false;

        for (Actor actor : list) {
            if (actor instanceof Wall || actor instanceof Unit) {
                return true;
            }
        }
        return false;
    }

    public List<Actor> getElementAtCell(Vector2 cell) {
        return occupiedCells.get(cell);
    }

    public void clear() {
        this.occupiedCells.clear();
    }
}
