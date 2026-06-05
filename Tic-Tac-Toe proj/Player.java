/**
 * Represents a Tic-Tac-Toe player with a name and a mark symbol ('X' or 'O').
 */
public class Player {
    private final String name;
    private final char symbol;

    /**
     * Constructor for Player.
     * 
     * @param name   the player's name
     * @param symbol the player's mark symbol ('X' or 'O')
     */
    public Player(String name, char symbol) {
        this.name = name;
        this.symbol = symbol;
    }

    /**
     * Gets the player's name.
     * 
     * @return the name string
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the player's mark symbol.
     * 
     * @return the character symbol
     */
    public char getSymbol() {
        return symbol;
    }
}
