package spreadsheet.domain.value;

import spreadsheet.domain.EvaluationException;

/**
 * Domain model: Value (abstract).
 * What a content works out to: a NumberValue, a TextValue, or an ErrorValue when a
 * formula's value cannot be calculated (UC13 extensions).
 *
 * Each kind of value knows how to show itself as a number and as text (UC7 table),
 * so the callers never need to ask which kind of value they have (polymorphism).
 */
public abstract class Value {

    /** UC7 "as number". Throws if the value is not numeric (UC7 3a) or is an error (UC7 3b). */
    public abstract double asNumber() throws EvaluationException;

    /** UC7 "as text". Throws if the value is an error (UC7 3b). */
    public abstract String asText() throws EvaluationException;

    /** True only for ErrorValue. */
    public boolean isError() {
        return false;
    }
}
