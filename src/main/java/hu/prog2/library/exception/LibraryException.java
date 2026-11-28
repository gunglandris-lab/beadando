package hu.prog2.library.exception;

/**
 * Checked exception for every expected problem in the library
 * (not found, rule broken, file cannot be read...).
 * Because it is checked, the compiler forces the caller to handle it.
 */
public class LibraryException extends Exception {
    private static final long serialVersionUID = 1L;

    public LibraryException(String message) {
        super(message);
    }

    public LibraryException(String message, Throwable cause) {
        super(message, cause);
    }
}
