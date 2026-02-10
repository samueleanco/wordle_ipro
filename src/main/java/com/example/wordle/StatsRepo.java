package com.example.wordle;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.Instant;

public class StatsRepo {

    /**
     * Speichert eine Runde in der Tabelle "scores".
     * Jede Runde = eine Zeile: Zeitpunkt + Modus + Score.
     */
    public void saveScore(String mode, int score) {
        String sql = "INSERT INTO scores(played_at, mode, score) VALUES (?, ?, ?)";

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, Instant.now().toString()); // Zeitpunkt
            ps.setString(2, mode);                     // "DAILY_WORDLE" / "TIMEATTACK"
            ps.setInt(3, score);                       // Score Zahl

            ps.executeUpdate(); // führt INSERT aus

        } catch (Exception e) {
            throw new RuntimeException("Score speichern fehlgeschlagen", e);
        }
    }

    /**
     * Liefert den höchsten Score (Alltime Best) für einen Modus.
     * Wenn noch nichts gespeichert ist -> 0.
     */
    public int getBestScore(String mode) {
        String sql = "SELECT COALESCE(MAX(score), 0) AS best FROM scores WHERE mode = ?";

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, mode);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("best");
                }
                return 0;
            }

        } catch (Exception e) {
            throw new RuntimeException("Highscore lesen fehlgeschlagen", e);
        }
    }
}
