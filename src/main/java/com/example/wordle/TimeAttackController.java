package com.example.wordle;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.util.HashSet;
import java.util.Set;

public class TimeAttackController {

    @FXML private StackPane root;
    @FXML private GridPane grid;
    @FXML private Label message;
    @FXML private Label timerLabel;


    private final Label[][] cells = new Label[6][5];
    private int currentRow = 0;
    private int currentCol = 0;

    private final Dictionary dictionary = new Dictionary();
    private final Set<String> usedWords = new HashSet<>();
    private final String keyword = Wordprovider.getRandomWord().toUpperCase();
    private boolean gameOver = false;
    private static final int START_TIME = 10;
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
            message.setText("GEWONNEN");
            gameOver = true;
            return;
        }
        if (currentRow == 5) {
            message.setText("Verloren... das Wort war " + keyword);
            gameOver = true;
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
        timeline = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> {
                    timeLeft--;
                    timerLabel.setText("Time: " + timeLeft);

                    if (timeLeft <= 0) {
                        timeline.stop();
                        gameOver = true;
                        message.setText("Zeit abgelaufen!");
                    }
                })
        );

        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

}
