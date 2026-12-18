package com.anu.racing.view;

import com.anu.racing.controller.GameController;
import com.anu.racing.model.Bike;
import com.anu.racing.model.SportsCar;
import com.anu.racing.model.Truck;
import com.anu.racing.model.Vehicle;
import com.anu.racing.modes.GameMode;
import com.anu.racing.modes.NormalRaceMode;
import com.anu.racing.modes.PolicePursuitMode;
import com.anu.racing.modes.ZombieSurvivalMode;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class MenuView {
    private final VBox root;

    public MenuView(Stage stage) {
        root = new VBox(22);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #141E30, #243B55);");

        Label title = new Label("overtake racing");
        title.setTextFill(Color.GOLD);
        title.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 38));

        Label subtitle = new Label("2D Split-Screen  •  Normal Race  •  Police Pursuit  •  Zombie Survival");
        subtitle.setTextFill(Color.LIGHTGRAY);
        subtitle.setFont(Font.font("System", FontWeight.NORMAL, 15));

        ComboBox<String> p1Combo = new ComboBox<>();
        p1Combo.getItems().addAll("GT Sports", "Armored Truck", "Superbike");
        p1Combo.setValue("GT Sports");

        ComboBox<String> p2Combo = new ComboBox<>();
        p2Combo.getItems().addAll("GT Sports", "Armored Truck", "Superbike");
        p2Combo.setValue("Armored Truck");

        VBox p1Box = createPlayerCard("PLAYER 1 (W A S D)", p1Combo);
        VBox p2Box = createPlayerCard("PLAYER 2 (ARROW KEYS)", p2Combo);

        HBox playersRow = new HBox(35, p1Box, p2Box);
        playersRow.setAlignment(Pos.CENTER);

        ComboBox<String> modeCombo = new ComboBox<>();
        modeCombo.getItems().addAll("Normal Race", "Police Pursuit", "Zombie Survival");
        modeCombo.setValue("Normal Race");
        modeCombo.setStyle("-fx-font-size: 14px;");

        ComboBox<String> trackCombo = new ComboBox<>();
        trackCombo.getItems().addAll("Grand Metro Circuit", "Neon Night City");
        trackCombo.setValue("Grand Metro Circuit");
        trackCombo.setStyle("-fx-font-size: 14px;");

        ComboBox<Integer> lapCombo = new ComboBox<>();
        lapCombo.getItems().addAll(1, 3, 5);
        lapCombo.setValue(3);
        lapCombo.setStyle("-fx-font-size: 14px;");

        HBox settingsRow = new HBox(16,
                styledLabel("Mode:"), modeCombo,
                styledLabel("Track:"), trackCombo,
                styledLabel("Laps:"), lapCombo);
        settingsRow.setAlignment(Pos.CENTER);
        settingsRow.setPadding(new Insets(14));
        settingsRow.setMaxWidth(840);
        settingsRow.setStyle("-fx-background-color: rgba(0,0,0,0.38); -fx-background-radius: 10;");

        Button startBtn = new Button("START RACE");
        startBtn.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-size: 20px; " +
                          "-fx-font-weight: bold; -fx-padding: 14 48; -fx-background-radius: 10; -fx-cursor: hand;");

        startBtn.setOnAction(e -> {
            Vehicle v1 = createVehicle(p1Combo.getValue());
            Vehicle v2 = createVehicle(p2Combo.getValue());
            GameMode mode = createMode(modeCombo.getValue());
            String trackTheme = trackCombo.getValue();
            int laps = lapCombo.getValue();

            GameController controller = new GameController(stage, v1, v2, mode, trackTheme, laps);
            controller.startGame();
        });

        root.getChildren().addAll(title, subtitle, playersRow, settingsRow, startBtn);
    }

    private VBox createPlayerCard(String headerText, ComboBox<String> combo) {
        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(20));
        card.setPrefWidth(360);
        card.setStyle("-fx-background-color: rgba(255,255,255,0.08); -fx-background-radius: 12; " +
                      "-fx-border-color: rgba(255,255,255,0.22); -fx-border-radius: 12;");

        Label header = new Label(headerText);
        header.setTextFill(Color.CYAN);
        header.setFont(Font.font("System", FontWeight.BOLD, 17));

        combo.setMaxWidth(Double.MAX_VALUE);
        combo.setStyle("-fx-font-size: 14px;");

        ProgressBar speedBar = new ProgressBar();
        ProgressBar accelBar = new ProgressBar();
        ProgressBar handlingBar = new ProgressBar();
        speedBar.setPrefWidth(310);
        accelBar.setPrefWidth(310);
        handlingBar.setPrefWidth(310);

        Label descLabel = new Label();
        descLabel.setTextFill(Color.GOLD);
        descLabel.setWrapText(true);
        descLabel.setFont(Font.font("System", 12));

        Runnable updateStats = () -> {
            Vehicle v = createVehicle(combo.getValue());
            speedBar.setProgress(v.getMaxSpeed() / 500.0);
            accelBar.setProgress(v.getAcceleration() / 400.0);
            handlingBar.setProgress(v.getHandling() / 250.0);
            descLabel.setText(v.getSpecialDescription());
        };
        updateStats.run();
        combo.setOnAction(e -> updateStats.run());

        card.getChildren().addAll(
                header, combo,
                styledLabel("Top Speed:"), speedBar,
                styledLabel("Acceleration:"), accelBar,
                styledLabel("Handling:"), handlingBar,
                descLabel
        );
        return card;
    }

    private Label styledLabel(String text) {
        Label l = new Label(text);
        l.setTextFill(Color.WHITE);
        l.setFont(Font.font("System", FontWeight.BOLD, 13));
        return l;
    }

    private Vehicle createVehicle(String name) {
        if ("Armored Truck".equals(name)) {
            return new Truck();
        } else if ("Superbike".equals(name)) {
            return new Bike();
        } else {
            return new SportsCar();
        }
    }

    private GameMode createMode(String name) {
        if ("Police Pursuit".equals(name)) {
            return new PolicePursuitMode();
        } else if ("Zombie Survival".equals(name)) {
            return new ZombieSurvivalMode();
        } else {
            return new NormalRaceMode();
        }
    }

    public Parent getRoot() {
        return root;
    }
}
