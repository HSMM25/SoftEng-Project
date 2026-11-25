package spreadsheet.domain.formula;

import java.util.List;

/** Domain model: SUMA, which adds its arguments together. */
public class Suma extends Function {

    public Suma(List<Operand> arguments) {
        super("SUMA", arguments);
    }
}
