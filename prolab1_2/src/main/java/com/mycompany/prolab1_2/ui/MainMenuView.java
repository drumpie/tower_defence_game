/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.prolab1_2.ui;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.text.Font;

/**
 *
 * @author cenkk
 */

public class MainMenuView {

    private Image background;

    public MainMenuView() {
        loadBackground();
    }

    private void loadBackground() {
        try {
            var stream =
                    getClass().getResourceAsStream("/com/mycompany/prolab1_2/ui/menu_background.png");
            if (stream != null) {
                background = new Image(stream);
            }
        } catch (Exception e) {
            background = null;
        }
    }

    public Scene createScene(Runnable startGameAction, Runnable exitAction) {

        Button startButton = new Button("Oyunu Başlat");
        Button exitButton = new Button("Çıkış");

        startButton.setFont(Font.font(18));
        exitButton.setFont(Font.font(16));

        startButton.getStyleClass().addAll("menu-button", "primary-button");
        exitButton.getStyleClass().addAll("menu-button", "danger-button");

        VBox menuBox = new VBox(16, startButton, exitButton);
        menuBox.setAlignment(Pos.CENTER);
        menuBox.setPadding(new Insets(24));
        menuBox.getStyleClass().add("menu-box");

        StackPane root = new StackPane();

        if (background != null) {
            BackgroundImage bg = new BackgroundImage(
                    background,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundPosition.CENTER,
                    new BackgroundSize(100, 100, true, true, true, false)
            );
            root.setBackground(new Background(bg));
        }

        root.getChildren().add(menuBox);

        startButton.setOnAction(e -> startGameAction.run());
        exitButton.setOnAction(e -> exitAction.run());

        Scene scene = new Scene(root, 1000, 600);
        scene.getStylesheets().add(
                getClass().getResource("/com/mycompany/prolab1_2/ui/styles.css").toExternalForm()
        );
        return scene;
    }
}
