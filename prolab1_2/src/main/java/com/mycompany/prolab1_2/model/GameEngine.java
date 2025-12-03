/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.prolab1_2.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

/**
 *
 * @author cenkk
 */

public class GameEngine {

    public static final double PATH_START_X = 0;
    public static final double PATH_START_Y = 300;
    public static final double PATH_END_X = 800; // üs çizimini kolaylaştırmak için

    private final List<Enemy> enemies;
    private final List<Tower> towers;
    private final Player player;
    private final WaveManager waveManager;

    private boolean gameOver;
    private boolean playerWon;

    private final DefenseLogger logger = DefenseLogger.getInstance();
    
    /** Oyun başladığından beri geçen toplam süre (saniye). */
    private double timeSinceStart = 0.0;

    /** Dalga logunun en son yazıldığı an (saniye). */
    private double lastWaveLogTime = 0.0;

    public GameEngine() {
        this.enemies = new ArrayList<>();
        this.towers = new ArrayList<>();
        this.player = new Player();

        // Dalga 1
        List<Enemy> wave1Enemies = new ArrayList<>();
        wave1Enemies.add(new MalwarePacket());
        wave1Enemies.add(new MalwarePacket());
        wave1Enemies.add(new RansomwareAttack());
        wave1Enemies.add(new BotnetRequest());
        Wave wave1 = new Wave(wave1Enemies, 1.0);

        // Dalga 2 (her türden en az bir, toplam 6 düşman)
        List<Enemy> wave2Enemies = new ArrayList<>();
        wave2Enemies.add(new MalwarePacket());
        wave2Enemies.add(new RansomwareAttack());
        wave2Enemies.add(new BotnetRequest());
        wave2Enemies.add(new MalwarePacket());
        wave2Enemies.add(new RansomwareAttack());
        wave2Enemies.add(new BotnetRequest());
        Wave wave2 = new Wave(wave2Enemies, 0.8);

        List<Wave> allWaves = Arrays.asList(wave1, wave2);
        this.waveManager = new WaveManager(allWaves);

        this.gameOver = false;
        this.playerWon = false;

        logger.log("Oyun motoru başlatıldı. Başlangıç canı: " + player.getHealth()
                + ", başlangıç parası: " + player.getMoney());
    }

    public void update(double deltaTime) {
        if (gameOver) {
            return;
        }

        // Geçen süreyi biriktir (saniye cinsinden)
        timeSinceStart += deltaTime;

        // 1) Dalgayı güncelle
        waveManager.update(deltaTime, enemies, PATH_START_X, PATH_START_Y);

        if (timeSinceStart - lastWaveLogTime >= 1.0) {
            lastWaveLogTime = timeSinceStart;
            logger.log("Dalga güncellendi. Şu anki dalga: " + waveManager.getCurrentWaveNumber());
        }

        // 2) Üs kontrolü
        for (Enemy e : enemies) {
            e.update(deltaTime);
            
            if (!e.hasReachedBase() && e.getPathProgress() >= Path2D.getTotalLength()) {
                e.markAsReachedBase();
                player.takeDamage(e.getBaseDamage());
                logger.log("Düşman üsse ulaştı → " + e.getClass().getSimpleName()
                        + " (Verilen hasar: " + e.getBaseDamage()
                        + ", Kalan can: " + player.getHealth() + ")");
            }
        }

        // 3) Kuleleri güncelle
        for (Tower t : towers) {
            t.update(deltaTime, enemies);
        }

        // 4) Ölü / üsse ulaşan düşmanları temizle, ödülü ver
        Iterator<Enemy> it = enemies.iterator();
        while (it.hasNext()) {
            Enemy e = it.next();
            if (e.isDead()) {
                logger.log("Düşman öldürüldü → " + e.getClass().getSimpleName()
                        + " (Ödül: " + e.getRewardMoney() + ")");
                player.addMoney(e.getRewardMoney());
                it.remove();
            } else if (e.hasReachedBase()) {
                it.remove();
            }
        }

        // 5) Kaybetme
        if (player.isDead()) {
            gameOver = true;
            playerWon = false;
            logger.log("OYUN BİTTİ → KAYBETTİNİZ!");
            return;
        }

        // 6) Kazanma
        if (waveManager.allWavesCompleted() && enemies.isEmpty()) {
            gameOver = true;
            playerWon = true;
            logger.log("OYUN BİTTİ → KAZANDINIZ!");
        }
    }

    // --- Kule inşa metotları ---

    public boolean buildAntivirusNode(double x, double y) {
        Tower tower = new AntivirusNode(x, y);
        if (player.spendMoney(tower.getCost())) {
            towers.add(tower);
            logger.log("AntivirusNode inşa edildi. Konum: (" + x + ", " + y
                    + "), Kalan para: " + player.getMoney());
            return true;
        }
        logger.log("AntivirusNode inşa edilemedi. Yetersiz para. Gerekli: "
                + tower.getCost() + ", Mevcut: " + player.getMoney());
        return false;
    }

    public boolean buildFirewallGateway(double x, double y) {
        Tower tower = new FirewallGateway(x, y);
        if (player.spendMoney(tower.getCost())) {
            towers.add(tower);
            logger.log("FirewallGateway inşa edildi. Konum: (" + x + ", " + y
                    + "), Kalan para: " + player.getMoney());
            return true;
        }
        logger.log("FirewallGateway inşa edilemedi. Yetersiz para. Gerekli: "
                + tower.getCost() + ", Mevcut: " + player.getMoney());
        return false;
    }

    public boolean buildIntrusionDetectionSystem(double x, double y) {
        Tower tower = new IntrusionDetectionSystem(x, y);
        if (player.spendMoney(tower.getCost())) {
            towers.add(tower);
            logger.log("IDS (IntrusionDetectionSystem) inşa edildi. Konum: ("
                    + x + ", " + y + "), Kalan para: " + player.getMoney());
            return true;
        }
        logger.log("IDS inşa edilemedi. Yetersiz para. Gerekli: "
                + tower.getCost() + ", Mevcut: " + player.getMoney());
        return false;
    }

    // --- Getter'lar ---

    public List<Enemy> getEnemies() {
        return enemies;
    }

    public List<Tower> getTowers() {
        return towers;
    }

    public Player getPlayer() {
        return player;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isPlayerWon() {
        return playerWon;
    }

    public WaveManager getWaveManager() {
        return waveManager;
    }
}
