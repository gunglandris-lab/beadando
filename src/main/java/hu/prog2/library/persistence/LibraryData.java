package hu.prog2.library.persistence;

import hu.prog2.library.domain.LibraryItem;
import hu.prog2.library.domain.Loan;
import hu.prog2.library.domain.Member;

import java.util.List;

/** Everything that is saved / loaded together. A record is an immutable data holder (Java 16+). */
public record LibraryData(List<LibraryItem> items, List<Member> members, List<Loan> loans) {
}
