/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.prolab1_2.model;

/**
 *
 * @author cenkk
 */

public class Player {

    public static final int INITIAL_HEALTH = 100;
    public static final int INITIAL_MONEY = 200;

    private int health;
    private int money;

    public Player() {
        this.health = INITIAL_HEALTH;
        this.money = INITIAL_MONEY;
    }

    // --- Para işlemleri ---

    public int getMoney() {
        return money;
    }

    public boolean canAfford(int amount) {
        return money >= amount;
    }

    /**
     * amount kadar para harcar, yetmiyorsa false döner ve hiçbir şey yapmaz.
     */
    public boolean spendMoney(int amount) {
        if (money >= amount) {
            money -= amount;
            return true;
        }
        return false;
    }

    /**
     * Düşman öldüğünde kazanılan parayı eklemek için.
     */
    public void addMoney(int amount) {
        if (amount > 0) {
            money += amount;
        }
    }

    // --- Can işlemleri ---

    public int getHealth() {
        return health;
    }

    /**
     * Üsse ulaşan her düşman için çağrılacak.
     */
    public void takeDamage(int damage) {
        health -= damage;
        if (health < 0) {
            health = 0;
        }
    }

    public boolean isDead() {
        return health <= 0;
    }
}
