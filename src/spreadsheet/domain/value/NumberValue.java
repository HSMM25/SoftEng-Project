package spreadsheet.domain.value;

import java.util.Locale;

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
    public double asNumber() {
        return number;
    }

    /** UC7: "the number written as text", e.g. 12 (not 12.0) or 0.3. */
    @Override
    public String asText() {
        return format(number);
    }

    @Override
    public String toString() {
        return format(number);
    }

    /**
     * Writes a number the way a spreadsheet shows it: whole numbers without ".0",
     * and at most 10 decimals so 0.1 + 0.2 shows 0.3 instead of 0.30000000000000004.
     */
    public static String format(double number) {
        if (number == Math.rint(number) && Math.abs(number) < 1e15) {
            return String.valueOf((long) number);
        }
        if (Math.abs(number) >= 1e15 || Math.abs(number) < 1e-6) {
            return String.valueOf(number);           // scientific notation for extreme sizes
        }
        String text = String.format(Locale.ROOT, "%.10f", number);
        while (text.endsWith("0")) {                 // remove the trailing zeros
            text = text.substring(0, text.length() - 1);
        }
        if (text.endsWith(".")) {
            text = text.substring(0, text.length() - 1);
        }
        return text;
    }
}
