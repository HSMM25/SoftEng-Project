package spreadsheet.domain.content;

import spreadsheet.domain.Coordinate;
import spreadsheet.domain.formula.CellValueSource;
import spreadsheet.domain.value.Value;

import java.util.Set;

/**
 * Domain model: Content (abstract, textualRepresentation : String).
 * Whatever the user types into a cell, kept as text.
 * Specialised into NumericalContent, TextContent and FormulaContent.
 * Every content has one Value (Content 1 ── 1 Value).
 */
public abstract class Content {
    private final String textualRepresentation;

    protected Content(String textualRepresentation) {
        if (textualRepresentation == null) {
            throw new IllegalArgumentException("Content text cannot be null");
        }
        this.textualRepresentation = textualRepresentation;
    }

    /** Exactly what the user typed, e.g. "12", "hello" or "=A1+B1". */
    public String getTextualRepresentation() {
        return textualRepresentation;
    }

    /** What this content works out to. */
    public abstract Value getValue();

    /**
     * The cells this content uses. Numbers and text use none; FormulaContent overrides
     * this. The derived association "depends on" is worked out from these sets.
     */
    public Set<Coordinate> getReferencedCells() {
        return Set.of();
    }

    /**
     * UC13: recalculates the value. Numbers and text never change, so there is nothing
     * to do; FormulaContent overrides this.
     */
    public void evaluate(CellValueSource cells) {
    }

    @Override
    public String toString() {
        return textualRepresentation;
    }
}
