/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.prolab1_2.model;

/**
 *
 * @author cenkk
 */

public abstract class Enemy {

    // --- Konum bilgisi ---
    protected double x;
    protected double y;

    // --- Yol üzerindeki ilerleme (0'dan Path2D toplam uzunluğuna kadar) ---
    protected double pathProgress;

    // --- Can / sağlık ---
    protected double maxHealth;
    protected double currentHealth;

    // --- Hareket ve hız ---
    protected double speed;

    // --- Zırh ---
    protected int armor;

    // --- Ödül ve üs hasarı ---
    protected int rewardMoney;
    protected int baseDamage;

    // --- Durum ---
    protected boolean reachedBase;
    protected boolean dead;

    // --- Yavaşlatma (buz kulesi için) ---
    protected boolean slowed;
    protected double slowFactor;
    protected double slowRemainingTime;

    public Enemy(double maxHealth, double speed, int armor, int rewardMoney, int baseDamage) {
        this.maxHealth = maxHealth;
        this.currentHealth = maxHealth;
        this.speed = speed;
        this.armor = armor;
        this.rewardMoney = rewardMoney;
        this.baseDamage = baseDamage;
        this.reachedBase = false;
        this.dead = false;

        this.slowed = false;
        this.slowFactor = 1.0;
        this.slowRemainingTime = 0.0;

        this.pathProgress = 0.0;
        double[] pos = Path2D.getPosition(0.0);
        this.x = pos[0];
        this.y = pos[1];
    }

    // Her frame çağrılır, düşmanı yol boyunca ilerletir
    public void update(double deltaTime) {
        double effectiveSpeed = getCurrentSpeed();
        this.pathProgress += effectiveSpeed * deltaTime;

        double[] pos = Path2D.getPosition(this.pathProgress);
        this.x = pos[0];
        this.y = pos[1];

        updateSlowEffect(deltaTime);
    }

    public double getCurrentSpeed() {
        if (slowed) {
            return speed * slowFactor;
        }
        return speed;
    }

    public void applySlow(double slowFactor, double durationSeconds) {
        this.slowed = true;
        this.slowFactor = slowFactor;
        this.slowRemainingTime = durationSeconds;
    }

    private void updateSlowEffect(double deltaTime) {
        if (!slowed) return;

        slowRemainingTime -= deltaTime;
        if (slowRemainingTime <= 0) {
            slowed = false;
            slowFactor = 1.0;
            slowRemainingTime = 0.0;
        }
    }

    public void takeDamage(double rawDamage) {
        double finalDamage = calculateDamageWithArmor(rawDamage);
        currentHealth -= finalDamage;
        if (currentHealth <= 0) {
            currentHealth = 0;
            dead = true;
        }
    }

    // NetHasar = KuleHasarı * (1 - (Zırh / (Zırh + 100.0)))
    private double calculateDamageWithArmor(double towerDamage) {
        if (armor <= 0) {
            return towerDamage;
        }
        double armorValue = (double) armor;
        double reductionFactor = (armorValue / (armorValue + 100.0));
        return towerDamage * (1.0 - reductionFactor);
    }

    public abstract boolean isFlying();

    // --- Getter'lar ---

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getPathProgress() {
        return pathProgress;
    }

    public double getMaxHealth() {
        return maxHealth;
    }

    public double getCurrentHealth() {
        return currentHealth;
    }

    public int getRewardMoney() {
        return rewardMoney;
    }

    /** GameView için kısaltılmış ödül getter'ı */
    public int getReward() {
        return rewardMoney;
    }

    public int getBaseDamage() {
        return baseDamage;
    }

    public boolean hasReachedBase() {
        return reachedBase;
    }

    public boolean isDead() {
        return dead;
    }

    public boolean isSlowed() {
        return slowed;
    }

    // Üs kontrolü için
    public void markAsReachedBase() {
        this.reachedBase = true;
    }

    
    public void setPosition(double startX, double startY) {
        this.x = startX;
        this.y = startY;
    }
}
