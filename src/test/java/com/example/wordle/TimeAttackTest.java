package com.example.wordle;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TimeAttackTest {

    @Test
    void normalScoreCalculation() {
        TimeAttackController controller = new TimeAttackController();   //neues Objekt erstellen da die Methode zum objekt gehört, kein static
        int score = controller.calculateTimeAttackScore(3, 40);
        assertEquals(380, score); // 3*100 + 40*2
    }

    @Test
    void zeroTimeStillGivesWordPoints() {
        TimeAttackController controller = new TimeAttackController();
        int score = controller.calculateTimeAttackScore(2, 0);
        assertEquals(200, score);
    }

    @Test
    void negativeScoreIsClampedToZero() {
        TimeAttackController controller = new TimeAttackController();
        int score = controller.calculateTimeAttackScore(-1, -50);
        assertEquals(0, score);
    }



}
