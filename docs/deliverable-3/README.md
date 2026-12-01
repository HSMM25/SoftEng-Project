# Final delivery: values, formulas and our own parser

**Course:** Software Engineering, UPC (EETAC)
**Student:** Sara Ayman Mahmoud Ahmad

This delivery completes the program: cells now have **values**, formulas are
**parsed, checked and calculated**, and every change is **propagated** to the cells
that depend on it. All the use cases of Deliverable 1 are now implemented.

## Delivery checklist

| Operation | Working | Where to see it |
|---|:---:|---|
| Read a spreadsheet | ✔ | Menu `2` (UC2) |
| Save a spreadsheet file | ✔ | Menu `3` (UC3) |
| Set and edit a cell content | ✔ | Menu `4` (UC4), `5` clears (UC5), `6` views the content (UC6) |
| Get the cell value | ✔ | Menu `8` (UC7), as a number or as text |
| See the values in table form | ✔ | Menu `9` (values only) and `7` (contents with values in brackets, UC8) |
| **Formulas** | | |
| Simple formulas, e.g. `=12*4+5` | ✔ | `examples/formulas.s2v`, row 1 |
| Cell references, e.g. `=A1+1` | ✔ | `examples/formulas.s2v`, row 2 |
| Detect cycles, e.g. A1 `=B1`, B1 `=A1+2` | ✔ | `examples/cycle.s2v` is rejected; typing a loop in menu `4` is refused |
| Updating a cell propagates the computation | ✔ | `examples/chain.s2v`: change A1 and B1 to E1 update |
| Functions, e.g. `=MAX(A1;C2;100)` | ✔ | `examples/formulas.s2v`, row 3 |
| Ranges, e.g. `=MAX(A1:B5)` | ✔ | `examples/formulas.s2v`, rows 3 and 4 |
| **Parser** | | |
| Did you implement your own parser? | **Yes** | `domain/formula/parser/`: hand-written tokenizer and recursive-descent parser, no libraries or regular expressions |

## 1. How a formula is handled

```text
"=SUMA(A1:B2;3)*2"
      │  Tokenizer (UC10 steps 1-2)
      ▼
SUMA  (  A1:B2  ;  3  )  *  2                       tokens
      │  FormulaParser (UC10 steps 3-5)
      ▼
[ SUMA(A1:B2;3), 2, * ]                             expression, postfix order
      │  FormulaContent.evaluate (UC13)
      ▼
stack: [13] → [13, 2] → [26]   (if A1:B2 adds up to 10)   value = 26
```

### Tokenizer (`parser/Tokenizer`)

Reads the text after `=` one character at a time, skipping spaces, and produces the
tokens listed in UC10 step 2: numbers, cell references, ranges, function names,
operators `+ - * /`, parentheses and the argument separator `;`. Letters followed by
digits are a cell (`B7`, also lowercase `b7`), a cell followed by `:` and another cell is
a range, and letters alone are a function name. Any other character is a syntax error
that says where it is.

### Parser (`parser/FormulaParser`)

A recursive-descent parser: one method for each rule of the grammar.

```text
expression = term     { ('+' | '-') term }
term       = factor   { ('*' | '/') factor }
factor     = number | cell | function | '(' expression ')' | ('+' | '-') factor
function   = NAME '(' argument { ';' argument } ')'
argument   = ['+' | '-'] number | cell | range | function
```

- `*` and `/` are handled one level below `+` and `-`, so they have **priority**, and
  everything inside parentheses is done first (UC13 step 3). Operators of the same
  level work from left to right: `=10-4-3` is 3.
- As it reads, the parser writes the components in **postfix** order: `=1+2*3`
  becomes `1 2 3 * +` and `=(1+2)*3` becomes `1 2 + 3 *`. This list is the formula's
  *expression* (FormulaContent 1 ◆── 1..* {ordered} FormulaComponent in the domain
  model), and it needs no parentheses.
- It enforces the UC10 rules: operands and operators alternate, every parenthesis is
  closed, only SUMA, MIN, MAX and PROMEDIO exist, each needs at least one argument, and
  an argument is a number, a cell, a range or another function. A range is only
  accepted as a function argument.
