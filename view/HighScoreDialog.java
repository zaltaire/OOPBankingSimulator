package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.text.NumberFormat;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import model.HighScore;

/**
 * Modal dialog displaying the top high scores in a {@link JTable} backed
 * by a custom {@link AbstractTableModel}.
 */
public class HighScoreDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    /**
     * Constructs a modal {@code HighScoreDialog} displaying {@code scores}.
     *
     * @param owner  the parent frame
     * @param scores the sorted list of {@link HighScore} entries
     */
    public HighScoreDialog(JFrame owner, List<HighScore> scores) {
        super(owner, "High Scores", true);
        setLayout(new BorderLayout(10, 10));

        List<HighScore> safeScores = (scores == null) ? Collections.emptyList() : scores;
        if (safeScores.isEmpty()) {
            JLabel emptyLabel = new JLabel("No high scores recorded yet.", SwingConstants.CENTER);
            emptyLabel.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 14));
            emptyLabel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
            add(emptyLabel, BorderLayout.CENTER);
        } else {
            JTable table = new JTable(new HighScoreTableModel(safeScores));
            table.setFillsViewportHeight(true);
            table.setRowHeight(24);
            JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.setPreferredSize(new Dimension(520, 260));
            add(scrollPane, BorderLayout.CENTER);
        }

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(closeButton);
        add(buttonPanel, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(closeButton);
        pack();
        setLocationRelativeTo(owner);
    }

    private static final class HighScoreTableModel extends AbstractTableModel {

        private static final long serialVersionUID = 1L;
        private static final String[] COLUMNS = {"Rank", "Player", "Score", "Quarters", "Date"};

        private final List<HighScore> scores;
        private final NumberFormat currencyFormat;

        HighScoreTableModel(List<HighScore> scores) {
            this.scores = scores;
            this.currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
            this.currencyFormat.setMaximumFractionDigits(0);
        }

        @Override
        public int getRowCount() {
            return scores.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMNS[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            HighScore hs = scores.get(rowIndex);
            switch (columnIndex) {
                case 0:
                    return rowIndex + 1;
                case 1:
                    return hs.getPlayerName();
                case 2:
                    return currencyFormat.format(hs.getScore());
                case 3:
                    return hs.getQuartersPlayed();
                case 4:
                    return hs.getDate().toString();
                default:
                    return "";
            }
        }
    }
}
