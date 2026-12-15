package spreadsheet.domain.formula.parser;

import org.junit.jupiter.api.Test;
import spreadsheet.domain.FormulaSyntaxException;
import spreadsheet.domain.formula.FormulaComponent;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * UC10: our own parser. Valid formulas give an expression in postfix order;
 * invalid ones are rejected with a message and the position of the error.
 */
class FormulaParserTest {

    /** The expression written as text, e.g. "1 2 3 * +". */
    private static String postfix(String formula) throws FormulaSyntaxException {
        List<FormulaComponent> expression = new FormulaParser(formula).parse();
        StringBuilder sb = new StringBuilder();
        for (FormulaComponent component : expression) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(component);
        }
        return sb.toString();
    }

    /** Checks that the formula is rejected and that the message mentions the expected words. */
    private static FormulaSyntaxException assertSyntaxError(String formula, String expectedInMessage) {
        FormulaSyntaxException e = assertThrows(FormulaSyntaxException.class,
                () -> new FormulaParser(formula).parse(), formula);
        assertTrue(e.getMessage().contains(expectedInMessage),
                formula + " gave \"" + e.getMessage() + "\", expected it to contain \"" + expectedInMessage + "\"");
        return e;
    }

    // ---------- valid formulas ----------

    @Test
    void multiplicationBeforeAddition() throws FormulaSyntaxException {
        assertEquals("1 2 3 * +", postfix("=1+2*3"));
    }

    @Test
    void parenthesesFirst() throws FormulaSyntaxException {
        assertEquals("1 2 + 3 *", postfix("=(1+2)*3"));
    }

    @Test
    void sameLevelOperatorsGoLeftToRight() throws FormulaSyntaxException {
        assertEquals("10 4 - 3 -", postfix("=10-4-3"));
    }

    @Test
    void spacesAreIgnored() throws FormulaSyntaxException {
        assertEquals("A1 2 *", postfix("=  A1 *   2 "));
    }

    @Test
    void lowercaseCellsAndFunctions() throws FormulaSyntaxException {
        assertEquals("SUMA(A1;B2)", postfix("=suma(a1;b2)"));
    }

    @Test
    void signedNumbers() throws FormulaSyntaxException {
        assertEquals("-5 2 +", postfix("=-5+2"));
        assertEquals("2 -3 *", postfix("=2*-3"));
    }

    @Test
    void minusInFrontOfACellOrParentheses() throws FormulaSyntaxException {
        assertEquals("A1 -1 *", postfix("=-A1"));
        assertEquals("A1 2 + -1 *", postfix("=-(A1+2)"));
    }

    @Test
    void functionsRangesAndNesting() throws FormulaSyntaxException {
        assertEquals("SUMA(MAX(A1;3);A1:B2;-2.5) 2 *", postfix("=SUMA(MAX(A1;3);A1:B2;-2.5)*2"));
    }

    @Test
    void reversedRangeIsNormalised() throws FormulaSyntaxException {
        assertEquals("MIN(A1:B3)", postfix("=MIN(B3:A1)"));
    }

    // ---------- syntax errors (UC10 3a, 4a) ----------

    @Test
    void emptyFormula() {
        assertSyntaxError("=", "empty");
        assertSyntaxError("=   ", "empty");
    }

    @Test
    void missingOperands() {
        assertSyntaxError("=1+", "missing operand at the end");
        assertSyntaxError("=*3", "missing operand before");
        assertSyntaxError("=1+*2", "missing operand before");
    }

    @Test
    void missingOperator() {
        assertSyntaxError("=1 2", "missing operator");
        assertSyntaxError("=A1 B1", "missing operator");
    }

    @Test
    void unpairedParentheses() {
        assertSyntaxError("=(1+2", "never closed");
        assertSyntaxError("=1+2)", "no matching");
        assertSyntaxError("=()", "missing operand");
    }

    @Test
    void unknownFunction() {
        assertSyntaxError("=FOO(1)", "unknown function 'FOO'");
        assertSyntaxError("=SUM(1)", "unknown function");
    }

    @Test
    void badFunctionCalls() {
        assertSyntaxError("=SUMA", "must be followed by '('");
        assertSyntaxError("=SUMA()", "at least one argument");
        assertSyntaxError("=SUMA(1;)", "missing argument");
        assertSyntaxError("=MAX(;1)", "missing argument");
        assertSyntaxError("=SUMA(1", "never closed");
    }

    @Test
    void argumentsCannotBeExpressions() {
        assertSyntaxError("=SUMA(1+2)", "expected ';' or ')'");
        assertSyntaxError("=SUMA((1))", "must be a number, a cell, a range or another function");
    }

    @Test
    void rangeOnlyInsideAFunction() {
        assertSyntaxError("=A1:B2", "only be used inside a function");
        assertSyntaxError("=A1:", "a range needs a cell");
    }

    @Test
    void invalidCoordinatesAndNumbers() {
        assertSyntaxError("=A0+1", "invalid cell coordinate 'A0'");
        assertSyntaxError("=1..2", "invalid number");
    }

    @Test
    void unexpectedCharacters() {
        assertSyntaxError("=1+#", "unexpected character '#'");
        assertSyntaxError("=1,2", "unexpected character ','");
        assertSyntaxError("=SUMA(\"x\")", "unexpected character");
    }

    @Test
    void hugeRangeIsRefused() {
        assertSyntaxError("=SUMA(A1:ZZZ99999)", "too big");
    }

    @Test
    void deepNestingDoesNotCrash() {
        String formula = "=" + "(".repeat(500) + "1" + ")".repeat(500);
        assertSyntaxError(formula, "nested too deeply");
    }

    @Test
    void errorPositionPointsAtTheProblem() {
        //                                       0123456789
        assertEquals(3, assertSyntaxError("=1+#", "unexpected").getPosition());
        assertEquals(1, assertSyntaxError("=FOO(1)", "unknown").getPosition());
        assertEquals(9, assertSyntaxError("=SUMA(A1;)", "missing argument").getPosition());
    }
}
