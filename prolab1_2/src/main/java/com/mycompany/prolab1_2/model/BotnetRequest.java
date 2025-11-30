/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.prolab1_2.model;

/**
 *
 * @author cenkk
 */

public class BotnetRequest extends Enemy {

    private static final double HEALTH = 50.0;
    private static final double SPEED = 75.0; // 50 * 1.5
    private static final int ARMOR = 0;
    private static final int REWARD = 15;
    private static final int BASE_DAMAGE = 5;

    public BotnetRequest() {
        super(HEALTH, SPEED, ARMOR, REWARD, BASE_DAMAGE);
    }

    @Override
    public boolean isFlying() {
        return true;
    }
}
