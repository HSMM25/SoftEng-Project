package spreadsheet.domain.formula;

import java.util.List;

/** Domain model: MAX, which gives the largest argument. */
public class Max extends Function {

    public Max(List<Operand> arguments) {
        super("MAX", arguments);
    }

    @Override
    protected double compute(List<Double> numbers) {
        double largest = numbers.get(0);
        for (double n : numbers) {
            largest = Math.max(largest, n);
        }
        return largest;
    }
}
