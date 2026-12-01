package spreadsheet.domain.formula.parser;

import spreadsheet.domain.Coordinate;
import spreadsheet.domain.FormulaSyntaxException;
import spreadsheet.domain.InvalidCoordinateException;
import spreadsheet.domain.formula.CellRange;
import spreadsheet.domain.formula.CellReference;
import spreadsheet.domain.formula.FormulaComponent;
import spreadsheet.domain.formula.Function;
import spreadsheet.domain.formula.NumberLiteral;
import spreadsheet.domain.formula.Operand;
import spreadsheet.domain.formula.Operator;

import java.util.ArrayList;
import java.util.List;

/**
 * UC10 steps 3-5: checks the syntax of a formula and builds its expression.
 * Our own recursive-descent parser (no library). It follows these rules:
 *
 * <pre>
 *   expression = term     { ('+' | '-') term }
 *   term       = factor   { ('*' | '/') factor }
 *   factor     = number | cell | function | '(' expression ')' | ('+' | '-') factor
 *   function   = NAME '(' argument { ';' argument } ')'
 *   argument   = ['+' | '-'] number | cell | range | function
 * </pre>
 *
 * Because '*' and '/' are read one level below '+' and '-', they get priority, and
 * parentheses are read first of all (UC13 step 3). As it reads, the parser writes the
 * components in postfix order: =1+2*3 becomes [1, 2, 3, *, +], and =(1+2)*3 becomes
 * [1, 2, +, 3, *]. That list is the formula's expression, and it needs no parentheses.
 */
public class FormulaParser {
    private static final int MAX_NESTING = 100;     // stops =((((((...)))))) from overflowing the stack

    private final String text;
    private List<Token> tokens;
    private int next;                               // index of the next token to read
    private int nesting;
    private List<FormulaComponent> output;

    /** @param text the whole cell content, starting with '=' */
    public FormulaParser(String text) {
        this.text = text;
    }

    /** Returns the expression in postfix order, or throws if the formula is not valid. */
    public List<FormulaComponent> parse() throws FormulaSyntaxException {
        tokens = new Tokenizer(text).tokenize();
        next = 0;
        nesting = 0;
        output = new ArrayList<>();

        if (tokens.isEmpty()) {
            throw new FormulaSyntaxException("the formula is empty", 1);
        }
        expression();
        if (!atEnd()) {
            Token extra = peek();
            if (extra.is(Token.CLOSE_PARENTHESIS)) {
                throw error("')' has no matching '('", extra);
            }
            throw error("missing operator before '" + extra + "'", extra);
        }
        return output;
    }

    // ---------- grammar rules ----------

    private void expression() throws FormulaSyntaxException {
        term();
        while (!atEnd() && (peek().isOperator('+') || peek().isOperator('-'))) {
            char symbol = take().getText().charAt(0);
            term();
            output.add(new Operator(symbol));
        }
    }

    private void term() throws FormulaSyntaxException {
        factor();
        while (!atEnd() && (peek().isOperator('*') || peek().isOperator('/'))) {
            char symbol = take().getText().charAt(0);
            factor();
            output.add(new Operator(symbol));
        }
    }

    private void factor() throws FormulaSyntaxException {
        if (atEnd()) {
            throw new FormulaSyntaxException("missing operand at the end of the formula", text.length());
        }
        Token token = peek();

        if (token.isOperator('+') || token.isOperator('-')) {       // a sign: -5, -A1, -(A1+2)
            take();
            boolean negative = token.isOperator('-');
            if (!atEnd() && peek().is(Token.NUMBER)) {
                double number = Double.parseDouble(take().getText());
                output.add(new NumberLiteral(negative ? -number : number));
                return;
            }
            enter(token);
            factor();
            nesting--;
            if (negative) {                                        // -x is written as x * -1
                output.add(new NumberLiteral(-1));
                output.add(new Operator('*'));
            }
        } else if (token.is(Token.NUMBER)) {
            output.add(new NumberLiteral(Double.parseDouble(take().getText())));
        } else if (token.is(Token.CELL)) {
            output.add(new CellReference(toCoordinate(take())));
        } else if (token.is(Token.FUNCTION_NAME)) {
            output.add(function());
        } else if (token.is(Token.OPEN_PARENTHESIS)) {
            take();
            enter(token);
            expression();
            nesting--;
            if (atEnd() || !peek().is(Token.CLOSE_PARENTHESIS)) {
                throw error("the '(' is never closed", token);
            }
            take();
        } else if (token.is(Token.RANGE)) {
            throw error("a range like " + token + " can only be used inside a function, e.g. SUMA(" + token + ")", token);
        } else {
            throw error("missing operand before '" + token + "'", token);
        }
    }

