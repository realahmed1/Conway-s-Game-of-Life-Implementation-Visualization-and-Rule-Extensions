/*
 * File: Cell.java
 * Author: Ismaila Ahmed (CS231 Project 2)
 * Purpose: Implements a single cell for Life-like cellular automata (Conway by default).
 * Sources: Wikipedia: Conway’s Game of Life; course handout.
 * Date: 2025-09-30
 */

import java.util.ArrayList;

public class Cell {

    /** The alive/dead status of the Cell (true = alive, false = dead). */
    private boolean alive;

    /** Constructs a dead cell by default. */
    public Cell() {
        this.alive = false;
    }

    /**
     * Constructs a cell with the specified status.
     * @param status true if the cell is initially alive; false otherwise
     */
    public Cell(boolean status) {
        this.alive = status;
    }

    /** @return whether the cell is currently alive */
    public boolean getAlive() {
        return this.alive;
    }

    /**
     * Sets the current status of the cell.
     * @param status true to make alive; false to make dead
     */
    public void setAlive(boolean status) {
        this.alive = status;
    }

    /**
     * Updates the state of this Cell using the active Life rule (default S23/B3).
     * Uses the global rule engine in LifeRules to decide next state based on
     * current alive flag and the number of alive neighbors.
     * @param neighbors An ArrayList of neighbor Cells (does not include this cell)
     */
    public void updateState(ArrayList<Cell> neighbors) {
        int aliveCount = 0;
        for (Cell n : neighbors) {
            if (n.getAlive()) {
                aliveCount++;
            }
        }
        // Delegate rule logic to LifeRules (supports Sxx/Bxx like S23/B3, S23/B36)
        this.alive = LifeRules.nextState(this.alive, aliveCount);
    }

    /** @return "1" if this Cell is alive, otherwise "0". */
    public String toString() {
        return this.alive ? "1" : "0";
    }

    /** Simple smoke test (optional). */
    public static void main(String[] args) {
        Cell a = new Cell();
        Cell b = new Cell(true);
        System.out.println(a + " (expect 0), " + b + " (expect 1)");
    }
}
