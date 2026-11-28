package hu.prog2.library.domain;

/** The kinds of items the library has. */
public enum ItemType {
    BOOK("Book"),
    MAGAZINE("Magazine"),
    DVD("DVD");

    private final String displayName;

    ItemType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
