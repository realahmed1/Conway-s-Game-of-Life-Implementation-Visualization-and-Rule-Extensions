/*
 * File: LifeSimulation.java
 * Author: Ismaila Ahmed (CS231 Project 2)
 * Purpose: Runs an animated Conway’s Game of Life simulation with optional CLI args,
 *          and provides a CSV sweep mode for the exploration section.
 *          Now supports Life-like rules via an optional rule arg (e.g., S23/B3, S23/B36).
 * Sources: Course starter code (LandscapeDisplay), Java docs for Thread.sleep.
 * Date: 2025-09-30
 */

public class LifeSimulation {

    // ===== CSV SWEEP HELPERS =====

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
     * Example:
     *   java LifeSimulation sweep 100 100 1000 5 0.00 1.00 0.05               > data/sweep_results.csv
     *   java LifeSimulation sweep 100 100 1000 5 0.00 1.00 0.05 S23/B36        > data/sweep_highlife.csv
     */
    private static void sweepChanceCSV(int rows, int cols, int steps, int trials,
                                       double chanceStart, double chanceEnd, double chanceStep,
                                       String rule)
                                       throws InterruptedException {
        if (chanceStep <= 0) throw new IllegalArgumentException("chanceStep must be > 0");

        // Apply rule (defaults inside LifeRules if null)
        if (rule != null && !rule.isEmpty()) {
            LifeRules.setRule(rule);
        }
        System.out.println("# rule=" + LifeRules.getRule());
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
        System.out.println("  java LifeSimulation [rows cols chance steps delayMs rule]");
        System.out.println("  Defaults: rows=100 cols=100 chance=0.25 steps=-1(forever) delayMs=250 rule=S23/B3");
        System.out.println();
        System.out.println("CSV sweep mode (prints to stdout):");
        System.out.println("  java LifeSimulation sweep rows cols steps trials chanceStart chanceEnd chanceStep [rule]");
        System.out.println("  Examples:");
        System.out.println("    java LifeSimulation sweep 100 100 1000 5 0.00 1.00 0.05              > data/sweep_results.csv");
        System.out.println("    java LifeSimulation sweep 100 100 1000 5 0.00 1.00 0.05 S23/B36      > data/sweep_highlife.csv");
    }

    // ===== ENTRY POINT =====

    public static void main(String[] args) throws InterruptedException {
        // Sweep mode:
        //   java LifeSimulation sweep rows cols steps trials chanceStart chanceEnd chanceStep [rule]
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
            String rule   = (args.length >= 9) ? args[8] : null;

            sweepChanceCSV(rows, cols, steps, trials, cStart, cEnd, cStep, rule);
            return;
        }

        // Animation/default mode: java LifeSimulation [rows cols chance steps delayMs rule]
        int rows = 100;
        int cols = 100;
        double chance = 0.25;
        int steps = -1;         // -1 = run forever
        int delayMs = 250;
        String rule = null;     // null -> default inside LifeRules

        try {
            if (args.length >= 1) rows = Integer.parseInt(args[0]);
            if (args.length >= 2) cols = Integer.parseInt(args[1]);
            if (args.length >= 3) chance = Double.parseDouble(args[2]);
            if (args.length >= 4) steps = Integer.parseInt(args[3]);
            if (args.length >= 5) delayMs = Integer.parseInt(args[4]);
            if (args.length >= 6) rule = args[5];
            if (args.length > 6) usage();
        } catch (Exception e) {
            usage();
            System.out.println("Error parsing arguments: " + e.getMessage());
            return;
        }

        // Apply rule if provided
        if (rule != null && !rule.isEmpty()) {
            LifeRules.setRule(rule);
            System.out.println("Using rule: " + LifeRules.getRule());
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
