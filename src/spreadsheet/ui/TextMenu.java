package spreadsheet.ui;

import spreadsheet.application.SpreadsheetController;
import spreadsheet.domain.CircularDependencyException;
import spreadsheet.domain.Coordinate;
import spreadsheet.domain.EvaluationException;
import spreadsheet.domain.FormulaException;
import spreadsheet.domain.FormulaSyntaxException;
import spreadsheet.domain.InvalidCoordinateException;
import spreadsheet.domain.Spreadsheet;
import spreadsheet.domain.value.ErrorValue;
import spreadsheet.domain.value.NumberValue;
import spreadsheet.domain.value.Value;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.util.List;
import java.util.Scanner;

/**
 * The text menu (user interface). It only reads input, prints output and calls the
 * controller. All spreadsheet logic is in the controller, domain and persistence classes.
 */
public class TextMenu {
    private static final int MAX_COLUMN_WIDTH = 30;

    private final SpreadsheetController controller;
    private final Scanner in;
    private boolean running = true;

    public TextMenu(SpreadsheetController controller, Scanner in) {
        this.controller = controller;
        this.in = in;
    }

    public void run() {
        System.out.println("=== Spreadsheet ===");
        while (running) {
            printMenu();
            String option = readLine("Option: ");
            if (option == null) {                 // end of input: leave the program
                break;
            }
            switch (option.strip()) {
                case "1" -> createSpreadsheet();
                case "2" -> loadSpreadsheet();
                case "3" -> saveSpreadsheet();
                case "4" -> editCell();
                case "5" -> clearCell();
                case "6" -> viewCellContent();
                case "7" -> displaySpreadsheet();
                case "8" -> viewCellValue();
                case "9" -> displayValues();
                case "0" -> exit();
                default -> System.out.println("Unknown option, please choose a number from the menu.");
            }
        }
    }

    private void printMenu() {
        System.out.println();
        String state = controller.hasSpreadsheet()
                ? (controller.hasUnsavedChanges() ? " (unsaved changes)" : "")
                : " (no spreadsheet open)";
        System.out.println("--- Menu" + state + " ---");
        System.out.println("1. Create new spreadsheet");
        System.out.println("2. Load spreadsheet from S2V file");
        System.out.println("3. Save spreadsheet to S2V file");
        System.out.println("4. Edit cell content");
        System.out.println("5. Clear cell content");
        System.out.println("6. View cell content");
        System.out.println("7. Display spreadsheet (contents, with formula values in brackets)");
        System.out.println("8. View cell value");
        System.out.println("9. Display values");
        System.out.println("0. Exit");
    }

    // ---------- UC1 ----------

    private void createSpreadsheet() {
        if (!offerToSave()) {
            return;
        }
        controller.createSpreadsheet();
        System.out.println("A new empty spreadsheet is ready.");
    }

    // ---------- UC2 ----------

    private void loadSpreadsheet() {
        if (!offerToSave()) {
            return;
        }
        String path = readLine("Path of the S2V file to load: ");
        if (path == null || path.isBlank()) {
            System.out.println("Load cancelled.");
            return;
        }
        try {
            List<Coordinate> errors = controller.loadSpreadsheet(path);
            System.out.println("Spreadsheet loaded from " + controller.getCurrentFilePath());
            if (!errors.isEmpty()) {                                  // UC2 7a
                System.out.println("Warning: the value of these cells cannot be calculated: " + join(errors));
            }
        } catch (FormulaException e) {                                // UC2 6a
            System.out.println("The file cannot be loaded. " + capitalise(e.getMessage())
                    + ". The current spreadsheet is unchanged.");
        } catch (NoSuchFileException e) {
            System.out.println("File not found: " + path.strip() + ". The current spreadsheet is unchanged.");
        } catch (IOException e) {
            System.out.println("Could not read the file: " + e.getMessage()
                    + ". The current spreadsheet is unchanged.");
        }
    }

    // ---------- UC3 ----------

    private void saveSpreadsheet() {
        if (requireSpreadsheet()) {
            saveFlow();
        }
    }

    /**
     * UC3 steps 2-6. Returns true if the spreadsheet was saved.
     * Pressing Enter reuses the current file path, if there is one.
     */
    private boolean saveFlow() {
        String defaultPath = controller.getCurrentFilePath();
        while (true) {
            String prompt = defaultPath == null
                    ? "Path of the S2V file to save to (Enter to cancel): "
                    : "Path of the S2V file to save to [" + defaultPath + "]: ";
            String path = readLine(prompt);
            if (path == null) {
                return false;
            }
            if (path.isBlank()) {
                if (defaultPath == null) {
                    System.out.println("Save cancelled.");
                    return false;
                }
                path = defaultPath;
            }
            // UC3 3a: the file already exists, ask before overwriting; "No" goes back to step 2
            if (controller.fileExists(path) && !askYesNo("The file " + path.strip() + " already exists. Overwrite it?")) {
                continue;
            }
            try {
                controller.saveSpreadsheet(path);
                System.out.println("Spreadsheet saved to " + controller.getCurrentFilePath());
                return true;
            } catch (NoSuchFileException e) {
                System.out.println("Could not write the file: the folder of " + path.strip()
                        + " does not exist. The changes are still unsaved.");
                return false;
            } catch (IOException e) {
                System.out.println("Could not write the file: " + e.getMessage()
                        + ". The changes are still unsaved.");
                return false;
            }
        }
    }

