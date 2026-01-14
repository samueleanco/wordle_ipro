## Wordle


## Description
This project is a Wordle-inspired word guessing game implemented in Java and played directly in the terminal.

The player has six attempts to guess a randomly selected five-letter English word.
After each guess, the game provides visual feedback using colored output:

🟩 Green: correct letter in the correct position

🟨 Yellow: correct letter in the wrong position

⬜ Gray: letter not contained in the word

The solution word is chosen randomly from a text file, making each game different.

This project was developed as part of a learning / university project to practice Java fundamentals, file handling, and clean program structure.

## Features
Terminal-based Wordle gameplay

Random solution word loaded from a .txt file

Correct Wordle letter validation (handles duplicate letters correctly)

Colored terminal output (ANSI escape codes)

Input validation (only 5-letter words, A–Z)

Clean separation of responsibilities:

Wordle → game logic

WordProvider → word loading and randomness**
## Visuals
TBA
## Installation
Within a particular ecosystem, there may be a common way of installing things, such as using Yarn, NuGet, or Homebrew. However, consider the possibility that whoever is reading your README is a novice and would like more guidance. Listing specific steps helps remove ambiguity and gets people to using your project as quickly as possible. If it only runs in a specific context like a particular programming language version or operating system or has dependencies that have to be installed manually, also add a Requirements subsection.

## Usage
1. Start the program

2. Enter a 5-letter word when prompted

3. After each guess, colored feedback is shown

4. You win if you guess the word within 6 attempts
## Support
Tell people where they can go to for help. It can be any combination of an issue tracker, a chat room, an email address, etc.

## Roadmap
If you have ideas for releases in the future, it is a good idea to list them in the README.

## Contributing
State if you are open to contributions and what your requirements are for accepting them.

For people who want to make changes to your project, it's helpful to have some documentation on how to get started. Perhaps there is a script that they should run or some environment variables that they need to set. Make these steps explicit. These instructions could also be useful to your future self.

You can also document commands to lint the code or run tests. These steps help to ensure high code quality and reduce the likelihood that the changes inadvertently break something. Having instructions for running tests is especially helpful if it requires external setup, such as starting a Selenium server for testing in a browser.

## Authors and acknowledgment
Author: Samuele Ancona
Inspired by original NYTimes Wordle Game

## License
For open source projects, say how it is licensed.

## Project status
If you have run out of energy or time for your project, put a note at the top of the README saying that development has slowed down or stopped completely. Someone may choose to fork your project or volunteer to step in as a maintainer or owner, allowing your project to keep going. You can also make an explicit request for maintainers.
