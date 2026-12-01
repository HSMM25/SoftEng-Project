package spreadsheet.domain;

/**
 * Thrown when a value cannot be worked out (UC7 3a/3b, UC13 1a and 3a): a formula divides
 * by zero, refers to a cell with non-numeric text, or refers to a cell whose value is an error.
 *
 * It carries a short error code (e.g. "#DIV/0") that is shown in the table, and a longer
 * message that explains the problem to the user.
 */
public class EvaluationException extends Exception {
    public static final String DIVISION_BY_ZERO = "#DIV/0";
    public static final String NOT_A_NUMBER = "#VALUE";
    public static final String NUMBER_TOO_BIG = "#NUM";

    private final String code;

    public EvaluationException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
