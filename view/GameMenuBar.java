package view;

import controller.GameController;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.KeyStroke;

/**
 * Top menu bar for Executive Ledger: Bank Tycoon providing Game and View
 * actions with keyboard accelerators.
 */
public class GameMenuBar extends JMenuBar {

    private static final long serialVersionUID = 1L;

    /**
     * Constructs a {@code GameMenuBar} wired to the given {@link GameController}.
     *
     * @param controller the MVC controller
     */
    public GameMenuBar(GameController controller) {
        JMenu gameMenu = new JMenu("Game");
        gameMenu.setMnemonic(KeyEvent.VK_G);

        JMenuItem newItem = createItem("New Game", KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK);
        newItem.addActionListener(e -> controller.onNewGame());

        JMenuItem saveItem = createItem("Save...", KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK);
        saveItem.addActionListener(e -> controller.onSaveGame());

        JMenuItem loadItem = createItem("Load...", KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK);
        loadItem.addActionListener(e -> controller.onLoadGame());

        JMenuItem exitItem = createItem("Exit", KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK);
        exitItem.addActionListener(e -> controller.onExit());

        gameMenu.add(newItem);
        gameMenu.add(saveItem);
        gameMenu.add(loadItem);
        gameMenu.addSeparator();
        gameMenu.add(exitItem);

        JMenu viewMenu = new JMenu("View");
        viewMenu.setMnemonic(KeyEvent.VK_V);

        JMenuItem highScoresItem = createItem("High Scores", KeyEvent.VK_H, InputEvent.CTRL_DOWN_MASK);
        highScoresItem.addActionListener(e -> controller.onShowHighScores());
        viewMenu.add(highScoresItem);

        add(gameMenu);
        add(viewMenu);
    }

    private JMenuItem createItem(String text, int keyCode, int modifiers) {
        JMenuItem item = new JMenuItem(text);
        item.setAccelerator(KeyStroke.getKeyStroke(keyCode, modifiers));
        return item;
    }
}
