package spreadsheet.domain.formula;

import spreadsheet.domain.EvaluationException;

import java.util.List;

/**
 * Domain model: Operand (abstract).
 * Something an operator works on: a NumberLiteral, a CellReference, a CellRange or a Function.
 */
public abstract class Operand extends FormulaComponent {

    /** UC13 step 1: the number this operand stands for. */
    public abstract double getNumber(CellValueSource cells) throws EvaluationException;

    /**
     * UC13 step 1 for function arguments: adds this operand's numbers to the list.
     * Most operands give one number; a CellRange overrides this to give one per cell.
     */
    public void addNumbers(List<Double> numbers, CellValueSource cells) throws EvaluationException {
        numbers.add(getNumber(cells));
    }

    @Override
    public void evaluate(List<Double> stack, CellValueSource cells) throws EvaluationException {
        stack.add(getNumber(cells));
    }
}
