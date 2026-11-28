package hu.prog2.library.domain;

/** Small helper for checks that several domain classes need. */
public final class Validation {
    private Validation() {
    }

    /**
     * Text must not be empty and must not contain ';' because ';' is the separator in the save files.
     */
    public static void requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be empty");
        }
        if (value.contains(";")) {
            throw new IllegalArgumentException(fieldName + " must not contain ';'");
        }
    }
}
