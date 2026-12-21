package com.anu.racing.controller;

import com.anu.racing.model.Track;
import com.anu.racing.model.TrackObject;
import com.anu.racing.model.Vehicle;
import com.anu.racing.modes.GameMode;
import com.anu.racing.view.MenuView;
import com.anu.racing.view.SplitScreenRenderer;
import javafx.animation.AnimationTimer;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

import java.util.HashSet;
import java.util.Set;

public class GameController {
    private final Stage stage;
    private final Vehicle p1;
    private final Vehicle p2;
    private final GameMode gameMode;
    private final Track track;
    private final int totalLaps;

    private final SplitScreenRenderer renderer = new SplitScreenRenderer();
    private final Set<KeyCode> activeKeys = new HashSet<>();

    private AnimationTimer gameLoop;
    private double elapsedTime = 0;
    private double countdown = 4.0;
    private boolean finished = false;
    private boolean paused = false;
    private VBox pauseOverlay;

    public GameController(Stage stage, Vehicle p1, Vehicle p2, GameMode gameMode, String trackTheme, int totalLaps) {
        this.stage = stage;
        this.p1 = p1;
        this.p2 = p2;
        this.gameMode = gameMode;
        this.track = new Track(trackTheme);
        this.totalLaps = totalLaps;
    }

    public void startGame() {
        gameMode.init(track, p1, p2, totalLaps);
        elapsedTime = 0;
        countdown = 4.0;
        finished = false;
        paused = false;
        activeKeys.clear();

        Canvas leftCanvas = new Canvas(618, 740);
        Canvas rightCanvas = new Canvas(618, 740);

        HBox splitBox = new HBox(4, leftCanvas, rightCanvas);
        splitBox.setStyle("-fx-background-color: #111111;");

        StackPane root = new StackPane(splitBox);
        pauseOverlay = buildPauseOverlay(root);

        Scene raceScene = new Scene(root, 1240, 740);

        raceScene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE && !finished) {
                togglePause(root);
                e.consume();
                return;
            }
            activeKeys.add(e.getCode());
        });

        raceScene.setOnKeyReleased(e -> activeKeys.remove(e.getCode()));

        stage.setScene(raceScene);

        gameLoop = new AnimationTimer() {
            private long lastNano = 0;

            @Override
            public void handle(long now) {
                if (lastNano == 0) {
                    lastNano = now;
                    return;
                }
                double dt = Math.min(0.05, (now - lastNano) / 1e9);
                lastNano = now;

                if (!finished && !paused) {
                    update(dt, root);
                }

                renderer.renderViewport(leftCanvas.getGraphicsContext2D(), 618, 740,
                        track, p1, p2, gameMode, "Player 1 (WASD)", elapsedTime, countdown, paused);
                renderer.renderViewport(rightCanvas.getGraphicsContext2D(), 618, 740,
                        track, p2, p1, gameMode, "Player 2 (Arrows)", elapsedTime, countdown, paused);
            }
        };
        gameLoop.start();
    }

    private void togglePause(StackPane root) {
        paused = !paused;
        activeKeys.clear();
        if (paused) {
            if (!root.getChildren().contains(pauseOverlay)) {
                root.getChildren().add(pauseOverlay);
            }
        } else {
            root.getChildren().remove(pauseOverlay);
        }
    }

    private VBox buildPauseOverlay(StackPane root) {
        VBox box = new VBox(18);
        box.setAlignment(Pos.CENTER);
        box.setMaxWidth(440);
        box.setMaxHeight(260);
        box.setStyle("-fx-background-color: rgba(14, 20, 32, 0.95); -fx-background-radius: 16; " +
                     "-fx-border-color: #00E5FF; -fx-border-width: 3; -fx-border-radius: 16; -fx-padding: 30;");

        Label title = new Label("RACE PAUSED");
        title.setTextFill(Color.GOLD);
        title.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 28));

        Label hint = new Label("Press ESC or choose an option below:");
        hint.setTextFill(Color.LIGHTGRAY);
        hint.setFont(Font.font("System", FontWeight.NORMAL, 14));

        Button continueBtn = new Button("Continue Race");
        continueBtn.setPrefWidth(220);
        continueBtn.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold; " +
                             "-fx-font-size: 15; -fx-padding: 10 24; -fx-background-radius: 8; -fx-cursor: hand;");
        continueBtn.setOnAction(e -> togglePause(root));

        Button exitBtn = new Button("Exit to Main Menu");
        exitBtn.setPrefWidth(220);
        exitBtn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-weight: bold; " +
                         "-fx-font-size: 15; -fx-padding: 10 24; -fx-background-radius: 8; -fx-cursor: hand;");
        exitBtn.setOnAction(e -> {
            if (gameLoop != null) {
                gameLoop.stop();
            }
            MenuView menu = new MenuView(stage);
            stage.setScene(new Scene(menu.getRoot(), 1240, 740));
        });

        box.getChildren().addAll(title, hint, continueBtn, exitBtn);
        return box;
    }

    private void update(double dt, StackPane root) {
        if (countdown > 0) {
            countdown = Math.max(0, countdown - dt);
            if (countdown > 1.0) return;
        }

        elapsedTime += dt;

        p1.update(dt,
                activeKeys.contains(KeyCode.W),
                activeKeys.contains(KeyCode.S),
                activeKeys.contains(KeyCode.A),
                activeKeys.contains(KeyCode.D),
                track);

        p2.update(dt,
                activeKeys.contains(KeyCode.UP),
                activeKeys.contains(KeyCode.DOWN),
                activeKeys.contains(KeyCode.LEFT),
                activeKeys.contains(KeyCode.RIGHT),
                track);

        Vehicle.resolvePlayerCollision(p1, p2, track);

        for (TrackObject obj : track.getTrackObjects()) {
            obj.update(dt);
            if (obj.checkCollision(p1)) obj.applyEffect(p1);
            if (obj.checkCollision(p2)) obj.applyEffect(p2);
        }

        gameMode.update(dt, track, p1, p2);

        if (gameMode.isGameOver()) {
            finished = true;
            gameLoop.stop();
            showWinnerOverlay(root);
        }
    }

    private void showWinnerOverlay(StackPane root) {
        VBox popup = new VBox(18);
        popup.setAlignment(Pos.CENTER);
        popup.setMaxWidth(580);
        popup.setMaxHeight(290);
        popup.setStyle("-fx-background-color: rgba(16, 22, 34, 0.96); -fx-background-radius: 16; " +
                       "-fx-border-color: gold; -fx-border-width: 3; -fx-border-radius: 16; -fx-padding: 30;");

        Label title = new Label("MATCH FINISHED!");
        title.setTextFill(Color.GOLD);
        title.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 28));

        Label details = new Label(gameMode.getWinnerText(elapsedTime));
        details.setTextFill(Color.WHITE);
        details.setFont(Font.font("System", FontWeight.BOLD, 16));
        details.setTextAlignment(TextAlignment.CENTER);
        details.setWrapText(true);

        Button restartBtn = new Button("Restart Match");
        restartBtn.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14; -fx-padding: 10 22;");
        restartBtn.setOnAction(e -> startGame());

        Button menuBtn = new Button("Back to Menu");
        menuBtn.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14; -fx-padding: 10 22;");
        menuBtn.setOnAction(e -> {
            MenuView menu = new MenuView(stage);
            stage.setScene(new Scene(menu.getRoot(), 1240, 740));
        });

        HBox buttons = new HBox(15, restartBtn, menuBtn);
        buttons.setAlignment(Pos.CENTER);

        popup.getChildren().addAll(title, details, buttons);
        root.getChildren().add(popup);
    }
}
