# Wordle (JavaFX)

A Wordle-inspired word guessing game implemented in **Java** with a **JavaFX graphical user interface**.

Players try to guess a hidden **five-letter English word** while receiving classic Wordle-style feedback.  
The game includes multiple modes and a **persistent highscore system stored in a SQLite database**.

---

## Description

This project was developed as part of a **university learning project** to practice:

- Java fundamentals
- JavaFX GUI development
- clean program structure
- file handling (loading word lists)
- persistence using a database (SQLite)

Each game selects solution words randomly from a word list, ensuring replayability.

---

## Features

### Gameplay

- 5-letter English words
- Correct Wordle feedback:
    - 🟩 Green – correct letter in the correct position
    - 🟨 Yellow – correct letter in the wrong position
    - ⬜ Gray – letter not contained in the word
- Correct handling of duplicate letters
- Input validation (A–Z only, exactly 5 letters)

### Game Modes

- **Daily Wordle**
    - One word per game
    - No time limit
    - Standard Wordle gameplay

- **Time Attack**
    - 90-second countdown
    - Guess as many words as possible before time runs out
    - Score increases for each correctly guessed word

### Highscore System

- Persistent highscores using **SQLite**
- Scores are saved automatically after each game
- Highscores remain available across application restarts

---

## Tech Stack

- Java (JDK 17 or newer)
- JavaFX
- Maven
- SQLite (JDBC)

---

## Requirements

- Java JDK 17 or newer
- Maven (or Maven Wrapper included in the project)
- No external database setup required

---

## Installation & Build

Clone the repository:

```bash
git clone <repository-url>
cd <project-folder>
```

Build the project:

```bash
./mvnw clean package
```

On Windows:

```bash
mvnw.cmd clean package
```

---

## Usage

Run from IDE:

- Start `Main.java`
- Alternatively: `GUI_Wordle.java`

Run the packaged JAR:

```bash
# If you built the shaded (fat) JAR, run the "-shaded.jar" file:
java -jar target/Wordle-*-shaded.jar

```

---

## Database (Highscores)

- Database type: SQLite
- Database file: `mydb`
- Created automatically on first application start

The database stores highscores for:

- Daily Wordle
- Time Attack

No manual database setup is required.

---

## Project Structure

- `Main` – application entry point
- `GUI_Wordle` – JavaFX application
- Controllers – UI logic
- Game logic – Wordle rules and validation
- `WordProvider` – word loading and randomness
- Database – SQLite highscore persistence

---

## Authors and Acknowledgment

Author: Samuele Ancona  
Inspired by the original Wordle (New York Times)

---

## Project Status

Final university project version.  
Feature-complete.
