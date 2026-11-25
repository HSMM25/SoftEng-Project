package spreadsheet.domain.formula;

import java.util.List;

/** Domain model: MAX, which gives the largest argument. */
public class Max extends Function {

    public Max(List<Operand> arguments) {
        super("MAX", arguments);
    }
}
