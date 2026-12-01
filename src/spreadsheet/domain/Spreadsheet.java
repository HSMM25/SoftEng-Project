package spreadsheet.domain;

import spreadsheet.domain.content.Content;
import spreadsheet.domain.content.ContentFactory;
import spreadsheet.domain.formula.CellValueSource;
import spreadsheet.domain.value.Value;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Domain model: Spreadsheet.
 * The grid of cells the user is working on (Spreadsheet 1 ◆── * Cell, "contains").
 *
 * Only non-empty cells are stored: a coordinate that is not in the map is an empty cell.
 * The Spreadsheet creates its own cells (GRASP Creator), and nobody outside can change
 * the map directly (encapsulation).
 *
 * The derived association "/depends on" is never stored: it is worked out when needed
 * from the cells each formula refers to, so it can never get out of date.
 *
 * It implements CellValueSource, which is all a formula needs to be evaluated.
 */
public class Spreadsheet implements CellValueSource {
    private final Map<Coordinate, Cell> cells = new HashMap<>();

    // ===================== UC2: build a spreadsheet from a file =====================

    /**
     * UC2 steps 6-7: builds a spreadsheet from the contents read from a file.
     * Every formula is checked (UC10, UC11) and then every cell is calculated (UC12).
     * Throws if a formula has a syntax error or there is a circular dependency (UC2 6a);
     * values that cannot be calculated are kept and marked as errors (UC2 7a).
     *
     * @param contents the text of each non-empty cell, in the order of the file
     */
    public static Spreadsheet fromContents(Map<Coordinate, String> contents) throws FormulaException {
        Spreadsheet sheet = new Spreadsheet();
        for (Map.Entry<Coordinate, String> entry : contents.entrySet()) {
            Coordinate coordinate = entry.getKey();
            Content content;
            try {
                content = ContentFactory.create(entry.getValue());
            } catch (FormulaSyntaxException e) {
                throw new FormulaSyntaxException("cell " + coordinate + ": " + e.getMessage(), e.getPosition());
            }
            if (content != null) {
                sheet.putContent(coordinate, content);
            }
        }
        Set<Coordinate> all = new LinkedHashSet<>();          // in the order of the file, so the
        for (Coordinate coordinate : contents.keySet()) {     // same file always gives the same message
            if (sheet.cells.containsKey(coordinate)) {
                all.add(coordinate);
            }
        }
        List<Coordinate> order = sheet.sortByDependencies(all);                                   // UC11
        for (Coordinate coordinate : order) {                                                     // UC12
            sheet.cells.get(coordinate).getContent().evaluate(sheet);
        }
        return sheet;
    }

    // ===================== UC4 and UC5: change a cell =====================

    /**
     * UC4 steps 6-8: stores what the user typed in the cell and recalculates.
     * The type of content (number, text or formula) is decided by ContentFactory.
     * Blank text clears the cell (UC4 extension 6a).
     *
     * If the formula has a syntax error (UC4 7a) or creates a circular dependency (UC4 7b),
     * an exception is thrown and the cell keeps what it had before.
     *
     * @return the other cells that were recalculated because they depend on this one
     */
    public List<Coordinate> setCellContent(Coordinate coordinate, String text) throws FormulaException {
        Content content = ContentFactory.create(text);                  // UC10
        if (content == null) {
            return clearCell(coordinate);
        }
        checkNoCycle(coordinate, content.getReferencedCells());         // UC11
        putContent(coordinate, content);                                // step 7
        return recompute(coordinate);                                   // step 8, UC12
    }

    /**
     * UC5: the cell becomes empty, and the cells that used it are recalculated with 0.
     *
     * @return the cells that were recalculated
     */
    public List<Coordinate> clearCell(Coordinate coordinate) {
        cells.remove(coordinate);
        return recompute(coordinate);
    }

    private void putContent(Coordinate coordinate, Content content) {
        Cell cell = cells.get(coordinate);
        if (cell == null) {                       // the cell was empty: create it
            cell = new Cell(coordinate);
            cells.put(coordinate, cell);
        }
        cell.setContent(content);
    }

    // ===================== UC11: detect circular dependencies =====================

    /**
     * UC11: starts from the cells used by the new content of cell X and follows the
     * formulas they contain. If the search comes back to X, there is a loop (3a).
     * Each cell is visited at most once, so the search always stops (step 3).
     */
    private void checkNoCycle(Coordinate x, Set<Coordinate> usedByNewContent) throws CircularDependencyException {
        Set<Coordinate> visited = new HashSet<>();
        for (Coordinate used : usedByNewContent) {
            List<Coordinate> path = new ArrayList<>();
            path.add(x);
            if (findPathTo(x, used, path, visited)) {
                throw new CircularDependencyException(path);
            }
        }
    }

    /** Depth-first search: can we reach target from current? On success, path holds the loop. */
    private boolean findPathTo(Coordinate target, Coordinate current, List<Coordinate> path, Set<Coordinate> visited) {
        path.add(current);
        if (current.equals(target)) {
            return true;
        }
        if (visited.add(current)) {                     // add() is false if it was already visited
            for (Coordinate used : getReferencedCells(current)) {
                if (findPathTo(target, used, path, visited)) {
                    return true;
                }
            }
        }
        path.remove(path.size() - 1);
        return false;
    }

    // ===================== UC12: recompute dependent cells =====================

