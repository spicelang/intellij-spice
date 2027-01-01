# IntelliJ Spice Changelog

## [Unreleased]
- Fix the IDE hanging, while the structure view waits for the language server. The structure view, the breadcrumbs and the sticky lines no longer ask the server
- Speed up Go to Symbol in large projects
- Continue parsing behind syntax errors, so that the following code keeps its structure

## [1.0.16]
- Add support for rvalue references (`&&`)
- Add support for `static_assert`, both at file level and inside function bodies
- Connect to the language server of the Spice compiler (`spice lsp`) for diagnostics, completion, navigation, find usages, rename, documentation and file structure
- Reformat Spice files with the formatter of the Spice compiler
- Add the settings page "Settings | Languages & Frameworks | Spice" to configure the Spice compiler and the formatter
- Fix the indentation of the first line of struct, interface, union and enum definitions
- Fix syntax errors, that were reported for valid code, e.g. doc comments in type bodies, constant expressions of global variables, variables named like builtin functions, parameter names in signatures and overloads of the shift operators
- Insert the closing quote of strings and char literals automatically
- Open the location of compiler errors and warnings by clicking them in the output of a run or a build
- Check the spelling of comments and strings
- Do not highlight strings and char literals across line breaks, which Spice does not allow
- Require IntelliJ Platform 2026.2 or later

## [1.0.15]
- Support IntelliJ 2026.3
- Add support for unions
- Add support for the unwrap operator `!`
- Allow overloading the bitwise operators `&`, `|`, `^`, `~` and the relational operators `<`, `>`, `<=`, `>=`

## [1.0.14]
- Support IntelliJ 2026.2

## [1.0.13]
- Add run configuration to compile and run a Spice program via the `spice` CLI
- Allow setting environment variables in Spice run configurations
- Add a "Spice (Native)" run/debug configuration that builds with `spice build -g` and debugs the executable with GDB (requires the native debugger, e.g. in CLion)
- Offer one-click debugging from the `main` gutter icon and the editor context menu

## [1.0.12]
- Add structure view outlining functions, types and their members
- Add code folding for blocks, type bodies and comments
- Add brace matching for `{}`, `()` and `[]`
- Add automatic indentation after an opening brace
- Add Go to Symbol and Go to Declaration support

## [1.0.11]
- Support IntelliJ 2026.1

## [1.0.10]
- Support IntelliJ 2025.3

## [1.0.9]
- Support IntelliJ 2025.2

## [1.0.8]
- Support IntelliJ 2025.1

## [1.0.7]
- Support IntelliJ 2024.3

## [1.0.6]
- Support IntelliJ 2024.1

## [1.0.5]
- Add new logo
- Introduce new keywords

## [1.0.4]
- Support IntelliJ 2023.2

## [1.0.3]
- Support IntelliJ 2023.1

## [1.0.2]
- Support IntelliJ 2022.3

## [1.0.1]
- Adapt the latest changes to the language grammar
- Improvement to syntax highlighting