package com.minesweeper.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;

public class AISidebar extends VBox {
    private final Button stepBtn;
    private final Button autoBtn;
    private final Button stopBtn;
    private final Label statusLabel;
    private final TextArea messageArea;
    private final TextArea reasoningArea;

    private AICallback callback;
    private boolean autoRunning = false;

    public AISidebar() {
        setSpacing(8);
        setPadding(new Insets(10));
        setPrefWidth(180);
        applyTheme();

        Label title = new Label("AI 求解器");
        title.setStyle("-fx-text-fill: " + Theme.get().textPrimary + "; -fx-font-size: 14px; -fx-font-weight: bold;");

        stepBtn = createButton("单步推理", Theme.get().bgSurface);
        autoBtn = createButton("自动求解", "#27ae60");
        stopBtn = createButton("停止", "#e94560");
        stopBtn.setVisible(false);
        stopBtn.setManaged(false);

        statusLabel = new Label("就绪");
        statusLabel.setStyle("-fx-text-fill: " + Theme.get().textSecondary + "; -fx-font-size: 11px;");

        messageArea = new TextArea();
        messageArea.setEditable(false);
        messageArea.setPrefRowCount(2);
        messageArea.setWrapText(true);
        messageArea.setStyle("-fx-control-inner-background: #1a1a2e; -fx-text-fill: " + Theme.get().textPrimary + "; -fx-font-size: 11px;");

        reasoningArea = new TextArea();
        reasoningArea.setEditable(false);
        reasoningArea.setPrefRowCount(6);
        reasoningArea.setWrapText(true);
        reasoningArea.setStyle("-fx-control-inner-background: #1a1a2e; -fx-text-fill: " + Theme.get().textSecondary + "; -fx-font-size: 10px;");

        stepBtn.setOnAction(e -> {
            if (callback != null) callback.onStep();
        });

        autoBtn.setOnAction(e -> {
            autoRunning = true;
            autoBtn.setVisible(false);
            autoBtn.setManaged(false);
            stopBtn.setVisible(true);
            stopBtn.setManaged(true);
            if (callback != null) callback.onAutoStart();
        });

        stopBtn.setOnAction(e -> {
            autoRunning = false;
            autoBtn.setVisible(true);
            autoBtn.setManaged(true);
            stopBtn.setVisible(false);
            stopBtn.setManaged(false);
            if (callback != null) callback.onAutoStop();
        });

        getChildren().addAll(title, stepBtn, autoBtn, stopBtn, statusLabel, messageArea, reasoningArea);
    }

    public void setStatus(String status) {
        statusLabel.setText(status);
    }

    public void setMessage(String msg) {
        messageArea.setText(msg);
    }

    public void setReasoning(String text) {
        reasoningArea.setText(text);
    }

    public void resetAutoState() {
        autoRunning = false;
        autoBtn.setVisible(true);
        autoBtn.setManaged(true);
        stopBtn.setVisible(false);
        stopBtn.setManaged(false);
    }

    public boolean isAutoRunning() { return autoRunning; }

    public void setCallback(AICallback callback) { this.callback = callback; }

    public void applyTheme() {
        Theme.ThemeStyle t = Theme.get();
        setStyle("-fx-background-color: " + t.bgPanel + "; -fx-background-radius: 8;");
    }

    private Button createButton(String text, String color) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
                      "-fx-font-size: 12px; -fx-background-radius: 4; -fx-padding: 6;");
        return btn;
    }

    public interface AICallback {
        void onStep();
        void onAutoStart();
        void onAutoStop();
    }
}
