package com.gabo.tbdemo.entities.units;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.math.Vector2;

/**
 * AttackRange is a utility class designed to define and generate various
 * attack range patterns within a grid-based system.
 * 
 * 19 July 2025
 */
public class AttackRange {
    private List<Vector2> cells; // optional convert to "boolean grid" for performance boolean[][]

    /*
     * Attack Melee:
     * one cell in front, one cell behind, one cell to the left and one cell to
     * right
     */
    public void meleeAttackRange() {
        this.cells = new ArrayList<Vector2>();
        this.cells.add(new Vector2(0, 1));
        this.cells.add(new Vector2(0, -1));
        this.cells.add(new Vector2(1, 0));
        this.cells.add(new Vector2(-1, 0));
    }

    /*
     * Attack Range:
     * two cells in front, two cells behind, two cells to the left and two cells to
     * the right
     */
    public void crossAttackRange() {
        this.cells = new ArrayList<Vector2>();
        this.cells.add(new Vector2(0, 1));
        this.cells.add(new Vector2(0, 2));
        this.cells.add(new Vector2(0, -1));
        this.cells.add(new Vector2(0, -2));
        this.cells.add(new Vector2(1, 0));
        this.cells.add(new Vector2(2, 0));
        this.cells.add(new Vector2(-1, 0));
        this.cells.add(new Vector2(-2, 0));
    }

    /*
     * Attack Range:
     * circle attack range based on radius, radius is the number of cells
     */
    public void circleAttackRange(int radius) {
        this.cells = new ArrayList<Vector2>();
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                if (x == 0 && y == 0) {
                    continue;
                }
                if (Math.abs(x) + Math.abs(y) <= radius) {
                    cells.add(new Vector2(x, y));
                }
            }
        }
    }

    /*
     * Attack Range:
     * diagonal attack range like an X
     */
    public void diagonalAttackRange() {
        this.cells = new ArrayList<Vector2>();
        // Diagonal top-right
        this.cells.add(new Vector2(1, 1));
        this.cells.add(new Vector2(2, 2));

        // Diagonal down-right
        this.cells.add(new Vector2(1, -1));
        this.cells.add(new Vector2(2, -2));

        // Diagonal down-left
        this.cells.add(new Vector2(-1, -1));
        this.cells.add(new Vector2(-2, -2));

        // Diagonal top-left
        this.cells.add(new Vector2(-1, 1));
        this.cells.add(new Vector2(-2, 2));
    }

    public List<Vector2> getCells() {
        return this.cells;
    }
}
