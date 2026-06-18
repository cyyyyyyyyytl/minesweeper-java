package com.minesweeper;

import com.minesweeper.db.DBConnection;
import com.minesweeper.db.DBInitializer;
import com.minesweeper.ui.MainController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        DBConnection.init();
        DBInitializer.initialize();

        MainController controller = new MainController(primaryStage);
        Scene scene = controller.createScene();

        primaryStage.setTitle("扫雷 - JavaFX");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.minWidthProperty().set(600);
        primaryStage.minHeightProperty().set(400);
        primaryStage.show();
    }

    @Override
    public void stop() {
        DBConnection.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
