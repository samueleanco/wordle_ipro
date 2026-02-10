package com.example.wordle;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class ConnectDB {

    // 1) Wo liegt die DB-Datei?
    private static final String DB_URL = "jdbc:sqlite:mydb.db";

    // 2) Verbindung herstellen
    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(DB_URL);
    }

    // 3) Tabelle sicherstellen
    public static void init() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS scores (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    played_at TEXT NOT NULL,
                    mode TEXT NOT NULL,
                    score INTEGER NOT NULL
                )
            """);

        } catch (Exception e) {
            throw new RuntimeException("DB Init fehlgeschlagen", e);
        }
    }
}
