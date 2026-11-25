package spreadsheet.domain.formula;

/** Domain model: NumberLiteral (number : Real), a number written directly in a formula. */
public class NumberLiteral extends Operand {
    private final double number;

    public NumberLiteral(double number) {
        this.number = number;
    }

    public double getNumber() {
        return number;
    }

    @Override
    public String toString() {
        return String.valueOf(number);
    }
}
