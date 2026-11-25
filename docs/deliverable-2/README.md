# Deliverable 2: Domain classes, load and save

**Student:** Sara Ayman Mahmoud Ahmad

## What was asked

1. The Java classes corresponding to the domain model.
2. The code for the **load spreadsheet** and **save spreadsheet** use cases, plus the
   minimum operations to test them: set and view the **content** (not the value) of
   cells. No formula evaluation is needed.

## 1. Domain model → Java classes

Every concept of the domain model in Deliverable 1 (Figure 4) has one Java class.

| Domain model concept | Java class | Notes |
|---|---|---|
| Spreadsheet | `domain.Spreadsheet` | `Map<Coordinate, Cell>` for "contains" (1 ◆── *). Creates its own cells (GRASP Creator). |
| Cell | `domain.Cell` | One `Coordinate` ("identified by") and 0..1 `Content` (`null` = empty). |
| Coordinate (column, row) | `domain.Coordinate` | Parses text such as `B7`; converts `A`↔1, `AA`↔27; `equals`/`hashCode` so it works as a map key. |
| Content (textualRepresentation) | `domain.content.Content` (abstract) | Keeps exactly what the user typed. Has one `Value`. |
| NumericalContent (number) | `domain.content.NumericalContent` | |
| TextContent (text) | `domain.content.TextContent` | |
| FormulaContent (formulaText) | `domain.content.FormulaContent` | Ordered `List<FormulaComponent>` for "expression". |
| Value | `domain.value.Value` (abstract) | |
| NumberValue (number) | `domain.value.NumberValue` | |
| TextValue (text) | `domain.value.TextValue` | |
| FormulaComponent | `domain.formula.FormulaComponent` (abstract) | |
| Operator (symbol) | `domain.formula.Operator` | Only accepts `+ - * /`. |
| Operand | `domain.formula.Operand` (abstract) | |
| NumberLiteral (number) | `domain.formula.NumberLiteral` | |
| CellReference | `domain.formula.CellReference` | "refers to" 1 `Coordinate`. |
| CellRange | `domain.formula.CellRange` | top-left and bottom-right `Coordinate`s; lists the cells inside. |
| Function (name) | `domain.formula.Function` (abstract) | 1..* ordered `Operand` arguments. |
| SUMA, MIN, MAX, PROMEDIO | `Suma`, `Min`, `Max`, `Promedio` | Java class names use the usual capitalisation. |
| S2VFile (path) | `persistence.S2VFile` | Holds the path; does all file reading and writing. |
| /depends on | (not stored) | A derived association: it will be computed from the formula expressions in the next deliverable. |

Two classes are not concepts of the domain model; they are design classes:

- `content.ContentFactory` decides which kind of content the user typed
  (UC4 step 6): starts with `=` → formula; an integer or real → number; anything
  else → text; blank → the cell becomes empty.
- `application.SpreadsheetController` receives the operations of the use cases and
  delegates them (GRASP Controller). It also remembers whether there are unsaved changes.

## 2. Use cases implemented

| Use case | Menu option | Status in Deliverable 2 |
|---|---|---|
| UC1 Create new spreadsheet | 1 | Complete, including 2a (offer to save unsaved changes). |
| UC2 Load spreadsheet from S2V file | 2 | Steps 1-6 and 8, and extensions 1a and 4a. Steps that need formulas (UC10-UC12, extensions 6a and 7a) come in the next deliverable. |
| UC3 Save spreadsheet to S2V file | 3 | Complete, including 3a (overwrite? "No" asks for another path) and 6a (write error keeps the unsaved changes). |
| UC4 Edit cell content | 4 | Content only: coordinate check (4a), type detection, blank content clears the cell (6a). No formula validation or recalculation yet. |
| UC5 Clear cell content | 5 | Content only (no recalculation yet). |
| UC6 View cell content | 6 | Complete. |
| UC8 Display spreadsheet | 7 | Shows the contents of the used range A1 → last row/column. Formula values in brackets come with evaluation. |
| UC9 Exit program | 0 | Complete, including 2a. |
| UC7, UC10-UC13 | | Next deliverable (values and formulas). |

### S2V format rules (from UC2 and UC3)

- **Load:** each line is a row; fields are split on `;` and field *j* goes to column *j*.
  Empty fields are empty cells. Inside a formula, `,` is replaced with `;`.
- **Save:** one line for every row from 1 to the last row with data; each line goes from
  column A to the last non-empty cell of that row. Blank cells and blank rows stay
  blank. Inside a formula, `;` is written as `,`.
- A failed load leaves the current spreadsheet unchanged, because `S2VFile.load()`
  builds a **new** `Spreadsheet` and the controller only switches to it on success.

## 3. How to test it

Run `spreadsheet.Main` (see the main README) and try:

1. **Load:** option `2`, path `examples/shopping.s2v`.
2. **View content:** option `6`, cell `D5` shows `=PROMEDIO(B2;B3;MAX(C2:C3))`
   (in the file it is written with commas).
3. **Display:** option `7` shows the whole grid.
4. **Set content:** option `4`, cell `B2`, content `1.25`; then cell `E1`, content `=SUMA(B2:B3;1)`.
5. **Invalid coordinate:** option `4`, cell `5B` → error, and the prompt asks again.
6. **Save:** option `3`, path `examples/test-output.s2v`. Open the file in a text
   editor: the formula in E1 is written as `=SUMA(B2:B3,1)`.
7. **Round trip:** load `examples/test-output.s2v` again and display it: same grid.
8. **Unsaved changes:** edit a cell, then choose `0` (exit) → you are asked to save first.
9. **Overwrite:** save to a file that exists → you are asked whether to overwrite;
   answering `n` asks for a different path.
10. **Missing file:** option `2` with a path that does not exist → error; the current
    spreadsheet is unchanged.

## Notes

- Text content containing `;` cannot be stored in an S2V file without breaking its
  columns, because the format has no escape character. The project statement does
  not define one, so this case is left as it is.
- Coordinates accept up to 6 column letters (column `ZZZZZZ`), so that the column
  number always fits in a Java `int`.
