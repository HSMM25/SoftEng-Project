package spreadsheet.domain.value;

import spreadsheet.domain.EvaluationException;
import spreadsheet.domain.content.ContentFactory;

/** Domain model: TextValue (text : String). */
public class TextValue extends Value {
    private final String text;

    public TextValue(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Text cannot be null");
        }
        this.text = text;
    }

    public String getText() {
        return text;
    }

    /**
     * UC7 "as number": 0 if the text is empty, otherwise the number it represents
     * ("1.2" gives 1.2). Any other text cannot be used as a number (UC7 3a, UC13 1a).
     */
    @Override
    public double asNumber() throws EvaluationException {
        String clean = text.strip();
        if (clean.isEmpty()) {
            return 0;
        }
        if (ContentFactory.isNumber(clean)) {
            return Double.parseDouble(clean);
        }
        throw new EvaluationException(EvaluationException.NOT_A_NUMBER,
                "the text \"" + text + "\" is not a number");
    }

    @Override
    public String asText() {
        return text;
    }

    @Override
    public String toString() {
        return text;
    }
}
