/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.prolab1_2.model;

/**
 *
 * @author cenkk
 */

public class Path2D {
    private static final double[][] POINTS = {
            {0, 300},   // başlangıç
            {400, 300}, // sağa doğru
            {400, 450}, // aşağı doğru
            {800, 450}  // tekrar sağa doğru (üs buraya yakın)
    };

    private static final double[] SEGMENT_LENGTHS;
    private static final double TOTAL_LENGTH;

    static {
        SEGMENT_LENGTHS = new double[POINTS.length - 1];
        double total = 0.0;
        for (int i = 0; i < POINTS.length - 1; i++) {
            double dx = POINTS[i + 1][0] - POINTS[i][0];
            double dy = POINTS[i + 1][1] - POINTS[i][1];
            double len = Math.hypot(dx, dy);
            SEGMENT_LENGTHS[i] = len;
            total += len;
        }
        TOTAL_LENGTH = total;
    }

    public static double getTotalLength() {
        return TOTAL_LENGTH;
    }
    
    public static double[] getPosition(double progress) {
        if (progress <= 0) {
            return new double[]{POINTS[0][0], POINTS[0][1]};
        }

        double remaining = progress;
        for (int i = 0; i < SEGMENT_LENGTHS.length; i++) {
            double segLen = SEGMENT_LENGTHS[i];
            if (remaining <= segLen) {
                double t = segLen == 0 ? 0 : remaining / segLen;
                double x = POINTS[i][0] + t * (POINTS[i + 1][0] - POINTS[i][0]);
                double y = POINTS[i][1] + t * (POINTS[i + 1][1] - POINTS[i][1]);
                return new double[]{x, y};
            }
            remaining -= segLen;
        }

        int last = POINTS.length - 1;
        return new double[]{POINTS[last][0], POINTS[last][1]};
    }
    
    public static double[][] getPoints() {
        return POINTS;
    }
}
