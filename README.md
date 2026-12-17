---
title: charlieplusplus (.chpp)
description: Math-oriented language compiling to Java with Hindley-Milner inference.
---
<script type="application/ld+json">
{
  "@context": "https://schema.org",
  "@type": "SoftwareSourceCode",
  "name": "charlieplusplus",
  "alternateName": [".chpp", "Charlie++", "CharliePlusPlus"],
  "programmingLanguage": "Java",
  "url": "https://github.io",
  "codeRepository": "https://github.com",
  "author": {
    "@type": "Person",
    "name": "Charlie Hamilton",
    "alternateName": "potato-27",
    "url": "https://github.com"
  }
}
</script>
# charlie++ (.chpp, charlieplusplus)

Charlie++ is a statically typed, math-friendly language that transpiles to java source code, complete with Hindley-Milner type inference, template specialization and monomorphism, optimized, fast `double[]` N-D arrays, native matrix multiplication, and more, Created by Charlie Hamilton (potato-27).

Charlie++ was designed with the idea of writing code like whiteboard math, while maintaining the efficiency of optimized Java code.

## System Architecture Pipeline

The compiler takes an input of a `.chpp` source file and passes it through the pipeline to create functional Java architecture.

1. **Lexing** (`Lexer.java`): Takes in the raw source string and iterates through and consumes each character, processing them into tokens and passing through a list of all of the tokens in order, with line-tracking and literal values.
2. **Parsing** (`Parser.java`): Takes the list of tokens from the lexer and iterates through each token, parsing them into appropriate nodes by passing them through a recursive descent parser, translating the token list into an Abstract Syntax Tree (AST).
3. **Type inferencing** (`TypeResolver.java`): Goes through the abstract syntax tree from the parser and resolves any undetermined types for variables and functions, passing along a map of variable and function names with their corresponding types.
4. **Code generation** (`CodeGenerator.java`): Takes in the type map from the type resolver and the AST from the parser and generates the java equivalent of each statement and expression and writes new java files, and automatically executes them.

## Language Design & Features

- **Semicolon free:** Statements are terminated with newlines, and multi-line lists and blocks work as expected.
- **Type inference:** No explicit types are used at all, all types are handled internally with Hindley-Milner unification, and each method call site generates a unique specialized method for the given argument types.
- **Built-in arrays:** Charlie++ features built-in, flat `double[]` arrays, with `int[]` shape, as well as `offset` and `strides`, so nested arrays and matrices can be used without compromising runtime efficiency with Double boxing, and data can still be viewed.
- **Math-first syntax:** All basic operators (`+`, `-`, `*`, `/`) are overloaded to handle not only basic operations, but also matrix-scalar operations and element-wise operations, the language also features the `@` operator, for matrix multiplication and dot-products. Implicit multiplication is another feature, where `2x` would be broken down into `2 * x` so users can write clean, math notation-like expressions like `x^2 + 3x - 5`. Clean for loops like `for n in 1...10 where n % 2 == 0` are also valid syntax.

### Example

```javascript
import linalg

fun relu(x) = if x > 0 { x } else { 0 }
fun poly(x) = x^2 + 3x - 5

fun main() {
    let start = clock()

    

    let A = [[2, 1, -1],
             [-3, -1, 2],
             [-2, 1, 2]]
    let b = [8, -11, -3]

    let x = linalg.solve(A, b)
    let elapsed = clock() - start

    // comments are still done with double forward slashes
    print(x)
    print(poly(4))
    print(relu(-3))
    print(elapsed)
}
```

Output:

```
[2.0, 3.0, -1.0]
23.0
0.0
1.5929999972286168E-4
```

## Variables, Functions, and Control Flow

- Declare variables with `let x = 8` or just `let x`, and reassign using any of `=`, `+=`, `-=`, `*=`, `/=`, `%=`, `^=`, or `@=`
- Define functions with `fun name(a, b) { ... }` or shorthand with `fun f(x) = x^2`, or shorthand can feature piecewise functions like `fun relu(x) = if x > 0 { x } else { 0 }`
- Conditionals work the same as in java with `if` / `else if` / `else`, or `while`, though parenthesis are not required around conditions. For loops are written as `for i in 0...99` with optional `where` filters or instead of a range operator a list or matrix can be used, and `break` and `continue` keywords can be used to exit.

## Built-Ins

- **I/O and system diagnostic:** `print`, `inputString`, `inputNum`, `clock`
- **Math:** `sin`, `cos`, `tan`, `arcsin`, `arccos`, `arctan`, `ln`, `log`, `sqrt`, `abs`, `floor`, `int`, constants `pi` and `e`
- **Arrays:** `copy`, `append`, `concat`, `shape`, `dim`

## Standard Libraries

Import libraries using `import` (e.g. `import calc`) then use dot to access library with the function name (e.g. `calc.derive`)

- **linalg:** `zeros`, `ones`, `identity`, `diag`, `transpose`, `norm`, `normalize`, `rref`, `rank`, `solve`
- **calc:** `derive`, `integrate`

## Prerequisites and Running

- **Java:** JDK 17 or newer

Both wrapper scripts automatically compile `/src` into `/build` on the first run if `build/Compiler.class` is missing, then run `Compiler` on the given `.chpp` file:

- **macOS / Linux:**
```bash
./chpp path/to/program.chpp
```
- **Windows:**
```bat
chpp.bat path\to\program.chpp
```
If you modify any compiler source files under `src/`, delete `build/` before running again so the wrapper recompiles `built/Compiler.class`.

