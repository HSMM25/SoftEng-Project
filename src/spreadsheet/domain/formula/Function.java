package spreadsheet.domain.formula;

import java.util.List;

/**
 * Domain model: Function (abstract, name : String).
 * Takes one or more arguments in order (Function 1 ◇── 1..* {ordered} Operand).
 * An argument can be another function too, because Function is itself an Operand.
 */
public abstract class Function extends Operand {
    private final String name;
    private final List<Operand> arguments;

    protected Function(String name, List<Operand> arguments) {
        if (arguments == null || arguments.isEmpty()) {
            throw new IllegalArgumentException(name + " needs at least one argument");
        }
        this.name = name;
        this.arguments = List.copyOf(arguments);    // unmodifiable copy
    }

    public String getName() {
        return name;
    }

    public List<Operand> getArguments() {
        return arguments;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(name).append('(');
        for (int i = 0; i < arguments.size(); i++) {
            if (i > 0) {
                sb.append(';');
            }
            sb.append(arguments.get(i));
        }
        return sb.append(')').toString();
    }
}