    private Function function() throws FormulaSyntaxException {
        Token name = take();
        if (!Function.exists(name.getText())) {
            throw error("unknown function '" + name + "' (only SUMA, MIN, MAX and PROMEDIO exist)", name);
        }
        if (atEnd() || !peek().is(Token.OPEN_PARENTHESIS)) {
            throw error(name + " must be followed by '('", name);
        }
        take();
        enter(name);
        if (!atEnd() && peek().is(Token.CLOSE_PARENTHESIS)) {
            throw error(name + " needs at least one argument", peek());
        }
        List<Operand> arguments = new ArrayList<>();
        while (true) {
            arguments.add(argument(name));
            if (atEnd()) {
                throw error("the '(' of " + name + " is never closed", name);
            }
            Token separator = take();
            if (separator.is(Token.CLOSE_PARENTHESIS)) {
                break;
            }
            if (!separator.is(Token.SEPARATOR)) {
                throw error("expected ';' or ')' in " + name + " but found '" + separator + "'", separator);
            }
        }
        nesting--;
        return Function.create(name.getText(), arguments);
    }

    /** UC10 step 4: an argument must be a number, a cell, a range or another function. */
    private Operand argument(Token function) throws FormulaSyntaxException {
        if (atEnd()) {
            throw error("the '(' of " + function + " is never closed", function);
        }
        Token token = peek();
        if ((token.isOperator('+') || token.isOperator('-'))
                && next + 1 < tokens.size() && tokens.get(next + 1).is(Token.NUMBER)) {
            take();
            double number = Double.parseDouble(take().getText());
            return new NumberLiteral(token.isOperator('-') ? -number : number);
        }
        if (token.is(Token.NUMBER)) {
            return new NumberLiteral(Double.parseDouble(take().getText()));
        }
        if (token.is(Token.CELL)) {
            return new CellReference(toCoordinate(take()));
        }
        if (token.is(Token.RANGE)) {
            return toRange(take());
        }
        if (token.is(Token.FUNCTION_NAME)) {
            return function();
        }
        if (token.is(Token.SEPARATOR) || token.is(Token.CLOSE_PARENTHESIS)) {
            throw error("missing argument in " + function, token);
        }
        throw error("an argument of " + function
                + " must be a number, a cell, a range or another function (found '" + token + "')", token);
    }

    // ---------- helpers ----------

    private Coordinate toCoordinate(Token token) throws FormulaSyntaxException {
        try {
            return Coordinate.parse(token.getText());
        } catch (InvalidCoordinateException e) {          // the Tokenizer already checked it
            throw error("invalid cell coordinate '" + token + "'", token);
        }
    }

    private CellRange toRange(Token token) throws FormulaSyntaxException {
        String[] corners = token.getText().split(":");
        Coordinate first;
        Coordinate second;
        try {
            first = Coordinate.parse(corners[0]);
            second = Coordinate.parse(corners[1]);
        } catch (InvalidCoordinateException e) {
            throw error("invalid range '" + token + "'", token);
        }
        CellRange range = new CellRange(first, second);
        if (range.size() > CellRange.MAX_CELLS) {
            throw error("the range " + token + " is too big (more than " + CellRange.MAX_CELLS + " cells)", token);
        }
        return range;
    }

    private void enter(Token token) throws FormulaSyntaxException {
        nesting++;
        if (nesting > MAX_NESTING) {
            throw error("the formula is nested too deeply", token);
        }
    }

    private boolean atEnd() {
        return next >= tokens.size();
    }

    private Token peek() {
        return tokens.get(next);
    }

    private Token take() {
        return tokens.get(next++);
    }

    private static FormulaSyntaxException error(String message, Token token) {
        return new FormulaSyntaxException(message, token.getPosition());
    }
}
