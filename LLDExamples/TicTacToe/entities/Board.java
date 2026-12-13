package LLDExamples.TicTacToe.entities;
import LLDExamples.TicTacToe.enums.Symbol;
import LLDExamples.TicTacToe.exceptions.InvalidMoveException;

public class Board {
    private final Cell[][] grid;
    private final int size;

    public Board(int size){
        this.size = size;
        this.grid = new Cell[size][size];
        initializeBoard();
    }

    private void initializeBoard(){
        for(int i=0;i<size;i++){
            for(int j=0;j<size;j++){
                grid[i][j] = new Cell();
            }
        }
    }

    public void placeSymbol(int row, int col, Symbol Symbol){
        // TODO: Place `symbol` at (row, col).
        // Validate the position, then set the symbol on that cell.
    }

    public boolean isCellEmpty(int row, int column){
        // TODO: Return true if the cell at (row, col) has no symbol yet.
        // Validate the position first.
        return false;
    }

    public boolean isFull(){
        // TODO: Return true when no cell on the board is empty.
        return false;
    }

    public int getSize(){
        return size;
    }

    private void validatePosition(int row, int col){
        if(row<0||row>=size||col<0||col>=size){
            throw new InvalidMoveException(
                "Position (" + row + ", " + col + ") is out of bounds"
            );
        }
    }

    public void printBoard() {
        System.out.println();
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                System.out.print(" " + grid[i][j].getSymbol().getDisplayChar() + " ");
                if (j < size - 1) System.out.print("|");
            }
            System.out.println();
            if (i < size - 1) {
                System.out.println(new String(new char[size * 4 - 1]).replace('\0', '-'));
            }
        }
        System.out.println();
    }
}
