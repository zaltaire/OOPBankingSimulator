package view;

import controller.GameController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import model.GameModel;
import patterns.observer.GameListener;

/**
 * Main application window for Executive Ledger: Bank Tycoon.
 * Observes {@link GameModel} and refreshes all dashboard panels on the Swing EDT.
 *
 * // Pattern: Observer
 */
public class MainFrame extends JFrame implements GameListener {

    private static final long serialVersionUID = 1L;

    private final StatusPanel statusPanel;
    private final LineGraphPanel assetsGraph;
    private final LineGraphPanel cashGraph;
    private final ActionPanel actionPanel;
    private final JLabel statusBarLabel;

    /**
     * Constructs the {@code MainFrame}, lays out all dashboard panels, and
     * registers this frame as an observer of {@code model}.
     *
     * @param model      the game model
     * @param controller the MVC controller
     */
    public MainFrame(GameModel model, GameController controller) {
        super("Executive Ledger: Bank Tycoon");
        setLayout(new BorderLayout(8, 8));
        setMinimumSize(new Dimension(1020, 660));
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        setJMenuBar(new GameMenuBar(controller));

        this.statusPanel = new StatusPanel();
        add(statusPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        this.assetsGraph = new LineGraphPanel("Total Assets", new Color(34, 110, 200));
        this.cashGraph = new LineGraphPanel("Cash Balance", new Color(26, 145, 80));
        centerPanel.add(assetsGraph);
        centerPanel.add(cashGraph);
        add(centerPanel, BorderLayout.CENTER);

        this.actionPanel = new ActionPanel(controller);
        this.statusBarLabel = new JLabel("Ready.");
        statusBarLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        statusBarLabel.setBorder(BorderFactory.createEmptyBorder(2, 12, 6, 12));

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(actionPanel, BorderLayout.CENTER);
        southPanel.add(statusBarLabel, BorderLayout.SOUTH);
        add(southPanel, BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                controller.onExit();
            }
        });

        model.addListener(this);
        refreshView(model);

        pack();
        setLocationRelativeTo(null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onModelChanged(GameModel model) {
        SwingUtilities.invokeLater(() -> refreshView(model));
    }

    private void refreshView(GameModel model) {
        statusPanel.update(model);
        actionPanel.update(model);
        assetsGraph.setData(model.getState().getAssetsHistory());
        cashGraph.setData(model.getState().getCashHistory());
    }

    /**
     * Displays an error dialog to the user.
     *
     * @param title the dialog title
     * @param msg   the error message
     */
    public void showError(String title, String msg) {
        JOptionPane.showMessageDialog(this, msg, title, JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Displays an informational dialog to the user.
     *
     * @param title the dialog title
     * @param msg   the information message
     */
    public void showInfo(String title, String msg) {
        JOptionPane.showMessageDialog(this, msg, title, JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Updates the thin status bar label at the bottom of the window.
     *
     * @param text the status text
     */
    public void setStatus(String text) {
        statusBarLabel.setText(text == null ? "" : text);
    }
}