- A minus sign in front of something is accepted: `=-5`, `=2*-3`, `=-A1`, `=-(A1+2)`.
- Function names are not case-sensitive (`=suma(a1;1)` works).

Examples of syntax errors and their messages:

| Formula | Message |
|---|---|
| `=1+` | missing operand at the end of the formula |
| `=(1+2` | the '(' is never closed |
| `=1+2)` | ')' has no matching '(' |
| `=FOO(1)` | unknown function 'FOO' (only SUMA, MIN, MAX and PROMEDIO exist) |
| `=SUMA()` | SUMA needs at least one argument |
| `=SUMA(1;)` | missing argument in SUMA |
| `=A1:B2` | a range like A1:B2 can only be used inside a function, e.g. SUMA(A1:B2) |
| `=A0+1` | invalid cell coordinate 'A0' |

In the menu, a `^` is printed under the place where the error was found (UC4 7a).

### Evaluation (UC13)

Each `FormulaComponent` knows what to do with the stack, so the formula never asks
what kind of component it has (polymorphism):

- an **operand** pushes its number. A `NumberLiteral` gives itself, a `CellReference`
  asks the spreadsheet for the cell's number (UC7 rules), and a `Function` gives the
  result of `compute()`.
- an **operator** takes the two numbers on top of the stack and pushes the result.

`Function` turns all its arguments into one list of numbers (a `CellRange` gives one
number per cell) and each subclass overrides `compute()`: `Suma` adds, `Min` and
`Max` pick the smallest and the largest, `Promedio` averages. This is the Template
Method pattern.

The formula classes only need the number in a cell, so they depend on a small
interface, `CellValueSource`, and not on `Spreadsheet` ("program to an interface").
`Spreadsheet` implements it.

### Values and errors

`Value` now has three subclasses. `ErrorValue` is new: it is the value of a formula that
cannot be calculated (UC13 1a and 3a). The content is still stored, the table shows a
short code, and the user is told why.

| Code | When |
|---|---|
| `#DIV/0` | division by zero |
| `#VALUE` | the formula uses a cell with text that is not a number, e.g. `=A2+1` where A2 is `hello` |
| `#NUM` | the result is too big to be stored |

An error spreads: a formula that uses a cell with an error is also an error, and it is
fixed automatically when that cell is fixed.

Each value knows how to show itself as a number and as text, following the UC7 table:

| Content | As number | As text |
|---|---|---|
| Number | the number | the number written as text (`0.80` → `0.8`) |
| Text | 0 if empty, the number it represents, otherwise error 3a | the text |
| Formula | the computed result | the computed result as text |
| Empty cell | 0 | empty string |

## 2. Cycles and propagation

The association **/depends on** stays *derived*, as in the domain model: it is never
stored. Every formula knows the cells it uses (`getReferencedCells()`, with ranges
expanded, UC10 step 5), and the `Spreadsheet` works out who depends on whom from that
when it needs to. That way it can never get out of date.

**UC11, detect cycles (`Spreadsheet.checkNoCycle`).** Before a new formula is stored in
cell X, a depth-first search starts from the cells the formula uses and follows their
formulas. Each cell is visited at most once, so the search always stops. If it gets back
to X, the formula is refused, the cell keeps its old content, and the cells of the loop
are listed:

```text
Circular dependency: B1 -> A1 -> B1. The cell was not changed.
```

A cell that uses itself, even through a range (`=MAX(A1:C9)` in B5), is caught too.

**UC12, recompute (`Spreadsheet.recompute`).** After a change to cell X:

1. find every cell that depends on X, directly or indirectly (search through the
   "used by" relation);
2. sort them so each cell comes after the cells it uses (a topological sort with a
   depth-first search);
3. evaluate them in that order.

Only those cells are recalculated, and each one is calculated once. With A1 `=1`,
A2 `=A1+1`, A3 `=A2*10`, setting A1 to 5 prints:

```text
A1 = 5   (value: 5)
Updated: A2 = 6, A3 = 60
```

Clearing a cell (UC5) recalculates its dependents with that cell as 0.

