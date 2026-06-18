package com.minesweeper.ui;

import com.minesweeper.core.Cell;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

public class CellView extends StackPane {
    private final int row;
    private final int col;
    private final Rectangle bg;
    private final Label contentLabel;
    private int cellSize;

    private boolean aiSafeHint = false;
    private boolean aiMineHint = false;
    private boolean aiActing = false;
    private boolean isRevealed = false;

    public CellView(int row, int col) {
        this(row, col, 32);
    }

    public CellView(int row, int col, int cellSize) {
        this.row = row;
        this.col = col;
        this.cellSize = cellSize;

        setPrefSize(cellSize, cellSize);
        setMinSize(cellSize, cellSize);
        setMaxSize(cellSize, cellSize);

        bg = new Rectangle(cellSize, cellSize);
        bg.setFill(Color.web(Theme.get().cellHidden));

        contentLabel = new Label();
        contentLabel.setAlignment(Pos.CENTER);
        contentLabel.setMouseTransparent(true);

        getChildren().addAll(bg, contentLabel);
        StackPane.setAlignment(contentLabel, Pos.CENTER);

        setOnMouseEntered(e -> {
            if (!isRevealed) bg.setFill(Color.web(Theme.get().cellHover));
        });
        setOnMouseExited(e -> {
            if (!isRevealed) bg.setFill(Color.web(Theme.get().cellHidden));
        });
    }

    public void update(Cell cell) {
        clearHints();
        isRevealed = cell.isRevealed();
        Theme.ThemeStyle t = Theme.get();

        if (cell.isRevealed()) {
            bg.setFill(Color.web(t.cellRevealed));
            bg.setStroke(Color.web(t.borderDark));
            bg.setStrokeWidth(0.5);
            if (cell.isMine()) {
                contentLabel.setText("\uD83D\uDCA3");
                contentLabel.setStyle("-fx-font-size: " + Math.max(14, cellSize - 14) + "px;");
            } else {
                int n = cell.getAdjacentMines();
                if (n > 0) {
                    contentLabel.setText(String.valueOf(n));
                    contentLabel.setStyle("-fx-font-size: " + Math.max(14, cellSize - 14) + "px; -fx-font-weight: bold; -fx-text-fill: " + Theme.NUMBER_COLORS[n] + ";");
                } else {
                    contentLabel.setText("");
                }
            }
        } else {
            bg.setFill(Color.web(t.cellHidden));
            bg.setStroke(Color.web(t.borderDark));
            bg.setStrokeWidth(0);
            if (cell.isFlagged()) {
                contentLabel.setText("\uD83D\uDEA9");
                contentLabel.setStyle("-fx-font-size: " + Math.max(14, cellSize - 16) + "px;");
            } else if (cell.isQuestion()) {
                contentLabel.setText("?");
                contentLabel.setStyle("-fx-font-size: " + Math.max(14, cellSize - 16) + "px; -fx-font-weight: bold;");
            } else {
                contentLabel.setText("");
            }
        }
    }

    public void animateReveal() {
        ScaleTransition st = new ScaleTransition(Duration.millis(120), this);
        st.setFromX(0.8); st.setToX(1.0);
        st.setFromY(0.8); st.setToY(1.0);
        st.play();

        FadeTransition ft = new FadeTransition(Duration.millis(100), this);
        ft.setFromValue(0.5); ft.setToValue(1.0);
        ft.play();
    }

    public void animateFlag() {
        ScaleTransition st = new ScaleTransition(Duration.millis(150), this);
        st.setFromX(1.3); st.setToX(1.0);
        st.setFromY(1.3); st.setToY(1.0);
        st.play();
    }

    public void showMineHit() {
        isRevealed = true;
        Theme.ThemeStyle t = Theme.get();
        bg.setFill(Color.web(t.cellMineHit));
        contentLabel.setText("\uD83D\uDCA3");
        contentLabel.setStyle("-fx-font-size: " + Math.max(14, cellSize - 14) + "px;");

        ScaleTransition st = new ScaleTransition(Duration.millis(300), this);
        st.setFromX(0.5); st.setToX(1.0);
        st.setFromY(0.5); st.setToY(1.0);
        st.play();
    }

    public void showMineShown() {
        isRevealed = true;
        Theme.ThemeStyle t = Theme.get();
        bg.setFill(Color.web(t.cellMineShown));
        bg.setStroke(Color.web(t.borderDark));
        bg.setStrokeWidth(0.5);
        contentLabel.setText("\uD83D\uDCA3");
        contentLabel.setStyle("-fx-font-size: " + Math.max(14, cellSize - 14) + "px;");
    }

    public void showWrongFlag() {
        isRevealed = true;
        Theme.ThemeStyle t = Theme.get();
        bg.setFill(Color.web(t.cellRevealed));
        contentLabel.setText("\u274C");
        contentLabel.setStyle("-fx-font-size: " + Math.max(14, cellSize - 16) + "px;");
    }

    public void setAiSafeHint(boolean hint) {
        this.aiSafeHint = hint;
        if (hint) bg.setFill(Color.web("#00cc44"));
    }

    public void setAiMineHint(boolean hint) {
        this.aiMineHint = hint;
        if (hint) bg.setFill(Color.web("#cc0000"));
    }

    public void setAiActing(boolean acting) { this.aiActing = acting; }

    public void clearHints() {
        aiSafeHint = false;
        aiMineHint = false;
        aiActing = false;
    }

    public void applyTheme() {
        Theme.ThemeStyle t = Theme.get();
        if (!isRevealed) {
            bg.setFill(Color.web(t.cellHidden));
        }
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
}
