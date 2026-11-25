package spreadsheet.domain.content;

import spreadsheet.domain.value.TextValue;
import spreadsheet.domain.value.Value;

/**
 * Domain model: TextContent (text : String).
 * Its value is the text itself.
 */
public class TextContent extends Content {
    private final String text;
    private final TextValue value;

    public TextContent(String text) {
        super(text);
        this.text = text;
        this.value = new TextValue(text);
    }

    public String getText() {
        return text;
    }

    @Override
    public Value getValue() {
        return value;
    }
}
