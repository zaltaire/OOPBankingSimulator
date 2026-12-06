package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import model.Category;
import model.CategoryState;
import model.GameConfig;
import model.GameModel;
import model.GameState;
import model.strategy.CategoryStrategy;

/**
 * Modal dialog allowing the player to inspect a category's current strategy
 * and level, level up the current strategy, or switch to another unlocked strategy.
 */
public class CategoryDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    /**
     * Callback interface notifying the controller of user actions in {@link CategoryDialog}.
     */
    public interface Listener {

        /**
         * Invoked when the player clicks the Level Up button.
         *
         * @param c the category to level up
         */
        void onLevelUp(Category c);

        /**
         * Invoked when the player confirms a strategy change.
         *
         * @param c      the category being modified
         * @param chosen the newly selected {@link CategoryStrategy}
         */
        void onConfirm(Category c, CategoryStrategy chosen);
    }

    private final GameModel model;
    private final Category category;
    private final JLabel currentLabel;
    private final JLabel movesLabel;
    private final JButton levelUpButton;
    private final Map<CategoryStrategy, JRadioButton> radioButtons;

    /**
     * Constructs a modal {@code CategoryDialog} for the given category.
     *
     * @param owner    the parent frame
     * @param model    the game model
     * @param category the category to manage
     * @param listener callback listener for Level Up and Confirm actions
     */
    public CategoryDialog(JFrame owner, GameModel model, Category category, Listener listener) {
        super(owner, category.getDisplayName(), true);
        this.model = model;
        this.category = category;
        this.radioButtons = new LinkedHashMap<>();

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        this.currentLabel = new JLabel();
        currentLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        currentLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        this.movesLabel = new JLabel();
        movesLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        movesLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        root.add(currentLabel);
        root.add(Box.createVerticalStrut(4));
        root.add(movesLabel);
        root.add(Box.createVerticalStrut(12));

        ButtonGroup group = new ButtonGroup();
        GameState state = model.getState();
        CategoryState cs = state.getCategoryState(category);

        for (CategoryStrategy strat : model.getAvailableStrategies(category)) {
            JRadioButton rb = new JRadioButton(strat.getDisplayName());
            rb.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            rb.setAlignmentX(Component.LEFT_ALIGNMENT);
            boolean unlocked = strat.isUnlocked(state);
            rb.setEnabled(unlocked);
            if (!unlocked) {
                rb.setForeground(Color.GRAY);
                rb.setToolTipText("Locked: requirements not met (" + strat.getDescription() + ")");
            } else {
                rb.setToolTipText(strat.getDescription());
            }
            if (cs != null && strat == cs.getStrategy()) {
                rb.setSelected(true);
            }
            group.add(rb);
            radioButtons.put(strat, rb);
            root.add(rb);

            JLabel descLabel = new JLabel("<html><small>" + strat.getDescription() + "</small></html>");
            descLabel.setForeground(unlocked ? new Color(80, 90, 105) : Color.GRAY);
            descLabel.setBorder(BorderFactory.createEmptyBorder(0, 22, 8, 0));
            descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            root.add(descLabel);
        }

        root.add(Box.createVerticalStrut(8));

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        this.levelUpButton = new JButton("Level Up");
        levelUpButton.addActionListener(e -> {
            if (listener != null) {
                listener.onLevelUp(category);
            }
            refreshState();
        });

        JButton confirmButton = new JButton("Confirm");
        confirmButton.addActionListener(e -> {
            CategoryStrategy chosen = getSelectedStrategy();
            CategoryState current = model.getState().getCategoryState(category);
            if (chosen != null && current != null && chosen != current.getStrategy() && listener != null) {
                listener.onConfirm(category, chosen);
            }
            dispose();
        });

        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());

        buttonRow.add(levelUpButton);
        buttonRow.add(confirmButton);
        buttonRow.add(cancelButton);
        root.add(buttonRow);

        setContentPane(root);
        refreshState();
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private CategoryStrategy getSelectedStrategy() {
        for (Map.Entry<CategoryStrategy, JRadioButton> entry : radioButtons.entrySet()) {
            if (entry.getValue().isSelected()) {
                return entry.getKey();
            }
        }
        return null;
    }

    private void refreshState() {
        GameState state = model.getState();
        CategoryState cs = state.getCategoryState(category);
        if (cs != null && cs.getStrategy() != null) {
            currentLabel.setText("Current: " + cs.getStrategy().getDisplayName()
                    + " (Level " + cs.getLevel() + " / " + GameConfig.MAX_LEVEL + ")");
        }
        int moves = state.getMovesRemaining();
        movesLabel.setText("Moves remaining this quarter: " + moves);
        boolean canLevelUp = cs != null
                && cs.getLevel() < GameConfig.MAX_LEVEL
                && moves > 0;
        levelUpButton.setEnabled(canLevelUp);
    }
}
