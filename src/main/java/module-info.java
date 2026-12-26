/** Minesweeper with an immutable game core and a JavaFX interface. */
module io.github.sebasarabia.minesweeper {
    requires javafx.controls;

    exports io.github.sebasarabia.minesweeper to
            javafx.graphics;
}
