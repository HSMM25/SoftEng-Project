package spreadsheet.domain;

import java.util.Objects;

/**
 * Domain model: Coordinate (column : String, row : Integer).
 * Column letters (A, B, ..., Z, AA, AB, ...) plus a row number starting at 1, as in A1.
 *
 * A Coordinate never changes after it is created, so it can be used as a key in a Map.
 */
public class Coordinate {
    private static final int MAX_COLUMN_LETTERS = 6;   // keeps the column index inside an int

    private final String column;
    private final int row;

    public Coordinate(String column, int row) {
        if (column == null || !isValidColumn(column.toUpperCase())) {
            throw new IllegalArgumentException("Invalid column: " + column);
        }
        if (row < 1) {
            throw new IllegalArgumentException("Row must be 1 or more: " + row);
        }
        this.column = column.toUpperCase();
        this.row = row;
    }

    /** Builds a coordinate from a column number (A = 1, B = 2, ..., AA = 27) and a row. */
    public Coordinate(int columnIndex, int row) {
        this(toColumnLetters(columnIndex), row);
    }

    /**
     * Reads a coordinate typed by the user, such as "B7" or "aa12".
     * Used by UC4 step 4, UC5 step 2 and UC6 step 2.
     */
    public static Coordinate parse(String text) throws InvalidCoordinateException {
        if (text == null) {
            throw new InvalidCoordinateException("");
        }
        String clean = text.strip().toUpperCase();

        int i = 0;
        while (i < clean.length() && isLetter(clean.charAt(i))) {
            i++;
        }
        String letters = clean.substring(0, i);
        String digits = clean.substring(i);

        if (!isValidColumn(letters) || !isDigits(digits)) {
            throw new InvalidCoordinateException(text);
        }
        int row;
        try {
            row = Integer.parseInt(digits);
        } catch (NumberFormatException e) {          // row number too big for an int
            throw new InvalidCoordinateException(text);
        }
        if (row < 1) {
            throw new InvalidCoordinateException(text);
        }
        return new Coordinate(letters, row);
    }

    public String getColumn() {
        return column;
    }

    public int getRow() {
        return row;
    }

    /** A = 1, B = 2, ..., Z = 26, AA = 27, AB = 28, ... */
    public int getColumnIndex() {
        int index = 0;
        for (int i = 0; i < column.length(); i++) {
            index = index * 26 + (column.charAt(i) - 'A' + 1);
        }
        return index;
    }

    /** 1 -> "A", 26 -> "Z", 27 -> "AA", ... */
    public static String toColumnLetters(int columnIndex) {
        if (columnIndex < 1) {
            throw new IllegalArgumentException("Column index must be 1 or more: " + columnIndex);
        }
        StringBuilder sb = new StringBuilder();
        int n = columnIndex;
        while (n > 0) {
            n--;
            sb.append((char) ('A' + n % 26));
            n = n / 26;
        }
        return sb.reverse().toString();
    }

    private static boolean isLetter(char c) {
        return c >= 'A' && c <= 'Z';
    }

    private static boolean isValidColumn(String letters) {
        if (letters.isEmpty() || letters.length() > MAX_COLUMN_LETTERS) {
            return false;
        }
        for (int i = 0; i < letters.length(); i++) {
            if (!isLetter(letters.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private static boolean isDigits(String s) {
        if (s.isEmpty()) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Coordinate)) return false;
        Coordinate other = (Coordinate) o;
        return row == other.row && column.equals(other.column);
    }

    @Override
    public int hashCode() {
        return Objects.hash(column, row);
    }

    @Override
    public String toString() {
        return column + row;
    }
}
