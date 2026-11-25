package spreadsheet.domain.formula;

/** Domain model: Operator (symbol : {+, -, *, /}). */
public class Operator extends FormulaComponent {
    private final char symbol;

    public Operator(char symbol) {
        if (symbol != '+' && symbol != '-' && symbol != '*' && symbol != '/') {
            throw new IllegalArgumentException("Unknown operator: " + symbol);
        }
        this.symbol = symbol;
    }

    public char getSymbol() {
        return symbol;
    }

    @Override
    public String toString() {
        return String.valueOf(symbol);
    }
}
