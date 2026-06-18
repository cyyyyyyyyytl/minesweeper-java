package com.minesweeper.core;

import java.util.ArrayList;
import java.util.List;

/**
 * 游戏主控制器 —— 协调棋盘、状态机、计时器。
 * <p>
 * 状态流转: WAITING → PLAYING → WIN / LOSE
 * <ul>
 *   <li>WAITING: 初始状态，等待首次点击后才布雷</li>
 *   <li>PLAYING: 游戏进行中</li>
 *   <li>WIN: 所有非雷格已揭开</li>
 *   <li>LOSE: 踩到地雷</li>
 * </ul>
 * 通过 {@link GameListener} 观察者模式通知 UI 层更新。
 */
public class Game {
    private Board board;
    private GameState state;
    private final GameTimer timer;
    private int flagCount;
    private int rows, cols, mines;
    private Difficulty difficulty;

    private final List<GameListener> listeners = new ArrayList<>();

    public Game() {
        this.timer = new GameTimer();
        this.state = GameState.WAITING;
    }

    public void addListener(GameListener listener) { listeners.add(listener); }

    private void fireEvent(GameEvent event) {
        for (GameListener l : listeners) l.onGameEvent(event);
    }

    /** 创建新游戏，重置所有状态 */
    public void newGame(int rows, int cols, int mines, Difficulty difficulty) {
        this.rows = rows;
        this.cols = cols;
        this.mines = mines;
        this.difficulty = difficulty;
        this.board = new Board(rows, cols, mines);
        this.state = GameState.WAITING;
        this.flagCount = 0;
        timer.reset();
        fireEvent(new GameEvent(GameEvent.Type.BOARD_RESET));
    }

    public void newGame(Difficulty difficulty) {
        newGame(difficulty.getDefaultRows(), difficulty.getDefaultCols(),
                difficulty.getDefaultMines(), difficulty);
    }

    /** 从存档恢复游戏状态 */
    public void restoreGame(Board board, GameState state, int elapsedSeconds, int flagCount) {
        this.board = board;
        this.state = state;
        this.flagCount = flagCount;
        timer.setElapsedSeconds(elapsedSeconds);
        if (state == GameState.PLAYING) timer.start();
    }

    /**
     * 左键点击处理:
     * - 已揭开数字格 → 和弦点击
     * - 未揭开未标记 → 揭开
     */
    public boolean leftClick(int row, int col) {
        if (state == GameState.WIN || state == GameState.LOSE) return false;
        if (!board.isInBounds(row, col)) return false;

        Cell cell = board.getCell(row, col);
        if (cell.isRevealed() && cell.getAdjacentMines() > 0) return chordClick(row, col);
        if (cell.isFlagged() || cell.isQuestion()) return false;
        return revealCell(row, col);
    }

    /**
     * 右键点击: 标记循环 → 无标记 → 旗子 → 问号 → 无标记
     */
    public boolean rightClick(int row, int col) {
        if (state == GameState.WIN || state == GameState.LOSE) return false;
        if (!board.isInBounds(row, col)) return false;

        Cell cell = board.getCell(row, col);
        if (cell.isRevealed()) return false;

        if (!cell.isFlagged() && !cell.isQuestion()) {
            cell.setFlagged(true);
            flagCount++;
        } else if (cell.isFlagged()) {
            cell.setFlagged(false);
            cell.setQuestion(true);
            flagCount--;
        } else if (cell.isQuestion()) {
            cell.setQuestion(false);
        }

        fireEvent(new GameEvent(GameEvent.Type.CELL_CHANGED, row, col));
        checkWin();
        return true;
    }

    /**
     * 揭开格子核心逻辑:
     * 1. 首次点击 → 布雷(保证点击位置安全) + 启动计时
     * 2. 踩雷 → 游戏结束
     * 3. 数字为0 → 递归展开相邻格(flood fill)
     */
    public boolean revealCell(int row, int col) {
        Cell cell = board.getCell(row, col);
        if (cell.isRevealed() || cell.isFlagged() || cell.isQuestion()) return false;

        // 首次点击: 布雷并切换到 PLAYING 状态
        if (state == GameState.WAITING) {
            board.placeMines(row, col);
            state = GameState.PLAYING;
            timer.start();
            fireEvent(new GameEvent(GameEvent.Type.GAME_STARTED));
        }

        cell.setRevealed(true);

        // 踩雷
        if (cell.isMine()) {
            handleLoss(row, col);
            return false;
        }

        // 雷数为0 → 递归展开邻居
        if (cell.getAdjacentMines() == 0) {
            for (int[] n : board.getNeighbors(row, col)) {
                if (!board.getCell(n[0], n[1]).isRevealed()) {
                    revealCell(n[0], n[1]);
                }
            }
        }

        fireEvent(new GameEvent(GameEvent.Type.CELL_REVEALED, row, col));
        checkWin();
        return true;
    }

