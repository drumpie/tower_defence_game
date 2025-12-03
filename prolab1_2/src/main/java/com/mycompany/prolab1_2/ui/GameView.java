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
import com.mycompany.prolab1_2.model.Path2D;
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
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.stage.Stage;

import java.util.*;

/**
 *
 * @author cenkk
 */

public class GameView {

    // Tasarım çözünürlüğü (oyun koordinat sistemi)
    private static final double DESIGN_WIDTH = 1000;
    private static final double DESIGN_HEIGHT = 600;

    private static class TowerSpot {
        double x;
        double y;
        boolean occupied;
        Tower tower; // bu noktadaki kule (varsa)

        TowerSpot(double x, double y) {
            this.x = x;
            this.y = y;
            this.occupied = false;
            this.tower = null;
        }
    }

    private static class GoldPopup {
        double x;
        double y;
        String text;
        double life; // saniye

        GoldPopup(double x, double y, String text) {
            this.x = x;
            this.y = y;
            this.text = text;
            this.life = 1.0; // 1 saniye
        }
    }

    private enum SelectedTowerType { ANTIVIRUS, FIREWALL, IDS }

    private GameEngine gameEngine;
    private final Canvas canvas;
    private final Label healthLabel;
    private final Label moneyLabel;
    private final Label waveLabel;
    private final Label selectedTowerLabel;
    private final Label towerInfoLabel;

    private final Button antivirusButton;
    private final Button firewallButton;
    private final Button idsButton;
    private final Button restartButton;      // ortadaki overlay buton
    private final Button backToMenuButton;   // alt barda sağ köşe

    private AnimationTimer timer;

    private SelectedTowerType selectedTowerType = null;
    private Tower selectedTowerInfo = null; // menzil + bilgi için seçilen kule

    private TowerSpot[] towerSpots;

    // Görseller
    private Image backgroundImage;
    private Image baseImage;
    private Image enemyMalwareImage;
    private Image enemyRansomwareImage;
    private Image enemyBotnetImage;
    private Image towerAntivirusImage;
    private Image towerFirewallImage;
    private Image towerIdsImage;

    // Dalga başlangıç animasyonu için
    private int currentWaveForAnnounce;
    private double waveAnnouncementTimer = 0.0; // saniye

    // Para popup sistemi
    private final List<GoldPopup> goldPopups = new ArrayList<>();
    // Bir önceki framedeki düşman listesi
    private final Set<Enemy> previousEnemies = new HashSet<>();

    public GameView() {
        this.gameEngine = new GameEngine();
        this.canvas = new Canvas(DESIGN_WIDTH, DESIGN_HEIGHT);

        this.healthLabel = new Label();
        this.moneyLabel = new Label();
        this.waveLabel = new Label();
        this.selectedTowerLabel = new Label("Seçili kule: Yok");
        this.towerInfoLabel = new Label("Kule bilgisi: yok");

        this.antivirusButton = new Button("Antivirus (50)");
        this.firewallButton = new Button("Firewall (75)");
        this.idsButton = new Button("IDS (70)");
        this.restartButton = new Button("Yeniden Başlat");
        this.backToMenuButton = new Button("Ana Menüye Dön");

        // CSS sınıfları
        healthLabel.getStyleClass().add("hud-label");
        moneyLabel.getStyleClass().add("hud-label");
        waveLabel.getStyleClass().add("hud-label");
        selectedTowerLabel.getStyleClass().add("info-label");
        towerInfoLabel.getStyleClass().add("info-label");

        antivirusButton.getStyleClass().add("primary-button");
        firewallButton.getStyleClass().add("primary-button");
        idsButton.getStyleClass().add("primary-button");

        restartButton.getStyleClass().add("primary-button");
        backToMenuButton.getStyleClass().add("secondary-button");

        loadImages();
        initTowerSpots();
        initButtonActions();
        initCanvasClickHandling();

        this.currentWaveForAnnounce = gameEngine.getWaveManager().getCurrentWaveNumber();

        updateHudLabels();
        updateTowerButtons();
        updateTowerInfoLabel();
    }

