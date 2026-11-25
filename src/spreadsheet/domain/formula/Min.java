package spreadsheet.domain.formula;

import java.util.List;

/** Domain model: MIN, which gives the smallest argument. */
public class Min extends Function {

    public Min(List<Operand> arguments) {
        super("MIN", arguments);
    }
}
