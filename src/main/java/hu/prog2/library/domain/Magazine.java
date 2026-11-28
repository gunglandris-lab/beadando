package hu.prog2.library.domain;

/** A magazine issue: 1 week loan, 30 HUF per day, but the late fee is capped at 500 HUF. */
public class Magazine extends LibraryItem {
    public static final int MAX_LATE_FEE = 500;

    private final int issueNumber;

    public Magazine(int id, String title, int year, int issueNumber) {
        super(id, title, year);
        if (issueNumber <= 0) throw new IllegalArgumentException("Issue number must be positive");
        this.issueNumber = issueNumber;
    }

    public int getIssueNumber() {
        return issueNumber;
    }

    @Override
    public ItemType getType() {
        return ItemType.MAGAZINE;
    }

    @Override
    public int getLoanPeriodDays() {
        return 7;
    }

    @Override
    public int getDailyLateFee() {
        return 30;
    }

    /** Overridden: same as the default calculation, but never more than MAX_LATE_FEE. */
    @Override
    public int calculateLateFee(int daysLate) {
        return Math.min(super.calculateLateFee(daysLate), MAX_LATE_FEE);
    }

    @Override
    public String getDetail() {
        return String.valueOf(issueNumber);
    }

    @Override
    public String describeDetail() {
        return "issue no. " + issueNumber;
    }
}
