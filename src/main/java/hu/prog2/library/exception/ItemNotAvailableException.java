package hu.prog2.library.exception;

/** Domain rule: an item that is already borrowed cannot be borrowed again. */
public class ItemNotAvailableException extends LibraryException {
    private static final long serialVersionUID = 1L;

    public ItemNotAvailableException(String itemTitle) {
        super("'" + itemTitle + "' is currently borrowed by someone else");
    }
}
