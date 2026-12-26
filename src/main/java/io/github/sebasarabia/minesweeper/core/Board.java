package io.github.sebasarabia.minesweeper.core;

/** An immutable game board: every move returns a new board, or this one if nothing changed. */
public interface Board {
    int rows();

    int cols();

    boolean inBounds(int r, int c);

    /** Returns whether the cell holds a mine; always false until the first reveal places them. */
    boolean isMine(int r, int c);

    /** Returns the number of mines around the cell, or -1 if the cell itself is a mine. */
    int adjacentMines(int r, int c);

    VisibleState visibleAt(int r, int c);

    boolean isLost();

    boolean isWon();

    int totalMines();

    int flaggedCount();

    /** Returns how many mines are neither flagged nor shown, never less than zero. */
    int minesRemaining();

    /** Opens a hidden cell. The first reveal places the mines, so it is always safe. */
    Board reveal(int r, int c);

    /** Adds or removes the flag on a hidden cell. */
    Board toggleFlag(int r, int c);

    /** Opens the hidden neighbours of a number once flags and shown mines add up to it. */
    Board chord(int r, int c);
}
