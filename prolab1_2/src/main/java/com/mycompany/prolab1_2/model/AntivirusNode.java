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

// OKÇU KULESİ
public class AntivirusNode extends Tower {

    private static final double DAMAGE = 10.0;
    private static final double COOLDOWN = 1.0;
    private static final double RANGE = 150.0;
    private static final int COST = 50;

    public AntivirusNode(double x, double y) {
        super(x, y, RANGE, DAMAGE, COOLDOWN, COST);
    }

    @Override
    protected void shoot(Enemy target, List<Enemy> allEnemies) {
        double damageToDeal = baseDamage;

        if (target instanceof RansomwareAttack) {
            damageToDeal *= 0.5; // zırhlıya %50 az hasar
        }

        target.takeDamage(damageToDeal);
        DefenseLogger.getInstance().log("AntivirusNode ateş etti → "
                + target.getClass().getSimpleName()
                + " (Verilen ham hasar: " + damageToDeal + ")");
    }
}
