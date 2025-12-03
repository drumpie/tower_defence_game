/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.prolab1_2.model;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author cenkk
 */

public class Wave {

    private final List<Enemy> enemiesToSpawn;
    private final double spawnInterval;

    private int nextIndex;
    private double timeSinceLastSpawn;

    public Wave(List<Enemy> enemiesToSpawn, double spawnInterval) {
        this.enemiesToSpawn = new ArrayList<>(enemiesToSpawn);
        this.spawnInterval = spawnInterval;
        this.nextIndex = 0;
        this.timeSinceLastSpawn = 0.0;
    }

    public void update(double deltaTime, List<Enemy> activeEnemies,
                       double startX, double startY) {

        if (nextIndex >= enemiesToSpawn.size()) {
            return;
        }

        timeSinceLastSpawn += deltaTime;

        if (timeSinceLastSpawn >= spawnInterval) {
            Enemy e = enemiesToSpawn.get(nextIndex);
            // Enemy zaten path'in başlangıcından başlıyor.
            activeEnemies.add(e);

            DefenseLogger.getInstance().log("Yeni düşman spawn edildi: " + e.getClass().getSimpleName());

            nextIndex++;
            timeSinceLastSpawn = 0.0;
        }
    }

    public boolean isFinishedSpawning() {
        return nextIndex >= enemiesToSpawn.size();
    }
}
