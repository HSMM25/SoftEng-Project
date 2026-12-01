package spreadsheet.domain.value;

import spreadsheet.domain.EvaluationException;

/**
 * The value of a formula that cannot be calculated (UC13 1a and 3a, UC4 9a, UC2 7a):
 * the content is still stored, but its value is "marked as an error".
 *
 * It keeps a short code for the table (e.g. #DIV/0) and a message for the user.
 * Asking an error for its number or its text gives back the same error, so an
 * error in one cell also makes every formula that uses that cell an error.
 */
public class ErrorValue extends Value {
    private final String code;
    private final String message;

    public ErrorValue(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public ErrorValue(EvaluationException cause) {
        this(cause.getCode(), cause.getMessage());
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public double asNumber() throws EvaluationException {
        throw new EvaluationException(code, message);
    }

    @Override
    public String asText() throws EvaluationException {
        throw new EvaluationException(code, message);
    }

    @Override
    public boolean isError() {
        return true;
    }

    @Override
    public String toString() {
        return code;
    }
}
