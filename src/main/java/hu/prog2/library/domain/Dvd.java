package hu.prog2.library.domain;

/** A DVD: only 3 days, 200 HUF per day late fee. */
public class Dvd extends LibraryItem {
    private final int durationMinutes;

    public Dvd(int id, String title, int year, int durationMinutes) {
        super(id, title, year);
        if (durationMinutes <= 0) throw new IllegalArgumentException("Duration must be positive");
        this.durationMinutes = durationMinutes;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    @Override
    public ItemType getType() {
        return ItemType.DVD;
    }

    @Override
    public int getLoanPeriodDays() {
        return 3;
    }

    @Override
    public int getDailyLateFee() {
        return 200;
    }

    @Override
    public String getDetail() {
        return String.valueOf(durationMinutes);
    }

    @Override
    public String describeDetail() {
        return durationMinutes + " min";
    }
}
