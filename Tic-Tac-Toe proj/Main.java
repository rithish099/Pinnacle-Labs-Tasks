import java.util.Scanner;

/**
 * Entry point of the Tic-Tac-Toe application.
 * Manages player registration, runs the gameplay loop, and allows replaying.
 */
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=================================");
        System.out.println("     Welcome to Tic-Tac-Toe!     ");
        System.out.println("=================================");

        // Get Player 1 name
        System.out.print("Enter name for Player 1 (X): ");
        String name1 = scanner.nextLine().trim();
        if (name1.isEmpty()) {
            name1 = "Player 1";
        }

        // Get Player 2 name
        System.out.print("Enter name for Player 2 (O): ");
        String name2 = scanner.nextLine().trim();
        if (name2.isEmpty()) {
            name2 = "Player 2";
        }

        Player player1 = new Player(name1, 'X');
        Player player2 = new Player(name2, 'O');

        boolean playAgain = true;

        while (playAgain) {
            Game game = new Game(player1, player2, scanner);
            game.start();

            // Clear any lingering newline in scanner buffer before reading string
            scanner.nextLine();

            // Check if they want to play again
            boolean validResponse = false;
            while (!validResponse) {
                System.out.print("\nDo you want to play another game? (y/n): ");
                String response = scanner.nextLine().trim().toLowerCase();

                if (response.equals("y") || response.equals("yes")) {
                    playAgain = true;
                    validResponse = true;
                } else if (response.equals("n") || response.equals("no")) {
                    playAgain = false;
                    validResponse = true;
                } else {
                    System.out.println("Invalid choice! Please enter 'y' for Yes or 'n' for No.");
                }
            }
        }

        System.out.println("\nThank you for playing Tic-Tac-Toe! Goodbye!");
        scanner.close();
    }
}
