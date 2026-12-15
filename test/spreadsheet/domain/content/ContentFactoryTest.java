package spreadsheet.domain.content;

import org.junit.jupiter.api.Test;
import spreadsheet.domain.FormulaSyntaxException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** UC4 step 6: the type of content is decided from what the user types. */
class ContentFactoryTest {

    @Test
    void numbersBecomeNumericalContent() throws FormulaSyntaxException {
        assertInstanceOf(NumericalContent.class, ContentFactory.create("12"));
        assertInstanceOf(NumericalContent.class, ContentFactory.create("-3.5"));
        assertInstanceOf(NumericalContent.class, ContentFactory.create(" 0.80 "));
    }

    @Test
    void textBecomesTextContent() throws FormulaSyntaxException {
        assertInstanceOf(TextContent.class, ContentFactory.create("hello"));
        assertInstanceOf(TextContent.class, ContentFactory.create("1.2.3"));
        assertInstanceOf(TextContent.class, ContentFactory.create("12abc"));
    }

    @Test
    void equalsSignMakesAFormula() throws FormulaSyntaxException {
        assertInstanceOf(FormulaContent.class, ContentFactory.create("=1+2"));
    }

    @Test
    void blankTextMeansEmptyCell() throws FormulaSyntaxException {
        assertNull(ContentFactory.create(""));
        assertNull(ContentFactory.create("   "));
        assertNull(ContentFactory.create(null));
    }

    @Test
    void badFormulaIsRejectedWhenCreated() {
        assertThrows(FormulaSyntaxException.class, () -> ContentFactory.create("=1+"));
    }

    @Test
    void contentKeepsWhatTheUserTyped() throws FormulaSyntaxException {
        assertEquals("0.80", ContentFactory.create("0.80").getTextualRepresentation());
        assertEquals("=a1 + 1", ContentFactory.create("=a1 + 1").getTextualRepresentation());
    }

    @Test
    void isNumberRecognisesOnlyPlainNumbers() {
        assertTrue(ContentFactory.isNumber("7"));
        assertTrue(ContentFactory.isNumber("+4.5"));
        assertTrue(ContentFactory.isNumber(".5"));
        assertFalse(ContentFactory.isNumber("1e3"));
        assertFalse(ContentFactory.isNumber("NaN"));
        assertFalse(ContentFactory.isNumber("-"));
        assertFalse(ContentFactory.isNumber("."));
    }
}
