/*
 * File: Cell.java
 * Author: Ismaila Ahmed (CS231 Project 2)
 * Purpose: Implements a single cell for Conway's Game of Life.
 * Sources: Wikipedia: Conway’s Game of Life; course handout; classmates/TAs if any (list).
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

    /**
     * @return whether the cell is currently alive
     */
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
     * Updates the state of this Cell using Conway's rules and the provided neighbors.
     * Alive cell survives iff it has 2 or 3 alive neighbors; otherwise it dies.
     * Dead cell becomes alive iff it has exactly 3 alive neighbors; otherwise stays dead.
     * @param neighbors An ArrayList of neighbor Cells (does not include this cell)
     */
    public void updateState(ArrayList<Cell> neighbors) {
        int aliveCount = 0;
        for (Cell n : neighbors) {
            if (n.getAlive()) {
                aliveCount++;
            }
        }

        if (this.alive) {
            // Survive on 2 or 3; else die
            this.alive = (aliveCount == 2 || aliveCount == 3);
        } else {
            // Birth on exactly 3
            this.alive = (aliveCount == 3);
        }
    }

    /**
     * Returns a String representation of this Cell.
     * @return "1" if this Cell is alive, otherwise "0".
     */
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


