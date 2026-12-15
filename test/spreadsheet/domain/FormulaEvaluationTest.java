package spreadsheet.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static spreadsheet.domain.SpreadsheetTestHelper.at;
import static spreadsheet.domain.SpreadsheetTestHelper.set;
import static spreadsheet.domain.SpreadsheetTestHelper.value;

/** UC13: computing formula values inside a spreadsheet, and UC4 7a (rejected formulas). */
class FormulaEvaluationTest {
    private Spreadsheet sheet;

    @BeforeEach
    void newSpreadsheet() {
        sheet = new Spreadsheet();
    }

    private String calc(String formula) {
        set(sheet, "Z99", formula);
        return value(sheet, "Z99");
    }

    // ---------- simple formulas ----------

    @Test
    void simpleFormula() {
        assertEquals("53", calc("=12*4+5"));
    }

    @Test
    void operatorPriorityAndParentheses() {
        assertEquals("7", calc("=1+2*3"));
        assertEquals("9", calc("=(1+2)*3"));
        assertEquals("3", calc("=10-4-3"));
        assertEquals("2", calc("=100/10/5"));
        assertEquals("3.5", calc("=7/2"));
        assertEquals("2", calc("=((2))"));
    }

    @Test
    void negativeNumbers() {
        assertEquals("-3", calc("=-5+2"));
        assertEquals("-6", calc("=2*-3"));
        assertEquals("5", calc("=1--4"));
    }

    // ---------- cell references ----------

    @Test
    void cellReference() {
        set(sheet, "A1", "5");
        set(sheet, "B1", "=A1+1");
        assertEquals("6", value(sheet, "B1"));
    }

    @Test
    void referenceToAFormula() {
        set(sheet, "A1", "5");
        set(sheet, "B1", "=A1+1");
        set(sheet, "C1", "=-B1*2");
        set(sheet, "D1", "=8/-(A1-3)");
        assertEquals("-12", value(sheet, "C1"));
        assertEquals("-4", value(sheet, "D1"));
    }

    @Test
    void emptyCellCountsAsZero() {
        assertEquals("1", calc("=Q50+1"));
    }

    @Test
    void numericTextCountsAsItsNumber() {
        set(sheet, "A1", " 2.5 ");
        assertEquals("5", calc("=A1*2"));
    }

    // ---------- functions and ranges ----------

    @Test
    void functionWithSeveralArguments() {
        set(sheet, "A1", "1");
        set(sheet, "C2", "7");
        assertEquals("100", calc("=MAX(A1;C2;100)"));
    }

    @Test
    void rangesIncludeEmptyCellsAsZero() {
        set(sheet, "A1", "1");
        set(sheet, "B1", "3");
        set(sheet, "C2", "7");
        assertEquals("3", calc("=MAX(A1:B5)"));
        assertEquals("11", calc("=SUMA(A1:C2)"));
        assertEquals("0", calc("=MIN(A1:C2)"));            // B2 is empty
        assertEquals("1.8333333333", calc("=PROMEDIO(A1:C2)"));
    }

    @Test
    void nestedFunctionsInsideAnExpression() {
        set(sheet, "A1", "1");
        set(sheet, "B1", "3");
        set(sheet, "C2", "7");
        assertEquals("3.5", calc("=SUMA(MAX(A1;B1);MIN(C2;-2);2.5)"));
        assertEquals("15", calc("=SUMA(A1:B1)*2+MAX(C2)"));
    }

    // ---------- values that cannot be calculated (UC13 1a, 3a) ----------

    @Test
    void divisionByZeroIsAnError() {
        assertEquals("#DIV/0", calc("=1/0"));
        set(sheet, "A1", "0");
        assertEquals("#DIV/0", calc("=5/A1"));
        assertEquals("#DIV/0", calc("=5/B9"));               // empty cell = 0
    }

    @Test
    void nonNumericTextIsAnError() {
        set(sheet, "A1", "hello");
        assertEquals("#VALUE", calc("=A1+1"));
        assertEquals("#VALUE", calc("=SUMA(A1:A3)"));
    }

    @Test
    void errorsSpreadToFormulasThatUseThem() {
        set(sheet, "A1", "=1/0");
        set(sheet, "A2", "=A1+1");
        set(sheet, "A3", "=MAX(A2;5)");
        assertEquals("#DIV/0", value(sheet, "A2"));
        assertEquals("#DIV/0", value(sheet, "A3"));
    }

    @Test
    void hugeResultIsAnError() {
        assertEquals("#NUM", calc("=" + "99999999999*".repeat(30) + "1"));
    }

    @Test
    void contentIsKeptEvenWhenTheValueIsAnError() {
        set(sheet, "A1", "=1/0");
        assertEquals("=1/0", sheet.getCellContent(at("A1")));
    }

    // ---------- rejected formulas (UC4 7a) ----------

    @Test
    void badFormulaLeavesTheCellUnchanged() {
        set(sheet, "A1", "=2+2");
        assertThrows(FormulaSyntaxException.class, () -> sheet.setCellContent(at("A1"), "=SUMA(A1;)"));
        assertEquals("=2+2", sheet.getCellContent(at("A1")));
        assertEquals("4", value(sheet, "A1"));
    }

    @Test
    void badFormulaInAnEmptyCellLeavesItEmpty() {
        assertThrows(FormulaSyntaxException.class, () -> sheet.setCellContent(at("A1"), "=1+"));
        assertEquals("", sheet.getCellContent(at("A1")));
        assertEquals(null, sheet.getCell(at("A1")));
    }
}
