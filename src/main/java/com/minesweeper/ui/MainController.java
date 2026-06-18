package com.minesweeper.ui;

import com.minesweeper.core.Cell;
import com.minesweeper.core.Difficulty;
import com.minesweeper.core.Game;
import com.minesweeper.core.GameState;
import com.minesweeper.db.DBConnection;
import com.minesweeper.db.GameRecordDAO;
import com.minesweeper.db.PlayerDAO;
import com.minesweeper.db.SaveGameDAO;
import com.minesweeper.db.entity.GameRecord;
import com.minesweeper.db.entity.Player;
import com.minesweeper.db.entity.SaveGame;
import com.minesweeper.solver.Solver;
import com.minesweeper.solver.SolveResult;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.media.AudioClip;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainController implements Game.GameListener {
    private final Stage stage;
    private final Game game;
    private final BoardView boardView;
    private final DigitDisplay mineCounter;
    private final DigitDisplay timerDisplay;
    private final FaceButton faceButton;
    private final AISidebar aiSidebar;
    private final Label statusLabel;

    private Timeline timerTimeline;
    private boolean aiAutoRunning = false;
    private boolean thisGameUsedAI = false;
    private Timeline aiAutoTimeline;

    private final PlayerDAO playerDAO = new PlayerDAO();
    private final GameRecordDAO recordDAO = new GameRecordDAO();
    private final SaveGameDAO saveDAO = new SaveGameDAO();
    private Player currentPlayer;

    private Difficulty currentDifficulty = Difficulty.BEGINNER;
    private int customRows = 9, customCols = 9, customMines = 10;
    private boolean isCustom = false;

    private AudioClip clickSound;
    private AudioClip flagSound;
    private AudioClip explodeSound;
    private AudioClip winSound;

    public MainController(Stage stage) {
        this.stage = stage;
        this.game = new Game();
        this.game.addListener(this);

        loadSounds();

        boardView = new BoardView(game);
        boardView.setClickHandler(new BoardView.ClickHandler() {
            @Override public void onLeftClick(int row, int col) { game.leftClick(row, col); }
            @Override public void onRightClick(int row, int col) { game.rightClick(row, col); }
        });

        mineCounter = new DigitDisplay();
        timerDisplay = new DigitDisplay();
        faceButton = new FaceButton();
        faceButton.setOnAction(e -> newGame());
        aiSidebar = new AISidebar();
        aiSidebar.setCallback(new AISidebar.AICallback() {
            @Override public void onStep() { aiStep(); }
            @Override public void onAutoStart() { aiAutoPlay(); }
            @Override public void onAutoStop() { stopAiAuto(); }
        });

        statusLabel = new Label("点击任意格子开始游戏");
        statusLabel.setStyle("-fx-text-fill: " + Theme.get().textSecondary + "; -fx-font-size: 13px; -fx-font-weight: bold;");

        currentPlayer = playerDAO.findOrCreate("Player1");
    }

    private void loadSounds() {
        try {
            clickSound = new AudioClip(getClass().getResource("/sounds/click.wav").toURI().toString());
            flagSound = new AudioClip(getClass().getResource("/sounds/flag.wav").toURI().toString());
            explodeSound = new AudioClip(getClass().getResource("/sounds/explode.wav").toURI().toString());
            winSound = new AudioClip(getClass().getResource("/sounds/win.wav").toURI().toString());
        } catch (Exception e) {
            System.out.println("音效加载跳过: " + e.getMessage());
        }
    }

    private void playClick() { if (clickSound != null) clickSound.play(); }
    private void playFlag() { if (flagSound != null) flagSound.play(); }
    private void playExplode() { if (explodeSound != null) explodeSound.play(); }
    private void playWin() { if (winSound != null) winSound.play(); }

    public Scene createScene() {
        Theme.ThemeStyle t = Theme.get();
        BorderPane root = new BorderPane();
        root.setId("root");
        root.setStyle("-fx-background-color: " + t.bgMain + ";");

        HBox topPanel = new HBox(12);
        topPanel.setAlignment(Pos.CENTER);
        topPanel.setPadding(new Insets(8, 10, 8, 10));
        topPanel.setStyle("-fx-background-color: " + t.bgPanel + "; " +
            "-fx-border-color: " + t.borderLight + " " + t.borderDark + " " + t.borderDark + " " + t.borderLight + "; " +
            "-fx-border-width: 2;");
        topPanel.getChildren().addAll(mineCounter, faceButton, timerDisplay);

        MenuBar menuBar = new MenuBar();

        Menu gameMenu = new Menu("游戏");
        MenuItem newGameItem = new MenuItem("新游戏 (R)");
        newGameItem.setOnAction(e -> newGame());
        MenuItem beginnerItem = new MenuItem("初级 (9x9, 10雷)");
        beginnerItem.setOnAction(e -> { currentDifficulty = Difficulty.BEGINNER; isCustom = false; newGame(); });
        MenuItem intermediateItem = new MenuItem("中级 (16x16, 40雷)");
        intermediateItem.setOnAction(e -> { currentDifficulty = Difficulty.INTERMEDIATE; isCustom = false; newGame(); });
        MenuItem expertItem = new MenuItem("高级 (16x30, 99雷)");
        expertItem.setOnAction(e -> { currentDifficulty = Difficulty.EXPERT; isCustom = false; newGame(); });
        MenuItem customItem = new MenuItem("自定义...");
        customItem.setOnAction(e -> showCustomDialog());
        MenuItem saveItem = new MenuItem("保存游戏");
        saveItem.setOnAction(e -> saveGame());
        MenuItem loadItem = new MenuItem("加载游戏");
        loadItem.setOnAction(e -> showLoadDialog());
        gameMenu.getItems().addAll(newGameItem, new SeparatorMenuItem(),
            beginnerItem, intermediateItem, expertItem, customItem,
            new SeparatorMenuItem(), saveItem, loadItem);

        Menu aiMenu = new Menu("AI");
        MenuItem aiStepItem = new MenuItem("单步推理");
        aiStepItem.setOnAction(e -> aiStep());
        MenuItem aiAutoItem = new MenuItem("自动求解");
        aiAutoItem.setOnAction(e -> aiAutoPlay());
        aiMenu.getItems().addAll(aiStepItem, aiAutoItem);

        Menu themeMenu = new Menu("主题");
        for (int i = 0; i < Theme.THEMES.length; i++) {
            final int idx = i;
            MenuItem item = new MenuItem(Theme.THEMES[i].bgMain.equals("#c0c0c0") ? "经典浅色" :
                                         Theme.THEMES[i].bgMain.equals("#3a6ea5") ? "Windows XP" : "暗色主题");
            item.setOnAction(e -> {
                Theme.currentThemeIndex = idx;
                applyTheme();
            });
            themeMenu.getItems().add(item);
        }

        Menu viewMenu = new Menu("排行榜");
        MenuItem leaderboardItem = new MenuItem("查看排行榜");
        leaderboardItem.setOnAction(e -> showLeaderboard());
        viewMenu.getItems().add(leaderboardItem);

        Menu helpMenu = new Menu("帮助");
        MenuItem aboutItem = new MenuItem("关于");
        aboutItem.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("关于");
            alert.setHeaderText("Java 扫雷 v1.0");
            alert.setContentText("经典扫雷游戏 + AI 求解器\nJavaFX + MySQL");
            alert.showAndWait();
        });
        helpMenu.getItems().add(aboutItem);

        menuBar.getMenus().addAll(gameMenu, aiMenu, themeMenu, viewMenu, helpMenu);

        VBox topContainer = new VBox();
        topContainer.getChildren().addAll(menuBar, topPanel);

        root.setTop(topContainer);
        root.setCenter(boardView);
        root.setRight(aiSidebar);

        BorderPane bottomBar = new BorderPane();
        bottomBar.setLeft(statusLabel);
        bottomBar.setPadding(new Insets(5, 10, 5, 10));
        bottomBar.setStyle("-fx-background-color: " + t.bgPanel + "; " +
            "-fx-border-color: " + t.borderLight + " transparent transparent transparent; " +
            "-fx-border-width: 1;");
        root.setBottom(bottomBar);

        Scene scene = new Scene(root, 900, 650);
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.R) newGame();
        });

        newGame();

        timerTimeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if (game.tickTimer()) {
                timerDisplay.setValue(game.getTimer().getElapsedSeconds());
            }
        }));
        timerTimeline.setCycleCount(Timeline.INDEFINITE);

        return scene;
    }

    private void applyTheme() {
        Theme.ThemeStyle t = Theme.get();
        stage.getScene().getRoot().setStyle("-fx-background-color: " + t.bgMain + ";");
        boardView.applyThemeToAll();
        aiSidebar.applyTheme();
    }

    private int getEffectiveRows() { return isCustom ? customRows : currentDifficulty.getDefaultRows(); }
    private int getEffectiveCols() { return isCustom ? customCols : currentDifficulty.getDefaultCols(); }
    private int getEffectiveMines() { return isCustom ? customMines : currentDifficulty.getDefaultMines(); }

    private void newGame() {
        stopAiAuto();
        thisGameUsedAI = false;
        if (timerTimeline != null) timerTimeline.stop();
        game.newGame(getEffectiveRows(), getEffectiveCols(), getEffectiveMines(), currentDifficulty);
        boardView.renderBoard();
        boardView.updateAllCells();
        mineCounter.setValue(game.getMineCounterDisplay());
        timerDisplay.setValue(0);
        faceButton.setFaceNormal();
        statusLabel.setText("点击任意格子开始游戏");
        statusLabel.setStyle("-fx-text-fill: " + Theme.get().textSecondary + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        aiSidebar.resetAutoState();
        aiSidebar.setMessage("");
        aiSidebar.setReasoning("");
        aiSidebar.setStatus("就绪");
        stage.sizeToScene();
    }

    @Override
    public void onGameEvent(Game.GameEvent event) {
        Platform.runLater(() -> {
            Theme.ThemeStyle t = Theme.get();
            switch (event.getType()) {
                case GAME_STARTED:
                    timerTimeline.play();
                    statusLabel.setText("游戏中...");
                    statusLabel.setStyle("-fx-text-fill: " + t.textPrimary + "; -fx-font-size: 13px; -fx-font-weight: bold;");
                    playClick();
                    break;
                case CELL_REVEALED:
                    boardView.updateCell(event.getRow(), event.getCol());
                    boardView.animateCellReveal(event.getRow(), event.getCol());
                    playClick();
                    break;
                case CELL_CHANGED:
                    boardView.updateCell(event.getRow(), event.getCol());
                    boardView.animateCellFlag(event.getRow(), event.getCol());
                    mineCounter.setValue(game.getMineCounterDisplay());
                    playFlag();
                    break;
                case GAME_WON:
                    timerTimeline.stop();
                    faceButton.setFaceWin();
                    statusLabel.setText("你赢了! 用时 " + game.getTimer().getElapsedSeconds() + " 秒");
                    statusLabel.setStyle("-fx-text-fill: " + Theme.WIN_COLOR + "; -fx-font-size: 14px; -fx-font-weight: bold;");
                    boardView.showGameEnd(true, -1, -1);
                    mineCounter.setValue(game.getMineCounterDisplay());
                    recordGameResult(true);
                    if (aiAutoRunning) stopAiAuto();
                    playWin();
                    showGameResultDialog(true);
                    break;
                case GAME_LOST:
                    timerTimeline.stop();
                    faceButton.setFaceLose();
                    statusLabel.setText("游戏结束! 点击笑脸重新开始");
                    statusLabel.setStyle("-fx-text-fill: " + Theme.LOSE_COLOR + "; -fx-font-size: 14px; -fx-font-weight: bold;");
                    boardView.showGameEnd(false, event.getRow(), event.getCol());
                    recordGameResult(false);
                    if (aiAutoRunning) stopAiAuto();
                    playExplode();
                    showGameResultDialog(false);
                    break;
            }
        });
    }

    private void showGameResultDialog(boolean won) {
        Alert alert = new Alert(won ? Alert.AlertType.INFORMATION : Alert.AlertType.WARNING);
        alert.setTitle(won ? "胜利!" : "游戏结束");
        alert.setHeaderText(won ? "恭喜你赢了!" : "踩到地雷了!");
        String diffName = isCustom ? "自定义" : currentDifficulty.getLabel();
        String timeStr = game.getTimer().getElapsedSeconds() + " 秒";
        String aiStr = thisGameUsedAI ? "是" : "否";
        alert.setContentText("难度: " + diffName + "\n用时: " + timeStr + "\nAI辅助: " + aiStr);
        alert.showAndWait();
    }

    private void recordGameResult(boolean won) {
        if (currentPlayer == null) return;
        playerDAO.incrementGames(currentPlayer.getId(), won);

        GameRecord record = new GameRecord();
        record.setPlayerId(currentPlayer.getId());
        record.setDifficulty(currentDifficulty.name());
        record.setRowsCount(game.getRows());
        record.setColsCount(game.getCols());
        record.setMinesCount(game.getMines());
        record.setResult(won ? "WIN" : "LOSE");
        record.setTimeSpent(game.getTimer().getElapsedSeconds());
        record.setAiUsed(thisGameUsedAI);
        recordDAO.save(record);
    }

    // ============ AI ============

    private void aiStep() {
        if (game.isGameOver()) {
            aiSidebar.setStatus("完成");
            aiSidebar.setMessage("游戏已结束");
            return;
        }

        thisGameUsedAI = true;

        if (game.getState() == GameState.WAITING) {
            int r = game.getRows() / 2;
            int c = game.getCols() / 2;
            game.leftClick(r, c);
        }

        Solver solver = new Solver(game.getBoard().getCells(), game.getRows(), game.getCols());
        SolveResult result = solver.solve();

        if (!result.getSafeCells().isEmpty() || !result.getMineCells().isEmpty()) {
            List<int[]> safe = new ArrayList<>();
            List<int[]> mines = new ArrayList<>();

            for (SolveResult.Move m : result.getSafeCells()) {
                game.revealCell(m.getR(), m.getC());
                safe.add(new int[]{m.getR(), m.getC()});
            }
            for (SolveResult.Move m : result.getMineCells()) {
                game.flagCell(m.getR(), m.getC());
                mines.add(new int[]{m.getR(), m.getC()});
            }

            boardView.showAiHints(safe, mines);
            aiSidebar.setStatus("完成");
            aiSidebar.setMessage(result.getMessage());

            StringBuilder reasoning = new StringBuilder();
            for (SolveResult.Move m : result.getSafeCells())
                reasoning.append("安全 (").append(m.getR()).append(",").append(m.getC()).append("): ").append(m.getReason()).append("\n");
            for (SolveResult.Move m : result.getMineCells())
                reasoning.append("地雷 (").append(m.getR()).append(",").append(m.getC()).append("): ").append(m.getReason()).append("\n");
            aiSidebar.setReasoning(reasoning.toString());

            Platform.runLater(() -> {
                try { Thread.sleep(600); } catch (InterruptedException ignored) {}
                Platform.runLater(boardView::clearAiHints);
            });
            return;
        }

        Map<String, SolveResult.ProbabilityInfo> probs = result.getProbabilities();
        if (!probs.isEmpty()) {
            String bestKey = null;
            double bestProb = 2.0;
            for (Map.Entry<String, SolveResult.ProbabilityInfo> entry : probs.entrySet()) {
                if (entry.getValue().getMineProb() < bestProb) {
                    bestProb = entry.getValue().getMineProb();
                    bestKey = entry.getKey();
                }
            }
            if (bestKey != null) {
                String[] parts = bestKey.split(",");
                int r = Integer.parseInt(parts[0]), c = Integer.parseInt(parts[1]);
                double pct = bestProb * 100;
                aiSidebar.setStatus("完成");
                aiSidebar.setMessage(String.format("推理卡住，选择概率最低的格 (%.1f%% 为雷)", pct));

                StringBuilder probStr = new StringBuilder("边界格雷概率分布:\n");
                probs.entrySet().stream()
                    .sorted((a, b) -> Double.compare(a.getValue().getMineProb(), b.getValue().getMineProb()))
                    .forEach(e -> {
                        String[] k = e.getKey().split(",");
                        probStr.append(String.format("  (%s,%s) -> %.1f%% 雷\n", k[0], k[1], e.getValue().getMineProb() * 100));
                    });
                aiSidebar.setReasoning(probStr.toString());

                boardView.clearAiHints();
                boardView.showAiHints(List.of(new int[]{r, c}), List.of());
                Platform.runLater(() -> {
                    try { Thread.sleep(400); } catch (InterruptedException ignored) {}
                    Platform.runLater(() -> {
                        boardView.clearAiHints();
                        if (!game.isGameOver()) game.revealCell(r, c);
                    });
                });
            }
            return;
        }

        List<int[]> hidden = new ArrayList<>();
        for (int r = 0; r < game.getRows(); r++) {
            for (int c = 0; c < game.getCols(); c++) {
                Cell cell = game.getBoard().getCell(r, c);
                if (!cell.isRevealed() && !cell.isFlagged()) hidden.add(new int[]{r, c});
            }
        }
        if (!hidden.isEmpty()) {
            int[] pick = hidden.get((int)(Math.random() * hidden.size()));
            aiSidebar.setStatus("完成");
            aiSidebar.setMessage("推理卡住，随机选择 (" + pick[0] + "," + pick[1] + ")");
            aiSidebar.setReasoning("没有推理线索，随机选格");
            game.revealCell(pick[0], pick[1]);
        }
    }

    private void aiAutoPlay() {
        if (aiAutoRunning) return;
        aiAutoRunning = true;
        aiSidebar.setStatus("推理中...");
        aiSidebar.setMessage("AI 正在自动求解...");

        aiAutoTimeline = new Timeline(new KeyFrame(Duration.millis(300), e -> {
            if (!aiAutoRunning || game.isGameOver()) {
                stopAiAuto();
                return;
            }
            aiStep();
            if (game.isGameOver()) stopAiAuto();
        }));
        aiAutoTimeline.setCycleCount(Timeline.INDEFINITE);
        aiAutoTimeline.play();
    }

    private void stopAiAuto() {
        aiAutoRunning = false;
        if (aiAutoTimeline != null) {
            aiAutoTimeline.stop();
            aiAutoTimeline = null;
        }
        aiSidebar.resetAutoState();
        boardView.clearAiHints();
    }

    // ============ Dialogs ============

    private void showCustomDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("自定义难度");
        dialog.setHeaderText("设置雷区参数");

        TextField rowsField = new TextField(String.valueOf(getEffectiveRows()));
        TextField colsField = new TextField(String.valueOf(getEffectiveCols()));
        TextField minesField = new TextField(String.valueOf(getEffectiveMines()));

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(20));
        grid.add(new Label("行数 (9-30):"), 0, 0);
        grid.add(rowsField, 1, 0);
        grid.add(new Label("列数 (9-30):"), 0, 1);
        grid.add(colsField, 1, 1);
        grid.add(new Label("雷数 (10-668):"), 0, 2);
        grid.add(minesField, 1, 2);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                customRows = clamp(parseInt(rowsField.getText(), 9), 9, 30);
                customCols = clamp(parseInt(colsField.getText(), 9), 9, 30);
                customMines = clamp(parseInt(minesField.getText(), 10), 10, customRows * customCols - 9);
                isCustom = true;
                newGame();
            }
        });
    }

    private void saveGame() {
        if (game.getState() == GameState.WAITING || game.isGameOver()) {
            showAlert("没有可保存的游戏");
            return;
        }

        JsonObject json = new JsonObject();
        json.addProperty("rows", game.getRows());
        json.addProperty("cols", game.getCols());
        json.addProperty("mines", game.getMines());
        json.addProperty("difficulty", currentDifficulty.name());
        json.addProperty("isCustom", isCustom);
        if (isCustom) {
            json.addProperty("customRows", customRows);
            json.addProperty("customCols", customCols);
            json.addProperty("customMines", customMines);
        }

        JsonArray cellsJson = new JsonArray();
        for (int r = 0; r < game.getRows(); r++) {
            for (int c = 0; c < game.getCols(); c++) {
                Cell cell = game.getBoard().getCell(r, c);
                JsonObject cj = new JsonObject();
                cj.addProperty("mine", cell.isMine());
                cj.addProperty("revealed", cell.isRevealed());
                cj.addProperty("flagged", cell.isFlagged());
                cj.addProperty("question", cell.isQuestion());
                cj.addProperty("adjacentMines", cell.getAdjacentMines());
                cellsJson.add(cj);
            }
        }
        json.add("cells", cellsJson);
        json.addProperty("elapsed", game.getTimer().getElapsedSeconds());
        json.addProperty("flags", game.getFlagCount());

        SaveGame save = new SaveGame();
        save.setPlayerId(currentPlayer.getId());
        save.setDifficulty(currentDifficulty.name());
        save.setRowsCount(game.getRows());
        save.setColsCount(game.getCols());
        save.setMinesCount(game.getMines());
        save.setTimeSpent(game.getTimer().getElapsedSeconds());
        save.setBoardData(new Gson().toJson(json));

        boolean ok = saveDAO.save(save);
        showAlert(ok ? "游戏已保存" : "保存失败: 数据库连接不可用");
    }

    private void showLoadDialog() {
        List<SaveGame> saves = saveDAO.getByPlayer(currentPlayer.getId());
        if (saves.isEmpty()) {
            showAlert("没有已保存的游戏");
            return;
        }

        ChoiceDialog<SaveGame> dialog = new ChoiceDialog<>(saves.get(0), saves);
        dialog.setTitle("加载游戏");
        dialog.setHeaderText("选择要加载的存档");
        dialog.setContentText("存档:");
        dialog.showAndWait().ifPresent(this::loadGame);
    }

    private void loadGame(SaveGame save) {
        try {
            JsonObject json = new Gson().fromJson(save.getBoardData(), JsonObject.class);
            int rows = json.get("rows").getAsInt();
            int cols = json.get("cols").getAsInt();
            int mines = json.get("mines").getAsInt();

            game.newGame(rows, cols, mines, Difficulty.valueOf(save.getDifficulty()));

            JsonArray cellsJson = json.getAsJsonArray("cells");
            for (int i = 0; i < cellsJson.size(); i++) {
                JsonObject cj = cellsJson.get(i).getAsJsonObject();
                int r = i / cols;
                int c = i % cols;
                Cell cell = game.getBoard().getCell(r, c);
                cell.setMine(cj.get("mine").getAsBoolean());
                cell.setRevealed(cj.get("revealed").getAsBoolean());
                cell.setFlagged(cj.get("flagged").getAsBoolean());
                cell.setQuestion(cj.get("question").getAsBoolean());
                cell.setAdjacentMines(cj.get("adjacentMines").getAsInt());
            }

            int elapsed = json.has("elapsed") ? json.get("elapsed").getAsInt() : 0;
            int flags = json.has("flags") ? json.get("flags").getAsInt() : 0;

            game.restoreGame(game.getBoard(), GameState.PLAYING, elapsed, flags);

            if (json.has("isCustom") && json.get("isCustom").getAsBoolean()) {
                isCustom = true;
                if (json.has("customRows")) customRows = json.get("customRows").getAsInt();
                if (json.has("customCols")) customCols = json.get("customCols").getAsInt();
                if (json.has("customMines")) customMines = json.get("customMines").getAsInt();
            } else {
                isCustom = false;
            }

            boardView.renderBoard();
            boardView.updateAllCells();
            mineCounter.setValue(game.getMineCounterDisplay());
            timerDisplay.setValue(elapsed);
            timerTimeline.play();

            saveDAO.delete(save.getId());
            showAlert("存档已加载");
        } catch (Exception e) {
            showAlert("加载失败: " + e.getMessage());
        }
    }

    private void showLeaderboard() {
        Stage dialog = new Stage();
        dialog.setTitle("排行榜");

        TabPane tabPane = new TabPane();
        for (Difficulty diff : Difficulty.values()) {
            Tab tab = new Tab(diff.getLabel());
            tab.setClosable(false);

            if (!DBConnection.isAvailable()) {
                tab.setContent(new Label("数据库未连接"));
                tabPane.getTabs().add(tab);
                continue;
            }

            List<GameRecord> records = recordDAO.getLeaderboard(diff.name(), 20);
            if (records.isEmpty()) {
                tab.setContent(new Label("暂无记录"));
            } else {
                TableView<GameRecord> table = new TableView<>();
                TableColumn<GameRecord, String> rankCol = new TableColumn<>("排名");
                rankCol.setCellValueFactory(data -> {
                    int idx = table.getItems().indexOf(data.getValue());
                    return new SimpleStringProperty(idx >= 0 ? String.valueOf(idx + 1) : "");
                });
                TableColumn<GameRecord, Integer> timeCol = new TableColumn<>("用时(秒)");
                timeCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getTimeSpent()).asObject());
                TableColumn<GameRecord, String> dateCol = new TableColumn<>("日期");
                dateCol.setCellValueFactory(data -> new SimpleStringProperty(
                    data.getValue().getPlayedAt() != null ? data.getValue().getPlayedAt().toString().substring(0, Math.min(16, data.getValue().getPlayedAt().toString().length())) : ""));
                TableColumn<GameRecord, Boolean> aiCol = new TableColumn<>("AI辅助");
                aiCol.setCellValueFactory(data -> new SimpleBooleanProperty(data.getValue().isAiUsed()).asObject());

                table.getColumns().addAll(rankCol, timeCol, dateCol, aiCol);
                for (int i = 0; i < records.size(); i++) {
                    table.getItems().add(records.get(i));
                }
                table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
                tab.setContent(table);
            }
            tabPane.getTabs().add(tab);
        }

        Scene scene = new Scene(tabPane, 500, 400);
        dialog.setScene(scene);
        dialog.show();
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private int parseInt(String s, int def) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; }
    }

    private int clamp(int val, int min, int max) { return Math.max(min, Math.min(max, val)); }
}
