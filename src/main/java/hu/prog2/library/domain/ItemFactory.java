package hu.prog2.library.domain;

/**
 * Factory pattern: the only place that knows which concrete class belongs to which ItemType.
 * Both the console menu (new items) and the file loader (saved items) create items through it,
 * so neither of them needs a switch on the item type.
 * It also hands out unique IDs.
 */
public class ItemFactory {
    private int nextId = 1;

    /** Creates a brand new item with the next free ID. */
    public LibraryItem create(ItemType type, String title, int year, String detail) {
        LibraryItem item = build(type, nextId, title, year, detail);
        nextId++; // only increase if the item was valid (build did not throw)
        return item;
    }

    /** Re-creates an item that already has an ID (e.g. loaded from a file). */
    public LibraryItem restore(ItemType type, int id, String title, int year, String detail) {
        LibraryItem item = build(type, id, title, year, detail);
        if (id >= nextId) nextId = id + 1; // new items must not get an ID that is already used
        return item;
    }

    private LibraryItem build(ItemType type, int id, String title, int year, String detail) {
        if (type == null) throw new IllegalArgumentException("Item type is required");
        return switch (type) {
            case BOOK -> new Book(id, title, year, detail);
            case MAGAZINE -> new Magazine(id, title, year, parseNumber(detail, "Issue number"));
            case DVD -> new Dvd(id, title, year, parseNumber(detail, "Duration"));
        };
    }

    private int parseNumber(String text, String fieldName) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException(fieldName + " must be a whole number: " + text);
        }
    }
}
