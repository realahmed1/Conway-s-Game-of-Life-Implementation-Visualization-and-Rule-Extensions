
/*
    Lab: Working with 2D Arrays
    Name: Ismaila Ahmed
    Date: 25/09/2025
    Course: CS 231

    Purpose: Practice with 2-D arrays:
      - Create a rectangular 2D array and a jagged 2D array
      - Fill both with random integers and print them
      - Demonstrate '==' vs value-equality with gridEquals
      - Use command-line args to control behavior (rows, cols, optional min/max)
      - (Optional) Transpose the rectangular grid and print it
*/

import java.util.Random;

public class Grid {

    /* ---------- Printing & helpers ---------- */

    /** Pretty-print any 2D int array (rectangular or jagged). */
    public static void printGrid(String label, int[][] g) {
        System.out.println(label);
        for (int r = 0; r < g.length; r++) {
            System.out.print("Row " + r + ": ");
            for (int c = 0; c < g[r].length; c++) {
                System.out.print(g[r][c] + (c < g[r].length - 1 ? " " : ""));
            }
            System.out.println();
        }
        System.out.println();
    }

    /** Fill any 2D array (rectangular or jagged) with random ints in [min..max]. */
    public static void fillRandom(int[][] g, Random rand, int min, int max) {
        if (min > max) { int t = min; min = max; max = t; }     // swap if needed
        for (int r = 0; r < g.length; r++) {
            for (int c = 0; c < g[r].length; c++) {
                g[r][c] = min + rand.nextInt(max - min + 1);    // inclusive
            }
        }
    }

    /** Value-equality for 2D arrays: same shape AND same values at each (r,c). */
    public static boolean gridEquals(int[][] a, int[][] b) {
        if (a == b) return true;                // same reference (or both null)
        if (a == null || b == null) return false;
        if (a.length != b.length) return false;
        for (int r = 0; r < a.length; r++) {
            if (a[r].length != b[r].length) return false;
            for (int c = 0; c < a[r].length; c++) {
                if (a[r][c] != b[r][c]) return false;
            }
        }
        return true;
    }

    /** Transpose a rectangular matrix (rows x cols -> cols x rows). */
    public static int[][] transpose(int[][] arr) {
        int rows = arr.length;
        int cols = arr[0].length; // assume rectangular
        int[][] t = new int[cols][rows];
        for (int r = 0; r < rows; r++) {
            if (arr[r].length != cols) {
                throw new IllegalArgumentException("transpose expects rectangular array");
            }
            for (int c = 0; c < cols; c++) {
                t[c][r] = arr[r][c];
            }
        }
        return t;
    }

    /** Print a usage message. */
    private static void usage() {
        System.out.println("Usage: java Grid <rows> <cols> [min] [max]");
        System.out.println("  rows, cols : size of the rectangular grid (required)");
        System.out.println("  min, max   : range for random integers (optional; default 0 9)");
        System.out.println("Examples:");
        System.out.println("  java Grid 3 5");
        System.out.println("  java Grid 4 6 10 99");
        System.out.println();
    }

    /*  main: do the lab tasks  */

