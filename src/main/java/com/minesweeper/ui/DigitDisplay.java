package com.minesweeper.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;

public class DigitDisplay extends StackPane {
    private final Label label;
    private final Rectangle bg;

    public DigitDisplay() {
        bg = new Rectangle(70, 36);
        bg.setArcWidth(2);
        bg.setArcHeight(2);
        bg.setFill(Color.web("#1a0000"));
        bg.setStroke(Color.web("#404040"));
        bg.setStrokeWidth(2);

        label = new Label("000");
        label.setFont(Font.font("Consolas", FontPosture.REGULAR, 24));
        label.setStyle("-fx-text-fill: #ff0000; -fx-font-weight: bold;");
        label.setAlignment(Pos.CENTER);

        setPrefSize(70, 36);
        applyTheme();
        getChildren().addAll(bg, label);
        StackPane.setAlignment(label, Pos.CENTER);
    }

    public void applyTheme() {
        Theme.ThemeStyle t = Theme.get();
        setStyle("-fx-background-color: " + t.bgPanel + "; " +
                 "-fx-border-color: " + t.borderDark + " " + t.borderLight + " " + t.borderLight + " " + t.borderDark + "; " +
                 "-fx-border-width: 2;");
    }

    public void setValue(String text) {
        label.setText(text);
    }

    public void setValue(int value) {
        label.setText(String.format("%03d", Math.min(999, Math.max(0, value))));
    }
}
