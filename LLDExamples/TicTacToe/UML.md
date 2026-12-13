# TicTacToe UML

```mermaid
classDiagram
    class Game {
        -Board board
        -Player[] players
        -GameStatus status
        +makeMove(int, int)
    }

    class GameStatus {
        <<enumeration>>
        IN_PROGRESS
        WINNER_X
        WINNER_O
        DRAW
    }

    class Board {
        -Cell[][] grid
        -int size
        +placeSymbol(int, int, Symbol)
        +isCellEmpty(int, int) boolean
        +isFull() boolean
    }

    class Cell {
        -Symbol symbol
        +isEmpty() boolean
    }

    class Player {
        -String name
        -Symbol symbol
    }

    class Symbol {
        <<enumeration>>
        X
        O
        EMPTY
    }

    Game *-- Board
    Game --> GameStatus
    Game --> Player
    Board *-- Cell
    Cell --> Symbol
    Player --> Symbol
```
