package spreadsheet.domain.formula;

import spreadsheet.domain.Coordinate;
import spreadsheet.domain.EvaluationException;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Domain model: CellRange, a block of cells defined by its top-left and bottom-right
 * corners (2 Coordinates), as in A1:B3. A range may appear only as a function argument.
 */
public class CellRange extends Operand {
    /** Biggest range accepted, so a typo such as A1:ZZZ99999 cannot freeze the program. */
    public static final long MAX_CELLS = 100_000;

    private final Coordinate topLeft;
    private final Coordinate bottomRight;

    /**
     * The two corners may be given in any order (B3:A1 is the same range as A1:B3):
     * the constructor works out the real top-left and bottom-right corners.
     */
    public CellRange(Coordinate corner1, Coordinate corner2) {
        if (corner1 == null || corner2 == null) {
            throw new IllegalArgumentException("A range needs two corners");
        }
        int left = Math.min(corner1.getColumnIndex(), corner2.getColumnIndex());
        int right = Math.max(corner1.getColumnIndex(), corner2.getColumnIndex());
        int top = Math.min(corner1.getRow(), corner2.getRow());
        int bottom = Math.max(corner1.getRow(), corner2.getRow());
        this.topLeft = new Coordinate(left, top);
        this.bottomRight = new Coordinate(right, bottom);
    }

    public Coordinate getTopLeft() {
        return topLeft;
    }

    public Coordinate getBottomRight() {
        return bottomRight;
    }

    /** How many cells the rectangle holds. */
    public long size() {
        long columns = bottomRight.getColumnIndex() - topLeft.getColumnIndex() + 1L;
        long rows = bottomRight.getRow() - topLeft.getRow() + 1L;
        return columns * rows;
    }

    /** Every coordinate inside the rectangle, row by row (UC10 step 5). */
    public List<Coordinate> getCoordinates() {
        List<Coordinate> result = new ArrayList<>();
        for (int row = topLeft.getRow(); row <= bottomRight.getRow(); row++) {
            for (int col = topLeft.getColumnIndex(); col <= bottomRight.getColumnIndex(); col++) {
                result.add(new Coordinate(col, row));
            }
        }
        return result;
    }

    /** UC13 step 1: "if it is a range it will give a list of values from the cells". */
    @Override
    public void addNumbers(List<Double> numbers, CellValueSource cells) throws EvaluationException {
        for (Coordinate c : getCoordinates()) {
            numbers.add(cells.getNumber(c));
        }
    }

    /**
     * A range is a list of numbers, not one number. The parser only accepts ranges as
     * function arguments, where addNumbers is used instead, so this is never reached.
     */
    @Override
    public double getNumber(CellValueSource cells) {
        throw new IllegalStateException("A range can only be used as a function argument");
    }

    @Override
    public void addReferencedCells(Set<Coordinate> cells) {
        cells.addAll(getCoordinates());
    }

    @Override
    public String toString() {
        return topLeft + ":" + bottomRight;
    }
}
