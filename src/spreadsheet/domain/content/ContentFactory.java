package spreadsheet.domain.content;

import spreadsheet.domain.FormulaSyntaxException;

/**
 * Decides which kind of Content the user typed (UC4 step 6, UC2 step 6):
 *  - starts with '='       -> FormulaContent (its syntax is checked, UC10)
 *  - an integer or a real  -> NumericalContent
 *  - anything else         -> TextContent
 *  - blank                 -> null (the cell becomes empty)
 */
public class ContentFactory {

    public static Content create(String text) throws FormulaSyntaxException {
        if (text == null || text.isBlank()) {
            return null;
        }
        if (text.startsWith("=")) {
            return new FormulaContent(text);
        }
        if (isNumber(text.strip())) {
            return new NumericalContent(text);
        }
        return new TextContent(text);
    }

    /**
     * True for integers and reals such as 12, -3, +4.5, 0.25, .5 or 7.
     * (an optional sign, digits, and at most one decimal point).
     */
    public static boolean isNumber(String s) {
        if (s.isEmpty()) {
            return false;
        }
        int start = 0;
        if (s.charAt(0) == '+' || s.charAt(0) == '-') {
            start = 1;
        }
        int digits = 0;
        int points = 0;
        for (int i = start; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isDigit(c)) {
                digits++;
            } else if (c == '.') {
                points++;
            } else {
                return false;
            }
        }
        return digits > 0 && points <= 1;
    }
}
