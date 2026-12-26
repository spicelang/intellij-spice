<p align="center">
  <img alt="Spice Logo" src="https://github.com/spicelang/spice/raw/main/docs/docs/static/avatar.png" height="220" />
  <h3 align="center">Spice for IntelliJ IDEA</h3>
  <p align="center">IntelliJ language extension for the Spice programming language.</p>
  <p align="center">
    <a target="_blank" href="https://github.com/spicelang/intellij-spice/releases/latest"><img src="https://img.shields.io/github/v/release/spicelang/intellij-spice?include_prereleases"></a>
    <a target="_blank" href="./.github/workflows/ci.yml"><img src="https://github.com/spicelang/intellij-spice/actions/workflows/ci.yml/badge.svg"></a>
	<a target="_blank" href="./.github/workflows/codeql-analysis.yml"><img src="https://github.com/spicelang/intellij-spice/actions/workflows/codeql-analysis.yml/badge.svg"></a>
    <a target="_blank" href="https://makeapullrequest.com"><img src="https://img.shields.io/badge/PRs-welcome-brightgreen.svg"></a>
    <a target="_blank" href="./LICENSE.md"><img src="https://img.shields.io/github/license/spicelang/intellij-spice"></a>
  </p>
</p>

---

This IntelliJ Spice extension provides language support for the [Spice programming language](https://www.spicelang.com).

## Features
- Syntax highlighting with customization
- Syntax error detection, code folding and Go to Symbol
- Compiler diagnostics, completion, Go to Declaration, Find Usages, Rename, hover documentation and file structure
- Code formatting with the formatter of the Spice compiler
- Running and debugging Spice programs

## Language server
The plugin connects the IDE to the language server of the Spice compiler (`spice lsp`), which provides the diagnostics, completion,
navigation, find usages, rename, documentation, file structure and formatting. It needs a Spice compiler, that provides the `lsp`
subcommand, and an IDE with support for the Language Server Protocol. By default, the plugin runs `spice` from the `PATH`. You can
configure another compiler under "Settings | Languages & Frameworks | Spice".

## Formatting
"Code | Reformat Code" formats Spice files with the language server. You can turn this off under "Settings | Languages &
Frameworks | Spice". Then, or without the language server, the plugin only adjusts the indentation.

## Contribute to the project
If you want to contribute to this project, please ensure you comply with the [contribution guidelines](https://github.com/spicelang/intellij-spice/blob/main/CONTRIBUTING.md).

## Code of Conduct
This project follows our [Code of Conduct](https://github.com/spicelang/intellij-spice/blob/main/CODE_OF_CONDUCT.md). If you encounter a conduct-related issue, please mail [contact@chillibits.com](mailto:contact@chillibits.com).

## License
The project is licensed under the [MIT software license](https://github.com/spicelang/intellij-spice/blob/main/LICENSE) and provided/distributed by ChilliBits.

© ChilliBits 2022-2026