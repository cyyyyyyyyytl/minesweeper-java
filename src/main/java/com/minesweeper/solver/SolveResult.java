package com.minesweeper.solver;

public class SolveResult {
    private final java.util.List<Move> safeCells;
    private final java.util.List<Move> mineCells;
    private final java.util.Map<String, ProbabilityInfo> probabilities;
    private final boolean stuck;
    private final String message;

    public SolveResult(java.util.List<Move> safeCells, java.util.List<Move> mineCells,
                       java.util.Map<String, ProbabilityInfo> probabilities,
                       boolean stuck, String message) {
        this.safeCells = safeCells;
        this.mineCells = mineCells;
        this.probabilities = probabilities;
        this.stuck = stuck;
        this.message = message;
    }

    public java.util.List<Move> getSafeCells() { return safeCells; }
    public java.util.List<Move> getMineCells() { return mineCells; }
    public java.util.Map<String, ProbabilityInfo> getProbabilities() { return probabilities; }
    public boolean isStuck() { return stuck; }
    public String getMessage() { return message; }

    public static class Move {
        private final int r;
        private final int c;
        private final String reason;

        public Move(int r, int c, String reason) {
            this.r = r;
            this.c = c;
            this.reason = reason;
        }

        public int getR() { return r; }
        public int getC() { return c; }
        public String getReason() { return reason; }
    }

    public static class ProbabilityInfo {
        private final double mineProb;
        private final int total;
        private final int mineCount;

        public ProbabilityInfo(double mineProb, int total, int mineCount) {
            this.mineProb = mineProb;
            this.total = total;
            this.mineCount = mineCount;
        }

        public double getMineProb() { return mineProb; }
        public int getTotal() { return total; }
        public int getMineCount() { return mineCount; }
    }
}
