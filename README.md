# Spreadsheet Project

[![Tests](https://github.com/HSMM25/SoftEng-Project/actions/workflows/tests.yml/badge.svg)](https://github.com/HSMM25/SoftEng-Project/actions/workflows/tests.yml)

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
| 3 (final) | Values, formulas (our own parser), functions and ranges, cycle detection, propagation of changes | [`src/`](src/) and [`docs/deliverable-3/`](docs/deliverable-3/README.md), with the delivery checklist |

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

Example files to load are in [`examples/`](examples/):

| File | Shows |
|---|---|
| `shopping.s2v` | a small price list with formulas, functions and a range |
| `formulas.s2v` | simple formulas, cell references, functions and ranges |
| `chain.s2v` | propagation: change A1 and B1 to E1 update |
| `errors.s2v` | values that cannot be calculated (`#DIV/0`, `#VALUE`) |
| `cycle.s2v` | a circular dependency: the file is refused |
| `example1.s2v` | text, numbers, blank rows and blank cells |

## Menu

```text
1. Create new spreadsheet           6. View cell content
2. Load spreadsheet from S2V file   7. Display spreadsheet (contents, with formula values in brackets)
3. Save spreadsheet to S2V file     8. View cell value
4. Edit cell content                9. Display values
5. Clear cell content               0. Exit
```

## Automated tests

`test/spreadsheet/SpreadsheetTest.java` has **12 JUnit 5 tests**, one for each item of
the delivery checklist (save and read, edit a cell, get a value, simple formulas, cell
references, cycles, propagation, functions, ranges, and the parser). They run
automatically on GitHub after every push (see the *Actions* tab and the badge at the top).

**Run them in IntelliJ:** right-click the `test` folder → *Run 'All Tests'*. The first
time, IntelliJ downloads JUnit by itself (the library is already set up in the project).
If it shows JUnit in red, open *File → Project Structure → Libraries*, select
`JUnit5.11.4` and click the download/refresh button.

**Run them in a terminal** (from this folder, after downloading
[junit-platform-console-standalone-1.11.4.jar](https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar)
as `junit.jar`):

```bash
javac -d out/main $(find src -name "*.java")
javac -d out/test -cp out/main:junit.jar $(find test -name "*.java")
java -jar junit.jar execute --class-path out/main:out/test --scan-class-path
```

(On Windows PowerShell use `;` instead of `:` in the class paths.)

## Project structure

```text
src/spreadsheet/
├── Main.java                      entry point: builds the objects and starts the menu
├── ui/TextMenu.java               text menu (input and output only)
├── application/
│   └── SpreadsheetController.java use-case controller (GRASP Controller)
├── persistence/S2VFile.java       reading and writing S2V files
└── domain/                        the domain model (Figure 4 of Deliverable 1)
    ├── Spreadsheet, Cell, Coordinate        (Spreadsheet: cycles UC11, recompute UC12)
    ├── InvalidCoordinateException, EvaluationException,
    │   FormulaException, FormulaSyntaxException, CircularDependencyException
    ├── content/   Content, NumericalContent, TextContent, FormulaContent, ContentFactory
    ├── value/     Value, NumberValue, TextValue, ErrorValue
    └── formula/   FormulaComponent, Operator, Operand, NumberLiteral, CellReference,
        │          CellRange, Function, Suma, Min, Max, Promedio, CellValueSource
        └── parser/    Token, Tokenizer, FormulaParser   (our own parser, UC10)

test/spreadsheet/SpreadsheetTest  JUnit 5 tests
.github/workflows/tests.yml        runs the tests on GitHub after every push
```

The layers depend only inwards: `ui → application → persistence/domain`. The domain
classes do no input/output, so the text menu could be replaced by a graphical
interface without changing them.
