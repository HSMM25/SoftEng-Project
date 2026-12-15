package spreadsheet.domain.value;

import org.junit.jupiter.api.Test;
import spreadsheet.domain.EvaluationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** UC7: each kind of value shown as a number and as text. */
class ValueTest {

    @Test
    void numberValueAsNumberAndText() {
        NumberValue v = new NumberValue(0.8);
        assertEquals(0.8, v.asNumber());
        assertEquals("0.8", v.asText());
        assertFalse(v.isError());
    }

    @Test
    void wholeNumbersHaveNoDecimalPoint() {
        assertEquals("12", NumberValue.format(12.0));
        assertEquals("-3", NumberValue.format(-3.0));
        assertEquals("0", NumberValue.format(0.0));
    }

    @Test
    void roundingNoiseIsHidden() {
        assertEquals("0.3", NumberValue.format(0.1 + 0.2));
        assertEquals("3.6666666667", NumberValue.format(11.0 / 3));
    }

    @Test
    void numericTextCanBeUsedAsNumber() throws EvaluationException {
        assertEquals(1.2, new TextValue("1.2").asNumber());
        assertEquals(0, new TextValue("").asNumber());
    }

    @Test
    void otherTextIsNotANumber() {
        EvaluationException e = assertThrows(EvaluationException.class, () -> new TextValue("hello").asNumber());
        assertEquals(EvaluationException.NOT_A_NUMBER, e.getCode());
    }

    @Test
    void textValueAsText() {
        assertEquals("hello", new TextValue("hello").asText());
    }

    @Test
    void errorValueCannotBeShownAsNumberOrText() {
        ErrorValue error = new ErrorValue(EvaluationException.DIVISION_BY_ZERO, "division by zero");
        assertTrue(error.isError());
        assertEquals("#DIV/0", error.toString());
        EvaluationException e = assertThrows(EvaluationException.class, error::asNumber);
        assertEquals("#DIV/0", e.getCode());
        assertThrows(EvaluationException.class, error::asText);
    }
}
