package com.example.wordle;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

/** TimeAttack-Modus: Timer läuft runter, Punkte sammeln, GameOver bei 0 Sekunden. */
public class TimeAttackController extends BaseWordleController {

    @FXML private Label timerLabel;
    @FXML private Label scoreLabel;

    @FXML private StackPane overlay;
    @FXML private Label overlayTitle;
    @FXML private Label overlayTries;
    @FXML private Label overlayScore;
    @FXML private Label overlayWord;

    private final Set<String> usedKeywords = new HashSet<>();

    private int points = 0;

    private static final int START_TIME = 90;
    private int timeLeft = START_TIME;

    private Timeline timeline;
    private Timeline blinkTimeline;
    private boolean blinkVisible = true;
    private final StatsRepo statsRepo = new StatsRepo();



    /** JavaFX initialize: initialisiert Base-UI, setzt Timer/Score und startet den Timer. */
    @FXML
    public void initialize() {
        initBase();                // Grid + Keyboard + KeyHandler
        hideOverlay();

        timerLabel.setText("Time: " + timeLeft);
        scoreLabel.setText("Score: " + points);

        pickNewKeyword();          // setzt keyword
        startTimer();
    }

    // ---- Hooks aus Base ----

    @Override
    protected void pickNewKeyword() {
        String newWord;
        do {
            newWord = Wordprovider.getRandomWord().toUpperCase();
        } while (usedKeywords.contains(newWord));

        keyword = newWord;
        usedKeywords.add(keyword);
    }

    @Override
    protected void onWin() {
        points++;
        scoreLabel.setText("Score: " + points);
        addTime(20);

        // neue Runde: Grid/Keyboard/usedWords etc.
        startNewRoundBase();

        // TimeAttack-spezifisch: Labels aktualisieren
        scoreLabel.setText("Score: " + points);
        timerLabel.setText("Time: " + timeLeft);
    }

    @Override
    protected void onLose() {
        message.setText("Verloren... das Wort war " + keyword);

        startNewRoundBase();

        scoreLabel.setText("Score: " + points);
        timerLabel.setText("Time: " + timeLeft);
    }

    /** Startet den 1s-Timer: aktualisiert Anzeige, panic/blink und beendet bei 0 Sekunden. */
    private void startTimer() {
        if (timeline != null) return;

        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            timeLeft--;
            if (timeLeft < 0) timeLeft = 0;

            timerLabel.setText("Time: " + timeLeft);
            timerLabel.getStyleClass().removeAll("panic");

            if (timeLeft <= 10) {
                timerLabel.getStyleClass().add("panic");
                startBlinking();
            } else if (timeLeft <= 20) {
                timerLabel.getStyleClass().add("panic");
                stopBlinking();
            } else {
                stopBlinking();
            }

            if (timeLeft <= 0) {
                timeline.stop();
                gameOver = true;
                pauseThen(() -> showTimeAttackOverlay(points, timeLeft));
            }
        }));

        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void addTime(int seconds) {
        timeLeft = Math.min(timeLeft + seconds, 200);
        timerLabel.setText("Time: " + timeLeft);
    }

    // ---- Overlay ----

    private void hideOverlay() {
        overlay.setVisible(false);
        overlay.setManaged(false);
    }

    private void showTimeAttackOverlay(int wordsSolved, int timeLeft) {
        int finalScore = calculateTimeAttackScore(wordsSolved, timeLeft);
        // 1) Speichern (einmal pro Game Over)
        statsRepo.saveScore("TIMEATTACK", finalScore);

        // 2) Highscore auslesen
        int best = statsRepo.getBestScore("TIMEATTACK");
        overlayTitle.setText("Time Attack – Game Over");
        overlayScore.setText("Score: " + finalScore + " (Best: " + best + ")");

        overlayTries.setText("Wörter: " + wordsSolved + "   |   Zeit: " + timeLeft + "s");
        overlayWord.setText("Das Wort war: " + keyword);

        overlay.setVisible(true);
        overlay.setManaged(true);

        gameOver = true;
        stopBlinking();
    }
    /** Berechnet den Endscore aus gelösten Wörtern und verbleibender Zeit. */
    int calculateTimeAttackScore(int wordsSolved, int timeLeft) {
        return Math.max((wordsSolved * 100) + (timeLeft * 2), 0);
    }

    /** FXML-Handler: setzt TimeAttack komplett zurück und startet neu. */
    @FXML
    public void restartTimeAttack() {
        hideOverlay();

        points = 0;
        timeLeft = START_TIME;

        scoreLabel.setText("Score: " + points);
        timerLabel.setText("Time: " + timeLeft);
        timerLabel.getStyleClass().remove("panic");
        stopBlinking();

        if (timeline != null) {
            timeline.stop();
            timeline = null;
        }

        // optional: damit Wörter wieder kommen können nach Restart
        usedKeywords.clear();

        gameOver = false;
        startNewRoundBase();   // wählt neues keyword, reset grid/keyboard/usedWords
        startTimer();
        root.requestFocus();
    }
    /** FXML-Handler: stoppt Timer und wechselt zurück zum Startscreen. */
    @FXML
    public void backToStart() throws IOException {
        if (timeline != null) timeline.stop();
        stopBlinking();

        Stage stage = (Stage) root.getScene().getWindow();

        boolean wasFullScreen = stage.isFullScreen();
        boolean wasMaximized = stage.isMaximized();

        Parent startRoot = FXMLLoader.load(getClass().getResource("/com/example/wordle/start_screen.fxml"));
        stage.setScene(new Scene(startRoot));

        stage.setMaximized(wasMaximized);
        stage.setFullScreen(wasFullScreen);

        startRoot.requestFocus();
    }

    // ---- Blinking ----

    private void startBlinking() {
        if (blinkTimeline != null) return;
        blinkTimeline = new Timeline(
                new KeyFrame(Duration.millis(500), e -> {
                    blinkVisible = !blinkVisible;
                    timerLabel.setVisible(blinkVisible);
                })
        );
        blinkTimeline.setCycleCount(Timeline.INDEFINITE);
        blinkTimeline.play();
    }

    private void stopBlinking() {
        if (blinkTimeline != null) {
            blinkTimeline.stop();
            blinkTimeline = null;
        }
        blinkVisible = true;
        timerLabel.setVisible(true);
    }
}
