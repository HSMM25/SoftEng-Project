package spreadsheet.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static spreadsheet.domain.SpreadsheetTestHelper.at;
import static spreadsheet.domain.SpreadsheetTestHelper.set;
import static spreadsheet.domain.SpreadsheetTestHelper.value;

/** UC11: circular dependencies are refused, and the cell keeps what it had (UC4 7b). */
class CircularDependencyTest {
    private Spreadsheet sheet;

    @BeforeEach
    void newSpreadsheet() {
        sheet = new Spreadsheet();
    }

    private CircularDependencyException assertCycle(String coordinate, String content) {
        return assertThrows(CircularDependencyException.class, () -> sheet.setCellContent(at(coordinate), content));
    }

    @Test
    void cellUsingItself() {
        CircularDependencyException e = assertCycle("A1", "=A1+1");
        assertEquals(List.of(at("A1"), at("A1")), e.getCycle());
    }

    @Test
    void twoCellsUsingEachOther() {
        set(sheet, "A1", "=B1");
        CircularDependencyException e = assertCycle("B1", "=A1+2");
        assertEquals("Circular dependency: B1 -> A1 -> B1", e.getMessage());
    }

    @Test
    void longerLoopThroughARange() {
        set(sheet, "A1", "=B1");
        set(sheet, "B1", "=C1");
        set(sheet, "C1", "=D1");
        CircularDependencyException e = assertCycle("D1", "=SUMA(A1:A3)");
        assertEquals(List.of(at("D1"), at("A1"), at("B1"), at("C1"), at("D1")), e.getCycle());
    }

    @Test
    void rangeContainingTheCellItself() {
        assertCycle("B5", "=MAX(A1:C9)");
    }

    @Test
    void refusedFormulaLeavesTheCellUnchanged() {
        set(sheet, "A1", "=B1");
        set(sheet, "B1", "4");
        assertCycle("B1", "=A1+2");
        assertEquals("4", sheet.getCellContent(at("B1")));
        assertEquals("4", value(sheet, "A1"));
    }

    @Test
    void diamondIsNotACycle() {
        set(sheet, "A1", "1");
        set(sheet, "B1", "=A1+1");
        set(sheet, "C1", "=A1*2");
        assertDoesNotThrow(() -> sheet.setCellContent(at("D1"), "=B1+C1"));
        assertEquals("4", value(sheet, "D1"));
    }

    @Test
    void sameCellUsedTwiceIsNotACycle() {
        set(sheet, "A1", "3");
        assertDoesNotThrow(() -> sheet.setCellContent(at("B1"), "=A1*A1+SUMA(A1:A1)"));
        assertEquals("12", value(sheet, "B1"));
    }

    @Test
    void breakingTheChainAllowsTheFormula() {
        set(sheet, "A1", "=B1");
        set(sheet, "B1", "=C1");
        assertCycle("C1", "=A1");
        set(sheet, "C1", "7");
        assertEquals("7", value(sheet, "A1"));
    }

    @Test
    void cycleInLoadedContentsIsRefused() {
        Map<Coordinate, String> contents = new LinkedHashMap<>();
        contents.put(at("A1"), "=B1+1");
        contents.put(at("B1"), "=C1*2");
        contents.put(at("C1"), "=A1");
        CircularDependencyException e = assertThrows(CircularDependencyException.class,
                () -> Spreadsheet.fromContents(contents));
        assertEquals("Circular dependency: A1 -> B1 -> C1 -> A1", e.getMessage());
    }
}
