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

// BUZ KULESİ
public class IntrusionDetectionSystem extends Tower {

    private static final double DAMAGE = 15.0;
    private static final double COOLDOWN = 2.0;
    private static final double RANGE = 150.0;
    private static final int COST = 70;
    private static final double SLOW_FACTOR = 0.5;
    private static final double SLOW_DURATION = 3.0;

    public IntrusionDetectionSystem(double x, double y) {
        super(x, y, RANGE, DAMAGE, COOLDOWN, COST);
    }

    @Override
    protected void shoot(Enemy target, List<Enemy> allEnemies) {
        target.takeDamage(baseDamage);
        target.applySlow(SLOW_FACTOR, SLOW_DURATION);

        DefenseLogger.getInstance().log("IDS ateş etti ve yavaşlattı → "
                + target.getClass().getSimpleName()
                + " (Yavaşlatma: " + (SLOW_FACTOR * 100) + "%, Süre: "
                + SLOW_DURATION + " sn)");
    }
}
