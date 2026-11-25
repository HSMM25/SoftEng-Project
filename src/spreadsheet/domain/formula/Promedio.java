package spreadsheet.domain.formula;

import java.util.List;

/** Domain model: PROMEDIO, which gives the average of its arguments. */
public class Promedio extends Function {

    public Promedio(List<Operand> arguments) {
        super("PROMEDIO", arguments);
    }
}
