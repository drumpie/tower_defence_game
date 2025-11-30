/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.prolab1_2.ui;
import com.mycompany.prolab1_2.model.AntivirusNode;
import com.mycompany.prolab1_2.model.Enemy;
import com.mycompany.prolab1_2.model.FirewallGateway;
import com.mycompany.prolab1_2.model.GameEngine;
import com.mycompany.prolab1_2.model.IntrusionDetectionSystem;
import com.mycompany.prolab1_2.model.Player;
import com.mycompany.prolab1_2.model.RansomwareAttack;
import com.mycompany.prolab1_2.model.Tower;
import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/**
 *
 * @author cenkk
 */

public class GameView {

    private static final double WIDTH = 1000;
    private static final double HEIGHT = 600;

    private static class TowerSpot {
        double x;
        double y;
        boolean occupied;

        TowerSpot(double x, double y) {
            this.x = x;
            this.y = y;
            this.occupied = false;
        }
    }

    private enum SelectedTowerType { ANTIVIRUS, FIREWALL, IDS }

    private final GameEngine gameEngine;
    private final Canvas canvas;
    private final Label healthLabel;
    private final Label moneyLabel;
    private final Label waveLabel;
    private final Label selectedTowerLabel;

    private final Button antivirusButton;
    private final Button firewallButton;
    private final Button idsButton;

    private AnimationTimer timer;

    private SelectedTowerType selectedTowerType = null;

    private TowerSpot[] towerSpots;

    public GameView() {
        this.gameEngine = new GameEngine();
        this.canvas = new Canvas(WIDTH, HEIGHT);

        this.healthLabel = new Label();
        this.moneyLabel = new Label();
        this.waveLabel = new Label();
        this.selectedTowerLabel = new Label("Seçili kule: Yok");

        this.antivirusButton = new Button("Antivirus Kulesi (Okçu)");
        this.firewallButton = new Button("Firewall Kulesi (Topçu)");
        this.idsButton = new Button("IDS Kulesi (Buz)");

        initTowerSpots();
        initButtonActions();
        initCanvasClickHandling();

        updateHudLabels();
        updateTowerButtons();
    }

    private void initTowerSpots() {
        towerSpots = new TowerSpot[] {
                new TowerSpot(200, GameEngine.PATH_START_Y - 60),
                new TowerSpot(350, GameEngine.PATH_START_Y - 60),
                new TowerSpot(500, GameEngine.PATH_START_Y - 60),
                new TowerSpot(650, GameEngine.PATH_START_Y - 60),

                new TowerSpot(200, GameEngine.PATH_START_Y + 60),
                new TowerSpot(350, GameEngine.PATH_START_Y + 60),
                new TowerSpot(500, GameEngine.PATH_START_Y + 60),
                new TowerSpot(650, GameEngine.PATH_START_Y + 60)
        };
    }

    private void initButtonActions() {
        antivirusButton.setOnAction(e -> {
            selectedTowerType = SelectedTowerType.ANTIVIRUS;
            selectedTowerLabel.setText("Seçili kule: Antivirus (Okçu)");
        });

        firewallButton.setOnAction(e -> {
            selectedTowerType = SelectedTowerType.FIREWALL;
            selectedTowerLabel.setText("Seçili kule: Firewall (Topçu)");
        });

        idsButton.setOnAction(e -> {
            selectedTowerType = SelectedTowerType.IDS;
            selectedTowerLabel.setText("Seçili kule: IDS (Buz)");
        });
    }