**Loading (UC2).** A file can use cells before they are defined, so the whole file is
read first. Then the same topological sort is applied to all the cells, which detects
any cycle (UC2 6a), and the cells are evaluated in that order (step 7). If a formula has
a syntax error or there is a cycle, the file is not loaded, the message names the cell,
and the current spreadsheet is unchanged. Cells whose value is an error are loaded and
listed in a warning (UC2 7a).

## 3. What changed since Deliverable 2

| Class | Change |
|---|---|
| `parser/Token`, `parser/Tokenizer`, `parser/FormulaParser` | **New.** Our own parser (UC10). |
| `formula/CellValueSource` | **New.** Interface: the number in a cell. |
| `FormulaComponent`, `Operand`, `Operator`, `NumberLiteral`, `CellReference`, `CellRange` | Each can now evaluate itself and list the cells it uses. `CellRange` accepts its corners in any order (`B3:A1` = `A1:B3`). |
| `Function`, `Suma`, `Min`, `Max`, `Promedio` | `compute()` implemented in each function. |
| `value/ErrorValue` | **New.** The value of a formula that cannot be calculated. |
| `Value`, `NumberValue`, `TextValue` | `asNumber()` / `asText()` (UC7). Numbers are shown without `.0` and with at most 10 decimals (`0.1+0.2` shows `0.3`). |
| `EvaluationException`, `FormulaException`, `FormulaSyntaxException`, `CircularDependencyException` | **New** checked exceptions for UC7 3a/3b, UC13, UC10 3a and UC11 3a. |
| `Content`, `FormulaContent`, `ContentFactory` | A formula is parsed when it is created, so a `FormulaContent` is always valid. |
| `Spreadsheet` | UC11 cycle detection, UC12 recomputation, UC7 values, building from a file. |
| `S2VFile` | Only reads the text; the `Spreadsheet` checks and calculates it. |
| `SpreadsheetController`, `TextMenu` | New options `8` (view value) and `9` (display values); formula errors and updated cells are shown. |

## 4. How to test it

Run `spreadsheet.Main` (see the main README). The menu is:

```text
1. Create new spreadsheet           6. View cell content
2. Load spreadsheet from S2V file   7. Display spreadsheet (contents, with formula values in brackets)
3. Save spreadsheet to S2V file     8. View cell value
4. Edit cell content                9. Display values
5. Clear cell content               0. Exit
```

1. **Formulas, functions, ranges:** load `examples/formulas.s2v`, then `7` and `9`.
2. **Get a value:** `8`, cell `D3`, `n` → `23`; cell `A1`, `n` → error, because "Simple"
   is not a number (UC7 3a).
3. **Propagation:** load `examples/chain.s2v` (A1 = 1, B1 = A1+1, ..., E1 = D1+1).
   Edit A1 to `10`: the menu prints `Updated: B1 = 11, C1 = 12, D1 = 13, E1 = 14`.
4. **Cycle while editing:** in a new spreadsheet, A1 `=B1`, then B1 `=A1+2`
   → `Circular dependency: B1 -> A1 -> B1. The cell was not changed.`
5. **Cycle in a file:** load `examples/cycle.s2v` → refused, the current spreadsheet
   stays.
6. **Syntax error:** edit a cell with `=SUMA(A1;)` → the message and a `^` under the error.
7. **Value errors:** load `examples/errors.s2v` → a warning lists C1, B2 and C2; `9`
   shows `#DIV/0` and `#VALUE`. Edit B1 to `2`: C1 and C2 become 5 and 10.
8. **Save and load again:** save to a new file, load it, display it: same grid and
   values. Inside formulas, `;` is written as `,` in the file.

## Notes

- Following UC7 and UC13, an empty cell counts as 0 everywhere, including inside
  ranges (so `PROMEDIO(A1:A4)` with one empty cell divides by 4).
- Function arguments are numbers, cells, ranges or functions (UC10 step 4), so an
  expression like `SUMA(A1*2;3)` is a syntax error. Write `SUMA(A1;A1;3)` or
  `SUMA(A1;3)+A1` instead.
- A range can hold at most 100 000 cells, so a typo such as `A1:ZZZ99999` cannot freeze
  the program.
