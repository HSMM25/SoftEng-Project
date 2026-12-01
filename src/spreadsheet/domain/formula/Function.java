package spreadsheet.domain.formula;

import spreadsheet.domain.Coordinate;
import spreadsheet.domain.EvaluationException;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Domain model: Function (abstract, name : String).
 * Takes one or more arguments in order (Function 1 ◇── 1..* {ordered} Operand).
 * An argument can be another function too, because Function is itself an Operand.
 *
 * UC13 step 2: the function first turns all its arguments into one list of numbers
 * (a range gives one number per cell), then each subclass says what to do with that
 * list in compute() (Template Method: the steps are fixed here, the last one varies).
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

    /**
     * Creates the function with the given name, or returns null if there is no such
     * function. Only SUMA, MIN, MAX and PROMEDIO exist (UC10 step 3).
     */
    public static Function create(String name, List<Operand> arguments) {
        switch (name) {
            case "SUMA":
                return new Suma(arguments);
            case "MIN":
                return new Min(arguments);
            case "MAX":
                return new Max(arguments);
            case "PROMEDIO":
                return new Promedio(arguments);
            default:
                return null;
        }
    }

    public static boolean exists(String name) {
        return name.equals("SUMA") || name.equals("MIN") || name.equals("MAX") || name.equals("PROMEDIO");
    }

    public String getName() {
        return name;
    }

    public List<Operand> getArguments() {
        return arguments;
    }

    @Override
    public double getNumber(CellValueSource cells) throws EvaluationException {
        List<Double> numbers = new ArrayList<>();
        for (Operand argument : arguments) {
            argument.addNumbers(numbers, cells);
        }
        return compute(numbers);
    }

    /** What the function does with its numbers. The list is never empty. */
    protected abstract double compute(List<Double> numbers);

    @Override
    public void addReferencedCells(Set<Coordinate> cells) {
        for (Operand argument : arguments) {
            argument.addReferencedCells(cells);
        }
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
