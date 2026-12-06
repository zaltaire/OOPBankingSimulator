package main;

import controller.GameController;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import model.GameModel;
import model.GameState;
import util.FileManager;
import view.MainFrame;

/**
 * Application entry point for Executive Ledger: Bank Tycoon.
 */
public class Main {

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    /**
     * Launches the Swing application on the Event Dispatch Thread (EDT).
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ClassNotFoundException
                    | InstantiationException
                    | IllegalAccessException
                    | UnsupportedLookAndFeelException e) {
                LOGGER.log(Level.WARNING, "Could not set system Look and Feel", e);
            }

            GameModel model = new GameModel();
            GameController controller = new GameController(model);
            MainFrame frame = new MainFrame(model, controller);
            controller.attachView(frame);

            Optional<GameState> autoSave = FileManager.getInstance().loadAutoSave();
            if (autoSave.isPresent()) {
                int choice = JOptionPane.showConfirmDialog(
                        frame,
                        "An auto-saved game was found. Would you like to continue?",
                        "Continue Saved Game",
                        JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    model.loadState(autoSave.get());
                    frame.setStatus("Resumed auto-saved game.");
                }
            }

            frame.setVisible(true);
        });
    }
}
