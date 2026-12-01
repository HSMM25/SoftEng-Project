package spreadsheet.domain.formula;

import spreadsheet.domain.value.NumberValue;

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
    public double getNumber(CellValueSource cells) {
        return number;
    }

    @Override
    public String toString() {
        return NumberValue.format(number);
    }
}
