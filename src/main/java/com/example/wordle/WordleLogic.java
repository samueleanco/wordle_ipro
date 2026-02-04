package com.example.wordle;

/** Enthält die reine Wordle-Auswertelogik (ohne GUI). */
public final class WordleLogic {
    private WordleLogic() {}

    /**
     * Bewertet einen Guess gegenüber dem Keyword.
     * @param guess Tipp (z.B. "APPLE")
     * @param keyword Lösung (z.B. "ALIEN")
     * @return Status pro Position: 2=grün, 1=gelb, 0=grau
     */
    public static int[] coloredGuess(String guess, String keyword) {
        int[] count = new int[26];
        int[] color = new int[keyword.length()];

        // Buchstaben im Keyword zählen
        for (int i = 0; i < keyword.length(); i++) {
            count[keyword.charAt(i) - 'A']++;
        }

        // Grün zuerst (verbraucht Buchstaben)
        for (int i = 0; i < keyword.length(); i++) {
            char g = guess.charAt(i);
            if (g == keyword.charAt(i)) {
                color[i] = 2;
                count[g - 'A']--;
            }
        }

        // Dann Gelb (nur wenn noch Vorkommen übrig)
        for (int i = 0; i < keyword.length(); i++) {
            if (color[i] == 2) continue;

            char g = guess.charAt(i);
            int idx = g - 'A';
            if (count[idx] > 0) {
                color[i] = 1;
                count[idx]--;
            }
        }

        return color;
    }

}
