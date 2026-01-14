package com.example.wordle;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Random;

public class Wordprovider {
    public static String getRandomWord () {
        ArrayList<String> words = new ArrayList<>();            // Neue Liste anlegen für die Wörter
        InputStream in = Wordprovider.class.getClassLoader().getResourceAsStream("random_wordlist.txt"); /* Daten liegen nicht mehr als "Datei" in einem Ordner
                                                                                                                  sondern im Classpath weil sie in ressources sind */
        if (in == null) {                                                                                      // Java gib mir ein Byte Datenstrom zu ressources wordlist.txt die im Classpath liegt
            throw new RuntimeException("Wortliste nicht gefunden");
        }
        try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if(!line.isEmpty()) {
                    words.add(line.toUpperCase());
                }
            }
        }
        catch (Exception e) {
            throw new RuntimeException("Fehler beim Lesen der Wortliste", e);
        }

        if(words.isEmpty()) {
            throw new RuntimeException("Wortliste ist leer");
        }
        Random rand = new Random();
        return words.get(rand.nextInt(words.size()));
    }



}
