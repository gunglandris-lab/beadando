package hu.prog2.library.domain;

/** A book: can be kept for 3 weeks, 50 HUF per day late fee. */
public class Book extends LibraryItem {
    private final String author;

    public Book(int id, String title, int year, String author) {
        super(id, title, year);
        Validation.requireText(author, "Author");
        this.author = author.trim();
    }

    public String getAuthor() {
        return author;
    }

    @Override
    public ItemType getType() {
        return ItemType.BOOK;
    }

    @Override
    public int getLoanPeriodDays() {
        return 21;
    }

    @Override
    public int getDailyLateFee() {
        return 50;
    }

    @Override
    public String getDetail() {
        return author;
    }

    @Override
    public String describeDetail() {
        return "author: " + author;
    }
}
