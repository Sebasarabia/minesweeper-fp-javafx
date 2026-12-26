package io.github.sebasarabia.minesweeper.core;

/** Chooses where the mines go. */
@FunctionalInterface
public interface MinePlacer {
    /**
     * Returns a new grid holding -1 for each mine and the number of adjacent mines elsewhere. The
     * safe cell must not be a mine.
     */
    int[][] placeMines(int rows, int cols, int mineCount, int safeR, int safeC);
}
