package com.minesweeper.ui;

import javafx.scene.control.Button;

public class FaceButton extends Button {
    private static final String FACE_NORMAL = "\uD83D\uDE42";
    private static final String FACE_WIN = "\uD83D\uDE0E";
    private static final String FACE_LOSE = "\uD83D\uDE35";

    public FaceButton() {
        setText(FACE_NORMAL);
        setPrefSize(40, 40);
        setMinSize(40, 40);
        setMaxSize(40, 40);
        applyTheme();
        setOnMousePressed(e -> {
            Theme.ThemeStyle t = Theme.get();
            setStyle("-fx-font-size: 22px; -fx-background-radius: 18; " +
                "-fx-background-color: " + t.cellRevealed + "; " +
                "-fx-border-radius: 18; -fx-border-color: " + t.borderLight + " " + t.borderDark + " " + t.borderDark + " " + t.borderLight + "; " +
                "-fx-border-width: 2;");
        });
        setOnMouseReleased(e -> applyTheme());
    }

    public void applyTheme() {
        Theme.ThemeStyle t = Theme.get();
        setStyle("-fx-font-size: 22px; -fx-background-radius: 18; " +
            "-fx-background-color: " + t.cellHidden + "; " +
            "-fx-border-radius: 18; -fx-border-color: " + t.borderDark + " " + t.borderLight + " " + t.borderLight + " " + t.borderDark + "; " +
            "-fx-border-width: 2;");
    }

    public void setFaceNormal() { setText(FACE_NORMAL); applyTheme(); }
    public void setFaceWin() { setText(FACE_WIN); applyTheme(); }
    public void setFaceLose() { setText(FACE_LOSE); applyTheme(); }
}