    public static void main(String[] args) {

        // 1) Usage statement unless at least two args provided
        if (args.length < 2) {
            usage();
            return;
        }

        // Echo args so grader can see what was parsed
        System.out.print("Args:");
        for (String s : args) System.out.print(" [" + s + "]");
        System.out.println("\n");

        // Parse args: rows, cols, optional min/max for random range
        int rows = Integer.parseInt(args[0]);
        int cols = Integer.parseInt(args[1]);
        int min = 0, max = 9;                  // defaults if not provided
        if (args.length >= 4) {
            min = Integer.parseInt(args[2]);
            max = Integer.parseInt(args[3]);
        }
        Random rand = new Random();

        // 2) Rectangular grid: define -> allocate -> fill -> print
        int[][] grid;                 // defines, not instantiated
        grid = new int[rows][cols];   // allocate
        fillRandom(grid, rand, min, max);
        System.out.println("Printing array reference (not contents): " + grid); // shows [[I@...
        printGrid("Rectangular grid (" + rows + "x" + cols + "), range [" + min + "," + max + "]", grid);

        // Optional practice: transpose the rectangular grid and print it
        int[][] transposed = transpose(grid);
        printGrid("Transposed rectangular grid (" + cols + "x" + rows + ")", transposed);

        // 3) Jagged (non-rectangular) grid: allocate rows separately
        int[][] grid2 = new int[3][];
        // Demonstrate why accessing before row allocation is bad (commented to avoid crash):
        // System.out.println(grid2[0][0]); // would throw NullPointerException here
        for (int i = 0; i < 3; i++) {
            grid2[i] = new int[i + 1];  // row 0:1 col, row 1:2 cols, row 2:3 cols
        }
        fillRandom(grid2, rand, min, max);
        printGrid("Jagged grid (row i has i+1 columns), range [" + min + "," + max + "]", grid2);

        // 4) == vs value-equality with gridEquals
        int[][] arr1 = new int[2][2];
        int[][] arr2 = new int[2][2];
        int[][] arr3;
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                arr1[i][j] = i + j;
                arr2[i][j] = i + j;
            }
        }
        arr3 = arr1;  // same reference

        System.out.println("== comparisons:");
        System.out.println("  (arr1 == arr2) = " + (arr1 == arr2)); // false (different objects)
        System.out.println("  (arr1 == arr3) = " + (arr1 == arr3)); // true (same reference)
        System.out.println();

        System.out.println("gridEquals comparisons:");
        System.out.println("  gridEquals(arr1, arr2) = " + gridEquals(arr1, arr2)); // true (same values)
        System.out.println("  gridEquals(arr1, arr3) = " + gridEquals(arr1, arr3)); // true (same object)
        System.out.println("  gridEquals(arr1, grid) = " + gridEquals(arr1, grid)); // likely false (shape/values differ)
    }
}





//uncomment when needed

// import java.util.Random;

// public class Grid {

//     // Pretty-printer for any 2D int array
//     public static void printGrid(int[][] g) {
//         for (int r = 0; r < g.length; r++) {
//             for (int c = 0; c < g[r].length; c++) {
//                 System.out.print(g[r][c] + " ");
//             }
//             System.out.println();
//         }
//     }

//     // Fill any 2D array (rectangular or jagged) with random ints in [0..9]
//     public static void fillRandom(int[][] g, Random rand) {
//         for (int r = 0; r < g.length; r++) {
//             for (int c = 0; c < g[r].length; c++) {
//                 g[r][c] = rand.nextInt(10); // simple range 0..9 for now
//             }
//         }
//     }

//     public static void main(String[] args) {

//         // Creating a 2-D Array (rectangular) 
//         int[][] grid;            // defines, not instantiated
//         grid = new int[3][5];    // 3 rows, 5 cols

//         // If you try to print the array reference directly:
//         System.out.println("Printing grid reference (not contents): " + grid);
//         // Example output looks like: [[I@6d06d69c

//         // If you print a single cell (AFTER we fill it), you'll see an int value:
//         // System.out.println(grid[0][0]); // will be 0 before filling since default for int is 0

//         // Fill every location with a random int, then print as a grid
//         Random rand = new Random();
//         fillRandom(grid, rand);

//         System.out.println("\nRectangular grid (3x5):");
//         printGrid(grid);

//         //Alternative 2-D Array (jagged / non-rectangular)
//         int[][] grid2 = new int[3][];
//         // If you try to access grid2[0][0] BEFORE assigning rows below, you'd get NullPointerException:
//         // System.out.println(grid2[0][0]); // <-- DON'T do this yet (grid2[0] is null)

//         // Give rows different lengths: row0=1 col, row1=2 cols, row2=3 cols
//         for (int i = 0; i < 3; i++) {
//             grid2[i] = new int[i + 1];
//         }

//         // Now it's safe to fill and print
//         fillRandom(grid2, rand);

//         System.out.println("\nNon-rectangular grid (jagged):");
//         printGrid(grid2);

//         // Reminder notes matching the lab text:
//         // - Printing the array variable prints a type@hash, not the contents.
//         // - Printing grid[0][0] prints the integer in that cell (after allocation/fill).
//         // - For jagged arrays, accessing grid2[row][col] before creating grid2[row] throws NPE.
//     }
// }
