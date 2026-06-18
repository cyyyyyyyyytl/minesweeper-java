package com.minesweeper.ui;

import com.minesweeper.core.Board;
import com.minesweeper.core.Cell;
import com.minesweeper.core.Game;
import javafx.geometry.Insets;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.GridPane;

import java.util.ArrayList;
import java.util.List;

public class BoardView extends GridPane {
    private final Game game;
    private CellView[][] cellViews;
    private boolean boardRendered = false;
    private int currentCellSize = 32;

    private ClickHandler clickHandler;

    public BoardView(Game game) {
        this.game = game;
        setHgap(Theme.GAP);
        setVgap(Theme.GAP);
        setPadding(new Insets(6));
        applyThemeStyle();
    }

    public void applyThemeStyle() {
        Theme.ThemeStyle t = Theme.get();
        setStyle("-fx-background-color: " + t.bgPanel + "; " +
                 "-fx-border-color: " + t.borderDark + " " + t.borderLight + " " + t.borderLight + " " + t.borderDark + "; " +
                 "-fx-border-width: 3;");
    }

    public void setClickHandler(ClickHandler handler) {
        this.clickHandler = handler;
    }

    public int getCurrentCellSize() { return currentCellSize; }

    public void renderBoard() {
        getChildren().clear();
        int rows = game.getRows();
        int cols = game.getCols();

        double availW = 900 - 200 - 40;
        double availH = 650 - 120 - 40;
        currentCellSize = Theme.getCellSize(rows, cols, availW, availH);

        cellViews = new CellView[rows][cols];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                CellView cv = new CellView(r, c, currentCellSize);
                cellViews[r][c] = cv;

                final int fr = r, fc = c;
                cv.setOnMouseClicked(e -> {
                    if (clickHandler == null) return;
                    if (e.getButton() == MouseButton.PRIMARY) {
                        clickHandler.onLeftClick(fr, fc);
                    } else if (e.getButton() == MouseButton.SECONDARY) {
                        clickHandler.onRightClick(fr, fc);
                    }
                });

                add(cv, c, r);
            }
        }
        boardRendered = true;
    }

    public void updateCell(int row, int col) {
        if (cellViews == null || !boardRendered) return;
        if (row < 0 || row >= game.getRows() || col < 0 || col >= game.getCols()) return;
        Cell cell = game.getBoard().getCell(row, col);
        cellViews[row][col].update(cell);
    }

    public void animateCellReveal(int row, int col) {
        if (cellViews != null && cellViews[row] != null && cellViews[row][col] != null) {
            cellViews[row][col].animateReveal();
        }
    }

    public void animateCellFlag(int row, int col) {
        if (cellViews != null && cellViews[row] != null && cellViews[row][col] != null) {
            cellViews[row][col].animateFlag();
        }
    }

    public void updateAllCells() {
        if (cellViews == null || !boardRendered) return;
        for (int r = 0; r < game.getRows(); r++) {
            for (int c = 0; c < game.getCols(); c++) {
                updateCell(r, c);
            }
        }
    }

    public void applyThemeToAll() {
        applyThemeStyle();
        if (cellViews == null || !boardRendered) return;
        for (int r = 0; r < game.getRows(); r++) {
            for (int c = 0; c < game.getCols(); c++) {
                cellViews[r][c].applyTheme();
                cellViews[r][c].update(game.getBoard().getCell(r, c));
            }
        }
    }

    public void showGameEnd(boolean isWin, int hitRow, int hitCol) {
        if (cellViews == null) return;
        Board board = game.getBoard();
        for (int r = 0; r < game.getRows(); r++) {
            for (int c = 0; c < game.getCols(); c++) {
                Cell cell = board.getCell(r, c);
                if (cell.isMine()) {
                    if (!isWin && r == hitRow && c == hitCol) {
                        cellViews[r][c].showMineHit();
                    } else if (isWin && cell.isFlagged()) {
                        cellViews[r][c].update(cell);
                    } else {
                        cellViews[r][c].showMineShown();
                    }
                } else if (cell.isFlagged() && !isWin) {
                    cellViews[r][c].showWrongFlag();
                } else {
                    updateCell(r, c);
                }
            }
        }
    }

    public void showAiHints(List<int[]> safeCells, List<int[]> mineCells) {
        clearAiHints();
        if (cellViews == null) return;
        for (int[] s : safeCells) cellViews[s[0]][s[1]].setAiSafeHint(true);
        for (int[] m : mineCells) cellViews[m[0]][m[1]].setAiMineHint(true);
    }

    public void clearAiHints() {
        if (cellViews == null) return;
        for (int r = 0; r < game.getRows(); r++) {
            for (int c = 0; c < game.getCols(); c++) {
                cellViews[r][c].clearHints();
            }
        }
    }

    public interface ClickHandler {
        void onLeftClick(int row, int col);
        void onRightClick(int row, int col);
    }
}
