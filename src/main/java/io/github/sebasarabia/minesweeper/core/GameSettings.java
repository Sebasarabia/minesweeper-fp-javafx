package io.github.sebasarabia.minesweeper.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** The validated size, mine count and rules of a game. */
public record GameSettings(int rows, int cols, int mines, Rules rules) {
    /** Largest number of rows or columns, which keeps memory use and drawing time reasonable. */
    public static final int MAX_SIDE = 100;

    private static final String TWO_STRIKE_FLAG = "--two-strike";

    public static final GameSettings BEGINNER = new GameSettings(9, 9, 10, Rules.CLASSIC);
    public static final GameSettings INTERMEDIATE = new GameSettings(16, 16, 40, Rules.CLASSIC);
    public static final GameSettings ADVANCED = new GameSettings(16, 30, 99, Rules.CLASSIC);

    public GameSettings {
        Objects.requireNonNull(rules, "rules");
        if (rows < 1 || rows > MAX_SIDE || cols < 1 || cols > MAX_SIDE) {
            throw new IllegalArgumentException(
                    "Rows and columns must be from 1 to " + MAX_SIDE + ".");
        }
        if (mines < 0 || mines >= rows * cols) {
            throw new IllegalArgumentException(
                    "Mines must be from 0 to " + (rows * cols - 1) + ".");
        }
    }

    /**
     * Reads settings from text, such as the fields of a form.
     *
     * @throws IllegalArgumentException if a value is not a whole number or is out of range
     */
    public static GameSettings parse(String rows, String cols, String mines, Rules rules) {
        return new GameSettings(number(rows), number(cols), number(mines), rules);
    }

    /**
     * Reads settings from command-line arguments: a preset name or {@code <rows> <cols> <mines>},
     * plus an optional {@code --two-strike}. No size means {@link #INTERMEDIATE}.
     *
     * @throws IllegalArgumentException if the arguments are not valid
     */
    public static GameSettings fromArgs(List<String> args) {
        List<String> size = new ArrayList<>(args);
        Rules rules = size.remove(TWO_STRIKE_FLAG) ? Rules.TWO_STRIKE : Rules.CLASSIC;
        return switch (size.size()) {
            case 0 -> INTERMEDIATE.withRules(rules);
            case 1 -> preset(size.get(0)).withRules(rules);
            case 3 -> parse(size.get(0), size.get(1), size.get(2), rules);
            default -> throw new IllegalArgumentException("Expected a preset or three numbers.");
        };
    }

    public GameSettings withRules(Rules newRules) {
        return new GameSettings(rows, cols, mines, newRules);
    }

    private static GameSettings preset(String name) {
        return switch (name.toLowerCase(Locale.ROOT)) {
            case "beginner" -> BEGINNER;
            case "intermediate" -> INTERMEDIATE;
            case "advanced" -> ADVANCED;
            default -> throw new IllegalArgumentException("Unknown preset: " + name);
        };
    }

    private static int number(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter whole numbers only.", e);
        }
    }
}