    /**
     * UC1 2a, UC2 1a, UC9 2a: if there are unsaved changes, offer to save them (UC3).
     * Returns false if the user wanted to save but the save did not happen,
     * so the calling operation stops and no work is lost.
     */
    private boolean offerToSave() {
        if (!controller.hasSpreadsheet() || !controller.hasUnsavedChanges()) {
            return true;
        }
        if (!askYesNo("There are unsaved changes. Do you want to save them first?")) {
            return true;
        }
        return saveFlow();
    }

    // ---------- UC4 ----------

    private void editCell() {
        if (!requireSpreadsheet()) {
            return;
        }
        String coordinate = readCoordinate("Cell to edit (e.g. B7): ");
        if (coordinate == null) {
            return;
        }
        String content = readLine("New content (number, text, or formula starting with '='): ");
        if (content == null) {
            return;
        }
        try {
            List<Coordinate> recalculated = controller.editCell(coordinate, content);
            String shown = Coordinate.parse(coordinate).toString();
            String stored = controller.getCellContent(coordinate);
            if (stored.isEmpty()) {
                System.out.println(shown + " is now empty.");    // UC4 6a: blank content clears the cell
            } else {
                Value value = controller.getSpreadsheet().getCellValue(Coordinate.parse(coordinate));
                System.out.println(shown + " = " + stored + "   (value: " + value + ")");   // UC4 step 9
                if (value instanceof ErrorValue error) {                                    // UC4 9a
                    System.out.println("Warning: the value cannot be calculated: " + error.getMessage() + ".");
                }
            }
            printRecalculated(recalculated);
        } catch (FormulaSyntaxException e) {                 // UC4 7a: show where the error is
            System.out.println("Syntax error: " + e.getMessage() + ".");
            System.out.println("  " + content);
            System.out.println("  " + " ".repeat(Math.min(e.getPosition(), content.length())) + "^");
            System.out.println("The cell was not changed.");
        } catch (CircularDependencyException e) {            // UC4 7b: show the cells of the loop
            System.out.println(e.getMessage() + ". The cell was not changed.");
        } catch (FormulaException | InvalidCoordinateException e) {
            System.out.println(e.getMessage());
        }
    }

    /** UC12: shows which other cells changed because of the edit. */
    private void printRecalculated(List<Coordinate> recalculated) {
        if (recalculated.isEmpty()) {
            return;
        }
        Spreadsheet sheet = controller.getSpreadsheet();
        StringBuilder sb = new StringBuilder("Updated: ");
        for (int i = 0; i < recalculated.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            Coordinate c = recalculated.get(i);
            sb.append(c).append(" = ").append(sheet.getCellValue(c));
        }
        System.out.println(sb);
    }

