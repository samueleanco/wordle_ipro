package com.example.wordle;

import java.util.HashSet;
import java.util.Set;

public class Wordle {
    String GREEN_BG = "\u001B[42m";
    String YELLOW_BG = "\u001B[43m";
    String GRAY_BG = "\u001B[100m";
    String RESET = "\u001B[0m";

    void main() {

        String word = Wordprovider.getRandomWord();
        String keyword = word.toUpperCase();
        Dictionary words = new Dictionary();
        Set<String> usedWords = new HashSet<>();


        for (int j = 1; j <= 6; j++) {
            String guess = readGuess();
            if (!validGuess(guess)) {
                IO.println("Ungültige Eingabe. Genau 5 Buchstaben von A-Z.") ;
                j--;         //falsche Eingabe wird nicht als Versuch gezählt also j--
                continue;
            }
            if (!words.isValidWord(guess)){
                IO.println("Nicht in Wortliste vorhanden");
                j--;
                continue;
            }
            if (usedWords.contains(guess)) {
                IO.println("Wort schon benutzt. Neues Wort eingeben");
                j--;
                continue;
            }

            int [] states = coloredGuess(guess, keyword);
            printColoredGuess(guess, states);
            usedWords.add(guess);

            IO.println();
            if (guess.equals(keyword)) {
                IO.println("Gewonnen");
                return;
            }
        }
        IO.println("Verloren");
        IO.println("Das Wort war: " +keyword);
    }



    boolean validGuess(String guess) {
        if (guess == null || guess.length() != 5) {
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

   public static int [] coloredGuess (String guess, String keyword) {
        int []count = new int[26];
        int [] color = new int[keyword.length()];       // 2=green, 1=yellow, 0=gray

        for (int i = 0; i < keyword.length(); i++) {
            count[keyword.charAt(i)- 'A']++;            // zählt die Häufigkeit der Buchstaben im Wort und speichert sie im zugehörigen Index
        }
        for (int i = 0; i< keyword.length(); i++) {     // grüne Felder deklarieren, count des Buchstaben abziehen
            char g = guess.charAt(i);
            if (g==keyword.charAt(i)) {
                color [i] = 2;
                count[g-'A']--;
            }
        }
        for (int i = 0; i< keyword.length(); i++) {     /* gelbe Felder prüfen. Wenn an Position i bei color sowieso schon eine 2 steht, also
                                                           das Feld grün ist, wird es geskippt. Falls nicht, schaut man ob der jeweilige Buchstabe im count Array
                                                           noch verfügbar ist, falls ja wird es gelb, sonst nicht
                                                        */
            if (color[i] == 2) {
                continue;
            }
            char g = guess.charAt(i);
            int idx = g - 'A';                              // hier wird geprüft ob im count array an der jeweiligen position des buchstaben ein zahl grösser 0 steht
                                                            //also ob noch ein Platz frei ist. bsp C -A gibt 2. wird geprüft ob an count [2] etwas grösser 0 steht, falls ja wird die farbe auf gelb gesetzt und count--
            if (count[idx] > 0) {
                color[i] = 1;
                count[idx]--;
            }
        }
        return color;


    }


    void printColoredGuess (String guess, int [] states) {
        for (int i = 0; i < 5; i++) {
            char g = guess.charAt(i);

            if (states[i] == 2) {
                IO.print(GREEN_BG + g + RESET);
            } else if (states[i] == 1) {
                IO.print(YELLOW_BG + g + RESET);
            } else {
                IO.print(GRAY_BG + g + RESET);
            }
        }
        IO.println();
    }


}