    /** AI 标记格子为旗子 */
    public boolean flagCell(int row, int col) {
        if (state == GameState.WIN || state == GameState.LOSE) return false;
        if (!board.isInBounds(row, col)) return false;

        Cell cell = board.getCell(row, col);
        if (cell.isRevealed() || cell.isFlagged()) return false;

        if (cell.isQuestion()) cell.setQuestion(false);
        cell.setFlagged(true);
        flagCount++;
        fireEvent(new GameEvent(GameEvent.Type.CELL_CHANGED, row, col));
        return true;
    }

    /**
     * 和弦点击: 左键点击已揭开的数字格
     * 如果周围旗子数 = 数字 → 自动揭开周围未标记的格子
     */
    private boolean chordClick(int row, int col) {
        Cell cell = board.getCell(row, col);
        if (!cell.isRevealed() || cell.getAdjacentMines() == 0) return false;

        int flags = 0;
        List<int[]> neighbors = board.getNeighbors(row, col);
        for (int[] n : neighbors) {
            if (board.getCell(n[0], n[1]).isFlagged()) flags++;
        }

        if (flags == cell.getAdjacentMines()) {
            for (int[] n : neighbors) {
                Cell nb = board.getCell(n[0], n[1]);
                if (!nb.isRevealed() && !nb.isFlagged()) revealCell(n[0], n[1]);
            }
        }
        checkWin();
        return true;
    }

    private void handleLoss(int row, int col) {
        state = GameState.LOSE;
        timer.stop();
        fireEvent(new GameEvent(GameEvent.Type.GAME_LOST, row, col));
    }

    /** 胜利判定: 所有非雷格都已揭开 */
    private void checkWin() {
        if (state == GameState.LOSE || state == GameState.WAITING) return;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Cell b = board.getCell(r, c);
                if (!b.isMine() && !b.isRevealed()) return; // 还有未揭开的非雷格
            }
        }
        // 胜利: 自动标记所有剩余雷
        state = GameState.WIN;
        timer.stop();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Cell b = board.getCell(r, c);
                if (b.isMine() && !b.isFlagged()) { b.setFlagged(true); flagCount++; }
            }
        }
        fireEvent(new GameEvent(GameEvent.Type.GAME_WON));
    }

    public boolean isGameOver() { return state == GameState.WIN || state == GameState.LOSE; }
    public boolean tickTimer() { return timer.tick(); }
    public Board getBoard() { return board; }
    public GameState getState() { return state; }
    public GameTimer getTimer() { return timer; }
    public int getFlagCount() { return flagCount; }
    public int getRows() { return rows; }
    public int getCols() { return cols; }
    public int getMines() { return mines; }
    public Difficulty getDifficulty() { return difficulty; }

    /** 剩余雷数显示(三位数，最大999) */
    public String getMineCounterDisplay() {
        int remaining = mines - flagCount;
        return String.format("%03d", Math.min(999, Math.max(0, remaining)));
    }

    /** 游戏事件 —— 通过观察者模式传递给 UI */
    public static class GameEvent {
        public enum Type {
            BOARD_RESET,   // 棋盘重置
            GAME_STARTED,  // 首次点击，游戏开始
            CELL_REVEALED, // 格子被揭开
            CELL_CHANGED,  // 格子状态变化(标旗/取消)
            GAME_WON,      // 胜利
            GAME_LOST,     // 失败
            TIMER_TICK     // 计时器滴答
        }
        private final Type type;
        private final int row, col;

        public GameEvent(Type type) { this(type, -1, -1); }
        public GameEvent(Type type, int row, int col) {
            this.type = type; this.row = row; this.col = col;
        }
        public Type getType() { return type; }
        public int getRow() { return row; }
        public int getCol() { return col; }
    }

    /** 游戏事件监听器接口 */
    public interface GameListener {
        void onGameEvent(GameEvent event);
    }
}
