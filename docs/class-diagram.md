# UML class diagram

GitHub and GitLab render this Mermaid diagram directly. The editable PlantUML version is in
[`class-diagram.puml`](class-diagram.puml).

Visibility: `+` public, `-` private, `#` protected. Getters of simple fields are left out to keep the diagram readable.

```mermaid
classDiagram
    direction TB

    class LibraryItem {
        <<abstract>>
        -int id
        -String title
        -int year
        #LibraryItem(int id, String title, int year)
        +getType()* ItemType
        +getLoanPeriodDays()* int
        +getDailyLateFee()* int
        +getDetail()* String
        +describeDetail()* String
        +calculateLateFee(int daysLate) int
        +compareTo(LibraryItem other) int
    }
    class Comparable~LibraryItem~ {
        <<interface>>
        +compareTo(LibraryItem other) int
    }
    class Book {
        -String author
        +getLoanPeriodDays() int
        +getDailyLateFee() int
    }
    class Magazine {
        +int MAX_LATE_FEE$
        -int issueNumber
        +calculateLateFee(int daysLate) int
    }
    class Dvd {
        -int durationMinutes
        +getLoanPeriodDays() int
        +getDailyLateFee() int
    }
    class ItemType {
        <<enumeration>>
        BOOK
        MAGAZINE
        DVD
    }
    class Member {
        +int MAX_ACTIVE_LOANS$
        -int id
        -String name
        -String email
        +setEmail(String email) void
    }
    class Loan {
        -LibraryItem item
        -Member member
        -LocalDate loanDate
        -LocalDate dueDate
        -LocalDate returnDate
        +isActive() boolean
        +isOverdue(LocalDate today) boolean
        +daysLate(LocalDate date) int
        +close(LocalDate date) int
    }
    class ItemFactory {
        -int nextId
        +create(ItemType, String, int, String) LibraryItem
        +restore(ItemType, int, String, int, String) LibraryItem
    }
    class LibraryService {
        -List~LibraryItem~ items
        -List~Member~ members
        -List~Loan~ loans
        +load() void
        +save() void
        +addItem(ItemType, String, int, String) LibraryItem
        +addMember(String, String) Member
        +borrow(int memberId, int itemId, LocalDate) Loan
        +returnItem(int itemId, LocalDate) int
        +getItems(Comparator~LibraryItem~) List~LibraryItem~
        +searchByTitle(String) List~LibraryItem~
        +getActiveLoans() List~Loan~
    }
    class LibraryRepository {
        <<interface>>
        +load() LibraryData
        +save(LibraryData) void
        +isEmpty() boolean
    }
    class TextFileRepository {
        -Path itemsFile
        -Path membersFile
        -Path loansFile
        +load() LibraryData
        +save(LibraryData) void
    }
    class LibraryData {
        <<record>>
        +items() List~LibraryItem~
        +members() List~Member~
        +loans() List~Loan~
    }
    class ConsoleMenu {
        -LibraryService service
        -Scanner scanner
        +run() void
    }
    class App {
        +main(String[] args)$ void
    }
    class LibraryException {
        <<checked>>
    }
    class ItemNotAvailableException
    class LoanLimitExceededException

    Comparable <|.. LibraryItem
    LibraryItem <|-- Book
    LibraryItem <|-- Magazine
    LibraryItem <|-- Dvd
    LibraryItem ..> ItemType

    Loan "0..*" --> "1" LibraryItem : item
    Loan "0..3" --> "1" Member : active loans

    LibraryService "1" o-- "0..*" LibraryItem : items
    LibraryService "1" o-- "0..*" Member : members
    LibraryService "1" *-- "0..*" Loan : loans
    LibraryService --> "1" ItemFactory : factory
    LibraryService --> "1" LibraryRepository : repository

    ItemFactory ..> Book : creates
    ItemFactory ..> Magazine : creates
    ItemFactory ..> Dvd : creates

    LibraryRepository <|.. TextFileRepository
    TextFileRepository --> "1" ItemFactory : uses
    TextFileRepository ..> LibraryData

    ConsoleMenu --> "1" LibraryService
    App ..> ConsoleMenu

    LibraryException <|-- ItemNotAvailableException
    LibraryException <|-- LoanLimitExceededException
    LibraryService ..> LibraryException : throws
```

## Reading the relationships

| Relationship | Kind | Multiplicity | Meaning |
|---|---|---|---|
| `Book`, `Magazine`, `Dvd` → `LibraryItem` | inheritance | – | every concrete item *is a* library item |
| `LibraryItem` → `Comparable<LibraryItem>` | realization | – | items have a natural order (by title) |
| `TextFileRepository` → `LibraryRepository` | realization | – | the file storage fulfils the storage contract |
| `Loan` → `LibraryItem` | association | many loans – 1 item | an item can be borrowed many times over time, but only one loan is active |
| `Loan` → `Member` | association | 0..3 active loans – 1 member | a member can hold at most 3 items at once |
| `LibraryService` ◇ `LibraryItem`, `Member` | aggregation | 1 – 0..* | the service manages them |
| `LibraryService` ◆ `Loan` | composition | 1 – 0..* | loans only exist inside the service, they are created by `borrow()` |
| `ItemFactory` ⇢ concrete items | dependency (creates) | – | the factory is the only class that calls `new Book/Magazine/Dvd` |
