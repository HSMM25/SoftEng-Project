package spreadsheet.domain.value;

/** Domain model: NumberValue (number : Real). */
public class NumberValue extends Value {
    private final double number;

    public NumberValue(double number) {
        this.number = number;
    }

    public double getNumber() {
        return number;
    }

    @Override
    public String toString() {
        return String.valueOf(number);
    }
}
