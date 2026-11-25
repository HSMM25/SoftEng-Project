package spreadsheet.domain.content;

import spreadsheet.domain.formula.FormulaComponent;
import spreadsheet.domain.value.NumberValue;
import spreadsheet.domain.value.Value;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Domain model: FormulaContent (formulaText : String).
 * A content that starts with '='. Its expression is an ordered list of FormulaComponents
 * (FormulaContent 1 ◆── 1..* {ordered} FormulaComponent, "expression").
 * The value of a formula is always a NumberValue.
 *
 * Deliverable 2 only stores and shows the formula text. Building the expression (UC10)
 * and computing the value (UC12, UC13) belong to the next deliverable, so for now the
 * expression list is empty and the value is null ("not computed yet").
 */
public class FormulaContent extends Content {
    private final String formulaText;                                   // the text after '='
    private final List<FormulaComponent> expression = new ArrayList<>();
    private NumberValue value;                                          // null until evaluated

    public FormulaContent(String text) {
        super(text);
        if (!text.startsWith("=")) {
            throw new IllegalArgumentException("A formula must start with '=': " + text);
        }
        this.formulaText = text.substring(1);
    }

    public String getFormulaText() {
        return formulaText;
    }

    /** Read-only view of the expression (empty until UC10 is implemented). */
    public List<FormulaComponent> getExpression() {
        return Collections.unmodifiableList(expression);
    }

    /** The computed value, or null if the formula has not been evaluated yet. */
    @Override
    public Value getValue() {
        return value;
    }

    public void setValue(NumberValue value) {
        this.value = value;
    }
}
