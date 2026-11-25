package spreadsheet.application;

import spreadsheet.domain.Coordinate;
import spreadsheet.domain.InvalidCoordinateException;
import spreadsheet.domain.Spreadsheet;
import spreadsheet.persistence.S2VFile;

import java.io.IOException;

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

    public void loadSpreadsheet(String path) throws IOException {
        S2VFile file = new S2VFile(path);
        Spreadsheet loaded = file.load();     // if this throws, nothing below runs (UC2 4a)
        current = loaded;
        currentFile = file;
        unsavedChanges = false;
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

    // ---------- UC4, UC5, UC6: cell operations ----------

    /** UC4 step 4: checks the coordinate before the user types the new content. */
    public void checkCoordinate(String coordinate) throws InvalidCoordinateException {
        Coordinate.parse(coordinate);
    }

    /** UC4: stores the new content. Returns the content as now stored in the cell. */
    public String editCell(String coordinate, String content) throws InvalidCoordinateException {
        requireSpreadsheet();
        Coordinate c = Coordinate.parse(coordinate);
        current.setCellContent(c, content);
        unsavedChanges = true;
        return current.getCellContent(c);
    }

    /** UC5 */
    public void clearCell(String coordinate) throws InvalidCoordinateException {
        requireSpreadsheet();
        Coordinate c = Coordinate.parse(coordinate);
        if (current.getCell(c) != null) {
            current.clearCell(c);
            unsavedChanges = true;
        }
    }

    /** UC6: the content (not the value), or "" for an empty cell. */
    public String getCellContent(String coordinate) throws InvalidCoordinateException {
        requireSpreadsheet();
        return current.getCellContent(Coordinate.parse(coordinate));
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