    /**
     * Arka plan, base ve ikon görsellerini yükler (varsalar).
     */
    private void loadImages() {
        try {
            var bgStream = getClass().getResourceAsStream("/com/mycompany/prolab1_2/ui/background.png");
            if (bgStream != null) {
                backgroundImage = new Image(bgStream);
            }
        } catch (Exception e) {
            backgroundImage = null;
        }

        // Base resmi
        try {
            var baseStream = getClass().getResourceAsStream("/com/mycompany/prolab1_2/ui/base.png");
            if (baseStream != null) {
                baseImage = new Image(baseStream);
            }
        } catch (Exception ignored) {}

        try {
            var s1 = getClass().getResourceAsStream("/com/mycompany/prolab1_2/ui/enemy_malware.png");
            if (s1 != null) enemyMalwareImage = new Image(s1);
        } catch (Exception ignored) {}

        try {
            var s2 = getClass().getResourceAsStream("/com/mycompany/prolab1_2/ui/enemy_ransomware.png");
            if (s2 != null) enemyRansomwareImage = new Image(s2);
        } catch (Exception ignored) {}

        try {
            var s3 = getClass().getResourceAsStream("/com/mycompany/prolab1_2/ui/enemy_botnet.png");
            if (s3 != null) enemyBotnetImage = new Image(s3);
        } catch (Exception ignored) {}

        try {
            var t1 = getClass().getResourceAsStream("/com/mycompany/prolab1_2/ui/tower_antivirus.png");
            if (t1 != null) towerAntivirusImage = new Image(t1);
        } catch (Exception ignored) {}

        try {
            var t2 = getClass().getResourceAsStream("/com/mycompany/prolab1_2/ui/tower_firewall.png");
            if (t2 != null) towerFirewallImage = new Image(t2);
        } catch (Exception ignored) {}

        try {
            var t3 = getClass().getResourceAsStream("/com/mycompany/prolab1_2/ui/tower_ids.png");
            if (t3 != null) towerIdsImage = new Image(t3);
        } catch (Exception ignored) {}
    }

    private void initTowerSpots() {
        towerSpots = new TowerSpot[] {
                new TowerSpot(120, 250),
                new TowerSpot(260, 250),
                new TowerSpot(360, 250),
                new TowerSpot(340, 360),
                new TowerSpot(460, 360),
                new TowerSpot(520, 410),
                new TowerSpot(650, 410),
                new TowerSpot(760, 410)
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

        restartButton.setOnAction(e -> resetGame());

        backToMenuButton.setOnAction(e -> goBackToMainMenu());
    }

    /**
     * "Ana Menüye Dön" için sahneyi yeniden menüye çevirir.
     */
    private void goBackToMainMenu() {
        Scene scene = canvas.getScene();
        if (scene == null) return;
        Stage stage = (Stage) scene.getWindow();
        if (stage == null) return;

        MainMenuView menu = new MainMenuView();

        Scene menuScene = menu.createScene(
                () -> {
                    GameView newGame = new GameView();
                    stage.setScene(newGame.createScene());
                },
                stage::close
        );

        stage.setScene(menuScene);
    }

    private void initCanvasClickHandling() {
        canvas.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> {
            double[] world = screenToWorld(event.getX(), event.getY());
            double mouseX = world[0];
            double mouseY = world[1];

            double maxDistance = 30.0;

            TowerSpot clickedOccupied = null;
            double bestOccDist = Double.MAX_VALUE;

            TowerSpot clickedEmpty = null;
            double bestEmptyDist = Double.MAX_VALUE;

            for (TowerSpot spot : towerSpots) {
                double dx = mouseX - spot.x;
                double dy = mouseY - spot.y;
                double dist = Math.sqrt(dx * dx + dy * dy);
                if (dist > maxDistance) continue;

                if (spot.occupied) {
                    if (dist < bestOccDist) {
                        bestOccDist = dist;
                        clickedOccupied = spot;
                    }
                } else {
                    if (dist < bestEmptyDist) {
                        bestEmptyDist = dist;
                        clickedEmpty = spot;
                    }
                }
            }

            if (clickedOccupied != null && clickedOccupied.tower != null) {
                selectedTowerInfo = clickedOccupied.tower;
                updateTowerInfoLabel();
                return;
            }

            if (selectedTowerType == null) {
                return;
            }

            if (clickedEmpty != null) {
                boolean built = false;

                switch (selectedTowerType) {
                    case ANTIVIRUS ->
                            built = gameEngine.buildAntivirusNode(clickedEmpty.x, clickedEmpty.y);
                    case FIREWALL ->
                            built = gameEngine.buildFirewallGateway(clickedEmpty.x, clickedEmpty.y);
                    case IDS ->
                            built = gameEngine.buildIntrusionDetectionSystem(clickedEmpty.x, clickedEmpty.y);
                }

                if (built) {
                    Tower lastTower = null;
                    if (!gameEngine.getTowers().isEmpty()) {
                        lastTower = gameEngine.getTowers().get(gameEngine.getTowers().size() - 1);
                    }

                    clickedEmpty.occupied = true;
                    clickedEmpty.tower = lastTower;
                    selectedTowerInfo = lastTower;

                    updateHudLabels();
                    updateTowerButtons();
                    updateTowerInfoLabel();
                }
            }
        });
    }

