package spreadsheet.domain;

/**
 * Thrown when the user types a cell coordinate that is not "letters followed by a row number >= 1".
 * It is a checked exception because a mistyped coordinate is an expected situation
 * that the caller must handle (extensions UC4 4a, UC5 2a, UC6 2a).
 */
public class InvalidCoordinateException extends Exception {
    private final String text;

    public InvalidCoordinateException(String text) {
        super("Invalid cell coordinate '" + text + "' (expected letters followed by a row number, e.g. B7)");
        this.text = text;
    }

    public String getText() {
        return text;
    }
}
