package spreadsheet.application;

import spreadsheet.domain.Coordinate;
import spreadsheet.domain.EvaluationException;
import spreadsheet.domain.FormulaException;
import spreadsheet.domain.InvalidCoordinateException;
import spreadsheet.domain.Spreadsheet;
import spreadsheet.persistence.S2VFile;

import java.io.IOException;
import java.util.List;

/**
 * Use-case controller (GRASP Controller).
 * Receives the system operations of the use cases and delegates the work to the domain
 * and persistence classes. It knows nothing about menus, keyboards or screens, so the
 * text menu could be replaced by a graphical interface without touching this class.
 */
public class SpreadsheetController {
    private Spreadsheet current;          // null until a spreadsheet is created or loaded
    private S2VFile currentFile;          // the file it was last loaded from / saved to (0..1)
    private boolean unsavedChanges;

    public boolean hasSpreadsheet() {
        return current != null;
    }

    public boolean hasUnsavedChanges() {
        return unsavedChanges;
    }

    /** The path of the current file, or null if the spreadsheet has never been saved/loaded. */
    public String getCurrentFilePath() {
        if (currentFile == null) {
            return null;
        }
        return currentFile.getPath();
    }

    // ---------- UC1: Create new spreadsheet ----------

    public void createSpreadsheet() {
        current = new Spreadsheet();
        currentFile = null;
        unsavedChanges = false;
    }

    // ---------- UC2: Load spreadsheet from S2V file ----------

    /**
     * UC2. If the file cannot be read (4a) or a formula in it is rejected (6a),
     * an exception is thrown and the current spreadsheet stays as it was.
     *
     * @return the cells whose value could not be calculated (UC2 7a), to tell the user
     */
    public List<Coordinate> loadSpreadsheet(String path) throws IOException, FormulaException {
        S2VFile file = new S2VFile(path);
        Spreadsheet loaded = file.load();     // if this throws, nothing below runs
        current = loaded;
        currentFile = file;
        unsavedChanges = false;
        return current.getCellsWithErrors();
    }

    // ---------- UC3: Save spreadsheet to S2V file ----------

    public boolean fileExists(String path) {
        return new S2VFile(path).exists();
    }

    public void saveSpreadsheet(String path) throws IOException {
        requireSpreadsheet();
        S2VFile file = new S2VFile(path);
        file.save(current);                   // if this throws, unsavedChanges stays true (UC3 6a)
        currentFile = file;
        unsavedChanges = false;
    }

    // ---------- UC4, UC5, UC6, UC7: cell operations ----------

    /** UC4 step 4: checks the coordinate before the user types the new content. */
    public void checkCoordinate(String coordinate) throws InvalidCoordinateException {
        Coordinate.parse(coordinate);
    }

    /**
     * UC4: stores the new content and recalculates. If the formula is rejected (7a, 7b)
     * the exception reaches the caller and the cell keeps its old content.
     *
     * @return the other cells that were recalculated because they depend on this one
     */
    public List<Coordinate> editCell(String coordinate, String content)
            throws InvalidCoordinateException, FormulaException {
        requireSpreadsheet();
        Coordinate c = Coordinate.parse(coordinate);
        List<Coordinate> recalculated = current.setCellContent(c, content);
        unsavedChanges = true;
        return recalculated;
    }

    /**
     * UC5.
     *
     * @return the cells that were recalculated because they used the cleared cell
     */
    public List<Coordinate> clearCell(String coordinate) throws InvalidCoordinateException {
        requireSpreadsheet();
        Coordinate c = Coordinate.parse(coordinate);
        if (current.getCell(c) == null) {
            return List.of();                 // already empty: nothing changes
        }
        unsavedChanges = true;
        return current.clearCell(c);
    }

    /** UC6: the content (not the value), or "" for an empty cell. */
    public String getCellContent(String coordinate) throws InvalidCoordinateException {
        requireSpreadsheet();
        return current.getCellContent(Coordinate.parse(coordinate));
    }

    /** UC7 "as number". Throws if the value is not a number (3a) or is an error (3b). */
    public double getCellValueAsNumber(String coordinate) throws InvalidCoordinateException, EvaluationException {
        requireSpreadsheet();
        return current.getCellValueAsNumber(Coordinate.parse(coordinate));
    }

    /** UC7 "as text". Throws if the value is an error (3b). */
    public String getCellValueAsText(String coordinate) throws InvalidCoordinateException, EvaluationException {
        requireSpreadsheet();
        return current.getCellValueAsText(Coordinate.parse(coordinate));
    }

    /** UC8: gives the interface the spreadsheet to display. */
    public Spreadsheet getSpreadsheet() {
        requireSpreadsheet();
        return current;
    }

    private void requireSpreadsheet() {
        if (current == null) {
            throw new IllegalStateException("There is no current spreadsheet");
        }
    }
}
