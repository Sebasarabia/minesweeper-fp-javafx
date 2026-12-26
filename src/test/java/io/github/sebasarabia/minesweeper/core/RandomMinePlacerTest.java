package io.github.sebasarabia.minesweeper.core;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RandomMinePlacerTest {
    @ParameterizedTest
    @CsvSource({"9,9,10,0,0", "16,30,99,8,15", "16,16,40,15,15", "1,8,3,0,4", "5,5,0,2,2"})
    void placesEveryMineAndKeepsTheSafeZoneFree(int rows, int cols, int mines, int r, int c) {
        for (int seed = 0; seed < 50; seed++) {
            int[][] grid =
                    new RandomMinePlacer(new Random(seed)).placeMines(rows, cols, mines, r, c);

            assertEquals(mines, minesAround(grid, r, c, Math.max(rows, cols)));
            assertEquals(0, minesAround(grid, r, c, 1));
        }
    }

    @ParameterizedTest
    @CsvSource({"3,3,8,1,1", "3,3,8,0,0", "4,4,12,2,1", "2,2,3,1,0"})
    void denseBoardsStillKeepTheFirstCellFree(int rows, int cols, int mines, int r, int c) {
        for (int seed = 0; seed < 50; seed++) {
            int[][] grid =
                    new RandomMinePlacer(new Random(seed)).placeMines(rows, cols, mines, r, c);

            assertEquals(mines, minesAround(grid, r, c, Math.max(rows, cols)));
            assertEquals(0, minesAround(grid, r, c, 0));
        }
    }

    @Test
    void numbersMatchTheMinesAroundThem() {
        int[][] grid = new RandomMinePlacer(new Random(7)).placeMines(16, 30, 99, 4, 4);

        for (int r = 0; r < 16; r++) {
            for (int c = 0; c < 30; c++) {
                if (grid[r][c] != -1) assertEquals(minesAround(grid, r, c, 1), grid[r][c]);
            }
        }
    }

    @Test
    void theSameSeedGivesTheSameBoard() {
        assertArrayEquals(
                new RandomMinePlacer(new Random(3)).placeMines(9, 9, 10, 4, 4),
                new RandomMinePlacer(new Random(3)).placeMines(9, 9, 10, 4, 4));
    }

    private static int minesAround(int[][] grid, int row, int col, int distance) {
        int count = 0;
        for (int r = Math.max(0, row - distance);
                r <= Math.min(grid.length - 1, row + distance);
                r++) {
            for (int c = Math.max(0, col - distance);
                    c <= Math.min(grid[r].length - 1, col + distance);
                    c++) {
                if (grid[r][c] == -1) count++;
            }
        }
        return count;
    }
}
