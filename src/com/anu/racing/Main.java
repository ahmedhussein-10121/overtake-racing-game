package com.anu.racing;

import com.anu.racing.view.MenuView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        MenuView menuView = new MenuView(primaryStage);
        Scene scene = new Scene(menuView.getRoot(), 1240, 740);
        primaryStage.setTitle("overtake racing)");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
