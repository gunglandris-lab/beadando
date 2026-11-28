# User stories

Users: the **librarian** of a small (school or village) library, who manages the stock and the borrowings.

| # | User story | Acceptance |
|---|---|---|
| 1 | As a librarian, I want to list every item sorted by title, year or type, so I can get an overview of the stock. | Menu 1 shows all items with their availability in the chosen order. |
| 2 | As a librarian, I want to search items by part of the title, so I can quickly answer "do you have…?" questions. | Menu 2 finds items case-insensitively. |
| 3 | As a librarian, I want to add books, magazines and DVDs, so the catalogue stays up to date. | Menu 3; invalid data (empty title, bad year, non-number issue) is rejected with a message. |
| 4 | As a librarian, I want to register members with a valid e-mail, so I know who has which item. | Menu 4; an e-mail without `@` is rejected. |
| 5 | As a librarian, I want to lend an item to a member and see its due date, which depends on the item type. | Menu 6; book 21 days, magazine 7 days, DVD 3 days. |
| 6 | As a librarian, I want the system to stop me from lending an item that is already out. | `ItemNotAvailableException` message. |
| 7 | As a librarian, I want a member to hold at most 3 items, so items circulate. | `LoanLimitExceededException` message. |
| 8 | As a librarian, I want the late fee calculated automatically when an item comes back. | Menu 7; book 50 HUF/day, DVD 200 HUF/day, magazine 30 HUF/day capped at 500 HUF. |
| 9 | As a librarian, I want to see active loans with the overdue ones marked. | Menu 8, sorted by due date. |
| 10 | As a librarian, I want all data to be kept when I close and reopen the program. | Data is saved to `data/*.txt` after every change and loaded at start. |
