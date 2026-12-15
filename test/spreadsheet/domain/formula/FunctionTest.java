package spreadsheet.domain.formula;

import org.junit.jupiter.api.Test;
import spreadsheet.domain.Coordinate;
import spreadsheet.domain.EvaluationException;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * The formula components tested on their own, without a Spreadsheet.
 *
 * Formulas only need a CellValueSource, so the tests give them a fake one written as
 * a lambda: every cell's number is its row number (A1 = 1, B3 = 3, ...). This is the
 * dependency injection from the course: the real Spreadsheet is swapped for a stand-in.
 */
class FunctionTest {
    private final CellValueSource rowNumbers = coordinate -> coordinate.getRow();

    private static Coordinate at(int column, int row) {
        return new Coordinate(column, row);
    }

    private static NumberLiteral n(double number) {
        return new NumberLiteral(number);
    }

    @Test
    void suma() throws EvaluationException {
        assertEquals(6, new Suma(List.of(n(1), n(2), n(3))).getNumber(rowNumbers));
    }

    @Test
    void minAndMax() throws EvaluationException {
        List<Operand> args = List.of(n(4), n(-2), n(9));
        assertEquals(-2, new Min(args).getNumber(rowNumbers));
        assertEquals(9, new Max(args).getNumber(rowNumbers));
    }

    @Test
    void promedio() throws EvaluationException {
        assertEquals(2.5, new Promedio(List.of(n(1), n(2), n(3), n(4))).getNumber(rowNumbers));
    }

    @Test
    void cellReferenceAsksTheSourceForItsNumber() throws EvaluationException {
        assertEquals(7, new CellReference(at(2, 7)).getNumber(rowNumbers));
    }

    @Test
    void rangeGivesOneNumberPerCell() throws EvaluationException {
        CellRange range = new CellRange(at(1, 1), at(2, 3));      // A1:B3 -> rows 1,1,2,2,3,3
        assertEquals(6, range.size());
        assertEquals(12, new Suma(List.of(range)).getNumber(rowNumbers));
        assertEquals(2, new Promedio(List.of(range)).getNumber(rowNumbers));
    }

    @Test
    void functionsCanBeNested() throws EvaluationException {
        Function inner = new Max(List.of(n(3), n(8)));
        assertEquals(10, new Suma(List.of(inner, n(2))).getNumber(rowNumbers));
    }

    @Test
    void referencedCellsIncludeEveryCellOfARange() {
        Function f = new Suma(List.of(new CellRange(at(1, 1), at(1, 2)), new CellReference(at(3, 5))));
        Set<Coordinate> cells = new java.util.LinkedHashSet<>();
        f.addReferencedCells(cells);
        assertEquals(Set.of(at(1, 1), at(1, 2), at(3, 5)), cells);
    }

    @Test
    void createKnowsOnlyTheFourFunctions() {
        assertEquals("SUMA(1)", Function.create("SUMA", List.of(n(1))).toString());
        assertEquals("PROMEDIO(1)", Function.create("PROMEDIO", List.of(n(1))).toString());
        assertNull(Function.create("SUM", List.of(n(1))));
    }

    @Test
    void functionNeedsArguments() {
        assertThrows(IllegalArgumentException.class, () -> new Suma(List.of()));
    }

    @Test
    void operators() throws EvaluationException {
        assertEquals(5, new Operator('+').apply(2, 3));
        assertEquals(-1, new Operator('-').apply(2, 3));
        assertEquals(6, new Operator('*').apply(2, 3));
        assertEquals(0.5, new Operator('/').apply(1, 2));
    }

    @Test
    void divisionByZero() {
        EvaluationException e = assertThrows(EvaluationException.class, () -> new Operator('/').apply(1, 0));
        assertEquals(EvaluationException.DIVISION_BY_ZERO, e.getCode());
    }

    @Test
    void anErrorInACellReachesTheFunction() {
        CellValueSource broken = coordinate -> {
            throw new EvaluationException(EvaluationException.NOT_A_NUMBER, "not a number");
        };
        assertThrows(EvaluationException.class, () -> new Max(List.of(new CellReference(at(1, 1)))).getNumber(broken));
    }
}
