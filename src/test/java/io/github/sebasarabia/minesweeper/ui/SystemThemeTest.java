package io.github.sebasarabia.minesweeper.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SystemThemeTest {
    @ParameterizedTest
    @CsvSource({
        "Mac OS X, Dark, true",
        "Mac OS X, '', false",
        "Windows 11, AppsUseLightTheme    REG_DWORD    0x0, true",
        "Windows 11, AppsUseLightTheme    REG_DWORD    0x1, false",
        "Linux, \"'prefer-dark'\", true",
        "Linux, \"'default'\", false"
    })
    void readsTheAnswerOfEachSystem(String os, String output, boolean dark) {
        assertEquals(dark, SystemTheme.isDark(os, output));
    }

    @Test
    void usesAbsolutePathsForSystemTools() {
        assertEquals("/usr/bin/defaults", SystemTheme.command("Mac OS X", null).get(0));
        assertEquals(
                "D:\\Win\\System32\\reg.exe", SystemTheme.command("Windows 11", "D:\\Win").get(0));
    }
}
