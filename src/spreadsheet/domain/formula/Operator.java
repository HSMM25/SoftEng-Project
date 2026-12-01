package spreadsheet.domain.formula;

import spreadsheet.domain.EvaluationException;

import java.util.List;

/** Domain model: Operator (symbol : {+, -, *, /}). */
public class Operator extends FormulaComponent {
    private final char symbol;

    public Operator(char symbol) {
        if (!isOperator(symbol)) {
            throw new IllegalArgumentException("Unknown operator: " + symbol);
        }
        this.symbol = symbol;
    }

    public static boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/';
    }

    public char getSymbol() {
        return symbol;
    }

    /** UC13 step 3: applies the operator to the two numbers on top of the stack. */
    @Override
    public void evaluate(List<Double> stack, CellValueSource cells) throws EvaluationException {
        double right = stack.remove(stack.size() - 1);
        double left = stack.remove(stack.size() - 1);
        stack.add(apply(left, right));
    }

    public double apply(double left, double right) throws EvaluationException {
        switch (symbol) {
            case '+':
                return left + right;
            case '-':
                return left - right;
            case '*':
                return left * right;
            default:                                   // '/'
                if (right == 0) {
                    throw new EvaluationException(EvaluationException.DIVISION_BY_ZERO, "division by zero"); // UC13 3a
                }
                return left / right;
        }
    }

    @Override
    public String toString() {
        return String.valueOf(symbol);
    }
}
