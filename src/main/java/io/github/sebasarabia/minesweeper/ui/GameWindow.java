package io.github.sebasarabia.minesweeper.ui;

import io.github.sebasarabia.minesweeper.core.Board;
import io.github.sebasarabia.minesweeper.core.GameSettings;
import io.github.sebasarabia.minesweeper.core.GridBoard;
import io.github.sebasarabia.minesweeper.core.RandomMinePlacer;
import io.github.sebasarabia.minesweeper.core.Rules;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.UnaryOperator;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToolBar;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/** The main window: owns the current board and connects the controls to it. */
public final class GameWindow {
    private static final List<GameSettings> PRESETS =
            List.of(GameSettings.BEGINNER, GameSettings.INTERMEDIATE, GameSettings.ADVANCED);
    private static final int CUSTOM = PRESETS.size();

    private final Stage stage;
    private final Scene scene;
    private final BoardView view;
    private final Label status = new Label();
    private final Label minesLeft = new Label();
    private final ComboBox<String> sizes = new ComboBox<>();
    private final ComboBox<String> rules = new ComboBox<>();

    private GameSettings settings;
    private Board board;

    public GameWindow(Stage stage, GameSettings settings) {
        this.stage = stage;
        this.settings = settings;
        this.board = new GridBoard(settings, new RandomMinePlacer());
        this.view = new BoardView(board, this::applyBoardAction);

        StackPane center = new StackPane(view);
        center.getStyleClass().add("board-area");
        HBox bottom = new HBox(status);
        bottom.getStyleClass().add("status-bar");
        this.scene = new Scene(new BorderPane(center, toolBar(), null, bottom, null), 980, 720);
        addShortcut("Shortcut+PLUS", view::zoomIn);
        addShortcut("Shortcut+EQUALS", view::zoomIn);
        addShortcut("Shortcut+MINUS", view::zoomOut);
        addShortcut("Shortcut+0", view::zoomReset);
        addShortcut("Shortcut+N", this::newGame);

        stage.setTitle("Minesweeper");
        stage.setScene(scene);
        stage.setMinWidth(380);
        stage.setMinHeight(320);

        showSettings();
        updateStatus();
        applyTheme(SystemTheme.isDark());
        stage.focusedProperty()
                .addListener(
                        (obs, was, focused) -> {
                            if (focused) refreshTheme();
                        });
    }

    public void show() {
        stage.show();
        view.requestFocus();
    }

    private ToolBar toolBar() {
        sizes.getItems()
                .addAll(
                        "Beginner (9×9, 10)",
                        "Intermediate (16×16, 40)",
                        "Advanced (16×30, 99)",
                        "Custom");
        sizes.setAccessibleText("Board size");
        rules.getItems().addAll("Classic", "Two-strike");
        rules.setAccessibleText("Rules");
        rules.setTooltip(
                new Tooltip(
                        "Two-strike forgives the first mine and shows the mines next to opened"
                                + " cells.\nChanges apply to the next new game."));
        minesLeft.getStyleClass().add("mine-counter");

        Button newGame = button("New", "Start a new game", this::newGame);
        Button custom = button("Custom…", "Choose the board size", this::openCustomDialog);
        Button zoomOut = button("−", "Zoom out", view::zoomOut);
        Button zoomIn = button("+", "Zoom in", view::zoomIn);
        Button actualSize = button("100%", "Reset zoom", view::zoomReset);
        ToggleButton fit = new ToggleButton("Fit");
        fit.setTooltip(new Tooltip("Fit the board to the window"));
        fit.selectedProperty().bindBidirectional(view.fitToWindowProperty());

        return new ToolBar(
                newGame,
                sizes,
                rules,
                custom,
                new Separator(),
                minesLeft,
                new Separator(),
                zoomOut,
                zoomIn,
                actualSize,
                fit);
    }

    private static Button button(String text, String description, Runnable action) {
        Button button = new Button(text);
        button.setTooltip(new Tooltip(description));
        button.setAccessibleText(description);
        button.setOnAction(e -> action.run());
        return button;
    }

    private void addShortcut(String keys, Runnable action) {
        scene.getAccelerators().put(KeyCombination.keyCombination(keys), action);
    }

