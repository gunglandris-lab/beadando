package hu.prog2.library.domain;

/** A registered library member. */
public class Member {
    /** A member can have at most this many items at the same time. */
    public static final int MAX_ACTIVE_LOANS = 3;

    private final int id;
    private final String name;
    private String email;

    public Member(int id, String name, String email) {
        if (id <= 0) throw new IllegalArgumentException("ID must be positive");
        Validation.requireText(name, "Name");
        this.id = id;
        this.name = name.trim();
        this.email = validateEmail(email);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    /** E-mail can be changed later, but it is validated every time. */
    public void setEmail(String email) {
        this.email = validateEmail(email);
    }

    private static String validateEmail(String email) {
        Validation.requireText(email, "E-mail");
        String trimmed = email.trim();
        if (!trimmed.contains("@") || trimmed.contains(" ")) {
            throw new IllegalArgumentException("Invalid e-mail address: " + email);
        }
        return trimmed;
    }

    @Override
    public String toString() {
        return String.format("#%d %s <%s>", id, name, email);
    }
}
