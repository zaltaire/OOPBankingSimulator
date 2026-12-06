package view;

import controller.GameController;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import model.Category;
import model.CategoryState;
import model.GameModel;

/**
 * Bottom dashboard panel containing the 5 management category buttons,
 * an Undo button, and the End Turn button.
 */
public class ActionPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final Map<Category, JButton> categoryButtons;
    private final JButton undoButton;
    private final JButton endTurnButton;

    /**
     * Constructs an {@code ActionPanel} wired to the given {@link GameController}.
     *
     * @param controller the MVC controller
     */
    public ActionPanel(GameController controller) {
        setLayout(new GridLayout(1, 7, 8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        setBackground(new Color(242, 245, 250));

        this.categoryButtons = new EnumMap<>(Category.class);
        Font btnFont = new Font(Font.SANS_SERIF, Font.BOLD, 12);

        for (Category category : Category.values()) {
            JButton btn = new JButton(category.getDisplayName());
            btn.setFont(btnFont);
            btn.setPreferredSize(new Dimension(140, 56));
            btn.setFocusPainted(false);
            btn.addActionListener(e -> controller.onCategoryClicked(category));
            categoryButtons.put(category, btn);
            add(btn);
        }

        this.undoButton = new JButton("UNDO");
        undoButton.setFont(btnFont);
        undoButton.setPreferredSize(new Dimension(100, 56));
        undoButton.setFocusPainted(false);
        undoButton.addActionListener(e -> controller.onUndo());
        add(undoButton);

        this.endTurnButton = new JButton("END TURN");
        endTurnButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        endTurnButton.setBackground(new Color(34, 110, 200));
        endTurnButton.setForeground(Color.WHITE);
        endTurnButton.setOpaque(true);
        endTurnButton.setPreferredSize(new Dimension(130, 56));
        endTurnButton.setFocusPainted(false);
        endTurnButton.addActionListener(e -> controller.onEndTurn());
        add(endTurnButton);
    }

    /**
     * Updates button labels and enabled states from the given {@link GameModel}.
     *
     * @param m the current game model
     */
    public void update(GameModel m) {
        if (m == null) {
            return;
        }
        boolean gameOver = m.isGameOver();

        for (Category category : Category.values()) {
            JButton btn = categoryButtons.get(category);
            CategoryState cs = m.getState().getCategoryState(category);
            if (cs != null && cs.getStrategy() != null) {
                btn.setText("<html><center>" + category.getDisplayName()
                        + "<br><small>" + cs.getStrategy().getDisplayName()
                        + " (Lv " + cs.getLevel() + ")</small></center></html>");
            }
            btn.setEnabled(!gameOver);
        }

        undoButton.setEnabled(!gameOver && m.canUndo());
        endTurnButton.setEnabled(!gameOver);
    }
}
