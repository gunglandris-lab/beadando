# Library Manager

A console application for the librarian of a small library. It keeps track of **books, magazines and DVDs**,
the **members**, and who borrowed what. It calculates due dates and late fees, enforces the borrowing rules,
and saves everything to text files, so the data is kept between runs.

## Problem statement

**Users:** the librarian of a small school or village library.

**Goal:** know at any time what is in stock, who has which item, and what is overdue, without paper lists.

**Problem solved:** different item types have different rules (a DVD can be kept for 3 days, a book for 3 weeks;
late fees differ, and magazine fees are capped). Doing this by hand is slow and error-prone. The application applies
the rules automatically, stops invalid borrowings, and keeps the data safe between runs.

## Prerequisites

- Java 17 or newer (`java -version`)
- Maven 3.8 or newer (`mvn -version`)

## Build and run

```bash
mvn clean package
java -jar target/library-manager-1.0.0.jar
```

or, without building the jar:

```bash
mvn compile exec:java
```

The data is stored in the `data/` folder next to where you start the program (it is created on the first run,
with some demo items and two demo members). A different folder can be given as an argument:
`java -jar target/library-manager-1.0.0.jar my-data`.

## Sample usage

```
=== Library Manager ===

1) List items
2) Search items by title
3) Add item
4) Add member
5) List members
6) Borrow item
7) Return item
8) List active loans
0) Exit
Choose: 6
Member ID: 1
Item ID: 6
Loan date (YYYY-MM-DD, empty = today): 2026-11-01
Borrowed. Due date: 2026-11-04 (3 days)

Choose: 6
Member ID: 2
Item ID: 6
Loan date (YYYY-MM-DD, empty = today):
Error: 'Interstellar' is currently borrowed by someone else

Choose: 7
Item ID: 6
Return date (YYYY-MM-DD, empty = today): 2026-11-10
Returned late. Late fee: 1200 HUF
```

## Project structure

```
src/main/java/hu/prog2/library/
├── App.java                     entry point, wires the objects together
├── domain/                      the model: what a library consists of
│   ├── LibraryItem.java         abstract parent of all items
│   ├── Book.java, Magazine.java, Dvd.java
│   ├── ItemType.java            enum of item kinds
│   ├── Member.java, Loan.java
│   ├── ItemFactory.java         Factory pattern
│   └── Validation.java          shared input checks
├── service/LibraryService.java  business rules (borrow, return, search, sort)
├── persistence/                 saving and loading
│   ├── LibraryRepository.java   interface
│   ├── TextFileRepository.java  text file implementation
│   └── LibraryData.java         record holding all data
├── ui/ConsoleMenu.java          console interface
└── exception/                   custom exceptions
docs/                            UML diagram, user stories, release notes
```

## Implemented requirements

| Requirement | Where |
|---|---|
| **Encapsulation** | All fields are `private` (most are `final`). Constructors validate the data (`LibraryItem`, `Member`, `Loan`), so an invalid object cannot exist. `Member.setEmail` validates every change. `LibraryService` returns copies of its lists, so callers cannot change them. |
| **Abstraction** | `LibraryItem` is an abstract class (contract: loan period, daily fee, detail). `LibraryRepository` is an interface (contract: load/save). |
| **Inheritance & runtime polymorphism** | `Book`, `Magazine`, `Dvd` extend `LibraryItem` and override `getLoanPeriodDays()` and `getDailyLateFee()`; `Magazine` also overrides `calculateLateFee()` to cap the fee. `Loan.close()` calls `item.calculateLateFee(...)` on a `LibraryItem` reference - which version runs is decided at runtime. |
| **Relationships** | `Loan` → `LibraryItem` (many-to-1) and `Loan` → `Member` (0..3 active to 1) associations; `LibraryService` aggregates items and members and owns the loans (composition). See the UML diagram. |
| **Collections & generics** | `ArrayList<LibraryItem>`, `List<Loan>`, `HashMap<Integer, Member>`, `Comparator<LibraryItem>`. |
| **Sorting** | `LibraryItem implements Comparable<LibraryItem>` (by title); `Comparator.comparingInt(...).reversed()` (by year); a lambda (by type, then title); `Comparator.comparing(Loan::getDueDate)`. |
| **Exceptions** | Custom checked `LibraryException` with subclasses `ItemNotAvailableException` and `LoanLimitExceededException` (domain rules). Invalid input → `IllegalArgumentException`, caught by the menu. Wrong numbers/dates are asked again. Corrupt save files are reported with the file and line number. |
| **Persistence** | `TextFileRepository` reads and writes `items.txt`, `members.txt`, `loans.txt` with `BufferedReader`/`BufferedWriter` in **try-with-resources**. Data is saved after every change. |
| **Build** | Maven, standard directory layout, runnable jar. |
| **Testing** | Optional in this assignment; not included in v1.0.0. |

## Design pattern: Factory

**Problem:** items are created in two different places — when the librarian adds a new item in the menu, and
when the saved `items.txt` is loaded. Both places would need the same `switch` on the item type
(`BOOK → new Book(...)`, `MAGAZINE → new Magazine(...)` ...) and both would need to take care of unique IDs.
Adding a new item type would mean changing both places.

**Solution:** `ItemFactory` is the only class that knows which concrete class belongs to which `ItemType`.

| Participant | Role |
|---|---|
| `ItemFactory` | the factory: `create(...)` makes a new item with the next free ID, `restore(...)` re-creates a saved item with its old ID |
| `LibraryItem` | the product type returned by the factory |
| `Book`, `Magazine`, `Dvd` | concrete products |
| `LibraryService`, `TextFileRepository` | clients: they only work with `LibraryItem` and never call `new Book(...)` |

**Benefit:** creation logic and ID generation are in one place; the clients do not depend on the concrete classes;
adding a new item type (e.g. `AudioBook`) only requires a new subclass, a new `ItemType` value and one new line in
the factory. `restore()` also moves the ID counter past the loaded IDs, so new items never get a duplicate ID.

## Main design decisions

- **Layered packages:** `domain` (model), `service` (rules), `persistence` (storage), `ui` (console). The service
  never prints and the UI never touches files.
- **Availability is not stored in the item.** An item is available if it has no active `Loan`. This way the two
  can never contradict each other.
- **Rules that depend on the item type live in the item** (polymorphism), rules about the library as a whole
  (limit of 3 loans, item already out) live in `LibraryService`.
- **Repository interface:** the service only knows `LibraryRepository`, so the text files could be replaced with
  JSON or a database without changing the service.
- **Checked custom exceptions** for expected domain errors, so the compiler forces the UI to handle them.
- **If loading fails, the program stops** instead of starting empty — otherwise the next save would overwrite the
  user's data.

## Known limitations

- Single user, no login; the librarian is trusted.
- Items and members cannot be deleted or edited (except a member's e-mail in code).
- `;` is not allowed in text fields because it is the file separator.
- Fees are calculated but payment is not tracked.
- Console interface only.
- No automated tests yet.

## Documentation

- [UML class diagram](docs/class-diagram.md) (Mermaid, renders on GitHub/GitLab) — editable source: [docs/class-diagram.puml](docs/class-diagram.puml)
- [User stories](docs/user-stories.md)
- [Release notes v1.0.0](docs/release-notes.md)

## Contributors

- Gungl András (Neptun: MRHI7H)

## License

MIT - see [LICENSE](LICENSE).
