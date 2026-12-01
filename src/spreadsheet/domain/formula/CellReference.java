package spreadsheet.domain.formula;

import spreadsheet.domain.Coordinate;
import spreadsheet.domain.EvaluationException;

import java.util.Set;

/** Domain model: CellReference, which "refers to" exactly one Coordinate (e.g. B7 in =B7*2). */
public class CellReference extends Operand {
    private final Coordinate coordinate;

    public CellReference(Coordinate coordinate) {
        if (coordinate == null) {
            throw new IllegalArgumentException("A cell reference needs a coordinate");
        }
        this.coordinate = coordinate;
    }

    public Coordinate getCoordinate() {
        return coordinate;
    }

    /** UC13 step 1: the value of the referred cell, as a number (UC7 rules). */
    @Override
    public double getNumber(CellValueSource cells) throws EvaluationException {
        return cells.getNumber(coordinate);
    }

    @Override
    public void addReferencedCells(Set<Coordinate> cells) {
        cells.add(coordinate);
    }

    @Override
    public String toString() {
        return coordinate.toString();
    }
}
