# minesweeper-fp-javafx

[![CI](https://github.com/Sebasarabia/minesweeper-fp-javafx/actions/workflows/ci.yml/badge.svg)](https://github.com/Sebasarabia/minesweeper-fp-javafx/actions/workflows/ci.yml)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/Sebasarabia/minesweeper-fp-javafx/badge)](https://scorecard.dev/viewer/?uri=github.com/Sebasarabia/minesweeper-fp-javafx)
[![License](https://img.shields.io/badge/license-Apache--2.0-blue)](LICENSE)

Minesweeper for the desktop, written in Java with a functional core: the board is
immutable, and every move returns a new one. JavaFX draws it.

![A Beginner game in progress](docs/screenshot.png)

## Run it

You need JDK 21 or newer. The Maven wrapper downloads everything else.

```bash
git clone https://github.com/Sebasarabia/minesweeper-fp-javafx.git
cd minesweeper-fp-javafx
./mvnw javafx:run
```

On Windows, use `mvnw.cmd javafx:run`. On Linux, the wrapper also needs `unzip`.

To start with a specific game, pass a preset (`beginner`, `intermediate` or `advanced`) or
`<rows> <cols> <mines>`, and add `--two-strike` for those rules:

```bash
./mvnw javafx:run -Djavafx.args="advanced --two-strike"
```

To build a standalone copy that runs without Java installed:

```bash
./mvnw javafx:jlink
target/minesweeper/bin/minesweeper beginner
```

This step needs a JDK without its own copy of JavaFX, such as Eclipse Temurin or Amazon
Corretto. With a "Full" JDK such as Liberica Full, it stops with a `Hash of javafx.base`
error. On Linux and macOS, keep the result in a folder without spaces in its path, because
the start script that the JDK generates does not support them.

## How to play

| Action | Mouse | Keyboard |
|---|---|---|
| Move the selection | | Arrow keys |
| Reveal a cell | Click | `Space` |
| Add or remove a flag | Right-click | `F` |
| Open the cells around a number | Double-click | `Enter` |
| Zoom | `Ctrl`/`Cmd` + scroll, or pinch | `+`, `-`, `0` |
| Pan | Scroll | |
| New game | **New** | `Ctrl`/`Cmd` + `N` |

The first cell you reveal is always safe, and so are its neighbours when the board has
room. Opening the cells around a number works once the flags and visible mines next to it
add up to that number.

### Rules

- **Classic:** revealing a mine ends the game.
- **Two-strike:** the first mine is forgiven and the second ends the game. Opening safe
  cells also shows the mines next to them. Revealing a mine that is already visible counts
  as a strike.

Boards can have up to 100 rows and 100 columns. The colours follow the system's light or
dark theme when it can be detected, and are light otherwise.

## How it works

```text
src/main/java/io/github/sebasarabia/minesweeper/
  Main.java   Entry point; reads the command-line arguments
  core/       Game rules, with no dependency on JavaFX
  ui/         JavaFX window, canvas drawing and theme detection
```

- `GridBoard` implements the immutable `Board`. The mines are placed on the first reveal.
- `MinePlacer` decides where the mines go. The game uses `RandomMinePlacer`, and the tests
  use fixed layouts.
- `BoardView` turns input into `UnaryOperator<Board>` functions. `GameWindow` applies them
  and is the only place that holds the current board.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). Please report security problems
[privately](SECURITY.md).

## License

[Apache-2.0](LICENSE)