    /** Starts a game with the selected size and rules. */
    private void newGame() {
        int size = sizes.getSelectionModel().getSelectedIndex();
        if (size != CUSTOM) {
            start(PRESETS.get(size).withRules(selectedRules()));
        } else if (isPreset(settings)) {
            openCustomDialog(); // "Custom" is selected, but no custom size has been chosen yet.
        } else {
            start(settings.withRules(selectedRules()));
        }
    }

    private void start(GameSettings newSettings) {
        settings = newSettings;
        board = new GridBoard(settings, new RandomMinePlacer());
        view.setBoard(board);
        showSettings();
        updateStatus();
        view.requestFocus();
    }

    private Rules selectedRules() {
        return Rules.values()[rules.getSelectionModel().getSelectedIndex()];
    }

    private static boolean isPreset(GameSettings settings) {
        return PRESETS.contains(settings.withRules(Rules.CLASSIC));
    }

    private void showSettings() {
        int preset = PRESETS.indexOf(settings.withRules(Rules.CLASSIC));
        sizes.getSelectionModel().select(preset < 0 ? CUSTOM : preset);
        rules.getSelectionModel().select(settings.rules().ordinal());
    }

    private void applyBoardAction(UnaryOperator<Board> action) {
        board = action.apply(board);
        view.applyBoard(board);
        updateStatus();
    }

    private void openCustomDialog() {
        TextField rows = new TextField(Integer.toString(settings.rows()));
        TextField cols = new TextField(Integer.toString(settings.cols()));
        TextField mines = new TextField(Integer.toString(settings.mines()));
        Label error = new Label();
        error.getStyleClass().add("form-error");
        error.setMinWidth(260);

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        addField(form, 0, "Rows:", rows);
        addField(form, 1, "Columns:", cols);
        addField(form, 2, "Mines:", mines);
        form.add(error, 0, 3, 2, 1);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(stage);
        dialog.setTitle("Custom game");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().getStylesheets().setAll(scene.getStylesheets());
        dialog.getDialogPane().setContent(form);

        Node ok = dialog.getDialogPane().lookupButton(ButtonType.OK);
        ChangeListener<String> validate =
                (obs, was, text) -> {
                    String problem = "";
                    try {
                        customSettings(rows, cols, mines);
                    } catch (IllegalArgumentException e) {
                        problem = e.getMessage();
                    }
                    error.setText(problem);
                    ok.setDisable(!problem.isEmpty());
                };
        for (TextField field : List.of(rows, cols, mines)) {
            field.textProperty().addListener(validate);
        }

        Optional<ButtonType> choice = dialog.showAndWait();
        if (choice.filter(ButtonType.OK::equals).isPresent()) {
            start(customSettings(rows, cols, mines));
        } else {
            showSettings();
        }
    }

    private static void addField(GridPane form, int row, String text, TextField field) {
        Label label = new Label(text);
        label.setLabelFor(field);
        form.addRow(row, label, field);
    }

    private GameSettings customSettings(TextField rows, TextField cols, TextField mines) {
        return GameSettings.parse(rows.getText(), cols.getText(), mines.getText(), selectedRules());
    }

    private void updateStatus() {
        minesLeft.setText(String.format("Mines: %03d", board.minesRemaining()));
        if (board.isLost()) {
            status.setText("Game over. Choose New to play again.");
        } else if (board.isWon()) {
            status.setText("You win! Choose New to play again.");
        } else {
            status.setText(
                    "Click: reveal  |  Right-click: flag  |  Double-click a number: open around it");
        }
    }

    /** Checks the system theme in the background, because it runs a system command. */
    private void refreshTheme() {
        Thread.startVirtualThread(
                () -> {
                    boolean dark = SystemTheme.isDark();
                    Platform.runLater(() -> applyTheme(dark));
                });
    }

    private void applyTheme(boolean dark) {
        List<String> sheets =
                List.of(stylesheet("common.css"), stylesheet(dark ? "dark.css" : "light.css"));
        if (scene.getStylesheets().equals(sheets)) return;
        scene.getStylesheets().setAll(sheets);
        view.setTheme(dark ? Theme.dark() : Theme.light());
    }

    private static String stylesheet(String name) {
        return Objects.requireNonNull(GameWindow.class.getResource(name), name).toExternalForm();
    }
}
