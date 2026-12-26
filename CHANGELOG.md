# Changelog

This project follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and
[Semantic Versioning](https://semver.org/).

## Unreleased

## 1.0.0 - 2026-12-26

First release.

### Added

- Two rule sets, chosen in the toolbar or with `--two-strike`: Classic, and Two-strike,
  which forgives the first mine.
- `Ctrl`/`Cmd`+`N` starts a new game.
- Unit tests, and builds on Linux, macOS and Windows for every change.
- `./mvnw javafx:jlink` builds a standalone copy that does not need Java installed.

### Changed

- The project is called `minesweeper-fp-javafx` everywhere. Packages are now under
  `io.github.sebasarabia.minesweeper`, in the standard Maven layout.
- JDK 21 or newer is required, and JavaFX is now 21.
- Boards are limited to 100 rows and 100 columns.
- The mine counter also subtracts mines that are already shown.

### Fixed

- The project now builds on Windows, where Maven could not find JavaFX.
- A finished game can no longer change from won to lost.
- Opening the cells around a number works in Two-strike games.
- New starts another custom game after a custom game, instead of an Intermediate one.
- Invalid sizes show a message instead of being ignored or crashing at startup.
- Zooming starts from the current size, Fit shows the whole board at any size, and the Fit
  button shows whether it is on.
- `Tab` moves out of the board to the other controls.
- The theme check no longer blocks the window when you switch back to it, and runs system tools by absolute path on
  macOS and Windows.
