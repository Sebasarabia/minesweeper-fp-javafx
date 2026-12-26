package io.github.sebasarabia.minesweeper.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class GameSettingsTest {
    private static GameSettings fromArgs(String args) {
        return GameSettings.fromArgs(args.isEmpty() ? List.of() : List.of(args.split(" ")));
    }

    @Test
    void readsPresetsSizesAndRules() {
        assertEquals(GameSettings.INTERMEDIATE, fromArgs(""));
        assertEquals(GameSettings.BEGINNER, fromArgs("Beginner"));
        assertEquals(
                GameSettings.ADVANCED.withRules(Rules.TWO_STRIKE),
                fromArgs("advanced --two-strike"));
        assertEquals(new GameSettings(5, 6, 7, Rules.CLASSIC), fromArgs("5 6 7"));
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "expert",
                "9 9",
                "2 2 4",
                "0 5 1",
                "5 5 -1",
                "a b c",
                "50000 50000 10",
                "9 9 10 1"
            })
    void rejectsInvalidArguments(String args) {
        assertThrows(IllegalArgumentException.class, () -> fromArgs(args));
    }

    @ParameterizedTest
    @CsvSource({"1,1,0", "100,100,9999"})
    void acceptsTheLimits(int rows, int cols, int mines) {
        assertEquals(mines, new GameSettings(rows, cols, mines, Rules.CLASSIC).mines());
    }

    @Test
    void presetNamesDoNotDependOnTheSystemLanguage() {
        Locale original = Locale.getDefault();
        try {
            Locale.setDefault(Locale.of("tr"));
            assertEquals(GameSettings.INTERMEDIATE, fromArgs("INTERMEDIATE"));
        } finally {
            Locale.setDefault(original);
        }
    }
}
