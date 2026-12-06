package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Modal dialog shown when the game ends due to bankruptcy or completing
 * 5 years, displaying the final score, high-score submission, and Play Again.
 */
public class GameOverDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    /**
     * Constructs a modal {@code GameOverDialog}.
     *
     * @param owner        the parent frame
     * @param finalScore   the calculated final score
     * @param bankrupt     {@code true} if the game ended in bankruptcy
     * @param onSubmitName callback invoked with the validated player name
     * @param onPlayAgain  callback invoked when the player chooses Play Again
     */
    public GameOverDialog(
            JFrame owner,
            double finalScore,
            boolean bankrupt,
            Consumer<String> onSubmitName,
            Runnable onPlayAgain) {
        super(owner, bankrupt ? "Game Over — Bankruptcy" : "Game Over — 5 Years Complete", true);

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel titleLabel = new JLabel(bankrupt ? "Bankruptcy" : "5 Years Complete");
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        titleLabel.setForeground(bankrupt ? new Color(185, 35, 35) : new Color(22, 130, 65));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.US);
        nf.setMaximumFractionDigits(0);
        JLabel scoreLabel = new JLabel("Final Score: " + nf.format(finalScore));
        scoreLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        scoreLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel namePrompt = new JLabel("Enter your name for the leaderboard (1-20 chars):");
        namePrompt.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField nameField = new JTextField(20);
        nameField.setMaximumSize(nameField.getPreferredSize());
        nameField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel feedbackLabel = new JLabel(" ");
        feedbackLabel.setForeground(new Color(185, 35, 35));
        feedbackLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton submitButton = new JButton("Submit Score");
        submitButton.addActionListener(e -> {
            String trimmed = nameField.getText() == null ? "" : nameField.getText().trim();
            if (trimmed.isEmpty()) {
                feedbackLabel.setForeground(new Color(185, 35, 35));
                feedbackLabel.setText("Please enter a non-empty name.");
                return;
            }
            if (trimmed.length() > 20) {
                feedbackLabel.setForeground(new Color(185, 35, 35));
                feedbackLabel.setText("Name must be 20 characters or fewer.");
                return;
            }
            if (onSubmitName != null) {
                onSubmitName.accept(trimmed);
            }
            feedbackLabel.setForeground(new Color(22, 130, 65));
            feedbackLabel.setText("Score submitted!");
            submitButton.setEnabled(false);
            nameField.setEnabled(false);
        });

        JButton playAgainButton = new JButton("Play Again");
        playAgainButton.addActionListener(e -> {
            if (onPlayAgain != null) {
                onPlayAgain.run();
            }
            dispose();
        });

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonRow.add(submitButton);
        buttonRow.add(playAgainButton);

        root.add(titleLabel);
        root.add(Box.createVerticalStrut(6));
        root.add(scoreLabel);
        root.add(Box.createVerticalStrut(12));
        root.add(namePrompt);
        root.add(Box.createVerticalStrut(4));
        root.add(nameField);
        root.add(Box.createVerticalStrut(4));
        root.add(feedbackLabel);
        root.add(Box.createVerticalStrut(10));
        root.add(buttonRow);

        setContentPane(root);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }
}
