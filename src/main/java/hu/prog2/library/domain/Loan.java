package hu.prog2.library.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * One borrowing: which member borrowed which item, and when.
 * A loan is "active" until the item is returned.
 */
public class Loan {
    private final LibraryItem item;
    private final Member member;
    private final LocalDate loanDate;
    private final LocalDate dueDate;
    private LocalDate returnDate; // null while the item is still at the member

    /** New loan: the due date is calculated from the item's loan period. */
    public Loan(LibraryItem item, Member member, LocalDate loanDate) {
        this(item, member, loanDate, loanDate.plusDays(item.getLoanPeriodDays()), null);
    }

    /** Used when a loan is loaded back from a file. */
    public Loan(LibraryItem item, Member member, LocalDate loanDate, LocalDate dueDate, LocalDate returnDate) {
        if (item == null || member == null || loanDate == null || dueDate == null) {
            throw new IllegalArgumentException("Loan data must not be null");
        }
        if (dueDate.isBefore(loanDate)) throw new IllegalArgumentException("Due date is before loan date");
        if (returnDate != null && returnDate.isBefore(loanDate)) {
            throw new IllegalArgumentException("Return date is before loan date");
        }
        this.item = item;
        this.member = member;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
    }

    public LibraryItem getItem() {
        return item;
    }

    public Member getMember() {
        return member;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public boolean isActive() {
        return returnDate == null;
    }

    public boolean isOverdue(LocalDate today) {
        return isActive() && today.isAfter(dueDate);
    }

    /** Number of days after the due date (0 if not late). */
    public int daysLate(LocalDate date) {
        long days = ChronoUnit.DAYS.between(dueDate, date);
        return days > 0 ? (int) days : 0;
    }

    /**
     * Closes the loan and returns the late fee.
     * The fee depends on the real type of the item (polymorphism).
     */
    public int close(LocalDate date) {
        if (!isActive()) throw new IllegalStateException("This loan is already closed");
        if (date.isBefore(loanDate)) throw new IllegalArgumentException("Return date is before loan date");
        this.returnDate = date;
        return item.calculateLateFee(daysLate(date));
    }

    @Override
    public String toString() {
        return String.format("%s -> %s | borrowed: %s, due: %s", item.getTitle(), member.getName(), loanDate, dueDate);
    }
}
