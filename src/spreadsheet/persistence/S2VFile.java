package spreadsheet.persistence;

import spreadsheet.domain.Cell;
import spreadsheet.domain.Coordinate;
import spreadsheet.domain.FormulaException;
import spreadsheet.domain.Spreadsheet;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Domain model: S2VFile (path : String), where a Spreadsheet is "stored in".
 * A plain text file: each line is one row, and the cell contents are separated by ';'.
 * Inside formulas, the ';' between function arguments is written as ','.
 *
 * All the file reading and writing lives here, outside the domain classes,
 * so the Spreadsheet does not depend on how or where it is stored.
 */
public class S2VFile {
    private final Path path;

    public S2VFile(String path) {
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("The file path cannot be empty");
        }
        this.path = Path.of(path.strip());
    }

    public String getPath() {
        return path.toString();
    }

    public boolean exists() {
        return Files.exists(path);
    }

    /**
     * UC2 steps 4-7: reads the file and builds a new Spreadsheet from it.
     * This class only reads the text; the Spreadsheet checks the formulas (UC10, UC11)
     * and calculates the values (UC12).
     * A new object is returned, so if reading fails (UC2 4a) or a formula is rejected
     * (UC2 6a) the current spreadsheet is untouched.
     */
    public Spreadsheet load() throws IOException, FormulaException {
        List<String> lines = Files.readAllLines(path);
        Map<Coordinate, String> contents = new LinkedHashMap<>();   // keeps the order of the file

        for (int i = 0; i < lines.size(); i++) {
            // the -1 keeps empty fields at the end of the line, e.g. "1;2;;" has 4 fields
            String[] fields = lines.get(i).split(";", -1);
            for (int j = 0; j < fields.length; j++) {
                String field = fields[j];
                if (field.isEmpty()) {
                    continue;                              // an empty field is an empty cell
                }
                if (field.startsWith("=")) {
                    field = field.replace(',', ';');       // ',' in the file -> ';' in the program
                }
                contents.put(new Coordinate(j + 1, i + 1), field);
            }
        }
        return Spreadsheet.fromContents(contents);
    }

    /**
     * UC3 steps 4-6: writes one line per row, from row 1 to the last row with data.
     * Each line goes from column A to the last non-empty cell of that row.
     */
    public void save(Spreadsheet sheet) throws IOException {
        List<String> lines = new ArrayList<>();
        int lastRow = sheet.getLastRow();

        for (int row = 1; row <= lastRow; row++) {
            int lastColumn = sheet.getLastColumnInRow(row);   // 0 for a blank row -> empty line
            StringBuilder line = new StringBuilder();
            for (int col = 1; col <= lastColumn; col++) {
                if (col > 1) {
                    line.append(';');
                }
                line.append(toFileText(sheet.getCell(new Coordinate(col, row))));
            }
            lines.add(line.toString());
        }
        Files.write(path, lines);
    }

    private static String toFileText(Cell cell) {
        if (cell == null) {
            return "";
        }
        String text = cell.getContentText();
        if (text.startsWith("=")) {
            text = text.replace(';', ',');                 // ';' in the program -> ',' in the file
        }
        return text;
    }
}