    public Scene createScene() {
        BorderPane root = new BorderPane();

        HBox topBar = new HBox(30, healthLabel, moneyLabel, waveLabel);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(10));
        topBar.getStyleClass().add("top-bar");

        FlowPane buttonsPane = new FlowPane(10, 10, antivirusButton, firewallButton, idsButton);
        buttonsPane.setPadding(new Insets(5));
        buttonsPane.setPrefWrapLength(600);
        buttonsPane.setAlignment(Pos.CENTER_LEFT);
        buttonsPane.getStyleClass().add("bottom-buttons");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox firstRow = new HBox(10, buttonsPane, spacer, backToMenuButton);
        firstRow.setAlignment(Pos.CENTER_LEFT);

        VBox bottomBox = new VBox(5, firstRow, selectedTowerLabel, towerInfoLabel);
        bottomBox.setPadding(new Insets(10));
        bottomBox.getStyleClass().add("bottom-bar");

        StackPane gamePane = new StackPane(canvas);
        gamePane.setStyle("-fx-background-color: #000000;");

        canvas.widthProperty().bind(gamePane.widthProperty());
        canvas.heightProperty().bind(gamePane.heightProperty());

        // Restart butonunu oyun alanının ortasına ekliyoruz (başta gizli)
        restartButton.setVisible(false);
        restartButton.setManaged(false);
        StackPane.setAlignment(restartButton, Pos.CENTER);
        StackPane.setMargin(restartButton, new Insets(80, 0, 0, 0)); // yazının biraz altında
        gamePane.getChildren().add(restartButton);

        root.setTop(topBar);
        root.setCenter(gamePane);
        root.setBottom(bottomBox);

        Scene scene = new Scene(root, DESIGN_WIDTH, DESIGN_HEIGHT);
        scene.getStylesheets().add(
                getClass().getResource("/com/mycompany/prolab1_2/ui/styles.css").toExternalForm()
        );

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

                // Para popup: önce düşman ölümlerini yakala, sonra popup’ları güncelle
                detectEnemyDeathsAndSpawnPopups();
                updateGoldPopups(deltaSeconds);

                if (!gameEngine.isGameOver()) {
                    int waveNow = gameEngine.getWaveManager().getCurrentWaveNumber();
                    if (waveNow != currentWaveForAnnounce) {
                        currentWaveForAnnounce = waveNow;
                        waveAnnouncementTimer = 2.0;
                    }
                }

