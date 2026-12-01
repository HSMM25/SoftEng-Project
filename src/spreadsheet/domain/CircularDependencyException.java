package spreadsheet.domain;

import java.util.List;

/**
 * UC11 3a: the formula would make a cell depend on itself, directly (A1 = A1 + 1)
 * or through other cells (A1 = B1, B1 = A1 + 2). It lists the cells of the loop.
 */
public class CircularDependencyException extends FormulaException {
    private final List<Coordinate> cycle;

    public CircularDependencyException(List<Coordinate> cycle) {
        super("Circular dependency: " + describe(cycle));
        this.cycle = List.copyOf(cycle);
    }

    /** The cells of the loop in order; the first cell is repeated at the end (A1, B1, A1). */
    public List<Coordinate> getCycle() {
        return cycle;
    }

    private static String describe(List<Coordinate> cycle) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cycle.size(); i++) {
            if (i > 0) {
                sb.append(" -> ");
            }
            sb.append(cycle.get(i));
        }
        return sb.toString();
    }
}
