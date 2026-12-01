package spreadsheet.domain.formula;

import spreadsheet.domain.Coordinate;
import spreadsheet.domain.EvaluationException;

import java.util.List;
import java.util.Set;

/**
 * Domain model: FormulaComponent (abstract).
 * One piece of a formula's expression: either an Operator or an Operand.
 *
 * A formula keeps its components in postfix order (e.g. =1+2*3 is stored as 1 2 3 * +),
 * so it can be evaluated with a stack and needs no parentheses. Each component knows
 * what to do with the stack, so the formula never has to ask which kind of component
 * it is looking at (polymorphism).
 */
public abstract class FormulaComponent {

    /**
     * UC13: an operand pushes its number onto the stack; an operator takes the two
     * numbers on top of the stack and pushes the result.
     */
    public abstract void evaluate(List<Double> stack, CellValueSource cells) throws EvaluationException;

    /** UC10 step 5: adds every cell this component uses (ranges give all their cells). */
    public void addReferencedCells(Set<Coordinate> cells) {
        // operators and number literals use no cells
    }
}
