package spreadsheet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import spreadsheet.domain.CircularDependencyException;
import spreadsheet.domain.Coordinate;
import spreadsheet.domain.FormulaSyntaxException;
import spreadsheet.domain.Spreadsheet;
import spreadsheet.persistence.S2VFile;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** One simple test for each item of the delivery checklist. */
class SpreadsheetTest {
    private Spreadsheet sheet;

    @TempDir
    Path folder;      // an empty temporary folder for the file tests

    @BeforeEach
    void setUp() {
        sheet = new Spreadsheet();
    }

    // ---------- helpers ----------

    private void set(String cell, String content) throws Exception {
        sheet.setCellContent(Coordinate.parse(cell), content);
    }

    private String value(String cell) throws Exception {
        return sheet.getCellValue(Coordinate.parse(cell)).toString();
    }

    // ---------- operations ----------

    @Test
    void saveAndReadSpreadsheet() throws Exception {
        set("A1", "5");
        set("B1", "=A1*2");
        S2VFile file = new S2VFile(folder.resolve("test.s2v").toString());
        file.save(sheet);

        Spreadsheet loaded = file.load();
        assertEquals("=A1*2", loaded.getCellContent(Coordinate.parse("B1")));
        assertEquals("10", loaded.getCellValue(Coordinate.parse("B1")).toString());
    }

    @Test
    void setAndEditCellContent() throws Exception {
        set("A1", "hello");
        set("A1", "42");
        assertEquals("42", sheet.getCellContent(Coordinate.parse("A1")));
    }

    @Test
    void getCellValue() throws Exception {
        set("A1", "=2+3");
        assertEquals(5, sheet.getCellValueAsNumber(Coordinate.parse("A1")));
        assertEquals("5", sheet.getCellValueAsText(Coordinate.parse("A1")));
    }

    // ---------- formulas ----------

    @Test
    void simpleFormula() throws Exception {
        set("A1", "=12*4+5");
        assertEquals("53", value("A1"));
    }

    @Test
    void cellReference() throws Exception {
        set("A1", "5");
        set("B1", "=A1+1");
        assertEquals("6", value("B1"));
    }

    @Test
    void detectCycle() throws Exception {
        set("A1", "=B1");
        assertThrows(CircularDependencyException.class, () -> set("B1", "=A1+2"));
    }

    @Test
    void updatingACellPropagates() throws Exception {
        set("A1", "=1");
        set("A2", "=A1+1");
        set("A1", "10");
        assertEquals("11", value("A2"));
    }

    @Test
    void function() throws Exception {
        set("A1", "1");
        set("C2", "7");
        set("D1", "=MAX(A1;C2;100)");
        assertEquals("100", value("D1"));
    }

    @Test
    void range() throws Exception {
        set("A1", "1");
        set("B2", "3");
        set("C1", "=MAX(A1:B5)");
        assertEquals("3", value("C1"));
    }

    // ---------- parser ----------

    @Test
    void multiplicationBeforeAddition() throws Exception {
        set("A1", "=1+2*3");
        assertEquals("7", value("A1"));
    }

    @Test
    void badFormulaIsRejected() {
        assertThrows(FormulaSyntaxException.class, () -> set("A1", "=1+"));
    }

    @Test
    void divisionByZeroIsAnError() throws Exception {
        set("A1", "=1/0");
        assertEquals("#DIV/0", value("A1"));
    }
}