    /** Asks until the coordinate is valid (UC4 4a returns to step 2). Enter cancels. */
    private String readCoordinate(String prompt) {
        while (true) {
            String text = readLine(prompt);
            if (text == null || text.isBlank()) {
                System.out.println("Cancelled.");
                return null;
            }
            try {
                controller.checkCoordinate(text);
                return text;
            } catch (InvalidCoordinateException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    // ---------- UC5 ----------

    private void clearCell() {
        if (!requireSpreadsheet()) {
            return;
        }
        String coordinate = readCoordinate("Cell to clear (e.g. B7): ");
        if (coordinate == null) {
            return;
        }
        try {
            List<Coordinate> recalculated = controller.clearCell(coordinate);
            System.out.println(Coordinate.parse(coordinate) + " cleared.");
            printRecalculated(recalculated);
        } catch (InvalidCoordinateException e) {
            System.out.println(e.getMessage());
        }
    }

    // ---------- UC6 ----------

    private void viewCellContent() {
        if (!requireSpreadsheet()) {
            return;
        }
        String coordinate = readLine("Cell to view (e.g. B7): ");
        if (coordinate == null) {
            return;
        }
        try {
            String content = controller.getCellContent(coordinate);
            System.out.println(Coordinate.parse(coordinate) + " content: \"" + content + "\"");
        } catch (InvalidCoordinateException e) {            // UC6 2a
            System.out.println(e.getMessage());
        }
    }

    // ---------- UC7 ----------

    private void viewCellValue() {
        if (!requireSpreadsheet()) {
            return;
        }
        String coordinate = readCoordinate("Cell to view (e.g. B7): ");
        if (coordinate == null) {
            return;
        }
        String form;
        while (true) {
            form = readLine("Show it as (n)umber or as (t)ext? ");
            if (form == null) {
                return;
            }
            form = form.strip().toLowerCase();
            if (form.equals("n") || form.equals("t")) {
                break;
            }
            System.out.println("Please answer n or t.");
        }
        try {
            String shown = Coordinate.parse(coordinate).toString();
            if (form.equals("n")) {
                double number = controller.getCellValueAsNumber(coordinate);
                System.out.println(shown + " value as number: " + NumberValue.format(number));
            } else {
                System.out.println(shown + " value as text: \"" + controller.getCellValueAsText(coordinate) + "\"");
            }
        } catch (EvaluationException e) {                    // UC7 3a and 3b
            System.out.println("The value cannot be shown as " + (form.equals("n") ? "a number" : "text")
                    + ": " + e.getMessage() + " (" + e.getCode() + ").");
        } catch (InvalidCoordinateException e) {             // UC7 2a (already checked)
            System.out.println(e.getMessage());
        }
    }

    // ---------- UC8 ----------

    /** UC8: every cell's content; formulas also show their value in brackets, e.g. =C1+C2 (3). */
    private void displaySpreadsheet() {
        printTable(false);
    }

    /** The values only, the way a spreadsheet program shows them. */
    private void displayValues() {
        printTable(true);
    }

    private void printTable(boolean valuesOnly) {
        if (!requireSpreadsheet()) {
            return;
        }
        Spreadsheet sheet = controller.getSpreadsheet();
        if (sheet.isEmpty()) {                               // UC8 2a
            System.out.println("The spreadsheet is empty, there is nothing to display.");
            return;
        }
        int lastRow = sheet.getLastRow();
        int lastColumn = sheet.getLastColumn();

        // the text of every cell, worked out once
        String[][] texts = new String[lastRow + 1][lastColumn + 1];
        for (int row = 1; row <= lastRow; row++) {
            for (int col = 1; col <= lastColumn; col++) {
                texts[row][col] = cellText(sheet, new Coordinate(col, row), valuesOnly);
            }
        }

        // width of each column = its longest text (or header), up to MAX_COLUMN_WIDTH
        int[] widths = new int[lastColumn + 1];
        for (int col = 1; col <= lastColumn; col++) {
            widths[col] = Coordinate.toColumnLetters(col).length();
            for (int row = 1; row <= lastRow; row++) {
                widths[col] = Math.max(widths[col], Math.min(texts[row][col].length(), MAX_COLUMN_WIDTH));
            }
        }
        int rowLabelWidth = String.valueOf(lastRow).length();

        StringBuilder header = new StringBuilder(" ".repeat(rowLabelWidth)).append(" |");
        for (int col = 1; col <= lastColumn; col++) {
            header.append(' ').append(pad(Coordinate.toColumnLetters(col), widths[col])).append(" |");
        }
        System.out.println(header);
        System.out.println("-".repeat(header.length()));

        for (int row = 1; row <= lastRow; row++) {
            StringBuilder line = new StringBuilder(pad(String.valueOf(row), rowLabelWidth)).append(" |");
            for (int col = 1; col <= lastColumn; col++) {
                line.append(' ').append(pad(texts[row][col], widths[col])).append(" |");
            }
            System.out.println(line);
        }
    }

    /** What one cell shows in the table. */
    private static String cellText(Spreadsheet sheet, Coordinate coordinate, boolean valuesOnly) {
        String content = sheet.getCellContent(coordinate);
        Value value = sheet.getCellValue(coordinate);
        if (value == null) {
            return "";
        }
        if (valuesOnly) {
            return value.toString();
        }
        if (content.startsWith("=")) {
            return content + " (" + value + ")";
        }
        return content;
    }

    /** Pads text with spaces to the given width, cutting it with '~' if it is too long. */
    private static String pad(String text, int width) {
        if (text.length() > width) {
            return text.substring(0, width - 1) + "~";
        }
        return text + " ".repeat(width - text.length());
    }

    // ---------- UC9 ----------

    private void exit() {
        if (!offerToSave()) {
            return;                       // the save failed: stay in the program
        }
        running = false;
        System.out.println("Goodbye!");
    }

    // ---------- helpers ----------

    private static String join(List<Coordinate> coordinates) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < coordinates.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(coordinates.get(i));
        }
        return sb.toString();
    }

    private static String capitalise(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    private boolean requireSpreadsheet() {
        if (!controller.hasSpreadsheet()) {
            System.out.println("There is no current spreadsheet. Create a new one (1) or load one (2) first.");
            return false;
        }
        return true;
    }

    private boolean askYesNo(String question) {
        while (true) {
            String answer = readLine(question + " (y/n): ");
            if (answer == null) {
                return false;
            }
            answer = answer.strip().toLowerCase();
            if (answer.equals("y") || answer.equals("yes")) {
                return true;
            }
            if (answer.equals("n") || answer.equals("no")) {
                return false;
            }
            System.out.println("Please answer y or n.");
        }
    }

    /** Reads one whole line, or returns null if there is no more input. */
    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) {
            System.out.println();
            running = false;
            return null;
        }
        return in.nextLine();
    }
}
