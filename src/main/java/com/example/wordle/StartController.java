package com.example.wordle;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;

public class StartController {
    @FXML
    private AnchorPane root;

    @FXML
    public void openDaily() throws IOException {
        Parent gameRoot = FXMLLoader.load(getClass().getResource("/com/example/wordle/wordle_game_scene.fxml"));

        Stage stage = (Stage) root.getScene().getWindow();
        stage.setScene(new Scene(gameRoot, 800, 800));
        gameRoot.requestFocus();




    }

    @FXML
    public void openTimeAttack () throws IOException {
        Parent gameRoot = FXMLLoader.load(getClass().getResource("/com/example/wordle/TimeAttack_screen.fxml"));

        Stage stage = (Stage) root.getScene().getWindow();
        stage.setScene(new Scene(gameRoot, 800, 800));
        gameRoot.requestFocus();


    }


}
