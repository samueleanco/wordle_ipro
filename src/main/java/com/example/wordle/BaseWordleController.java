package com.example.wordle;

import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Gemeinsame Basis für Wordle-Modi (Grid, Tastatur, Eingabe-Flow). */


public abstract class BaseWordleController {

    @FXML protected StackPane root;
    @FXML protected GridPane grid;
    @FXML protected Label message;
    @FXML protected GridPane keyboardGrid;

    protected static final String KEY_STYLE_NEUTRAL =
            "-fx-background-color: #d3d6da;" +
                    "-fx-text-fill: black;" +
                    "-fx-font-size: 16;" +
                    "-fx-font-weight: bold;" +
                    "-fx-background-radius: 6;" +
                    "-fx-border-radius: 6;";

    protected final Label[][] cells = new Label[6][5];
    protected int currentRow = 0;
    protected int currentCol = 0;

    protected final Dictionary dictionary = new Dictionary();
    protected final Set<String> usedWords = new HashSet<>();

    protected String keyword;
    protected boolean gameOver = false;

    protected final Map<Character, Label> keyboardKeys = new HashMap<>();
    // 0=UNKNOWN, 1=GRAY, 2=YELLOW, 3=GREEN
    protected final Map<Character, Integer> keyboardState = new HashMap<>();

    /** Initialisiert Grid/Tastatur und registriert Key-Handler. Subclass ruft das in initialize() auf. */

    protected final void initBase() {
        createGrid();
        createKeyboardGrid();

        root.setFocusTraversable(true);
        root.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyPressed);
        root.requestFocus();
    }

    /** Setzt ein neues Lösungswort in {@link #keyword}. */
    protected abstract void pickNewKeyword();

    /** Wird nach einem Gewinn (erratenes Wort) aufgerufen. */
    protected abstract void onWin();

    /** Wird nach einem Verlust (6 Versuche) aufgerufen. */
    protected abstract void onLose();


    // -------- Gemeinsamer code --------
    protected void createGrid() {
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

    protected void handleKeyPressed(KeyEvent e) {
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
    /** Verarbeitet ENTER: validiert Guess, färbt Grid/Keyboard und entscheidet Win/Lose/Next-Row. */
    protected void handleLetter(char ch) {
        if (currentRow >= 6) return;
        if (currentCol >= 5) return;
        cells[currentRow][currentCol].setText(String.valueOf(ch));
        currentCol++;
    }

    protected void handleBackspace() {
        if (currentCol <= 0) return;
        currentCol--;
        cells[currentRow][currentCol].setText("");
    }

    protected void handleEnter() {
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

        int[] states = WordleLogic.coloredGuess(guess, keyword);
        applyColors(currentRow, states);
        usedWords.add(guess);

        for (int col = 0; col < 5; col++) {
            updateKeyboardKey(guess.charAt(col), states[col]);
        }

        if (guess.equals(keyword)) {
            gameOver = true;
            pauseThen(this::onWin);
            return;
        }

        if (currentRow == 5) {
            gameOver = true;
            pauseThen(this::onLose);
            return;
        }

        currentRow++;
        currentCol = 0;
        message.setText("");
    }

    protected String getGuessFromRow(int row) {
        StringBuilder sb = new StringBuilder(5);
        for (int col = 0; col < 5; col++) sb.append(cells[row][col].getText());
        return sb.toString();
    }

    protected void applyColors(int row, int[] states) {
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

    protected void clearGrid() {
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
    /** Startet eine neue Runde: Grid/Keyboard/State reset + neues Keyword. */
    protected void startNewRoundBase() {
        clearGrid();
        currentRow = 0;
        currentCol = 0;
        usedWords.clear();
        pickNewKeyword();
        message.setText("");
        resetKeyboard();
        gameOver = false;
        root.requestFocus();
    }

    protected void pauseThen(Runnable action) {
        PauseTransition pause = new PauseTransition(Duration.seconds(0.8));
        pause.setOnFinished(e -> action.run());
        pause.play();
    }

    // -------- Keyboard erstellen --------
    protected void createKeyboardGrid() {
        keyboardKeys.clear();
        keyboardState.clear();

        keyboardGrid.getChildren().clear();
        keyboardGrid.setHgap(6);
        keyboardGrid.setVgap(6);
        keyboardGrid.setAlignment(Pos.CENTER);

        String[] row1 = {"Q","W","E","R","T","Z","U","I","O","P"};
        String[] row2 = {"A","S","D","F","G","H","J","K","L"};
        String[] row3 = {"Y","X","C","V","B","N","M"};

        int cellSize = 36;

        addKeyboardRow(row1, 0, 0, cellSize);
        addKeyboardRow(row2, 1, 1, cellSize);
        addKeyboardRow(row3, 2, 2, cellSize);
    }

    protected void addKeyboardRow(String[] letters, int rowIndex, int colStart, int cellSize) {
        for (int i = 0; i < letters.length; i++) {
            Label key = new Label(letters[i]);
            key.setMinSize(cellSize, cellSize);
            key.setPrefSize(cellSize, cellSize);
            key.setMaxSize(cellSize, cellSize);
            key.setAlignment(Pos.CENTER);
            key.setStyle(KEY_STYLE_NEUTRAL);

            char c = letters[i].charAt(0);
            keyboardKeys.put(c, key);
            keyboardState.put(c, 0);
            keyboardGrid.add(key, colStart + i * 2, rowIndex, 2, 1);
        }
    }
    /**
     * Aktualisiert die Key-Farbe anhand des Guess-Status.
     * Downgrades werden verhindert (grün bleibt grün, gelb bleibt gelb).
     */
    protected void updateKeyboardKey(char letter, int guessState) {
        letter = Character.toUpperCase(letter);

        Label key = keyboardKeys.get(letter);
        if (key == null) return;

        int newRank = (guessState == 2) ? 3 : (guessState == 1) ? 2 : 1;
        int oldRank = keyboardState.getOrDefault(letter, 0);
        if (newRank <= oldRank) return; // niemals downgraden

        keyboardState.put(letter, newRank);

        String bg = (newRank == 3) ? "#6aaa64"
                : (newRank == 2) ? "#c9b458"
                : "#787c7e";

        key.setStyle(
                "-fx-background-color: " + bg + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-radius: 6;"
        );
    }

    protected void resetKeyboard() {
        for (Map.Entry<Character, Label> entry : keyboardKeys.entrySet()) {
            char c = entry.getKey();
            Label key = entry.getValue();
            keyboardState.put(c, 0);
            key.setStyle(KEY_STYLE_NEUTRAL);
        }
    }
}
