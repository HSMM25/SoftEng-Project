package spreadsheet.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import spreadsheet.domain.CircularDependencyException;
import spreadsheet.domain.Coordinate;
import spreadsheet.domain.FormulaException;
import spreadsheet.domain.FormulaSyntaxException;
import spreadsheet.domain.InvalidCoordinateException;
import spreadsheet.domain.Spreadsheet;
import spreadsheet.domain.value.Value;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * UC2 and UC3: reading and writing S2V files.
 * Each test gets its own empty temporary folder (@TempDir), deleted afterwards.
 */
class S2VFileTest {

    @TempDir
    Path folder;

    private static Coordinate at(String coordinate) throws InvalidCoordinateException {
        return Coordinate.parse(coordinate);
    }

    private static String value(Spreadsheet sheet, String coordinate) throws InvalidCoordinateException {
        Value value = sheet.getCellValue(at(coordinate));
        return value == null ? "" : value.toString();
    }

    private S2VFile write(String name, String... lines) throws IOException {
        Path file = folder.resolve(name);
        Files.write(file, List.of(lines));
        return new S2VFile(file.toString());
    }

    @Test
    void loadsContentsAndCalculatesValues() throws Exception {
        Spreadsheet sheet = write("a.s2v", "Item;Price;Units;Total", "Pen;0.80;10;=B2*C2", ";;;=SUMA(D2,5)").load();
        assertEquals("Pen", sheet.getCellContent(at("A2")));
        assertEquals("=B2*C2", sheet.getCellContent(at("D2")));
        assertEquals("8", value(sheet, "D2"));
        assertEquals("=SUMA(D2;5)", sheet.getCellContent(at("D3")));     // ',' in the file -> ';'
        assertEquals("13", value(sheet, "D3"));
    }

    @Test
    void formulasMayUseCellsFurtherDownTheFile() throws Exception {
        Spreadsheet sheet = write("b.s2v", "=A2*2", "=A3+1", "4").load();
        assertEquals("10", value(sheet, "A1"));
    }

    @Test
    void blankLinesAndFieldsAreEmptyCells() throws Exception {
        Spreadsheet sheet = write("c.s2v", "1;;3", "", "x").load();
        assertEquals("", sheet.getCellContent(at("B1")));
        assertEquals("3", sheet.getCellContent(at("C1")));
        assertEquals("x", sheet.getCellContent(at("A3")));
        assertEquals(3, sheet.getLastRow());
    }

    @Test
    void missingFileThrows() {
        S2VFile file = new S2VFile(folder.resolve("nothing.s2v").toString());
        assertFalse(file.exists());
        assertThrows(NoSuchFileException.class, file::load);
    }

    @Test
    void syntaxErrorInTheFileNamesTheCell() throws IOException {
        S2VFile file = write("d.s2v", "5;=SUMA(A1,");
        FormulaSyntaxException e = assertThrows(FormulaSyntaxException.class, file::load);
        assertTrue(e.getMessage().startsWith("cell B1: "), e.getMessage());
    }

    @Test
    void cycleInTheFileIsRefused() throws IOException {
        S2VFile file = write("e.s2v", "=B1;=A1+2");
        assertThrows(CircularDependencyException.class, file::load);
    }

    @Test
    void valueErrorsAreLoadedAndListed() throws Exception {
        Spreadsheet sheet = write("f.s2v", "10;0;=A1/B1", "hello;=A2+1").load();
        assertEquals("#DIV/0", value(sheet, "C1"));
        assertEquals(List.of(at("C1"), at("B2")), sheet.getCellsWithErrors());
    }

    @Test
    void saveThenLoadGivesTheSameSpreadsheet() throws Exception {
        Spreadsheet original = new Spreadsheet();
        original.setCellContent(at("A1"), "Total");
        original.setCellContent(at("B1"), "=SUMA(B2:B3;1)");
        original.setCellContent(at("B2"), "2.50");
        original.setCellContent(at("B3"), "=B2*2");
        original.setCellContent(at("D5"), "end");

        S2VFile file = new S2VFile(folder.resolve("saved.s2v").toString());
        file.save(original);
        assertTrue(file.exists());

        List<String> lines = Files.readAllLines(folder.resolve("saved.s2v"));
        assertEquals(List.of("Total;=SUMA(B2:B3,1)", ";2.50", ";=B2*2", "", ";;;end"), lines);

        Spreadsheet loaded = file.load();
        for (String c : new String[]{"A1", "B1", "B2", "B3", "D5", "C3"}) {
            assertEquals(original.getCellContent(at(c)), loaded.getCellContent(at(c)), c);
            assertEquals(value(original, c), value(loaded, c), c);
        }
        assertEquals("8.5", value(loaded, "B1"));
    }

    @Test
    void emptySpreadsheetSavesAnEmptyFile() throws IOException {
        Path path = folder.resolve("empty.s2v");
        new S2VFile(path.toString()).save(new Spreadsheet());
        assertEquals(0, Files.size(path));
    }

    @Test
    void allExampleFilesLoadExceptTheCycle() throws IOException, FormulaException {
        for (String name : new String[]{"example1", "shopping", "formulas", "chain", "errors"}) {
            new S2VFile("examples/" + name + ".s2v").load();
        }
        assertThrows(CircularDependencyException.class, () -> new S2VFile("examples/cycle.s2v").load());
    }
}
