package spreadsheet.domain.formula;

import java.util.List;

/** Domain model: MIN, which gives the smallest argument. */
public class Min extends Function {

    public Min(List<Operand> arguments) {
        super("MIN", arguments);
    }

    @Override
    protected double compute(List<Double> numbers) {
        double smallest = numbers.get(0);
        for (double n : numbers) {
            smallest = Math.min(smallest, n);
        }
        return smallest;
    }
}
