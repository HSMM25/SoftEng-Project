package spreadsheet.domain.formula;

import spreadsheet.domain.Coordinate;

import java.util.ArrayList;
import java.util.List;

/**
 * Domain model: CellRange, a block of cells defined by its top-left and bottom-right
 * corners (2 Coordinates), as in A1:B3. A range may appear only as a function argument.
 */
public class CellRange extends Operand {
    private final Coordinate topLeft;
    private final Coordinate bottomRight;

    public CellRange(Coordinate topLeft, Coordinate bottomRight) {
        if (topLeft == null || bottomRight == null) {
            throw new IllegalArgumentException("A range needs two corners");
        }
        if (topLeft.getColumnIndex() > bottomRight.getColumnIndex()
                || topLeft.getRow() > bottomRight.getRow()) {
            throw new IllegalArgumentException("Corners in the wrong order: " + topLeft + ":" + bottomRight);
        }
        this.topLeft = topLeft;
        this.bottomRight = bottomRight;
    }

    public Coordinate getTopLeft() {
        return topLeft;
    }

    public Coordinate getBottomRight() {
        return bottomRight;
    }

    /** Every coordinate inside the rectangle, row by row (used by UC10 step 5). */
    public List<Coordinate> getCoordinates() {
        List<Coordinate> result = new ArrayList<>();
        for (int row = topLeft.getRow(); row <= bottomRight.getRow(); row++) {
            for (int col = topLeft.getColumnIndex(); col <= bottomRight.getColumnIndex(); col++) {
                result.add(new Coordinate(col, row));
            }
        }
        return result;
    }

    @Override
    public String toString() {
        return topLeft + ":" + bottomRight;
    }
}
