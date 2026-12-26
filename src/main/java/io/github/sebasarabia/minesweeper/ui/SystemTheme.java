package io.github.sebasarabia.minesweeper.ui;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/** Best-effort detection of the operating system's dark mode. */
final class SystemTheme {
    private static final long TIMEOUT_SECONDS = 2;

    private SystemTheme() {}

    /** Returns whether the system prefers a dark theme, or {@code false} if that is unknown. */
    static boolean isDark() {
        String os = System.getProperty("os.name", "");
        return isDark(os, run(command(os, System.getenv("SystemRoot"))));
    }

    /**
     * Returns the query for an operating system. System tools are addressed by absolute path, so a
     * program with the same name in the working directory is never started by mistake.
     */
    static List<String> command(String os, String windowsRoot) {
        String name = os.toLowerCase(Locale.ROOT);
        if (name.contains("mac")) {
            return List.of("/usr/bin/defaults", "read", "-g", "AppleInterfaceStyle");
        }
        if (name.contains("win")) {
            String root = windowsRoot == null ? "C:\\Windows" : windowsRoot;
            return List.of(
                    root + "\\System32\\reg.exe",
                    "query",
                    "HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Themes\\Personalize",
                    "/v",
                    "AppsUseLightTheme");
        }
        return List.of("gsettings", "get", "org.gnome.desktop.interface", "color-scheme");
    }

    static boolean isDark(String os, String output) {
        String name = os.toLowerCase(Locale.ROOT);
        String value = output.trim().toLowerCase(Locale.ROOT);
        if (name.contains("mac")) return value.equals("dark");
        if (name.contains("win")) return value.endsWith("0x0");
        return value.contains("dark");
    }

    private static String run(List<String> command) {
        Process process = null;
        try {
            process =
                    new ProcessBuilder(command)
                            .redirectError(ProcessBuilder.Redirect.DISCARD)
                            .start();
            // The answer is one short line, so it fits in the pipe while we wait.
            if (!process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS)) return "";
            return new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return ""; // The tool is not available on this system.
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "";
        } finally {
            if (process != null) process.destroyForcibly();
        }
    }
}
