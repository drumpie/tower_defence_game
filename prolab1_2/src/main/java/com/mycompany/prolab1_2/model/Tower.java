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

    protected double range;
    protected double baseDamage;
    protected double fireCooldown;
    protected double timeSinceLastShot;

    protected int cost;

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
     * Her karede GameEngine tarafından çağrılır.
     */
    public void update(double deltaTime, List<Enemy> enemies) {
        timeSinceLastShot += deltaTime;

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

            double progress = e.getX();
            if (progress > bestProgress) {
                bestProgress = progress;
                best = e;
            }
        }
        return best;
    }

    /**
     * Alt sınıflar hedefi nasıl vuracağını belirler (tek hedef / alan hasarı / slow vs.).
     */
    protected abstract void shoot(Enemy target, List<Enemy> allEnemies);

    /**
     * Düşman menzil içinde mi?
     */
    protected boolean isInRange(Enemy enemy) {
        double dx = enemy.getX() - this.x;
        double dy = enemy.getY() - this.y;
        double distance = Math.sqrt(dx * dx + dy * dy);
        return distance <= range;
    }

    // --- Getter'lar ---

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

    /**
     * Atış efektini göstermek için, kule "yakın zamanda" ateş etti mi?
     */
    public boolean hasJustFired() {
        double effectWindow = Math.min(0.2, fireCooldown / 4.0);
        return timeSinceLastShot < effectWindow;
    }

    public double getBaseDamage() {
        return baseDamage;
    }

    public double getFireCooldown() {
        return fireCooldown;
    }

    public double getTimeSinceLastShot() {
        return timeSinceLastShot;
    }
}
