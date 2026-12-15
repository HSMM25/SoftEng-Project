package spreadsheet.domain;

import spreadsheet.domain.value.Value;

/** Small shortcuts shared by the Spreadsheet tests, so each test reads like the use case. */
final class SpreadsheetTestHelper {

    private SpreadsheetTestHelper() {
    }

    static Coordinate at(String coordinate) {
        try {
            return Coordinate.parse(coordinate);
        } catch (InvalidCoordinateException e) {
            throw new IllegalArgumentException(e);
        }
    }

    /** Sets a cell the way UC4 does, failing the test if the content is rejected. */
    static void set(Spreadsheet sheet, String coordinate, String content) {
        try {
            sheet.setCellContent(at(coordinate), content);
        } catch (FormulaException e) {
            throw new AssertionError("'" + content + "' was rejected in " + coordinate + ": " + e.getMessage());
        }
    }

    /** What the cell shows in the values table: a number, a text, an error code, or "" if empty. */
    static String value(Spreadsheet sheet, String coordinate) {
        Value value = sheet.getCellValue(at(coordinate));
        if (value == null) {
            return "";
        }
        return value.toString();
    }
}
