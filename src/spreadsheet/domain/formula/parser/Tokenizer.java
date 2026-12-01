package spreadsheet.domain.formula.parser;

import spreadsheet.domain.Coordinate;
import spreadsheet.domain.FormulaSyntaxException;
import spreadsheet.domain.InvalidCoordinateException;
import spreadsheet.domain.content.ContentFactory;
import spreadsheet.domain.formula.Operator;

import java.util.ArrayList;
import java.util.List;

/**
 * UC10 steps 1-2: reads the text after the '=' character by character, ignoring spaces,
 * and splits it into tokens: numbers, cell references, ranges, function names,
 * operators (+ - * /), parentheses and the argument separator (;).
 *
 * Written by hand: it does not use regular expressions or any parsing library.
 */
public class Tokenizer {
    private final String text;      // the whole cell content, starting with '='
    private int pos;                // the character being read

    public Tokenizer(String text) {
        this.text = text;
    }

    public List<Token> tokenize() throws FormulaSyntaxException {
        List<Token> tokens = new ArrayList<>();
        pos = 1;                                    // skip the '='
        while (true) {
            skipSpaces();
            if (pos >= text.length()) {
                return tokens;
            }
            char c = text.charAt(pos);
            if (Character.isDigit(c) || c == '.') {
                tokens.add(readNumber());
            } else if (isLetter(c)) {
                tokens.add(readWord());
            } else if (Operator.isOperator(c)) {
                tokens.add(new Token(Token.OPERATOR, String.valueOf(c), pos++));
            } else if (c == '(') {
                tokens.add(new Token(Token.OPEN_PARENTHESIS, "(", pos++));
            } else if (c == ')') {
                tokens.add(new Token(Token.CLOSE_PARENTHESIS, ")", pos++));
            } else if (c == ';') {
                tokens.add(new Token(Token.SEPARATOR, ";", pos++));
            } else if (c == ':') {
                throw new FormulaSyntaxException("':' must go between two cells, as in A1:B3", pos);
            } else {
                throw new FormulaSyntaxException("unexpected character '" + c + "'", pos);
            }
        }
    }

    /** A number such as 12, 3.5 or .5 */
    private Token readNumber() throws FormulaSyntaxException {
        int start = pos;
        while (pos < text.length() && (Character.isDigit(text.charAt(pos)) || text.charAt(pos) == '.')) {
            pos++;
        }
        String number = text.substring(start, pos);
        if (!ContentFactory.isNumber(number)) {
            throw new FormulaSyntaxException("invalid number '" + number + "'", start);
        }
        return new Token(Token.NUMBER, number, start);
    }

    /**
     * Letters followed by digits are a cell reference (B7), and a cell reference
     * followed by ':' and another cell is a range (A1:B3).
     * Letters alone are a function name (SUMA). Lowercase is accepted (b7, suma).
     */
    private Token readWord() throws FormulaSyntaxException {
        int start = pos;
        String first = readCell();
        if (first == null) {                            // only letters: a function name
            return new Token(Token.FUNCTION_NAME, text.substring(start, pos).toUpperCase(), start);
        }
        int afterFirst = pos;
        skipSpaces();
        if (pos < text.length() && text.charAt(pos) == ':') {
            pos++;
            skipSpaces();
            int secondStart = pos;
            String second = readCell();
            if (second == null) {
                throw new FormulaSyntaxException("a range needs a cell after ':', as in A1:B3", secondStart);
            }
            return new Token(Token.RANGE, first + ":" + second, start);
        }
        pos = afterFirst;                               // the spaces are read again by tokenize()
        return new Token(Token.CELL, first, start);
    }

    /**
     * Reads letters and then digits. Returns the coordinate as text (e.g. "B7"),
     * or null if there were no digits after the letters (then it is a name).
     */
    private String readCell() throws FormulaSyntaxException {
        int start = pos;
        while (pos < text.length() && isLetter(text.charAt(pos))) {
            pos++;
        }
        int lettersEnd = pos;
        while (pos < text.length() && Character.isDigit(text.charAt(pos))) {
            pos++;
        }
        if (pos == lettersEnd) {
            return null;
        }
        String word = text.substring(start, pos);
        try {
            return Coordinate.parse(word).toString();   // checks the row is >= 1, etc.
        } catch (InvalidCoordinateException e) {
            throw new FormulaSyntaxException("invalid cell coordinate '" + word + "'", start);
        }
    }

    private void skipSpaces() {
        while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) {
            pos++;
        }
    }

    private static boolean isLetter(char c) {
        return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z');
    }
}
