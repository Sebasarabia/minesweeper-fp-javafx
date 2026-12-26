# Contributing

Contributions are welcome through pull requests. By contributing, you agree that your
contribution is licensed under [Apache-2.0](LICENSE) and that you will follow the
[code of conduct](CODE_OF_CONDUCT.md).

You need JDK 21 or newer. The Maven wrapper downloads Maven for you. On Windows, use
`mvnw.cmd` instead of `./mvnw`.

| Command | What it does |
|---|---|
| `./mvnw javafx:run` | Starts the game |
| `./mvnw verify` | Compiles, runs the tests and checks the formatting, like CI does |
| `./mvnw spotless:apply` | Fixes the formatting |

## Guidelines

- Keep `core` free of JavaFX. Every move returns a new `Board`, or the same one if nothing
  changed.
- Add a test for each rule you change. `GridBoardTest` uses fixed layouts, so tests never
  depend on chance.
- Add a line under "Unreleased" in [`CHANGELOG.md`](CHANGELOG.md) for changes users will
  notice.

## Releasing

1. Set the version and `project.build.outputTimestamp` in `pom.xml`, and rename
   "Unreleased" in the changelog.
2. Merge that through a pull request and wait for the checks on `main`.
3. Tag that commit as `vX.Y.Z` and publish a GitHub release from the tag.
