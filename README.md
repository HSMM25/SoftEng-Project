# Spreadsheet Project

**Course:** Software Engineering, UPC (EETAC)
**Student:** Sara Ayman Mahmoud Ahmad

A text-menu spreadsheet written in Java. It stores its spreadsheets in **S2V** files
(one line per row, cells separated by `;`). This repository holds every deliverable of
the project, from Deliverable 1 onward.

## Deliverables

| # | Content | Where |
|---|---------|-------|
| 1 | Use cases, use case diagrams, domain model | [`docs/deliverable-1/`](docs/deliverable-1/) |
| 2 | Java classes for the domain model; load and save spreadsheet use cases; set and view cell content | [`src/`](src/) and [`docs/deliverable-2/`](docs/deliverable-2/README.md) |

The code in `src/` grows with each deliverable; the `docs/` folder explains what each
deliverable added.

## How to run

**IntelliJ IDEA:** *File → Open* and choose this folder (the one containing
`spreadsheet.iml`). If IntelliJ asks for an SDK, pick a JDK 21 (or newer). Then open
`src/spreadsheet/Main.java` and press the green ▶ next to `main`.

**Terminal** (from this folder):

```text
javac -d out $(find src -name "*.java")
java -cp out spreadsheet.Main
```

On Windows PowerShell, compile with:

```text
javac -d out (Get-ChildItem -Recurse -Filter *.java src).FullName
java -cp out spreadsheet.Main
```

Example files to load are in [`examples/`](examples/).

## Project structure

```text
src/spreadsheet/
├── Main.java                      entry point: builds the objects and starts the menu
├── ui/TextMenu.java               text menu (input and output only)
├── application/
│   └── SpreadsheetController.java use-case controller (GRASP Controller)
├── persistence/S2VFile.java       reading and writing S2V files
└── domain/                        the domain model (Figure 4 of Deliverable 1)
    ├── Spreadsheet, Cell, Coordinate, InvalidCoordinateException
    ├── content/   Content, NumericalContent, TextContent, FormulaContent, ContentFactory
    ├── value/     Value, NumberValue, TextValue
    └── formula/   FormulaComponent, Operator, Operand, NumberLiteral, CellReference,
                   CellRange, Function, Suma, Min, Max, Promedio
```

The layers depend only inwards: `ui → application → persistence/domain`. The domain
classes do no input/output, so the text menu could be replaced by a graphical
interface without changing them.
