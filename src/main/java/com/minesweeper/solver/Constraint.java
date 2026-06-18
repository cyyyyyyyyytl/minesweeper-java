package com.minesweeper.solver;

import java.util.HashSet;
import java.util.Set;

public class Constraint {
    private final Set<String> cells;
    private int sum;

    public Constraint(Set<String> cells, int sum) {
        this.cells = new HashSet<>(cells);
        this.sum = sum;
    }

    public Set<String> getCells() { return cells; }
    public int getSum() { return sum; }
    public void setSum(int sum) { this.sum = sum; }

    public boolean isSubsetOf(Constraint other) {
        return other.cells.containsAll(this.cells);
    }

    public Set<String> difference(Constraint other) {
        Set<String> diff = new HashSet<>(this.cells);
        diff.removeAll(other.cells);
        return diff;
    }
}
