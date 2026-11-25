package spreadsheet.domain.formula;

import spreadsheet.domain.Coordinate;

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

    @Override
    public String toString() {
        return coordinate.toString();
    }
}
