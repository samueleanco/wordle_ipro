package com.example.wordle;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

public class Dictionary {


    Set<String> words = new HashSet<>();
    public Dictionary () {
        InputStream in = Wordprovider.class.getClassLoader().getResourceAsStream("wordle-allowed-guesses.txt");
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



    }
    public boolean isValidWord (String guess){
        return words.contains(guess.toUpperCase());
    }

}
