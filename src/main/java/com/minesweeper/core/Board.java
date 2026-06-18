package com.minesweeper.core;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * 棋盘 —— 管理格子矩阵、布雷、邻居查询。
 * <p>
 * 布雷时机: 首次点击后才随机放置地雷，
 * 保证首次点击位置及其 8 个邻居范围内无雷。
 */
public class Board {
    private final int rows;
    private final int cols;
    private final int totalMines;
    private final Cell[][] cells;
    private final Random random = new Random();

    /** 八个方向的偏移量: 上左、上、上右、左、右、下左、下、下右 */
    private static final int[][] DIRS = {
        {-1,-1}, {-1,0}, {-1,1},
        { 0,-1},         { 0,1},
        { 1,-1}, { 1,0}, { 1,1}
    };

    public Board(int rows, int cols, int totalMines) {
        this.rows = rows;
        this.cols = cols;
        this.totalMines = totalMines;
        this.cells = new Cell[rows][cols];
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                cells[r][c] = new Cell(r, c);
    }

    /** 重置所有格子 */
    public void reset() {
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                cells[r][c].reset();
    }

    /**
     * 布雷: 在 safeRow,safeCol 及其 8 邻居范围外随机放置地雷，
     * 然后计算每格的相邻雷数。
     */
    public void placeMines(int safeRow, int safeCol) {
        // 构建安全区域(首次点击位置 + 8邻居)
        Set<String> safeZone = new HashSet<>();
        safeZone.add(safeRow + "," + safeCol);
        for (int[] d : DIRS) {
            int nr = safeRow + d[0], nc = safeCol + d[1];
            if (nr >= 0 && nr < rows && nc >= 0 && nc < cols)
                safeZone.add(nr + "," + nc);
        }

        // 随机布雷
        int placed = 0;
        while (placed < totalMines) {
            int r = random.nextInt(rows);
            int c = random.nextInt(cols);
            if (cells[r][c].isMine() || safeZone.contains(r + "," + c)) continue;
            cells[r][c].setMine(true);
            placed++;
        }

        // 计算每格的相邻雷数
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (cells[r][c].isMine()) continue;
                int count = 0;
                for (int[] d : DIRS) {
                    int nr = r + d[0], nc = c + d[1];
                    if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && cells[nr][nc].isMine())
                        count++;
                }
                cells[r][c].setAdjacentMines(count);
            }
        }
    }

    /** 获取指定格子的所有合法邻居坐标 */
    public List<int[]> getNeighbors(int row, int col) {
        List<int[]> result = new ArrayList<>();
        for (int[] d : DIRS) {
            int nr = row + d[0], nc = col + d[1];
            if (nr >= 0 && nr < rows && nc >= 0 && nc < cols)
                result.add(new int[]{nr, nc});
        }
        return result;
    }

    public Cell getCell(int row, int col) { return cells[row][col]; }
    public int getRows() { return rows; }
    public int getCols() { return cols; }
    public int getTotalMines() { return totalMines; }
    public Cell[][] getCells() { return cells; }
    public boolean isInBounds(int row, int col) { return row >= 0 && row < rows && col >= 0 && col < cols; }
}
