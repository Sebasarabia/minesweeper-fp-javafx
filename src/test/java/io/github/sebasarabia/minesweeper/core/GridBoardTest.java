package io.github.sebasarabia.minesweeper.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class GridBoardTest {
    /** Two mines in the top row: {@code * 2 * 1 0}. */
    private static final int[][] TWO_MINES = {
        {-1, 2, -1, 1, 0},
        {1, 2, 1, 1, 0},
        {0, 0, 0, 0, 0}
    };

    /** One row with one mine: {@code * 1 0 0}. */
    private static final int[][] ONE_ROW = {{-1, 1, 0, 0}};

    private static Board board(int[][] layout, int mines, Rules rules) {
        GameSettings settings = new GameSettings(layout.length, layout[0].length, mines, rules);
        return new GridBoard(settings, (rows, cols, count, safeR, safeC) -> layout);
    }

    @ParameterizedTest
    @EnumSource
    void movesReturnNewBoardsAndLeaveTheOldOneUnchanged(Rules rules) {
        Board before = board(TWO_MINES, 2, rules);

        Board after = before.toggleFlag(0, 0).reveal(0, 1);

        assertNotSame(before, after);
        assertEquals(VisibleState.HIDDEN, before.visibleAt(0, 0));
        assertEquals(VisibleState.HIDDEN, before.visibleAt(0, 1));
        assertEquals(0, before.flaggedCount());
        assertEquals(VisibleState.REVEALED, after.visibleAt(0, 1));
    }

    @Test
    void revealingAnEmptyCellOpensItsRegion() {
        Board board = board(TWO_MINES, 2, Rules.CLASSIC).reveal(2, 0);

        assertEquals(VisibleState.REVEALED, board.visibleAt(0, 4));
        assertEquals(VisibleState.REVEALED, board.visibleAt(1, 1));
        assertEquals(VisibleState.HIDDEN, board.visibleAt(0, 1));
        assertEquals(VisibleState.HIDDEN, board.visibleAt(0, 0));
        assertFalse(board.isWon());
        assertTrue(board.reveal(0, 1).isWon());
    }

    @ParameterizedTest
    @EnumSource
    void flaggedCellsCannotBeRevealed(Rules rules) {
        Board board = board(TWO_MINES, 2, rules).toggleFlag(0, 0);

        assertSame(board, board.reveal(0, 0));
        assertEquals(1, board.minesRemaining());
        assertEquals(2, board.toggleFlag(0, 0).minesRemaining());
    }

    @ParameterizedTest
    @EnumSource
    void movesOutsideTheBoardDoNothing(Rules rules) {
        Board board = board(TWO_MINES, 2, rules);

        assertSame(board, board.reveal(-1, 0));
        assertSame(board, board.toggleFlag(0, 5));
        assertSame(board, board.chord(3, 0));
    }

    @Test
    void classicEndsOnTheFirstMineAndShowsAllOfThem() {
        Board board = board(TWO_MINES, 2, Rules.CLASSIC).reveal(0, 1).reveal(0, 0);

        assertTrue(board.isLost());
        assertFalse(board.isWon());
        assertEquals(VisibleState.REVEALED, board.visibleAt(0, 2));
        assertSame(board, board.reveal(2, 0));
    }

    @Test
    void classicKeepsNeighbouringMinesHidden() {
        Board board = board(TWO_MINES, 2, Rules.CLASSIC).reveal(0, 1);

        assertEquals(VisibleState.HIDDEN, board.visibleAt(0, 0));
        assertEquals(2, board.minesRemaining());
    }

    @Test
    void twoStrikeForgivesTheFirstMineAndEndsOnTheSecond() {
        Board opened = board(TWO_MINES, 2, Rules.TWO_STRIKE).reveal(1, 0);
        assertEquals(VisibleState.REVEALED, opened.visibleAt(0, 0));
        assertEquals(VisibleState.HIDDEN, opened.visibleAt(0, 2));

        for (int col : new int[] {0, 2}) { // a mine already shown, and a hidden one
            Board first = opened.reveal(0, col);

            assertFalse(first.isLost());
            assertEquals(VisibleState.REVEALED, first.visibleAt(0, col));
            assertTrue(first.reveal(0, 0).isLost());
            assertTrue(first.reveal(0, 2).isLost());
        }
    }

    @Test
    void twoStrikeShowsMinesNextToOpenedCells() {
        Board board = board(TWO_MINES, 2, Rules.TWO_STRIKE).toggleFlag(0, 0).reveal(0, 1);

        assertEquals(VisibleState.REVEALED, board.visibleAt(0, 0));
        assertEquals(VisibleState.REVEALED, board.visibleAt(0, 2));
        assertEquals(0, board.flaggedCount());
        assertEquals(0, board.minesRemaining());
        assertFalse(board.isLost());
    }

    @Test
    void chordOpensNeighboursOnceTheFlagsMatch() {
        Board board = board(TWO_MINES, 2, Rules.CLASSIC).reveal(0, 1).toggleFlag(0, 0);
        assertSame(board, board.chord(0, 1));

        Board opened = board.toggleFlag(0, 2).chord(0, 1);

        assertEquals(VisibleState.REVEALED, opened.visibleAt(1, 1));
        assertFalse(opened.isLost());
    }

    @Test
    void chordOnAWrongFlagLosesAClassicGame() {
        Board board =
                board(TWO_MINES, 2, Rules.CLASSIC)
                        .reveal(0, 1)
                        .toggleFlag(0, 0)
                        .toggleFlag(1, 1)
                        .chord(0, 1);

        assertTrue(board.isLost());
    }

    @Test
    void chordCountsShownMinesInTwoStrike() {
        Board board = board(TWO_MINES, 2, Rules.TWO_STRIKE).reveal(0, 1).chord(0, 1);

        assertEquals(VisibleState.REVEALED, board.visibleAt(1, 1));
        assertFalse(board.isLost());
    }

    @ParameterizedTest
    @EnumSource
    void aWonGameCannotBeChanged(Rules rules) {
        Board won = board(ONE_ROW, 1, rules).reveal(0, 3);

        assertTrue(won.isWon());
        assertSame(won, won.reveal(0, 0));
        assertSame(won, won.toggleFlag(0, 0));
        assertSame(won, won.chord(0, 1));
    }
}
