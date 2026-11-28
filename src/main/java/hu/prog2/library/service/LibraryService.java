package hu.prog2.library.service;

import hu.prog2.library.domain.ItemFactory;
import hu.prog2.library.domain.ItemType;
import hu.prog2.library.domain.LibraryItem;
import hu.prog2.library.domain.Loan;
import hu.prog2.library.domain.Member;
import hu.prog2.library.exception.ItemNotAvailableException;
import hu.prog2.library.exception.LibraryException;
import hu.prog2.library.exception.LoanLimitExceededException;
import hu.prog2.library.persistence.LibraryData;
import hu.prog2.library.persistence.LibraryRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The "brain" of the application: holds the items, members and loans and enforces the rules.
 * It does not print anything and does not read the keyboard - that is the UI's job.
 */
public class LibraryService {
    // Ready-made orderings the UI can choose from
    public static final Comparator<LibraryItem> BY_TITLE = Comparator.naturalOrder(); // uses compareTo
    public static final Comparator<LibraryItem> BY_YEAR_NEWEST_FIRST =
            Comparator.comparingInt(LibraryItem::getYear).reversed();
    public static final Comparator<LibraryItem> BY_TYPE_THEN_TITLE =
            (a, b) -> {
                int byType = a.getType().compareTo(b.getType());
                return byType != 0 ? byType : a.compareTo(b);
            };

    private final List<LibraryItem> items = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();
    private final List<Loan> loans = new ArrayList<>();

    private final ItemFactory factory;
    private final LibraryRepository repository;
    private int nextMemberId = 1;

    public LibraryService(ItemFactory factory, LibraryRepository repository) {
        this.factory = factory;
        this.repository = repository;
    }

    // ------------------------------------------------------------ persistence

    /** Loads saved data. On the very first start it creates some demo data instead. */
    public void load() throws LibraryException {
        if (repository.isEmpty()) {
            createDemoData();
            save();
            return;
        }
        LibraryData data = repository.load();
        items.clear();
        members.clear();
        loans.clear();
        items.addAll(data.items());
        members.addAll(data.members());
        loans.addAll(data.loans());
        for (Member member : members) {
            if (member.getId() >= nextMemberId) nextMemberId = member.getId() + 1;
        }
    }

    public void save() throws LibraryException {
        repository.save(new LibraryData(items, members, loans));
    }

    private void createDemoData() {
        addItem(ItemType.BOOK, "The Hobbit", 1937, "J. R. R. Tolkien");
        addItem(ItemType.BOOK, "Clean Code", 2008, "Robert C. Martin");
        addItem(ItemType.BOOK, "A Pal utcai fiuk", 1906, "Molnar Ferenc");
        addItem(ItemType.MAGAZINE, "National Geographic", 2025, "11");
        addItem(ItemType.MAGAZINE, "Chip", 2026, "3");
        addItem(ItemType.DVD, "Interstellar", 2014, "169");
        addItem(ItemType.DVD, "The Matrix", 1999, "136");
        addMember("Kiss Anna", "anna.kiss@example.com");
        addMember("Nagy Peter", "peter.nagy@example.com");
    }

    // ------------------------------------------------------------------ items

    /** Creates the item through the factory and stores it. Throws IllegalArgumentException on invalid data. */
    public LibraryItem addItem(ItemType type, String title, int year, String detail) {
        LibraryItem item = factory.create(type, title, year, detail);
        items.add(item);
        return item;
    }

    public LibraryItem findItem(int id) throws LibraryException {
        for (LibraryItem item : items) {
            if (item.getId() == id) return item;
        }
        throw new LibraryException("No item with ID " + id);
    }

    /** All items in the requested order. Returns a copy, so the caller cannot modify our list. */
    public List<LibraryItem> getItems(Comparator<LibraryItem> order) {
        List<LibraryItem> result = new ArrayList<>(items);
        result.sort(order);
        return result;
    }

    /** Items whose title contains the text (case insensitive), sorted by title. */
    public List<LibraryItem> searchByTitle(String text) {
        String lower = text.trim().toLowerCase();
        List<LibraryItem> result = new ArrayList<>();
        for (LibraryItem item : items) {
            if (item.getTitle().toLowerCase().contains(lower)) result.add(item);
        }
        result.sort(BY_TITLE);
        return result;
    }

    public boolean isAvailable(LibraryItem item) {
        return findActiveLoan(item) == null;
    }

    // ---------------------------------------------------------------- members

    public Member addMember(String name, String email) {
        Member member = new Member(nextMemberId, name, email);
        nextMemberId++;
        members.add(member);
        return member;
    }

    public Member findMember(int id) throws LibraryException {
        for (Member member : members) {
            if (member.getId() == id) return member;
        }
        throw new LibraryException("No member with ID " + id);
    }

    public List<Member> getMembers() {
        List<Member> result = new ArrayList<>(members);
        result.sort(Comparator.comparing(Member::getName)); // lambda / method reference sorting
        return result;
    }

    // ------------------------------------------------------------------ loans

    /**
     * Borrowing. Rules:
     * - the item and the member must exist
     * - the item must not be borrowed by someone else (ItemNotAvailableException)
     * - the member can have at most Member.MAX_ACTIVE_LOANS items (LoanLimitExceededException)
     */
    public Loan borrow(int memberId, int itemId, LocalDate date) throws LibraryException {
        Member member = findMember(memberId);
        LibraryItem item = findItem(itemId);

        if (!isAvailable(item)) throw new ItemNotAvailableException(item.getTitle());
        if (getActiveLoans(member).size() >= Member.MAX_ACTIVE_LOANS) {
            throw new LoanLimitExceededException(member.getName(), Member.MAX_ACTIVE_LOANS);
        }

        Loan loan = new Loan(item, member, date);
        loans.add(loan);
        return loan;
    }

    /** Returns an item and gives back the late fee (0 if it came back on time). */
    public int returnItem(int itemId, LocalDate date) throws LibraryException {
        LibraryItem item = findItem(itemId);
        Loan loan = findActiveLoan(item);
        if (loan == null) throw new LibraryException("'" + item.getTitle() + "' is not borrowed");
        if (date.isBefore(loan.getLoanDate())) {
            throw new LibraryException("Return date cannot be before the loan date (" + loan.getLoanDate() + ")");
        }
        return loan.close(date);
    }

    /** All active loans, the one due first comes first. */
    public List<Loan> getActiveLoans() {
        List<Loan> result = new ArrayList<>();
        for (Loan loan : loans) {
            if (loan.isActive()) result.add(loan);
        }
        result.sort(Comparator.comparing(Loan::getDueDate));
        return result;
    }

    public List<Loan> getActiveLoans(Member member) {
        List<Loan> result = new ArrayList<>();
        for (Loan loan : getActiveLoans()) {
            if (loan.getMember() == member) result.add(loan);
        }
        return result;
    }

    private Loan findActiveLoan(LibraryItem item) {
        for (Loan loan : loans) {
            if (loan.isActive() && loan.getItem() == item) return loan;
        }
        return null;
    }
}
