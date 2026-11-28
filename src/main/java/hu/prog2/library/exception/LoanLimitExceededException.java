package hu.prog2.library.exception;

/** Domain rule: a member cannot have more than Member.MAX_ACTIVE_LOANS items at once. */
public class LoanLimitExceededException extends LibraryException {
    private static final long serialVersionUID = 1L;

    public LoanLimitExceededException(String memberName, int limit) {
        super(memberName + " already has " + limit + " borrowed items (limit reached)");
    }
}
