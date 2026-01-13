package com.example.wordle;

public class Wordle {
    String GREEN_BG = "\u001B[42m";
    String YELLOW_BG = "\u001B[43m";
    String GRAY_BG = "\u001B[100m";
    String RESET = "\u001B[0m";

    void main() {

        String word = "punch";
        String keyword = word.toUpperCase();

        for (int j = 1; j <= 6; j++) {
            String guess = readGuess();
            if (!validGuess(guess)) {
                IO.println("Ungültige Eingabe. Genau 5 Buchstaben von A-Z");
                j--;         //falsche Eingabe wird nicht als Versuch gezählt also j--
                continue;
            }

            coloredGuess(guess, keyword);

            IO.println();
            if (guess.equals(keyword)) {
                IO.println("Gewonnen");
                break;
            }
        }
        IO.println("Verloren");
    }



    boolean validGuess(String guess) {
        if (guess == null) {
            return false;
        }
        if (guess.length() != 5) {
            return false;
        }
        for (int i = 0; i < 5; i++) {
            char c = guess.charAt(i);
            if (c < 'A' || c > 'Z') {
                return false;
            }
        }
        return true;
    }

    String readGuess () {
        return IO.readln("Guess the word: ").toUpperCase();
    }

    void coloredGuess (String guess, String keyword) {
        for (int i = 0; i < 5; i++) {
            if (guess.charAt(i) == keyword.charAt(i)) {
                IO.print(GREEN_BG + guess.charAt(i) + RESET);
            } else if (keyword.contains(String.valueOf(guess.charAt(i)))) {
                IO.print(YELLOW_BG + guess.charAt(i) + RESET);
            } else {
                IO.print(GRAY_BG + guess.charAt(i) + RESET);
            }

        }
    }
}

