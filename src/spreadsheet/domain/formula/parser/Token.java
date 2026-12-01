package spreadsheet.domain.formula.parser;

/**
 * One piece of a formula's text, as found by the Tokenizer (UC10 step 2).
 * For example =SUMA(A1:B2;3)*2 gives the tokens
 * SUMA  (  A1:B2  ;  3  )  *  2
 */
public class Token {
    // the kinds of token listed in UC10 step 2
    public static final String NUMBER = "number";
    public static final String CELL = "cell reference";
    public static final String RANGE = "range";
    public static final String FUNCTION_NAME = "function name";
    public static final String OPERATOR = "operator";
    public static final String OPEN_PARENTHESIS = "(";
    public static final String CLOSE_PARENTHESIS = ")";
    public static final String SEPARATOR = ";";

    private final String type;
    private final String text;
    private final int position;     // where the token starts in the cell content (0 = the '=')

    public Token(String type, String text, int position) {
        this.type = type;
        this.text = text;
        this.position = position;
    }

    public String getType() {
        return type;
    }

    public String getText() {
        return text;
    }

    public int getPosition() {
        return position;
    }

    public boolean is(String type) {
        return this.type.equals(type);
    }

    /** True if this is the operator with the given symbol, e.g. isOperator('+'). */
    public boolean isOperator(char symbol) {
        return is(OPERATOR) && text.charAt(0) == symbol;
    }

    @Override
    public String toString() {
        return text;
    }
}
