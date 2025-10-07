/*
 * File: LifeSimulation.java
 * Author: Ismaila Ahmed (CS231 Project 2)
 * Purpose: Runs an animated Conway’s Game of Life simulation with optional CLI args,
 *          and provides a CSV sweep mode for the exploration section.
 * Sources: Course starter code (LandscapeDisplay), Java docs for Thread.sleep.
 * Date: 2025-09-30
 */

public class LifeSimulation {

    // CSV SWEEP HELPERS 

    /** Counts alive cells in the current landscape. */
    private static int countAlive(Landscape scape) {
        int alive = 0;
        for (int r = 0; r < scape.getRows(); r++) {
            for (int c = 0; c < scape.getCols(); c++) {
                if (scape.getCell(r, c).getAlive()) alive++;
            }
        }
        return alive;
    }

    /**
     * Sweep initial chance values and print CSV: chance,trial,alive_after_<steps>
     * Example call:
     *   java LifeSimulation sweep 100 100 1000 5 0.00 1.00 0.05 > data/sweep_results.csv
     */
    private static void sweepChanceCSV(int rows, int cols, int steps, int trials,
                                       double chanceStart, double chanceEnd, double chanceStep)
                                       throws InterruptedException {
        if (chanceStep <= 0) throw new IllegalArgumentException("chanceStep must be > 0");
        System.out.println("chance,trial,alive_after_" + steps);
        for (double chance = chanceStart; chance <= chanceEnd + 1e-9; chance += chanceStep) {
            for (int t = 1; t <= trials; t++) {
                Landscape scape = new Landscape(rows, cols, chance);
                for (int i = 0; i < steps; i++) {
                    scape.advance();
                }
                int alive = countAlive(scape);
                System.out.println(String.format("%.3f,%d,%d", chance, t, alive));
            }
        }
    }

    /** Usage text for both modes. */
    private static void usage() {
        System.out.println("Animation mode (default):");
        System.out.println("  java LifeSimulation [rows cols chance steps delayMs]");
        System.out.println("  Defaults: rows=100 cols=100 chance=0.25 steps=-1(forever) delayMs=250");
        System.out.println();
        System.out.println("CSV sweep mode (prints to stdout):");
        System.out.println("  java LifeSimulation sweep rows cols steps trials chanceStart chanceEnd chanceStep");
        System.out.println("  Example: java LifeSimulation sweep 100 100 1000 5 0.00 1.00 0.05 > data/sweep_results.csv");
    }

    //  ENTRY POINT

    public static void main(String[] args) throws InterruptedException {
        // Sweep mode:
        //   java LifeSimulation sweep rows cols steps trials chanceStart chanceEnd chanceStep
        if (args.length > 0 && args[0].equalsIgnoreCase("sweep")) {
            if (args.length < 8) {
                usage();
                return;
            }
            int rows      = Integer.parseInt(args[1]);
            int cols      = Integer.parseInt(args[2]);
            int steps     = Integer.parseInt(args[3]);   // e.g., 1000
            int trials    = Integer.parseInt(args[4]);   // e.g., 5
            double cStart = Double.parseDouble(args[5]); // e.g., 0.00
            double cEnd   = Double.parseDouble(args[6]); // e.g., 1.00
            double cStep  = Double.parseDouble(args[7]); // e.g., 0.05

            sweepChanceCSV(rows, cols, steps, trials, cStart, cEnd, cStep);
            return;
        }

        // Animation/default mode: java LifeSimulation [rows cols chance steps delayMs]
        int rows = 100;
        int cols = 100;
        double chance = 0.25;
        int steps = -1;         // -1 = run forever
        int delayMs = 250;

        try {
            if (args.length >= 1) rows = Integer.parseInt(args[0]);
            if (args.length >= 2) cols = Integer.parseInt(args[1]);
            if (args.length >= 3) chance = Double.parseDouble(args[2]);
            if (args.length >= 4) steps = Integer.parseInt(args[3]);
            if (args.length >= 5) delayMs = Integer.parseInt(args[4]);
            if (args.length > 5) usage();
        } catch (Exception e) {
            usage();
            System.out.println("Error parsing arguments: " + e.getMessage());
            return;
        }

        Landscape scape = new Landscape(rows, cols, chance);
        LandscapeDisplay display = new LandscapeDisplay(scape, /*scale=*/6);

        // Optional: Save required Picture 1 (initial) if running with steps=1.
        // display.saveImage("figures/initial.png");

        int t = 0;
        while (steps < 0 || t < steps) {
            Thread.sleep(delayMs);
            scape.advance();
            display.repaint();
            t++;

            // Optional: Save required Picture 2 (after one update).
            // if (t == 1) display.saveImage("figures/after_one_update.png");
        }
    }
}
































// public class LifeSimulation {

//     private static void usage() {
//         System.out.println("Usage: java LifeSimulation [rows cols chance steps delayMs]");
//         System.out.println("Defaults: rows=100 cols=100 chance=0.25 steps=-1(forever) delayMs=250");
//     }

//     public static void main(String[] args) throws InterruptedException {
//         int rows = 100;
//         int cols = 100;
//         double chance = 0.25;
//         int steps = -1;         // -1 = run forever
//         int delayMs = 250;

//         try {
//             if (args.length >= 1) rows = Integer.parseInt(args[0]);
//             if (args.length >= 2) cols = Integer.parseInt(args[1]);
//             if (args.length >= 3) chance = Double.parseDouble(args[2]);
//             if (args.length >= 4) steps = Integer.parseInt(args[3]);
//             if (args.length >= 5) delayMs = Integer.parseInt(args[4]);
//             if (args.length > 5) usage();
//         } catch (Exception e) {
//             usage();
//             System.out.println("Error parsing arguments: " + e.getMessage());
//             return;
//         }

//         Landscape scape = new Landscape(rows, cols, chance);
//         LandscapeDisplay display = new LandscapeDisplay(scape, /*scale=*/6);

//         // Save required Picture 1 (initial)
//         // display.saveImage("figures/initial.png");

//         int t = 0;
//         while (steps < 0 || t < steps) {
//             Thread.sleep(delayMs);
//             scape.advance();
//             display.repaint();
//             t++;

//             // Example hook: save image after first update for Picture 2
//             // if (t == 1) display.saveImage("figures/after_one_update.png");
//         }
//     }
// }

