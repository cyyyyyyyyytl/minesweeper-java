package com.minesweeper.core;

public enum Difficulty {
    BEGINNER("初级", 9, 9, 10),
    INTERMEDIATE("中级", 16, 16, 40),
    EXPERT("高级", 16, 30, 99);

    private final String label;
    private final int defaultRows;
    private final int defaultCols;
    private final int defaultMines;

    Difficulty(String label, int defaultRows, int defaultCols, int defaultMines) {
        this.label = label;
        this.defaultRows = defaultRows;
        this.defaultCols = defaultCols;
        this.defaultMines = defaultMines;
    }

    public String getLabel() { return label; }
    public int getDefaultRows() { return defaultRows; }
    public int getDefaultCols() { return defaultCols; }
    public int getDefaultMines() { return defaultMines; }
}