    /**
     * UC12: recalculates the changed cell and every cell that depends on it, directly or
     * indirectly, and no other cell. Cells are calculated after the cells they use.
     *
     * @return the dependent cells that were recalculated (not the changed cell itself)
     */
    private List<Coordinate> recompute(Coordinate changed) {
        Set<Coordinate> dependents = findDependents(changed);           // step 2
        Set<Coordinate> toCalculate = new HashSet<>(dependents);
        toCalculate.add(changed);
        List<Coordinate> order;
        try {
            order = sortByDependencies(toCalculate);                    // step 3
        } catch (CircularDependencyException e) {
            // cannot happen: every formula was checked by UC11 before it was stored
            throw new IllegalStateException(e.getMessage());
        }
        List<Coordinate> recalculated = new ArrayList<>();
        for (Coordinate coordinate : order) {                           // step 4 (UC13)
            Cell cell = cells.get(coordinate);
            if (cell != null) {
                cell.getContent().evaluate(this);
                if (!coordinate.equals(changed)) {
                    recalculated.add(coordinate);
                }
            }
        }
        return recalculated;
    }

    /** UC12 step 2: every cell whose formula uses the given cell, directly or indirectly. */
    private Set<Coordinate> findDependents(Coordinate changed) {
        // who uses each cell: the "depends on" association read backwards
        Map<Coordinate, List<Coordinate>> usedBy = new HashMap<>();
        for (Cell cell : cells.values()) {
            for (Coordinate used : cell.getContent().getReferencedCells()) {
                if (!usedBy.containsKey(used)) {
                    usedBy.put(used, new ArrayList<>());
                }
                usedBy.get(used).add(cell.getCoordinate());
            }
        }
        Set<Coordinate> dependents = new LinkedHashSet<>();
        List<Coordinate> toVisit = new ArrayList<>();
        toVisit.add(changed);
        while (!toVisit.isEmpty()) {
            Coordinate current = toVisit.remove(toVisit.size() - 1);
            for (Coordinate user : usedBy.getOrDefault(current, List.of())) {
                if (dependents.add(user)) {
                    toVisit.add(user);
                }
            }
        }
        dependents.remove(changed);
        return dependents;
    }

    /**
     * UC12 step 3: orders the cells so that every cell comes after the cells it uses
     * (a topological sort, done with a depth-first search).
     * If it finds a loop it throws, listing the cells of the loop (used by UC2, UC11).
     */
    private List<Coordinate> sortByDependencies(Set<Coordinate> toSort) throws CircularDependencyException {
        List<Coordinate> order = new ArrayList<>();
        Set<Coordinate> done = new HashSet<>();
        List<Coordinate> inProgress = new ArrayList<>();
        for (Coordinate coordinate : toSort) {
            visit(coordinate, toSort, done, inProgress, order);
        }
        return order;
    }

    private void visit(Coordinate coordinate, Set<Coordinate> toSort, Set<Coordinate> done,
                       List<Coordinate> inProgress, List<Coordinate> order) throws CircularDependencyException {
        if (done.contains(coordinate)) {
            return;
        }
        int start = inProgress.indexOf(coordinate);
        if (start >= 0) {                                     // we came back to a cell still being visited
            List<Coordinate> cycle = new ArrayList<>(inProgress.subList(start, inProgress.size()));
            cycle.add(coordinate);
            throw new CircularDependencyException(cycle);
        }
        inProgress.add(coordinate);
        for (Coordinate used : getReferencedCells(coordinate)) {
            if (toSort.contains(used)) {
                visit(used, toSort, done, inProgress, order);
            }
        }
        inProgress.remove(inProgress.size() - 1);
        done.add(coordinate);
        order.add(coordinate);                                // after everything it uses
    }

    private Set<Coordinate> getReferencedCells(Coordinate coordinate) {
        Cell cell = cells.get(coordinate);
        if (cell == null) {
            return Set.of();
        }
        return cell.getContent().getReferencedCells();
    }

    // ===================== UC7 and UC13: values =====================

    /** The value of the cell (NumberValue, TextValue or ErrorValue), or null if it is empty. */
    public Value getCellValue(Coordinate coordinate) {
        Cell cell = cells.get(coordinate);
        if (cell == null) {
            return null;
        }
        return cell.getContent().getValue();
    }

    /** UC7 "as number": an empty cell is 0; text must represent a number. */
    public double getCellValueAsNumber(Coordinate coordinate) throws EvaluationException {
        Value value = getCellValue(coordinate);
        if (value == null) {
            return 0;
        }
        return value.asNumber();
    }

    /** UC7 "as text": an empty cell is the empty string. */
    public String getCellValueAsText(Coordinate coordinate) throws EvaluationException {
        Value value = getCellValue(coordinate);
        if (value == null) {
            return "";
        }
        return value.asText();
    }

    /**
     * CellValueSource, used by formulas (UC13 step 1): the number in a cell, following
     * the UC7 rules. The error message says which cell caused the problem.
     */
    @Override
    public double getNumber(Coordinate coordinate) throws EvaluationException {
        Value value = getCellValue(coordinate);
        if (value == null) {
            return 0;                                         // empty cell (UC5 step 4)
        }
        if (value.isError()) {
            throw new EvaluationException(value.toString(), "it uses " + coordinate + ", which has an error");
        }
        try {
            return value.asNumber();
        } catch (EvaluationException e) {
            throw new EvaluationException(e.getCode(), "it uses " + coordinate + ", but " + e.getMessage());
        }
    }

    /** The cells whose value is an error, row by row (UC2 7a: to inform the user). */
    public List<Coordinate> getCellsWithErrors() {
        List<Coordinate> result = new ArrayList<>();
        for (Cell cell : cells.values()) {
            Value value = cell.getContent().getValue();
            if (value != null && value.isError()) {
                result.add(cell.getCoordinate());
            }
        }
        result.sort(Comparator.comparing(Coordinate::getRow).thenComparing(Coordinate::getColumnIndex));
        return result;
    }

    // ===================== reading the grid =====================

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
