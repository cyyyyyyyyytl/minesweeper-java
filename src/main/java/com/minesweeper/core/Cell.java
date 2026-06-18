package com.minesweeper.core;

/**
 * 格子 —— 棋盘的基本单元。
 * <p>
 * 状态属性:
 * <ul>
 *   <li>mine: 是否为地雷</li>
 *   <li>revealed: 是否已揭开</li>
 *   <li>flagged: 是否标记为旗子</li>
 *   <li>question: 是否标记为问号</li>
 *   <li>adjacentMines: 周围 8 邻居中的地雷数(0-8)</li>
 * </ul>
 * 格子位置(row, col)在构造时确定，不可变。
 */
public class Cell {
    private boolean mine;
    private boolean revealed;
    private boolean flagged;
    private boolean question;
    private int adjacentMines;
    private final int row;
    private final int col;

    public Cell(int row, int col) {
        this.row = row;
        this.col = col;
    }

    /** 重置格子到初始状态 */
    public void reset() {
        this.mine = false;
        this.revealed = false;
        this.flagged = false;
        this.question = false;
        this.adjacentMines = 0;
    }

    public boolean isMine() { return mine; }
    public void setMine(boolean mine) { this.mine = mine; }
    public boolean isRevealed() { return revealed; }
    public void setRevealed(boolean revealed) { this.revealed = revealed; }
    public boolean isFlagged() { return flagged; }
    public void setFlagged(boolean flagged) { this.flagged = flagged; }
    public boolean isQuestion() { return question; }
    public void setQuestion(boolean question) { this.question = question; }
    public int getAdjacentMines() { return adjacentMines; }
    public void setAdjacentMines(int adjacentMines) { this.adjacentMines = adjacentMines; }
    public int getRow() { return row; }
    public int getCol() { return col; }
}
