package controller;

import exceptions.InvalidSaveDataException;
import exceptions.MaxLevelReachedException;
import exceptions.NoMovesRemainingException;
import exceptions.StrategyLockedException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import model.Category;
import model.GameConfig;
import model.GameModel;
import model.GameState;
import model.HighScore;
import model.QuarterReport;
import model.strategy.CategoryStrategy;
import util.FileManager;
import view.CategoryDialog;
import view.GameOverDialog;
import view.HighScoreDialog;
import view.MainFrame;
import view.QuarterReportDialog;

/**
 * MVC Controller coordinating user actions from {@link MainFrame} and dialogs
 * with {@link GameModel} and {@link FileManager}.
 */
public class GameController {

    private final GameModel model;
    private MainFrame frame;

    /**
     * Constructs a {@code GameController} bound to the given {@link GameModel}.
     *
     * @param model the game model
     */
    public GameController(GameModel model) {
        this.model = model;
    }

    /**
     * Attaches the main Swing {@link MainFrame} view to this controller.
     *
     * @param frame the main application frame
     */
    public void attachView(MainFrame frame) {
        this.frame = frame;
    }

    /**
     * Opens the {@link CategoryDialog} for the clicked management category.
     *
     * @param category the selected {@link Category}
     */
    public void onCategoryClicked(Category category) {
        if (frame == null || model.isGameOver()) {
            return;
        }
        CategoryDialog dialog = new CategoryDialog(frame, model, category, new CategoryDialog.Listener() {
            @Override
            public void onLevelUp(Category c) {
                try {
                    model.levelUp(c);
                    frame.setStatus("Leveled up " + c.getDisplayName() + ".");
                } catch (NoMovesRemainingException e) {
                    frame.showError("No Moves Left", e.getMessage());
                } catch (MaxLevelReachedException e) {
                    frame.showError("Max Level Reached", e.getMessage());
                }
            }

            @Override
            public void onConfirm(Category c, CategoryStrategy chosen) {
                try {
                    model.changeStrategy(c, chosen);
                    frame.setStatus("Changed " + c.getDisplayName() + " to " + chosen.getDisplayName() + ".");
                } catch (NoMovesRemainingException e) {
                    frame.showError("No Moves Left", e.getMessage());
                } catch (StrategyLockedException e) {
                    frame.showError("Strategy Locked", e.getMessage());
                }
            }
        });
        dialog.setVisible(true);
    }

    /**
     * Ends the current quarter, displays the {@link QuarterReportDialog}, and
     * shows {@link GameOverDialog} if the game has ended.
     */
    public void onEndTurn() {
        if (frame == null || model.isGameOver()) {
            return;
        }
        QuarterReport report = model.endQuarter();
        new QuarterReportDialog(frame, report).setVisible(true);

        if (model.isGameOver()) {
            double finalScore = model.getFinalScore();
            int quartersPlayed = calculateQuartersPlayed(model.getState());
            new GameOverDialog(
                    frame,
                    finalScore,
                    model.isBankrupt(),
                    playerName -> submitHighScore(playerName, finalScore, quartersPlayed),
                    () -> model.newGame()
            ).setVisible(true);
        }
    }

    private int calculateQuartersPlayed(GameState state) {
        int completedYears = Math.min(state.getCurrentYear() - 1, GameConfig.TOTAL_YEARS);
        if (state.getCurrentYear() > GameConfig.TOTAL_YEARS) {
            return GameConfig.TOTAL_YEARS * GameConfig.QUARTERS_PER_YEAR;
        }
        return completedYears * GameConfig.QUARTERS_PER_YEAR + (state.getCurrentQuarter() - 1);
    }

    private void submitHighScore(String playerName, double score, int quartersPlayed) {
        String trimmed = playerName == null ? "" : playerName.trim();
        if (trimmed.isEmpty() || trimmed.length() > 20) {
            frame.showError("Invalid Name", "Player name must be between 1 and 20 characters.");
            return;
        }
        try {
            FileManager.getInstance().addHighScore(
                    new HighScore(trimmed, score, quartersPlayed, LocalDate.now()));
            frame.setStatus("High score saved for " + trimmed + ".");
        } catch (IOException e) {
            frame.showError("Save Error", "Could not save high score: " + e.getMessage());
        }
    }

    /**
     * Undoes the most recent move in the current quarter.
     */
    public void onUndo() {
        if (model.undoLastMove() && frame != null) {
            frame.setStatus("Last move undone.");
        }
    }

    /**
     * Prompts for confirmation and starts a new game.
     */
    public void onNewGame() {
        if (frame == null) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(
                frame,
                "Start a new game? Unsaved progress will be lost.",
                "New Game",
                JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            model.newGame();
            frame.setStatus("Started a new game.");
        }
    }

    /**
     * Prompts for a file path and saves the current {@link GameState} off the EDT.
     */
    public void onSaveGame() {
        if (frame == null) {
            return;
        }
        JFileChooser chooser = new JFileChooser(new File("data"));
        if (chooser.showSaveDialog(frame) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path target = chooser.getSelectedFile().toPath();
        frame.setStatus("Saving game...");

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws IOException {
                FileManager.getInstance().saveGame(model.getState(), target);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    frame.setStatus("Game saved to " + target.getFileName() + ".");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    frame.showError("Save Failed",
                            cause != null ? cause.getMessage() : "Unknown save error.");
                    frame.setStatus("Save failed.");
                }
            }
        }.execute();
    }

    /**
     * Prompts for a file path and loads a {@link GameState} off the EDT.
     */
    public void onLoadGame() {
        if (frame == null) {
            return;
        }
        JFileChooser chooser = new JFileChooser(new File("data"));
        if (chooser.showOpenDialog(frame) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path source = chooser.getSelectedFile().toPath();
        frame.setStatus("Loading game...");

        new SwingWorker<GameState, Void>() {
            @Override
            protected GameState doInBackground() throws IOException, InvalidSaveDataException {
                return FileManager.getInstance().loadGame(source);
            }

            @Override
            protected void done() {
                try {
                    GameState loaded = get();
                    model.loadState(loaded);
                    frame.setStatus("Game loaded from " + source.getFileName() + ".");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    if (cause instanceof InvalidSaveDataException) {
                        frame.showError("Invalid Save Data", cause.getMessage());
                    } else if (cause instanceof IOException) {
                        frame.showError("Load Failed", cause.getMessage());
                    } else {
                        frame.showError("Load Failed", "Unexpected error loading file.");
                    }
                    frame.setStatus("Load failed.");
                }
            }
        }.execute();
    }

    /**
     * Loads and displays the {@link HighScoreDialog}.
     */
    public void onShowHighScores() {
        if (frame == null) {
            return;
        }
        List<HighScore> scores = FileManager.getInstance().loadHighScores();
        new HighScoreDialog(frame, scores).setVisible(true);
    }

    /**
     * Auto-saves the current game state and exits the application.
     */
    public void onExit() {
        FileManager.getInstance().autoSave(model.getState());
        System.exit(0);
    }
}
