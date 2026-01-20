package com.example.wordle;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.util.HashSet;
import java.util.Set;

public class GUI_wordle extends Application {

    private final Label[][] cells = new Label[6][5];
    private int currentRow = 0;
    private int currentCol = 0;
    private final Label message = new Label();
    private final Dictionary dictionary = new Dictionary();
    private final Set<String> usedWords = new HashSet<>();
    private final String keyword = Wordprovider.getRandomWord().toUpperCase();
    private boolean gameOver = false;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        message.setStyle("-fx-font-size: 14;");

        Label title = new Label("Welcome to Wordle :)");
        title.setStyle("-fx-font-size: 28; -fx-font-weight: bold");

        GridPane grid = createGrid();
        grid.setAlignment(Pos.CENTER);

        VBox content = new VBox(20);
        content.setAlignment(Pos.CENTER);
        content.getChildren().addAll(title, grid, message);

        StackPane root = new StackPane();
        root.getChildren().add(content);
        StackPane.setAlignment(content, Pos.CENTER);
        content.setTranslateY(-100);

        Scene scene = new Scene(root, 800, 800);
        scene.setOnKeyPressed(e -> {
            switch (e.getCode()) {
                case BACK_SPACE -> handleBackspace();
                case ENTER -> handleEnter();
                default -> {
                    String text = e.getText();
                    if (text != null && text.length() == 1) {
                        char ch = Character.toUpperCase(text.charAt(0));
                        if (ch >= 'A' && ch <= 'Z') {
                            handleLetter(ch);
                        }
                    }
                }
            }
        });
        primaryStage.setTitle("Worlde");
        Image icon = new Image(getClass().getResourceAsStream("/wordle_icon.png"));
        primaryStage.getIcons().add(icon);

        // primaryStage.setMaximized(true);

        primaryStage.setScene(scene);
        primaryStage.show();
        root.requestFocus();


    }


    GridPane createGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        for (int row = 0; row < 6; row++) {
            for (int col = 0; col < 5; col++) {
                Label cell = new Label("");
                cell.setMinSize(50, 50);
                cell.setStyle("-fx-border-color: black;" + "-fx-alignment: center;" + "-fx-font-size: 20;");
                cells[row][col] = cell;
                grid.add(cell, col, row);

            }
        }
        return grid;
    }

    private void handleLetter(char ch) {
        if (gameOver) return;

        if (currentRow >= 6) return;
        if (currentCol >= 5) return;

        cells[currentRow][currentCol].setText(String.valueOf(ch));
        currentCol++;
    }

    private void handleBackspace() {
        if (gameOver) return;

        if (currentCol <= 0) return;

        currentCol--;
        cells[currentRow][currentCol].setText("");
    }

    private void handleEnter() {
        if (gameOver) return;

        if (currentCol < 5) {
            message.setText("Noch nicht 5 Buchstaben.");
            return;
        }

        String guess = getGuessFromRow(currentRow);
        message.setText("Du hast geraten: " + guess);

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

        if (guess.equals(keyword)) {
            message.setText("GEWONNEN");
            gameOver = true;
            return;
        }
        if (currentRow == 5) {
            message.setText("Verloren... das Wort war " + keyword );
            gameOver= true;
            return;

        }

        // vorerst: einfach nächste Zeile (später nur wenn valid + Farben)
        currentRow++;
        currentCol = 0;
        ;
    }

    private String getGuessFromRow(int row) {
        StringBuilder sb = new StringBuilder(5);
        for (int col = 0; col < 5; col++) {
            String t = cells[row][col].getText();
            sb.append(t == null ? "" : t);
        }
        return sb.toString();
    }

    private void applyColors(int row, int[] states) {
        for (int col = 0; col < 5; col++) {
            Label cell = cells[row][col];

            String bg;
            if (states[col] == 2) {
                bg = "#6aaa64";   // grün
            } else if (states[col] == 1) {
                bg = "#c9b458";   // gelb
            } else {
                bg = "#787c7e";   // grau
            }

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
}
