# Othello Game

A Java implementation of the classic board game Othello (Reversi) with a graphical user interface built using JavaFX.

## Overview

Othello is a strategic board game played on an 8x8 board. The player controls black pieces and the computer controls white pieces. The goal is to have more pieces of your color on the board than your opponent when the game ends.

## Features

- **JavaFX GUI**: Interactive graphical interface for gameplay
- **Gradle Build**: Easy compilation and dependency management
- **Unit Tests**: Comprehensive test suite included
- **Multiple Game Modes**: Play against AI or other players

## Requirements

- Java 25 or higher
- Gradle (included with gradlew)

## Building

Clone the repository and build using Gradle:

```bash
git clone https://github.com/abiibatouu/othello-game-21.git
cd othello-game-21
./gradlew build
```

## Running

To run the game:

```bash
./gradlew run
```

On Windows:

```cmd
gradlew.bat run
```

## Project Structure

```
src/
├── main/java/fr/univ_amu/m1info/
│   ├── board_game_library/       # Game library utilities
│   │   └── graphics/              # Graphics and UI components
│   └── othello/                   # Othello game implementation
└── test/                          # Unit tests
```

## Game Rules

1. Players alternate turns (you start with black pieces)
2. Each turn, place a piece to capture opponent's pieces
3. Pieces are captured by flanking them horizontally, vertically, or diagonally
4. If a player cannot move, their turn is skipped
5. Game ends when neither player can move
6. Player with more pieces wins

## Technologies

- **Language**: Java
- **GUI Framework**: JavaFX
- **Build Tool**: Gradle
- **Testing**: JUnit

## License

Master's degree project - Aix-Marseille Université
