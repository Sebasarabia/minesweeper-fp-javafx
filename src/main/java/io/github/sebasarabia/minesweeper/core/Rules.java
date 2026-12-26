package io.github.sebasarabia.minesweeper.core;

/** The rule sets a game can be played with. */
public enum Rules {
    /** Revealing a mine ends the game. */
    CLASSIC,

    /**
     * The first mine is forgiven and the second ends the game. Opening safe cells also shows the
     * mines next to them.
     */
    TWO_STRIKE
}
