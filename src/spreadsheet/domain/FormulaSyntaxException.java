package spreadsheet.domain;

/**
 * UC10 3a / 4a: the formula breaks a syntax rule (unknown function, missing operand,
 * unpaired parenthesis, invalid coordinate...).
 * The position says where the problem is in the formula (0 is the '=' sign).
 */
public class FormulaSyntaxException extends FormulaException {
    private final int position;

    public FormulaSyntaxException(String message, int position) {
        super(message);
        this.position = position;
    }

    /** Index of the character where the error was found (0 = the '=' sign). */
    public int getPosition() {
        return position;
    }
}
