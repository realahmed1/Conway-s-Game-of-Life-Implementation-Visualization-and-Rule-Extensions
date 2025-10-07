/*
 * File: LifeRules.java
 * Author: Ismaila Ahmed (CS231 Project 2 - Extension)
 * Purpose: Parse/apply Life-like rules (e.g., S23/B3, S23/B36) for Conway-style automata.
 * Date: 2025-09-30
 */

import java.util.HashSet;

public final class LifeRules {

    private static HashSet<Integer> survive = new HashSet<>();
    private static HashSet<Integer> birth   = new HashSet<>();

    static {
        setRule("S23/B3"); // default = Conway
    }

    private LifeRules() {}

    /** Normalize and apply a rule string like "S23/B3" or "B36/S23". */
    public static void setRule(String rule) {
        if (rule == null) rule = "S23/B3";
        rule = rule.trim().toUpperCase().replaceAll("\\s+", "");

        HashSet<Integer> newS = new HashSet<>();
        HashSet<Integer> newB = new HashSet<>();

        String[] parts = rule.split("/");
        if (parts.length == 2) {
            for (String p : parts) {
                if (p.startsWith("S")) {
                    for (int i = 1; i < p.length(); i++) {
                        char ch = p.charAt(i);
                        if (Character.isDigit(ch)) newS.add(ch - '0');
                    }
                } else if (p.startsWith("B")) {
                    for (int i = 1; i < p.length(); i++) {
                        char ch = p.charAt(i);
                        if (Character.isDigit(ch)) newB.add(ch - '0');
                    }
                }
            }
        }

        // Fallback to Conway if parsing failed
        if (newS.isEmpty() && newB.isEmpty()) {
            newS.add(2); newS.add(3);
            newB.add(3);
        }
        survive = newS;
        birth   = newB;
    }

    /** Return canonical string, e.g., "S23/B3". */
    public static String getRule() {
        return "S" + digitsOf(survive) + "/B" + digitsOf(birth);
    }

    /** Next state under current rule given current alive flag and neighbor count. */
    public static boolean nextState(boolean currentlyAlive, int aliveNeighbors) {
        if (currentlyAlive) return survive.contains(aliveNeighbors);
        return birth.contains(aliveNeighbors);
    }

    private static String digitsOf(HashSet<Integer> set) {
        StringBuilder sb = new StringBuilder();
        for (int d = 0; d <= 8; d++) if (set.contains(d)) sb.append(d);
        return sb.toString();
    }
}
