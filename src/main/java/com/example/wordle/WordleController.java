package com.example.wordle;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;

/** Daily-Wordle Controller: zeigt Overlay bei Win/Lose und erlaubt Restart/Back. */


public class WordleController extends BaseWordleController {

    @FXML private StackPane overlay;
    @FXML private Label overlayTitle;
    @FXML private Label overlayWord;
    @FXML private Label overlayTries;
    @FXML private Label overlayScore;
    private final StatsRepo statsRepo = new StatsRepo();


    /** JavaFX initialize: initialisiert Base-UI, wählt Wort und versteckt Overlay. */
    @FXML
    public void initialize() {
        initBase();
        pickNewKeyword();
        hideOverlay();
    }

    @Override
    protected void pickNewKeyword() {
        keyword = Wordprovider.getRandomWord();  // ist bei dir schon uppercase
    }

    @Override
    protected void onWin() {
        int triesUsed = currentRow + 1;
        showOverlay("Gewonnen!", triesUsed, true);
    }

    @Override
    protected void onLose() {
        showOverlay("Verloren", 6, false);
    }

    private void showOverlay(String title, int triesUsed, boolean won) {
        overlayTitle.setText(title);
        overlayWord.setText("Das Wort war: " + keyword);
        overlayTries.setText("Versuche: " + triesUsed + "/6");

        int score = won ? Math.max(0, (7 - triesUsed) * 100) : 0;
        // 1) Runde speichern
        statsRepo.saveScore("DAILY_WORDLE", score);

        // 2) Highscore für Daily Wordle auslesen
        int best = statsRepo.getBestScore("DAILY_WORDLE");

        overlayScore.setText("Score: " + score + " (Best: " + best + ")");

        overlay.setVisible(true);
        overlay.setManaged(true);
    }

    private void hideOverlay() {
        overlay.setVisible(false);
        overlay.setManaged(false);
    }
    /** FXML-Handler: startet ein neues Daily-Spiel (UI reset). */
    @FXML
    public void restartDaily() {
        hideOverlay();
        startNewRoundBase(); // kommt aus Base
    }

    /** FXML-Handler: wechselt zurück zum Startscreen. */
    @FXML
    public void backToStart() throws IOException {
        Parent root2 = FXMLLoader.load(getClass().getResource("/com/example/wordle/start_screen.fxml"));
        Stage stage = (Stage) root.getScene().getWindow();
        stage.setScene(new Scene(root2, 800, 800));
        root2.requestFocus();
    }
}
