/*
 * File: LifeSimulationGUI.java
 * Author: Ismaila Ahmed (CS231 Project 2 - Extension)
 * Purpose: GUI with Start/Pause/Step/Reset/Randomize, adjustable delay & density, and rule field.
 * Date: 2025-09-30
 */

import java.awt.*;
import javax.swing.*;

public class LifeSimulationGUI {

    private final Landscape scape;
    private final LandscapeDisplay display;
    private final Timer timer;

    private final JButton startBtn  = new JButton("Start");
    private final JButton pauseBtn  = new JButton("Pause");
    private final JButton stepBtn   = new JButton("Step");
    private final JButton resetBtn  = new JButton("Reset");
    private final JButton randBtn   = new JButton("Randomize");

    private final JSlider delayMs   = new JSlider(10, 1000, 250); // animation speed
    private final JSlider density   = new JSlider(0, 100, 25);    // randomize %
    private final JTextField ruleFld= new JTextField(LifeRules.getRule(), 10);
    private final JLabel aliveLbl   = new JLabel("Alive: 0");

    public LifeSimulationGUI(int rows, int cols, double chance, int scale) {
        this.scape = new Landscape(rows, cols, chance);
        this.display = new LandscapeDisplay(scape, scale);

        // Build control bar at bottom of the same window used by LandscapeDisplay
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.add(startBtn);
        bar.add(pauseBtn);
        bar.add(stepBtn);
        bar.add(resetBtn);

        bar.add(new JLabel("  Delay(ms):"));
        delayMs.setPreferredSize(new Dimension(120, delayMs.getPreferredSize().height));
        bar.add(delayMs);

        bar.add(new JLabel("  Density(%):"));
        density.setPreferredSize(new Dimension(120, density.getPreferredSize().height));
        bar.add(density);

        bar.add(randBtn);

        bar.add(new JLabel("  Rule:"));
        ruleFld.setColumns(8);
        bar.add(ruleFld);

        bar.add(new JLabel("  "));
        bar.add(aliveLbl);

        // Attach the control bar to the window created by LandscapeDisplay
        display.win.add(bar, BorderLayout.SOUTH);
        display.win.pack();

        // Timer drives the simulation when running
        this.timer = new Timer(delayMs.getValue(), e -> {
            scape.advance();
            aliveLbl.setText("Alive: " + scape.countAlive());
            display.repaint();
        });

        wireActions();
        aliveLbl.setText("Alive: " + scape.countAlive());
        display.repaint();
    }

    private void wireActions() {
        startBtn.addActionListener(e -> {
            timer.setDelay(delayMs.getValue());
            timer.start();
        });

        pauseBtn.addActionListener(e -> timer.stop());

        stepBtn.addActionListener(e -> {
            timer.stop();
            scape.advance();
            aliveLbl.setText("Alive: " + scape.countAlive());
            display.repaint();
        });

        resetBtn.addActionListener(e -> {
            timer.stop();
            scape.reset();
            aliveLbl.setText("Alive: " + scape.countAlive());
            display.repaint();
        });

        randBtn.addActionListener(e -> {
            timer.stop();
            double p = density.getValue() / 100.0;
            scape.randomize(p);
            aliveLbl.setText("Alive: " + scape.countAlive());
            display.repaint();
        });

        // Update timer delay live when slider moves
        delayMs.addChangeListener(e -> {
            if (timer.isRunning()) timer.setDelay(delayMs.getValue());
        });

        // Apply new rule when user presses Enter in the rule field
        ruleFld.addActionListener(e -> {
            String txt = ruleFld.getText().trim();
            if (!txt.isEmpty()) {
                LifeRules.setRule(txt);
                // Normalize the field to the canonical form (e.g., S23/B36)
                ruleFld.setText(LifeRules.getRule());
            }
        });
    }

    public static void main(String[] args) {
        int rows = 100, cols = 100, scale = 6;
        double chance = 0.25;

        try {
            if (args.length >= 1) rows = Integer.parseInt(args[0]);
            if (args.length >= 2) cols = Integer.parseInt(args[1]);
            if (args.length >= 3) chance = Double.parseDouble(args[2]);
            if (args.length >= 4) scale = Integer.parseInt(args[3]);
        } catch (Exception ignored) {}

        // Make final copies so they’re effectively final for the lambda
        final int fRows = rows;
        final int fCols = cols;
        final double fChance = chance;
        final int fScale = scale;

        SwingUtilities.invokeLater(() -> new LifeSimulationGUI(fRows, fCols, fChance, fScale));
    }
}
