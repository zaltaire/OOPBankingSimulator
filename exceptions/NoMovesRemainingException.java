package exceptions;

/**
 * Checked exception thrown when a player attempts to spend a move
 * (change strategy or level up) after the quarter's move allowance
 * has been exhausted.
 *
 * <p>Per the game rules each quarter grants a fixed number of moves
 * ({@code GameConfig.MOVES_PER_QUARTER}); any action that would consume
 * a move while {@code movesRemaining == 0} must fail fast with this
 * exception so the controller/view can present a friendly message
 * instead of corrupting model state.</p>
 */
public class NoMovesRemainingException extends Exception {

    /** Serial version UID for deterministic serialization. */
    private static final long serialVersionUID = 1L;

    /** Default message required by the project contract. */
    private static final String DEFAULT_MESSAGE = "No moves remaining this quarter.";

    /**
     * Constructs a {@code NoMovesRemainingException} with the default
     * message "No moves remaining this quarter."
     */
    public NoMovesRemainingException() {
        super(DEFAULT_MESSAGE);
    }
}