    private void initCanvasClickHandling() {
        canvas.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> {
            if (selectedTowerType == null) {
                return;
            }

            double mouseX = event.getX();
            double mouseY = event.getY();

            TowerSpot bestSpot = null;
            double bestDist = Double.MAX_VALUE;
            double maxDistance = 30.0;

            for (TowerSpot spot : towerSpots) {
                if (spot.occupied) continue;

                double dx = mouseX - spot.x;
                double dy = mouseY - spot.y;
                double dist = Math.sqrt(dx * dx + dy * dy);

                if (dist < bestDist && dist <= maxDistance) {
                    bestDist = dist;
                    bestSpot = spot;
                }
            }

            if (bestSpot == null) {
                return;
            }

            boolean built = false;
            switch (selectedTowerType) {
                case ANTIVIRUS:
                    built = gameEngine.buildAntivirusNode(bestSpot.x, bestSpot.y);
                    break;
                case FIREWALL:
                    built = gameEngine.buildFirewallGateway(bestSpot.x, bestSpot.y);
                    break;
                case IDS:
                    built = gameEngine.buildIntrusionDetectionSystem(bestSpot.x, bestSpot.y);
                    break;
            }

            if (built) {
                bestSpot.occupied = true;
                updateHudLabels();
                updateTowerButtons();
            }
        });
    }

    public Scene createScene() {
        BorderPane root = new BorderPane();

        HBox topBar = new HBox(30, healthLabel, moneyLabel, waveLabel);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(10));
        topBar.setStyle("-fx-background-color: #dddddd; -fx-font-size: 16px;");

        HBox buttonsBox = new HBox(20, antivirusButton, firewallButton, idsButton);
        buttonsBox.setAlignment(Pos.CENTER_LEFT);

        VBox bottomBox = new VBox(5, buttonsBox, selectedTowerLabel);
        bottomBox.setPadding(new Insets(10));
        bottomBox.setStyle("-fx-background-color: #eeeeee;");

        root.setTop(topBar);
        root.setCenter(canvas);
        root.setBottom(bottomBox);

        Scene scene = new Scene(root, WIDTH, HEIGHT);

        startGameLoop();

        return scene;
    }

    private void startGameLoop() {
        GraphicsContext gc = canvas.getGraphicsContext2D();

        timer = new AnimationTimer() {
            private long lastTime = -1;

            @Override
            public void handle(long now) {
                if (lastTime < 0) {
                    lastTime = now;
                    return;
                }
                double deltaSeconds = (now - lastTime) / 1_000_000_000.0;
                lastTime = now;

                gameEngine.update(deltaSeconds);
                updateHudLabels();
                updateTowerButtons();
                render(gc);

                if (gameEngine.isGameOver()) {
                    stop();
                    render(gc);
                }
            }
        };
        timer.start();
    }

    private void updateHudLabels() {
        Player player = gameEngine.getPlayer();
        healthLabel.setText("Can: " + player.getHealth());
        moneyLabel.setText("Para: " + player.getMoney());
        waveLabel.setText("Dalga: " + gameEngine.getWaveManager().getCurrentWaveNumber()
                + "/" + gameEngine.getWaveManager().getTotalWaveCount());
    }

    private void updateTowerButtons() {
        Player player = gameEngine.getPlayer();

        int antivirusCost = new AntivirusNode(0, 0).getCost();
        int firewallCost = new FirewallGateway(0, 0).getCost();
        int idsCost = new IntrusionDetectionSystem(0, 0).getCost();

        antivirusButton.setDisable(player.getMoney() < antivirusCost);
        firewallButton.setDisable(player.getMoney() < firewallCost);
        idsButton.setDisable(player.getMoney() < idsCost);
    }

    private void render(GraphicsContext gc) {
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, WIDTH, HEIGHT);

        gc.setFill(Color.LIGHTGRAY);
        gc.fillRect(0, GameEngine.PATH_START_Y - 20,
                GameEngine.PATH_END_X, 40);

        gc.setFill(Color.DARKBLUE);
        gc.fillRect(GameEngine.PATH_END_X, GameEngine.PATH_START_Y - 30,
                40, 60);

        drawTowerSpots(gc);

        for (Tower t : gameEngine.getTowers()) {
            drawTower(gc, t);
        }

        for (Enemy e : gameEngine.getEnemies()) {
            drawEnemy(gc, e);
        }

        if (gameEngine.isGameOver()) {
            gc.setFill(Color.rgb(0, 0, 0, 0.6));
            gc.fillRect(0, 0, WIDTH, HEIGHT);

            gc.setFill(Color.WHITE);
            gc.setFont(new javafx.scene.text.Font(32));

            String msg = gameEngine.isPlayerWon() ? "Kazandınız!" : "Kaybettiniz!";
            gc.fillText(msg, WIDTH / 2 - 100, HEIGHT / 2);
        }
    }

    private void drawTowerSpots(GraphicsContext gc) {
        for (TowerSpot spot : towerSpots) {
            if (spot.occupied) {
                gc.setFill(Color.DARKGRAY);
                gc.fillOval(spot.x - 12, spot.y - 12, 24, 24);
            } else {
                gc.setStroke(Color.GREEN);
                gc.setLineWidth(2);
                gc.strokeOval(spot.x - 12, spot.y - 12, 24, 24);
            }
        }
    }

    private void drawTower(GraphicsContext gc, Tower t) {
        double x = t.getX();
        double y = t.getY();

        if (t instanceof AntivirusNode) {
            gc.setFill(Color.DARKGREEN);
        } else if (t instanceof FirewallGateway) {
            gc.setFill(Color.ORANGE);
        } else if (t instanceof IntrusionDetectionSystem) {
            gc.setFill(Color.CYAN);
        } else {
            gc.setFill(Color.GRAY);
        }

        gc.fillRect(x - 12, y - 12, 24, 24);
    }

    private void drawEnemy(GraphicsContext gc, Enemy e) {
        double ex = e.getX();
        double ey = e.getY();

        Color bodyColor;
        if (e instanceof RansomwareAttack) {
            bodyColor = Color.PURPLE;      // zırhlı düşman
        } else if (e.isFlying()) {
            bodyColor = Color.ORANGE;      // uçan düşman
        } else {
            bodyColor = Color.RED;         // standart
        }

        if (e.isSlowed()) {
            bodyColor = Color.CYAN;        // buz etkisinde mavi ton
        }

        gc.setFill(bodyColor);
        gc.fillOval(ex - 10, ey - 10, 20, 20);

        double barWidth = 30;
        double barHeight = 4;
        double ratio = e.getCurrentHealth() / e.getMaxHealth();
        double bx = ex - barWidth / 2;
        double by = ey - 18;

        gc.setFill(Color.DARKGRAY);
        gc.fillRect(bx, by, barWidth, barHeight);

        gc.setFill(Color.LIMEGREEN);
        gc.fillRect(bx, by, barWidth * ratio, barHeight);
    }
}