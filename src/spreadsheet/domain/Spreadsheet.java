package spreadsheet.domain;

import spreadsheet.domain.content.Content;
import spreadsheet.domain.content.ContentFactory;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Domain model: Spreadsheet.
 * The grid of cells the user is working on (Spreadsheet 1 ◆── * Cell, "contains").
 *
 * Only non-empty cells are stored: a coordinate that is not in the map is an empty cell.
 * The Spreadsheet creates its own cells (GRASP Creator), and nobody outside can change
 * the map directly (encapsulation).
 */
public class Spreadsheet {
    private final Map<Coordinate, Cell> cells = new HashMap<>();

    /**
     * Stores what the user typed in the cell (UC4 steps 6-7).
     * The type of content (number, text or formula) is decided by ContentFactory.
     * Blank text clears the cell (UC4 extension 6a).
     */
    public void setCellContent(Coordinate coordinate, String text) {
        Content content = ContentFactory.create(text);
        if (content == null) {
            clearCell(coordinate);
            return;
        }
        Cell cell = cells.get(coordinate);
        if (cell == null) {                       // the cell was empty: create it
            cell = new Cell(coordinate);
            cells.put(coordinate, cell);
        }
        cell.setContent(content);
    }

    /** UC5: the cell becomes empty. */
    public void clearCell(Coordinate coordinate) {
        cells.remove(coordinate);
    }

    /** Returns the cell, or null if it is empty. */
    public Cell getCell(Coordinate coordinate) {
        return cells.get(coordinate);
    }

    /** UC6: the content as the user typed it, or "" for an empty cell. Never the value. */
    public String getCellContent(Coordinate coordinate) {
        Cell cell = cells.get(coordinate);
        if (cell == null) {
            return "";
        }
        return cell.getContentText();
    }

    public boolean isEmpty() {
        return cells.isEmpty();
    }

    /** The highest row number that has a non-empty cell (0 if the spreadsheet is empty). */
    public int getLastRow() {
        int last = 0;
        for (Coordinate c : cells.keySet()) {
            last = Math.max(last, c.getRow());
        }
        return last;
    }

    /** The highest column index that has a non-empty cell (0 if the spreadsheet is empty). */
    public int getLastColumn() {
        int last = 0;
        for (Coordinate c : cells.keySet()) {
            last = Math.max(last, c.getColumnIndex());
        }
        return last;
    }

    /** The highest column index with a non-empty cell in the given row (0 if the row is empty). */
    public int getLastColumnInRow(int row) {
        int last = 0;
        for (Coordinate c : cells.keySet()) {
            if (c.getRow() == row) {
                last = Math.max(last, c.getColumnIndex());
            }
        }
        return last;
    }

    /** Read-only view of the non-empty cells. */
    public Collection<Cell> getCells() {
        return Collections.unmodifiableCollection(cells.values());
    }
}
