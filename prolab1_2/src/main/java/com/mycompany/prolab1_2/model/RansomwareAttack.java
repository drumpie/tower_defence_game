/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.prolab1_2.model;

public class RansomwareAttack extends Enemy {

    private static final double HEALTH = 75.0;      // 50 * 1.5 (zırhlı olduğu için güçlü)
    private static final double SPEED = 25.0;       // 50 * 0.5 (yavaş)
    private static final int ARMOR = 75;            // 50-100 arası bir seviye
    private static final int REWARD = 20;           // öldüren oyuncuya 20 para
    private static final int BASE_DAMAGE = 10;      // üsse ulaşınca vereceği hasar

    public RansomwareAttack() {
        super(HEALTH, SPEED, ARMOR, REWARD, BASE_DAMAGE);
    }

    @Override
    public boolean isFlying() {
        return false; // zırhlı düşman yürüyerek ilerler
    }
}
