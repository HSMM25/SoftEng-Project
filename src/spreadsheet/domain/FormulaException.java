package spreadsheet.domain;

/**
 * A formula that the spreadsheet does not accept: either it is badly written
 * (FormulaSyntaxException, UC10) or it creates a circular dependency
 * (CircularDependencyException, UC11).
 *
 * In both cases the cell keeps what it had before (UC4 7a and 7b), and a load
 * leaves the current spreadsheet unchanged (UC2 6a).
 */
public abstract class FormulaException extends Exception {

    protected FormulaException(String message) {
        super(message);
    }
}
