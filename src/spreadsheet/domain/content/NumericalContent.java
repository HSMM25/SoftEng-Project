package spreadsheet.domain.content;

import spreadsheet.domain.value.NumberValue;
import spreadsheet.domain.value.Value;

/**
 * Domain model: NumericalContent (number : Real).
 * Its value is simply the number itself.
 */
public class NumericalContent extends Content {
    private final double number;
    private final NumberValue value;

    public NumericalContent(String text) {
        super(text);
        this.number = Double.parseDouble(text.strip());   // ContentFactory checked it is a number
        this.value = new NumberValue(number);
    }

    public double getNumber() {
        return number;
    }

    @Override
    public Value getValue() {
        return value;
    }
}
