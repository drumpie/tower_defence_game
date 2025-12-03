/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.prolab1_2;
import com.mycompany.prolab1_2.ui.GameView;
import com.mycompany.prolab1_2.ui.MainMenuView;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 *
 * @author cenkk
 */

public class MainApp extends Application {

    private Stage primaryStage;

    @Override
public void start(Stage stage) {

    MainMenuView menu = new MainMenuView();
    GameView game = new GameView();

    Scene menuScene = menu.createScene(
            () -> {   // startGameAction
                stage.setScene(game.createScene());
            },
            () -> {   // exitAction
                stage.close();
            }
    );

    stage.setTitle("Prolab-1 2. Proje - Ağ Savunma Oyunu");
    stage.setScene(menuScene);
    stage.show();
}


    private void showMainMenu() {
        Label title = new Label("Prolab-I 2. Proje - Ağ Savunma Oyunu");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        Button startButton = new Button("Oyunu Başlat");
        Button exitButton = new Button("Çıkış");

        startButton.setMinWidth(200);
        exitButton.setMinWidth(200);

        startButton.setOnAction(e -> startGame());
        exitButton.setOnAction(e -> Platform.exit());

        VBox root = new VBox(20, title, startButton, exitButton);
        root.setAlignment(Pos.CENTER);

        Scene scene = new Scene(root, 1000, 600);

        primaryStage.setTitle("Prolab-I 2. Proje - Ana Menü");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void startGame() {
        GameView gameView = new GameView();
        Scene gameScene = gameView.createScene();

        primaryStage.setTitle("Prolab-I 2. Proje - Oyun");
        primaryStage.setScene(gameScene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
