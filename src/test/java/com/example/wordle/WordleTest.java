package com.example.wordle;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
public class WordleTest {

    @Test
    void allGreen_whenGuessEqualsKeyword() {
        int [] res = Wordle.coloredGuess("ABCDE","ABCDE");
        assertArrayEquals(new int[]{2,2,2,2,2}, res);
    }

    @Test
    void allGrey_whenNoLetterMatches() {
        int [] res = Wordle.coloredGuess("AAAAA","VVVVV");
        assertArrayEquals(new int[]{0,0,0,0,0}, res);
    }

    @Test
    void yellow_whenLetterExistsButWrongPosition() {
        int [] res = Wordle.coloredGuess("ABCDE","BADEC");
        assertArrayEquals(new int[]{1,1,1,1,1}, res);
    }
    @Test
    void handlesDuplicateLetters_guessHasMoreThanKeyword() {
        // Keyword has only one 'A'
        // Guess has 3 'A's
        // One is green at position 0, the rest must become gray (not yellow),
        // because count for 'A' is used up by the green.
        int[] res = Wordle.coloredGuess("AAABC", "ADEFG");
        assertArrayEquals(new int[]{2,0,0,0,0}, res);
    }
    @Test
    void handlesDuplicateLetters_keywordHasMoreThanGuess() {
        // Keyword: AABCD (two As)
        // Guess:   BAAAE
        // Step green: pos1 = A green, pos2 = A green
        // Remaining count for A is now 0, so pos3 'A' must be gray (not yellow)
        // B exists but wrong position -> yellow at pos0
        int[] res = Wordle.coloredGuess("BAAAE", "AABCD");
        assertArrayEquals(new int[]{1,2,1,0,0}, res);
    }

}
