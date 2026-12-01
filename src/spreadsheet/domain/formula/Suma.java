package spreadsheet.domain.formula;

import java.util.List;

/** Domain model: SUMA, which adds its arguments together. */
public class Suma extends Function {

    public Suma(List<Operand> arguments) {
        super("SUMA", arguments);
    }

    @Override
    protected double compute(List<Double> numbers) {
        double total = 0;
        for (double n : numbers) {
            total += n;
        }
        return total;
    }
}
