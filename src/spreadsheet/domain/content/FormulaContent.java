package spreadsheet.domain.content;

import spreadsheet.domain.Coordinate;
import spreadsheet.domain.EvaluationException;
import spreadsheet.domain.FormulaSyntaxException;
import spreadsheet.domain.formula.CellValueSource;
import spreadsheet.domain.formula.FormulaComponent;
import spreadsheet.domain.formula.parser.FormulaParser;
import spreadsheet.domain.value.ErrorValue;
import spreadsheet.domain.value.NumberValue;
import spreadsheet.domain.value.Value;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Domain model: FormulaContent (formulaText : String).
 * A content that starts with '='. Its expression is an ordered list of FormulaComponents
 * (FormulaContent 1 ◆── 1..* {ordered} FormulaComponent, "expression"), kept in postfix order.
 *
 * Creating a FormulaContent checks the syntax (UC10), so an object of this class always
 * holds a valid formula. Its value is a NumberValue, or an ErrorValue when it cannot be
 * calculated (UC13 extensions).
 */
public class FormulaContent extends Content {
    private final String formulaText;                       // the text after '='
    private final List<FormulaComponent> expression;        // postfix order
    private final Set<Coordinate> referencedCells;          // UC10 step 5 (ranges expanded)
    private Value value;                                    // null until evaluated

    /** UC10: throws FormulaSyntaxException if the formula is not well written. */
    public FormulaContent(String text) throws FormulaSyntaxException {
        super(text);
        if (!text.startsWith("=")) {
            throw new IllegalArgumentException("A formula must start with '=': " + text);
        }
        this.formulaText = text.substring(1);
        this.expression = new FormulaParser(text).parse();

        Set<Coordinate> cells = new LinkedHashSet<>();
        for (FormulaComponent component : expression) {
            component.addReferencedCells(cells);
        }
        this.referencedCells = Collections.unmodifiableSet(cells);
    }

    public String getFormulaText() {
        return formulaText;
    }

    /** Read-only view of the expression, in postfix order. */
    public List<FormulaComponent> getExpression() {
        return Collections.unmodifiableList(expression);
    }

    /** Every cell this formula uses, directly or through a range ("depends on"). */
    @Override
    public Set<Coordinate> getReferencedCells() {
        return referencedCells;
    }

    /**
     * UC13: works out the value with a stack. Each component pushes a number or
     * combines the two numbers on top. At the end exactly one number is left.
     * If anything fails, the value becomes an ErrorValue (UC13 1a, 3a).
     */
    @Override
    public void evaluate(CellValueSource cells) {
        List<Double> stack = new ArrayList<>();
        try {
            for (FormulaComponent component : expression) {
                component.evaluate(stack, cells);
            }
            double result = stack.get(0);
            if (Double.isNaN(result) || Double.isInfinite(result)) {
                throw new EvaluationException(EvaluationException.NUMBER_TOO_BIG, "the result is too big to be stored");
            }
            value = new NumberValue(result);
        } catch (EvaluationException e) {
            value = new ErrorValue(e);
        }
    }

    /** The computed value (NumberValue or ErrorValue), or null if never evaluated. */
    @Override
    public Value getValue() {
        return value;
    }
}
