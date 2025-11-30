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

public abstract class Tower {

    protected double x;
    protected double y;

    protected double range;         // menzil (örneğin piksel cinsinden)
    protected double baseDamage;    // kule hasarı
    protected double fireCooldown;  // iki atış arası süre (saniye)
    protected double timeSinceLastShot; // son atıştan beri geçen süre

    protected int cost;             // kule inşa maliyeti (para)

    public Tower(double x, double y, double range, double baseDamage,
                 double fireCooldown, int cost) {
        this.x = x;
        this.y = y;
        this.range = range;
        this.baseDamage = baseDamage;
        this.fireCooldown = fireCooldown;
        this.cost = cost;
        this.timeSinceLastShot = 0.0;
    }

    /**
     * Her karede GameEngine tarafından çağrılacak.
     * deltaTime: geçen süre (saniye cinsinden)
     */
    public void update(double deltaTime, List<Enemy> enemies) {
        timeSinceLastShot += deltaTime;

        // Cooldown dolduysa ateş etmeyi dene
        if (timeSinceLastShot >= fireCooldown) {
            Enemy target = chooseTarget(enemies);
            if (target != null) {
                shoot(target, enemies);
                timeSinceLastShot = 0.0;
            }
        }
    }

    /**
     * Menzil içindeki, üsse en yakın düşmanı seçer.
     * "Üsse en yakın"ı şu an için X koordinatı en büyük olan düşman olarak yorumluyoruz.
     * (Yolu ekleyince burayı güncelleyebiliriz.)
     */
    protected Enemy chooseTarget(List<Enemy> enemies) {
        Enemy best = null;
        double bestProgress = Double.NEGATIVE_INFINITY;

        for (Enemy e : enemies) {
            if (e == null || e.isDead() || e.hasReachedBase()) {
                continue;
            }
            if (!isInRange(e)) {
                continue;
            }

            // Şimdilik ilerleme = X koordinatı
            double progress = e.getX();

            if (progress > bestProgress) {
                bestProgress = progress;
                best = e;
            }
        }
        return best;
    }

    /**
     * Bu kule tipi hedefi nasıl vurur?
     * (Tek hedef / alan hasarı / yavaşlatma gibi farklar alt sınıflarda.)
     */
    protected abstract void shoot(Enemy target, List<Enemy> allEnemies);

    /**
     * Kule ile düşman arasındaki mesafe menzil içindeyse true döner.
     */
    protected boolean isInRange(Enemy enemy) {
        double dx = enemy.getX() - this.x;
        double dy = enemy.getY() - this.y;
        double distance = Math.sqrt(dx * dx + dy * dy);
        return distance <= range;
    }

    // Basit getter'lar (ileride GUI için lazım olacak)
    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getRange() {
        return range;
    }

    public int getCost() {
        return cost;
    }
}

