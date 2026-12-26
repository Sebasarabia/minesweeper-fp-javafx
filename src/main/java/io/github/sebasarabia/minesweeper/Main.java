package io.github.sebasarabia.minesweeper;

import io.github.sebasarabia.minesweeper.core.GameSettings;
import io.github.sebasarabia.minesweeper.ui.GameWindow;
import javafx.application.Application;
import javafx.stage.Stage;

/** Application entry point. */
public final class Main extends Application {
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        new GameWindow(stage, settings()).show();
    }

    private GameSettings settings() {
        try {
            return GameSettings.fromArgs(getParameters().getRaw());
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            System.err.println(
                    "Usage: [beginner|intermediate|advanced|<rows> <cols> <mines>] [--two-strike]");
            System.err.println("Starting an intermediate game instead.");
            return GameSettings.INTERMEDIATE;
        }
    }
}
