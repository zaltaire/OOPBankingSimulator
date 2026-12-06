package exceptions;

/**
 * Checked exception thrown when loading a saved game or parsing high-score
 * data fails due to corrupted, malformed, or incompatible data.
 */
public class InvalidSaveDataException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Constructs a new {@code InvalidSaveDataException} with the specified
     * detail message.
     *
     * @param msg the detail message describing the invalid save data
     */
    public InvalidSaveDataException(String msg) {
        super(msg);
    }

    /**
     * Constructs a new {@code InvalidSaveDataException} with the specified
     * detail message and underlying cause.
     *
     * @param msg   the detail message describing the invalid save data
     * @param cause the underlying {@link Throwable} that caused the failure
     */
    public InvalidSaveDataException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
