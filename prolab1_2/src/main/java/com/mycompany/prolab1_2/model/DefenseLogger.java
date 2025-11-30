/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.prolab1_2.model;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 *
 * @author cenkk
 */

public class DefenseLogger {

    private static DefenseLogger instance;
    private PrintWriter writer;
    private DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private DefenseLogger() {
        try {
            writer = new PrintWriter(new FileWriter("savunma_gunlugu.txt", true));
            log("-------- Yeni Oyun Başlatıldı --------");
        } catch (IOException e) {
            System.err.println("Log dosyası oluşturulamadı: " + e.getMessage());
        }
    }

    public static DefenseLogger getInstance() {
        if (instance == null) {
            instance = new DefenseLogger();
        }
        return instance;
    }

    public void log(String message) {
        if (writer != null) {
            String time = LocalDateTime.now().format(timeFormat);
            writer.println("[" + time + "] " + message);
            writer.flush();
        }
    }

    public void close() {
        if (writer != null) {
            writer.flush();
            writer.close();
        }
    }
}

