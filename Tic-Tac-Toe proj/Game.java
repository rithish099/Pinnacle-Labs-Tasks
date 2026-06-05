import java.util.Scanner;

/**
 * Coordinates the Tic-Tac-Toe game loop, turn switches, win checks, and inputs.
 */
public class Game {
    private final Board board;
    private final Player player1;
    private final Player player2;
    private Player currentPlayer;
    private final Scanner scanner;

    /**
     * Constructor for the Game.
     * 
     * @param p1      first player
     * @param p2      second player
     * @param scanner scanner instance passed from Main to avoid closing System.in
     */
    public Game(Player p1, Player p2, Scanner scanner) {
        this.board = new Board();
        this.player1 = p1;
        this.player2 = p2;
        this.currentPlayer = p1; // Player 1 (X) starts first
        this.scanner = scanner;
    }

    /**
     * Starts and executes the game loop.
     */
    public void start() {
        System.out.println("\n--- Game Started! ---");
        System.out.println(player1.getName() + " is '" + player1.getSymbol() + "'");
        System.out.println(player2.getName() + " is '" + player2.getSymbol() + "'");
        
        boolean gameRunning = true;

        while (gameRunning) {
            board.printBoard();
            System.out.println("\nIt's " + currentPlayer.getName() + "'s turn (" + currentPlayer.getSymbol() + ").");

            // Get valid move from user
            boolean movePlaced = false;
            while (!movePlaced) {
                int row = getValidCoordinate("Enter row (1-3): ");
                int col = getValidCoordinate("Enter column (1-3): ");
                
                if (board.placeMark(row, col, currentPlayer.getSymbol())) {
                    movePlaced = true;
                } else {
                    System.out.println("That cell is already occupied! Try a different one.");
                }
            }

            // Check if current player won
            if (checkWin()) {
                board.printBoard();
                System.out.println("\nCongratulations! " + currentPlayer.getName() + " (" + currentPlayer.getSymbol() + ") wins!");
                gameRunning = false;
            } 
            // Check if game is a draw
            else if (board.isFull()) {
                board.printBoard();
                System.out.println("\nIt's a draw! No more spaces left on the board.");
                gameRunning = false;
            } 
            // Otherwise, switch players and continue
            else {
                switchPlayer();
            }
        }
    }

    /**
     * Prompts the current player for a coordinate and validates that it is an integer between 1 and 3.
     * 
     * @param prompt the prompt message to display to the user
     * @return 0-indexed coordinate (0, 1, or 2)
     */
    private int getValidCoordinate(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (scanner.hasNextInt()) {
                int val = scanner.nextInt();
                if (val >= 1 && val <= 3) {
                    return val - 1; // convert to 0-indexed coordinate
                } else {
                    System.out.println("Invalid range! Please enter a number from 1 to 3.");
                }
            } else {
                System.out.println("Invalid input! Please enter a valid integer.");
                scanner.next(); // consume and discard the invalid token
            }
        }
    }

    /**
     * Alternates the current player.
     */
    private void switchPlayer() {
        currentPlayer = (currentPlayer == player1) ? player2 : player1;
    }

    /**
     * Determines if there is a winner on the board.
     * 
     * @return true if a player has aligned three symbols, false otherwise
     */
    private boolean checkWin() {
        return (checkRows() || checkColumns() || checkDiagonals());
    }

    /**
     * Checks if any row has three identical, non-empty symbols.
     * 
     * @return true if a row is completed, false otherwise
     */
    private boolean checkRows() {
        for (int i = 0; i < 3; i++) {
            if (board.getCell(i, 0) != ' ' && 
                board.getCell(i, 0) == board.getCell(i, 1) && 
                board.getCell(i, 1) == board.getCell(i, 2)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if any column has three identical, non-empty symbols.
     * 
     * @return true if a column is completed, false otherwise
     */
    private boolean checkColumns() {
        for (int i = 0; i < 3; i++) {
            if (board.getCell(0, i) != ' ' && 
                board.getCell(0, i) == board.getCell(1, i) && 
                board.getCell(1, i) == board.getCell(2, i)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if either diagonal has three identical, non-empty symbols.
     * 
     * @return true if a diagonal is completed, false otherwise
     */
    private boolean checkDiagonals() {
        // Main diagonal (top-left to bottom-right)
        if (board.getCell(0, 0) != ' ' && 
            board.getCell(0, 0) == board.getCell(1, 1) && 
            board.getCell(1, 1) == board.getCell(2, 2)) {
            return true;
        }
        // Anti-diagonal (top-right to bottom-left)
        if (board.getCell(0, 2) != ' ' && 
            board.getCell(0, 2) == board.getCell(1, 1) && 
            board.getCell(1, 1) == board.getCell(2, 0)) {
            return true;
        }
        return false;
    }
}