                if (waveAnnouncementTimer > 0) {
                    waveAnnouncementTimer -= deltaSeconds;
                    if (waveAnnouncementTimer < 0) waveAnnouncementTimer = 0;
                }

                render(gc);

                if (gameEngine.isGameOver()) {
                    // Oyun bittiğinde restart butonunu ortaya çıkar
                    restartButton.setVisible(true);
                    restartButton.setManaged(true);
                    stop();
                    render(gc);
                }
            }
        };
        timer.start();
    }

    private void resetGame() {
        if (timer != null) {
            timer.stop();
        }
        this.gameEngine = new GameEngine();
        initTowerSpots();
        selectedTowerType = null;
        selectedTowerInfo = null;
        selectedTowerLabel.setText("Seçili kule: Yok");
        updateTowerInfoLabel();
        updateHudLabels();
        updateTowerButtons();

        // Restart butonunu tekrar gizle
        restartButton.setVisible(false);
        restartButton.setManaged(false);

        // Para popup verisini sıfırla
        goldPopups.clear();
        previousEnemies.clear();

        this.currentWaveForAnnounce = gameEngine.getWaveManager().getCurrentWaveNumber();
        this.waveAnnouncementTimer = 0.0;
        startGameLoop();
    }

    private void updateHudLabels() {
        Player player = gameEngine.getPlayer();
        healthLabel.setText("Can: " + player.getHealth());
        waveLabel.setText("Dalga: " + gameEngine.getWaveManager().getCurrentWaveNumber()
                + "/" + gameEngine.getWaveManager().getTotalWaveCount());
        moneyLabel.setText("Para: " + player.getMoney());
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

    private void updateTowerInfoLabel() {
        if (selectedTowerInfo == null) {
            towerInfoLabel.setText("Kule bilgisi: yok");
            return;
        }

        String type;
        String special;

        if (selectedTowerInfo instanceof AntivirusNode) {
            type = "Antivirus (Okçu)";
            special = "Zırhlıya %50 az hasar";
        } else if (selectedTowerInfo instanceof FirewallGateway) {
            type = "Firewall (Topçu)";
            special = "Uçamayanlara alan hasarı";
        } else if (selectedTowerInfo instanceof IntrusionDetectionSystem) {
            type = "IDS (Buz)";
            special = "3 sn %50 yavaşlatma";
        } else {
            type = "Bilinmeyen kule";
            special = "-";
        }

        towerInfoLabel.setText(String.format(
                "Kule: %s | Hasar: %.0f | Atış hızı: %.1f sn | Menzil: %.0f | Özel: %s",
                type,
                selectedTowerInfo.getBaseDamage(),
                selectedTowerInfo.getFireCooldown(),
                selectedTowerInfo.getRange(),
                special
        ));
    }

    /**
     * Bir önceki framedeki düşmanlar ile şu anki düşmanları karşılaştırarak
     * bu karede "kaybolan" ve ölmüş olanlar için para popup'ı üretir.
     */
    private void detectEnemyDeathsAndSpawnPopups() {
        List<Enemy> currentEnemies = gameEngine.getEnemies();

        // Önceki framedeki her düşmana bak: şu an listede yoksa -> bu karede kaybolmuş
        Iterator<Enemy> it = previousEnemies.iterator();
        while (it.hasNext()) {
            Enemy oldEnemy = it.next();
            if (!currentEnemies.contains(oldEnemy)) {
                // Bu düşman artık sahnede yok; eğer ölerek gittiyse popup oluştur
                if (oldEnemy.isDead()) {
                    int reward;
                    try {
                        reward = oldEnemy.getReward();
                    } catch (Exception ex) {
                        // Güvenlik için, tipine göre varsayılan
                        if (oldEnemy instanceof RansomwareAttack) {
                            reward = 20;
                        } else if (oldEnemy.isFlying()) {
                            reward = 15;
                        } else {
                            reward = 10;
                        }
                    }
                    if (reward > 0) {
                        goldPopups.add(
                                new GoldPopup(oldEnemy.getX(), oldEnemy.getY() - 10, "+" + reward)
                        );
                    }
                }
                // Bu enemy artık önceki setten de silinir
                it.remove();
            }
        }

        // Şimdiki düşmanları sonraki kare için previousEnemies'e kaydet
        previousEnemies.addAll(currentEnemies);
    }

    private void updateGoldPopups(double deltaSeconds) {
        Iterator<GoldPopup> it = goldPopups.iterator();
        while (it.hasNext()) {
            GoldPopup p = it.next();
            p.life -= deltaSeconds;
            p.y -= 30 * deltaSeconds; // yukarı doğru hafif kay
            if (p.life <= 0) {
                it.remove();
            }
        }
    }

    private double[] screenToWorld(double sx, double sy) {
        double canvasW = canvas.getWidth();
        double canvasH = canvas.getHeight();

        double scale = Math.min(canvasW / DESIGN_WIDTH, canvasH / DESIGN_HEIGHT);
        double offsetX = (canvasW - DESIGN_WIDTH * scale) / 2.0;
        double offsetY = (canvasH - DESIGN_HEIGHT * scale) / 2.0;

        double x = (sx - offsetX) / scale;
        double y = (sy - offsetY) / scale;

        return new double[]{x, y};
    }

    private void render(GraphicsContext gc) {
        double canvasW = canvas.getWidth();
        double canvasH = canvas.getHeight();

        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, canvasW, canvasH);

        double scale = Math.min(canvasW / DESIGN_WIDTH, canvasH / DESIGN_HEIGHT);
        double offsetX = (canvasW - DESIGN_WIDTH * scale) / 2.0;
        double offsetY = (canvasH - DESIGN_HEIGHT * scale) / 2.0;

        gc.save();
        gc.translate(offsetX, offsetY);
        gc.scale(scale, scale);

        if (backgroundImage != null) {
            gc.drawImage(backgroundImage, 0, 0, DESIGN_WIDTH, DESIGN_HEIGHT);
        } else {
            gc.setFill(Color.web("#555555"));
            gc.fillRect(0, 0, DESIGN_WIDTH, DESIGN_HEIGHT);
        }

        drawBackgroundGrid(gc);
        drawPath(gc);

        if (baseImage != null) {
            double baseW = 60;
            double baseH = 60;
            gc.drawImage(baseImage, GameEngine.PATH_END_X - 10, 430, baseW, baseH);
        } else {
            gc.setFill(Color.DARKBLUE);
            gc.fillRect(GameEngine.PATH_END_X, 430, 40, 60);
        }

        drawTowerSpots(gc);

        for (Tower t : gameEngine.getTowers()) {
            drawTower(gc, t);
        }

        if (selectedTowerInfo != null) {
            drawTowerRange(gc, selectedTowerInfo);
        }

        for (Enemy e : gameEngine.getEnemies()) {
            drawEnemy(gc, e);
        }

        // Para popuplarını çiz
        drawGoldPopups(gc);

        if (!gameEngine.isGameOver() && waveAnnouncementTimer > 0) {
            double alpha = waveAnnouncementTimer / 2.0;
            if (alpha > 1) alpha = 1;
            if (alpha < 0) alpha = 0;

            gc.setGlobalAlpha(alpha);
            gc.setFill(Color.WHITE);
            gc.setFont(new javafx.scene.text.Font(28));
            int shownWave = gameEngine.getWaveManager().getCurrentWaveNumber();
            String text = "DALGA " + shownWave + " BAŞLIYOR";
            gc.fillText(text, DESIGN_WIDTH / 2 - 180, DESIGN_HEIGHT / 2 - 40);
            gc.setGlobalAlpha(1.0);
        }

        if (gameEngine.isGameOver()) {
            gc.setFill(Color.rgb(0, 0, 0, 0.6));
            gc.fillRect(0, 0, DESIGN_WIDTH, DESIGN_HEIGHT);

            gc.setFill(Color.WHITE);
            gc.setFont(new javafx.scene.text.Font(32));
            String msg = gameEngine.isPlayerWon() ? "KAZANDINIZ!" : "KAYBETTİNİZ!";
            gc.fillText(msg, DESIGN_WIDTH / 2 - 120, DESIGN_HEIGHT / 2);
        }

        gc.restore();
    }

    private void drawGoldPopups(GraphicsContext gc) {
        for (GoldPopup p : goldPopups) {
            double alpha = Math.max(0, p.life);
            gc.setGlobalAlpha(alpha);
            gc.setFill(Color.GOLD);
            gc.setFont(new javafx.scene.text.Font(16));
            gc.fillText(p.text, p.x, p.y);
        }
        gc.setGlobalAlpha(1.0);
    }

    private void drawBackgroundGrid(GraphicsContext gc) {
        gc.setStroke(Color.rgb(255, 255, 255, 0.05));
        gc.setLineWidth(1);

        for (int x = 0; x <= DESIGN_WIDTH; x += 50) {
            gc.strokeLine(x, 0, x, DESIGN_HEIGHT);
        }
        for (int y = 0; y <= DESIGN_HEIGHT; y += 50) {
            gc.strokeLine(0, y, DESIGN_WIDTH, y);
        }
    }

    private void drawPath(GraphicsContext gc) {
        double[][] pts = Path2D.getPoints();
        gc.setStroke(Color.web("#444444"));
        gc.setLineWidth(40);

        for (int i = 0; i < pts.length - 1; i++) {
            double x1 = pts[i][0];
            double y1 = pts[i][1];
            double x2 = pts[i + 1][0];
            double y2 = pts[i + 1][1];
            gc.strokeLine(x1, y1, x2, y2);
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

        double oldAlpha = gc.getGlobalAlpha();
        gc.setGlobalAlpha(0.35);
        gc.setFill(Color.BLACK);
        gc.fillOval(x - 14, y - 6, 28, 14);
        gc.setGlobalAlpha(oldAlpha);

        Image icon = null;
        if (t instanceof AntivirusNode) {
            icon = towerAntivirusImage;
        } else if (t instanceof FirewallGateway) {
            icon = towerFirewallImage;
        } else if (t instanceof IntrusionDetectionSystem) {
            icon = towerIdsImage;
        }

        if (icon != null) {
            double size = 28;
            gc.drawImage(icon, x - size / 2, y - size / 2, size, size);
        } else {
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

        if (t.hasJustFired()) {
            gc.setGlobalAlpha(0.4);
            gc.setFill(Color.YELLOW);
            gc.fillOval(x - 18, y - 18, 36, 36);
            gc.setGlobalAlpha(oldAlpha);
        }

        double frac = Math.min(1.0,
                Math.max(0.0, t.getTimeSinceLastShot() / t.getFireCooldown()));
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(2);
        gc.strokeArc(x - 16, y - 16, 32, 32,
                -90, 360 * frac, ArcType.OPEN);

        drawTowerProjectileLine(gc, t);
    }

    private void drawTowerRange(GraphicsContext gc, Tower t) {
        double x = t.getX();
        double y = t.getY();
        double r = t.getRange();

        gc.setStroke(Color.rgb(0, 0, 255, 0.3));
        gc.setLineWidth(2);
        gc.strokeOval(x - r, y - r, r * 2, r * 2);
    }

    private void drawTowerProjectileLine(GraphicsContext gc, Tower t) {
        if (!t.hasJustFired()) {
            return;
        }

        Enemy target = findVisualTarget(t);
        if (target == null) return;

        double x1 = t.getX();
        double y1 = t.getY();
        double x2 = target.getX();
        double y2 = target.getY();

        Color color;
        if (t instanceof AntivirusNode) {
            color = Color.LIGHTGREEN;
        } else if (t instanceof FirewallGateway) {
            color = Color.GOLD;
        } else if (t instanceof IntrusionDetectionSystem) {
            color = Color.AQUA;
        } else {
            color = Color.WHITE;
        }

        double oldAlpha = gc.getGlobalAlpha();
        gc.setGlobalAlpha(0.8);
        gc.setStroke(color);
        gc.setLineWidth(2);
        gc.strokeLine(x1, y1, x2, y2);
        gc.setGlobalAlpha(oldAlpha);
    }

    private Enemy findVisualTarget(Tower t) {
        Enemy best = null;
        double bestProgress = Double.NEGATIVE_INFINITY;

        for (Enemy e : gameEngine.getEnemies()) {
            if (e == null || e.isDead() || e.hasReachedBase()) continue;

            if (t instanceof FirewallGateway && e.isFlying()) {
                continue;
            }

            double dx = e.getX() - t.getX();
            double dy = e.getY() - t.getY();
            double dist = Math.sqrt(dx * dx + dy * dy);
            if (dist > t.getRange()) continue;

            double progress = e.getX();
            if (progress > bestProgress) {
                bestProgress = progress;
                best = e;
            }
        }
        return best;
    }

    private void drawEnemy(GraphicsContext gc, Enemy e) {
        double ex = e.getX();
        double ey = e.getY();

        double totalLen = Path2D.getTotalLength();
        double t = e.getPathProgress() / totalLen;

        double scale = 1.0;
        if (t > 0.8) {
            double factor = 1.0 - (t - 0.8) / 0.2 * 0.4;
            scale = Math.max(0.6, factor);
        }

        if (t > 0.9) {
            double jitterX = (Math.random() - 0.5) * 2.0;
            double jitterY = (Math.random() - 0.5) * 2.0;
            ex += jitterX;
            ey += jitterY;
        }

        double baseRadius = 10 * scale;
        double size = baseRadius * 2;

        Image icon = null;
        if (e instanceof RansomwareAttack) {
            icon = enemyRansomwareImage;
        } else if (e.isFlying()) {
            icon = enemyBotnetImage;
        } else {
            icon = enemyMalwareImage;
        }

        if (icon != null) {
            double iconSize = 22 * scale;

            if (e.isSlowed()) {
                double oldAlpha = gc.getGlobalAlpha();
                gc.setGlobalAlpha(0.35);
                gc.setFill(Color.AQUA);
                gc.fillOval(
                        ex - iconSize / 2 - 3,
                        ey - iconSize / 2 - 3,
                        iconSize + 6,
                        iconSize + 6
                );
                gc.setGlobalAlpha(oldAlpha);
            }

            gc.drawImage(icon, ex - iconSize / 2, ey - iconSize / 2, iconSize, iconSize);
        } else {
            Color bodyColor;
            if (e instanceof RansomwareAttack) {
                bodyColor = Color.PURPLE;
            } else if (e.isFlying()) {
                bodyColor = Color.ORANGE;
            } else {
                bodyColor = Color.RED;
            }

            if (e.isSlowed()) {
                bodyColor = Color.CYAN;
            }

            gc.setFill(bodyColor);

            if (e instanceof RansomwareAttack) {
                gc.fillRect(ex - baseRadius, ey - baseRadius, size, size);
            } else if (e.isFlying()) {
                gc.fillPolygon(
                        new double[]{ex, ex + baseRadius, ex, ex - baseRadius},
                        new double[]{ey - baseRadius, ey, ey + baseRadius, ey},
                        4
                );
            } else {
                gc.fillOval(ex - baseRadius, ey - baseRadius, size, size);
            }
        }

        double barWidth = 30;
        double barHeight = 6;
        double ratio = e.getCurrentHealth() / e.getMaxHealth();
        double bx = ex - barWidth / 2;
        double by = ey - baseRadius - 10;

        gc.setFill(Color.DARKGRAY);
        gc.fillRoundRect(bx, by, barWidth, barHeight, 6, 6);

        gc.setFill(Color.LIMEGREEN);
        gc.fillRoundRect(bx, by, barWidth * ratio, barHeight, 6, 6);
    }
}
