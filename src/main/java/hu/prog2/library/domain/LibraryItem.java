package hu.prog2.library.domain;

/**
 * Common parent of everything that can be borrowed from the library.
 * Subclasses decide how long an item can be kept and how the late fee is calculated.
 */
public abstract class LibraryItem implements Comparable<LibraryItem> {
    private final int id;
    private final String title;
    private final int year;

    protected LibraryItem(int id, String title, int year) {
        if (id <= 0) throw new IllegalArgumentException("ID must be positive");
        Validation.requireText(title, "Title");
        if (year < 1450 || year > 2100) throw new IllegalArgumentException("Year must be between 1450 and 2100");
        this.id = id;
        this.title = title.trim();
        this.year = year;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getYear() {
        return year;
    }

    /** The kind of the item (used for saving and for display). */
    public abstract ItemType getType();

    /** How many days the item can be borrowed for. */
    public abstract int getLoanPeriodDays();

    /** Late fee for one day of delay (in HUF). */
    public abstract int getDailyLateFee();

    /** The type specific field as plain text (author, issue number, duration). Used when saving. */
    public abstract String getDetail();

    /** The type specific field in human readable form. */
    public abstract String describeDetail();

    /**
     * Default late fee: days late * daily fee.
     * Subclasses may override this (for example to cap the fee).
     */
    public int calculateLateFee(int daysLate) {
        if (daysLate <= 0) return 0;
        return daysLate * getDailyLateFee();
    }

    /** Natural ordering: alphabetical by title (case insensitive). */
    @Override
    public int compareTo(LibraryItem other) {
        return this.title.compareToIgnoreCase(other.title);
    }

    @Override
    public String toString() {
        return String.format("#%d [%s] %s (%d) - %s", id, getType().getDisplayName(), title, year, describeDetail());
    }
}
