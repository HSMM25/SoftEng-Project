package spreadsheet.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static spreadsheet.domain.SpreadsheetTestHelper.at;
import static spreadsheet.domain.SpreadsheetTestHelper.set;

/** UC6 and UC7: a cell's content, and its value as a number or as text. */
class CellValueTest {
    private Spreadsheet sheet;

    @BeforeEach
    void fillCells() {
        sheet = new Spreadsheet();
        set(sheet, "A1", "0.80");
        set(sheet, "A2", "hello");
        set(sheet, "A3", "=A1*2");
        set(sheet, "A4", "=1/0");
    }

    @Test
    void contentIsWhatWasTyped() {
        assertEquals("0.80", sheet.getCellContent(at("A1")));
        assertEquals("=A1*2", sheet.getCellContent(at("A3")));
        assertEquals("", sheet.getCellContent(at("Z9")));
    }

    @Test
    void numberCell() throws EvaluationException {
        assertEquals(0.8, sheet.getCellValueAsNumber(at("A1")));
        assertEquals("0.8", sheet.getCellValueAsText(at("A1")));
    }

    @Test
    void textCell() throws EvaluationException {
        assertEquals("hello", sheet.getCellValueAsText(at("A2")));
        assertThrows(EvaluationException.class, () -> sheet.getCellValueAsNumber(at("A2")));     // UC7 3a
    }

    @Test
    void formulaCell() throws EvaluationException {
        assertEquals(1.6, sheet.getCellValueAsNumber(at("A3")));
        assertEquals("1.6", sheet.getCellValueAsText(at("A3")));
    }

    @Test
    void emptyCell() throws EvaluationException {
        assertEquals(0, sheet.getCellValueAsNumber(at("Z9")));
        assertEquals("", sheet.getCellValueAsText(at("Z9")));
    }

    @Test
    void errorCell() {
        assertThrows(EvaluationException.class, () -> sheet.getCellValueAsNumber(at("A4")));      // UC7 3b
        assertThrows(EvaluationException.class, () -> sheet.getCellValueAsText(at("A4")));
    }

    @Test
    void cellsWithErrorsAreListedRowByRow() {
        set(sheet, "B1", "=A2+1");
        assertEquals(List.of(at("B1"), at("A4")), sheet.getCellsWithErrors());
    }

    @Test
    void blankContentClearsTheCell() {
        set(sheet, "A1", "   ");
        assertEquals("", sheet.getCellContent(at("A1")));
        assertTrue(sheet.getCell(at("A1")) == null);
    }

    @Test
    void sizeOfTheGrid() {
        set(sheet, "C7", "x");
        assertEquals(7, sheet.getLastRow());
        assertEquals(3, sheet.getLastColumn());
        assertEquals(1, sheet.getLastColumnInRow(1));
        assertEquals(0, sheet.getLastColumnInRow(5));
    }
}
