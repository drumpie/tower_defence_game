/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.prolab1_2.model;
import java.util.List;

/**
 *
 * @author cenkk
 */

public class WaveManager {

    private final List<Wave> waves;
    private int currentWaveIndex;

    public WaveManager(List<Wave> waves) {
        this.waves = waves;
        this.currentWaveIndex = 0;
    }

    /**
     * Aktif dalgayı günceller, biterse ve haritada düşman kalmazsa sonraki dalgaya geçer.
     */
    public void update(double deltaTime, List<Enemy> activeEnemies,
                       double startX, double startY) {

        if (currentWaveIndex >= waves.size()) {
            // Tüm dalgalar bitti.
            return;
        }

        Wave currentWave = waves.get(currentWaveIndex);
        currentWave.update(deltaTime, activeEnemies, startX, startY);

        // Eğer bu dalgadaki tüm düşmanlar spawn edildiyse VE
        // haritada hiç düşman kalmadıysa -> sonraki dalgaya geç.
        if (currentWave.isFinishedSpawning() && activeEnemies.isEmpty()) {
            currentWaveIndex++;
        }
    }

    /**
     * Ekranda gösterilecek dalga numarası.
     * Tüm dalgalar bittiyse bile en fazla toplam dalga sayısını döndürür.
     */
    public int getCurrentWaveNumber() {
        int total = waves.size();
        if (currentWaveIndex >= total) {
            return total;
        }
        return currentWaveIndex + 1; // 0 tabanlı index → 1 tabanlı gösterim
    }

    public int getTotalWaveCount() {
        return waves.size();
    }

    public boolean allWavesCompleted() {
        return currentWaveIndex >= waves.size();
    }
}
