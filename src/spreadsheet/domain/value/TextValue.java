package spreadsheet.domain.value;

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

    @Override
    public String toString() {
        return text;
    }
}
