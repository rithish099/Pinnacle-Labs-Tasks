/**
 * Represents the 3x3 Tic-Tac-Toe game board.
 * Responsible for displaying the grid, placing marks, and tracking board state.
 */
public class Board {
    private final char[][] grid;
    private static final int SIZE = 3;

    /**
     * Constructor for the Board. Initializes a clean grid.
     */
    public Board() {
        grid = new char[SIZE][SIZE];
        initializeBoard();
    }

    /**
     * Fills the board grid with spaces indicating they are empty.
     */
    public void initializeBoard() {
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                grid[i][j] = ' ';
            }
        }
    }

    /**
     * Prints the current state of the board in a clean, readable grid format.
     */
    public void printBoard() {
        System.out.println("\n    1   2   3");
        System.out.println("  -------------");
        for (int i = 0; i < SIZE; i++) {
            System.out.print((i + 1) + " | ");
            for (int j = 0; j < SIZE; j++) {
                System.out.print(grid[i][j] + " | ");
            }
            System.out.println("\n  -------------");
        }
    }

    /**
     * Places a mark ('X' or 'O') at the specified row and column.
     * Internal coordinates are 0-indexed.
     * 
     * @param row internal row index (0-2)
     * @param col internal column index (0-2)
     * @param mark character symbol representing the player
     * @return true if the mark was placed successfully, false if coordinates are invalid or space is occupied
     */
    public boolean placeMark(int row, int col, char mark) {
        if (row >= 0 && row < SIZE && col >= 0 && col < SIZE) {
            if (grid[row][col] == ' ') {
                grid[row][col] = mark;
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if the board is completely filled with no empty spaces left.
     * 
     * @return true if full, false otherwise
     */
    public boolean isFull() {
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (grid[i][j] == ' ') {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Gets the mark at the specified position.
     * 
     * @param row internal row index (0-2)
     * @param col internal column index (0-2)
     * @return the character at the specified cell
     */
    public char getCell(int row, int col) {
        if (row >= 0 && row < SIZE && col >= 0 && col < SIZE) {
            return grid[row][col];
        }
        return ' ';
    }
}
