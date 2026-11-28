package hu.prog2.library.ui;

import hu.prog2.library.domain.ItemType;
import hu.prog2.library.domain.LibraryItem;
import hu.prog2.library.domain.Loan;
import hu.prog2.library.domain.Member;
import hu.prog2.library.exception.LibraryException;
import hu.prog2.library.service.LibraryService;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

/**
 * Console user interface. Reads the user's input, calls the service, prints the result.
 * Every expected error (wrong input, broken rule) is caught here and shown as a message,
 * so the program never crashes because of bad input.
 */
public class ConsoleMenu {
    private final LibraryService service;
    private final Scanner scanner;

    public ConsoleMenu(LibraryService service, Scanner scanner) {
        this.service = service;
        this.scanner = scanner;
    }

    public void run() {
        System.out.println("=== Library Manager ===");
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose: ");
            try {
                switch (choice) {
                    case 1 -> listItems();
                    case 2 -> searchItems();
                    case 3 -> addItem();
                    case 4 -> addMember();
                    case 5 -> listMembers();
                    case 6 -> borrow();
                    case 7 -> returnItem();
                    case 8 -> listLoans();
                    case 0 -> running = false;
                    default -> System.out.println("Unknown menu option.");
                }
            } catch (LibraryException e) {
                // our own checked exceptions: rule broken, not found...
                System.out.println("Error: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                // invalid data given to a constructor (empty title, bad e-mail...)
                System.out.println("Invalid data: " + e.getMessage());
            }
        }
        System.out.println("Goodbye!");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1) List items");
        System.out.println("2) Search items by title");
        System.out.println("3) Add item");
        System.out.println("4) Add member");
        System.out.println("5) List members");
        System.out.println("6) Borrow item");
        System.out.println("7) Return item");
        System.out.println("8) List active loans");
        System.out.println("0) Exit");
    }

    // ---------------------------------------------------------------- actions

    private void listItems() {
        System.out.println("Sort by: 1) title  2) year (newest first)  3) type, then title");
        Comparator<LibraryItem> order = switch (readInt("Sort: ")) {
            case 2 -> LibraryService.BY_YEAR_NEWEST_FIRST;
            case 3 -> LibraryService.BY_TYPE_THEN_TITLE;
            default -> LibraryService.BY_TITLE;
        };
        printItems(service.getItems(order));
    }

    private void searchItems() {
        String text = readLine("Title contains: ");
        printItems(service.searchByTitle(text));
    }

    private void addItem() throws LibraryException {
        System.out.println("Type: 1) Book  2) Magazine  3) DVD");
        ItemType type = switch (readInt("Type: ")) {
            case 1 -> ItemType.BOOK;
            case 2 -> ItemType.MAGAZINE;
            case 3 -> ItemType.DVD;
            default -> throw new LibraryException("Unknown item type");
        };
        String title = readLine("Title: ");
        int year = readInt("Year: ");
        String detail = switch (type) {
            case BOOK -> readLine("Author: ");
            case MAGAZINE -> readLine("Issue number: ");
            case DVD -> readLine("Duration (minutes): ");
        };
        LibraryItem item = service.addItem(type, title, year, detail);
        save();
        System.out.println("Added: " + item);
    }

    private void addMember() {
        String name = readLine("Name: ");
        String email = readLine("E-mail: ");
        Member member = service.addMember(name, email);
        save();
        System.out.println("Registered: " + member);
    }

    private void listMembers() {
        List<Member> members = service.getMembers();
        if (members.isEmpty()) {
            System.out.println("No members yet.");
            return;
        }
        for (Member member : members) {
            int count = service.getActiveLoans(member).size();
            System.out.println(member + " - borrowed: " + count + "/" + Member.MAX_ACTIVE_LOANS);
        }
    }

    private void borrow() throws LibraryException {
        int memberId = readInt("Member ID: ");
        int itemId = readInt("Item ID: ");
        LocalDate date = readDate("Loan date (YYYY-MM-DD, empty = today): ");
        Loan loan = service.borrow(memberId, itemId, date);
        save();
        System.out.println("Borrowed. Due date: " + loan.getDueDate()
                + " (" + loan.getItem().getLoanPeriodDays() + " days)");
    }

    private void returnItem() throws LibraryException {
        int itemId = readInt("Item ID: ");
        LocalDate date = readDate("Return date (YYYY-MM-DD, empty = today): ");
        int fee = service.returnItem(itemId, date);
        save();
        if (fee > 0) System.out.println("Returned late. Late fee: " + fee + " HUF");
        else System.out.println("Returned on time, no fee.");
    }

    private void listLoans() {
        List<Loan> loans = service.getActiveLoans();
        if (loans.isEmpty()) {
            System.out.println("No active loans.");
            return;
        }
        LocalDate today = LocalDate.now();
        for (Loan loan : loans) {
            String status = loan.isOverdue(today)
                    ? "  OVERDUE by " + loan.daysLate(today) + " days, fee so far: "
                    + loan.getItem().calculateLateFee(loan.daysLate(today)) + " HUF"
                    : "";
            System.out.println(loan + status);
        }
    }

    // ---------------------------------------------------------------- helpers

    private void printItems(List<LibraryItem> items) {
        if (items.isEmpty()) {
            System.out.println("No items found.");
            return;
        }
        for (LibraryItem item : items) {
            String status = service.isAvailable(item) ? "available" : "BORROWED";
            System.out.println(item + " - " + status);
        }
    }

    /** Saves after every change. A save error is shown, but the program keeps running. */
    private void save() {
        try {
            service.save();
        } catch (LibraryException e) {
            System.out.println("Warning: could not save data: " + e.getMessage());
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) return ""; // input ended (e.g. Ctrl+D)
        return scanner.nextLine().trim();
    }

    /** Asks again until the user types a whole number. Returns 0 (= exit) if the input ends. */
    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) return 0;
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please type a whole number.");
            }
        }
    }

    /** Empty input means today. Asks again on a wrong format. */
    private LocalDate readDate(String prompt) {
        while (true) {
            String line = readLine(prompt);
            if (line.isEmpty()) return LocalDate.now();
            try {
                return LocalDate.parse(line);
            } catch (DateTimeParseException e) {
                System.out.println("Wrong date format, example: 2026-11-28");
            }
        }
    }
}
