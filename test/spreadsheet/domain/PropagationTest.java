package spreadsheet.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static spreadsheet.domain.SpreadsheetTestHelper.at;
import static spreadsheet.domain.SpreadsheetTestHelper.set;
import static spreadsheet.domain.SpreadsheetTestHelper.value;

/** UC12: changing a cell recalculates every cell that depends on it, and only those. */
class PropagationTest {
    private Spreadsheet sheet;

    @BeforeEach
    void chainA1toA3() {
        sheet = new Spreadsheet();
        set(sheet, "A1", "=1");
        set(sheet, "A2", "=A1+1");
        set(sheet, "A3", "=A2*10");
    }

    @Test
    void updatingACellUpdatesItsDependents() throws FormulaException {
        assertEquals("20", value(sheet, "A3"));
        List<Coordinate> updated = sheet.setCellContent(at("A1"), "5");
        assertEquals("6", value(sheet, "A2"));
        assertEquals("60", value(sheet, "A3"));
        assertEquals(List.of(at("A2"), at("A3")), updated);     // in calculation order
    }

    @Test
    void unrelatedCellsAreNotRecalculated() throws FormulaException {
        set(sheet, "C1", "=7");
        List<Coordinate> updated = sheet.setCellContent(at("A1"), "2");
        assertTrue(!updated.contains(at("C1")));
    }

    @Test
    void clearingACellRecalculatesWithZero() {
        List<Coordinate> updated = sheet.clearCell(at("A1"));
        assertEquals("1", value(sheet, "A2"));
        assertEquals("10", value(sheet, "A3"));
        assertEquals(List.of(at("A2"), at("A3")), updated);
    }

    @Test
    void settingADependencyThatWasEmpty() {
        set(sheet, "B1", "=B2*3");
        assertEquals("0", value(sheet, "B1"));
        set(sheet, "B2", "4");
        assertEquals("12", value(sheet, "B1"));
    }

    @Test
    void cellsInsideARangePropagate() {
        set(sheet, "B1", "=SUMA(A1:A3)");
        assertEquals("23", value(sheet, "B1"));
        set(sheet, "A1", "10");
        assertEquals("131", value(sheet, "B1"));               // 10 + 11 + 110
    }

    @Test
    void diamondIsCalculatedInTheRightOrder() {
        set(sheet, "D1", "1");
        set(sheet, "D2", "=D1+1");
        set(sheet, "D3", "=D1*2");
        set(sheet, "D4", "=D2+D3");
        set(sheet, "D1", "10");
        assertEquals("31", value(sheet, "D4"));
    }

    @Test
    void fixingAnErrorFixesItsDependents() {
        set(sheet, "F1", "=1/0");
        set(sheet, "F2", "=F1+1");
        assertEquals("#DIV/0", value(sheet, "F2"));
        set(sheet, "F1", "2");
        assertEquals("3", value(sheet, "F2"));
    }

    @Test
    void longChain() {
        Spreadsheet big = new Spreadsheet();
        set(big, "A1", "1");
        for (int row = 2; row <= 2000; row++) {
            set(big, "A" + row, "=A" + (row - 1) + "+1");
        }
        assertEquals("2000", value(big, "A2000"));
        set(big, "A1", "2");
        assertEquals("2001", value(big, "A2000"));
    }
}
