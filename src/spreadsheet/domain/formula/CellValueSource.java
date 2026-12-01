package spreadsheet.domain.formula;

import spreadsheet.domain.Coordinate;
import spreadsheet.domain.EvaluationException;

/**
 * What a formula needs from the outside world while it is evaluated: the number in a cell.
 *
 * The formula classes depend only on this interface, not on Spreadsheet itself
 * ("program to an interface"). Spreadsheet implements it by applying the UC7 rules
 * (empty cell = 0, text = the number it represents, formula = its computed value).
 */
public interface CellValueSource {

    double getNumber(Coordinate coordinate) throws EvaluationException;
}
