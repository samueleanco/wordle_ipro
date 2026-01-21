package com.example.wordle;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.util.HashSet;
import java.util.Set;

public class GUI_wordle extends Application {


    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/wordle/wordle_game_scene.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 800, 800);

        primaryStage.setTitle("Wordle");
        primaryStage.getIcons().add(
                new Image(getClass().getResourceAsStream("/wordle_icon.png"))
        );

        primaryStage.setScene(scene);
        primaryStage.show();

        // Fokus für Key-Events
        root.requestFocus();
    }
}
