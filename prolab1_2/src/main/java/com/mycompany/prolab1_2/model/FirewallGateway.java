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

// TOPÇU KULESİ
public class FirewallGateway extends Tower {

    private static final double DAMAGE = 20.0;
    private static final double COOLDOWN = 3.0;
    private static final double RANGE = 180.0;
    private static final double SPLASH_RADIUS = 60.0;
    private static final int COST = 75;

    public FirewallGateway(double x, double y) {
        super(x, y, RANGE, DAMAGE, COOLDOWN, COST);
    }

    @Override
    protected Enemy chooseTarget(List<Enemy> enemies) {
        Enemy best = null;
        double bestProgress = Double.NEGATIVE_INFINITY;

        for (Enemy e : enemies) {
            if (e == null || e.isDead() || e.hasReachedBase()) continue;
            if (e.isFlying()) continue;
            if (!isInRange(e)) continue;

            double progress = e.getX();
            if (progress > bestProgress) {
                bestProgress = progress;
                best = e;
            }
        }
        return best;
    }

    @Override
    protected void shoot(Enemy target, List<Enemy> allEnemies) {
        for (Enemy e : allEnemies) {
            if (e == null || e.isDead() || e.hasReachedBase()) continue;

            double dx = e.getX() - target.getX();
            double dy = e.getY() - target.getY();
            double distance = Math.sqrt(dx * dx + dy * dy);

            if (distance <= SPLASH_RADIUS) {
                e.takeDamage(baseDamage);
            }
        }

        DefenseLogger.getInstance().log("FirewallGateway alan hasarı uyguladı. Merkez hedef: "
                + target.getClass().getSimpleName());
    }
}
