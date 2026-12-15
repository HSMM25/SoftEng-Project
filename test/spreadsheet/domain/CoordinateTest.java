package spreadsheet.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Coordinates: parsing what the user types (UC4 step 4, UC4 4a) and column letters. */
class CoordinateTest {

    @Test
    void parsesColumnAndRow() throws InvalidCoordinateException {
        Coordinate c = Coordinate.parse("B7");
        assertEquals("B", c.getColumn());
        assertEquals(2, c.getColumnIndex());
        assertEquals(7, c.getRow());
        assertEquals("B7", c.toString());
    }

    @Test
    void acceptsLowercaseAndSpaces() throws InvalidCoordinateException {
        assertEquals(Coordinate.parse("AB12"), Coordinate.parse("  ab12 "));
    }

    @Test
    void columnLettersWorkLikeASpreadsheet() {
        assertEquals("A", Coordinate.toColumnLetters(1));
        assertEquals("Z", Coordinate.toColumnLetters(26));
        assertEquals("AA", Coordinate.toColumnLetters(27));
        assertEquals("AZ", Coordinate.toColumnLetters(52));
        assertEquals("BA", Coordinate.toColumnLetters(53));
    }

    @Test
    void columnIndexAndLettersAreTheSameCoordinate() {
        assertEquals(new Coordinate("AA", 3), new Coordinate(27, 3));
    }

    @Test
    void differentCellsAreNotEqual() throws InvalidCoordinateException {
        assertNotEquals(Coordinate.parse("A1"), Coordinate.parse("A2"));
        assertNotEquals(Coordinate.parse("A1"), Coordinate.parse("B1"));
    }

    @Test
    void rejectsInvalidCoordinates() {
        String[] invalid = {"", "7", "B", "B0", "B-1", "1B", "B7C", "A 1", "ABCDEFG1", "Ñ1"};
        for (String text : invalid) {
            assertThrows(InvalidCoordinateException.class, () -> Coordinate.parse(text), "should reject '" + text + "'");
        }
    }

    @Test
    void rejectsNull() {
        assertThrows(InvalidCoordinateException.class, () -> Coordinate.parse(null));
    }
}
