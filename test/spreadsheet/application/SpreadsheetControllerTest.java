package spreadsheet.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import spreadsheet.domain.Coordinate;
import spreadsheet.domain.FormulaException;
import spreadsheet.domain.InvalidCoordinateException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The use cases as the user interface calls them, through the controller. */
class SpreadsheetControllerTest {
    private SpreadsheetController controller;

    @TempDir
    Path folder;

    @BeforeEach
    void start() {
        controller = new SpreadsheetController();
    }

    @Test
    void noSpreadsheetAtTheStart() {
        assertFalse(controller.hasSpreadsheet());
        assertThrows(IllegalStateException.class, () -> controller.getCellContent("A1"));
    }

    @Test
    void createGivesAnEmptySpreadsheet() {                                         // UC1
        controller.createSpreadsheet();
        assertTrue(controller.hasSpreadsheet());
        assertTrue(controller.getSpreadsheet().isEmpty());
        assertFalse(controller.hasUnsavedChanges());
        assertNull(controller.getCurrentFilePath());
    }

    @Test
    void editShowsTheUpdatedCells() throws Exception {                            // UC4, UC12
        controller.createSpreadsheet();
        controller.editCell("A1", "1");
        controller.editCell("A2", "=A1+1");
        List<Coordinate> updated = controller.editCell("a1", "5");
        assertEquals(List.of(Coordinate.parse("A2")), updated);
        assertEquals(6, controller.getCellValueAsNumber("A2"));
        assertTrue(controller.hasUnsavedChanges());
    }

    @Test
    void invalidCoordinateIsRejected() {                                          // UC4 4a
        controller.createSpreadsheet();
        assertThrows(InvalidCoordinateException.class, () -> controller.editCell("1A", "5"));
        assertThrows(InvalidCoordinateException.class, () -> controller.checkCoordinate("A0"));
    }

    @Test
    void rejectedFormulaIsNotAChange() {                                          // UC4 7a, 7b
        controller.createSpreadsheet();
        assertThrows(FormulaException.class, () -> controller.editCell("A1", "=A1"));
        assertFalse(controller.hasUnsavedChanges());
    }

    @Test
    void clearingAnEmptyCellChangesNothing() throws Exception {                   // UC5
        controller.createSpreadsheet();
        assertEquals(List.of(), controller.clearCell("B2"));
        assertFalse(controller.hasUnsavedChanges());
    }

    @Test
    void saveAndLoad() throws Exception {                                         // UC2, UC3
        controller.createSpreadsheet();
        controller.editCell("A1", "=2*3");
        String path = folder.resolve("sheet.s2v").toString();
        controller.saveSpreadsheet(path);
        assertFalse(controller.hasUnsavedChanges());
        assertTrue(controller.fileExists(path));

        SpreadsheetController other = new SpreadsheetController();
        other.loadSpreadsheet(path);
        assertEquals("=2*3", other.getCellContent("A1"));
        assertEquals("6", other.getCellValueAsText("A1"));
        assertEquals(path, other.getCurrentFilePath());
    }

    @Test
    void failedLoadKeepsTheCurrentSpreadsheet() throws Exception {                // UC2 4a, 6a
        controller.createSpreadsheet();
        controller.editCell("A1", "keep me");

        Path cycle = folder.resolve("cycle.s2v");
        Files.write(cycle, List.of("=B1;=A1"));
        assertThrows(FormulaException.class, () -> controller.loadSpreadsheet(cycle.toString()));
        assertThrows(IOException.class, () -> controller.loadSpreadsheet(folder.resolve("missing.s2v").toString()));

        assertEquals("keep me", controller.getCellContent("A1"));
        assertTrue(controller.hasUnsavedChanges());
    }

    @Test
    void loadReportsCellsWithErrors() throws Exception {                          // UC2 7a
        Path file = folder.resolve("errors.s2v");
        Files.write(file, List.of("=1/0;2;=A1+B1"));
        List<Coordinate> errors = controller.loadSpreadsheet(file.toString());
        assertEquals(List.of(Coordinate.parse("A1"), Coordinate.parse("C1")), errors);
    }
}
