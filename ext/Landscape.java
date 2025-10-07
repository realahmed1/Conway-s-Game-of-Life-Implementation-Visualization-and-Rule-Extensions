/*
 * File: Landscape.java
 * Author: Ismaila Ahmed (CS231 Project 2)
 * Purpose: 2D grid of Cells with Conway update and neighbor queries; includes draw().
 * Sources: Wikipedia: Conway’s Game of Life; course handout; classmates/TAs if any (list).
 * Date: 2025-09-30
 */

import java.awt.Color;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.Random;

public class Landscape {

    /** The underlying grid of Cells. */
    private Cell[][] landscape;

    /** Initialization mode so reset() can recreate appropriately. */
    private enum InitMode { ALL_DEAD, CHANCE, GRID }
    private InitMode initMode = InitMode.ALL_DEAD;

    /** The original probability each individual Cell is alive (for CHANCE mode). */
    private double initialChance = 0.0;

    /** Optional stored grid for GRID mode (copied on reset). */
    private boolean[][] initialGrid = null;

    /** RNG for chance-based initialization. */
    private final Random rng = new Random();

    /**
     * Constructs a Landscape of the specified number of rows and columns.
     * All Cells are initially dead.
     * @param rows number of rows
     * @param columns number of columns
     */
    public Landscape(int rows, int columns) {
        this.landscape = new Cell[rows][columns];
        this.initMode = InitMode.ALL_DEAD;
        reset();
    }

    /**
     * Constructs a Landscape of the specified number of rows and columns.
     * Each Cell is initially alive with independent probability 'chance'.
     * @param rows number of rows
     * @param columns number of columns
     * @param chance probability (0..1) that each cell starts alive
     */
    public Landscape(int rows, int columns, double chance) {
        this.landscape = new Cell[rows][columns];
        this.initMode = InitMode.CHANCE;
        this.initialChance = chance;
        reset();
    }

    /**
     * Constructs a Landscape from a boolean grid, copying alive states.
     * @param grid boolean[][] where true=alive, false=dead
     */
    public Landscape(boolean[][] grid) {
        int rows = grid.length;
        int cols = (rows == 0) ? 0 : grid[0].length;
        this.landscape = new Cell[rows][cols];
        this.initMode = InitMode.GRID;
        // Deep copy initial grid for reset()
        this.initialGrid = new boolean[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                this.initialGrid[r][c] = grid[r][c];
            }
        }
        reset();
    }

    /**
     * Recreates the Landscape according to the original construction mode.
     */
    public void reset() {
        int rows = getRows();
        int cols = (rows == 0) ? 0 : landscape[0].length;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                boolean alive = false;
                if (initMode == InitMode.CHANCE) {
                    alive = (rng.nextDouble() < initialChance);
                } else if (initMode == InitMode.GRID) {
                    alive = initialGrid[r][c];
                } // ALL_DEAD leaves alive=false
                landscape[r][c] = new Cell(alive);
            }
        }
    }

    /** @return number of rows in the Landscape. */
    public int getRows() {
        return landscape.length;
    }

    /** @return number of columns in the Landscape. */
    public int getCols() {
        return (landscape.length == 0) ? 0 : landscape[0].length;
    }

    /**
     * Returns the Cell at (row, col).
     * @param row row index
     * @param col column index
     * @return Cell reference at given coordinates
     */
    public Cell getCell(int row, int col) {
        return landscape[row][col];
    }

    /**
     * Returns a String representation of the Landscape: rows separated by '\n',
     * each cell as "1" or "0" via Cell.toString().
     */
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < getRows(); r++) {
            for (int c = 0; c < getCols(); c++) {
                sb.append(landscape[r][c].toString());
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    /**
     * Returns an ArrayList of neighboring Cells around (row, col), excluding the cell itself.
     * No wrap-around; neighbors are those within grid bounds.
     */
    public ArrayList<Cell> getNeighbors(int row, int col) {
        ArrayList<Cell> neighbors = new ArrayList<Cell>(8);
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue; // skip self
                int rr = row + dr;
                int cc = col + dc;
                if (0 <= rr && rr < getRows() && 0 <= cc && cc < getCols()) {
                    neighbors.add(landscape[rr][cc]);
                }
            }
        }
        return neighbors;
    }

    /**
     * Advances the Landscape by one generation using simultaneous update.
     * Creates a temp grid, copies current states into temp Cells,
     * calls updateState on temp using neighbors from the ORIGINAL grid,
     * then replaces the original grid with the updated temp grid.
     */
    public void advance() {
        int rows = getRows();
        int cols = getCols();

        // Build temp grid with copied states
        Cell[][] next = new Cell[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                next[r][c] = new Cell(landscape[r][c].getAlive());
            }
        }

        // Update temp cells using neighbors from ORIGINAL grid
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                ArrayList<Cell> nbrs = getNeighbors(r, c); // from original
                next[r][c].updateState(nbrs);
            }
        }

        // Swap in the updated grid
        this.landscape = next;
    }

    /**
     * Draws the grid as ovals; alive=black, dead=gray.
     * Coordinates follow (x=row, y=col) consistent with provided display code.
     */
    public void draw(Graphics g, int scale) {
        for (int x = 0; x < getRows(); x++) {
            for (int y = 0; y < getCols(); y++) {
                g.setColor(getCell(x, y).getAlive() ? Color.BLACK : Color.gray);
                g.fillOval(x * scale, y * scale, scale, scale);
            }
        }
    }

    // ===== Extension helpers =====

    /** Counts the number of alive cells in the grid. */
    public int countAlive() {
        int alive = 0;
        for (int r = 0; r < getRows(); r++) {
            for (int c = 0; c < getCols(); c++) {
                if (getCell(r, c).getAlive()) alive++;
            }
        }
        return alive;
    }

    /**
     * Randomizes the grid in-place with the given alive probability.
     * Does not change init mode; purely re-seeds current cells.
     * @param chance probability (0..1) each cell becomes alive
     */
    public void randomize(double chance) {
        for (int r = 0; r < getRows(); r++) {
            for (int c = 0; c < getCols(); c++) {
                getCell(r, c).setAlive(Math.random() < chance);
            }
        }
    }

    /** Simple smoke test (optional). */
    public static void main(String[] args) {
        Landscape l = new Landscape(3, 3, 1.0);
        System.out.println(l);
        l.advance();
        System.out.println(l);
    }
}
