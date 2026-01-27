package com.example.wordle;

import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class TimeAttackController {

    @FXML private StackPane root;
    @FXML private GridPane grid;
    @FXML private Label message;
    @FXML private Label timerLabel;
    @FXML private Label scoreLabel;
    @FXML private StackPane overlay;
    @FXML private Label overlayTitle;
    @FXML private Label overlayTries;
    @FXML private Label overlayScore;
    @FXML private Label overlayWord;


    private final Label[][] cells = new Label[6][5];
    private int currentRow = 0;
    private int currentCol = 0;

    private final Dictionary dictionary = new Dictionary();
    private final Set<String> usedWords = new HashSet<>();
    private final Set<String> usedKeywords = new HashSet<>();
    private String keyword;
    private int points;
    private boolean gameOver = false;
    private static final int START_TIME = 90;
    private int timeLeft = START_TIME;
    private Timeline timeline;


    @FXML
    public void initialize() {
        createGrid();


        // Key-Handling hierhin verschoben:
        root.setFocusTraversable(true);
        root.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyPressed);
        root.requestFocus();
        timerLabel.setText("Time: " + timeLeft);
        pickNewKeyword();
        usedKeywords.add(keyword);
        startTimer();
    }

    private void createGrid() {
        grid.getChildren().clear();
        grid.setHgap(10);
        grid.setVgap(10);

        for (int row = 0; row < 6; row++) {
            for (int col = 0; col < 5; col++) {
                Label cell = new Label();
                cell.setMinSize(50, 50);
                cell.setPrefSize(50, 50);
                cell.setMaxSize(50, 50);
                cell.setStyle("-fx-border-color: black; -fx-alignment: center; -fx-font-size: 20;");
                cells[row][col] = cell;
                grid.add(cell, col, row);
            }
        }
    }

    private void handleKeyPressed(KeyEvent e) {
        if (gameOver) return;

        KeyCode code = e.getCode();
        if (code == KeyCode.BACK_SPACE) {
            handleBackspace();
            e.consume();
            return;
        }
        if (code == KeyCode.ENTER) {
            handleEnter();
            e.consume();
            return;
        }

        String text = e.getText();
        if (text != null && text.length() == 1) {
            char ch = Character.toUpperCase(text.charAt(0));
            if (ch >= 'A' && ch <= 'Z') {
                handleLetter(ch);
                e.consume();
            }
        }
    }

    private void handleLetter(char ch) {
        if (currentRow >= 6) return;
        if (currentCol >= 5) return;
        cells[currentRow][currentCol].setText(String.valueOf(ch));
        currentCol++;
    }

    private void handleBackspace() {
        if (currentCol <= 0) return;
        currentCol--;
        cells[currentRow][currentCol].setText("");
    }

    private void handleEnter() {
        if (currentCol < 5) {
            message.setText("Noch nicht 5 Buchstaben.");
            return;
        }

        String guess = getGuessFromRow(currentRow);
        if (!dictionary.isValidWord(guess)) {
            message.setText("Nicht in Wortliste gefunden");
            return;
        }
        if (usedWords.contains(guess)) {
            message.setText("Bereits verwendet. Neues Wort eingeben");
            return;
        }

        int[] states = Wordle.coloredGuess(guess, keyword);
        applyColors(currentRow, states);
        usedWords.add(guess);

        if (guess.equals(keyword)) {
            points++;
            scoreLabel.setText("Score: " + points);
            addTime(20);
            gameOver = true;
            pauseThen(()-> {
                gameOver=false;
                startNewRound();
            });
            return;
        }
        if (currentRow == 5) {
            message.setText("Verloren... das Wort war " + keyword);
            gameOver = true;
            pauseThen(()-> {
                gameOver=false;
                startNewRound();
            });
            return;
        }

        currentRow++;
        currentCol = 0;
        message.setText("");
    }

    private String getGuessFromRow(int row) {
        StringBuilder sb = new StringBuilder(5);
        for (int col = 0; col < 5; col++) sb.append(cells[row][col].getText());
        return sb.toString();
    }

    private void applyColors(int row, int[] states) {
        for (int col = 0; col < 5; col++) {
            Label cell = cells[row][col];
            String bg = (states[col] == 2) ? "#6aaa64" : (states[col] == 1) ? "#c9b458" : "#787c7e";
            cell.setStyle(
                    "-fx-background-color: " + bg + ";" +
                            "-fx-text-fill: white;" +
                            "-fx-border-color: black;" +
                            "-fx-alignment: center;" +
                            "-fx-font-size: 20;" +
                            "-fx-font-weight: bold;"
            );
        }
    }
    private void startTimer() {
        if (timeline != null) return;
        timeline = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> {
                    timeLeft--;
                    timerLabel.setText("Time: " + timeLeft);

                    if (timeLeft <= 0) {
                        timeline.stop();
                        gameOver = true;
                        pauseThen(() -> {
                            showTimeAttackOverlay(points,timeLeft);
                        });
                        return;
                    }

                })
        );

        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    public void backToStart () throws IOException {
        if (timeline != null) {
            timeline.stop();
        }

        // 2) Startscreen laden
        Parent startRoot = FXMLLoader.load(
                getClass().getResource("/com/example/wordle/start_screen.fxml")
        );

        // 3) Scene wechseln
        Stage stage = (Stage) root.getScene().getWindow();
        stage.setScene(new Scene(startRoot, 800, 800));

        // 4) Fokus setzen (optional, aber gut)
        startRoot.requestFocus();
    }

    private void pickNewKeyword () {
        String newWord;
        do {
            newWord = Wordprovider.getRandomWord().toUpperCase();
        } while (usedKeywords.contains(newWord));

        keyword = newWord;
        usedKeywords.add(keyword);
//        IO.println(keyword);
    }

    public void startNewRound () {
        clearGrid();
        currentCol =0;
        currentRow = 0;
        usedWords.clear();
        pickNewKeyword();
        message.setText("");
        scoreLabel.setText("Score: " + points);
        timerLabel.setText("Time: " + timeLeft);
    }

    public void clearGrid () {
        for (int row = 0; row < 6; row++) {
            for (int col = 0; col < 5; col++) {
                Label cell = cells[row][col];
                cell.setText("");
                cell.setStyle(
                        "-fx-border-color: black;" +
                                "-fx-alignment: center;" +
                                "-fx-font-size: 20;"
                );
            }
        }
    }
    private void pauseThen(Runnable action) {
        PauseTransition pause = new PauseTransition(Duration.seconds(0.8));
        pause.setOnFinished(e -> action.run());
        pause.play();
    }
    private void addTime(int seconds) {
        timeLeft = Math.min(timeLeft+ seconds,200);
        timerLabel.setText("Time: " + timeLeft);
    }
    private void hideOverlay() {
        overlay.setVisible(false);
        overlay.setManaged(false);
    }
    public void restartTimeAttack() {
        hideOverlay();

        points = 0;
        timeLeft = START_TIME;
        scoreLabel.setText("Score: " + points);
        timerLabel.setText("Time: " + timeLeft);


        if (timeline != null) {
            timeline.stop();
            timeline = null;
        }

        gameOver = false;
        startNewRound();
        startTimer();
        root.requestFocus();
    }
    private int calculateTimeAttackScore(int wordsSolved, int timeLeft) {
        int score = (wordsSolved * 100) + (timeLeft * 2);
        return Math.max(score, 0);
    }
    private void showTimeAttackOverlay(int wordsSolved, int timeLeft) {
        int finalScore = calculateTimeAttackScore(wordsSolved, timeLeft);
        overlayTitle.setText("Time Attack – Game Over");
        overlayScore.setText("Score: " + finalScore);
        overlayTries.setText(
                "Wörter: " + wordsSolved + "   |   Zeit: " + timeLeft + "s"
        );
        overlayWord.setText("Das Wort war: " + keyword);
        overlay.setVisible(true);
        overlay.setManaged(true);
        gameOver = true;
    }

}
