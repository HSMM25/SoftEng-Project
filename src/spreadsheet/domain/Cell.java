package spreadsheet.domain;

import spreadsheet.domain.content.Content;

/**
 * Domain model: Cell.
 * A single position in the spreadsheet, identified by a Coordinate.
 * It is either empty or holds exactly one Content (multiplicity 0..1).
 */
public class Cell {
    private final Coordinate coordinate;
    private Content content;        // null means the cell is empty

    public Cell(Coordinate coordinate) {
        if (coordinate == null) {
            throw new IllegalArgumentException("A cell needs a coordinate");
        }
        this.coordinate = coordinate;
    }

    public Coordinate getCoordinate() {
        return coordinate;
    }

    /** Returns the content, or null if the cell is empty. */
    public Content getContent() {
        return content;
    }

    public void setContent(Content content) {
        this.content = content;
    }

    public void clear() {
        content = null;
    }

    public boolean isEmpty() {
        return content == null;
    }

    /** What the user typed (e.g. "=A1+B1"), or an empty string if the cell is empty (UC6 step 3). */
    public String getContentText() {
        if (content == null) {
            return "";
        }
        return content.getTextualRepresentation();
    }

    @Override
    public String toString() {
        return coordinate + ": " + getContentText();
    }
}
